package com.studio.gateway.service;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.studio.gateway.config.DBContext;

import java.net.URI;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Provides analytical queries, multi-criteria dynamic filtering, tenant-scoped RBAC queries,
 * transactional landing page + client account provisioning, and lead workflow operations.
 */
public class AnalyticsService {

    public static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter TS_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Set<String> VALID_LEAD_STATUSES = Set.of(
            "NEW", "CONTACTED", "QUALIFIED", "CONVERTED", "CANCELLED", "SPAM"
    );
    private static final Set<String> VALID_CLIENT_STATUSES = Set.of("ACTIVE", "PAUSED");
    private static final Set<String> VALID_PAGE_TYPES = Set.of("LEAD_GEN", "SALES", "CLICK_THROUGH", "PORTFOLIO");
    private static final Set<String> VALID_DEVICE_TYPES = Set.of("MOBILE", "DESKTOP", "TABLET");

    public static String normalizePageType(String raw) {
        if (raw == null || raw.isBlank()) {
            return "LEAD_GEN";
        }
        String upper = raw.trim().toUpperCase(Locale.ROOT);
        return VALID_PAGE_TYPES.contains(upper) ? upper : "LEAD_GEN";
    }

    public static class AccessDeniedException extends RuntimeException {
        public AccessDeniedException(String message) {
            super(message);
        }
    }

    public static class LeadFilter {
        public List<Integer> scopedPageIds;
        public LocalDate fromDate;
        public LocalDate toDate;
        public boolean allTime;
        public String keyword;
        public String status;
        public String utmSource;
        public String utmCampaign;
        public String sortBy;
        public String sortDir;
        public int page = 1;
        public int pageSize = 20;
    }

    public static class TrafficFilter {
        public List<Integer> scopedPageIds;
        public LocalDate fromDate;
        public LocalDate toDate;
        public boolean allTime;
        public String utmSource;
        public String utmMedium;
        public String utmCampaign;
        public String deviceType;
        public String eventType;
        public String browser;
        public String keyword;
        public int page = 1;
        public int pageSize = 20;
    }

    public static LocalDate parseDateOrDefault(String raw, LocalDate fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException ex) {
            return fallback;
        }
    }

    public static Integer parseClientId(String raw) {
        if (raw == null || raw.isBlank() || "ALL".equalsIgnoreCase(raw.trim())) {
            return null;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * Resolves tenant-scoped landing page IDs strictly according to the caller's role.
     * Returns null when ADMIN requests all pages.
     */
    public static List<Integer> resolveEffectiveScope(
            String role,
            List<Integer> allowedPageIds,
            Integer requestedPageId
    ) {
        if ("ADMIN".equalsIgnoreCase(role)) {
            return requestedPageId != null ? List.of(requestedPageId) : null;
        }
        if ("CLIENT".equalsIgnoreCase(role)) {
            List<Integer> safeAllowed = allowedPageIds == null ? List.of() : allowedPageIds;
            if (requestedPageId != null) {
                if (!safeAllowed.contains(requestedPageId)) {
                    throw new AccessDeniedException("Bạn không có quyền truy cập dữ liệu Landing Page này.");
                }
                return List.of(requestedPageId);
            }
            return safeAllowed;
        }
        throw new AccessDeniedException("Bạn không có quyền thực hiện thao tác này.");
    }

    public Map<String, Object> getOverview(
            Integer clientId,
            LocalDate fromDate,
            LocalDate toDate,
            String utmSource
    ) throws SQLException {
        List<Integer> scope = clientId != null ? List.of(clientId) : null;
        return getOverview(scope, fromDate, toDate, false, utmSource);
    }

    public Map<String, Object> getOverview(
            List<Integer> scopedPageIds,
            LocalDate fromDate,
            LocalDate toDate,
            boolean allTime,
            String utmSource
    ) throws SQLException {
        LocalDate effectiveTo = toDate != null ? toDate : LocalDate.now(VN_ZONE);
        LocalDate effectiveFrom = fromDate != null ? fromDate : effectiveTo.minusDays(29);
        if (effectiveFrom.isAfter(effectiveTo)) {
            LocalDate tmp = effectiveFrom;
            effectiveFrom = effectiveTo;
            effectiveTo = tmp;
        }

        Timestamp startTs = allTime ? null : Timestamp.valueOf(effectiveFrom.atStartOfDay());
        Timestamp endTs = allTime ? null : Timestamp.valueOf(effectiveTo.plusDays(1).atStartOfDay());

        try (Connection conn = DBContext.getConnection()) {
            Map<String, Object> kpis = fetchKpis(conn, scopedPageIds, startTs, endTs, utmSource);
            Map<String, Object> comparison = buildComparisonDeltas(
                    conn, scopedPageIds, effectiveFrom, effectiveTo, allTime, utmSource, kpis);
            List<Map<String, Object>> dailySeries = fetchDailySeries(
                    conn, scopedPageIds, effectiveFrom, effectiveTo, startTs, endTs, allTime, utmSource);
            List<Map<String, Object>> utmBreakdown = fetchUtmBreakdown(conn, scopedPageIds, startTs, endTs, utmSource);
            List<Map<String, Object>> pages = fetchPagePerformance(conn, scopedPageIds, startTs, endTs, utmSource);
            String activePageType = resolveActivePageType(pages);
            List<String> utmSources = fetchDistinctUtmSources(conn, scopedPageIds, true, true);
            List<Map<String, Object>> conversionFunnel = buildConversionFunnel(kpis, activePageType);
            List<Map<String, Object>> sectionFunnel = fetchSectionFunnel(
                    conn, scopedPageIds, startTs, endTs, utmSource, numLong(kpis.get("sessions")));
            List<Map<String, Object>> ctaLeaderboard = fetchCtaLeaderboard(conn, scopedPageIds, startTs, endTs, utmSource);
            Map<String, Object> techBreakdown = fetchTechBreakdown(conn, scopedPageIds, startTs, endTs, utmSource);
            List<Map<String, Object>> hourlyHeatmap = fetchHourlyHeatmap(conn, scopedPageIds, startTs, endTs, utmSource);
            List<Map<String, Object>> campaignBreakdown = fetchCampaignBreakdown(conn, scopedPageIds, startTs, endTs, utmSource);

            Map<String, Object> filters = new LinkedHashMap<>();
            filters.put("clientId", (scopedPageIds != null && scopedPageIds.size() == 1) ? scopedPageIds.get(0) : null);
            filters.put("fromDate", allTime ? null : effectiveFrom.toString());
            filters.put("toDate", allTime ? null : effectiveTo.toString());
            filters.put("allTime", allTime);
            filters.put("utmSource", utmSource == null || utmSource.isBlank() ? "ALL" : utmSource.trim());

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("ok", true);
            result.put("success", true);
            result.put("activePageType", activePageType);
            result.put("filters", filters);
            result.put("kpis", kpis);
            result.put("comparison", comparison);
            result.put("dailySeries", dailySeries);
            result.put("utmBreakdown", utmBreakdown);
            result.put("pages", pages);
            result.put("utmSources", utmSources);
            result.put("conversionFunnel", conversionFunnel);
            result.put("sectionFunnel", sectionFunnel);
            result.put("ctaLeaderboard", ctaLeaderboard);
            result.put("techBreakdown", techBreakdown);
            result.put("hourlyHeatmap", hourlyHeatmap);
            result.put("campaignBreakdown", campaignBreakdown);
            return result;
        }
    }

    public List<Map<String, Object>> listClients(LocalDate fromDate, LocalDate toDate) throws SQLException {
        return listClients(fromDate, toDate, null, null, null);
    }

    public List<Map<String, Object>> listClients(
            LocalDate fromDate,
            LocalDate toDate,
            List<Integer> scopedPageIds,
            String keyword,
            String statusFilter
    ) throws SQLException {
        return listClients(fromDate, toDate, scopedPageIds, keyword, statusFilter, null);
    }

    public List<Map<String, Object>> listClients(
            LocalDate fromDate,
            LocalDate toDate,
            List<Integer> scopedPageIds,
            String keyword,
            String statusFilter,
            String pageTypeFilter
    ) throws SQLException {
        LocalDate effectiveTo = toDate != null ? toDate : LocalDate.now(VN_ZONE);
        LocalDate effectiveFrom = fromDate != null ? fromDate : effectiveTo.minusDays(29);
        if (effectiveFrom.isAfter(effectiveTo)) {
            LocalDate tmp = effectiveFrom;
            effectiveFrom = effectiveTo;
            effectiveTo = tmp;
        }
        Timestamp startTs = Timestamp.valueOf(effectiveFrom.atStartOfDay());
        Timestamp endTs = Timestamp.valueOf(effectiveTo.plusDays(1).atStartOfDay());

        StringBuilder sql = new StringBuilder("""
                SELECT
                    c.client_id,
                    c.client_name,
                    c.api_key,
                    c.domain_url,
                    c.allowed_origin,
                    c.telegram_bot_token,
                    c.telegram_chat_id,
                    c.zalo_app_id,
                    c.zalo_secret_key,
                    c.zalo_access_token,
                    c.zalo_refresh_token,
                    c.zalo_recipient_id,
                    c.zalo_webhook_url,
                    c.care_plan,
                    c.plan_expires_at,
                    COALESCE(NULLIF(c.page_type, ''), 'LEAD_GEN') AS page_type,
                    COALESCE(NULLIF(c.status, ''), CASE WHEN c.is_active = 1 THEN 'ACTIVE' ELSE 'PAUSED' END) AS status,
                    c.created_at,
                    COALESCE(t.views, 0) AS views,
                    COALESCE(t.unique_visitors, 0) AS unique_visitors,
                    COALESCE(t.cta_clicks, 0) AS cta_clicks,
                    COALESCE(t.outbound_clicks, 0) AS outbound_clicks,
                    COALESCE(t.unique_outbound_visitors, 0) AS unique_outbound_visitors,
                    COALESCE(l.leads_count, 0) AS leads_count
                FROM clients c
                LEFT JOIN (
                    SELECT
                        client_id,
                        SUM(CASE WHEN event_type = 'PAGE_VIEW' THEN 1 ELSE 0 END) AS views,
                        COUNT(DISTINCT visitor_hash) AS unique_visitors,
                        SUM(CASE WHEN event_type IN ('CTA_CLICK', 'OUTBOUND_CLICK') THEN 1 ELSE 0 END) AS cta_clicks,
                        SUM(CASE WHEN event_type = 'OUTBOUND_CLICK' THEN 1 ELSE 0 END) AS outbound_clicks,
                        COUNT(DISTINCT CASE WHEN event_type = 'OUTBOUND_CLICK' THEN visitor_hash END) AS unique_outbound_visitors
                    FROM page_traffic
                    WHERE created_at >= ? AND created_at < ?
                    GROUP BY client_id
                ) t ON t.client_id = c.client_id
                LEFT JOIN (
                    SELECT client_id, COUNT(*) AS leads_count
                    FROM leads
                    WHERE created_at >= ? AND created_at < ?
                    GROUP BY client_id
                ) l ON l.client_id = c.client_id
                WHERE 1=1
                """);

        List<Object> params = new ArrayList<>();
        params.add(startTs);
        params.add(endTs);
        params.add(startTs);
        params.add(endTs);

        appendScopeFilter(sql, params, "c.client_id", scopedPageIds);

        if (statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter.trim())) {
            String normalizedStatus = statusFilter.trim().toUpperCase(Locale.ROOT);
            if (VALID_CLIENT_STATUSES.contains(normalizedStatus)) {
                sql.append(" AND COALESCE(NULLIF(c.status, ''), CASE WHEN c.is_active = 1 THEN 'ACTIVE' ELSE 'PAUSED' END) = ?");
                params.add(normalizedStatus);
            }
        }

        if (pageTypeFilter != null && !pageTypeFilter.isBlank() && !"ALL".equalsIgnoreCase(pageTypeFilter.trim())) {
            String normalizedType = pageTypeFilter.trim().toUpperCase(Locale.ROOT);
            if (VALID_PAGE_TYPES.contains(normalizedType)) {
                sql.append(" AND COALESCE(NULLIF(c.page_type, ''), 'LEAD_GEN') = ?");
                params.add(normalizedType);
            }
        }

        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
            sql.append("""
                     AND (
                        LOWER(COALESCE(c.client_name, '')) LIKE ?
                        OR LOWER(COALESCE(c.domain_url, '')) LIKE ?
                        OR EXISTS (
                            SELECT 1
                            FROM user_landing_pages ulp
                            INNER JOIN users u ON u.id = ulp.user_id
                            WHERE ulp.landing_page_id = c.client_id
                              AND (LOWER(u.username) LIKE ? OR LOWER(u.full_name) LIKE ?)
                        )
                     )
                    """);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }

        sql.append(" ORDER BY c.client_id DESC");

        List<Map<String, Object>> clients = new ArrayList<>();
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            Map<Integer, List<Map<String, Object>>> ownersMap = loadOwnersByPageMap(conn);
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = mapClientRow(rs);
                    int cid = rs.getInt("client_id");
                    List<Map<String, Object>> owners = ownersMap.getOrDefault(cid, List.of());
                    row.put("owners", owners);
                    if (!owners.isEmpty()) {
                        row.put("ownerUsername", owners.get(0).get("username"));
                        row.put("ownerFullName", owners.get(0).get("fullName"));
                    } else {
                        row.put("ownerUsername", null);
                        row.put("ownerFullName", null);
                    }
                    clients.add(row);
                }
            }
        }
        return clients;
    }

    public Map<String, Object> createClient(JsonObject payload) throws SQLException {
        String clientName = getString(payload, "clientName");
        if (clientName == null) {
            throw new IllegalArgumentException("Tên Landing Page không được để trống.");
        }

        String domainUrl = getString(payload, "domainUrl");
        String allowedOrigin = resolveAllowedOrigin(getString(payload, "allowedOrigin"), domainUrl);
        String apiKey = generateApiKey();
        String carePlan = normalizeCarePlan(getString(payload, "carePlan"));
        Date planExpiresAt = parseSqlDate(getString(payload, "planExpiresAt"));
        String pageType = normalizePageType(getString(payload, "pageType"));
        String status = normalizeClientStatus(getString(payload, "status"), "ACTIVE");
        int isActive = "ACTIVE".equals(status) ? 1 : 0;

        String clientFullName = getString(payload, "clientFullName");
        String clientUsername = getString(payload, "clientUsername");
        String clientPassword = getRawString(payload, "clientPassword");

        String insertSql = """
                INSERT INTO clients (
                    client_name, api_key, allowed_origin, domain_url,
                    telegram_bot_token, telegram_chat_id,
                    zalo_app_id, zalo_secret_key, zalo_access_token, zalo_refresh_token, zalo_recipient_id, zalo_webhook_url,
                    care_plan, plan_expires_at, page_type, status, is_active
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int newClientId = -1;
                try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, clientName);
                    ps.setString(2, apiKey);
                    ps.setString(3, allowedOrigin);
                    setNullableString(ps, 4, domainUrl);
                    setNullableString(ps, 5, getString(payload, "telegramBotToken"));
                    setNullableString(ps, 6, getString(payload, "telegramChatId"));
                    setNullableString(ps, 7, getString(payload, "zaloAppId"));
                    setNullableString(ps, 8, getString(payload, "zaloSecretKey"));
                    setNullableString(ps, 9, getString(payload, "zaloAccessToken"));
                    setNullableString(ps, 10, getString(payload, "zaloRefreshToken"));
                    setNullableString(ps, 11, getString(payload, "zaloRecipientId"));
                    setNullableString(ps, 12, getString(payload, "zaloWebhookUrl"));
                    ps.setString(13, carePlan);
                    if (planExpiresAt != null) {
                        ps.setDate(14, planExpiresAt);
                    } else {
                        ps.setNull(14, Types.DATE);
                    }
                    ps.setString(15, pageType);
                    ps.setString(16, status);
                    ps.setInt(17, isActive);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            newClientId = keys.getInt(1);
                        }
                    }
                }

                if (newClientId <= 0) {
                    throw new SQLException("Không lấy được client_id sau khi tạo mới.");
                }

                Map<String, Object> clientAccount = null;
                if (clientUsername != null && !clientUsername.isBlank()) {
                    AuthService authService = new AuthService();
                    clientAccount = authService.assignOrCreateClientUser(
                            conn,
                            newClientId,
                            clientFullName != null ? clientFullName : clientName,
                            clientUsername,
                            getString(payload, "clientEmail"),
                            clientPassword
                    );
                }

                conn.commit();

                Map<String, Object> created = findClientById(conn, newClientId);
                if (created != null && clientAccount != null) {
                    created.put("clientAccount", clientAccount);
                    created.put("ownerUsername", clientAccount.get("username"));
                    created.put("ownerFullName", clientAccount.get("fullName"));
                }
                return created;
            } catch (RuntimeException | SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public Map<String, Object> updateClient(int clientId, JsonObject payload) throws SQLException {
        try (Connection conn = DBContext.getConnection()) {
            Map<String, Object> existing = findClientById(conn, clientId);
            if (existing == null) {
                return null;
            }

            String clientName = payload.has("clientName")
                    ? getString(payload, "clientName")
                    : asString(existing.get("clientName"));
            if (clientName == null || clientName.isBlank()) {
                throw new IllegalArgumentException("Tên Landing Page không được để trống.");
            }

            String domainUrl = payload.has("domainUrl")
                    ? getString(payload, "domainUrl")
                    : asString(existing.get("domainUrl"));
            String allowedOrigin = payload.has("allowedOrigin")
                    ? resolveAllowedOrigin(getString(payload, "allowedOrigin"), domainUrl)
                    : resolveAllowedOrigin(asString(existing.get("allowedOrigin")), domainUrl);

            String telegramBotToken = payload.has("telegramBotToken")
                    ? getString(payload, "telegramBotToken")
                    : asString(existing.get("telegramBotToken"));
            String telegramChatId = payload.has("telegramChatId")
                    ? getString(payload, "telegramChatId")
                    : asString(existing.get("telegramChatId"));

            String zaloAppId = payload.has("zaloAppId")
                    ? getString(payload, "zaloAppId")
                    : asString(existing.get("zaloAppId"));
            String zaloSecretKey = payload.has("zaloSecretKey")
                    ? getString(payload, "zaloSecretKey")
                    : asString(existing.get("zaloSecretKey"));
            String zaloAccessToken = payload.has("zaloAccessToken")
                    ? getString(payload, "zaloAccessToken")
                    : asString(existing.get("zaloAccessToken"));
            String zaloRefreshToken = payload.has("zaloRefreshToken")
                    ? getString(payload, "zaloRefreshToken")
                    : asString(existing.get("zaloRefreshToken"));
            String zaloRecipientId = payload.has("zaloRecipientId")
                    ? getString(payload, "zaloRecipientId")
                    : asString(existing.get("zaloRecipientId"));
            String zaloWebhookUrl = payload.has("zaloWebhookUrl")
                    ? getString(payload, "zaloWebhookUrl")
                    : asString(existing.get("zaloWebhookUrl"));

            String carePlan = payload.has("carePlan")
                    ? normalizeCarePlan(getString(payload, "carePlan"))
                    : normalizeCarePlan(asString(existing.get("carePlan")));

            String expiresRaw = payload.has("planExpiresAt")
                    ? getString(payload, "planExpiresAt")
                    : asString(existing.get("planExpiresAt"));
            Date planExpiresAt = parseSqlDate(expiresRaw);

            String status;
            if (payload.has("status")) {
                status = normalizeClientStatus(getString(payload, "status"), "ACTIVE");
            } else if (payload.has("isActive")) {
                status = getBoolean(payload, "isActive") ? "ACTIVE" : "PAUSED";
            } else {
                status = normalizeClientStatus(asString(existing.get("status")), "ACTIVE");
            }
            int isActive = "ACTIVE".equals(status) ? 1 : 0;

            String pageType = payload.has("pageType")
                    ? normalizePageType(getString(payload, "pageType"))
                    : normalizePageType(asString(existing.get("pageType")));

            boolean regenerate = payload.has("regenerateApiKey") && getBoolean(payload, "regenerateApiKey");
            String apiKey = regenerate ? generateApiKey() : asString(existing.get("apiKey"));

            String updateSql = """
                    UPDATE clients SET
                        client_name = ?,
                        api_key = ?,
                        allowed_origin = ?,
                        domain_url = ?,
                        telegram_bot_token = ?,
                        telegram_chat_id = ?,
                        zalo_app_id = ?,
                        zalo_secret_key = ?,
                        zalo_access_token = ?,
                        zalo_refresh_token = ?,
                        zalo_recipient_id = ?,
                        zalo_webhook_url = ?,
                        care_plan = ?,
                        plan_expires_at = ?,
                        page_type = ?,
                        status = ?,
                        is_active = ?
                    WHERE client_id = ?
                    """;

            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, clientName);
                ps.setString(2, apiKey);
                ps.setString(3, allowedOrigin);
                setNullableString(ps, 4, domainUrl);
                setNullableString(ps, 5, telegramBotToken);
                setNullableString(ps, 6, telegramChatId);
                setNullableString(ps, 7, zaloAppId);
                setNullableString(ps, 8, zaloSecretKey);
                setNullableString(ps, 9, zaloAccessToken);
                setNullableString(ps, 10, zaloRefreshToken);
                setNullableString(ps, 11, zaloRecipientId);
                setNullableString(ps, 12, zaloWebhookUrl);
                ps.setString(13, carePlan);
                if (planExpiresAt != null) {
                    ps.setDate(14, planExpiresAt);
                } else {
                    ps.setNull(14, Types.DATE);
                }
                ps.setString(15, pageType);
                ps.setString(16, status);
                ps.setInt(17, isActive);
                ps.setInt(18, clientId);
                ps.executeUpdate();
            }

            // Optional additional client account assignment on edit
            String clientUsername = getString(payload, "clientUsername");
            if (clientUsername != null && !clientUsername.isBlank()) {
                AuthService authService = new AuthService();
                authService.assignOrCreateClientUser(
                        conn,
                        clientId,
                        getString(payload, "clientFullName") != null ? getString(payload, "clientFullName") : clientName,
                        clientUsername,
                        getString(payload, "clientEmail"),
                        getRawString(payload, "clientPassword")
                );
            }

            return findClientById(conn, clientId);
        }
    }

    public Map<String, Object> regenerateApiKey(int clientId) throws SQLException {
        String newKey = generateApiKey();
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE clients SET api_key = ? WHERE client_id = ?")) {
            ps.setString(1, newKey);
            ps.setInt(2, clientId);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                return null;
            }
            Map<String, Object> res = new LinkedHashMap<>();
            res.put("clientId", clientId);
            res.put("apiKey", newKey);
            return res;
        }
    }

    public List<Map<String, Object>> listLeads(
            Integer clientId,
            LocalDate fromDate,
            LocalDate toDate,
            String utmSource,
            String statusFilter,
            String searchQuery,
            int limit
    ) throws SQLException {
        LeadFilter filter = new LeadFilter();
        filter.scopedPageIds = clientId != null ? List.of(clientId) : null;
        filter.fromDate = fromDate;
        filter.toDate = toDate;
        filter.utmSource = utmSource;
        filter.status = statusFilter;
        filter.keyword = searchQuery;
        filter.page = 1;
        filter.pageSize = Math.max(1, Math.min(limit, 5000));
        Map<String, Object> result = searchLeads(filter, true);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = (List<Map<String, Object>>) result.get("leads");
        return rows;
    }

    /**
     * Multi-criteria dynamic Lead search shared between AdminApiServlet (paginated)
     * and ReportExportServlet (unpaginated full filtered export).
     */
    public Map<String, Object> searchLeads(LeadFilter filter, boolean paginate) throws SQLException {
        StringBuilder whereClause = new StringBuilder(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (!filter.allTime) {
            LocalDate effectiveTo = filter.toDate != null ? filter.toDate : LocalDate.now(VN_ZONE);
            LocalDate effectiveFrom = filter.fromDate != null ? filter.fromDate : effectiveTo.minusDays(29);
            if (effectiveFrom.isAfter(effectiveTo)) {
                LocalDate tmp = effectiveFrom;
                effectiveFrom = effectiveTo;
                effectiveTo = tmp;
            }
            whereClause.append(" AND l.created_at >= ? AND l.created_at < ?");
            params.add(Timestamp.valueOf(effectiveFrom.atStartOfDay()));
            params.add(Timestamp.valueOf(effectiveTo.plusDays(1).atStartOfDay()));
        }

        appendScopeFilter(whereClause, params, "l.client_id", filter.scopedPageIds);
        appendUtmFilter(whereClause, params, filter.utmSource, "l.utm_source");

        if (filter.utmCampaign != null && !filter.utmCampaign.isBlank()) {
            whereClause.append(" AND LOWER(COALESCE(l.utm_campaign, '')) LIKE ?");
            params.add("%" + filter.utmCampaign.trim().toLowerCase(Locale.ROOT) + "%");
        }

        if (filter.status != null && !filter.status.isBlank() && !"ALL".equalsIgnoreCase(filter.status.trim())) {
            String normalizedStatus = filter.status.trim().toUpperCase(Locale.ROOT);
            if (VALID_LEAD_STATUSES.contains(normalizedStatus)) {
                whereClause.append(" AND COALESCE(NULLIF(l.status, ''), 'NEW') = ?");
                params.add(normalizedStatus);
            }
        }

        if (filter.keyword != null && !filter.keyword.isBlank()) {
            String like = "%" + filter.keyword.trim().toLowerCase(Locale.ROOT) + "%";
            whereClause.append("""
                     AND (
                        LOWER(COALESCE(l.full_name, '')) LIKE ?
                        OR LOWER(COALESCE(l.phone, '')) LIKE ?
                        OR LOWER(COALESCE(l.email, '')) LIKE ?
                        OR LOWER(COALESCE(l.note, '')) LIKE ?
                        OR LOWER(COALESCE(l.product_name, '')) LIKE ?
                        OR LOWER(COALESCE(l.shipping_address, '')) LIKE ?
                        OR LOWER(COALESCE(l.utm_campaign, '')) LIKE ?
                        OR LOWER(COALESCE(c.client_name, '')) LIKE ?
                     )
                    """);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }

        String baseFrom = " FROM leads l INNER JOIN clients c ON c.client_id = l.client_id ";
        int page = Math.max(1, filter.page);
        int pageSize = Math.max(1, Math.min(filter.pageSize, 500));

        long total = 0L;
        List<Map<String, Object>> leads = new ArrayList<>();
        List<String> utmSources;

        try (Connection conn = DBContext.getConnection()) {
            String countSql = "SELECT COUNT(*)" + baseFrom + whereClause;
            try (PreparedStatement countPs = conn.prepareStatement(countSql)) {
                bindParams(countPs, params);
                try (ResultSet rs = countPs.executeQuery()) {
                    if (rs.next()) {
                        total = rs.getLong(1);
                    }
                }
            }

            String sortExpr = resolveLeadSortClause(filter.sortBy, filter.sortDir);
            StringBuilder dataSql = new StringBuilder("""
                    SELECT
                        l.lead_id,
                        l.client_id,
                        c.client_name,
                        COALESCE(NULLIF(c.page_type, ''), 'LEAD_GEN') AS page_type,
                        l.full_name,
                        l.phone,
                        l.email,
                        l.note,
                        l.utm_source,
                        l.utm_medium,
                        l.utm_campaign,
                        l.page_url,
                        l.ip_address,
                        COALESCE(NULLIF(l.status, ''), 'NEW') AS status,
                        l.admin_note,
                        l.session_id,
                        l.visitor_id,
                        l.journey_json,
                        l.product_name,
                        l.quantity,
                        l.shipping_address,
                        l.deal_value_vnd,
                        l.contacted_at,
                        l.converted_at,
                        TIMESTAMPDIFF(MINUTE, l.created_at, COALESCE(l.contacted_at, CURRENT_TIMESTAMP)) AS elapsed_minutes,
                        l.created_at
                    """).append(baseFrom).append(whereClause).append(" ORDER BY ").append(sortExpr);

            List<Object> dataParams = new ArrayList<>(params);
            if (paginate) {
                int offset = (page - 1) * pageSize;
                dataSql.append(" LIMIT ? OFFSET ?");
                dataParams.add(pageSize);
                dataParams.add(offset);
            }

            try (PreparedStatement ps = conn.prepareStatement(dataSql.toString())) {
                bindParams(ps, dataParams);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String leadStatus = rs.getString("status");
                        Timestamp contactedAt = rs.getTimestamp("contacted_at");
                        Timestamp convertedAt = rs.getTimestamp("converted_at");
                        long elapsedMins = rs.getLong("elapsed_minutes");
                        Object dealObj = rs.getObject("deal_value_vnd");
                        Long dealValueVnd = (dealObj instanceof Number n) ? n.longValue() : null;
                        boolean isOverdue = "NEW".equalsIgnoreCase(leadStatus) && contactedAt == null && elapsedMins > 15;

                        Map<String, Object> row = new LinkedHashMap<>();
                        row.put("leadId", rs.getLong("lead_id"));
                        row.put("clientId", rs.getInt("client_id"));
                        row.put("clientName", rs.getString("client_name"));
                        row.put("pageType", rs.getString("page_type"));
                        row.put("fullName", rs.getString("full_name"));
                        row.put("phone", rs.getString("phone"));
                        row.put("email", rs.getString("email"));
                        row.put("note", rs.getString("note"));
                        row.put("utmSource", rs.getString("utm_source"));
                        row.put("utmMedium", rs.getString("utm_medium"));
                        row.put("utmCampaign", rs.getString("utm_campaign"));
                        row.put("pageUrl", rs.getString("page_url"));
                        row.put("ipAddress", rs.getString("ip_address"));
                        row.put("status", leadStatus);
                        row.put("adminNote", rs.getString("admin_note"));
                        row.put("sessionId", rs.getString("session_id"));
                        row.put("visitorId", rs.getString("visitor_id"));
                        row.put("journeyJson", rs.getString("journey_json"));
                        row.put("productName", rs.getString("product_name"));
                        Object qtyObj = rs.getObject("quantity");
                        row.put("quantity", (qtyObj instanceof Number qn) ? qn.intValue() : null);
                        row.put("shippingAddress", rs.getString("shipping_address"));
                        row.put("dealValueVnd", dealValueVnd);
                        row.put("contactedAt", contactedAt != null ? TS_FORMATTER.format(contactedAt.toLocalDateTime()) : null);
                        row.put("convertedAt", convertedAt != null ? TS_FORMATTER.format(convertedAt.toLocalDateTime()) : null);
                        row.put("responseMinutes", elapsedMins >= 0 ? elapsedMins : 0L);
                        row.put("isOverdue", isOverdue);
                        Timestamp createdAt = rs.getTimestamp("created_at");
                        row.put("createdAt", createdAt != null ? TS_FORMATTER.format(createdAt.toLocalDateTime()) : null);
                        leads.add(row);
                    }
                }
            }

            utmSources = fetchDistinctUtmSources(conn, filter.scopedPageIds, true, false);
        }

        int totalPages = (int) Math.max(1, (total + pageSize - 1) / pageSize);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("ok", true);
        res.put("success", true);
        res.put("leads", leads);
        res.put("total", total);
        res.put("page", page);
        res.put("pageSize", pageSize);
        res.put("totalPages", totalPages);
        res.put("utmSources", utmSources);
        return res;
    }

    /**
     * Multi-criteria dynamic Traffic search with filtered Summary KPIs (Pageviews, Unique Visitors, Leads, CVR)
     * and optional pagination, shared between AdminApiServlet and ReportExportServlet.
     */
    public Map<String, Object> searchTraffic(TrafficFilter filter, boolean paginate) throws SQLException {
        StringBuilder trafficWhere = new StringBuilder(" WHERE 1=1");
        List<Object> trafficParams = new ArrayList<>();

        StringBuilder leadWhere = new StringBuilder(" WHERE 1=1");
        List<Object> leadParams = new ArrayList<>();

        if (!filter.allTime) {
            LocalDate effectiveTo = filter.toDate != null ? filter.toDate : LocalDate.now(VN_ZONE);
            LocalDate effectiveFrom = filter.fromDate != null ? filter.fromDate : effectiveTo.minusDays(29);
            if (effectiveFrom.isAfter(effectiveTo)) {
                LocalDate tmp = effectiveFrom;
                effectiveFrom = effectiveTo;
                effectiveTo = tmp;
            }
            Timestamp startTs = Timestamp.valueOf(effectiveFrom.atStartOfDay());
            Timestamp endTs = Timestamp.valueOf(effectiveTo.plusDays(1).atStartOfDay());
            trafficWhere.append(" AND t.created_at >= ? AND t.created_at < ?");
            trafficParams.add(startTs);
            trafficParams.add(endTs);

            leadWhere.append(" AND l.created_at >= ? AND l.created_at < ?");
            leadParams.add(startTs);
            leadParams.add(endTs);
        }

        appendScopeFilter(trafficWhere, trafficParams, "t.client_id", filter.scopedPageIds);
        appendScopeFilter(leadWhere, leadParams, "l.client_id", filter.scopedPageIds);

        appendUtmFilter(trafficWhere, trafficParams, filter.utmSource, "t.utm_source");
        appendUtmFilter(leadWhere, leadParams, filter.utmSource, "l.utm_source");

        if (filter.utmMedium != null && !filter.utmMedium.isBlank()) {
            String like = "%" + filter.utmMedium.trim().toLowerCase(Locale.ROOT) + "%";
            trafficWhere.append(" AND LOWER(COALESCE(t.utm_medium, '')) LIKE ?");
            trafficParams.add(like);
            leadWhere.append(" AND LOWER(COALESCE(l.utm_medium, '')) LIKE ?");
            leadParams.add(like);
        }

        if (filter.utmCampaign != null && !filter.utmCampaign.isBlank()) {
            String like = "%" + filter.utmCampaign.trim().toLowerCase(Locale.ROOT) + "%";
            trafficWhere.append(" AND LOWER(COALESCE(t.utm_campaign, '')) LIKE ?");
            trafficParams.add(like);
            leadWhere.append(" AND LOWER(COALESCE(l.utm_campaign, '')) LIKE ?");
            leadParams.add(like);
        }

        if (filter.deviceType != null && !filter.deviceType.isBlank() && !"ALL".equalsIgnoreCase(filter.deviceType.trim())) {
            String normalizedDevice = filter.deviceType.trim().toUpperCase(Locale.ROOT);
            if (VALID_DEVICE_TYPES.contains(normalizedDevice)) {
                trafficWhere.append(" AND UPPER(COALESCE(t.device_type, 'DESKTOP')) = ?");
                trafficParams.add(normalizedDevice);
            }
        }

        if (filter.eventType != null && !filter.eventType.isBlank() && !"ALL".equalsIgnoreCase(filter.eventType.trim())) {
            trafficWhere.append(" AND UPPER(COALESCE(t.event_type, 'PAGE_VIEW')) = ?");
            trafficParams.add(filter.eventType.trim().toUpperCase(Locale.ROOT));
        }

        if (filter.browser != null && !filter.browser.isBlank() && !"ALL".equalsIgnoreCase(filter.browser.trim())) {
            trafficWhere.append(" AND LOWER(COALESCE(t.browser, '')) LIKE ?");
            trafficParams.add("%" + filter.browser.trim().toLowerCase(Locale.ROOT) + "%");
        }

        if (filter.keyword != null && !filter.keyword.isBlank()) {
            String like = "%" + filter.keyword.trim().toLowerCase(Locale.ROOT) + "%";
            trafficWhere.append("""
                     AND (
                        LOWER(COALESCE(t.page_url, '')) LIKE ?
                        OR LOWER(COALESCE(t.referrer, '')) LIKE ?
                        OR LOWER(COALESCE(t.ip_address, '')) LIKE ?
                        OR LOWER(COALESCE(c.client_name, '')) LIKE ?
                        OR LOWER(COALESCE(t.section_id, '')) LIKE ?
                        OR LOWER(COALESCE(t.element_label, '')) LIKE ?
                     )
                    """);
            trafficParams.add(like);
            trafficParams.add(like);
            trafficParams.add(like);
            trafficParams.add(like);
            trafficParams.add(like);
            trafficParams.add(like);
        }

        String baseFrom = " FROM page_traffic t INNER JOIN clients c ON c.client_id = t.client_id ";
        int page = Math.max(1, filter.page);
        int pageSize = Math.max(1, Math.min(filter.pageSize, 500));

        long totalRows = 0L;
        long totalViews = 0L;
        long uniqueVisitors = 0L;
        long ctaClicks = 0L;
        long outboundClicks = 0L;
        long totalLeads = 0L;
        List<Map<String, Object>> rows = new ArrayList<>();
        List<String> utmSources;

        try (Connection conn = DBContext.getConnection()) {
            String summarySql = """
                    SELECT
                        COUNT(*) AS total_rows,
                        COALESCE(SUM(CASE WHEN t.event_type = 'PAGE_VIEW' THEN 1 ELSE 0 END), 0) AS total_views,
                        COUNT(DISTINCT t.visitor_hash) AS unique_visitors,
                        COALESCE(SUM(CASE WHEN t.event_type IN ('CTA_CLICK', 'OUTBOUND_CLICK') THEN 1 ELSE 0 END), 0) AS cta_clicks,
                        COALESCE(SUM(CASE WHEN t.event_type = 'OUTBOUND_CLICK' THEN 1 ELSE 0 END), 0) AS outbound_clicks
                    """ + baseFrom + trafficWhere;
            try (PreparedStatement sumPs = conn.prepareStatement(summarySql)) {
                bindParams(sumPs, trafficParams);
                try (ResultSet rs = sumPs.executeQuery()) {
                    if (rs.next()) {
                        totalRows = rs.getLong("total_rows");
                        totalViews = rs.getLong("total_views");
                        uniqueVisitors = rs.getLong("unique_visitors");
                        ctaClicks = rs.getLong("cta_clicks");
                        outboundClicks = rs.getLong("outbound_clicks");
                    }
                }
            }

            String leadCountSql = "SELECT COUNT(*) FROM leads l " + leadWhere;
            try (PreparedStatement lPs = conn.prepareStatement(leadCountSql)) {
                bindParams(lPs, leadParams);
                try (ResultSet rs = lPs.executeQuery()) {
                    if (rs.next()) {
                        totalLeads = rs.getLong(1);
                    }
                }
            }

            StringBuilder dataSql = new StringBuilder("""
                    SELECT
                        t.id,
                        t.client_id,
                        c.client_name,
                        t.visitor_hash,
                        t.session_id,
                        t.event_type,
                        t.utm_source,
                        t.utm_medium,
                        t.utm_campaign,
                        t.device_type,
                        t.browser,
                        t.os,
                        t.section_id,
                        t.element_label,
                        t.metric_value,
                        t.is_returning,
                        t.page_url,
                        t.referrer,
                        t.ip_address,
                        t.created_at
                    """).append(baseFrom).append(trafficWhere).append(" ORDER BY t.created_at DESC, t.id DESC");

            List<Object> dataParams = new ArrayList<>(trafficParams);
            if (paginate) {
                int offset = (page - 1) * pageSize;
                dataSql.append(" LIMIT ? OFFSET ?");
                dataParams.add(pageSize);
                dataParams.add(offset);
            }

            try (PreparedStatement ps = conn.prepareStatement(dataSql.toString())) {
                bindParams(ps, dataParams);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Object metricObj = rs.getObject("metric_value");
                        Map<String, Object> row = new LinkedHashMap<>();
                        row.put("id", rs.getLong("id"));
                        row.put("clientId", rs.getInt("client_id"));
                        row.put("clientName", rs.getString("client_name"));
                        row.put("visitorHash", rs.getString("visitor_hash"));
                        row.put("sessionId", rs.getString("session_id"));
                        row.put("eventType", rs.getString("event_type"));
                        row.put("utmSource", rs.getString("utm_source"));
                        row.put("utmMedium", rs.getString("utm_medium"));
                        row.put("utmCampaign", rs.getString("utm_campaign"));
                        row.put("deviceType", rs.getString("device_type"));
                        row.put("browser", rs.getString("browser"));
                        row.put("os", rs.getString("os"));
                        row.put("sectionId", rs.getString("section_id"));
                        row.put("elementLabel", rs.getString("element_label"));
                        row.put("metricValue", metricObj instanceof Number n ? n.intValue() : null);
                        row.put("isReturning", rs.getInt("is_returning") == 1);
                        row.put("pageUrl", rs.getString("page_url"));
                        row.put("referrer", rs.getString("referrer"));
                        row.put("ipAddress", rs.getString("ip_address"));
                        Timestamp createdAt = rs.getTimestamp("created_at");
                        row.put("createdAt", createdAt != null ? TS_FORMATTER.format(createdAt.toLocalDateTime()) : null);
                        rows.add(row);
                    }
                }
            }

            utmSources = fetchDistinctUtmSources(conn, filter.scopedPageIds, false, true);
        }

        double conversionRate = uniqueVisitors > 0 ? round2((totalLeads * 100.0) / uniqueVisitors) : 0.0;
        Map<String, Object> kpis = new LinkedHashMap<>();
        kpis.put("totalViews", totalViews);
        kpis.put("totalEvents", totalRows);
        kpis.put("uniqueVisitors", uniqueVisitors);
        kpis.put("ctaClicks", ctaClicks);
        kpis.put("outboundClicks", outboundClicks);
        kpis.put("totalLeads", totalLeads);
        kpis.put("conversionRate", conversionRate);

        int totalPages = (int) Math.max(1, (totalRows + pageSize - 1) / pageSize);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("ok", true);
        res.put("success", true);
        res.put("traffic", rows);
        res.put("total", totalRows);
        res.put("page", page);
        res.put("pageSize", pageSize);
        res.put("totalPages", totalPages);
        res.put("kpis", kpis);
        res.put("utmSources", utmSources);
        return res;
    }

    public boolean updateLead(long leadId, String status, String adminNote, boolean hasStatus, boolean hasAdminNote)
            throws SQLException {
        return updateLead(leadId, status, adminNote, hasStatus, hasAdminNote, false, null, null);
    }

    public boolean updateLead(
            long leadId,
            String status,
            String adminNote,
            boolean hasStatus,
            boolean hasAdminNote,
            List<Integer> scopedPageIds
    ) throws SQLException {
        return updateLead(leadId, status, adminNote, hasStatus, hasAdminNote, false, null, scopedPageIds);
    }

    public boolean updateLead(
            long leadId,
            String status,
            String adminNote,
            boolean hasStatus,
            boolean hasAdminNote,
            boolean hasDealValue,
            Long dealValueVnd,
            List<Integer> scopedPageIds
    ) throws SQLException {
        if (!hasStatus && !hasAdminNote && !hasDealValue) {
            throw new IllegalArgumentException("Không có trường dữ liệu cần cập nhật.");
        }

        String normalizedStatus = null;
        if (hasStatus) {
            if (status == null || !VALID_LEAD_STATUSES.contains(status.trim().toUpperCase(Locale.ROOT))) {
                throw new IllegalArgumentException("Trạng thái Lead không hợp lệ.");
            }
            normalizedStatus = status.trim().toUpperCase(Locale.ROOT);
        }

        if (hasDealValue && dealValueVnd != null && dealValueVnd < 0) {
            throw new IllegalArgumentException("Giá trị đơn hàng không được âm.");
        }

        try (Connection conn = DBContext.getConnection()) {
            Integer leadClientId = null;
            try (PreparedStatement checkPs = conn.prepareStatement(
                    "SELECT client_id FROM leads WHERE lead_id = ? LIMIT 1")) {
                checkPs.setLong(1, leadId);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (!rs.next()) {
                        return false;
                    }
                    leadClientId = rs.getInt("client_id");
                    if (scopedPageIds != null && !scopedPageIds.contains(leadClientId)) {
                        throw new AccessDeniedException("Bạn không có quyền chỉnh sửa Lead của Landing Page khác.");
                    }
                }
            }

            List<String> assignments = new ArrayList<>();
            List<Object> params = new ArrayList<>();
            if (hasStatus) {
                assignments.add("status = ?");
                params.add(normalizedStatus);
                if ("CONTACTED".equals(normalizedStatus)
                        || "QUALIFIED".equals(normalizedStatus)
                        || "CONVERTED".equals(normalizedStatus)) {
                    assignments.add("contacted_at = COALESCE(contacted_at, CURRENT_TIMESTAMP)");
                }
                if ("QUALIFIED".equals(normalizedStatus) || "CONVERTED".equals(normalizedStatus)) {
                    assignments.add("converted_at = COALESCE(converted_at, CURRENT_TIMESTAMP)");
                }
            }
            if (hasAdminNote) {
                assignments.add("admin_note = ?");
                params.add(adminNote == null || adminNote.isBlank() ? null : adminNote.trim());
            }
            if (hasDealValue) {
                if (dealValueVnd == null) {
                    assignments.add("deal_value_vnd = NULL");
                } else {
                    assignments.add("deal_value_vnd = ?");
                    params.add(dealValueVnd);
                }
            }

            String sql = "UPDATE leads SET " + String.join(", ", assignments) + " WHERE lead_id = ?";
            params.add(leadId);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                bindParams(ps, params);
                boolean ok = ps.executeUpdate() > 0;
                if (ok && leadClientId != null) {
                    RealtimeEventBus.getInstance().publishDashboardMutated(leadClientId, "lead_updated");
                }
                return ok;
            }
        }
    }

    public String getPageDisplayName(Integer clientId) throws SQLException {
        if (clientId == null) {
            return null;
        }
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT client_name FROM clients WHERE client_id = ? LIMIT 1")) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("client_name") : null;
            }
        }
    }

    private Map<String, Object> fetchKpis(
            Connection conn,
            List<Integer> scopedPageIds,
            Timestamp startTs,
            Timestamp endTs,
            String utmSource
    ) throws SQLException {
        StringBuilder trafficSql = new StringBuilder("""
                SELECT
                    COALESCE(SUM(CASE WHEN event_type = 'PAGE_VIEW' THEN 1 ELSE 0 END), 0) AS total_views,
                    COUNT(DISTINCT visitor_hash) AS unique_visitors,
                    COALESCE(SUM(CASE WHEN event_type IN ('CTA_CLICK', 'OUTBOUND_CLICK') THEN 1 ELSE 0 END), 0) AS cta_clicks,
                    COALESCE(SUM(CASE WHEN event_type = 'OUTBOUND_CLICK' THEN 1 ELSE 0 END), 0) AS outbound_clicks,
                    COUNT(DISTINCT CASE WHEN event_type = 'OUTBOUND_CLICK' THEN visitor_hash END) AS unique_outbound_visitors
                FROM page_traffic
                WHERE 1=1
                """);
        List<Object> trafficParams = new ArrayList<>();
        appendTimestampFilter(trafficSql, trafficParams, "created_at", startTs, endTs);
        appendScopeFilter(trafficSql, trafficParams, "client_id", scopedPageIds);
        appendUtmFilter(trafficSql, trafficParams, utmSource, "utm_source");

        long totalViews = 0;
        long uniqueVisitors = 0;
        long ctaClicks = 0;
        long outboundClicks = 0;
        long uniqueOutboundVisitors = 0;
        try (PreparedStatement ps = conn.prepareStatement(trafficSql.toString())) {
            bindParams(ps, trafficParams);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalViews = rs.getLong("total_views");
                    uniqueVisitors = rs.getLong("unique_visitors");
                    ctaClicks = rs.getLong("cta_clicks");
                    outboundClicks = rs.getLong("outbound_clicks");
                    uniqueOutboundVisitors = rs.getLong("unique_outbound_visitors");
                }
            }
        }

        StringBuilder sessSql = new StringBuilder("""
                SELECT
                    COUNT(*) AS sessions,
                    COALESCE(SUM(CASE WHEN is_engaged = 1 THEN 1 ELSE 0 END), 0) AS engaged_sessions,
                    COALESCE(AVG(engaged_seconds), 0) AS avg_engaged_sec,
                    COALESCE(AVG(max_scroll_pct), 0) AS avg_scroll_pct,
                    COUNT(DISTINCT CASE WHEN is_returning = 0 THEN visitor_id END) AS new_visitors,
                    COUNT(DISTINCT CASE WHEN is_returning = 1 THEN visitor_id END) AS returning_visitors,
                    COALESCE(SUM(CASE WHEN form_started = 1 THEN 1 ELSE 0 END), 0) AS form_starts,
                    COALESCE(SUM(CASE WHEN max_scroll_pct >= 50 THEN 1 ELSE 0 END), 0) AS deep_scroll_sessions,
                    COALESCE(SUM(CASE WHEN outbound_clicks > 0 THEN 1 ELSE 0 END), 0) AS outbound_sessions
                FROM page_sessions
                WHERE 1=1
                """);
        List<Object> sessParams = new ArrayList<>();
        appendTimestampFilter(sessSql, sessParams, "started_at", startTs, endTs);
        appendScopeFilter(sessSql, sessParams, "client_id", scopedPageIds);
        appendUtmFilter(sessSql, sessParams, utmSource, "utm_source");

        long sessions = 0;
        long engagedSessions = 0;
        double avgEngagedSeconds = 0.0;
        double avgMaxScrollPct = 0.0;
        long newVisitors = 0;
        long returningVisitors = 0;
        long formStarts = 0;
        long deepScrollSessions = 0;
        long outboundSessions = 0;
        try (PreparedStatement ps = conn.prepareStatement(sessSql.toString())) {
            bindParams(ps, sessParams);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    sessions = rs.getLong("sessions");
                    engagedSessions = rs.getLong("engaged_sessions");
                    avgEngagedSeconds = round2(rs.getDouble("avg_engaged_sec"));
                    avgMaxScrollPct = round2(rs.getDouble("avg_scroll_pct"));
                    newVisitors = rs.getLong("new_visitors");
                    returningVisitors = rs.getLong("returning_visitors");
                    formStarts = rs.getLong("form_starts");
                    deepScrollSessions = rs.getLong("deep_scroll_sessions");
                    outboundSessions = rs.getLong("outbound_sessions");
                }
            }
        }

        StringBuilder leadSql = new StringBuilder("""
                SELECT
                    COUNT(*) AS total_leads,
                    COALESCE(SUM(CASE WHEN COALESCE(NULLIF(status, ''), 'NEW') IN ('QUALIFIED', 'CONVERTED') THEN 1 ELSE 0 END), 0) AS converted_leads,
                    COALESCE(SUM(CASE WHEN COALESCE(NULLIF(status, ''), 'NEW') = 'SPAM' THEN 1 ELSE 0 END), 0) AS spam_leads,
                    COALESCE(SUM(CASE WHEN COALESCE(NULLIF(status, ''), 'NEW') IN ('QUALIFIED', 'CONVERTED') THEN COALESCE(deal_value_vnd, 0) ELSE 0 END), 0) AS revenue_vnd,
                    COALESCE(SUM(CASE WHEN COALESCE(NULLIF(status, ''), 'NEW') NOT IN ('CANCELLED', 'SPAM') THEN COALESCE(deal_value_vnd, 0) ELSE 0 END), 0) AS total_order_value_vnd,
                    COALESCE(SUM(CASE WHEN COALESCE(NULLIF(status, ''), 'NEW') NOT IN ('CANCELLED', 'SPAM') AND COALESCE(deal_value_vnd, 0) > 0 THEN 1 ELSE 0 END), 0) AS valued_orders,
                    COALESCE(AVG(CASE WHEN contacted_at IS NOT NULL THEN TIMESTAMPDIFF(MINUTE, created_at, contacted_at) END), 0) AS avg_response_min,
                    COALESCE(SUM(CASE WHEN COALESCE(NULLIF(status, ''), 'NEW') = 'NEW' AND contacted_at IS NULL AND TIMESTAMPDIFF(MINUTE, created_at, CURRENT_TIMESTAMP) > 15 THEN 1 ELSE 0 END), 0) AS overdue_new_leads
                FROM leads
                WHERE 1=1
                """);
        List<Object> leadParams = new ArrayList<>();
        appendTimestampFilter(leadSql, leadParams, "created_at", startTs, endTs);
        appendScopeFilter(leadSql, leadParams, "client_id", scopedPageIds);
        appendUtmFilter(leadSql, leadParams, utmSource, "utm_source");

        long totalLeads = 0;
        long convertedLeads = 0;
        long spamLeads = 0;
        long totalRevenueVnd = 0;
        long totalOrderValueVnd = 0;
        long valuedOrders = 0;
        double avgResponseMinutes = 0.0;
        long overdueNewLeads = 0;
        try (PreparedStatement ps = conn.prepareStatement(leadSql.toString())) {
            bindParams(ps, leadParams);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalLeads = rs.getLong("total_leads");
                    convertedLeads = rs.getLong("converted_leads");
                    spamLeads = rs.getLong("spam_leads");
                    totalRevenueVnd = rs.getLong("revenue_vnd");
                    totalOrderValueVnd = rs.getLong("total_order_value_vnd");
                    valuedOrders = rs.getLong("valued_orders");
                    avgResponseMinutes = round2(rs.getDouble("avg_response_min"));
                    overdueNewLeads = rs.getLong("overdue_new_leads");
                }
            }
        }

        long totalAdSpendVnd = fetchTotalAdSpend(conn, scopedPageIds, startTs, endTs, utmSource);

        double conversionRate = uniqueVisitors > 0 ? round2((totalLeads * 100.0) / uniqueVisitors) : 0.0;
        double outboundCtr = sessions > 0
                ? round2((outboundSessions * 100.0) / sessions)
                : (uniqueVisitors > 0 ? round2((uniqueOutboundVisitors * 100.0) / uniqueVisitors) : 0.0);
        double engagedRate = sessions > 0 ? round2((engagedSessions * 100.0) / sessions) : 0.0;
        double bounceRate = sessions > 0 ? round2(100.0 - engagedRate) : 0.0;
        double formCompletionRate = formStarts > 0 ? round2(Math.min(100.0, (totalLeads * 100.0) / formStarts)) : 0.0;
        long validLeads = Math.max(0L, totalLeads - spamLeads);
        double closeRate = validLeads > 0 ? round2((convertedLeads * 100.0) / validLeads) : 0.0;
        long cplVnd = (totalAdSpendVnd > 0 && totalLeads > 0) ? Math.round((double) totalAdSpendVnd / totalLeads) : 0L;
        long costPerOutboundClickVnd = (totalAdSpendVnd > 0 && outboundClicks > 0)
                ? Math.round((double) totalAdSpendVnd / outboundClicks) : 0L;
        long aovVnd = (convertedLeads > 0 && totalRevenueVnd > 0)
                ? Math.round((double) totalRevenueVnd / convertedLeads)
                : (valuedOrders > 0 ? Math.round((double) totalOrderValueVnd / valuedOrders) : 0L);
        double roas = (totalAdSpendVnd > 0 && totalRevenueVnd > 0) ? round2((double) totalRevenueVnd / totalAdSpendVnd) : 0.0;

        Map<String, Object> kpis = new LinkedHashMap<>();
        kpis.put("totalViews", totalViews);
        kpis.put("uniqueVisitors", uniqueVisitors);
        kpis.put("ctaClicks", ctaClicks);
        kpis.put("outboundClicks", outboundClicks);
        kpis.put("outboundSessions", outboundSessions);
        kpis.put("uniqueOutboundVisitors", uniqueOutboundVisitors);
        kpis.put("outboundCtr", outboundCtr);
        kpis.put("totalLeads", totalLeads);
        kpis.put("conversionRate", conversionRate);
        kpis.put("sessions", sessions);
        kpis.put("engagedSessions", engagedSessions);
        kpis.put("engagedRate", engagedRate);
        kpis.put("bounceRate", bounceRate);
        kpis.put("avgEngagedSeconds", avgEngagedSeconds);
        kpis.put("avgMaxScrollPct", avgMaxScrollPct);
        kpis.put("newVisitors", newVisitors);
        kpis.put("returningVisitors", returningVisitors);
        kpis.put("formStarts", formStarts);
        kpis.put("formCompletionRate", formCompletionRate);
        kpis.put("deepScrollSessions", deepScrollSessions);
        kpis.put("convertedLeads", convertedLeads);
        kpis.put("spamLeads", spamLeads);
        kpis.put("closeRate", closeRate);
        kpis.put("totalRevenueVnd", totalRevenueVnd);
        kpis.put("totalOrderValueVnd", totalOrderValueVnd);
        kpis.put("valuedOrders", valuedOrders);
        kpis.put("aovVnd", aovVnd);
        kpis.put("avgResponseMinutes", avgResponseMinutes);
        kpis.put("overdueNewLeads", overdueNewLeads);
        kpis.put("totalAdSpendVnd", totalAdSpendVnd);
        kpis.put("cplVnd", cplVnd);
        kpis.put("costPerOutboundClickVnd", costPerOutboundClickVnd);
        kpis.put("roas", roas);
        return kpis;
    }

    private Map<String, Object> buildComparisonDeltas(
            Connection conn,
            List<Integer> scopedPageIds,
            LocalDate effectiveFrom,
            LocalDate effectiveTo,
            boolean allTime,
            String utmSource,
            Map<String, Object> currentKpis
    ) throws SQLException {
        Map<String, Object> comp = new LinkedHashMap<>();
        if (allTime || effectiveFrom == null || effectiveTo == null) {
            comp.put("enabled", false);
            return comp;
        }
        long days = ChronoUnit.DAYS.between(effectiveFrom, effectiveTo) + 1;
        LocalDate prevTo = effectiveFrom.minusDays(1);
        LocalDate prevFrom = prevTo.minusDays(days - 1);
        Timestamp prevStart = Timestamp.valueOf(prevFrom.atStartOfDay());
        Timestamp prevEnd = Timestamp.valueOf(prevTo.plusDays(1).atStartOfDay());

        Map<String, Object> prevKpis = fetchKpis(conn, scopedPageIds, prevStart, prevEnd, utmSource);
        comp.put("enabled", true);
        comp.put("previousFromDate", prevFrom.toString());
        comp.put("previousToDate", prevTo.toString());
        comp.put("viewsDeltaPct", calcDeltaPct(numDbl(currentKpis.get("totalViews")), numDbl(prevKpis.get("totalViews"))));
        comp.put("visitorsDeltaPct", calcDeltaPct(numDbl(currentKpis.get("uniqueVisitors")), numDbl(prevKpis.get("uniqueVisitors"))));
        comp.put("leadsDeltaPct", calcDeltaPct(numDbl(currentKpis.get("totalLeads")), numDbl(prevKpis.get("totalLeads"))));
        comp.put("crDeltaPct", calcDeltaPct(numDbl(currentKpis.get("conversionRate")), numDbl(prevKpis.get("conversionRate"))));
        comp.put("engagedRateDeltaPct", calcDeltaPct(numDbl(currentKpis.get("engagedRate")), numDbl(prevKpis.get("engagedRate"))));
        comp.put("revenueDeltaPct", calcDeltaPct(numDbl(currentKpis.get("totalRevenueVnd")), numDbl(prevKpis.get("totalRevenueVnd"))));
        comp.put("outboundClicksDeltaPct", calcDeltaPct(numDbl(currentKpis.get("outboundClicks")), numDbl(prevKpis.get("outboundClicks"))));
        return comp;
    }

    private static String resolveActivePageType(List<Map<String, Object>> pages) {
        if (pages == null || pages.isEmpty()) {
            return "LEAD_GEN";
        }
        Set<String> types = new LinkedHashSet<>();
        for (Map<String, Object> p : pages) {
            types.add(normalizePageType(asString(p.get("pageType"))));
        }
        return types.size() == 1 ? types.iterator().next() : "MIXED";
    }

    private List<Map<String, Object>> buildConversionFunnel(Map<String, Object> kpis, String activePageType) {
        long sessions = numLong(kpis.get("sessions"));
        long baseVisitors = sessions > 0 ? sessions : numLong(kpis.get("uniqueVisitors"));
        long deepScroll = numLong(kpis.get("deepScrollSessions"));

        List<Map<String, Object>> steps = new ArrayList<>();
        if ("CLICK_THROUGH".equals(activePageType)) {
            long outboundSessions = numLong(kpis.get("outboundSessions"));
            long outboundStep = outboundSessions > 0 ? outboundSessions : numLong(kpis.get("outboundClicks"));
            steps.add(funnelStep("Truy cập phiên", baseVisitors, baseVisitors));
            steps.add(funnelStep("Đọc sâu (Cuộn ≥ 50%)", deepScroll, baseVisitors));
            steps.add(funnelStep("Bấm chuyển tiếp đích (Zalo / Sàn / Giỏ hàng)", outboundStep, baseVisitors));
            return steps;
        }

        long formStarts = numLong(kpis.get("formStarts"));
        long totalLeads = numLong(kpis.get("totalLeads"));
        long converted = numLong(kpis.get("convertedLeads"));
        if ("SALES".equals(activePageType)) {
            steps.add(funnelStep("Truy cập phiên", baseVisitors, baseVisitors));
            steps.add(funnelStep("Đọc sâu (Cuộn ≥ 50%)", deepScroll, baseVisitors));
            steps.add(funnelStep("Bắt đầu điền đơn", formStarts, baseVisitors));
            steps.add(funnelStep("Đặt hàng trên trang", totalLeads, baseVisitors));
            steps.add(funnelStep("Đơn chốt / Đã thanh toán", converted, baseVisitors));
            return steps;
        }

        steps.add(funnelStep("Truy cập phiên", baseVisitors, baseVisitors));
        steps.add(funnelStep("Đọc sâu (Cuộn ≥ 50%)", deepScroll, baseVisitors));
        steps.add(funnelStep("Bắt đầu điền Form", formStarts, baseVisitors));
        steps.add(funnelStep("Gửi thông tin (Leads)", totalLeads, baseVisitors));
        steps.add(funnelStep("Chốt đơn / Chuyển đổi", converted, baseVisitors));
        return steps;
    }

    private static Map<String, Object> funnelStep(String label, long count, long base) {
        Map<String, Object> step = new LinkedHashMap<>();
        step.put("label", label);
        step.put("count", count);
        step.put("pct", base > 0 ? round2((count * 100.0) / base) : 0.0);
        return step;
    }

    private List<Map<String, Object>> fetchSectionFunnel(
            Connection conn,
            List<Integer> scopedPageIds,
            Timestamp startTs,
            Timestamp endTs,
            String utmSource,
            long totalSessions
    ) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT sections_viewed
                FROM page_sessions
                WHERE sections_viewed IS NOT NULL AND TRIM(sections_viewed) <> ''
                """);
        List<Object> params = new ArrayList<>();
        appendTimestampFilter(sql, params, "started_at", startTs, endTs);
        appendScopeFilter(sql, params, "client_id", scopedPageIds);
        appendUtmFilter(sql, params, utmSource, "utm_source");
        sql.append(" ORDER BY started_at DESC LIMIT 10000");

        Map<String, Long> sectionCounts = new LinkedHashMap<>();
        long sampleSessions = 0;
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String csv = rs.getString("sections_viewed");
                    if (csv == null || csv.isBlank()) continue;
                    sampleSessions++;
                    Set<String> seenInRow = new LinkedHashSet<>();
                    for (String token : csv.split(",")) {
                        String sec = token.trim();
                        if (!sec.isEmpty() && seenInRow.add(sec)) {
                            sectionCounts.put(sec, sectionCounts.getOrDefault(sec, 0L) + 1L);
                        }
                    }
                }
            }
        }

        long denom = totalSessions > 0 ? totalSessions : sampleSessions;
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map.Entry<String, Long> e : sectionCounts.entrySet()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("sectionId", e.getKey());
            row.put("sessions", e.getValue());
            row.put("pctOfSessions", denom > 0 ? round2((e.getValue() * 100.0) / denom) : 0.0);
            out.add(row);
        }
        out.sort(Comparator.<Map<String, Object>>comparingLong(m -> ((Number) m.get("sessions")).longValue()).reversed());
        return out.size() > 10 ? out.subList(0, 10) : out;
    }

    private List<Map<String, Object>> fetchCtaLeaderboard(
            Connection conn,
            List<Integer> scopedPageIds,
            Timestamp startTs,
            Timestamp endTs,
            String utmSource
    ) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT
                    COALESCE(NULLIF(TRIM(element_label), ''), 'Nút CTA (mặc định)') AS cta_label,
                    COALESCE(NULLIF(TRIM(section_id), ''), '—') AS sec_id,
                    event_type,
                    COUNT(*) AS clicks
                FROM page_traffic
                WHERE event_type IN ('CTA_CLICK', 'OUTBOUND_CLICK')
                """);
        List<Object> params = new ArrayList<>();
        appendTimestampFilter(sql, params, "created_at", startTs, endTs);
        appendScopeFilter(sql, params, "client_id", scopedPageIds);
        appendUtmFilter(sql, params, utmSource, "utm_source");
        sql.append(" GROUP BY cta_label, sec_id, event_type ORDER BY clicks DESC LIMIT 8");

        List<Map<String, Object>> list = new ArrayList<>();
        long totalClicks = 0;
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long clicks = rs.getLong("clicks");
                    totalClicks += clicks;
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("label", rs.getString("cta_label"));
                    row.put("sectionId", rs.getString("sec_id"));
                    row.put("eventType", rs.getString("event_type"));
                    row.put("clicks", clicks);
                    list.add(row);
                }
            }
        }
        for (Map<String, Object> row : list) {
            long clicks = ((Number) row.get("clicks")).longValue();
            row.put("sharePercent", totalClicks > 0 ? round2((clicks * 100.0) / totalClicks) : 0.0);
        }
        return list;
    }

    private Map<String, Object> fetchTechBreakdown(
            Connection conn,
            List<Integer> scopedPageIds,
            Timestamp startTs,
            Timestamp endTs,
            String utmSource
    ) throws SQLException {
        List<Map<String, Object>> devices = queryTechGroup(conn, "COALESCE(NULLIF(device_type, ''), 'DESKTOP')", scopedPageIds, startTs, endTs, utmSource, 5);
        List<Map<String, Object>> browsers = queryTechGroup(conn, "COALESCE(NULLIF(browser, ''), 'Khác')", scopedPageIds, startTs, endTs, utmSource, 6);
        List<Map<String, Object>> osList = queryTechGroup(conn, "COALESCE(NULLIF(os, ''), 'Khác')", scopedPageIds, startTs, endTs, utmSource, 6);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("devices", devices);
        res.put("browsers", browsers);
        res.put("osList", osList);
        return res;
    }

    private List<Map<String, Object>> queryTechGroup(
            Connection conn,
            String groupExpr,
            List<Integer> scopedPageIds,
            Timestamp startTs,
            Timestamp endTs,
            String utmSource,
            int limit
    ) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT ")
                .append(groupExpr)
                .append(" AS item_name, COUNT(*) AS sessions, COALESCE(SUM(has_lead), 0) AS leads FROM page_sessions WHERE 1=1");
        List<Object> params = new ArrayList<>();
        appendTimestampFilter(sql, params, "started_at", startTs, endTs);
        appendScopeFilter(sql, params, "client_id", scopedPageIds);
        appendUtmFilter(sql, params, utmSource, "utm_source");
        sql.append(" GROUP BY item_name ORDER BY sessions DESC LIMIT ").append(limit);

        List<Map<String, Object>> rows = new ArrayList<>();
        long total = 0;
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long cnt = rs.getLong("sessions");
                    total += cnt;
                    Map<String, Object> r = new LinkedHashMap<>();
                    r.put("name", rs.getString("item_name"));
                    r.put("sessions", cnt);
                    r.put("leads", rs.getLong("leads"));
                    rows.add(r);
                }
            }
        }
        for (Map<String, Object> r : rows) {
            long cnt = ((Number) r.get("sessions")).longValue();
            r.put("sharePercent", total > 0 ? round2((cnt * 100.0) / total) : 0.0);
        }
        return rows;
    }

    private List<Map<String, Object>> fetchHourlyHeatmap(
            Connection conn,
            List<Integer> scopedPageIds,
            Timestamp startTs,
            Timestamp endTs,
            String utmSource
    ) throws SQLException {
        long[] sessByHour = new long[24];
        long[] leadsByHour = new long[24];
        long[] outboundByHour = new long[24];

        StringBuilder sessSql = new StringBuilder("SELECT HOUR(started_at) AS hr, COUNT(*) AS cnt FROM page_sessions WHERE 1=1");
        List<Object> sParams = new ArrayList<>();
        appendTimestampFilter(sessSql, sParams, "started_at", startTs, endTs);
        appendScopeFilter(sessSql, sParams, "client_id", scopedPageIds);
        appendUtmFilter(sessSql, sParams, utmSource, "utm_source");
        sessSql.append(" GROUP BY HOUR(started_at)");
        try (PreparedStatement ps = conn.prepareStatement(sessSql.toString())) {
            bindParams(ps, sParams);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int hr = rs.getInt("hr");
                    if (hr >= 0 && hr < 24) {
                        sessByHour[hr] = rs.getLong("cnt");
                    }
                }
            }
        }

        StringBuilder leadSql = new StringBuilder("SELECT HOUR(created_at) AS hr, COUNT(*) AS cnt FROM leads WHERE 1=1");
        List<Object> lParams = new ArrayList<>();
        appendTimestampFilter(leadSql, lParams, "created_at", startTs, endTs);
        appendScopeFilter(leadSql, lParams, "client_id", scopedPageIds);
        appendUtmFilter(leadSql, lParams, utmSource, "utm_source");
        leadSql.append(" GROUP BY HOUR(created_at)");
        try (PreparedStatement ps = conn.prepareStatement(leadSql.toString())) {
            bindParams(ps, lParams);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int hr = rs.getInt("hr");
                    if (hr >= 0 && hr < 24) {
                        leadsByHour[hr] = rs.getLong("cnt");
                    }
                }
            }
        }

        StringBuilder outSql = new StringBuilder("SELECT HOUR(created_at) AS hr, COUNT(*) AS cnt FROM page_traffic WHERE event_type = 'OUTBOUND_CLICK'");
        List<Object> oParams = new ArrayList<>();
        appendTimestampFilter(outSql, oParams, "created_at", startTs, endTs);
        appendScopeFilter(outSql, oParams, "client_id", scopedPageIds);
        appendUtmFilter(outSql, oParams, utmSource, "utm_source");
        outSql.append(" GROUP BY HOUR(created_at)");
        try (PreparedStatement ps = conn.prepareStatement(outSql.toString())) {
            bindParams(ps, oParams);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int hr = rs.getInt("hr");
                    if (hr >= 0 && hr < 24) {
                        outboundByHour[hr] = rs.getLong("cnt");
                    }
                }
            }
        }

        List<Map<String, Object>> hours = new ArrayList<>(24);
        for (int h = 0; h < 24; h++) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("hour", h);
            item.put("label", (h < 10 ? "0" : "") + h + "h");
            item.put("sessions", sessByHour[h]);
            item.put("leads", leadsByHour[h]);
            item.put("outboundClicks", outboundByHour[h]);
            hours.add(item);
        }
        return hours;
    }

    private List<Map<String, Object>> fetchCampaignBreakdown(
            Connection conn,
            List<Integer> scopedPageIds,
            Timestamp startTs,
            Timestamp endTs,
            String utmSource
    ) throws SQLException {
        Map<String, long[]> map = new LinkedHashMap<>();
        Map<String, String[]> labels = new HashMap<>();

        StringBuilder sessSql = new StringBuilder("""
                SELECT
                    COALESCE(NULLIF(TRIM(utm_source), ''), 'Direct') AS src,
                    COALESCE(NULLIF(TRIM(utm_campaign), ''), '(Không gắn chiến dịch)') AS camp,
                    COUNT(*) AS sessions,
                    COALESCE(SUM(is_engaged), 0) AS engaged,
                    COALESCE(SUM(outbound_clicks), 0) AS outbound_clicks
                FROM page_sessions
                WHERE 1=1
                """);
        List<Object> sParams = new ArrayList<>();
        appendTimestampFilter(sessSql, sParams, "started_at", startTs, endTs);
        appendScopeFilter(sessSql, sParams, "client_id", scopedPageIds);
        appendUtmFilter(sessSql, sParams, utmSource, "utm_source");
        sessSql.append(" GROUP BY src, camp");
        try (PreparedStatement ps = conn.prepareStatement(sessSql.toString())) {
            bindParams(ps, sParams);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String src = rs.getString("src");
                    String camp = rs.getString("camp");
                    String key = src.toLowerCase(Locale.ROOT) + "|" + camp.toLowerCase(Locale.ROOT);
                    labels.putIfAbsent(key, new String[]{src, camp});
                    long[] acc = map.computeIfAbsent(key, k -> new long[7]);
                    acc[0] += rs.getLong("sessions");
                    acc[1] += rs.getLong("engaged");
                    acc[6] += rs.getLong("outbound_clicks");
                }
            }
        }

        StringBuilder leadSql = new StringBuilder("""
                SELECT
                    COALESCE(NULLIF(TRIM(utm_source), ''), 'Direct') AS src,
                    COALESCE(NULLIF(TRIM(utm_campaign), ''), '(Không gắn chiến dịch)') AS camp,
                    COUNT(*) AS leads_cnt,
                    COALESCE(SUM(CASE WHEN COALESCE(NULLIF(status, ''), 'NEW') IN ('QUALIFIED', 'CONVERTED') THEN 1 ELSE 0 END), 0) AS conv_cnt,
                    COALESCE(SUM(CASE WHEN COALESCE(NULLIF(status, ''), 'NEW') IN ('QUALIFIED', 'CONVERTED') THEN COALESCE(deal_value_vnd, 0) ELSE 0 END), 0) AS rev_vnd
                FROM leads
                WHERE 1=1
                """);
        List<Object> lParams = new ArrayList<>();
        appendTimestampFilter(leadSql, lParams, "created_at", startTs, endTs);
        appendScopeFilter(leadSql, lParams, "client_id", scopedPageIds);
        appendUtmFilter(leadSql, lParams, utmSource, "utm_source");
        leadSql.append(" GROUP BY src, camp");
        try (PreparedStatement ps = conn.prepareStatement(leadSql.toString())) {
            bindParams(ps, lParams);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String src = rs.getString("src");
                    String camp = rs.getString("camp");
                    String key = src.toLowerCase(Locale.ROOT) + "|" + camp.toLowerCase(Locale.ROOT);
                    labels.putIfAbsent(key, new String[]{src, camp});
                    long[] acc = map.computeIfAbsent(key, k -> new long[7]);
                    acc[2] += rs.getLong("leads_cnt");
                    acc[3] += rs.getLong("conv_cnt");
                    acc[4] += rs.getLong("rev_vnd");
                }
            }
        }

        StringBuilder spendSql = new StringBuilder("""
                SELECT
                    COALESCE(NULLIF(TRIM(utm_source), ''), 'Direct') AS src,
                    COALESCE(NULLIF(TRIM(utm_campaign), ''), '(Không gắn chiến dịch)') AS camp,
                    COALESCE(SUM(amount_vnd), 0) AS spend_vnd
                FROM campaign_ad_spend
                WHERE 1=1
                """);
        List<Object> spParams = new ArrayList<>();
        if (startTs != null && endTs != null) {
            spendSql.append(" AND spend_date >= ? AND spend_date < ?");
            spParams.add(new Date(startTs.getTime()));
            spParams.add(new Date(endTs.getTime()));
        }
        appendScopeFilter(spendSql, spParams, "client_id", scopedPageIds);
        appendUtmFilter(spendSql, spParams, utmSource, "utm_source");
        spendSql.append(" GROUP BY src, camp");
        try (PreparedStatement ps = conn.prepareStatement(spendSql.toString())) {
            bindParams(ps, spParams);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String src = rs.getString("src");
                    String camp = rs.getString("camp");
                    String key = src.toLowerCase(Locale.ROOT) + "|" + camp.toLowerCase(Locale.ROOT);
                    labels.putIfAbsent(key, new String[]{src, camp});
                    long[] acc = map.computeIfAbsent(key, k -> new long[7]);
                    acc[5] += rs.getLong("spend_vnd");
                }
            }
        }

        List<Map<String, Object>> out = new ArrayList<>();
        for (Map.Entry<String, long[]> e : map.entrySet()) {
            String[] pair = labels.get(e.getKey());
            long[] v = e.getValue();
            long sess = v[0];
            long eng = v[1];
            long leads = v[2];
            long conv = v[3];
            long rev = v[4];
            long spend = v[5];
            long outbound = v[6];
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("utmSource", pair[0]);
            item.put("utmCampaign", pair[1]);
            item.put("sessions", sess);
            item.put("engagedRate", sess > 0 ? round2((eng * 100.0) / sess) : 0.0);
            item.put("leads", leads);
            item.put("outboundClicks", outbound);
            item.put("convertedLeads", conv);
            item.put("revenueVnd", rev);
            item.put("adSpendVnd", spend);
            item.put("cplVnd", (spend > 0 && leads > 0) ? Math.round((double) spend / leads) : 0L);
            item.put("cpocVnd", (spend > 0 && outbound > 0) ? Math.round((double) spend / outbound) : 0L);
            item.put("roas", (spend > 0 && rev > 0) ? round2((double) rev / spend) : 0.0);
            out.add(item);
        }
        out.sort(Comparator
                .<Map<String, Object>>comparingLong(m -> ((Number) m.get("leads")).longValue())
                .thenComparingLong(m -> ((Number) m.get("sessions")).longValue())
                .reversed());
        return out.size() > 15 ? out.subList(0, 15) : out;
    }

    private long fetchTotalAdSpend(
            Connection conn,
            List<Integer> scopedPageIds,
            Timestamp startTs,
            Timestamp endTs,
            String utmSource
    ) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COALESCE(SUM(amount_vnd), 0) FROM campaign_ad_spend WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (startTs != null && endTs != null) {
            sql.append(" AND spend_date >= ? AND spend_date < ?");
            params.add(new Date(startTs.getTime()));
            params.add(new Date(endTs.getTime()));
        }
        appendScopeFilter(sql, params, "client_id", scopedPageIds);
        appendUtmFilter(sql, params, utmSource, "utm_source");
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        }
    }

    public Map<String, Object> getRealtimeSnapshot(List<Integer> scopedPageIds) throws SQLException {
        try (Connection conn = DBContext.getConnection()) {
            StringBuilder sql = new StringBuilder("""
                    SELECT
                        ps.session_id,
                        ps.client_id,
                        c.client_name,
                        ps.device_type,
                        ps.browser,
                        ps.utm_source,
                        ps.engaged_seconds,
                        ps.max_scroll_pct,
                        TIMESTAMPDIFF(SECOND, ps.last_seen_at, CURRENT_TIMESTAMP) AS idle_seconds
                    FROM page_sessions ps
                    INNER JOIN clients c ON c.client_id = ps.client_id
                    WHERE ps.last_seen_at >= DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 5 MINUTE)
                    """);
            List<Object> params = new ArrayList<>();
            appendScopeFilter(sql, params, "ps.client_id", scopedPageIds);
            sql.append(" ORDER BY ps.last_seen_at DESC LIMIT 100");

            List<Map<String, Object>> recent = new ArrayList<>();
            Map<Integer, Map<String, Object>> byPageMap = new LinkedHashMap<>();
            long totalActive = 0;

            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                bindParams(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        totalActive++;
                        int cid = rs.getInt("client_id");
                        String cname = rs.getString("client_name");
                        Map<String, Object> pEntry = byPageMap.computeIfAbsent(cid, k -> {
                            Map<String, Object> m = new LinkedHashMap<>();
                            m.put("clientId", cid);
                            m.put("clientName", cname);
                            m.put("activeVisitors", 0L);
                            return m;
                        });
                        pEntry.put("activeVisitors", ((Number) pEntry.get("activeVisitors")).longValue() + 1L);

                        if (recent.size() < 10) {
                            Map<String, Object> item = new LinkedHashMap<>();
                            String sid = rs.getString("session_id");
                            item.put("sessionShort", sid != null && sid.length() > 10 ? sid.substring(sid.length() - 8) : sid);
                            item.put("clientId", cid);
                            item.put("clientName", cname);
                            item.put("deviceType", rs.getString("device_type"));
                            item.put("browser", rs.getString("browser"));
                            item.put("utmSource", rs.getString("utm_source") != null ? rs.getString("utm_source") : "Direct");
                            item.put("engagedSeconds", rs.getInt("engaged_seconds"));
                            item.put("maxScrollPct", rs.getInt("max_scroll_pct"));
                            item.put("idleSeconds", Math.max(0, rs.getInt("idle_seconds")));
                            recent.add(item);
                        }
                    }
                }
            }

            Map<String, Object> out = new LinkedHashMap<>();
            out.put("ok", true);
            out.put("success", true);
            out.put("activeVisitors5m", totalActive);
            out.put("activePagesCount", byPageMap.size());
            out.put("byPage", new ArrayList<>(byPageMap.values()));
            out.put("recentSessions", recent);
            return out;
        }
    }

    public Map<String, Object> listAdSpend(
            List<Integer> scopedPageIds,
            LocalDate fromDate,
            LocalDate toDate,
            boolean allTime
    ) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT a.id, a.client_id, c.client_name, a.spend_date, a.utm_source, a.utm_campaign, a.amount_vnd, a.note, a.created_at
                FROM campaign_ad_spend a
                INNER JOIN clients c ON c.client_id = a.client_id
                WHERE 1=1
                """);
        List<Object> params = new ArrayList<>();
        if (!allTime && fromDate != null && toDate != null) {
            sql.append(" AND a.spend_date >= ? AND a.spend_date <= ?");
            params.add(Date.valueOf(fromDate));
            params.add(Date.valueOf(toDate));
        }
        appendScopeFilter(sql, params, "a.client_id", scopedPageIds);
        sql.append(" ORDER BY a.spend_date DESC, a.id DESC LIMIT 200");

        List<Map<String, Object>> items = new ArrayList<>();
        long totalSpend = 0;
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long amt = rs.getLong("amount_vnd");
                    totalSpend += amt;
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getLong("id"));
                    row.put("clientId", rs.getInt("client_id"));
                    row.put("clientName", rs.getString("client_name"));
                    Date sd = rs.getDate("spend_date");
                    row.put("spendDate", sd != null ? sd.toLocalDate().toString() : null);
                    row.put("utmSource", rs.getString("utm_source"));
                    row.put("utmCampaign", rs.getString("utm_campaign"));
                    row.put("amountVnd", amt);
                    row.put("note", rs.getString("note"));
                    items.add(row);
                }
            }
        }
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("ok", true);
        res.put("success", true);
        res.put("items", items);
        res.put("totalAmountVnd", totalSpend);
        return res;
    }

    public Map<String, Object> createAdSpend(JsonObject payload, List<Integer> effectiveScope) throws SQLException {
        Integer clientId = null;
        if (payload.has("clientId") && !payload.get("clientId").isJsonNull()) {
            try {
                clientId = payload.get("clientId").getAsInt();
            } catch (RuntimeException ignored) {
                clientId = null;
            }
        }
        if (clientId == null && effectiveScope != null && effectiveScope.size() == 1) {
            clientId = effectiveScope.get(0);
        }
        if (clientId == null || clientId <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn Landing Page hợp lệ.");
        }
        if (effectiveScope != null && !effectiveScope.contains(clientId)) {
            throw new AccessDeniedException("Bạn không có quyền nhập chi phí cho Landing Page khác.");
        }

        LocalDate spendDate = parseDateOrDefault(getString(payload, "spendDate"), LocalDate.now(VN_ZONE));
        String utmSource = getString(payload, "utmSource");
        if (utmSource == null) utmSource = "Facebook";
        String utmCampaign = getString(payload, "utmCampaign");
        if (utmCampaign == null) utmCampaign = "";

        long amountVnd = -1;
        if (payload.has("amountVnd") && !payload.get("amountVnd").isJsonNull()) {
            try {
                amountVnd = payload.get("amountVnd").getAsLong();
            } catch (RuntimeException ignored) {
                amountVnd = -1;
            }
        }
        if (amountVnd <= 0) {
            throw new IllegalArgumentException("Số tiền chi phí Ads phải lớn hơn 0.");
        }
        String note = getString(payload, "note");

        String insertSql = """
                INSERT INTO campaign_ad_spend (client_id, spend_date, utm_source, utm_campaign, amount_vnd, note)
                VALUES (?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    id = LAST_INSERT_ID(id),
                    amount_vnd = VALUES(amount_vnd),
                    note = COALESCE(VALUES(note), note)
                """;
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, clientId);
            ps.setDate(2, Date.valueOf(spendDate));
            ps.setString(3, utmSource.length() <= 100 ? utmSource : utmSource.substring(0, 100));
            ps.setString(4, utmCampaign.length() <= 100 ? utmCampaign : utmCampaign.substring(0, 100));
            ps.setLong(5, amountVnd);
            setNullableString(ps, 6, note);
            ps.executeUpdate();
            long id = 0;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) id = keys.getLong(1);
            }
            Map<String, Object> created = new LinkedHashMap<>();
            created.put("id", id);
            created.put("clientId", clientId);
            created.put("spendDate", spendDate.toString());
            created.put("utmSource", utmSource);
            created.put("utmCampaign", utmCampaign);
            created.put("amountVnd", amountVnd);
            created.put("note", note);
            RealtimeEventBus.getInstance().publishDashboardMutated(clientId, "ad_spend_created");
            return created;
        }
    }

    public boolean deleteAdSpend(long id, List<Integer> scopedPageIds) throws SQLException {
        try (Connection conn = DBContext.getConnection()) {
            Integer cid = null;
            try (PreparedStatement check = conn.prepareStatement(
                    "SELECT client_id FROM campaign_ad_spend WHERE id = ? LIMIT 1")) {
                check.setLong(1, id);
                try (ResultSet rs = check.executeQuery()) {
                    if (!rs.next()) return false;
                    cid = rs.getInt("client_id");
                    if (scopedPageIds != null && !scopedPageIds.contains(cid)) {
                        throw new AccessDeniedException("Bạn không có quyền xóa chi phí của Landing Page khác.");
                    }
                }
            }
            try (PreparedStatement del = conn.prepareStatement("DELETE FROM campaign_ad_spend WHERE id = ?")) {
                del.setLong(1, id);
                boolean ok = del.executeUpdate() > 0;
                if (ok && cid != null) {
                    RealtimeEventBus.getInstance().publishDashboardMutated(cid, "ad_spend_deleted");
                }
                return ok;
            }
        }
    }

    private static void appendTimestampFilter(
            StringBuilder sql,
            List<Object> params,
            String colExpr,
            Timestamp startTs,
            Timestamp endTs
    ) {
        if (startTs != null && endTs != null) {
            sql.append(" AND ").append(colExpr).append(" >= ? AND ").append(colExpr).append(" < ?");
            params.add(startTs);
            params.add(endTs);
        }
    }

    private static Double calcDeltaPct(double curr, double prev) {
        if (prev == 0.0) {
            return curr > 0.0 ? 100.0 : null;
        }
        return round2(((curr - prev) * 100.0) / prev);
    }

    private static long numLong(Object val) {
        return val instanceof Number n ? n.longValue() : 0L;
    }

    private static double numDbl(Object val) {
        return val instanceof Number n ? n.doubleValue() : 0.0;
    }

    private List<Map<String, Object>> fetchDailySeries(
            Connection conn,
            List<Integer> scopedPageIds,
            LocalDate fromDate,
            LocalDate toDate,
            Timestamp startTs,
            Timestamp endTs,
            boolean allTime,
            String utmSource
    ) throws SQLException {
        Map<LocalDate, long[]> byDay = new LinkedHashMap<>();
        if (!allTime) {
            for (LocalDate d = fromDate; !d.isAfter(toDate); d = d.plusDays(1)) {
                byDay.put(d, new long[]{0L, 0L, 0L, 0L});
            }
        }

        StringBuilder trafficSql = new StringBuilder("""
                SELECT
                    DATE(created_at) AS day_key,
                    SUM(CASE WHEN event_type = 'PAGE_VIEW' THEN 1 ELSE 0 END) AS views,
                    COUNT(DISTINCT visitor_hash) AS unique_visitors,
                    SUM(CASE WHEN event_type = 'OUTBOUND_CLICK' THEN 1 ELSE 0 END) AS outbound_clicks
                FROM page_traffic
                WHERE 1=1
                """);
        List<Object> tParams = new ArrayList<>();
        if (startTs != null && endTs != null) {
            trafficSql.append(" AND created_at >= ? AND created_at < ?");
            tParams.add(startTs);
            tParams.add(endTs);
        }
        appendScopeFilter(trafficSql, tParams, "client_id", scopedPageIds);
        appendUtmFilter(trafficSql, tParams, utmSource, "utm_source");
        trafficSql.append(" GROUP BY DATE(created_at) ORDER BY day_key ASC");

        try (PreparedStatement ps = conn.prepareStatement(trafficSql.toString())) {
            bindParams(ps, tParams);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date day = rs.getDate("day_key");
                    if (day != null) {
                        LocalDate localDay = day.toLocalDate();
                        long[] counts = allTime
                                ? byDay.computeIfAbsent(localDay, k -> new long[]{0L, 0L, 0L, 0L})
                                : byDay.get(localDay);
                        if (counts != null) {
                            counts[0] = rs.getLong("views");
                            counts[1] = rs.getLong("unique_visitors");
                            counts[3] = rs.getLong("outbound_clicks");
                        }
                    }
                }
            }
        }

        StringBuilder leadSql = new StringBuilder("""
                SELECT DATE(created_at) AS day_key, COUNT(*) AS lead_count
                FROM leads
                WHERE 1=1
                """);
        List<Object> lParams = new ArrayList<>();
        if (startTs != null && endTs != null) {
            leadSql.append(" AND created_at >= ? AND created_at < ?");
            lParams.add(startTs);
            lParams.add(endTs);
        }
        appendScopeFilter(leadSql, lParams, "client_id", scopedPageIds);
        appendUtmFilter(leadSql, lParams, utmSource, "utm_source");
        leadSql.append(" GROUP BY DATE(created_at) ORDER BY day_key ASC");

        try (PreparedStatement ps = conn.prepareStatement(leadSql.toString())) {
            bindParams(ps, lParams);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date day = rs.getDate("day_key");
                    if (day != null) {
                        LocalDate localDay = day.toLocalDate();
                        long[] counts = allTime
                                ? byDay.computeIfAbsent(localDay, k -> new long[]{0L, 0L, 0L, 0L})
                                : byDay.get(localDay);
                        if (counts != null) {
                            counts[2] = rs.getLong("lead_count");
                        }
                    }
                }
            }
        }

        List<Map<String, Object>> series = new ArrayList<>(byDay.size());
        for (Map.Entry<LocalDate, long[]> entry : byDay.entrySet()) {
            long[] c = entry.getValue();
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("date", entry.getKey().toString());
            point.put("views", c[0]);
            point.put("uniqueVisitors", c[1]);
            point.put("leads", c[2]);
            point.put("outboundClicks", c[3]);
            series.add(point);
        }
        return series;
    }

    private List<Map<String, Object>> fetchUtmBreakdown(
            Connection conn,
            List<Integer> scopedPageIds,
            Timestamp startTs,
            Timestamp endTs,
            String utmSource
    ) throws SQLException {
        Map<String, long[]> buckets = new LinkedHashMap<>();
        buckets.put("Facebook", new long[]{0L, 0L});
        buckets.put("Google", new long[]{0L, 0L});
        buckets.put("TikTok", new long[]{0L, 0L});
        buckets.put("Direct", new long[]{0L, 0L});
        buckets.put("Khác", new long[]{0L, 0L});

        StringBuilder trafficSql = new StringBuilder("""
                SELECT utm_source, COUNT(*) AS cnt
                FROM page_traffic
                WHERE event_type = 'PAGE_VIEW'
                """);
        List<Object> tParams = new ArrayList<>();
        if (startTs != null && endTs != null) {
            trafficSql.append(" AND created_at >= ? AND created_at < ?");
            tParams.add(startTs);
            tParams.add(endTs);
        }
        appendScopeFilter(trafficSql, tParams, "client_id", scopedPageIds);
        appendUtmFilter(trafficSql, tParams, utmSource, "utm_source");
        trafficSql.append(" GROUP BY utm_source");

        long totalViews = 0;
        try (PreparedStatement ps = conn.prepareStatement(trafficSql.toString())) {
            bindParams(ps, tParams);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String channel = bucketUtmChannel(rs.getString("utm_source"));
                    long cnt = rs.getLong("cnt");
                    buckets.get(channel)[0] += cnt;
                    totalViews += cnt;
                }
            }
        }

        StringBuilder leadSql = new StringBuilder("""
                SELECT utm_source, COUNT(*) AS cnt
                FROM leads
                WHERE 1=1
                """);
        List<Object> lParams = new ArrayList<>();
        if (startTs != null && endTs != null) {
            leadSql.append(" AND created_at >= ? AND created_at < ?");
            lParams.add(startTs);
            lParams.add(endTs);
        }
        appendScopeFilter(leadSql, lParams, "client_id", scopedPageIds);
        appendUtmFilter(leadSql, lParams, utmSource, "utm_source");
        leadSql.append(" GROUP BY utm_source");

        try (PreparedStatement ps = conn.prepareStatement(leadSql.toString())) {
            bindParams(ps, lParams);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String channel = bucketUtmChannel(rs.getString("utm_source"));
                    buckets.get(channel)[1] += rs.getLong("cnt");
                }
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, long[]> entry : buckets.entrySet()) {
            long views = entry.getValue()[0];
            long leads = entry.getValue()[1];
            double sharePercent = totalViews > 0 ? round2((views * 100.0) / totalViews) : 0.0;
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("source", entry.getKey());
            item.put("views", views);
            item.put("leads", leads);
            item.put("sharePercent", sharePercent);
            result.add(item);
        }
        result.sort(Comparator.<Map<String, Object>>comparingLong(m -> ((Number) m.get("views")).longValue())
                .reversed()
                .thenComparingLong(m -> -((Number) m.get("leads")).longValue()));
        return result;
    }

    private List<Map<String, Object>> fetchPagePerformance(
            Connection conn,
            List<Integer> scopedPageIds,
            Timestamp startTs,
            Timestamp endTs,
            String utmSource
    ) throws SQLException {
        List<Object> params = new ArrayList<>();

        StringBuilder tSub = new StringBuilder("""
                SELECT
                    client_id,
                    SUM(CASE WHEN event_type = 'PAGE_VIEW' THEN 1 ELSE 0 END) AS views,
                    COUNT(DISTINCT visitor_hash) AS unique_visitors,
                    SUM(CASE WHEN event_type IN ('CTA_CLICK', 'OUTBOUND_CLICK') THEN 1 ELSE 0 END) AS cta_clicks,
                    SUM(CASE WHEN event_type = 'OUTBOUND_CLICK' THEN 1 ELSE 0 END) AS outbound_clicks,
                    COUNT(DISTINCT CASE WHEN event_type = 'OUTBOUND_CLICK' THEN visitor_hash END) AS unique_outbound_visitors
                FROM page_traffic
                WHERE 1=1
                """);
        if (startTs != null && endTs != null) {
            tSub.append(" AND created_at >= ? AND created_at < ?");
            params.add(startTs);
            params.add(endTs);
        }
        appendUtmFilter(tSub, params, utmSource, "utm_source");
        tSub.append(" GROUP BY client_id");

        StringBuilder lSub = new StringBuilder("""
                SELECT client_id, COUNT(*) AS leads_count
                FROM leads
                WHERE 1=1
                """);
        if (startTs != null && endTs != null) {
            lSub.append(" AND created_at >= ? AND created_at < ?");
            params.add(startTs);
            params.add(endTs);
        }
        appendUtmFilter(lSub, params, utmSource, "utm_source");
        lSub.append(" GROUP BY client_id");

        StringBuilder sql = new StringBuilder("""
                SELECT
                    c.client_id,
                    c.client_name,
                    c.domain_url,
                    c.care_plan,
                    COALESCE(NULLIF(c.page_type, ''), 'LEAD_GEN') AS page_type,
                    COALESCE(NULLIF(c.status, ''), CASE WHEN c.is_active = 1 THEN 'ACTIVE' ELSE 'PAUSED' END) AS status,
                    COALESCE(t.views, 0) AS views,
                    COALESCE(t.unique_visitors, 0) AS unique_visitors,
                    COALESCE(t.cta_clicks, 0) AS cta_clicks,
                    COALESCE(t.outbound_clicks, 0) AS outbound_clicks,
                    COALESCE(t.unique_outbound_visitors, 0) AS unique_outbound_visitors,
                    COALESCE(l.leads_count, 0) AS leads_count
                FROM clients c
                LEFT JOIN (
                """).append(tSub).append(") t ON t.client_id = c.client_id\nLEFT JOIN (")
                .append(lSub).append(") l ON l.client_id = c.client_id\nWHERE 1=1");

        appendScopeFilter(sql, params, "c.client_id", scopedPageIds);
        sql.append(" ORDER BY leads_count DESC, views DESC, c.client_id ASC");

        List<Map<String, Object>> pages = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long views = rs.getLong("views");
                    long uniqueVisitors = rs.getLong("unique_visitors");
                    long ctaClicks = rs.getLong("cta_clicks");
                    long outboundClicks = rs.getLong("outbound_clicks");
                    long uniqueOutboundVisitors = rs.getLong("unique_outbound_visitors");
                    long leads = rs.getLong("leads_count");
                    String pageType = normalizePageType(rs.getString("page_type"));
                    double cvr = uniqueVisitors > 0
                            ? round2((("CLICK_THROUGH".equals(pageType) ? uniqueOutboundVisitors : leads) * 100.0) / uniqueVisitors)
                            : 0.0;

                    Map<String, Object> page = new LinkedHashMap<>();
                    page.put("clientId", rs.getInt("client_id"));
                    page.put("clientName", rs.getString("client_name"));
                    page.put("domainUrl", rs.getString("domain_url"));
                    page.put("carePlan", rs.getString("care_plan"));
                    page.put("pageType", pageType);
                    page.put("status", rs.getString("status"));
                    page.put("views", views);
                    page.put("uniqueVisitors", uniqueVisitors);
                    page.put("ctaClicks", ctaClicks);
                    page.put("outboundClicks", outboundClicks);
                    page.put("leads", leads);
                    page.put("conversionRate", cvr);
                    pages.add(page);
                }
            }
        }
        return pages;
    }

    private List<String> fetchDistinctUtmSources(
            Connection conn,
            List<Integer> scopedPageIds,
            boolean includeLeads,
            boolean includeTraffic
    ) throws SQLException {
        Set<String> sources = new LinkedHashSet<>();
        if (includeLeads) {
            collectDistinctUtmFromTable(conn, "leads", scopedPageIds, sources);
        }
        if (includeTraffic) {
            collectDistinctUtmFromTable(conn, "page_traffic", scopedPageIds, sources);
        }
        List<String> sorted = new ArrayList<>(sources);
        sorted.sort(String.CASE_INSENSITIVE_ORDER);
        return sorted;
    }

    private static void collectDistinctUtmFromTable(
            Connection conn,
            String tableName,
            List<Integer> scopedPageIds,
            Set<String> out
    ) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT DISTINCT TRIM(utm_source) AS src FROM ")
                .append(tableName)
                .append(" WHERE utm_source IS NOT NULL AND TRIM(utm_source) <> ''");
        List<Object> params = new ArrayList<>();
        appendScopeFilter(sql, params, "client_id", scopedPageIds);
        sql.append(" ORDER BY src ASC LIMIT 100");
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String src = rs.getString("src");
                    if (src != null && !src.isBlank()) {
                        out.add(src.trim());
                    }
                }
            }
        }
    }

    private static Map<Integer, List<Map<String, Object>>> loadOwnersByPageMap(Connection conn) throws SQLException {
        Map<Integer, List<Map<String, Object>>> map = new LinkedHashMap<>();
        String sql = """
                SELECT ulp.landing_page_id, u.id AS user_id, u.username, u.full_name, u.is_active
                FROM user_landing_pages ulp
                INNER JOIN users u ON u.id = ulp.user_id
                ORDER BY ulp.id ASC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int pageId = rs.getInt("landing_page_id");
                Map<String, Object> owner = new LinkedHashMap<>();
                owner.put("userId", rs.getLong("user_id"));
                owner.put("username", rs.getString("username"));
                owner.put("fullName", rs.getString("full_name"));
                owner.put("isActive", rs.getBoolean("is_active"));
                map.computeIfAbsent(pageId, k -> new ArrayList<>()).add(owner);
            }
        }
        return map;
    }

    private Map<String, Object> findClientById(Connection conn, int clientId) throws SQLException {
        String sql = """
                SELECT
                    client_id, client_name, api_key, domain_url, allowed_origin,
                    telegram_bot_token, telegram_chat_id,
                    zalo_app_id, zalo_secret_key, zalo_access_token, zalo_refresh_token,
                    zalo_recipient_id, zalo_webhook_url,
                    care_plan, plan_expires_at,
                    COALESCE(NULLIF(page_type, ''), 'LEAD_GEN') AS page_type,
                    COALESCE(NULLIF(status, ''), CASE WHEN is_active = 1 THEN 'ACTIVE' ELSE 'PAUSED' END) AS status,
                    created_at,
                    0 AS views, 0 AS unique_visitors, 0 AS cta_clicks, 0 AS outbound_clicks, 0 AS unique_outbound_visitors, 0 AS leads_count
                FROM clients
                WHERE client_id = ?
                LIMIT 1
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapClientRow(rs) : null;
            }
        }
    }

    private Map<String, Object> mapClientRow(ResultSet rs) throws SQLException {
        long views = rs.getLong("views");
        long uniqueVisitors = rs.getLong("unique_visitors");
        long ctaClicks = rs.getLong("cta_clicks");
        long outboundClicks = rs.getLong("outbound_clicks");
        long uniqueOutboundVisitors = rs.getLong("unique_outbound_visitors");
        long leadsCount = rs.getLong("leads_count");
        String pageType = normalizePageType(rs.getString("page_type"));
        double cvr = uniqueVisitors > 0
                ? round2((("CLICK_THROUGH".equals(pageType) ? uniqueOutboundVisitors : leadsCount) * 100.0) / uniqueVisitors)
                : 0.0;

        Map<String, Object> item = new LinkedHashMap<>();
        item.put("clientId", rs.getInt("client_id"));
        item.put("clientName", rs.getString("client_name"));
        item.put("apiKey", rs.getString("api_key"));
        item.put("domainUrl", rs.getString("domain_url"));
        item.put("allowedOrigin", rs.getString("allowed_origin"));
        item.put("telegramBotToken", rs.getString("telegram_bot_token"));
        item.put("telegramChatId", rs.getString("telegram_chat_id"));
        item.put("zaloAppId", rs.getString("zalo_app_id"));
        item.put("zaloSecretKey", rs.getString("zalo_secret_key"));
        item.put("zaloAccessToken", rs.getString("zalo_access_token"));
        item.put("zaloRefreshToken", rs.getString("zalo_refresh_token"));
        item.put("zaloRecipientId", rs.getString("zalo_recipient_id"));
        item.put("zaloWebhookUrl", rs.getString("zalo_webhook_url"));
        item.put("carePlan", rs.getString("care_plan"));
        item.put("pageType", pageType);
        Date expires = rs.getDate("plan_expires_at");
        item.put("planExpiresAt", expires != null ? expires.toLocalDate().toString() : null);
        item.put("status", rs.getString("status"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        item.put("createdAt", createdAt != null ? TS_FORMATTER.format(createdAt.toLocalDateTime()) : null);
        item.put("views", views);
        item.put("uniqueVisitors", uniqueVisitors);
        item.put("ctaClicks", ctaClicks);
        item.put("outboundClicks", outboundClicks);
        item.put("leads", leadsCount);
        item.put("conversionRate", cvr);
        return item;
    }

    private static void appendScopeFilter(
            StringBuilder sql,
            List<Object> params,
            String colExpr,
            List<Integer> scopedPageIds
    ) {
        if (scopedPageIds == null) {
            return;
        }
        if (scopedPageIds.isEmpty()) {
            sql.append(" AND 1 = 0");
            return;
        }
        sql.append(" AND ").append(colExpr).append(" IN (");
        for (int i = 0; i < scopedPageIds.size(); i++) {
            if (i > 0) {
                sql.append(", ");
            }
            sql.append("?");
            params.add(scopedPageIds.get(i));
        }
        sql.append(")");
    }

    private static String resolveLeadSortClause(String sortBy, String sortDir) {
        String dir = "ASC".equalsIgnoreCase(sortDir) ? "ASC" : "DESC";
        if (sortBy == null) {
            return "l.created_at " + dir + ", l.lead_id " + dir;
        }
        return switch (sortBy.trim().toLowerCase(Locale.ROOT)) {
            case "status" -> "COALESCE(NULLIF(l.status, ''), 'NEW') " + dir + ", l.created_at DESC, l.lead_id DESC";
            case "fullname", "full_name" -> "l.full_name " + dir + ", l.created_at DESC, l.lead_id DESC";
            case "deal_value_vnd", "dealvaluevnd" -> "COALESCE(l.deal_value_vnd, 0) " + dir + ", l.created_at DESC, l.lead_id DESC";
            default -> "l.created_at " + dir + ", l.lead_id " + dir;
        };
    }

    private static void appendUtmFilter(StringBuilder sql, List<Object> params, String utmSource, String colExpr) {
        if (utmSource == null || utmSource.isBlank() || "ALL".equalsIgnoreCase(utmSource.trim())) {
            return;
        }
        String normalized = utmSource.trim().toUpperCase(Locale.ROOT);
        switch (normalized) {
            case "FACEBOOK" -> sql.append(" AND (LOWER(COALESCE(").append(colExpr)
                    .append(",'')) IN ('fb','facebook','ig','instagram') OR LOWER(COALESCE(").append(colExpr)
                    .append(",'')) LIKE '%facebook%')");
            case "GOOGLE" -> sql.append(" AND (LOWER(COALESCE(").append(colExpr)
                    .append(",'')) IN ('google','gads','adwords','youtube') OR LOWER(COALESCE(").append(colExpr)
                    .append(",'')) LIKE '%google%')");
            case "TIKTOK" -> sql.append(" AND (LOWER(COALESCE(").append(colExpr)
                    .append(",'')) IN ('tiktok','tt') OR LOWER(COALESCE(").append(colExpr)
                    .append(",'')) LIKE '%tiktok%')");
            case "DIRECT" -> sql.append(" AND (").append(colExpr).append(" IS NULL OR TRIM(").append(colExpr)
                    .append(") = '' OR LOWER(TRIM(").append(colExpr).append(")) = 'direct')");
            case "OTHER" -> sql.append(" AND NOT (")
                    .append(colExpr).append(" IS NULL OR TRIM(").append(colExpr)
                    .append(") = '' OR LOWER(TRIM(").append(colExpr).append(")) = 'direct' ")
                    .append("OR LOWER(COALESCE(").append(colExpr).append(",'')) IN ('fb','facebook','ig','instagram','google','gads','adwords','youtube','tiktok','tt') ")
                    .append("OR LOWER(COALESCE(").append(colExpr).append(",'')) LIKE '%facebook%' ")
                    .append("OR LOWER(COALESCE(").append(colExpr).append(",'')) LIKE '%google%' ")
                    .append("OR LOWER(COALESCE(").append(colExpr).append(",'')) LIKE '%tiktok%')");
            default -> {
                sql.append(" AND LOWER(COALESCE(").append(colExpr).append(",'')) LIKE ?");
                params.add("%" + utmSource.trim().toLowerCase(Locale.ROOT) + "%");
            }
        }
    }

    private static String bucketUtmChannel(String raw) {
        if (raw == null || raw.isBlank()) {
            return "Direct";
        }
        String v = raw.trim().toLowerCase(Locale.ROOT);
        if ("direct".equals(v)) {
            return "Direct";
        }
        if ("fb".equals(v) || "ig".equals(v) || v.contains("facebook") || v.contains("instagram")) {
            return "Facebook";
        }
        if ("gads".equals(v) || "adwords".equals(v) || v.contains("google") || v.contains("youtube")) {
            return "Google";
        }
        if ("tt".equals(v) || v.contains("tiktok")) {
            return "TikTok";
        }
        return "Khác";
    }

    private static void bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object val = params.get(i);
            int idx = i + 1;
            if (val == null) {
                ps.setNull(idx, Types.VARCHAR);
            } else if (val instanceof Integer iv) {
                ps.setInt(idx, iv);
            } else if (val instanceof Long lv) {
                ps.setLong(idx, lv);
            } else if (val instanceof Timestamp ts) {
                ps.setTimestamp(idx, ts);
            } else if (val instanceof Date d) {
                ps.setDate(idx, d);
            } else {
                ps.setString(idx, val.toString());
            }
        }
    }

    private static String generateApiKey() {
        byte[] bytes = new byte[12];
        SECURE_RANDOM.nextBytes(bytes);
        StringBuilder sb = new StringBuilder("sk_live_");
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }

    private static String resolveAllowedOrigin(String explicitOrigin, String domainUrl) {
        if (explicitOrigin != null && !explicitOrigin.isBlank()) {
            return explicitOrigin.trim();
        }
        if (domainUrl != null && !domainUrl.isBlank()) {
            String candidate = domainUrl.trim();
            if (!candidate.startsWith("http://") && !candidate.startsWith("https://")) {
                candidate = "https://" + candidate;
            }
            try {
                URI uri = URI.create(candidate);
                if (uri.getScheme() != null && uri.getHost() != null) {
                    int port = uri.getPort();
                    return port > 0
                            ? uri.getScheme() + "://" + uri.getHost() + ":" + port
                            : uri.getScheme() + "://" + uri.getHost();
                }
            } catch (IllegalArgumentException ignored) {
                // Fall back to wildcard origin
            }
        }
        return "*";
    }

    private static String normalizeCarePlan(String raw) {
        if (raw == null || raw.isBlank()) {
            return "NONE";
        }
        String trimmed = raw.trim().toUpperCase(Locale.ROOT);
        return trimmed.length() <= 30 ? trimmed : trimmed.substring(0, 30);
    }

    private static String normalizeClientStatus(String raw, String fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        String upper = raw.trim().toUpperCase(Locale.ROOT);
        return VALID_CLIENT_STATUSES.contains(upper) ? upper : fallback;
    }

    private static Date parseSqlDate(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return Date.valueOf(LocalDate.parse(raw.trim()));
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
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

    private static String getRawString(JsonObject obj, String key) {
        if (obj == null || !obj.has(key)) {
            return null;
        }
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) {
            return null;
        }
        return el.getAsString();
    }

    private static boolean getBoolean(JsonObject obj, String key) {
        if (obj == null || !obj.has(key)) {
            return false;
        }
        JsonElement el = obj.get(key);
        return el != null && !el.isJsonNull() && el.isJsonPrimitive() && el.getAsBoolean();
    }

    private static String asString(Object val) {
        return val == null ? null : val.toString();
    }

    private static void setNullableString(PreparedStatement ps, int idx, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            ps.setNull(idx, Types.VARCHAR);
        } else {
            ps.setString(idx, value.trim());
        }
    }
}
