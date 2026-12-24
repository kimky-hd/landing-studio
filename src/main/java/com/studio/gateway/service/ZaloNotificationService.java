package com.studio.gateway.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.studio.gateway.config.DBContext;
import com.studio.gateway.service.NotificationOutboxService.DeliveryOutcome;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * Dispatches asynchronous lead alerts via Zalo OA OpenAPI v3 (with automatic OAuth v4 token refresh)
 * and/or a configured Zalo Webhook URL.
 */
public final class ZaloNotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ZaloNotificationService.class);
    private static final Gson GSON = new Gson();

    private static final String ZALO_OA_MESSAGE_URL = "https://openapi.zalo.me/v3.0/oa/message/cs";
    private static final String ZALO_OA_REFRESH_URL = "https://oauth.zaloapp.com/v4/oa/access_token";
    private static final int ZALO_ERROR_TOKEN_EXPIRED = -216;

    private static final String SELECT_ZALO_CONFIG_SQL =
            "SELECT client_id, client_name, zalo_app_id, zalo_secret_key, zalo_access_token, "
                    + "zalo_refresh_token, zalo_recipient_id, zalo_webhook_url "
                    + "FROM Clients WHERE client_id = ? LIMIT 1";

    private static final String UPDATE_ZALO_TOKENS_SQL =
            "UPDATE Clients SET zalo_access_token = ?, zalo_refresh_token = ? WHERE client_id = ?";

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private ZaloNotificationService() {
    }

    /**
     * Sends lead notifications asynchronously via Zalo OA API v3 and/or Webhook URL.
     */
    public static void sendLeadAlertAsync(ClientConfig client, LeadData lead) {
        if (client == null || lead == null) {
            return;
        }

        CompletableFuture.runAsync(() -> {
            sendViaZaloOa(client, lead);
            sendViaWebhook(client, lead);
        });
    }

    /**
     * Dispatches a Zalo OA message synchronously by loading the latest tokens from Clients,
     * refreshing expired tokens (-216) when possible, and returning a retry-classified outcome.
     */
    public static DeliveryOutcome sendOaAlertSync(int clientId, LeadData lead) {
        if (clientId <= 0 || lead == null) {
            return DeliveryOutcome.permanent(0, "Missing clientId or lead data for Zalo OA");
        }
        ClientConfig client;
        try {
            client = loadClientConfig(clientId);
        } catch (SQLException ex) {
            return DeliveryOutcome.retryable(0, "DB error loading Zalo config: " + ex.getMessage());
        }
        if (client == null) {
            return DeliveryOutcome.permanent(0, "Client not found for clientId=" + clientId);
        }
        return sendViaZaloOaInternal(client, lead);
    }

    /**
     * Dispatches a lead payload synchronously to a Zalo Webhook URL and classifies the outcome.
     */
    public static DeliveryOutcome sendWebhookSync(int clientId, String clientName, String webhookUrl, LeadData lead) {
        if (isBlank(webhookUrl) || lead == null) {
            return DeliveryOutcome.permanent(0, "Missing webhookUrl or lead data");
        }
        try {
            JsonObject payload = new JsonObject();
            payload.addProperty("client_name", defaultText(clientName, ""));
            payload.addProperty("full_name", defaultText(lead.fullName, ""));
            payload.addProperty("phone", defaultText(lead.phone, ""));
            payload.addProperty("note", defaultText(lead.note, ""));
            payload.addProperty("utm_source", defaultText(lead.utmSource, ""));
            payload.addProperty("utm_campaign", defaultText(lead.utmCampaign, ""));
            payload.addProperty("created_at", defaultText(lead.createdAt, ""));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(webhookUrl.trim()))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(payload), StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            int status = response.statusCode();
            if (status >= 200 && status < 300) {
                return DeliveryOutcome.sent();
            }
            if (status == 408 || status == 429 || status >= 500) {
                return DeliveryOutcome.retryable(status, response.body());
            }
            return DeliveryOutcome.permanent(status, response.body());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return DeliveryOutcome.retryable(0, "Interrupted while sending Zalo webhook");
        } catch (IOException ex) {
            return DeliveryOutcome.retryable(0, ex.getClass().getSimpleName() + ": " + ex.getMessage());
        } catch (RuntimeException ex) {
            return DeliveryOutcome.permanent(0, ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    private static ClientConfig loadClientConfig(int clientId) throws SQLException {
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ZALO_CONFIG_SQL)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new ClientConfig(
                        rs.getInt("client_id"),
                        rs.getString("client_name"),
                        rs.getString("zalo_app_id"),
                        rs.getString("zalo_secret_key"),
                        rs.getString("zalo_access_token"),
                        rs.getString("zalo_refresh_token"),
                        rs.getString("zalo_recipient_id"),
                        rs.getString("zalo_webhook_url")
                );
            }
        }
    }

    private static void sendViaZaloOa(ClientConfig client, LeadData lead) {
        if (isBlank(client.zaloAccessToken) || isBlank(client.zaloRecipientId)) {
            return;
        }
        DeliveryOutcome outcome = sendViaZaloOaInternal(client, lead);
        if (outcome.status != DeliveryOutcome.Status.SENT) {
            LOGGER.warn("Zalo OA message failed for clientId={}, outcome={}, error={}",
                    client.clientId, outcome.status, outcome.errorMessage);
        }
    }

    private static DeliveryOutcome sendViaZaloOaInternal(ClientConfig client, LeadData lead) {
        if (isBlank(client.zaloAccessToken) || isBlank(client.zaloRecipientId)) {
            return DeliveryOutcome.permanent(0, "Missing Zalo OA access_token or recipient_id");
        }

        try {
            String messageText = buildOaMessageText(client, lead);
            ZaloSendResult firstAttempt = postOaMessage(client.zaloAccessToken.trim(), client.zaloRecipientId.trim(), messageText);

            if (firstAttempt.errorCode == 0) {
                return DeliveryOutcome.sent();
            }

            if (firstAttempt.errorCode == ZALO_ERROR_TOKEN_EXPIRED && canRefreshToken(client)) {
                LOGGER.info("Zalo OA access token expired (-216) for clientId={}; refreshing token...", client.clientId);
                TokenPair newTokens = refreshZaloToken(client);
                if (newTokens == null) {
                    return DeliveryOutcome.retryable(0, "Failed to refresh expired Zalo OA token");
                }
                persistTokens(client.clientId, newTokens.accessToken, newTokens.refreshToken);
                ZaloSendResult retryAttempt = postOaMessage(
                        newTokens.accessToken,
                        client.zaloRecipientId.trim(),
                        messageText
                );
                if (retryAttempt.errorCode == 0) {
                    return DeliveryOutcome.sent();
                }
                return classifyZaloResult(retryAttempt);
            }
            return classifyZaloResult(firstAttempt);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return DeliveryOutcome.retryable(0, "Interrupted while sending Zalo OA alert");
        } catch (IOException ex) {
            return DeliveryOutcome.retryable(0, ex.getClass().getSimpleName() + ": " + ex.getMessage());
        } catch (Exception ex) {
            LOGGER.error("Unexpected error while sending Zalo OA notification for clientId={}", client.clientId, ex);
            return DeliveryOutcome.retryable(0, ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    private static DeliveryOutcome classifyZaloResult(ZaloSendResult result) {
        if (result.httpStatus == 408 || result.httpStatus == 429 || result.httpStatus >= 500) {
            return DeliveryOutcome.retryable(result.httpStatus, "error=" + result.errorCode + " " + result.rawBody);
        }
        if (result.errorCode == ZALO_ERROR_TOKEN_EXPIRED || result.errorCode == -1) {
            return DeliveryOutcome.retryable(result.httpStatus, "error=" + result.errorCode + " " + result.rawBody);
        }
        return DeliveryOutcome.permanent(result.httpStatus, "error=" + result.errorCode + " " + result.rawBody);
    }

    private static ZaloSendResult postOaMessage(String accessToken, String recipientId, String messageText)
            throws Exception {
        JsonObject recipient = new JsonObject();
        recipient.addProperty("user_id", recipientId);

        JsonObject message = new JsonObject();
        message.addProperty("text", messageText);

        JsonObject body = new JsonObject();
        body.add("recipient", recipient);
        body.add("message", message);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ZALO_OA_MESSAGE_URL))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("access_token", accessToken)
                .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(body), StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        String respBody = response.body();

        int errorCode = -1;
        if (!isBlank(respBody)) {
            JsonObject json = JsonParser.parseString(respBody).getAsJsonObject();
            if (json.has("error") && !json.get("error").isJsonNull()) {
                errorCode = json.get("error").getAsInt();
            } else if (response.statusCode() >= 200 && response.statusCode() < 300) {
                errorCode = 0;
            }
        }
        return new ZaloSendResult(errorCode, response.statusCode(), respBody);
    }

    private static TokenPair refreshZaloToken(ClientConfig client) throws Exception {
        String formBody = "refresh_token=" + urlEncode(client.zaloRefreshToken.trim())
                + "&app_id=" + urlEncode(client.zaloAppId.trim())
                + "&grant_type=refresh_token";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ZALO_OA_REFRESH_URL))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("secret_key", client.zaloSecretKey.trim())
                .POST(HttpRequest.BodyPublishers.ofString(formBody, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        String respBody = response.body();

        if (response.statusCode() < 200 || response.statusCode() >= 300 || isBlank(respBody)) {
            LOGGER.warn("Zalo OAuth refresh returned status {} for clientId={}: {}",
                    response.statusCode(), client.clientId, respBody);
            return null;
        }

        JsonObject json = JsonParser.parseString(respBody).getAsJsonObject();
        String newAccessToken = getJsonString(json, "access_token");
        if (isBlank(newAccessToken)) {
            LOGGER.warn("Zalo OAuth refresh did not return access_token for clientId={}: {}", client.clientId, respBody);
            return null;
        }

        String newRefreshToken = getJsonString(json, "refresh_token");
        if (isBlank(newRefreshToken)) {
            newRefreshToken = client.zaloRefreshToken.trim();
        }
        return new TokenPair(newAccessToken, newRefreshToken);
    }

    private static void persistTokens(int clientId, String accessToken, String refreshToken) {
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_ZALO_TOKENS_SQL)) {
            ps.setString(1, accessToken);
            ps.setString(2, refreshToken);
            ps.setInt(3, clientId);
            ps.executeUpdate();
            LOGGER.info("Persisted refreshed Zalo OA tokens for clientId={}", clientId);
        } catch (SQLException ex) {
            LOGGER.error("Failed to update refreshed Zalo OA tokens for clientId={}", clientId, ex);
        }
    }

    private static void sendViaWebhook(ClientConfig client, LeadData lead) {
        if (isBlank(client.zaloWebhookUrl)) {
            return;
        }
        DeliveryOutcome outcome = sendWebhookSync(client.clientId, client.clientName, client.zaloWebhookUrl, lead);
        if (outcome.status != DeliveryOutcome.Status.SENT) {
            LOGGER.warn("Zalo webhook failed for clientId={}, outcome={}, error={}",
                    client.clientId, outcome.status, outcome.errorMessage);
        }
    }

    private static String buildOaMessageText(ClientConfig client, LeadData lead) {
        return "🔥 LEAD MỚI - " + defaultText(client.clientName, "Landing Studio") + "\n"
                + "👤 Khách: " + defaultText(lead.fullName, "-") + "\n"
                + "📞 SĐT: " + defaultText(lead.phone, "-") + "\n"
                + "📝 Nhu cầu: " + defaultText(lead.note, "Không có") + "\n"
                + "📊 Nguồn: " + defaultText(lead.utmSource, "Direct");
    }

    private static boolean canRefreshToken(ClientConfig client) {
        return !isBlank(client.zaloAppId)
                && !isBlank(client.zaloSecretKey)
                && !isBlank(client.zaloRefreshToken);
    }

    private static String getJsonString(JsonObject obj, String member) {
        if (obj == null || !obj.has(member) || obj.get(member).isJsonNull()) {
            return null;
        }
        return obj.get(member).getAsString();
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String defaultText(String value, String fallback) {
        return isBlank(value) ? fallback : value.trim();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public static final class ClientConfig {
        public final int clientId;
        public final String clientName;
        public final String zaloAppId;
        public final String zaloSecretKey;
        public final String zaloAccessToken;
        public final String zaloRefreshToken;
        public final String zaloRecipientId;
        public final String zaloWebhookUrl;

        public ClientConfig(
                int clientId,
                String clientName,
                String zaloAppId,
                String zaloSecretKey,
                String zaloAccessToken,
                String zaloRefreshToken,
                String zaloRecipientId,
                String zaloWebhookUrl
        ) {
            this.clientId = clientId;
            this.clientName = clientName;
            this.zaloAppId = zaloAppId;
            this.zaloSecretKey = zaloSecretKey;
            this.zaloAccessToken = zaloAccessToken;
            this.zaloRefreshToken = zaloRefreshToken;
            this.zaloRecipientId = zaloRecipientId;
            this.zaloWebhookUrl = zaloWebhookUrl;
        }
    }

    public static final class LeadData {
        public final String fullName;
        public final String phone;
        public final String note;
        public final String utmSource;
        public final String utmCampaign;
        public final String createdAt;

        public LeadData(
                String fullName,
                String phone,
                String note,
                String utmSource,
                String utmCampaign,
                String createdAt
        ) {
            this.fullName = fullName;
            this.phone = phone;
            this.note = note;
            this.utmSource = utmSource;
            this.utmCampaign = utmCampaign;
            this.createdAt = createdAt;
        }
    }

    private static final class ZaloSendResult {
        final int errorCode;
        final int httpStatus;
        final String rawBody;

        ZaloSendResult(int errorCode, int httpStatus, String rawBody) {
            this.errorCode = errorCode;
            this.httpStatus = httpStatus;
            this.rawBody = rawBody;
        }
    }

    private static final class TokenPair {
        final String accessToken;
        final String refreshToken;

        TokenPair(String accessToken, String refreshToken) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
        }
    }
}
