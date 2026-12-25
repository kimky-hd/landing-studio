-- Idempotent base schema for fresh MySQL 8.0 deployment (Docker entrypoint init).
-- Note: MySQL MUST be started with --lower-case-table-names=1 because some servlets query `Clients`
-- while AdminSchemaInitializer uses `clients`.
-- AdminSchemaInitializer.java automatically creates all remaining tables (admin_users, users,
-- user_landing_pages, password_reset_tokens, service_packages, page_traffic, page_sessions,
-- media_bookmarks, campaign_ad_spend) and seeds the default admin account on Tomcat startup.

CREATE DATABASE IF NOT EXISTS landingleadgateway
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE landingleadgateway;

CREATE TABLE IF NOT EXISTS clients (
    client_id INT AUTO_INCREMENT PRIMARY KEY,
    client_name VARCHAR(150) NOT NULL,
    api_key VARCHAR(128) NOT NULL UNIQUE,
    domain_url VARCHAR(255) NULL,
    allowed_origin VARCHAR(255) NULL,
    telegram_bot_token VARCHAR(255) NULL,
    telegram_chat_id VARCHAR(100) NULL,
    zalo_app_id VARCHAR(100) NULL,
    zalo_secret_key VARCHAR(255) NULL,
    zalo_access_token TEXT NULL,
    zalo_refresh_token TEXT NULL,
    zalo_recipient_id VARCHAR(100) NULL,
    zalo_webhook_url VARCHAR(500) NULL,
    care_plan VARCHAR(30) NOT NULL DEFAULT 'NONE',
    plan_expires_at DATE NULL,
    page_type VARCHAR(20) NOT NULL DEFAULT 'LEAD_GEN',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_clients_api_key (api_key),
    INDEX idx_clients_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS leads (
    lead_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    client_id INT NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    email VARCHAR(150) NULL,
    note TEXT NULL,
    utm_source VARCHAR(100) NULL,
    utm_medium VARCHAR(100) NULL,
    utm_campaign VARCHAR(100) NULL,
    page_url VARCHAR(500) NULL,
    ip_address VARCHAR(64) NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'NEW',
    admin_note TEXT NULL,
    session_id VARCHAR(64) NULL,
    visitor_id VARCHAR(64) NULL,
    journey_json TEXT NULL,
    product_name VARCHAR(200) NULL,
    quantity INT NULL,
    shipping_address VARCHAR(400) NULL,
    deal_value_vnd BIGINT NULL,
    contacted_at TIMESTAMP NULL,
    converted_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_leads_client_created (client_id, created_at),
    CONSTRAINT fk_leads_client FOREIGN KEY (client_id) REFERENCES clients(client_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
