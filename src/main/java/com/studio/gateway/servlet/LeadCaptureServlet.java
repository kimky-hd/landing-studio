package com.studio.gateway.servlet;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.SerializedName;
import com.studio.gateway.config.DBContext;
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
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.regex.Pattern;

/**
 * Centralized REST endpoint for capturing, validating, and persisting landing page leads.
 */
@WebServlet("/api/v1/leads")
public class LeadCaptureServlet extends HttpServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(LeadCaptureServlet.class);
    private static final Gson GSON = new Gson();
    private static final Pattern VN_PHONE_PATTERN = Pattern.compile("^(0|\\+84)[35789][0-9]{8}$");

    private static final String CLIENT_LOOKUP_SQL =
            "SELECT client_id, client_name, telegram_bot_token, telegram_chat_id, "
                    + "zalo_app_id, zalo_secret_key, zalo_access_token, zalo_refresh_token, "
                    + "zalo_recipient_id, zalo_webhook_url "
                    + "FROM Clients WHERE api_key = ? AND is_active = 1 LIMIT 1";

    private static final String INSERT_LEAD_SQL =
            "INSERT INTO Leads "
                    + "(client_id, full_name, phone, email, note, utm_source, utm_medium, utm_campaign, page_url, ip_address) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        applyCorsHeaders(resp);
        resp.setHeader("Access-Control-Max-Age", "86400");
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding(StandardCharsets.UTF_8.name());
        applyCorsHeaders(resp);

        String apiKey = trimToNull(req.getHeader("X-Client-Key"));
        if (apiKey == null) {
            writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED, false, "Thiếu header xác thực X-Client-Key.");
            return;
        }

        LeadRequest leadRequest;
        try {
            leadRequest = parseRequestBody(req);
        } catch (JsonParseException | IOException ex) {
            LOGGER.debug("Invalid JSON lead payload", ex);
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, false, "Dữ liệu JSON không hợp lệ.");
            return;
        }

        if (leadRequest == null) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, false, "Payload JSON không được để trống.");
            return;
        }

        // Silent success for honeypot-triggered bot submissions without persisting data.
        if (trimToNull(leadRequest.websiteUrl) != null) {
            writeJson(resp, HttpServletResponse.SC_OK, true, "Received");
            return;
        }

        String fullName = trimToNull(leadRequest.fullName);
        if (fullName == null) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, false, "Vui lòng nhập họ và tên.");
            return;
        }

        String normalizedPhone = normalizePhone(leadRequest.phone);
        if (normalizedPhone == null || !VN_PHONE_PATTERN.matcher(normalizedPhone).matches()) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, false, "Số điện thoại Việt Nam không hợp lệ.");
            return;
        }

        String email = trimToNull(leadRequest.email);
        String note = trimToNull(leadRequest.note);
        String utmSource = trimToNull(leadRequest.utmSource);
        String utmMedium = trimToNull(leadRequest.utmMedium);
        String utmCampaign = trimToNull(leadRequest.utmCampaign);
        String pageUrl = trimToNull(leadRequest.pageUrl);
        String ipAddress = resolveClientIp(req);

        try (Connection conn = DBContext.getConnection()) {
            ClientInfo client = findActiveClient(conn, apiKey);
            if (client == null) {
                writeJson(resp, HttpServletResponse.SC_FORBIDDEN, false, "API key không hợp lệ hoặc đã bị vô hiệu hóa.");
                return;
            }

            insertLead(
                    conn,
                    client.clientId,
                    fullName,
                    normalizedPhone,
                    email,
                    note,
                    utmSource,
                    utmMedium,
                    utmCampaign,
                    pageUrl,
                    ipAddress
            );

            String alertHtml = buildTelegramAlertHtml(
                    client.clientName,
                    fullName,
                    normalizedPhone,
                    email,
                    note,
                    utmSource,
                    utmMedium,
                    utmCampaign,
                    pageUrl,
                    ipAddress
            );
            TelegramService.sendLeadAlertAsync(client.telegramBotToken, client.telegramChatId, alertHtml);

            ZaloNotificationService.LeadData zaloLead = new ZaloNotificationService.LeadData(
                    fullName,
                    normalizedPhone,
                    note,
                    utmSource,
                    utmCampaign,
                    OffsetDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")).toString()
            );
            ZaloNotificationService.sendLeadAlertAsync(client.zaloConfig, zaloLead);

            writeJson(resp, HttpServletResponse.SC_OK, true, "Đăng ký thành công! Chúng tôi sẽ liên hệ ngay.");
        } catch (SQLException ex) {
            LOGGER.error("Database error while processing lead submission", ex);
            writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, false, "Lỗi hệ thống khi lưu thông tin. Vui lòng thử lại sau.");
        }
    }

    private static LeadRequest parseRequestBody(HttpServletRequest req) throws IOException {
        StringBuilder body = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
        }
        String raw = body.toString().trim();
        if (raw.isEmpty()) {
            return null;
        }
        return GSON.fromJson(raw, LeadRequest.class);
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
                        rs.getString("telegram_bot_token"),
                        rs.getString("telegram_chat_id"),
                        zaloConfig
                );
            }
        }
    }

    private static void insertLead(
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
            String ipAddress
    ) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_LEAD_SQL)) {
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
            ps.executeUpdate();
        }
    }

    private static String buildTelegramAlertHtml(
            String clientName,
            String fullName,
            String phone,
            String email,
            String note,
            String utmSource,
            String utmMedium,
            String utmCampaign,
            String pageUrl,
            String ipAddress
    ) {
        StringBuilder sb = new StringBuilder();
        sb.append("<b>Lead mới từ ").append(TelegramService.escapeHtml(defaultText(clientName, "Landing Studio"))).append("</b>\n");
        sb.append("• <b>Họ tên:</b> ").append(TelegramService.escapeHtml(fullName)).append('\n');
        sb.append("• <b>SĐT:</b> <code>").append(TelegramService.escapeHtml(phone)).append("</code>\n");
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
        if (pageUrl != null) {
            sb.append("• <b>URL:</b> ").append(TelegramService.escapeHtml(pageUrl)).append('\n');
        }
        if (ipAddress != null) {
            sb.append("• <b>IP:</b> <code>").append(TelegramService.escapeHtml(ipAddress)).append("</code>");
        }
        return sb.toString();
    }

    private static void applyCorsHeaders(HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, X-Client-Key");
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

    private static String defaultText(String value, String fallback) {
        return value != null ? value : fallback;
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
    }

    private static final class ClientInfo {
        final int clientId;
        final String clientName;
        final String telegramBotToken;
        final String telegramChatId;
        final ZaloNotificationService.ClientConfig zaloConfig;

        ClientInfo(
                int clientId,
                String clientName,
                String telegramBotToken,
                String telegramChatId,
                ZaloNotificationService.ClientConfig zaloConfig
        ) {
            this.clientId = clientId;
            this.clientName = clientName;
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
