package com.studio.gateway.service;

import com.google.gson.Gson;
import com.studio.gateway.service.NotificationOutboxService.DeliveryOutcome;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Pattern;

/**
 * Dispatches transactional HTML emails asynchronously via the Resend HTTP API
 * using Java 17's built-in HttpClient.
 */
public final class EmailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailService.class);
    private static final String RESEND_ENDPOINT = "https://api.resend.com/emails";
    private static final String DEFAULT_MAIL_FROM = "Landing Studio <no-reply@landingstudio.info.vn>";
    private static final Pattern SIMPLE_EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final DateTimeFormatter VN_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private static final Gson GSON = new Gson();
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private EmailService() {
    }

    public static boolean isConfigured() {
        return !isBlank(resolveConfigValue("RESEND_API_KEY", "resend.apiKey"));
    }

    public static boolean isValidEmail(String email) {
        if (isBlank(email)) {
            return false;
        }
        String trimmed = email.trim();
        return trimmed.length() <= 255 && SIMPLE_EMAIL_PATTERN.matcher(trimmed).matches();
    }

    public record EmailMessage(String toEmail, String subject, String htmlBody) {
    }

    /**
     * Dispatches an HTML email synchronously via Resend and classifies the outcome for outbox retry.
     */
    public static DeliveryOutcome sendHtmlEmailSync(String toEmail, String subject, String htmlBody) {
        if (!isValidEmail(toEmail)) {
            return DeliveryOutcome.permanent(0, "Invalid recipient email: " + toEmail);
        }
        String apiKey = resolveConfigValue("RESEND_API_KEY", "resend.apiKey");
        if (isBlank(apiKey)) {
            return DeliveryOutcome.permanent(0, "Resend API key not configured");
        }
        HttpRequest request = buildResendRequest(apiKey, toEmail, subject, htmlBody);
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
            return DeliveryOutcome.retryable(0, "Interrupted while sending email via Resend");
        } catch (IOException ex) {
            return DeliveryOutcome.retryable(0, ex.getClass().getSimpleName() + ": " + ex.getMessage());
        } catch (RuntimeException ex) {
            return DeliveryOutcome.permanent(0, ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    /**
     * Dispatches an HTML email asynchronously via Resend without blocking the caller thread.
     * Returns false (and logs a warning) when Resend is not configured or the address is invalid.
     */
    public static boolean sendHtmlEmailAsync(String toEmail, String subject, String htmlBody) {
        if (!isValidEmail(toEmail)) {
            LOGGER.warn("Skipping email dispatch because recipient address is invalid: {}", toEmail);
            return false;
        }
        String apiKey = resolveConfigValue("RESEND_API_KEY", "resend.apiKey");
        if (isBlank(apiKey)) {
            LOGGER.warn("Resend API key not configured; skipping email to {} (subject: {})", toEmail, subject);
            return false;
        }
        HttpRequest request = buildResendRequest(apiKey, toEmail, subject, htmlBody);
        String safeRecipient = toEmail.trim();
        HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .thenAccept(response -> {
                    int status = response.statusCode();
                    if (status >= 400) {
                        LOGGER.warn("Resend API returned status {} for {} (subject: {}): {}",
                                status, safeRecipient, subject, response.body());
                    } else {
                        LOGGER.info("Dispatched email via Resend (status {}) to {} (subject: {})",
                                status, safeRecipient, subject);
                    }
                })
                .exceptionally(ex -> {
                    LOGGER.error("Failed to send email via Resend to {} (subject: {})", safeRecipient, subject, ex);
                    return null;
                });
        return true;
    }

    private static HttpRequest buildResendRequest(String apiKey, String toEmail, String subject, String htmlBody) {
        String from = resolveConfigValue("MAIL_FROM", "mail.from");
        if (isBlank(from)) {
            from = DEFAULT_MAIL_FROM;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("from", from.trim());
        payload.put("to", List.of(toEmail.trim()));
        payload.put("subject", subject == null ? "" : subject);
        payload.put("html", htmlBody == null ? "" : htmlBody);

        String jsonBody = GSON.toJson(payload);
        return HttpRequest.newBuilder()
                .uri(URI.create(RESEND_ENDPOINT))
                .timeout(Duration.ofSeconds(15))
                .header("Authorization", "Bearer " + apiKey.trim())
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                .build();
    }

    public static EmailMessage buildPasswordResetOtpEmail(String toEmail, String fullName, String username, String otpCode) {
        String displayName = isBlank(fullName) ? username : fullName.trim();
        String subject = "[Landing Studio] Mã OTP đặt lại mật khẩu";
        String bodyHtml = """
                <p style="margin: 0 0 20px 0; font-size: 14px; line-height: 1.65; color: #44546F;">
                  Xin chào <strong style="color: #172B4D;">%s</strong>,<br>
                  Hệ thống nhận được yêu cầu đặt lại mật khẩu cho tài khoản <code style="font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace; font-size: 12.5px; background-color: #F1F5F9; border: 1px solid #DFE1E6; color: #172B4D; border-radius: 6px; padding: 2px 7px;">%s</code>. Vui lòng nhập mã xác thực bên dưới để tiếp tục:
                </p>
                <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" border="0" style="margin: 0 0 20px 0;">
                  <tr>
                    <td style="background-color: #F4F8FF; border: 1.5px dashed #0C66E4; border-radius: 12px; padding: 20px 18px; text-align: center;">
                      <div style="font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace; font-size: 11px; font-weight: 500; letter-spacing: 0.08em; text-transform: uppercase; color: #0C66E4; margin-bottom: 10px;">
                        02 &middot; MÃ OTP ĐẶT LẠI MẬT KHẨU
                      </div>
                      <div style="font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace; font-size: 34px; font-weight: 700; letter-spacing: 10px; color: #172B4D; padding-left: 10px; line-height: 1.2;">
                        %s
                      </div>
                      <div style="margin-top: 12px; font-size: 12px; line-height: 1.5; color: #44546F;">
                        Hiệu lực <strong style="color: #172B4D;">10 phút</strong> &middot; Dùng 1 lần &middot; Tối đa 5 lần nhập sai
                      </div>
                    </td>
                  </tr>
                </table>
                """.formatted(escapeHtml(displayName), escapeHtml(username), escapeHtml(otpCode));

        String footerNoteHtml = """
                <p style="margin: 0; font-size: 12.5px; line-height: 1.6; color: #64748B;">
                  Nếu bạn không yêu cầu đặt lại mật khẩu, hãy bỏ qua email này. Tài khoản của bạn vẫn an toàn.
                </p>
                """;

        String html = wrapArtboardEmailHtml(
                "Bảo mật &middot; OTP",
                "#E9F2FF",
                "#0C66E4",
                "#BFD8FF",
                "01 &middot; XÁC THỰC TÀI KHOẢN",
                "Mã OTP đặt lại mật khẩu",
                bodyHtml,
                footerNoteHtml
        );
        return new EmailMessage(toEmail, subject, html);
    }

    public static boolean sendPasswordResetOtpAsync(String toEmail, String fullName, String username, String otpCode) {
        EmailMessage msg = buildPasswordResetOtpEmail(toEmail, fullName, username, otpCode);
        return sendHtmlEmailAsync(msg.toEmail(), msg.subject(), msg.htmlBody());
    }

    public static EmailMessage buildPasswordChangedNoticeEmail(
            String toEmail,
            String fullName,
            String username,
            String reasonLabel
    ) {
        String displayName = isBlank(fullName) ? username : fullName.trim();
        String nowStr = LocalDateTime.now(VN_ZONE).format(VN_TIME_FORMATTER) + " (GMT+7)";
        String reason = isBlank(reasonLabel) ? "Thay đổi mật khẩu" : reasonLabel.trim();
        String subject = "[Landing Studio] Thông báo mật khẩu tài khoản vừa được thay đổi";
        String bodyHtml = """
                <p style="margin: 0 0 20px 0; font-size: 14px; line-height: 1.65; color: #44546F;">
                  Xin chào <strong style="color: #172B4D;">%s</strong>,<br>
                  Mật khẩu của tài khoản <code style="font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace; font-size: 12.5px; background-color: #F1F5F9; border: 1px solid #DFE1E6; color: #172B4D; border-radius: 6px; padding: 2px 7px;">%s</code> vừa được cập nhật thành công.
                </p>
                <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" border="0" style="margin: 0 0 20px 0;">
                  <tr>
                    <td style="background-color: #F4F8FF; border: 1.5px dashed #0C66E4; border-radius: 12px; padding: 18px 20px;">
                      <div style="font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace; font-size: 11px; font-weight: 500; letter-spacing: 0.08em; text-transform: uppercase; color: #0C66E4; margin-bottom: 12px;">
                        02 &middot; CHI TIẾT CẬP NHẬT
                      </div>
                      <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" border="0" style="font-size: 13.5px; line-height: 1.6;">
                        <tr>
                          <td style="padding: 8px 12px 8px 0; color: #64748B; width: 110px; vertical-align: top; border-bottom: 1px solid #E2E8F0;">Phương thức</td>
                          <td style="padding: 8px 0; color: #172B4D; font-weight: 600; border-bottom: 1px solid #E2E8F0;">%s</td>
                        </tr>
                        <tr>
                          <td style="padding: 8px 12px 0 0; color: #64748B; width: 110px; vertical-align: top;">Thời gian</td>
                          <td style="padding: 8px 0 0 0; color: #172B4D; font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace; font-size: 12.5px;">%s</td>
                        </tr>
                      </table>
                    </td>
                  </tr>
                </table>
                """.formatted(
                escapeHtml(displayName),
                escapeHtml(username),
                escapeHtml(reason),
                escapeHtml(nowStr)
        );

        String footerNoteHtml = """
                <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" border="0">
                  <tr>
                    <td style="background-color: #FEF2F2; border: 1px solid #FECACA; border-radius: 10px; padding: 12px 14px; font-size: 12.5px; line-height: 1.6; color: #B91C1C;">
                      Nếu bạn <strong>không</strong> thực hiện thao tác này, vui lòng liên hệ Quản trị viên ngay lập tức để khóa tài khoản và bảo vệ dữ liệu.
                    </td>
                  </tr>
                </table>
                """;

        String html = wrapArtboardEmailHtml(
                "Bảo mật &middot; Đã cập nhật",
                "#ECFDF5",
                "#059669",
                "#A7F3D0",
                "01 &middot; THÔNG BÁO BẢO MẬT",
                "Mật khẩu tài khoản vừa được thay đổi",
                bodyHtml,
                footerNoteHtml
        );
        return new EmailMessage(toEmail, subject, html);
    }

    public static boolean sendPasswordChangedNoticeAsync(
            String toEmail,
            String fullName,
            String username,
            String reasonLabel
    ) {
        EmailMessage msg = buildPasswordChangedNoticeEmail(toEmail, fullName, username, reasonLabel);
        return sendHtmlEmailAsync(msg.toEmail(), msg.subject(), msg.htmlBody());
    }

    private static String wrapArtboardEmailHtml(
            String badgeText,
            String badgeBg,
            String badgeColor,
            String badgeBorder,
            String nodeIndex,
            String heading,
            String innerContentHtml,
            String footerNoteHtml
    ) {
        return """
                <!DOCTYPE html>
                <html lang="vi">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1.0">
                  <title>%s</title>
                </head>
                <body style="margin: 0; padding: 0; background-color: #F7F8F9; font-family: 'Plus Jakarta Sans', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Arial, sans-serif; color: #172B4D; -webkit-font-smoothing: antialiased;">
                  <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" border="0" style="background-color: #F7F8F9; padding: 32px 16px;">
                    <tr>
                      <td align="center">
                        <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" border="0" style="max-width: 560px; background-color: #FFFFFF; background-image: radial-gradient(#CBD5E1 1px, transparent 1px); background-size: 20px 20px; border: 1.5px dashed #CBD5E1; border-radius: 16px; overflow: hidden;">
                          <tr>
                            <td style="padding: 20px 28px; background-color: #FFFFFF; border-bottom: 1px dashed #DFE1E6;">
                              <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" border="0">
                                <tr>
                                  <td align="left" valign="middle">
                                    <table role="presentation" cellpadding="0" cellspacing="0" border="0">
                                      <tr>
                                        <td width="34" height="34" align="center" valign="middle" style="width: 34px; height: 34px; background-color: #FFFFFF; border: 1.5px solid #DFE1E6; border-radius: 9px; text-align: center; vertical-align: middle; font-size: 16px; line-height: 34px; letter-spacing: -0.04em;">
                                          <span style="font-weight: 700; color: #0C66E4;">l</span><span style="font-weight: 400; color: #172B4D;">s.</span>
                                        </td>
                                        <td valign="middle" style="padding-left: 10px; font-size: 20px; line-height: 1; letter-spacing: -0.035em;">
                                          <span style="font-weight: 700; color: #0C66E4;">landing</span><span style="font-weight: 400; color: #172B4D;">studio.</span>
                                        </td>
                                      </tr>
                                    </table>
                                  </td>
                                  <td align="right" valign="middle">
                                    <span style="display: inline-block; font-size: 11px; font-weight: 600; line-height: 1.2; color: %s; background-color: %s; border: 1px solid %s; padding: 5px 11px; border-radius: 999px; white-space: nowrap;">%s</span>
                                  </td>
                                </tr>
                              </table>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding: 28px 28px 24px 28px;">
                              <div style="margin-bottom: 10px; font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace; font-size: 11px; font-weight: 500; letter-spacing: 0.06em; color: #0C66E4;">
                                <span style="display: inline-block; width: 6px; height: 6px; background-color: #0C66E4; border-radius: 999px; vertical-align: middle; margin-right: 6px;"></span>%s
                              </div>
                              <h1 style="margin: 0 0 14px 0; font-size: 24px; line-height: 1.25; font-weight: 700; letter-spacing: -0.025em; color: #172B4D;">
                                %s
                              </h1>
                              %s
                              %s
                            </td>
                          </tr>
                          <tr>
                            <td style="padding: 16px 28px; background-color: #FFFFFF; border-top: 1px dashed #DFE1E6;">
                              <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" border="0">
                                <tr>
                                  <td align="left" style="font-size: 11.5px; line-height: 1.5; color: #64748B;">
                                    <strong style="color: #0C66E4;">landing</strong><span style="color: #172B4D;">studio.</span> &middot; Email bảo mật tự động từ hệ thống quản trị
                                  </td>
                                  <td align="right" style="font-family: 'JetBrains Mono', 'SFMono-Regular', Consolas, monospace; font-size: 11px; color: #94A3B8; white-space: nowrap;">
                                    landingstudio.info.vn
                                  </td>
                                </tr>
                              </table>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(
                escapeHtml(heading),
                badgeColor,
                badgeBg,
                badgeBorder,
                badgeText,
                nodeIndex,
                escapeHtml(heading),
                innerContentHtml,
                footerNoteHtml
        );
    }

    public static String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    public static String resolveConfigValue(String envKey, String propKey) {
        String sysVal = System.getProperty(propKey);
        if (!isBlank(sysVal)) {
            return sysVal;
        }
        String envVal = System.getenv(envKey);
        if (!isBlank(envVal)) {
            return envVal;
        }
        Properties props = new Properties();
        try (InputStream in = EmailService.class.getClassLoader().getResourceAsStream("db.local.properties")) {
            if (in != null) {
                try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                    props.load(reader);
                }
                String localVal = props.getProperty(propKey);
                if (!isBlank(localVal)) {
                    return localVal;
                }
            }
        } catch (IOException ignored) {
            // Optional local config override
        }
        return null;
    }

    private static boolean isBlank(String val) {
        return val == null || val.isBlank();
    }
}
