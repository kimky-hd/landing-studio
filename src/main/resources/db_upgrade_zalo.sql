USE landingleadgateway;

ALTER TABLE Clients
    ADD COLUMN zalo_app_id VARCHAR(64) NULL AFTER telegram_chat_id,
    ADD COLUMN zalo_secret_key VARCHAR(128) NULL AFTER zalo_app_id,
    ADD COLUMN zalo_access_token TEXT NULL AFTER zalo_secret_key,
    ADD COLUMN zalo_refresh_token TEXT NULL AFTER zalo_access_token,
    ADD COLUMN zalo_recipient_id VARCHAR(64) NULL AFTER zalo_refresh_token,
    ADD COLUMN zalo_webhook_url VARCHAR(500) NULL AFTER zalo_recipient_id;
