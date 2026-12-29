package com.studio.gateway.config;

import com.studio.gateway.service.LeadPoolSyncService;
import com.studio.gateway.service.NotificationOutboxService;
import com.studio.gateway.service.PortfolioSeedData;
import com.studio.gateway.service.RealtimeEventBus;
import com.studio.gateway.service.TrafficRollupService;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Runs idempotent Admin Cockpit schema checks and default admin seeding once at application startup,
 * and closes the HikariCP pool cleanly on shutdown.
 */
@WebListener
public class AdminSchemaInitializer implements ServletContextListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminSchemaInitializer.class);
    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);

    public static final String LANDING_STUDIO_CLIENT_KEY = "sk_live_3bbf22e8c9cee5645bc466c5";
    public static final String LANDING_STUDIO_DOMAIN = "https://landingstudio.info.vn/";
    public static final String LANDING_STUDIO_ORIGIN = "https://landingstudio.info.vn";
    public static final String LANDING_STUDIO_PROJECT_CODE = "LS-CORE-001";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            initializeSchema();
            NotificationOutboxService.getInstance().start();
            TrafficRollupService.getInstance().start();
            LeadPoolSyncService.getInstance().start();
        } catch (SQLException ex) {
            LOGGER.error("Failed to initialize Admin Cockpit database schema at startup", ex);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        INITIALIZED.set(false);
        LeadPoolSyncService.getInstance().shutdown();
        TrafficRollupService.getInstance().shutdown();
        NotificationOutboxService.getInstance().shutdown();
        RealtimeEventBus.getInstance().shutdown();
        DBContext.shutdown();
    }

    /**
     * Ensures required Admin Cockpit tables, columns, and default admin account exist.
     */
    public static void initializeSchema() throws SQLException {
        if (!INITIALIZED.compareAndSet(false, true)) {
            return;
        }
        try (Connection conn = DBContext.getConnection()) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS page_traffic (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            client_id INT NOT NULL,
                            visitor_hash VARCHAR(64) NOT NULL,
                            event_type VARCHAR(20) NOT NULL DEFAULT 'PAGE_VIEW',
                            utm_source VARCHAR(100) NULL,
                            utm_medium VARCHAR(100) NULL,
                            utm_campaign VARCHAR(100) NULL,
                            device_type VARCHAR(20) NOT NULL DEFAULT 'DESKTOP',
                            referrer VARCHAR(255) NULL,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            INDEX idx_page_traffic_client_created (client_id, created_at),
                            INDEX idx_page_traffic_client_visitor (client_id, visitor_hash),
                            CONSTRAINT fk_page_traffic_client FOREIGN KEY (client_id) REFERENCES clients(client_id) ON DELETE CASCADE
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                        """);

                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS users (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            username VARCHAR(100) NOT NULL UNIQUE,
                            full_name VARCHAR(150) NOT NULL,
                            email VARCHAR(255) NULL,
                            password_hash VARCHAR(255) NOT NULL,
                            role ENUM('ADMIN', 'CLIENT') NOT NULL DEFAULT 'CLIENT',
                            is_active BOOLEAN NOT NULL DEFAULT TRUE,
                            last_login_at TIMESTAMP NULL,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                        """);

                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS user_landing_pages (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            user_id BIGINT NOT NULL,
                            landing_page_id INT NOT NULL,
                            assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            UNIQUE KEY uk_user_landing_page (user_id, landing_page_id),
                            CONSTRAINT fk_ulp_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                            CONSTRAINT fk_ulp_page FOREIGN KEY (landing_page_id) REFERENCES clients(client_id) ON DELETE CASCADE
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                        """);

                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS password_reset_tokens (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            user_id BIGINT NOT NULL,
                            otp_code VARCHAR(10) NOT NULL,
                            expires_at TIMESTAMP NOT NULL,
                            is_used BOOLEAN NOT NULL DEFAULT FALSE,
                            attempt_count INT NOT NULL DEFAULT 0,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            INDEX idx_prt_user_active (user_id, is_used, expires_at),
                            CONSTRAINT fk_prt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                        """);

                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS service_packages (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            package_type ENUM('DESIGN', 'CARE') NOT NULL DEFAULT 'DESIGN',
                            name_vi VARCHAR(150) NOT NULL,
                            name_en VARCHAR(150) NULL,
                            badge_vi VARCHAR(80) NULL,
                            badge_en VARCHAR(80) NULL,
                            delivery_time_vi VARCHAR(60) NULL,
                            delivery_time_en VARCHAR(60) NULL,
                            description_vi VARCHAR(400) NULL,
                            description_en VARCHAR(400) NULL,
                            price_vnd BIGINT NOT NULL DEFAULT 0,
                            yearly_price_vnd BIGINT NULL,
                            features_vi TEXT NOT NULL,
                            features_en TEXT NULL,
                            is_featured BOOLEAN NOT NULL DEFAULT FALSE,
                            is_active BOOLEAN NOT NULL DEFAULT TRUE,
                            sort_order INT NOT NULL DEFAULT 0,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            INDEX idx_service_packages_type_order (package_type, is_active, sort_order, id)
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                        """);
                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS page_sessions (
                            session_id VARCHAR(64) PRIMARY KEY,
                            client_id INT NOT NULL,
                            visitor_id VARCHAR(64) NOT NULL,
                            visitor_hash VARCHAR(64) NOT NULL,
                            is_returning TINYINT(1) NOT NULL DEFAULT 0,
                            utm_source VARCHAR(100) NULL,
                            utm_medium VARCHAR(100) NULL,
                            utm_campaign VARCHAR(100) NULL,
                            referrer VARCHAR(255) NULL,
                            landing_url VARCHAR(500) NULL,
                            device_type VARCHAR(20) NOT NULL DEFAULT 'DESKTOP',
                            browser VARCHAR(40) NULL,
                            os VARCHAR(30) NULL,
                            engaged_seconds INT NOT NULL DEFAULT 0,
                            max_scroll_pct TINYINT NOT NULL DEFAULT 0,
                            sections_viewed TEXT NULL,
                            cta_clicks INT NOT NULL DEFAULT 0,
                            form_started TINYINT(1) NOT NULL DEFAULT 0,
                            has_lead TINYINT(1) NOT NULL DEFAULT 0,
                            is_engaged TINYINT(1) NOT NULL DEFAULT 0,
                            started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            last_seen_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            INDEX idx_ps_client_started (client_id, started_at),
                            INDEX idx_ps_client_lastseen (client_id, last_seen_at),
                            INDEX idx_ps_client_visitor (client_id, visitor_id),
                            CONSTRAINT fk_ps_client FOREIGN KEY (client_id) REFERENCES clients(client_id) ON DELETE CASCADE
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                        """);

                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS campaign_ad_spend (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            client_id INT NOT NULL,
                            spend_date DATE NOT NULL,
                            utm_source VARCHAR(100) NOT NULL DEFAULT 'ALL',
                            utm_campaign VARCHAR(100) NOT NULL DEFAULT '',
                            amount_vnd BIGINT NOT NULL DEFAULT 0,
                            note VARCHAR(255) NULL,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            INDEX idx_cas_client_date (client_id, spend_date),
                            CONSTRAINT fk_cas_client FOREIGN KEY (client_id) REFERENCES clients(client_id) ON DELETE CASCADE
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                        """);

                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS notification_outbox (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            channel VARCHAR(24) NOT NULL,
                            event_type VARCHAR(40) NOT NULL,
                            client_id INT NULL,
                            lead_id BIGINT NULL,
                            dedupe_key VARCHAR(120) NULL,
                            payload_json MEDIUMTEXT NOT NULL,
                            status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
                            attempt_count INT NOT NULL DEFAULT 0,
                            max_attempts INT NOT NULL DEFAULT 6,
                            next_attempt_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            expires_at TIMESTAMP NULL,
                            locked_by VARCHAR(64) NULL,
                            locked_at TIMESTAMP NULL,
                            last_error VARCHAR(500) NULL,
                            sent_at TIMESTAMP NULL,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            UNIQUE KEY uk_no_dedupe (dedupe_key),
                            INDEX idx_no_status_next (status, next_attempt_at, id),
                            INDEX idx_no_client_created (client_id, created_at),
                            INDEX idx_no_lead (lead_id)
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                        """);

                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS daily_traffic_stats (
                            client_id INT NOT NULL,
                            stat_date DATE NOT NULL,
                            page_views INT NOT NULL DEFAULT 0,
                            unique_visitors INT NOT NULL DEFAULT 0,
                            cta_clicks INT NOT NULL DEFAULT 0,
                            form_starts INT NOT NULL DEFAULT 0,
                            outbound_clicks INT NOT NULL DEFAULT 0,
                            total_events INT NOT NULL DEFAULT 0,
                            desktop_events INT NOT NULL DEFAULT 0,
                            mobile_events INT NOT NULL DEFAULT 0,
                            tablet_events INT NOT NULL DEFAULT 0,
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            PRIMARY KEY (client_id, stat_date),
                            INDEX idx_dts_date (stat_date),
                            CONSTRAINT fk_dts_client FOREIGN KEY (client_id) REFERENCES clients(client_id) ON DELETE CASCADE
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                        """);

                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS studio_projects (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            project_code VARCHAR(32) NOT NULL UNIQUE,
                            client_id INT NULL,
                            source_lead_id BIGINT NULL,
                            package_id BIGINT NULL,
                            customer_name VARCHAR(150) NOT NULL,
                            customer_phone VARCHAR(30) NULL,
                            customer_contact VARCHAR(150) NULL,
                            project_name VARCHAR(200) NOT NULL,
                            package_name VARCHAR(150) NULL,
                            stage ENUM('NEW','BRIEFING','DESIGN','DEV','REVIEW','LAUNCHED','MAINTENANCE','CANCELLED') NOT NULL DEFAULT 'NEW',
                            progress_pct TINYINT NOT NULL DEFAULT 0,
                            start_date DATE NULL,
                            due_date DATE NULL,
                            delivered_at DATE NULL,
                            demo_url VARCHAR(500) NULL,
                            live_url VARCHAR(500) NULL,
                            contract_value_vnd BIGINT NOT NULL DEFAULT 0,
                            deposit_target_vnd BIGINT NOT NULL DEFAULT 0,
                            maintenance_fee_vnd BIGINT NOT NULL DEFAULT 0,
                            notes TEXT NULL,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            INDEX idx_sp_stage_due (stage, due_date),
                            INDEX idx_sp_client (client_id),
                            INDEX idx_sp_lead (source_lead_id),
                            CONSTRAINT fk_sp_client FOREIGN KEY (client_id) REFERENCES clients(client_id) ON DELETE SET NULL,
                            CONSTRAINT fk_sp_lead FOREIGN KEY (source_lead_id) REFERENCES leads(lead_id) ON DELETE SET NULL,
                            CONSTRAINT fk_sp_package FOREIGN KEY (package_id) REFERENCES service_packages(id) ON DELETE SET NULL
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                        """);

                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS studio_project_milestones (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            project_id BIGINT NOT NULL,
                            title VARCHAR(180) NOT NULL,
                            sort_order INT NOT NULL DEFAULT 0,
                            is_done BOOLEAN NOT NULL DEFAULT FALSE,
                            due_date DATE NULL,
                            done_at TIMESTAMP NULL,
                            note VARCHAR(300) NULL,
                            INDEX idx_spm_project_order (project_id, sort_order, id),
                            CONSTRAINT fk_spm_project FOREIGN KEY (project_id) REFERENCES studio_projects(id) ON DELETE CASCADE
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                        """);

                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS studio_cashflow_entries (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            project_id BIGINT NULL,
                            entry_type ENUM('INCOME','EXPENSE') NOT NULL,
                            category VARCHAR(40) NOT NULL,
                            title VARCHAR(200) NOT NULL,
                            amount_vnd BIGINT NOT NULL,
                            entry_date DATE NOT NULL,
                            payment_method VARCHAR(30) NOT NULL DEFAULT 'BANK_TRANSFER',
                            status ENUM('PAID','PLANNED') NOT NULL DEFAULT 'PAID',
                            counterparty VARCHAR(150) NULL,
                            note VARCHAR(500) NULL,
                            created_by BIGINT NULL,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            INDEX idx_sce_date_type_status (entry_date, entry_type, status),
                            INDEX idx_sce_project (project_id),
                            INDEX idx_sce_category (category),
                            CONSTRAINT fk_sce_project FOREIGN KEY (project_id) REFERENCES studio_projects(id) ON DELETE SET NULL,
                            CONSTRAINT fk_sce_user FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                        """);

                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS portfolio_resumes (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            slug VARCHAR(80) NOT NULL UNIQUE,
                            title VARCHAR(160) NOT NULL,
                            target_role VARCHAR(160) NULL,
                            default_lang VARCHAR(8) NOT NULL DEFAULT 'en',
                            density VARCHAR(20) NOT NULL DEFAULT 'standard',
                            is_default BOOLEAN NOT NULL DEFAULT FALSE,
                            is_public BOOLEAN NOT NULL DEFAULT TRUE,
                            data_json MEDIUMTEXT NOT NULL,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            INDEX idx_pr_default_public (is_default, is_public)
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                        """);

                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS portfolio_projects (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            slug VARCHAR(100) NOT NULL UNIQUE,
                            category VARCHAR(40) NOT NULL DEFAULT 'FINTECH_BA',
                            is_featured BOOLEAN NOT NULL DEFAULT FALSE,
                            is_published BOOLEAN NOT NULL DEFAULT TRUE,
                            sort_order INT NOT NULL DEFAULT 0,
                            data_json MEDIUMTEXT NOT NULL,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            INDEX idx_pp_pub_order (is_published, is_featured, sort_order, id)
                        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                        """);
            }

            ensureColumn(conn, "page_traffic", "page_url", "VARCHAR(500) NULL");
            ensureColumn(conn, "page_traffic", "ip_address", "VARCHAR(64) NULL");
            ensureColumn(conn, "page_traffic", "session_id", "VARCHAR(64) NULL");
            ensureColumn(conn, "page_traffic", "visitor_id", "VARCHAR(64) NULL");
            ensureColumn(conn, "page_traffic", "section_id", "VARCHAR(100) NULL");
            ensureColumn(conn, "page_traffic", "element_label", "VARCHAR(160) NULL");
            ensureColumn(conn, "page_traffic", "metric_value", "INT NULL");
            ensureColumn(conn, "page_traffic", "browser", "VARCHAR(40) NULL");
            ensureColumn(conn, "page_traffic", "os", "VARCHAR(30) NULL");
            ensureColumn(conn, "page_traffic", "is_returning", "TINYINT(1) NOT NULL DEFAULT 0");

            ensureIndex(conn, "page_traffic", "idx_page_traffic_client_event_created",
                    "CREATE INDEX idx_page_traffic_client_event_created ON page_traffic (client_id, event_type, created_at)");
            ensureIndex(conn, "page_traffic", "idx_page_traffic_session",
                    "CREATE INDEX idx_page_traffic_session ON page_traffic (session_id)");

            ensureColumn(conn, "clients", "zalo_app_id", "VARCHAR(100) NULL");
            ensureColumn(conn, "clients", "zalo_secret_key", "VARCHAR(255) NULL");
            ensureColumn(conn, "clients", "zalo_access_token", "TEXT NULL");
            ensureColumn(conn, "clients", "zalo_refresh_token", "TEXT NULL");
            ensureColumn(conn, "clients", "zalo_recipient_id", "VARCHAR(100) NULL");
            ensureColumn(conn, "clients", "zalo_webhook_url", "VARCHAR(500) NULL");
            ensureColumn(conn, "users", "email", "VARCHAR(255) NULL");
            ensureColumn(conn, "clients", "domain_url", "VARCHAR(255) NULL");
            ensureColumn(conn, "clients", "care_plan", "VARCHAR(30) NOT NULL DEFAULT 'NONE'");
            ensureColumn(conn, "clients", "plan_expires_at", "DATE NULL");
            ensureColumn(conn, "clients", "status", "VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'");
            ensureColumn(conn, "clients", "page_type", "VARCHAR(20) NOT NULL DEFAULT 'LEAD_GEN'");

            ensureColumn(conn, "page_sessions", "outbound_clicks", "INT NOT NULL DEFAULT 0");

            ensureColumn(conn, "leads", "status", "VARCHAR(20) NOT NULL DEFAULT 'NEW'");
            ensureColumn(conn, "leads", "admin_note", "TEXT NULL");
            ensureColumn(conn, "leads", "session_id", "VARCHAR(64) NULL");
            ensureColumn(conn, "leads", "visitor_id", "VARCHAR(64) NULL");
            ensureColumn(conn, "leads", "journey_json", "TEXT NULL");
            ensureColumn(conn, "leads", "deal_value_vnd", "BIGINT NULL");
            ensureColumn(conn, "leads", "product_name", "VARCHAR(200) NULL");
            ensureColumn(conn, "leads", "quantity", "INT NULL");
            ensureColumn(conn, "leads", "shipping_address", "VARCHAR(400) NULL");
            ensureColumn(conn, "leads", "contacted_at", "TIMESTAMP NULL");
            ensureColumn(conn, "leads", "converted_at", "TIMESTAMP NULL");
            ensureColumn(conn, "leads", "external_event_id", "VARCHAR(64) NULL");

            dropIndexIfExists(conn, "leads", "IX_Leads_Client_Created");
            ensureIndex(conn, "leads", "idx_leads_client_created_status",
                    "CREATE INDEX idx_leads_client_created_status ON leads (client_id, created_at DESC, status)");
            ensureIndex(conn, "leads", "uk_leads_external_event_id",
                    "CREATE UNIQUE INDEX uk_leads_external_event_id ON leads (external_event_id)");
            ensureIndex(conn, "users", "idx_users_email",
                    "CREATE INDEX idx_users_email ON users (email)");

            deduplicateCampaignAdSpend(conn);
            ensureIndex(conn, "campaign_ad_spend", "uk_cas_client_date_utm",
                    "CREATE UNIQUE INDEX uk_cas_client_date_utm ON campaign_ad_spend (client_id, spend_date, utm_source, utm_campaign)");

            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("""
                        UPDATE clients
                        SET status = CASE WHEN is_active = 1 THEN 'ACTIVE' ELSE 'PAUSED' END
                        WHERE status IS NULL OR status = ''
                        """);
                stmt.executeUpdate("""
                        UPDATE clients
                        SET is_active = CASE WHEN status = 'ACTIVE' THEN 1 ELSE 0 END
                        WHERE is_active <> CASE WHEN status = 'ACTIVE' THEN 1 ELSE 0 END
                        """);
                stmt.executeUpdate("""
                        UPDATE users
                        SET email = TRIM(username)
                        WHERE (email IS NULL OR TRIM(email) = '')
                          AND username LIKE '%@%.%'
                        """);
            }

            dropLegacyAdminUsersIfExists(conn);
            seedDefaultRbacAdminIfEmpty(conn);
            seedDefaultServicePackagesIfEmpty(conn);
            seedLandingStudioClientAndProjectIfMissing(conn);
            backfillLegacySessionsIfNeeded(conn);
            PortfolioSeedData.seedPortfolioClientIfMissing(conn);
            PortfolioSeedData.seedDefaultResumesIfEmpty(conn);
            PortfolioSeedData.seedDefaultProjectsIfEmpty(conn);
            LOGGER.info("Verified Admin Cockpit database schema, RBAC tables, packages, portfolio, and seed account.");
        } catch (SQLException ex) {
            INITIALIZED.set(false);
            throw ex;
        }
    }

    private static void ensureColumn(Connection conn, String tableName, String columnName, String columnDefinition)
            throws SQLException {
        String checkSql = """
                SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setString(1, tableName);
            ps.setString(2, columnName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return;
                }
            }
        }
        String alterSql = "ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + columnDefinition;
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(alterSql);
            LOGGER.info("Added missing column {}.{}", tableName, columnName);
        }
    }

    private static void ensureIndex(Connection conn, String tableName, String indexName, String createIndexSql)
            throws SQLException {
        String checkSql = """
                SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND INDEX_NAME = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setString(1, tableName);
            ps.setString(2, indexName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return;
                }
            }
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(createIndexSql);
            LOGGER.info("Created missing index {}.{}", tableName, indexName);
        }
    }

    private static void dropIndexIfExists(Connection conn, String tableName, String indexName)
            throws SQLException {
        String checkSql = """
                SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND INDEX_NAME = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setString(1, tableName);
            ps.setString(2, indexName);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || rs.getInt(1) == 0) {
                    return;
                }
            }
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("DROP INDEX " + indexName + " ON " + tableName);
            LOGGER.info("Dropped redundant index {}.{}", tableName, indexName);
        }
    }

    private static void deduplicateCampaignAdSpend(Connection conn) throws SQLException {
        String mergeSql = """
                UPDATE campaign_ad_spend t
                JOIN (
                    SELECT MIN(id) AS keep_id,
                           client_id, spend_date, utm_source, utm_campaign,
                           SUM(amount_vnd) AS total_amount
                    FROM campaign_ad_spend
                    GROUP BY client_id, spend_date, utm_source, utm_campaign
                    HAVING COUNT(*) > 1
                ) d ON t.id = d.keep_id
                SET t.amount_vnd = d.total_amount
                """;
        String deleteDupSql = """
                DELETE t
                FROM campaign_ad_spend t
                JOIN campaign_ad_spend k
                  ON t.client_id = k.client_id
                 AND t.spend_date = k.spend_date
                 AND t.utm_source = k.utm_source
                 AND t.utm_campaign = k.utm_campaign
                 AND t.id > k.id
                """;
        try (Statement stmt = conn.createStatement()) {
            int merged = stmt.executeUpdate(mergeSql);
            int deleted = stmt.executeUpdate(deleteDupSql);
            if (merged > 0 || deleted > 0) {
                LOGGER.info("Deduplicated campaign_ad_spend: merged={} group(s), deleted={} duplicate row(s).",
                        merged, deleted);
            }
        }
    }

    private static void backfillLegacySessionsIfNeeded(Connection conn) throws SQLException {
        long unlinkedCount = 0;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM page_traffic WHERE session_id IS NULL")) {
            if (rs.next()) {
                unlinkedCount = rs.getLong(1);
            }
        }
        if (unlinkedCount <= 0) {
            return;
        }

        String insertSessionsSql = """
                INSERT IGNORE INTO page_sessions (
                    session_id, client_id, visitor_id, visitor_hash, is_returning,
                    utm_source, utm_medium, utm_campaign, referrer, landing_url,
                    device_type, browser, os, engaged_seconds, max_scroll_pct,
                    cta_clicks, form_started, has_lead, is_engaged,
                    started_at, last_seen_at
                )
                SELECT
                    CONCAT('leg_', t.client_id, '_', LEFT(t.visitor_hash, 16), '_', DATE_FORMAT(MIN(t.created_at), '%Y%m%d')) AS session_id,
                    t.client_id,
                    COALESCE(NULLIF(MAX(t.visitor_id), ''), t.visitor_hash) AS visitor_id,
                    t.visitor_hash,
                    0,
                    MAX(t.utm_source),
                    MAX(t.utm_medium),
                    MAX(t.utm_campaign),
                    MAX(t.referrer),
                    MAX(t.page_url),
                    COALESCE(NULLIF(MAX(t.device_type), ''), 'DESKTOP'),
                    MAX(t.browser),
                    MAX(t.os),
                    CASE WHEN COUNT(*) > 1 THEN LEAST(120, (COUNT(*) - 1) * 10) ELSE 0 END,
                    CASE WHEN SUM(CASE WHEN t.event_type = 'CTA_CLICK' THEN 1 ELSE 0 END) > 0 THEN 50 ELSE 0 END,
                    SUM(CASE WHEN t.event_type = 'CTA_CLICK' THEN 1 ELSE 0 END),
                    0,
                    0,
                    CASE WHEN SUM(CASE WHEN t.event_type = 'CTA_CLICK' THEN 1 ELSE 0 END) > 0 OR COUNT(*) > 1 THEN 1 ELSE 0 END,
                    MIN(t.created_at),
                    MAX(t.created_at)
                FROM page_traffic t
                WHERE t.session_id IS NULL
                GROUP BY t.client_id, t.visitor_hash, DATE(t.created_at)
                """;
        try (Statement stmt = conn.createStatement()) {
            int inserted = stmt.executeUpdate(insertSessionsSql);
            stmt.executeUpdate("""
                    UPDATE page_traffic
                    SET session_id = CONCAT('leg_', client_id, '_', LEFT(visitor_hash, 16), '_', DATE_FORMAT(created_at, '%Y%m%d'))
                    WHERE session_id IS NULL
                    """);
            LOGGER.info("Backfilled {} legacy session(s) from {} page_traffic rows.", inserted, unlinkedCount);
        }
    }

    private static void dropLegacyAdminUsersIfExists(Connection conn) throws SQLException {
        boolean exists = false;
        String checkSql = """
                SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'admin_users'
                """;
        try (PreparedStatement ps = conn.prepareStatement(checkSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                exists = true;
            }
        }
        if (!exists) {
            return;
        }
        try (Statement stmt = conn.createStatement()) {
            int migrated = stmt.executeUpdate("""
                    INSERT IGNORE INTO users (username, full_name, password_hash, role, is_active, last_login_at, created_at)
                    SELECT username, full_name, password_hash, 'ADMIN', TRUE, last_login_at, created_at
                    FROM admin_users
                    """);
            stmt.execute("DROP TABLE admin_users");
            LOGGER.info("Migrated {} legacy admin account(s) to users and dropped legacy admin_users table.", migrated);
        }
    }

    private static void seedDefaultRbacAdminIfEmpty(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }
        String passwordHash = BCrypt.hashpw("Admin@123456", BCrypt.gensalt(12));
        String insertSql = "INSERT INTO users (username, full_name, password_hash, role, is_active) VALUES (?, ?, ?, 'ADMIN', TRUE)";
        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            ps.setString(1, "admin");
            ps.setString(2, "Quản trị viên landingstudio.");
            ps.setString(3, passwordHash);
            ps.executeUpdate();
            String msg = "[Landing Studio] Seeded default ADMIN user in `users`: username='admin', password='Admin@123456' (please change after first login).";
            LOGGER.info(msg);
            System.out.println(msg);
        }
    }

    private static void seedDefaultServicePackagesIfEmpty(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM service_packages")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String sql = """
                INSERT INTO service_packages (
                    package_type, name_vi, name_en, badge_vi, badge_en,
                    delivery_time_vi, delivery_time_en, description_vi, description_en,
                    price_vnd, yearly_price_vnd, features_vi, features_en,
                    is_featured, is_active, sort_order
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, TRUE, ?)
                """;

        Object[][] seeds = {
            {
                "DESIGN", "Studio Start", "Studio Start", null, null,
                "3 ngày", "3 days",
                "Ra mắt sản phẩm mới hoặc chạy thử chiến dịch nhanh.",
                "Launch a new offer or test a paid campaign quickly.",
                3900000L, null,
                "Thiết kế riêng gọn gàng, không dùng mẫu có sẵn\nForm đăng ký tự lọc số ảo, chặn spam\nGhi nhận rõ khách đến từ kênh quảng cáo nào\nLưu danh sách khách đăng ký trên hệ thống (không gửi báo cáo)\nBảo hành lỗi kỹ thuật 1 tháng",
                "Clean custom design built from scratch, never recycled templates\nLead form with automatic fake-number filtering and spam blocking\nTracks which ad channel every visitor came from\nStores verified inquiries in the system (no scheduled reports)\n1-month technical bug warranty",
                false, 1
            },
            {
                "DESIGN", "Studio Growth", "Studio Growth", "Phổ biến nhất", "Most Popular",
                "5 ngày", "5 days",
                "Doanh nghiệp chạy quảng cáo đều, cần ra đơn liên tục.",
                "Businesses running steady ads that need consistent inquiries.",
                6900000L, null,
                "Thiết kế riêng theo ngành, hiệu ứng cuộn mượt mà\nBáo khách đăng ký mới ngay về Zalo / Telegram\nLọc số ảo, phân loại khách từ Facebook, Google, TikTok\nTự động gửi báo cáo khách hàng theo ngày hoặc tuần\nTối ưu cấu trúc trang dễ lên tìm kiếm Google\nBảo hành lỗi kỹ thuật 2 tháng",
                "Industry-tailored layout with smooth scroll interactions\nInstant new-lead alerts pushed straight to Zalo / Telegram\nSpam filtering and source tagging for Facebook, Google, TikTok\nAutomated daily or weekly lead summary reports\nSEO-friendly page structure ready for Google indexing\n2-month technical bug warranty",
                true, 2
            },
            {
                "DESIGN", "Studio Signature", "Studio Signature", null, null,
                "7 ngày", "7 days",
                "Dự án bất động sản, thẩm mỹ, sự kiện hoặc thương hiệu lớn.",
                "Real estate, aesthetic clinics, events, or established brands.",
                11900000L, null,
                "Thiết kế độc bản toàn diện, hỗ trợ song ngữ Việt - Anh\nCấp quyền truy cập Landing Studio CRM (xem lượt truy cập, lọc khách & tự xuất Excel/PDF)\nQuản lý tập trung nhiều trang cho từng sản phẩm\nBáo khách đa kênh Zalo, Telegram và phần mềm bán hàng\nBảo hành lỗi kỹ thuật 3 tháng",
                "Flagship bespoke design with full Vietnamese and English support\nDirect Landing Studio CRM access (live traffic, lead filters & Excel/PDF export)\nCentralized management for multiple product landing pages\nMulti-channel alerts to Zalo, Telegram, and your sales CRM\n3-month technical bug warranty",
                false, 3
            },
            {
                "CARE", "Gói An Tâm", "Care Basic", null, null,
                "Tháng đầu: 0đ (miễn phí)", "First month: 0đ (free)",
                "Trang đã ổn định, chỉ cần duy trì chạy mượt và an toàn.",
                "Stable pages that just need smooth, secure upkeep.",
                490000L, 392000L,
                "Duy trì máy chủ ổn định, bảo mật 24/7\nSao lưu dữ liệu khách hàng định kỳ hàng tuần\nĐảm bảo form đăng ký và kênh nhận khách luôn thông suốt\nSửa chữ, hình ảnh, bảng giá 2 lần/tháng",
                "Stable server uptime and 24/7 security monitoring\nAutomated weekly backups of your lead database\nOngoing checks so forms and lead alerts never drop\nUp to 2 copy, photo, or pricing edits per month",
                false, 1
            },
            {
                "CARE", "Gói Đồng Hành", "Care Growth", "Khuyên dùng", "Recommended",
                "Tháng đầu: 500.000đ (đã trừ 490k)", "First month: 500,000đ (490k off)",
                "Thường xuyên đổi chương trình ưu đãi, khuyến mãi hàng tháng.",
                "Teams updating promos and seasonal offers every month.",
                990000L, 792000L,
                "Toàn bộ quyền lợi của Gói An Tâm\nĐổi banner, ưu đãi tối đa 8 lần/tháng (trong 4 giờ làm việc)\nTặng 1 trang nhân bản theo chiến dịch mới mỗi tháng\nTư vấn chỉnh sửa câu chữ để tăng tỷ lệ khách để lại số",
                "Everything included in Care Basic\nUp to 8 banner or promo updates per month (within 4 business hours)\n1 cloned campaign landing page included each month\nCopywriting adjustments to improve lead conversion rates",
                true, 2
            },
            {
                "CARE", "Gói Tăng Trưởng", "Care Scale", null, null,
                "Tháng đầu: 1.500.000đ (đã trừ 490k)", "First month: 1,500,000đ (490k off)",
                "Chạy ngân sách quảng cáo lớn quanh năm, cần tối ưu liên tục.",
                "Year-round heavy ad budgets needing ongoing optimization.",
                1990000L, 1592000L,
                "Toàn bộ quyền lợi của Gói Đồng Hành\nLàm mới giao diện theo từng mùa lễ, chiến dịch lớn\nThử nghiệm 2 phiên bản tiêu đề & nút bấm để chọn bản ra đơn tốt nhất\nHỗ trợ kỹ thuật ưu tiên trực tiếp 24/7",
                "Everything included in Care Growth\nSeasonal layout refreshes for holidays and flagship launches\nA/B test 2 headline and CTA variants to pick the top converter\nDirect 24/7 priority technical support",
                false, 3
            }
        };

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] row : seeds) {
                ps.setString(1, (String) row[0]);
                ps.setString(2, (String) row[1]);
                ps.setString(3, (String) row[2]);
                ps.setString(4, (String) row[3]);
                ps.setString(5, (String) row[4]);
                ps.setString(6, (String) row[5]);
                ps.setString(7, (String) row[6]);
                ps.setString(8, (String) row[7]);
                ps.setString(9, (String) row[8]);
                ps.setLong(10, (Long) row[9]);
                if (row[10] != null) {
                    ps.setLong(11, (Long) row[10]);
                } else {
                    ps.setNull(11, java.sql.Types.BIGINT);
                }
                ps.setString(12, (String) row[11]);
                ps.setString(13, (String) row[12]);
                ps.setBoolean(14, (Boolean) row[13]);
                ps.setInt(15, (Integer) row[14]);
                ps.addBatch();
            }
            ps.executeBatch();
            LOGGER.info("Seeded {} default pricing & care packages into service_packages.", seeds.length);
        }
    }

    private static void seedLandingStudioClientAndProjectIfMissing(Connection conn) throws SQLException {
        Integer clientId = null;
        String findClientSql = "SELECT client_id FROM clients WHERE api_key = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(findClientSql)) {
            ps.setString(1, LANDING_STUDIO_CLIENT_KEY);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    clientId = rs.getInt("client_id");
                }
            }
        }

        if (clientId == null) {
            String insertClientSql = """
                    INSERT INTO clients (
                        client_name, api_key, allowed_origin, domain_url, page_type, is_active, status
                    ) VALUES (?, ?, ?, ?, 'LEAD_GEN', 1, 'ACTIVE')
                    """;
            try (PreparedStatement ps = conn.prepareStatement(insertClientSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, "Landing Studio");
                ps.setString(2, LANDING_STUDIO_CLIENT_KEY);
                ps.setString(3, LANDING_STUDIO_ORIGIN);
                ps.setString(4, LANDING_STUDIO_DOMAIN);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        clientId = keys.getInt(1);
                    }
                }
            }
            LOGGER.info("Seeded core Landing Studio client (client_id={}).", clientId);
        }

        String findProjectSql = "SELECT id FROM studio_projects WHERE project_code = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(findProjectSql)) {
            ps.setString(1, LANDING_STUDIO_PROJECT_CODE);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }

        long projectId = 0L;
        String insertProjectSql = """
                INSERT INTO studio_projects (
                    project_code, client_id, customer_name, customer_phone, customer_contact,
                    project_name, package_name, stage, progress_pct, start_date, live_url,
                    contract_value_vnd, deposit_target_vnd, maintenance_fee_vnd, notes
                ) VALUES (?, ?, ?, ?, ?, ?, ?, 'MAINTENANCE', 25, CURDATE(), ?, 0, 0, 0, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(insertProjectSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, LANDING_STUDIO_PROJECT_CODE);
            if (clientId != null && clientId > 0) {
                ps.setInt(2, clientId);
            } else {
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            ps.setString(3, "Landing Studio (Nội bộ)");
            ps.setString(4, "0968293081");
            ps.setString(5, "contact@landingstudio.info.vn");
            ps.setString(6, "Landing Studio — Website chính thức (landingstudio.info.vn)");
            ps.setString(7, "Internal Flagship (Astro Static + CRM)");
            ps.setString(8, LANDING_STUDIO_DOMAIN);
            ps.setString(9, "Website chính của landingstudio.info.vn chạy Astro tĩnh 24/7 trên Cloudflare CDN; tracking lượt truy cập, phễu hành vi và leads qua API api.landingstudio.info.vn.");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    projectId = keys.getLong(1);
                }
            }
        }

        if (projectId > 0L) {
            String insertMilestoneSql = """
                    INSERT INTO studio_project_milestones (
                        project_id, title, sort_order, is_done, done_at
                    ) VALUES (?, ?, ?, ?, CASE WHEN ? = 1 THEN CURRENT_TIMESTAMP ELSE NULL END)
                    """;
            String[] titles = {
                    "Tách frontend Astro tĩnh lên Cloudflare & chặn index api.landingstudio.info.vn",
                    "Tối ưu On-page SEO: Title, Meta, OG Cover 1200x630, Favicon PNG & Schema Organization",
                    "Xác minh Google Search Console, nộp Sitemap & gắn GA4",
                    "Mở rộng trang dịch vụ theo ngành (/thiet-ke-landing-page-*) & Blog SEO"
            };
            try (PreparedStatement ps = conn.prepareStatement(insertMilestoneSql)) {
                for (int i = 0; i < titles.length; i++) {
                    boolean done = (i == 0);
                    ps.setLong(1, projectId);
                    ps.setString(2, titles[i]);
                    ps.setInt(3, i + 1);
                    ps.setBoolean(4, done);
                    ps.setInt(5, done ? 1 : 0);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            LOGGER.info("Seeded internal tracking project {} (id={}, client_id={}) with {} milestones.",
                    LANDING_STUDIO_PROJECT_CODE, projectId, clientId, titles.length);
        }
    }
}
