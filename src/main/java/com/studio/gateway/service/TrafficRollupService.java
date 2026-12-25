package com.studio.gateway.service;

import com.studio.gateway.config.DBContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Periodically aggregates raw page_traffic events into daily_traffic_stats
 * and prunes raw event rows older than the configured retention window.
 */
public final class TrafficRollupService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TrafficRollupService.class);
    private static final TrafficRollupService INSTANCE = new TrafficRollupService();

    public static final int DEFAULT_RETENTION_DAYS = 90;
    private static final int INITIAL_DELAY_SECONDS = 30;
    private static final int INTERVAL_HOURS = 6;
    private static final int PRUNE_BATCH_SIZE = 5000;

    private static final String ROLLUP_SQL = """
            INSERT INTO daily_traffic_stats (
                client_id, stat_date, page_views, unique_visitors,
                cta_clicks, form_starts, outbound_clicks, total_events,
                desktop_events, mobile_events, tablet_events
            )
            SELECT
                client_id,
                DATE(created_at) AS stat_date,
                SUM(CASE WHEN event_type = 'PAGE_VIEW' THEN 1 ELSE 0 END) AS page_views,
                COUNT(DISTINCT visitor_hash) AS unique_visitors,
                SUM(CASE WHEN event_type = 'CTA_CLICK' THEN 1 ELSE 0 END) AS cta_clicks,
                SUM(CASE WHEN event_type = 'FORM_START' THEN 1 ELSE 0 END) AS form_starts,
                SUM(CASE WHEN event_type = 'OUTBOUND_CLICK' THEN 1 ELSE 0 END) AS outbound_clicks,
                COUNT(*) AS total_events,
                SUM(CASE WHEN device_type = 'DESKTOP' THEN 1 ELSE 0 END) AS desktop_events,
                SUM(CASE WHEN device_type = 'MOBILE' THEN 1 ELSE 0 END) AS mobile_events,
                SUM(CASE WHEN device_type = 'TABLET' THEN 1 ELSE 0 END) AS tablet_events
            FROM page_traffic
            GROUP BY client_id, DATE(created_at)
            ON DUPLICATE KEY UPDATE
                page_views = VALUES(page_views),
                unique_visitors = VALUES(unique_visitors),
                cta_clicks = VALUES(cta_clicks),
                form_starts = VALUES(form_starts),
                outbound_clicks = VALUES(outbound_clicks),
                total_events = VALUES(total_events),
                desktop_events = VALUES(desktop_events),
                mobile_events = VALUES(mobile_events),
                tablet_events = VALUES(tablet_events)
            """;

    private static final String PRUNE_SQL = """
            DELETE FROM page_traffic
            WHERE created_at < TIMESTAMPADD(DAY, -?, NOW())
            LIMIT ?
            """;

    public record RollupResult(int upsertedDays, int prunedRows) {}

    private final AtomicBoolean running = new AtomicBoolean(false);
    private ScheduledExecutorService scheduler;

    private TrafficRollupService() {}

    public static TrafficRollupService getInstance() {
        return INSTANCE;
    }

    public synchronized void start() {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "traffic-rollup-worker");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleWithFixedDelay(this::runScheduledTick, INITIAL_DELAY_SECONDS,
                TimeUnit.HOURS.toSeconds(INTERVAL_HOURS), TimeUnit.SECONDS);
        LOGGER.info("Started TrafficRollupService (interval={}h, retention={}d).",
                INTERVAL_HOURS, DEFAULT_RETENTION_DAYS);
    }

    public synchronized void shutdown() {
        if (!running.compareAndSet(true, false)) {
            return;
        }
        if (scheduler != null) {
            scheduler.shutdownNow();
            try {
                scheduler.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
            scheduler = null;
        }
        LOGGER.info("Stopped TrafficRollupService.");
    }

    private void runScheduledTick() {
        try {
            rollupAndPrune(DEFAULT_RETENTION_DAYS);
        } catch (Exception ex) {
            LOGGER.warn("Scheduled traffic rollup/prune tick failed: {}", ex.getMessage(), ex);
        }
    }

    /**
     * Aggregates raw page_traffic events into daily_traffic_stats and deletes raw rows
     * older than {@code retentionDays} in bounded batches.
     */
    public RollupResult rollupAndPrune(int retentionDays) throws SQLException {
        int safeRetention = Math.max(7, retentionDays);
        int upsertedDays;
        int prunedRows = 0;

        try (Connection conn = DBContext.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(ROLLUP_SQL)) {
                upsertedDays = ps.executeUpdate();
            }

            try (PreparedStatement del = conn.prepareStatement(PRUNE_SQL)) {
                while (true) {
                    del.setInt(1, safeRetention);
                    del.setInt(2, PRUNE_BATCH_SIZE);
                    int deleted = del.executeUpdate();
                    prunedRows += deleted;
                    if (deleted < PRUNE_BATCH_SIZE) {
                        break;
                    }
                }
            }
        }

        if (upsertedDays > 0 || prunedRows > 0) {
            LOGGER.info("Traffic rollup completed: upserted={} day-rows, pruned={} raw rows (retention={}d).",
                    upsertedDays, prunedRows, safeRetention);
        }
        return new RollupResult(upsertedDays, prunedRows);
    }
}
