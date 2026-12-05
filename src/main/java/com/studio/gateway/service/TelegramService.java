package com.studio.gateway.service;

import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
     * Dispatches a Telegram HTML message asynchronously without blocking the caller thread.
     */
    public static void sendLeadAlertAsync(String botToken, String chatId, String messageText) {
        if (isBlank(botToken) || isBlank(chatId) || isBlank(messageText)) {
            return;
        }

        JsonObject payload = new JsonObject();
        payload.addProperty("chat_id", chatId.trim());
        payload.addProperty("text", messageText);
        payload.addProperty("parse_mode", "HTML");
        payload.addProperty("disable_web_page_preview", true);

        String endpoint = String.format(TELEGRAM_API_TEMPLATE, botToken.trim());
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString(), StandardCharsets.UTF_8))
                .build();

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
