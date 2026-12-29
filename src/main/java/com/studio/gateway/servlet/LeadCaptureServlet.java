package com.studio.gateway.servlet;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.SerializedName;
import com.studio.gateway.config.DBContext;
import com.studio.gateway.service.NotificationOutboxService;
import com.studio.gateway.service.RealtimeEventBus;
import com.studio.gateway.service.TelegramService;
import com.studio.gateway.service.ZaloNotificationService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

/**
 * Centralized REST endpoint for capturing, validating, and persisting landing page leads.
 */
@WebServlet("/api/v1/leads")
public class LeadCaptureServlet extends HttpServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(LeadCaptureServlet.class);
    private static final Gson GSON = new Gson();
    private static final Pattern VN_PHONE_PATTERN = Pattern.compile("^(0|\\+84)[35789][0-9]{8}$");
    private static final Pattern INTL_PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{8,15}$");
    private static final Pattern SIMPLE_EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern LOCALHOST_ORIGIN_PATTERN =
            Pattern.compile("^http://(localhost|127\\.0\\.0\\.1)(:\\d+)?$", Pattern.CASE_INSENSITIVE);
    private static final Set<String> DEFAULT_ALLOWED_ORIGINS = Set.of(
            "https://landingstudio.info.vn",
            "https://www.landingstudio.info.vn",
            "https://tohien.landingstudio.info.vn",
            "https://kineta.landingstudio.info.vn",
            "https://kimky.landingstudio.info.vn"
    );
    private static final int SC_TOO_MANY_REQUESTS = 429;
    private static final String RATE_LIMIT_MESSAGE = "Bạn thao tác quá nhanh, vui lòng thử lại sau ít phút.";
    private static final int IP_RATE_LIMIT_MAX = 5;
    private static final long IP_RATE_LIMIT_WINDOW_MS = 60_000L;
    private static final int CLIENT_PHONE_RATE_LIMIT_MAX = 3;
    private static final long CLIENT_PHONE_RATE_LIMIT_WINDOW_MS = 600_000L;
    private static final int CLEANUP_EVERY_N_CHECKS = 64;

    private static final ConcurrentHashMap<String, Deque<Long>> IP_RATE_BUCKETS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Deque<Long>> CLIENT_PHONE_RATE_BUCKETS = new ConcurrentHashMap<>();
    private static final AtomicInteger RATE_CHECK_COUNTER = new AtomicInteger(0);

    private static final String CLIENT_LOOKUP_SQL =
            "SELECT client_id, client_name, COALESCE(NULLIF(page_type, ''), 'LEAD_GEN') AS page_type, telegram_bot_token, telegram_chat_id, "
                    + "zalo_app_id, zalo_secret_key, zalo_access_token, zalo_refresh_token, "
                    + "zalo_recipient_id, zalo_webhook_url "
                    + "FROM Clients WHERE api_key = ? AND is_active = 1 LIMIT 1";

    private static final String INSERT_LEAD_SQL =
            "INSERT INTO leads "
                    + "(client_id, full_name, phone, email, note, utm_source, utm_medium, utm_campaign, page_url, ip_address, session_id, visitor_id, journey_json, product_name, quantity, shipping_address, deal_value_vnd) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String INSERT_POOLED_LEAD_SQL =
            "INSERT INTO leads "
                    + "(client_id, full_name, phone, email, note, utm_source, utm_medium, utm_campaign, page_url, ip_address, session_id, visitor_id, journey_json, product_name, quantity, shipping_address, deal_value_vnd, external_event_id, created_at) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final DateTimeFormatter POOL_TIME_FMT = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    public static final class LeadResult {
        public final int statusCode;
        public final boolean success;
        public final String message;
        public final Long leadId;

        public LeadResult(int statusCode, boolean success, String message, Long leadId) {
            this.statusCode = statusCode;
            this.success = success;
            this.message = message;
            this.leadId = leadId;
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!handleCors(req, resp)) {
            return;
        }
        resp.setHeader("Access-Control-Max-Age", "86400");
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding(StandardCharsets.UTF_8.name());
        if (!handleCors(req, resp)) {
            return;
        }

        String apiKey = trimToNull(req.getHeader("X-Client-Key"));
        if (apiKey == null) {
            writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED, false, "Thiếu header xác thực X-Client-Key.");
            return;
        }

        String ipAddress = resolveClientIp(req);
        if (!allowIpRequest(ipAddress, System.currentTimeMillis())) {
            writeJson(resp, SC_TOO_MANY_REQUESTS, false, RATE_LIMIT_MESSAGE);
            return;
        }

        String rawBody;
        try {
            rawBody = readRawBody(req);
        } catch (IOException ex) {
            LOGGER.debug("Failed to read lead request body", ex);
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, false, "Dữ liệu JSON không hợp lệ.");
            return;
        }

        try (Connection conn = DBContext.getConnection()) {
            LeadResult result = processLeadRequest(conn, apiKey, rawBody, ipAddress, true);
            writeJson(resp, result.statusCode, result.success, result.message);
        } catch (SQLException ex) {
            LOGGER.error("Database error while processing lead submission", ex);
            writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, false, "Lỗi hệ thống khi lưu thông tin. Vui lòng thử lại sau.");
        }
    }

    /**
     * Core lead/order ingestion shared between HTTP requests and unit tests.
     */
    public static LeadResult processLeadRequest(
            Connection conn,
            String rawApiKey,
            String rawBody,
            String ipAddress,
            boolean dispatchAlerts
    ) throws SQLException {
        return processLeadInternal(conn, rawApiKey, rawBody, ipAddress, dispatchAlerts, true, true, null, null, null);
    }

    /**
     * Idempotent ingestion for leads queued while the origin server was offline.
     * Preserves original capturedAt timestamp and avoids duplicate Telegram / Zalo Webhook alerts
     * if the Cloudflare edge Worker already dispatched them.
     */
    public static LeadResult processPooledLead(
            Connection conn,
            String rawApiKey,
            String rawBody,
            String ipAddress,
            String externalEventId,
            OffsetDateTime capturedAt,
            boolean telegramAlreadyDispatched,
            boolean zaloWebhookAlreadyDispatched
    ) throws SQLException {
        return processLeadInternal(
                conn,
                rawApiKey,
                rawBody,
                ipAddress,
                true,
                !telegramAlreadyDispatched,
                !zaloWebhookAlreadyDispatched,
                externalEventId,
                capturedAt,
                "Đồng bộ từ Pool"
        );
    }

    private static LeadResult processLeadInternal(
            Connection conn,
            String rawApiKey,
            String rawBody,
            String ipAddress,
            boolean dispatchAlerts,
            boolean allowTelegramAlert,
            boolean allowZaloWebhookAlert,
            String rawExternalEventId,
            OffsetDateTime capturedAt,
            String capturedSourceNote
    ) throws SQLException {
        String apiKey = trimToNull(rawApiKey);
        if (apiKey == null) {
            return new LeadResult(HttpServletResponse.SC_UNAUTHORIZED, false, "Thiếu header xác thực X-Client-Key.", null);
        }

        String externalEventId = truncate(trimToNull(rawExternalEventId), 64);
        if (externalEventId != null) {
            Long existingLeadId = findLeadIdByExternalEventId(conn, externalEventId);
            if (existingLeadId != null) {
                return new LeadResult(HttpServletResponse.SC_OK, true, "Duplicate event already synced.", existingLeadId);
            }
        }

        LeadRequest leadRequest;
        try {
            String trimmed = rawBody == null ? "" : rawBody.trim();
            leadRequest = trimmed.isEmpty() ? null : GSON.fromJson(trimmed, LeadRequest.class);
        } catch (JsonParseException ex) {
            LOGGER.debug("Invalid JSON lead payload", ex);
            return new LeadResult(HttpServletResponse.SC_BAD_REQUEST, false, "Dữ liệu JSON không hợp lệ.", null);
        }

        if (leadRequest == null) {
            return new LeadResult(HttpServletResponse.SC_BAD_REQUEST, false, "Payload JSON không được để trống.", null);
        }

        // Silent success for honeypot-triggered bot submissions without persisting data.
        if (trimToNull(leadRequest.websiteUrl) != null) {
            return new LeadResult(HttpServletResponse.SC_OK, true, "Received", null);
        }

        String fullName = truncate(trimToNull(leadRequest.fullName), 150);
        if (fullName == null) {
            return new LeadResult(HttpServletResponse.SC_BAD_REQUEST, false, "Vui lòng nhập họ và tên.", null);
        }

        String normalizedPhone = normalizePhone(leadRequest.phone);
        String email = truncate(trimToNull(leadRequest.email), 150);

        if (normalizedPhone == null && email == null) {
            return new LeadResult(HttpServletResponse.SC_BAD_REQUEST, false, "Số điện thoại Việt Nam không hợp lệ.", null);
        }
        if (normalizedPhone != null
                && !VN_PHONE_PATTERN.matcher(normalizedPhone).matches()
                && !INTL_PHONE_PATTERN.matcher(normalizedPhone).matches()) {
            return new LeadResult(HttpServletResponse.SC_BAD_REQUEST, false, "Số điện thoại Việt Nam không hợp lệ.", null);
        }
        String note = truncate(trimToNull(leadRequest.note), 500);
        String utmSource = trimToNull(leadRequest.utmSource);
        String utmMedium = trimToNull(leadRequest.utmMedium);
        String utmCampaign = trimToNull(leadRequest.utmCampaign);
        String pageUrl = truncate(trimToNull(leadRequest.pageUrl), 500);
        String sessionId = truncate(trimToNull(leadRequest.sessionId), 64);
        String visitorId = truncate(trimToNull(leadRequest.visitorId), 64);
        String productName = truncate(trimToNull(leadRequest.productName), 200);
        Integer quantity = (leadRequest.quantity != null && leadRequest.quantity > 0)
                ? Math.min(leadRequest.quantity, 100_000) : null;
        String shippingAddress = truncate(trimToNull(leadRequest.shippingAddress), 400);
        Long dealValueVnd = (leadRequest.orderAmountVnd != null && leadRequest.orderAmountVnd >= 0)
                ? leadRequest.orderAmountVnd : null;

        JsonObject journeyObj = extractJourneyObject(leadRequest.journey);
        String journeyJson = serializeJourney(journeyObj);

        if (journeyObj != null) {
            JsonObject utmFallback = getObject(journeyObj, "lastUtm");
            if (utmFallback == null) {
                utmFallback = getObject(journeyObj, "firstUtm");
            }
            if (utmFallback != null) {
                if (utmSource == null) utmSource = trimToNull(getJsonString(utmFallback, "utmSource"));
                if (utmMedium == null) utmMedium = trimToNull(getJsonString(utmFallback, "utmMedium"));
                if (utmCampaign == null) utmCampaign = trimToNull(getJsonString(utmFallback, "utmCampaign"));
            }
            if (sessionId == null) sessionId = truncate(trimToNull(getJsonString(journeyObj, "sessionId")), 64);
            if (visitorId == null) visitorId = truncate(trimToNull(getJsonString(journeyObj, "visitorId")), 64);
        }

        utmSource = truncate(utmSource, 100);
        utmMedium = truncate(utmMedium, 100);
        utmCampaign = truncate(utmCampaign, 100);
        String safeIp = truncate(trimToNull(ipAddress), 45);

        ClientInfo client = findActiveClient(conn, apiKey);
        if (client == null) {
            return new LeadResult(HttpServletResponse.SC_FORBIDDEN, false, "API key không hợp lệ hoặc đã bị vô hiệu hóa.", null);
        }

        boolean isPortfolioClient = "PORTFOLIO".equalsIgnoreCase(client.pageType);
        if (isPortfolioClient) {
            if (email != null && !SIMPLE_EMAIL_PATTERN.matcher(email).matches()) {
                return new LeadResult(HttpServletResponse.SC_BAD_REQUEST, false, "Email liên hệ không hợp lệ.", null);
            }
            if (normalizedPhone == null && email == null) {
                return new LeadResult(HttpServletResponse.SC_BAD_REQUEST, false, "Vui lòng nhập email hoặc số điện thoại liên hệ.", null);
            }
        } else {
            if (normalizedPhone == null || !VN_PHONE_PATTERN.matcher(normalizedPhone).matches()) {
                return new LeadResult(HttpServletResponse.SC_BAD_REQUEST, false, "Số điện thoại Việt Nam không hợp lệ.", null);
            }
        }

        String contactRateKey = normalizedPhone != null
                ? normalizedPhone
                : "email:" + email.toLowerCase(Locale.ROOT);
        String phoneForDb = normalizedPhone != null ? normalizedPhone : "-";

        long phoneRateTimestamp = System.currentTimeMillis();
        boolean applyPhoneRateLimit = (externalEventId == null);
        if (applyPhoneRateLimit && !allowClientPhoneRequest(client.clientId, contactRateKey, phoneRateTimestamp)) {
            return new LeadResult(SC_TOO_MANY_REQUESTS, false, RATE_LIMIT_MESSAGE, null);
        }

        long leadId;
        boolean enqueuedAnyAlert = false;
        boolean manageTx = conn.getAutoCommit();
        if (manageTx) {
            conn.setAutoCommit(false);
        }
        try {
            leadId = insertLead(
                    conn,
                    client.clientId,
                    fullName,
                    phoneForDb,
                    email,
                    note,
                    utmSource,
                    utmMedium,
                    utmCampaign,
                    pageUrl,
                    safeIp,
                    sessionId,
                    visitorId,
                    journeyJson,
                    productName,
                    quantity,
                    shippingAddress,
                    dealValueVnd,
                    externalEventId,
                    capturedAt
            );
            markSessionHasLead(conn, client.clientId, sessionId);

            if (dispatchAlerts) {
                OffsetDateTime alertTime = capturedAt != null
                        ? capturedAt.atZoneSameInstant(ZoneId.of("Asia/Ho_Chi_Minh")).toOffsetDateTime()
                        : OffsetDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));

                if (allowTelegramAlert) {
                    String journeySummary = buildJourneySummaryText(journeyObj);
                    String alertHtml = buildTelegramAlertHtml(
                            client.clientName,
                            client.pageType,
                            fullName,
                            phoneForDb,
                            email,
                            note,
                            utmSource,
                            utmMedium,
                            utmCampaign,
                            pageUrl,
                            safeIp,
                            journeySummary,
                            productName,
                            quantity,
                            dealValueVnd,
                            shippingAddress,
                            capturedAt != null ? alertTime.format(POOL_TIME_FMT) : null,
                            capturedSourceNote
                    );
                    if (NotificationOutboxService.enqueueTelegramLead(
                            conn,
                            client.clientId,
                            leadId,
                            client.telegramBotToken,
                            client.telegramChatId,
                            alertHtml
                    ) != null) {
                        enqueuedAnyAlert = true;
                    }
                }

                String zaloNote = buildZaloOrderNote(note, productName, quantity, dealValueVnd);
                ZaloNotificationService.LeadData zaloLead = new ZaloNotificationService.LeadData(
                        fullName,
                        phoneForDb,
                        zaloNote,
                        utmSource,
                        utmCampaign,
                        alertTime.toString()
                );
                if (trimToNull(client.zaloConfig.zaloAccessToken) != null && trimToNull(client.zaloConfig.zaloRecipientId) != null) {
                    if (NotificationOutboxService.enqueueZaloOaLead(conn, client.clientId, leadId, zaloLead) != null) {
                        enqueuedAnyAlert = true;
                    }
                }
                if (allowZaloWebhookAlert && trimToNull(client.zaloConfig.zaloWebhookUrl) != null) {
                    if (NotificationOutboxService.enqueueZaloWebhookLead(
                            conn,
                            client.clientId,
                            leadId,
                            client.clientName,
                            client.zaloConfig.zaloWebhookUrl,
                            zaloLead
                    ) != null) {
                        enqueuedAnyAlert = true;
                    }
                }
            }

            if (manageTx) {
                conn.commit();
            }
        } catch (SQLException ex) {
            if (applyPhoneRateLimit) {
                rollbackClientPhoneRequest(client.clientId, contactRateKey, phoneRateTimestamp);
            }
            if (manageTx) {
                conn.rollback();
            }
            throw ex;
        } finally {
            if (manageTx) {
                conn.setAutoCommit(true);
            }
        }

        RealtimeEventBus.getInstance().publishLead(
                client.clientId,
                client.clientName,
                fullName,
                normalizedPhone != null ? normalizedPhone : email,
                utmSource,
                note
        );
        if (enqueuedAnyAlert) {
            NotificationOutboxService.getInstance().triggerNow();
        }

        return new LeadResult(HttpServletResponse.SC_OK, true, "Đăng ký thành công! Chúng tôi sẽ liên hệ ngay.", leadId);
    }

    private static String readRawBody(HttpServletRequest req) throws IOException {
        StringBuilder body = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
        }
        return body.toString();
    }

    private static ClientInfo findActiveClient(Connection conn, String apiKey) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(CLIENT_LOOKUP_SQL)) {
            ps.setString(1, apiKey);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                int clientId = rs.getInt("client_id");
                String clientName = rs.getString("client_name");
                String pageType = rs.getString("page_type");
                ZaloNotificationService.ClientConfig zaloConfig = new ZaloNotificationService.ClientConfig(
                        clientId,
                        clientName,
                        rs.getString("zalo_app_id"),
                        rs.getString("zalo_secret_key"),
                        rs.getString("zalo_access_token"),
                        rs.getString("zalo_refresh_token"),
                        rs.getString("zalo_recipient_id"),
                        rs.getString("zalo_webhook_url")
                );
                return new ClientInfo(
                        clientId,
                        clientName,
                        pageType,
                        rs.getString("telegram_bot_token"),
                        rs.getString("telegram_chat_id"),
                        zaloConfig
                );
            }
        }
    }

    private static Long findLeadIdByExternalEventId(Connection conn, String externalEventId) throws SQLException {
        String sql = "SELECT lead_id FROM leads WHERE external_event_id = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, externalEventId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong("lead_id") : null;
            }
        }
    }

    private static long insertLead(
            Connection conn,
            int clientId,
            String fullName,
            String phone,
            String email,
            String note,
            String utmSource,
            String utmMedium,
            String utmCampaign,
            String pageUrl,
            String ipAddress,
            String sessionId,
            String visitorId,
            String journeyJson,
            String productName,
            Integer quantity,
            String shippingAddress,
            Long dealValueVnd,
            String externalEventId,
            OffsetDateTime capturedAt
    ) throws SQLException {
        boolean isPooled = externalEventId != null || capturedAt != null;
        String sql = isPooled ? INSERT_POOLED_LEAD_SQL : INSERT_LEAD_SQL;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, clientId);
            ps.setString(2, fullName);
            ps.setString(3, phone);
            ps.setString(4, email);
            ps.setString(5, note);
            ps.setString(6, utmSource);
            ps.setString(7, utmMedium);
            ps.setString(8, utmCampaign);
            ps.setString(9, pageUrl);
            ps.setString(10, ipAddress);
            ps.setString(11, sessionId);
            ps.setString(12, visitorId);
            ps.setString(13, journeyJson);
            ps.setString(14, productName);
            if (quantity != null) {
                ps.setInt(15, quantity);
            } else {
                ps.setNull(15, Types.INTEGER);
            }
            ps.setString(16, shippingAddress);
            if (dealValueVnd != null) {
                ps.setLong(17, dealValueVnd);
            } else {
                ps.setNull(17, Types.BIGINT);
            }
            if (isPooled) {
                if (externalEventId != null) {
                    ps.setString(18, externalEventId);
                } else {
                    ps.setNull(18, Types.VARCHAR);
                }
                Instant ts = capturedAt != null ? capturedAt.toInstant() : Instant.now();
                ps.setTimestamp(19, Timestamp.from(ts));
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getLong(1) : 0L;
            }
        }
    }

    public static void markSessionHasLead(Connection conn, int clientId, String sessionId) throws SQLException {
        if (sessionId == null || sessionId.isBlank()) {
            return;
        }
        String sql = """
                UPDATE page_sessions
                SET has_lead = 1, is_engaged = 1, last_seen_at = CURRENT_TIMESTAMP
                WHERE session_id = ? AND client_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sessionId);
            ps.setInt(2, clientId);
            ps.executeUpdate();
        }
    }

    private static String buildTelegramAlertHtml(
            String clientName,
            String pageType,
            String fullName,
            String phone,
            String email,
            String note,
            String utmSource,
            String utmMedium,
            String utmCampaign,
            String pageUrl,
            String ipAddress,
            String journeySummary,
            String productName,
            Integer quantity,
            Long dealValueVnd,
            String shippingAddress,
            String capturedAtDisplay,
            String capturedSourceNote
    ) {
        StringBuilder sb = new StringBuilder();
        if ("PORTFOLIO".equalsIgnoreCase(pageType)) {
            sb.append("<b>[PORTFOLIO] Liên hệ mới từ ").append(TelegramService.escapeHtml(defaultText(clientName, "Portfolio"))).append("</b>\n");
        } else {
            sb.append("<b>Lead mới từ ").append(TelegramService.escapeHtml(defaultText(clientName, "Landing Studio"))).append("</b>\n");
        }
        sb.append("• <b>Họ tên:</b> ").append(TelegramService.escapeHtml(fullName)).append('\n');
        if (phone != null && !"-".equals(phone)) {
            sb.append("• <b>SĐT:</b> <code>").append(TelegramService.escapeHtml(phone)).append("</code>\n");
        }
        if (productName != null || quantity != null || dealValueVnd != null) {
            sb.append("• <b>Sản phẩm:</b> ")
                    .append(TelegramService.escapeHtml(defaultText(productName, "Đơn hàng trực tiếp")));
            if (quantity != null) {
                sb.append(" (x").append(quantity).append(")");
            }
            if (dealValueVnd != null && dealValueVnd > 0) {
                sb.append(" - ").append(String.format("%,dđ", dealValueVnd));
            }
            sb.append('\n');
        }
        if (shippingAddress != null) {
            sb.append("• <b>Giao tới:</b> ").append(TelegramService.escapeHtml(shippingAddress)).append('\n');
        }
        if (email != null) {
            sb.append("• <b>Email:</b> ").append(TelegramService.escapeHtml(email)).append('\n');
        }
        if (note != null) {
            sb.append("• <b>Ghi chú:</b> ").append(TelegramService.escapeHtml(note)).append('\n');
        }
        if (utmSource != null || utmMedium != null || utmCampaign != null) {
            sb.append("• <b>UTM:</b> ")
                    .append(TelegramService.escapeHtml(defaultText(utmSource, "-")))
                    .append(" / ")
                    .append(TelegramService.escapeHtml(defaultText(utmMedium, "-")))
                    .append(" / ")
                    .append(TelegramService.escapeHtml(defaultText(utmCampaign, "-")))
                    .append('\n');
        }
        if (journeySummary != null) {
            sb.append("• <b>Hành vi trang:</b> ").append(TelegramService.escapeHtml(journeySummary)).append('\n');
        }
        if (pageUrl != null) {
            sb.append("• <b>URL:</b> ").append(TelegramService.escapeHtml(pageUrl)).append('\n');
        }
        if (ipAddress != null) {
            sb.append("• <b>IP:</b> <code>").append(TelegramService.escapeHtml(ipAddress)).append("</code>\n");
        }
        if (capturedAtDisplay != null) {
            sb.append("• <b>Ghi nhận lúc:</b> ").append(TelegramService.escapeHtml(capturedAtDisplay));
            if (capturedSourceNote != null && !capturedSourceNote.isBlank()) {
                sb.append(" (").append(TelegramService.escapeHtml(capturedSourceNote)).append(')');
            }
        }
        return sb.toString();
    }

    private static boolean handleCors(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String origin = trimToNull(req.getHeader("Origin"));
        if (origin == null) {
            return true;
        }
        if (!isOriginAllowed(origin)) {
            writeJson(resp, HttpServletResponse.SC_FORBIDDEN, false, "Origin không được phép truy cập.");
            return false;
        }
        resp.setHeader("Access-Control-Allow-Origin", origin);
        resp.setHeader("Vary", "Origin");
        resp.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, X-Client-Key");
        return true;
    }

    public static boolean isOriginAllowed(String rawOrigin) {
        String origin = normalizeOrigin(rawOrigin);
        if (origin == null) {
            return false;
        }
        String blockLocalhost = resolveConfig("BLOCK_LOCALHOST_ORIGINS");
        boolean allowLocalhost = !"true".equalsIgnoreCase(blockLocalhost);
        if (allowLocalhost && LOCALHOST_ORIGIN_PATTERN.matcher(origin).matches()) {
            return true;
        }
        Set<String> allowedOrigins = resolveAllowedOrigins();
        return allowedOrigins.contains(origin.toLowerCase());
    }

    private static Set<String> resolveAllowedOrigins() {
        String configured = resolveConfig("ALLOWED_ORIGINS");
        if (configured == null || configured.isBlank()) {
            return DEFAULT_ALLOWED_ORIGINS;
        }
        Set<String> result = new HashSet<>();
        for (String entry : configured.split(",")) {
            String normalized = normalizeOrigin(entry);
            if (normalized != null) {
                result.add(normalized.toLowerCase());
            }
        }
        return result.isEmpty() ? DEFAULT_ALLOWED_ORIGINS : result;
    }

    private static String normalizeOrigin(String value) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return null;
        }
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1).trim();
        }
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String resolveConfig(String key) {
        String sysProp = System.getProperty(key);
        if (sysProp != null) {
            return sysProp.trim();
        }
        String envVar = System.getenv(key);
        return envVar != null ? envVar.trim() : null;
    }

    static boolean allowIpRequest(String ipAddress, long nowMs) {
        String key = (ipAddress == null || ipAddress.isBlank()) ? "unknown" : ipAddress.trim();
        return checkSlidingWindow(IP_RATE_BUCKETS, key, IP_RATE_LIMIT_MAX, IP_RATE_LIMIT_WINDOW_MS, nowMs);
    }

    static boolean allowClientPhoneRequest(int clientId, String normalizedPhone, long nowMs) {
        String phoneKey = (normalizedPhone == null) ? "" : normalizedPhone.trim();
        String key = clientId + ":" + phoneKey;
        return checkSlidingWindow(
                CLIENT_PHONE_RATE_BUCKETS,
                key,
                CLIENT_PHONE_RATE_LIMIT_MAX,
                CLIENT_PHONE_RATE_LIMIT_WINDOW_MS,
                nowMs
        );
    }

    static void rollbackClientPhoneRequest(int clientId, String normalizedPhone, long timestampMs) {
        String phoneKey = (normalizedPhone == null) ? "" : normalizedPhone.trim();
        String key = clientId + ":" + phoneKey;
        Deque<Long> timestamps = CLIENT_PHONE_RATE_BUCKETS.get(key);
        if (timestamps == null) {
            return;
        }
        synchronized (timestamps) {
            timestamps.removeLastOccurrence(timestampMs);
            if (timestamps.isEmpty()) {
                CLIENT_PHONE_RATE_BUCKETS.remove(key, timestamps);
            }
        }
    }

    static void resetRateLimitsForTest() {
        IP_RATE_BUCKETS.clear();
        CLIENT_PHONE_RATE_BUCKETS.clear();
        RATE_CHECK_COUNTER.set(0);
    }

    private static boolean checkSlidingWindow(
            ConcurrentHashMap<String, Deque<Long>> buckets,
            String key,
            int maxRequests,
            long windowMs,
            long nowMs
    ) {
        if ((RATE_CHECK_COUNTER.incrementAndGet() % CLEANUP_EVERY_N_CHECKS) == 0) {
            pruneExpiredBuckets(IP_RATE_BUCKETS, IP_RATE_LIMIT_WINDOW_MS, nowMs);
            pruneExpiredBuckets(CLIENT_PHONE_RATE_BUCKETS, CLIENT_PHONE_RATE_LIMIT_WINDOW_MS, nowMs);
        }
        long cutoff = nowMs - windowMs;
        Deque<Long> timestamps = buckets.computeIfAbsent(key, ignored -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst() <= cutoff) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= maxRequests) {
                return false;
            }
            timestamps.addLast(nowMs);
            return true;
        }
    }

    private static void pruneExpiredBuckets(
            ConcurrentHashMap<String, Deque<Long>> buckets,
            long windowMs,
            long nowMs
    ) {
        long cutoff = nowMs - windowMs;
        Iterator<Map.Entry<String, Deque<Long>>> it = buckets.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Deque<Long>> entry = it.next();
            Deque<Long> deque = entry.getValue();
            synchronized (deque) {
                while (!deque.isEmpty() && deque.peekFirst() <= cutoff) {
                    deque.pollFirst();
                }
                if (deque.isEmpty()) {
                    it.remove();
                }
            }
        }
    }

    private static void writeJson(HttpServletResponse resp, int statusCode, boolean success, String message)
            throws IOException {
        resp.setStatus(statusCode);
        resp.setContentType("application/json; charset=UTF-8");
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        ApiResponse payload = new ApiResponse(success, message);
        resp.getWriter().write(GSON.toJson(payload));
    }

    private static String resolveClientIp(HttpServletRequest req) {
        String forwardedFor = trimToNull(req.getHeader("X-Forwarded-For"));
        if (forwardedFor != null) {
            int commaIdx = forwardedFor.indexOf(',');
            String firstIp = (commaIdx >= 0) ? forwardedFor.substring(0, commaIdx) : forwardedFor;
            String trimmed = trimToNull(firstIp);
            if (trimmed != null) {
                return trimmed;
            }
        }
        return trimToNull(req.getRemoteAddr());
    }

    private static String normalizePhone(String phone) {
        if (phone == null) {
            return null;
        }
        String cleaned = phone.replaceAll("\\s+", "");
        return cleaned.isEmpty() ? null : cleaned;
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static JsonObject extractJourneyObject(JsonElement el) {
        if (el != null && el.isJsonObject()) {
            return el.getAsJsonObject();
        }
        return null;
    }

    private static String serializeJourney(JsonObject journeyObj) {
        if (journeyObj == null) {
            return null;
        }
        String raw = GSON.toJson(journeyObj);
        return raw.length() <= 4000 ? raw : raw.substring(0, 4000);
    }

    private static JsonObject getObject(JsonObject obj, String key) {
        if (obj == null || !obj.has(key)) return null;
        JsonElement el = obj.get(key);
        return (el != null && el.isJsonObject()) ? el.getAsJsonObject() : null;
    }

    private static String getJsonString(JsonObject obj, String key) {
        if (obj == null || !obj.has(key)) return null;
        JsonElement el = obj.get(key);
        return (el != null && el.isJsonPrimitive()) ? el.getAsString() : null;
    }

    private static int getJsonInt(JsonObject obj, String key, int fallback) {
        if (obj == null || !obj.has(key)) return fallback;
        JsonElement el = obj.get(key);
        if (el != null && el.isJsonPrimitive()) {
            try {
                return el.getAsInt();
            } catch (RuntimeException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    private static String buildJourneySummaryText(JsonObject journey) {
        if (journey == null) {
            return null;
        }
        java.util.List<String> parts = new java.util.ArrayList<>();
        int visits = getJsonInt(journey, "visitCount", 0);
        if (visits > 0) {
            parts.add("Lần ghé #" + visits);
        }
        int engaged = getJsonInt(journey, "engagedSeconds", 0);
        if (engaged > 0) {
            parts.add(engaged >= 60 ? ("Đọc " + (engaged / 60) + "p" + (engaged % 60) + "s") : ("Đọc " + engaged + "s"));
        }
        int scroll = getJsonInt(journey, "maxScrollPct", 0);
        if (scroll > 0) {
            parts.add("Cuộn " + scroll + "%");
        }
        if (journey.has("sectionsViewed") && journey.get("sectionsViewed").isJsonArray()) {
            JsonArray arr = journey.getAsJsonArray("sectionsViewed");
            java.util.List<String> secs = new java.util.ArrayList<>();
            for (int i = 0; i < Math.min(arr.size(), 4); i++) {
                if (arr.get(i).isJsonPrimitive()) {
                    secs.add(arr.get(i).getAsString());
                }
            }
            if (!secs.isEmpty()) {
                parts.add("Xem: " + String.join(", ", secs));
            }
        }
        return parts.isEmpty() ? null : String.join(" • ", parts);
    }

    private static String truncate(String value, int maxLen) {
        if (value == null) return null;
        return value.length() <= maxLen ? value : value.substring(0, maxLen);
    }

    private static String defaultText(String value, String fallback) {
        return value != null ? value : fallback;
    }

    private static String buildZaloOrderNote(String note, String productName, Integer quantity, Long dealValueVnd) {
        if (productName == null && dealValueVnd == null) {
            return note;
        }
        StringBuilder sb = new StringBuilder();
        if (productName != null) {
            sb.append(productName);
            if (quantity != null) {
                sb.append(" x").append(quantity);
            }
        }
        if (dealValueVnd != null && dealValueVnd > 0) {
            if (!sb.isEmpty()) sb.append(" - ");
            sb.append(String.format("%,dđ", dealValueVnd));
        }
        if (note != null) {
            if (!sb.isEmpty()) sb.append(" | ");
            sb.append(note);
        }
        return sb.toString();
    }

    private static final class LeadRequest {
        @SerializedName("website_url")
        String websiteUrl;
        String fullName;
        String phone;
        String email;
        String note;
        @SerializedName("utm_source")
        String utmSource;
        @SerializedName("utm_medium")
        String utmMedium;
        @SerializedName("utm_campaign")
        String utmCampaign;
        @SerializedName("page_url")
        String pageUrl;
        String sessionId;
        String visitorId;
        JsonElement journey;
        @SerializedName(value = "productName", alternate = {"product_name"})
        String productName;
        @SerializedName(value = "quantity", alternate = {"qty"})
        Integer quantity;
        @SerializedName(value = "orderAmountVnd", alternate = {"order_amount_vnd", "dealValueVnd", "deal_value_vnd"})
        Long orderAmountVnd;
        @SerializedName(value = "shippingAddress", alternate = {"shipping_address", "address"})
        String shippingAddress;
    }

    private static final class ClientInfo {
        final int clientId;
        final String clientName;
        final String pageType;
        final String telegramBotToken;
        final String telegramChatId;
        final ZaloNotificationService.ClientConfig zaloConfig;

        ClientInfo(
                int clientId,
                String clientName,
                String pageType,
                String telegramBotToken,
                String telegramChatId,
                ZaloNotificationService.ClientConfig zaloConfig
        ) {
            this.clientId = clientId;
            this.clientName = clientName;
            this.pageType = pageType;
            this.telegramBotToken = telegramBotToken;
            this.telegramChatId = telegramChatId;
            this.zaloConfig = zaloConfig;
        }
    }

    private static final class ApiResponse {
        final boolean success;
        final String message;

        ApiResponse(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }
}
