package com.studio.gateway.servlet;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.studio.gateway.config.DBContext;
import com.studio.gateway.service.RealtimeEventBus;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Public CORS-enabled endpoint collecting single or batched landing-page telemetry events
 * (pageviews, engaged time, scroll depth, section views, CTA clicks, form starts) and
 * maintaining aggregated session rows in `page_sessions`.
 */
@WebServlet(name = "TrafficTrackServlet", urlPatterns = {"/api/v1/track"})
public class TrafficTrackServlet extends HttpServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(TrafficTrackServlet.class);
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final Gson GSON = new Gson();
    private static final int MAX_BODY_CHARS = 32_768;
    private static final int MAX_BATCH_EVENTS = 30;
    private static final int MAX_SECTIONS_STORED = 40;
    private static final int MAX_SECTIONS_LENGTH = 1000;

    private static final Set<String> VALID_EVENTS = Set.of(
            "PAGE_VIEW", "CTA_CLICK", "OUTBOUND_CLICK", "SECTION_VIEW", "SCROLL_DEPTH", "FORM_START", "HEARTBEAT", "PAGE_EXIT"
    );

    private static final Set<String> LOGGABLE_EVENTS = Set.of(
            "PAGE_VIEW", "CTA_CLICK", "OUTBOUND_CLICK", "SECTION_VIEW", "SCROLL_DEPTH", "FORM_START"
    );

    public static final class TrackResult {
        public final boolean authorized;
        public final boolean botFiltered;
        public final int acceptedEvents;
        public final String sessionId;

        public TrackResult(boolean authorized, boolean botFiltered, int acceptedEvents, String sessionId) {
            this.authorized = authorized;
            this.botFiltered = botFiltered;
            this.acceptedEvents = acceptedEvents;
            this.sessionId = sessionId;
        }
    }

    public static final class UserAgentInfo {
        public final boolean bot;
        public final String deviceType;
        public final String browser;
        public final String os;

        public UserAgentInfo(boolean bot, String deviceType, String browser, String os) {
            this.bot = bot;
            this.deviceType = deviceType;
            this.browser = browser;
            this.os = os;
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) {
        applyCorsHeaders(resp);
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding(StandardCharsets.UTF_8.name());
        applyCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");

        String rawBody = readRequestBody(req);
        if (rawBody.isBlank()) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, Map.of("ok", false, "error", "Empty request body"));
            return;
        }

        JsonObject payload;
        try {
            JsonElement parsed = JsonParser.parseString(rawBody);
            if (!parsed.isJsonObject()) {
                writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, Map.of("ok", false, "error", "Expected JSON object"));
                return;
            }
            payload = parsed.getAsJsonObject();
        } catch (JsonParseException ex) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, Map.of("ok", false, "error", "Malformed JSON payload"));
            return;
        }

        String headerApiKey = req.getHeader("X-API-Key");
        String userAgent = firstNonBlank(req.getHeader("User-Agent"), "unknown");
        String clientIp = extractClientIp(req);
        String httpReferer = req.getHeader("Referer");

        try (Connection conn = DBContext.getConnection()) {
            TrackResult result = processTrackRequest(conn, payload, headerApiKey, userAgent, clientIp, httpReferer);
            if (!result.authorized) {
                writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED,
                        Map.of("ok", false, "error", "Invalid or paused API key"));
                return;
            }

            Map<String, Object> out = new LinkedHashMap<>();
            out.put("ok", true);
            out.put("accepted", result.acceptedEvents);
            if (result.sessionId != null) {
                out.put("sessionId", result.sessionId);
            }
            if (result.botFiltered) {
                out.put("filtered", true);
            }
            writeJson(resp, HttpServletResponse.SC_OK, out);
        } catch (IllegalArgumentException ex) {
            writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED, Map.of("ok", false, "error", ex.getMessage()));
        } catch (SQLException ex) {
            LOGGER.error("Failed to record page traffic event", ex);
            writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    Map.of("ok", false, "error", "Internal server error"));
        }
    }

    /**
     * Core ingestion pipeline shared between the HTTP servlet and automated tests.
     */
    public static TrackResult processTrackRequest(
            Connection conn,
            JsonObject payload,
            String headerApiKey,
            String userAgent,
            String clientIp,
            String httpReferer
    ) throws SQLException {
        String apiKey = firstNonBlank(getString(payload, "apiKey"), headerApiKey);
        if (apiKey == null) {
            throw new IllegalArgumentException("Missing API key");
        }

        ClientMeta client = findActiveClientMeta(conn, apiKey);
        if (client == null) {
            return new TrackResult(false, false, 0, null);
        }
        int clientId = client.clientId;

        UserAgentInfo uaInfo = parseUserAgent(userAgent);
        if (uaInfo.bot) {
            return new TrackResult(true, true, 0, null);
        }

        String utmSource = truncate(getString(payload, "utmSource"), 100);
        String utmMedium = truncate(getString(payload, "utmMedium"), 100);
        String utmCampaign = truncate(getString(payload, "utmCampaign"), 100);
        String referrer = truncate(firstNonBlank(getString(payload, "referrer"), httpReferer), 255);
        String pageUrl = truncate(getString(payload, "pageUrl"), 500);
        String safeIp = truncate(firstNonBlank(clientIp, "0.0.0.0"), 64);

        String today = LocalDate.now(VN_ZONE).toString();
        String visitorHash = sha256Hex(safeIp + "|" + firstNonBlank(userAgent, "unknown") + "|" + today + "|" + clientId);

        String visitorId = truncate(firstNonBlank(getString(payload, "visitorId"), visitorHash), 64);
        String sessionId = truncate(firstNonBlank(getString(payload, "sessionId"), visitorHash + "_" + clientId), 64);
        int isReturning = getBoolean(payload, "isReturning") ? 1 : 0;

        int payloadEngagedSec = clampInt(getInt(payload, "engagedSeconds"), 0, 86_400);
        int payloadMaxScroll = clampInt(getInt(payload, "maxScrollPct"), 0, 100);

        List<ParsedEvent> batch = parseEventList(payload, payloadEngagedSec, payloadMaxScroll);
        if (batch.isEmpty()) {
            return new TrackResult(true, false, 0, sessionId);
        }

        int batchEngagedSec = payloadEngagedSec;
        int batchMaxScroll = payloadMaxScroll;
        int batchCtaDelta = 0;
        int batchOutboundDelta = 0;
        int batchFormStarted = 0;
        Set<String> newlySeenSections = new LinkedHashSet<>();
        List<ParsedEvent> loggableEvents = new ArrayList<>();

        for (ParsedEvent ev : batch) {
            if ("CTA_CLICK".equals(ev.type)) {
                batchCtaDelta++;
            } else if ("OUTBOUND_CLICK".equals(ev.type)) {
                batchCtaDelta++;
                batchOutboundDelta++;
            } else if ("FORM_START".equals(ev.type)) {
                batchFormStarted = 1;
            } else if ("SCROLL_DEPTH".equals(ev.type) && ev.metricValue != null) {
                batchMaxScroll = Math.max(batchMaxScroll, clampInt(ev.metricValue, 0, 100));
            } else if ("SECTION_VIEW".equals(ev.type) && ev.sectionId != null) {
                newlySeenSections.add(ev.sectionId);
            } else if (("HEARTBEAT".equals(ev.type) || "PAGE_EXIT".equals(ev.type)) && ev.metricValue != null) {
                batchEngagedSec = Math.max(batchEngagedSec, clampInt(ev.metricValue, 0, 86_400));
            }

            if (LOGGABLE_EVENTS.contains(ev.type)) {
                loggableEvents.add(ev);
            }
        }

        if (!loggableEvents.isEmpty()) {
            String insertSql = """
                    INSERT INTO page_traffic
                    (client_id, visitor_hash, visitor_id, session_id, event_type, utm_source, utm_medium, utm_campaign,
                     device_type, browser, os, page_url, referrer, ip_address, section_id, element_label, metric_value, is_returning)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """;
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                for (ParsedEvent ev : loggableEvents) {
                    ps.setInt(1, clientId);
                    ps.setString(2, visitorHash);
                    ps.setString(3, visitorId);
                    ps.setString(4, sessionId);
                    ps.setString(5, ev.type);
                    setNullableString(ps, 6, utmSource);
                    setNullableString(ps, 7, utmMedium);
                    setNullableString(ps, 8, utmCampaign);
                    ps.setString(9, uaInfo.deviceType);
                    setNullableString(ps, 10, uaInfo.browser);
                    setNullableString(ps, 11, uaInfo.os);
                    setNullableString(ps, 12, pageUrl);
                    setNullableString(ps, 13, referrer);
                    setNullableString(ps, 14, safeIp);
                    setNullableString(ps, 15, ev.sectionId);
                    setNullableString(ps, 16, ev.label);
                    if (ev.metricValue != null) {
                        ps.setInt(17, ev.metricValue);
                    } else {
                        ps.setNull(17, Types.INTEGER);
                    }
                    ps.setInt(18, isReturning);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        }

        upsertPageSession(
                conn,
                sessionId,
                clientId,
                visitorId,
                visitorHash,
                isReturning,
                utmSource,
                utmMedium,
                utmCampaign,
                referrer,
                pageUrl,
                uaInfo,
                batchEngagedSec,
                batchMaxScroll,
                newlySeenSections,
                batchCtaDelta,
                batchOutboundDelta,
                batchFormStarted
        );

        ParsedEvent highlight = batch.get(batch.size() - 1);
        for (ParsedEvent ev : batch) {
            if ("OUTBOUND_CLICK".equals(ev.type) || "CTA_CLICK".equals(ev.type) || "FORM_START".equals(ev.type)) {
                highlight = ev;
                break;
            }
        }
        String detailLabel = highlight.label != null ? highlight.label
                : (highlight.sectionId != null ? ("#" + highlight.sectionId) : highlight.type);
        RealtimeEventBus.getInstance().publishTelemetry(
                clientId,
                client.clientName,
                highlight.type,
                detailLabel,
                uaInfo.deviceType,
                uaInfo.browser,
                utmSource,
                highlight.sectionId,
                batchMaxScroll,
                batchEngagedSec
        );

        return new TrackResult(true, false, batch.size(), sessionId);
    }

    private static void upsertPageSession(
            Connection conn,
            String sessionId,
            int clientId,
            String visitorId,
            String visitorHash,
            int isReturning,
            String utmSource,
            String utmMedium,
            String utmCampaign,
            String referrer,
            String landingUrl,
            UserAgentInfo uaInfo,
            int engagedSeconds,
            int maxScrollPct,
            Set<String> newSections,
            int ctaDelta,
            int outboundDelta,
            int formStarted
    ) throws SQLException {
        String initialSections = mergeSections(null, newSections);
        int initialEngagedFlag = (engagedSeconds >= 10 || maxScrollPct >= 50 || ctaDelta > 0 || outboundDelta > 0 || formStarted == 1) ? 1 : 0;

        String insertIgnoreSql = """
                INSERT IGNORE INTO page_sessions (
                    session_id, client_id, visitor_id, visitor_hash, is_returning,
                    utm_source, utm_medium, utm_campaign, referrer, landing_url,
                    device_type, browser, os, engaged_seconds, max_scroll_pct,
                    sections_viewed, cta_clicks, outbound_clicks, form_started, has_lead, is_engaged,
                    started_at, last_seen_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """;
        int inserted;
        try (PreparedStatement ps = conn.prepareStatement(insertIgnoreSql)) {
            ps.setString(1, sessionId);
            ps.setInt(2, clientId);
            ps.setString(3, visitorId);
            ps.setString(4, visitorHash);
            ps.setInt(5, isReturning);
            setNullableString(ps, 6, utmSource);
            setNullableString(ps, 7, utmMedium);
            setNullableString(ps, 8, utmCampaign);
            setNullableString(ps, 9, referrer);
            setNullableString(ps, 10, landingUrl);
            ps.setString(11, uaInfo.deviceType);
            setNullableString(ps, 12, uaInfo.browser);
            setNullableString(ps, 13, uaInfo.os);
            ps.setInt(14, engagedSeconds);
            ps.setInt(15, maxScrollPct);
            setNullableString(ps, 16, initialSections);
            ps.setInt(17, ctaDelta);
            ps.setInt(18, outboundDelta);
            ps.setInt(19, formStarted);
            ps.setInt(20, initialEngagedFlag);
            inserted = ps.executeUpdate();
        }

        if (inserted > 0) {
            return;
        }

        String existingSections = null;
        try (PreparedStatement sel = conn.prepareStatement(
                "SELECT sections_viewed FROM page_sessions WHERE session_id = ? LIMIT 1")) {
            sel.setString(1, sessionId);
            try (ResultSet rs = sel.executeQuery()) {
                if (rs.next()) {
                    existingSections = rs.getString("sections_viewed");
                }
            }
        }
        String mergedSections = mergeSections(existingSections, newSections);

        String updateSql = """
                UPDATE page_sessions
                SET
                    last_seen_at = CURRENT_TIMESTAMP,
                    is_returning = GREATEST(is_returning, ?),
                    engaged_seconds = GREATEST(engaged_seconds, ?),
                    max_scroll_pct = GREATEST(max_scroll_pct, ?),
                    cta_clicks = cta_clicks + ?,
                    outbound_clicks = outbound_clicks + ?,
                    form_started = GREATEST(form_started, ?),
                    sections_viewed = COALESCE(?, sections_viewed),
                    utm_source = COALESCE(utm_source, ?),
                    utm_medium = COALESCE(utm_medium, ?),
                    utm_campaign = COALESCE(utm_campaign, ?),
                    landing_url = COALESCE(landing_url, ?),
                    is_engaged = CASE
                        WHEN GREATEST(engaged_seconds, ?) >= 10
                          OR GREATEST(max_scroll_pct, ?) >= 50
                          OR (cta_clicks + ?) > 0
                          OR (outbound_clicks + ?) > 0
                          OR GREATEST(form_started, ?) = 1
                          OR has_lead = 1
                        THEN 1
                        ELSE is_engaged
                    END
                WHERE session_id = ?
                """;
        try (PreparedStatement upd = conn.prepareStatement(updateSql)) {
            upd.setInt(1, isReturning);
            upd.setInt(2, engagedSeconds);
            upd.setInt(3, maxScrollPct);
            upd.setInt(4, ctaDelta);
            upd.setInt(5, outboundDelta);
            upd.setInt(6, formStarted);
            setNullableString(upd, 7, mergedSections);
            setNullableString(upd, 8, utmSource);
            setNullableString(upd, 9, utmMedium);
            setNullableString(upd, 10, utmCampaign);
            setNullableString(upd, 11, landingUrl);
            upd.setInt(12, engagedSeconds);
            upd.setInt(13, maxScrollPct);
            upd.setInt(14, ctaDelta);
            upd.setInt(15, outboundDelta);
            upd.setInt(16, formStarted);
            upd.setString(17, sessionId);
            upd.executeUpdate();
        }
    }

    private static List<ParsedEvent> parseEventList(JsonObject payload, int defaultEngagedSec, int defaultMaxScroll) {
        List<ParsedEvent> out = new ArrayList<>();
        JsonElement eventsEl = payload.get("events");
        if (eventsEl != null && eventsEl.isJsonArray()) {
            JsonArray arr = eventsEl.getAsJsonArray();
            int limit = Math.min(arr.size(), MAX_BATCH_EVENTS);
            for (int i = 0; i < limit; i++) {
                JsonElement item = arr.get(i);
                if (item != null && item.isJsonObject()) {
                    JsonObject obj = item.getAsJsonObject();
                    String type = normalizeEventType(firstNonBlank(getString(obj, "type"), getString(obj, "eventType")));
                    String sectionId = truncate(getString(obj, "sectionId"), 100);
                    String label = truncate(getString(obj, "label"), 160);
                    Integer value = getInt(obj, "value");
                    if ("HEARTBEAT".equals(type) || "PAGE_EXIT".equals(type)) {
                        Integer eng = getInt(obj, "engagedSeconds");
                        if (eng != null) {
                            value = eng;
                        }
                    }
                    out.add(new ParsedEvent(type, sectionId, label, value));
                }
            }
            return out;
        }

        String rawType = getString(payload, "eventType");
        String type = normalizeEventType(rawType);
        String sectionId = truncate(getString(payload, "sectionId"), 100);
        String label = truncate(firstNonBlank(getString(payload, "label"), getString(payload, "elementLabel")), 160);
        Integer value = getInt(payload, "value");
        if (value == null && ("HEARTBEAT".equals(type) || "PAGE_EXIT".equals(type)) && defaultEngagedSec > 0) {
            value = defaultEngagedSec;
        } else if (value == null && "SCROLL_DEPTH".equals(type) && defaultMaxScroll > 0) {
            value = defaultMaxScroll;
        }
        out.add(new ParsedEvent(type, sectionId, label, value));
        return out;
    }

    private static String normalizeEventType(String raw) {
        if (raw == null || raw.isBlank()) {
            return "PAGE_VIEW";
        }
        String upper = raw.trim().toUpperCase(Locale.ROOT);
        return VALID_EVENTS.contains(upper) ? upper : "PAGE_VIEW";
    }

    private static String mergeSections(String existingCsv, Set<String> additions) {
        LinkedHashSet<String> merged = new LinkedHashSet<>();
        if (existingCsv != null && !existingCsv.isBlank()) {
            for (String token : existingCsv.split(",")) {
                String clean = token.trim();
                if (!clean.isEmpty()) {
                    merged.add(clean);
                }
            }
        }
        if (additions != null) {
            for (String add : additions) {
                if (add != null && !add.isBlank()) {
                    merged.add(add.trim().replace(",", "_"));
                }
                if (merged.size() >= MAX_SECTIONS_STORED) {
                    break;
                }
            }
        }
        if (merged.isEmpty()) {
            return null;
        }
        String joined = String.join(",", merged);
        return joined.length() <= MAX_SECTIONS_LENGTH ? joined : joined.substring(0, MAX_SECTIONS_LENGTH);
    }

    public static UserAgentInfo parseUserAgent(String rawUa) {
        if (rawUa == null || rawUa.isBlank()) {
            return new UserAgentInfo(false, "DESKTOP", "Khác", "Khác");
        }
        String ua = rawUa.toLowerCase(Locale.ROOT);
        boolean isBot = ua.contains("bot")
                || ua.contains("crawler")
                || ua.contains("spider")
                || ua.contains("headless")
                || ua.contains("lighthouse")
                || ua.contains("pagespeed")
                || ua.contains("uptimerobot")
                || ua.contains("pingdom")
                || ua.contains("facebookexternalhit")
                || ua.contains("facebot")
                || ua.contains("curl/")
                || ua.contains("python-requests")
                || ua.contains("wget/");
        if (isBot) {
            return new UserAgentInfo(true, "DESKTOP", "Bot", "Bot");
        }

        String deviceType;
        if (ua.contains("ipad") || ua.contains("tablet") || ua.contains("playbook") || ua.contains("silk")
                || (ua.contains("android") && !ua.contains("mobile"))) {
            deviceType = "TABLET";
        } else if (ua.contains("mobile") || ua.contains("iphone") || ua.contains("ipod")
                || ua.contains("android") || ua.contains("blackberry") || ua.contains("iemobile")
                || ua.contains("opera mini") || ua.contains("windows phone")) {
            deviceType = "MOBILE";
        } else {
            deviceType = "DESKTOP";
        }

        String browser;
        if (ua.contains("fban") || ua.contains("fbav") || ua.contains("fb_iab")) {
            browser = "Facebook In-App";
        } else if (ua.contains("bytedancewebview") || ua.contains("musical_ly") || ua.contains("tiktok")) {
            browser = "TikTok In-App";
        } else if (ua.contains("zalo")) {
            browser = "Zalo In-App";
        } else if (ua.contains("edg/") || ua.contains("edga/") || ua.contains("edgios/")) {
            browser = "Edge";
        } else if (ua.contains("opr/") || ua.contains("opera")) {
            browser = "Opera";
        } else if (ua.contains("firefox") || ua.contains("fxios")) {
            browser = "Firefox";
        } else if (ua.contains("chrome") || ua.contains("crios")) {
            browser = "Chrome";
        } else if (ua.contains("safari")) {
            browser = "Safari";
        } else {
            browser = "Khác";
        }

        String os;
        if (ua.contains("iphone") || ua.contains("ipad") || ua.contains("ipod")) {
            os = "iOS";
        } else if (ua.contains("android")) {
            os = "Android";
        } else if (ua.contains("windows")) {
            os = "Windows";
        } else if (ua.contains("mac os") || ua.contains("macintosh")) {
            os = "macOS";
        } else if (ua.contains("linux")) {
            os = "Linux";
        } else {
            os = "Khác";
        }

        return new UserAgentInfo(false, deviceType, browser, os);
    }

    private static ClientMeta findActiveClientMeta(Connection conn, String apiKey) throws SQLException {
        String sql = """
                SELECT client_id, client_name FROM clients
                WHERE api_key = ? AND is_active = 1 AND (status IS NULL OR status = 'ACTIVE')
                LIMIT 1
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, apiKey);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new ClientMeta(rs.getInt("client_id"), rs.getString("client_name")) : null;
            }
        }
    }

    private static final class ClientMeta {
        final int clientId;
        final String clientName;

        ClientMeta(int clientId, String clientName) {
            this.clientId = clientId;
            this.clientName = clientName;
        }
    }

    private static void applyCorsHeaders(HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, X-API-Key, Accept");
        resp.setHeader("Access-Control-Max-Age", "86400");
    }

    private static String readRequestBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder(512);
        try (BufferedReader reader = req.getReader()) {
            char[] buffer = new char[1024];
            int total = 0;
            int read;
            while ((read = reader.read(buffer)) != -1) {
                total += read;
                if (total > MAX_BODY_CHARS) {
                    break;
                }
                sb.append(buffer, 0, read);
            }
        }
        return sb.toString();
    }

    private static String extractClientIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            int comma = xff.indexOf(',');
            return (comma >= 0 ? xff.substring(0, comma) : xff).trim();
        }
        String realIp = req.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return firstNonBlank(req.getRemoteAddr(), "0.0.0.0");
    }

    private static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                hex.append(Character.forDigit((b >> 4) & 0xF, 16));
                hex.append(Character.forDigit(b & 0xF, 16));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
        }
    }

    private static String getString(JsonObject obj, String key) {
        if (obj == null || !obj.has(key)) {
            return null;
        }
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) {
            return null;
        }
        String value = el.getAsString().trim();
        return value.isEmpty() ? null : value;
    }

    private static Integer getInt(JsonObject obj, String key) {
        if (obj == null || !obj.has(key)) {
            return null;
        }
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) {
            return null;
        }
        try {
            return el.getAsInt();
        } catch (RuntimeException ex) {
            return null;
        }
    }

    private static boolean getBoolean(JsonObject obj, String key) {
        if (obj == null || !obj.has(key)) {
            return false;
        }
        JsonElement el = obj.get(key);
        return el != null && !el.isJsonNull() && el.isJsonPrimitive() && el.getAsBoolean();
    }

    private static int clampInt(Integer value, int min, int max) {
        if (value == null) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }

    private static String firstNonBlank(String primary, String fallback) {
        if (primary != null && !primary.isBlank()) {
            return primary.trim();
        }
        if (fallback != null && !fallback.isBlank()) {
            return fallback.trim();
        }
        return null;
    }

    private static String truncate(String value, int maxLen) {
        if (value == null) {
            return null;
        }
        return value.length() <= maxLen ? value : value.substring(0, maxLen);
    }

    private static void setNullableString(PreparedStatement ps, int idx, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            ps.setNull(idx, Types.VARCHAR);
        } else {
            ps.setString(idx, value.trim());
        }
    }

    private static void writeJson(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        try (PrintWriter out = resp.getWriter()) {
            out.write(GSON.toJson(body));
        }
    }

    private static final class ParsedEvent {
        final String type;
        final String sectionId;
        final String label;
        final Integer metricValue;

        ParsedEvent(String type, String sectionId, String label, Integer metricValue) {
            this.type = type;
            this.sectionId = sectionId;
            this.label = label;
            this.metricValue = metricValue;
        }
    }
}
