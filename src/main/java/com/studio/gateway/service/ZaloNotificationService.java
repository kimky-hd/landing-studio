package com.studio.gateway.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.studio.gateway.config.DBContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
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

    private static void sendViaZaloOa(ClientConfig client, LeadData lead) {
        if (isBlank(client.zaloAccessToken) || isBlank(client.zaloRecipientId)) {
            return;
        }

        try {
            String messageText = buildOaMessageText(client, lead);
            ZaloSendResult firstAttempt = postOaMessage(client.zaloAccessToken.trim(), client.zaloRecipientId.trim(), messageText);

            if (firstAttempt.errorCode == 0) {
                return;
            }

            if (firstAttempt.errorCode == ZALO_ERROR_TOKEN_EXPIRED && canRefreshToken(client)) {
                LOGGER.info("Zalo OA access token expired (-216) for clientId={}; refreshing token...", client.clientId);
                TokenPair newTokens = refreshZaloToken(client);
                if (newTokens != null) {
                    persistTokens(client.clientId, newTokens.accessToken, newTokens.refreshToken);
                    ZaloSendResult retryAttempt = postOaMessage(
                            newTokens.accessToken,
                            client.zaloRecipientId.trim(),
                            messageText
                    );
                    if (retryAttempt.errorCode != 0) {
                        LOGGER.warn("Zalo OA retry failed for clientId={}, error={}, body={}",
                                client.clientId, retryAttempt.errorCode, retryAttempt.rawBody);
                    }
                }
            } else {
                LOGGER.warn("Zalo OA message failed for clientId={}, error={}, body={}",
                        client.clientId, firstAttempt.errorCode, firstAttempt.rawBody);
            }
        } catch (Exception ex) {
            LOGGER.error("Unexpected error while sending Zalo OA notification for clientId={}", client.clientId, ex);
        }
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
        return new ZaloSendResult(errorCode, respBody);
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

        try {
            JsonObject payload = new JsonObject();
            payload.addProperty("client_name", defaultText(client.clientName, ""));
            payload.addProperty("full_name", defaultText(lead.fullName, ""));
            payload.addProperty("phone", defaultText(lead.phone, ""));
            payload.addProperty("note", defaultText(lead.note, ""));
            payload.addProperty("utm_source", defaultText(lead.utmSource, ""));
            payload.addProperty("utm_campaign", defaultText(lead.utmCampaign, ""));
            payload.addProperty("created_at", defaultText(lead.createdAt, ""));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(client.zaloWebhookUrl.trim()))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(payload), StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                LOGGER.warn("Zalo webhook returned status {} for clientId={}: {}",
                        response.statusCode(), client.clientId, response.body());
            }
        } catch (Exception ex) {
            LOGGER.error("Failed to send lead payload to Zalo webhook for clientId={}", client.clientId, ex);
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
        final String rawBody;

        ZaloSendResult(int errorCode, String rawBody) {
            this.errorCode = errorCode;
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
