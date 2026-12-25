package com.studio.gateway.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.studio.gateway.config.DBContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.management.ManagementFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Transactional Outbox & retry worker for reliable delivery of TELEGRAM, ZALO_OA,
 * ZALO_WEBHOOK, and EMAIL notifications with exponential backoff and dead-letter recovery.
 */
public final class NotificationOutboxService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationOutboxService.class);
    private static final Gson GSON = new Gson();
    private static final NotificationOutboxService INSTANCE = new NotificationOutboxService();

    public static final String CHANNEL_TELEGRAM = "TELEGRAM";
    public static final String CHANNEL_ZALO_OA = "ZALO_OA";
    public static final String CHANNEL_ZALO_WEBHOOK = "ZALO_WEBHOOK";
    public static final String CHANNEL_EMAIL = "EMAIL";

    public static final String EVENT_LEAD_ALERT = "LEAD_ALERT";
    public static final String EVENT_AUTH_OTP = "AUTH_OTP";
    public static final String EVENT_AUTH_PASSWORD_CHANGED = "AUTH_PASSWORD_CHANGED";
    public static final String EVENT_GENERIC_EMAIL = "GENERIC_EMAIL";

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_SENT = "SENT";
    public static final String STATUS_DEAD = "DEAD";

    private static final int[] BACKOFF_SECONDS = {15, 60, 300, 900, 2700};
    private static final int DEFAULT_POLL_SECONDS = 5;
    private static final int DEFAULT_BATCH_SIZE = 20;
    private static final int STALE_LOCK_SECONDS = 120;
    private static final int CLEANUP_HOURS = 6;
    private static final int RETENTION_DAYS = 30;
    private static final int MAX_ERROR_LEN = 480;

    private static final String INSERT_OUTBOX_SQL = """
            INSERT INTO notification_outbox
                (channel, event_type, client_id, lead_id, dedupe_key, payload_json, status, max_attempts, next_attempt_at, expires_at)
            VALUES (?, ?, ?, ?, ?, ?, 'PENDING', ?, NOW(), ?)
            """;

    private static final String INSERT_OUTBOX_IGNORE_SQL = """
            INSERT IGNORE INTO notification_outbox
                (channel, event_type, client_id, lead_id, dedupe_key, payload_json, status, max_attempts, next_attempt_at, expires_at)
            VALUES (?, ?, ?, ?, ?, ?, 'PENDING', ?, NOW(), ?)
            """;

    private static final String CLAIM_SELECT_SKIP_LOCKED_SQL = """
            SELECT id, channel, event_type, client_id, lead_id, payload_json, attempt_count, max_attempts, expires_at
            FROM notification_outbox
            WHERE status = 'PENDING' AND next_attempt_at <= NOW()
            ORDER BY next_attempt_at ASC, id ASC
            LIMIT ?
            FOR UPDATE SKIP LOCKED
            """;

    private static final String CLAIM_SELECT_FOR_UPDATE_SQL = """
            SELECT id, channel, event_type, client_id, lead_id, payload_json, attempt_count, max_attempts, expires_at
            FROM notification_outbox
            WHERE status = 'PENDING' AND next_attempt_at <= NOW()
            ORDER BY next_attempt_at ASC, id ASC
            LIMIT ?
            FOR UPDATE
            """;

    private static final String UPDATE_PROCESSING_SQL = """
            UPDATE notification_outbox
            SET status = 'PROCESSING', locked_by = ?, locked_at = NOW()
            WHERE id = ?
            """;

    private static final String RECOVER_STALE_SQL = """
            UPDATE notification_outbox
            SET status = 'PENDING', locked_by = NULL, locked_at = NULL,
                last_error = COALESCE(last_error, 'Recovered from stale PROCESSING lock')
            WHERE status = 'PROCESSING' AND locked_at < TIMESTAMPADD(SECOND, ?, NOW())
            """;

    private static final String MARK_SENT_SQL = """
            UPDATE notification_outbox
            SET status = 'SENT', sent_at = NOW(), locked_by = NULL, locked_at = NULL, last_error = NULL
            WHERE id = ?
            """;

    private static final String MARK_DEAD_SQL = """
            UPDATE notification_outbox
            SET status = 'DEAD', attempt_count = ?, locked_by = NULL, locked_at = NULL, last_error = ?
            WHERE id = ?
            """;

    private static final String MARK_RETRY_SQL = """
            UPDATE notification_outbox
            SET status = 'PENDING', attempt_count = ?, next_attempt_at = TIMESTAMPADD(SECOND, ?, NOW()),
                locked_by = NULL, locked_at = NULL, last_error = ?
            WHERE id = ?
            """;

    private static final String CLEANUP_SENT_SQL = """
            DELETE FROM notification_outbox
            WHERE status = 'SENT' AND sent_at < TIMESTAMPADD(DAY, ?, NOW())
            LIMIT 1000
            """;

    private final String workerId;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicBoolean wakeupScheduled = new AtomicBoolean(false);
    private final ChannelDispatcher defaultDispatcher = new DefaultChannelDispatcher();
    private volatile ScheduledExecutorService scheduler;

    private NotificationOutboxService() {
        String jvm = ManagementFactory.getRuntimeMXBean().getName();
        String candidate = "outbox-" + jvm + "-" + UUID.randomUUID().toString().substring(0, 8);
        this.workerId = candidate.length() > 64 ? candidate.substring(0, 64) : candidate;
    }

    public static NotificationOutboxService getInstance() {
        return INSTANCE;
    }

    /**
     * Starts the background polling and cleanup scheduler. Safe to call multiple times.
     */
    public synchronized void start() {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        ScheduledExecutorService exec = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "notification-outbox-worker");
            t.setDaemon(true);
            return t;
        });
        this.scheduler = exec;
        exec.scheduleWithFixedDelay(this::safePollTick, 2, DEFAULT_POLL_SECONDS, TimeUnit.SECONDS);
        exec.scheduleWithFixedDelay(this::safeCleanupTick, 1, CLEANUP_HOURS, TimeUnit.HOURS);
        LOGGER.info("Started NotificationOutboxService worker '{}' (poll={}s).", workerId, DEFAULT_POLL_SECONDS);
    }

    /**
     * Stops the background worker gracefully.
     */
    public synchronized void shutdown() {
        if (!running.compareAndSet(true, false)) {
            return;
        }
        ScheduledExecutorService exec = this.scheduler;
        this.scheduler = null;
        if (exec != null) {
            exec.shutdownNow();
            try {
                exec.awaitTermination(3, TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        wakeupScheduled.set(false);
        LOGGER.info("Stopped NotificationOutboxService worker '{}'.", workerId);
    }

    /**
     * Schedules an immediate background pass if the worker is running, coalescing bursts.
     */
    public void triggerNow() {
        ScheduledExecutorService exec = this.scheduler;
        if (!running.get() || exec == null || exec.isShutdown()) {
            return;
        }
        if (wakeupScheduled.compareAndSet(false, true)) {
            try {
                exec.execute(() -> {
                    wakeupScheduled.set(false);
                    safePollTick();
                });
            } catch (RuntimeException ex) {
                wakeupScheduled.set(false);
            }
        }
    }

    private void safePollTick() {
        try {
            processBatchOnce(defaultDispatcher, DEFAULT_BATCH_SIZE);
        } catch (Exception ex) {
            LOGGER.error("Outbox polling tick failed", ex);
        }
    }

    private void safeCleanupTick() {
        try {
            int deleted = cleanupOldSent(RETENTION_DAYS);
            if (deleted > 0) {
                LOGGER.info("Cleaned up {} old SENT notification_outbox rows.", deleted);
            }
        } catch (Exception ex) {
            LOGGER.warn("Outbox cleanup tick failed", ex);
        }
    }

    // -------------------------------------------------------------------------
    // Transactional Enqueue APIs
    // -------------------------------------------------------------------------

    public static Long enqueueTelegramLead(
            Connection conn,
            int clientId,
            long leadId,
            String botToken,
            String chatId,
            String htmlText
    ) throws SQLException {
        if (isBlank(botToken) || isBlank(chatId) || isBlank(htmlText)) {
            return null;
        }
        JsonObject payload = new JsonObject();
        payload.addProperty("botToken", botToken.trim());
        payload.addProperty("chatId", chatId.trim());
        payload.addProperty("messageText", htmlText);
        String dedupeKey = leadId > 0 ? "lead:" + leadId + ":" + CHANNEL_TELEGRAM : null;
        return enqueue(conn, CHANNEL_TELEGRAM, EVENT_LEAD_ALERT, clientId, leadId > 0 ? leadId : null,
                dedupeKey, payload.toString(), 6, null);
    }

    public static Long enqueueZaloOaLead(
            Connection conn,
            int clientId,
            long leadId,
            ZaloNotificationService.LeadData lead
    ) throws SQLException {
        if (clientId <= 0 || lead == null) {
            return null;
        }
        JsonObject payload = new JsonObject();
        payload.addProperty("clientId", clientId);
        payload.addProperty("fullName", defaultText(lead.fullName, ""));
        payload.addProperty("phone", defaultText(lead.phone, ""));
        payload.addProperty("note", defaultText(lead.note, ""));
        payload.addProperty("utmSource", defaultText(lead.utmSource, ""));
        payload.addProperty("utmCampaign", defaultText(lead.utmCampaign, ""));
        payload.addProperty("createdAt", defaultText(lead.createdAt, ""));
        String dedupeKey = leadId > 0 ? "lead:" + leadId + ":" + CHANNEL_ZALO_OA : null;
        return enqueue(conn, CHANNEL_ZALO_OA, EVENT_LEAD_ALERT, clientId, leadId > 0 ? leadId : null,
                dedupeKey, payload.toString(), 6, null);
    }

    public static Long enqueueZaloWebhookLead(
            Connection conn,
            int clientId,
            long leadId,
            String clientName,
            String webhookUrl,
            ZaloNotificationService.LeadData lead
    ) throws SQLException {
        if (isBlank(webhookUrl) || lead == null) {
            return null;
        }
        JsonObject payload = new JsonObject();
        payload.addProperty("clientId", clientId);
        payload.addProperty("clientName", defaultText(clientName, ""));
        payload.addProperty("webhookUrl", webhookUrl.trim());
        payload.addProperty("fullName", defaultText(lead.fullName, ""));
        payload.addProperty("phone", defaultText(lead.phone, ""));
        payload.addProperty("note", defaultText(lead.note, ""));
        payload.addProperty("utmSource", defaultText(lead.utmSource, ""));
        payload.addProperty("utmCampaign", defaultText(lead.utmCampaign, ""));
        payload.addProperty("createdAt", defaultText(lead.createdAt, ""));
        String dedupeKey = leadId > 0 ? "lead:" + leadId + ":" + CHANNEL_ZALO_WEBHOOK : null;
        return enqueue(conn, CHANNEL_ZALO_WEBHOOK, EVENT_LEAD_ALERT, clientId, leadId > 0 ? leadId : null,
                dedupeKey, payload.toString(), 6, null);
    }

    public static Long enqueueEmail(
            Connection conn,
            String eventType,
            String toEmail,
            String subject,
            String htmlBody,
            int maxAttempts,
            Integer ttlMinutes,
            String dedupeKey
    ) throws SQLException {
        if (isBlank(toEmail)) {
            return null;
        }
        JsonObject payload = new JsonObject();
        payload.addProperty("toEmail", toEmail.trim());
        payload.addProperty("subject", subject == null ? "" : subject);
        payload.addProperty("htmlBody", htmlBody == null ? "" : htmlBody);
        Timestamp expiresAt = (ttlMinutes != null && ttlMinutes > 0)
                ? Timestamp.from(Instant.now().plusSeconds(ttlMinutes * 60L))
                : null;
        String safeEvent = isBlank(eventType) ? EVENT_GENERIC_EMAIL : eventType.trim();
        int safeMax = Math.max(1, Math.min(maxAttempts, 10));
        return enqueue(conn, CHANNEL_EMAIL, safeEvent, null, null,
                trimToNull(dedupeKey), payload.toString(), safeMax, expiresAt);
    }

    public static Long enqueue(
            Connection conn,
            String channel,
            String eventType,
            Integer clientId,
            Long leadId,
            String dedupeKey,
            String payloadJson,
            int maxAttempts,
            Timestamp expiresAt
    ) throws SQLException {
        String sql = (dedupeKey != null && !dedupeKey.isBlank()) ? INSERT_OUTBOX_IGNORE_SQL : INSERT_OUTBOX_SQL;
        String safeDedupe = truncate(trimToNull(dedupeKey), 120);
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, channel);
            ps.setString(2, eventType);
            if (clientId != null && clientId > 0) {
                ps.setInt(3, clientId);
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            if (leadId != null && leadId > 0) {
                ps.setLong(4, leadId);
            } else {
                ps.setNull(4, Types.BIGINT);
            }
            if (safeDedupe != null) {
                ps.setString(5, safeDedupe);
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            ps.setString(6, payloadJson == null ? "{}" : payloadJson);
            ps.setInt(7, Math.max(1, maxAttempts));
            if (expiresAt != null) {
                ps.setTimestamp(8, expiresAt);
            } else {
                ps.setNull(8, Types.TIMESTAMP);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getLong(1) : null;
            }
        } catch (SQLIntegrityConstraintViolationException dup) {
            LOGGER.debug("Ignoring duplicate outbox job with dedupe_key={}", safeDedupe);
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // Worker Processing
    // -------------------------------------------------------------------------

    /**
     * Recovers stale locks, claims up to {@code maxBatch} due jobs in a short transaction,
     * and dispatches each job outside any DB transaction.
     *
     * @return number of jobs processed in this pass
     */
    public int processBatchOnce(ChannelDispatcher dispatcher, int maxBatch) throws SQLException {
        int limit = Math.max(1, Math.min(maxBatch, 100));
        recoverStaleLocks();
        List<OutboxJob> jobs = claimDueJobs(limit);
        if (jobs.isEmpty()) {
            return 0;
        }
        int processed = 0;
        for (OutboxJob job : jobs) {
            processed++;
            if (job.expiresAt != null && job.expiresAt.isBefore(Instant.now())) {
                markDead(job.id, job.attemptCount, "Expired before delivery");
                continue;
            }
            DeliveryOutcome outcome;
            try {
                outcome = dispatcher.dispatch(job);
                if (outcome == null) {
                    outcome = DeliveryOutcome.retryable(0, "Dispatcher returned null outcome");
                }
            } catch (Exception ex) {
                outcome = DeliveryOutcome.retryable(0, ex.getClass().getSimpleName() + ": " + ex.getMessage());
            }
            applyOutcome(job, outcome);
        }
        return processed;
    }

    public int recoverStaleLocks() throws SQLException {
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(RECOVER_STALE_SQL)) {
            ps.setInt(1, -STALE_LOCK_SECONDS);
            int recovered = ps.executeUpdate();
            if (recovered > 0) {
                LOGGER.warn("Recovered {} stale PROCESSING notification_outbox job(s).", recovered);
            }
            return recovered;
        }
    }

    private List<OutboxJob> claimDueJobs(int limit) throws SQLException {
        List<OutboxJob> claimed = new ArrayList<>();
        try (Connection conn = DBContext.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try {
                    claimed.addAll(selectForClaim(conn, CLAIM_SELECT_SKIP_LOCKED_SQL, limit));
                } catch (SQLException ex) {
                    LOGGER.debug("SKIP LOCKED claim failed ({}); falling back to FOR UPDATE.", ex.getMessage());
                    claimed.clear();
                    claimed.addAll(selectForClaim(conn, CLAIM_SELECT_FOR_UPDATE_SQL, limit));
                }
                if (!claimed.isEmpty()) {
                    try (PreparedStatement upd = conn.prepareStatement(UPDATE_PROCESSING_SQL)) {
                        for (OutboxJob job : claimed) {
                            upd.setString(1, workerId);
                            upd.setLong(2, job.id);
                            upd.addBatch();
                        }
                        upd.executeBatch();
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(originalAutoCommit);
            }
        }
        return claimed;
    }

    private static List<OutboxJob> selectForClaim(Connection conn, String sql, int limit) throws SQLException {
        List<OutboxJob> jobs = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int clientIdVal = rs.getInt("client_id");
                    Integer clientId = rs.wasNull() ? null : clientIdVal;
                    long leadIdVal = rs.getLong("lead_id");
                    Long leadId = rs.wasNull() ? null : leadIdVal;
                    Timestamp expiresTs = rs.getTimestamp("expires_at");
                    jobs.add(new OutboxJob(
                            rs.getLong("id"),
                            rs.getString("channel"),
                            rs.getString("event_type"),
                            clientId,
                            leadId,
                            rs.getString("payload_json"),
                            rs.getInt("attempt_count"),
                            rs.getInt("max_attempts"),
                            expiresTs != null ? expiresTs.toInstant() : null
                    ));
                }
            }
        }
        return jobs;
    }

    private void applyOutcome(OutboxJob job, DeliveryOutcome outcome) throws SQLException {
        if (outcome.status == DeliveryOutcome.Status.SENT) {
            try (Connection conn = DBContext.getConnection();
                 PreparedStatement ps = conn.prepareStatement(MARK_SENT_SQL)) {
                ps.setLong(1, job.id);
                ps.executeUpdate();
            }
            return;
        }

        int nextAttempt = job.attemptCount + 1;
        String errorText = truncate(formatError(outcome), MAX_ERROR_LEN);

        if (outcome.status == DeliveryOutcome.Status.PERMANENT_FAILURE || nextAttempt >= job.maxAttempts) {
            markDead(job.id, nextAttempt, errorText);
            LOGGER.warn("Outbox job id={} channel={} marked DEAD after attempt {}/{}: {}",
                    job.id, job.channel, nextAttempt, job.maxAttempts, errorText);
            return;
        }

        int delaySeconds = computeBackoffSeconds(nextAttempt);
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(MARK_RETRY_SQL)) {
            ps.setInt(1, nextAttempt);
            ps.setInt(2, delaySeconds);
            ps.setString(3, errorText);
            ps.setLong(4, job.id);
            ps.executeUpdate();
        }
        LOGGER.warn("Outbox job id={} channel={} scheduled for retry {}/{} in {}s: {}",
                job.id, job.channel, nextAttempt, job.maxAttempts, delaySeconds, errorText);
    }

    private void markDead(long jobId, int attemptCount, String errorText) throws SQLException {
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(MARK_DEAD_SQL)) {
            ps.setInt(1, attemptCount);
            ps.setString(2, truncate(errorText, MAX_ERROR_LEN));
            ps.setLong(3, jobId);
            ps.executeUpdate();
        }
    }

    public static int computeBackoffSeconds(int attemptNumber) {
        if (attemptNumber <= 0) {
            return BACKOFF_SECONDS[0];
        }
        int idx = Math.min(attemptNumber - 1, BACKOFF_SECONDS.length - 1);
        return BACKOFF_SECONDS[idx];
    }

    public int cleanupOldSent(int retentionDays) throws SQLException {
        int days = Math.max(1, retentionDays);
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(CLEANUP_SENT_SQL)) {
            ps.setInt(1, -days);
            return ps.executeUpdate();
        }
    }

    // -------------------------------------------------------------------------
    // Admin Query & Manual Retry
    // -------------------------------------------------------------------------

    public Map<String, Object> getOutboxSnapshot(String statusFilter, String channelFilter, int limit) throws SQLException {
        int safeLimit = Math.max(1, Math.min(limit, 200));
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("pending", 0L);
        counts.put("processing", 0L);
        counts.put("sent", 0L);
        counts.put("dead", 0L);
        counts.put("total", 0L);

        List<Map<String, Object>> items = new ArrayList<>();
        try (Connection conn = DBContext.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT status, COUNT(*) AS cnt FROM notification_outbox GROUP BY status");
                 ResultSet rs = ps.executeQuery()) {
                long total = 0L;
                while (rs.next()) {
                    String st = rs.getString("status");
                    long cnt = rs.getLong("cnt");
                    total += cnt;
                    if (STATUS_PENDING.equalsIgnoreCase(st)) {
                        counts.put("pending", cnt);
                    } else if (STATUS_PROCESSING.equalsIgnoreCase(st)) {
                        counts.put("processing", cnt);
                    } else if (STATUS_SENT.equalsIgnoreCase(st)) {
                        counts.put("sent", cnt);
                    } else if (STATUS_DEAD.equalsIgnoreCase(st)) {
                        counts.put("dead", cnt);
                    }
                }
                counts.put("total", total);
            }

            StringBuilder sql = new StringBuilder("""
                    SELECT id, channel, event_type, client_id, lead_id, status,
                           attempt_count, max_attempts, next_attempt_at, expires_at,
                           last_error, sent_at, created_at, payload_json
                    FROM notification_outbox
                    WHERE 1=1
                    """);
            List<Object> params = new ArrayList<>();
            String cleanStatus = trimToNull(statusFilter);
            if (cleanStatus != null && !"ALL".equalsIgnoreCase(cleanStatus)) {
                sql.append(" AND status = ?");
                params.add(cleanStatus.toUpperCase());
            }
            String cleanChannel = trimToNull(channelFilter);
            if (cleanChannel != null && !"ALL".equalsIgnoreCase(cleanChannel)) {
                sql.append(" AND channel = ?");
                params.add(cleanChannel.toUpperCase());
            }
            sql.append(" ORDER BY id DESC LIMIT ?");
            params.add(safeLimit);

            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setObject(i + 1, params.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> row = new LinkedHashMap<>();
                        row.put("id", rs.getLong("id"));
                        String channel = rs.getString("channel");
                        row.put("channel", channel);
                        row.put("eventType", rs.getString("event_type"));
                        int cid = rs.getInt("client_id");
                        row.put("clientId", rs.wasNull() ? null : cid);
                        long lid = rs.getLong("lead_id");
                        row.put("leadId", rs.wasNull() ? null : lid);
                        row.put("status", rs.getString("status"));
                        row.put("attemptCount", rs.getInt("attempt_count"));
                        row.put("maxAttempts", rs.getInt("max_attempts"));
                        row.put("nextAttemptAt", formatTimestamp(rs.getTimestamp("next_attempt_at")));
                        row.put("expiresAt", formatTimestamp(rs.getTimestamp("expires_at")));
                        row.put("lastError", rs.getString("last_error"));
                        row.put("sentAt", formatTimestamp(rs.getTimestamp("sent_at")));
                        row.put("createdAt", formatTimestamp(rs.getTimestamp("created_at")));
                        row.put("summary", summarizePayload(channel, rs.getString("payload_json")));
                        items.add(row);
                    }
                }
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("ok", true);
        result.put("success", true);
        result.put("counts", counts);
        result.put("items", items);
        return result;
    }

    public boolean retryJob(long id) throws SQLException {
        String sql = """
                UPDATE notification_outbox
                SET status = 'PENDING', attempt_count = 0, next_attempt_at = NOW(),
                    expires_at = NULL, locked_by = NULL, locked_at = NULL, last_error = NULL
                WHERE id = ? AND status IN ('DEAD', 'FAILED')
                """;
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            boolean updated = ps.executeUpdate() > 0;
            if (updated) {
                triggerNow();
            }
            return updated;
        }
    }

    public int retryAllDead() throws SQLException {
        String sql = """
                UPDATE notification_outbox
                SET status = 'PENDING', attempt_count = 0, next_attempt_at = NOW(),
                    locked_by = NULL, locked_at = NULL, last_error = NULL
                WHERE status = 'DEAD'
                  AND NOT (event_type = 'AUTH_OTP' AND expires_at IS NOT NULL AND expires_at < NOW())
                """;
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int updated = ps.executeUpdate();
            if (updated > 0) {
                triggerNow();
            }
            return updated;
        }
    }

    private static String summarizePayload(String channel, String payloadJson) {
        if (isBlank(payloadJson)) {
            return "";
        }
        try {
            JsonObject obj = JsonParser.parseString(payloadJson).getAsJsonObject();
            if (CHANNEL_EMAIL.equals(channel)) {
                return "to=" + getJsonString(obj, "toEmail") + " | " + truncate(getJsonString(obj, "subject"), 80);
            }
            if (CHANNEL_TELEGRAM.equals(channel)) {
                return "chatId=" + getJsonString(obj, "chatId");
            }
            if (CHANNEL_ZALO_OA.equals(channel)) {
                return "clientId=" + getJsonString(obj, "clientId") + " | " + defaultText(getJsonString(obj, "fullName"), "-");
            }
            if (CHANNEL_ZALO_WEBHOOK.equals(channel)) {
                return truncate(getJsonString(obj, "webhookUrl"), 90);
            }
        } catch (RuntimeException ignored) {
            // Fall through to generic summary
        }
        return channel;
    }

    // -------------------------------------------------------------------------
    // Default Dispatcher
    // -------------------------------------------------------------------------

    private static final class DefaultChannelDispatcher implements ChannelDispatcher {
        @Override
        public DeliveryOutcome dispatch(OutboxJob job) {
            JsonObject payload = JsonParser.parseString(job.payloadJson).getAsJsonObject();
            return switch (job.channel) {
                case CHANNEL_TELEGRAM -> TelegramService.sendLeadAlertSync(
                        getJsonString(payload, "botToken"),
                        getJsonString(payload, "chatId"),
                        getJsonString(payload, "messageText")
                );
                case CHANNEL_ZALO_OA -> {
                    int clientId = payload.has("clientId") ? payload.get("clientId").getAsInt()
                            : (job.clientId != null ? job.clientId : 0);
                    ZaloNotificationService.LeadData lead = toLeadData(payload);
                    yield ZaloNotificationService.sendOaAlertSync(clientId, lead);
                }
                case CHANNEL_ZALO_WEBHOOK -> {
                    int clientId = payload.has("clientId") ? payload.get("clientId").getAsInt()
                            : (job.clientId != null ? job.clientId : 0);
                    ZaloNotificationService.LeadData lead = toLeadData(payload);
                    yield ZaloNotificationService.sendWebhookSync(
                            clientId,
                            getJsonString(payload, "clientName"),
                            getJsonString(payload, "webhookUrl"),
                            lead
                    );
                }
                case CHANNEL_EMAIL -> EmailService.sendHtmlEmailSync(
                        getJsonString(payload, "toEmail"),
                        getJsonString(payload, "subject"),
                        getJsonString(payload, "htmlBody")
                );
                default -> DeliveryOutcome.permanent(0, "Unsupported outbox channel: " + job.channel);
            };
        }

        private static ZaloNotificationService.LeadData toLeadData(JsonObject obj) {
            return new ZaloNotificationService.LeadData(
                    getJsonString(obj, "fullName"),
                    getJsonString(obj, "phone"),
                    getJsonString(obj, "note"),
                    getJsonString(obj, "utmSource"),
                    getJsonString(obj, "utmCampaign"),
                    getJsonString(obj, "createdAt")
            );
        }
    }

    // -------------------------------------------------------------------------
    // DTOs & Utilities
    // -------------------------------------------------------------------------

    @FunctionalInterface
    public interface ChannelDispatcher {
        DeliveryOutcome dispatch(OutboxJob job) throws Exception;
    }

    public static final class OutboxJob {
        public final long id;
        public final String channel;
        public final String eventType;
        public final Integer clientId;
        public final Long leadId;
        public final String payloadJson;
        public final int attemptCount;
        public final int maxAttempts;
        public final Instant expiresAt;

        public OutboxJob(
                long id,
                String channel,
                String eventType,
                Integer clientId,
                Long leadId,
                String payloadJson,
                int attemptCount,
                int maxAttempts,
                Instant expiresAt
        ) {
            this.id = id;
            this.channel = channel;
            this.eventType = eventType;
            this.clientId = clientId;
            this.leadId = leadId;
            this.payloadJson = payloadJson;
            this.attemptCount = attemptCount;
            this.maxAttempts = maxAttempts;
            this.expiresAt = expiresAt;
        }
    }

    public static final class DeliveryOutcome {
        public enum Status {
            SENT,
            RETRYABLE_FAILURE,
            PERMANENT_FAILURE
        }

        public final Status status;
        public final int httpStatus;
        public final String errorMessage;

        private DeliveryOutcome(Status status, int httpStatus, String errorMessage) {
            this.status = status;
            this.httpStatus = httpStatus;
            this.errorMessage = errorMessage;
        }

        public static DeliveryOutcome sent() {
            return new DeliveryOutcome(Status.SENT, 200, null);
        }

        public static DeliveryOutcome retryable(int httpStatus, String error) {
            return new DeliveryOutcome(Status.RETRYABLE_FAILURE, httpStatus, error);
        }

        public static DeliveryOutcome permanent(int httpStatus, String error) {
            return new DeliveryOutcome(Status.PERMANENT_FAILURE, httpStatus, error);
        }
    }

    private static String formatError(DeliveryOutcome outcome) {
        String msg = isBlank(outcome.errorMessage) ? "Delivery failed" : outcome.errorMessage.trim();
        return outcome.httpStatus > 0 ? ("HTTP " + outcome.httpStatus + ": " + msg) : msg;
    }

    private static String formatTimestamp(Timestamp ts) {
        return ts == null ? null : ts.toInstant().toString();
    }

    private static String getJsonString(JsonObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return null;
        }
        return obj.get(key).getAsString();
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String defaultText(String value, String fallback) {
        return isBlank(value) ? fallback : value.trim();
    }

    private static String truncate(String value, int maxLen) {
        if (value == null || value.length() <= maxLen) {
            return value;
        }
        return value.substring(0, maxLen);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
