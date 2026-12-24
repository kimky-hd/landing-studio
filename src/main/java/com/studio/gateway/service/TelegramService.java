package com.studio.gateway.service;

import com.google.gson.JsonObject;
import com.studio.gateway.service.NotificationOutboxService.DeliveryOutcome;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Sends asynchronous HTML lead notifications to Telegram via the Bot API.
 */
public final class TelegramService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TelegramService.class);
    private static final String TELEGRAM_API_TEMPLATE = "https://api.telegram.org/bot%s/sendMessage";

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private TelegramService() {
    }

    /**
     * Dispatches a Telegram HTML message synchronously and classifies the result for outbox retry.
     */
    public static DeliveryOutcome sendLeadAlertSync(String botToken, String chatId, String messageText) {
        if (isBlank(botToken) || isBlank(chatId) || isBlank(messageText)) {
            return DeliveryOutcome.permanent(0, "Missing Telegram botToken, chatId, or messageText");
        }

        HttpRequest request = buildSendMessageRequest(botToken, chatId, messageText);
        try {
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
            return DeliveryOutcome.retryable(0, "Interrupted while sending Telegram alert");
        } catch (IOException ex) {
            return DeliveryOutcome.retryable(0, ex.getClass().getSimpleName() + ": " + ex.getMessage());
        } catch (RuntimeException ex) {
            return DeliveryOutcome.permanent(0, ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    /**
     * Dispatches a Telegram HTML message asynchronously without blocking the caller thread.
     */
    public static void sendLeadAlertAsync(String botToken, String chatId, String messageText) {
        if (isBlank(botToken) || isBlank(chatId) || isBlank(messageText)) {
            return;
        }

        HttpRequest request = buildSendMessageRequest(botToken, chatId, messageText);
        HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .thenAccept(response -> {
                    if (response.statusCode() < 200 || response.statusCode() >= 300) {
                        LOGGER.warn("Telegram API returned status {}: {}", response.statusCode(), response.body());
                    }
                })
                .exceptionally(ex -> {
                    LOGGER.error("Failed to send Telegram lead notification", ex);
                    return null;
                });
    }

    private static HttpRequest buildSendMessageRequest(String botToken, String chatId, String messageText) {
        JsonObject payload = new JsonObject();
        payload.addProperty("chat_id", chatId.trim());
        payload.addProperty("text", messageText);
        payload.addProperty("parse_mode", "HTML");
        payload.addProperty("disable_web_page_preview", true);

        String endpoint = String.format(TELEGRAM_API_TEMPLATE, botToken.trim());
        return HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString(), StandardCharsets.UTF_8))
                .build();
    }

    /**
     * Escapes characters reserved in Telegram HTML parse mode.
     */
    public static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
