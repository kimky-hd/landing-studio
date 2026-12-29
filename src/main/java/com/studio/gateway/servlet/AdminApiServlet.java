package com.studio.gateway.servlet;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.studio.gateway.service.AnalyticsService;
import com.studio.gateway.service.AnalyticsService.AccessDeniedException;
import com.studio.gateway.service.AnalyticsService.LeadFilter;
import com.studio.gateway.service.AnalyticsService.TrafficFilter;
import com.studio.gateway.service.AuthService;
import com.studio.gateway.service.LeadPoolSyncService;
import com.studio.gateway.service.NotificationOutboxService;
import com.studio.gateway.service.PricingPackageService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Authenticated RBAC-enforced JSON REST API powering the Admin Cockpit & Client Portal
 * under both /api/v1/admin/* and /api/admin/*.
 */
@WebServlet(name = "AdminApiServlet", urlPatterns = {"/api/v1/admin/*", "/api/admin/*"})
public class AdminApiServlet extends HttpServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminApiServlet.class);
    private static final Gson GSON = new Gson();
    private final AnalyticsService analyticsService = new AnalyticsService();
    private final AuthService authService = new AuthService();
    private final PricingPackageService pricingPackageService = new PricingPackageService();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("PATCH".equalsIgnoreCase(req.getMethod())) {
            handlePatch(req, resp);
            return;
        }
        super.service(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        prepareJsonResponse(resp);
        String path = normalizePathInfo(req.getPathInfo());
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("authUserId") == null) {
            writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    Map.of("success", false, "ok", false, "message", "Chưa đăng nhập.", "error", "Unauthorized"));
            return;
        }

        String role = String.valueOf(session.getAttribute("authRole"));
        List<Integer> allowedPageIds = extractAllowedPageIds(session);

        LocalDate today = LocalDate.now(AnalyticsService.VN_ZONE);
        boolean allTime = "true".equalsIgnoreCase(req.getParameter("allTime"))
                || "ALL".equalsIgnoreCase(req.getParameter("preset"));
        LocalDate toDate = AnalyticsService.parseDateOrDefault(req.getParameter("toDate"), today);
        LocalDate fromDate = AnalyticsService.parseDateOrDefault(req.getParameter("fromDate"), toDate.minusDays(29));
        Integer requestedPageId = parseRequestedPageId(req);
        String utmSource = req.getParameter("utmSource");

        try {
            if ("/overview".equals(path) || "/stats".equals(path) || "/".equals(path)) {
                List<Integer> scope = AnalyticsService.resolveEffectiveScope(role, allowedPageIds, requestedPageId);
                Map<String, Object> overview = analyticsService.getOverview(scope, fromDate, toDate, allTime, utmSource);
                overview.put("role", role);
                writeJson(resp, HttpServletResponse.SC_OK, overview);
                return;
            }

            if ("/clients".equals(path) || "/pages".equals(path)) {
                List<Integer> scope = AnalyticsService.resolveEffectiveScope(role, allowedPageIds, requestedPageId);
                String keyword = firstNonBlank(req.getParameter("keyword"), req.getParameter("q"));
                String statusFilter = req.getParameter("status");
                String pageTypeFilter = req.getParameter("pageType");
                List<Map<String, Object>> pages = analyticsService.listClients(
                        fromDate, toDate, scope, keyword, statusFilter, pageTypeFilter);
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("ok", true);
                out.put("success", true);
                out.put("clients", pages);
                out.put("pages", pages);
                writeJson(resp, HttpServletResponse.SC_OK, out);
                return;
            }

            if ("/leads".equals(path)) {
                LeadFilter filter = buildLeadFilterFromRequest(req, role, allowedPageIds);
                Map<String, Object> result = analyticsService.searchLeads(filter, true);
                writeJson(resp, HttpServletResponse.SC_OK, result);
                return;
            }

            if ("/realtime".equals(path)) {
                List<Integer> scope = AnalyticsService.resolveEffectiveScope(role, allowedPageIds, requestedPageId);
                Map<String, Object> snap = analyticsService.getRealtimeSnapshot(scope);
                writeJson(resp, HttpServletResponse.SC_OK, snap);
                return;
            }

            if ("/ad-spend".equals(path)) {
                List<Integer> scope = AnalyticsService.resolveEffectiveScope(role, allowedPageIds, requestedPageId);
                Map<String, Object> res = analyticsService.listAdSpend(scope, fromDate, toDate, allTime);
                writeJson(resp, HttpServletResponse.SC_OK, res);
                return;
            }

            if ("/traffic".equals(path)) {
                TrafficFilter filter = buildTrafficFilterFromRequest(req, role, allowedPageIds);
                Map<String, Object> result = analyticsService.searchTraffic(filter, true);
                writeJson(resp, HttpServletResponse.SC_OK, result);
                return;
            }

            if ("/users".equals(path)) {
                if (!isAdmin(role)) {
                    writeForbidden(resp);
                    return;
                }
                String keyword = firstNonBlank(req.getParameter("keyword"), req.getParameter("q"));
                String roleFilter = req.getParameter("role");
                String activeFilter = firstNonBlank(req.getParameter("status"), req.getParameter("isActive"));
                List<Map<String, Object>> users = authService.listUsers(keyword, roleFilter, activeFilter);
                writeJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true, "success", true, "users", users));
                return;
            }

            if ("/outbox".equals(path)) {
                if (!isAdmin(role)) {
                    writeForbidden(resp);
                    return;
                }
                String statusFilter = req.getParameter("status");
                String channelFilter = req.getParameter("channel");
                int limit = 50;
                String limitRaw = req.getParameter("limit");
                if (limitRaw != null && !limitRaw.isBlank()) {
                    try {
                        limit = Integer.parseInt(limitRaw.trim());
                    } catch (NumberFormatException ignored) {
                        limit = 50;
                    }
                }
                Map<String, Object> snapshot = NotificationOutboxService.getInstance()
                        .getOutboxSnapshot(statusFilter, channelFilter, limit);
                writeJson(resp, HttpServletResponse.SC_OK, snapshot);
                return;
            }

            if ("/pool/status".equals(path)) {
                if (!isAdmin(role)) {
                    writeForbidden(resp);
                    return;
                }
                writeJson(resp, HttpServletResponse.SC_OK, LeadPoolSyncService.getInstance().getStatusSnapshot());
                return;
            }

            if ("/packages".equals(path)) {
                if (!isAdmin(role)) {
                    writeForbidden(resp);
                    return;
                }
                String typeFilter = req.getParameter("type");
                String statusFilter = req.getParameter("status");
                String keyword = firstNonBlank(req.getParameter("keyword"), req.getParameter("q"));
                List<Map<String, Object>> packages = pricingPackageService.listPackages(typeFilter, statusFilter, keyword);
                writeJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true, "success", true, "packages", packages));
                return;
            }

            if (path.startsWith("/packages/")) {
                if (!isAdmin(role)) {
                    writeForbidden(resp);
                    return;
                }
                Long pkgId = extractTrailingLongId(path, "/packages/");
                if (pkgId == null || pkgId <= 0) {
                    writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                            Map.of("ok", false, "success", false, "error", "Invalid packageId"));
                    return;
                }
                Map<String, Object> pkg = pricingPackageService.getPackageById(pkgId);
                if (pkg == null) {
                    writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                            Map.of("ok", false, "success", false, "error", "Không tìm thấy gói dịch vụ."));
                    return;
                }
                writeJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true, "success", true, "package", pkg));
                return;
            }

            writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                    Map.of("ok", false, "success", false, "error", "Endpoint not found"));
        } catch (AccessDeniedException ex) {
            writeForbidden(resp, ex.getMessage());
        } catch (SQLException ex) {
            LOGGER.error("Admin GET API database error on {}", path, ex);
            writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    Map.of("ok", false, "success", false, "error", "Lỗi truy vấn cơ sở dữ liệu"));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding(StandardCharsets.UTF_8.name());
        prepareJsonResponse(resp);
        String path = normalizePathInfo(req.getPathInfo());
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("authUserId") == null) {
            writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    Map.of("success", false, "ok", false, "error", "Unauthorized"));
            return;
        }
        String role = String.valueOf(session.getAttribute("authRole"));
        long currentUserId = ((Number) session.getAttribute("authUserId")).longValue();
        List<Integer> allowedPageIds = extractAllowedPageIds(session);

        try {
            if ("/ad-spend".equals(path)) {
                JsonObject body = parseBody(req);
                Integer reqCid = getInt(body, "clientId");
                List<Integer> scope = AnalyticsService.resolveEffectiveScope(role, allowedPageIds, reqCid);
                Map<String, Object> created = analyticsService.createAdSpend(body, scope);
                writeJson(resp, HttpServletResponse.SC_CREATED,
                        Map.of("ok", true, "success", true, "item", created));
                return;
            }

            if (!isAdmin(role)) {
                writeForbidden(resp);
                return;
            }

            if ("/clients".equals(path) || "/pages".equals(path)) {
                JsonObject body = parseBody(req);
                Map<String, Object> created = analyticsService.createClient(body);
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("ok", true);
                out.put("success", true);
                out.put("client", created);
                out.put("page", created);
                writeJson(resp, HttpServletResponse.SC_CREATED, out);
                return;
            }

            if ((path.startsWith("/clients/") || path.startsWith("/pages/")) && path.endsWith("/regenerate-key")) {
                String prefix = path.startsWith("/clients/") ? "/clients/" : "/pages/";
                Integer clientId = extractIdFromSegment(path, prefix, "/regenerate-key");
                if (clientId == null) {
                    writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                            Map.of("ok", false, "success", false, "error", "Invalid pageId"));
                    return;
                }
                Map<String, Object> updated = analyticsService.regenerateApiKey(clientId);
                if (updated == null) {
                    writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                            Map.of("ok", false, "success", false, "error", "Landing Page not found"));
                    return;
                }
                Map<String, Object> out = new LinkedHashMap<>(updated);
                out.put("ok", true);
                out.put("success", true);
                writeJson(resp, HttpServletResponse.SC_OK, out);
                return;
            }

            if (path.startsWith("/users/") && path.endsWith("/reset-password")) {
                Long targetUserId = extractLongIdFromSegment(path, "/users/", "/reset-password");
                if (targetUserId == null || targetUserId <= 0) {
                    writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                            Map.of("ok", false, "success", false, "error", "Invalid userId"));
                    return;
                }
                JsonObject body = parseBody(req);
                String newPassword = getRawString(body, "newPassword");
                Map<String, Object> res = authService.adminResetPassword(targetUserId, newPassword);
                if (res == null) {
                    writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                            Map.of("ok", false, "success", false, "error", "Không tìm thấy tài khoản."));
                    return;
                }
                Map<String, Object> out = new LinkedHashMap<>(res);
                out.put("ok", true);
                out.put("success", true);
                out.put("message", "Đã đặt lại mật khẩu thành công.");
                writeJson(resp, HttpServletResponse.SC_OK, out);
                return;
            }

            if (path.startsWith("/users/") && path.endsWith("/toggle-status")) {
                handleToggleUserStatus(resp, path, currentUserId);
                return;
            }

            if ("/outbox/retry".equals(path)) {
                JsonObject body = parseBody(req);
                boolean retryAllDead = body != null
                        && body.has("retryAllDead")
                        && !body.get("retryAllDead").isJsonNull()
                        && body.get("retryAllDead").getAsBoolean();
                if (retryAllDead) {
                    int resetCount = NotificationOutboxService.getInstance().retryAllDead();
                    writeJson(resp, HttpServletResponse.SC_OK, Map.of(
                            "ok", true,
                            "success", true,
                            "resetCount", resetCount,
                            "message", "Đã đưa " + resetCount + " thông báo lỗi vào hàng đợi gửi lại."
                    ));
                    return;
                }
                Long jobId = getLong(body, "id");
                if (jobId == null || jobId <= 0) {
                    writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                            Map.of("ok", false, "success", false, "error", "Thiếu id hoặc retryAllDead=true."));
                    return;
                }
                boolean updated = NotificationOutboxService.getInstance().retryJob(jobId);
                if (!updated) {
                    writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                            Map.of("ok", false, "success", false, "error", "Không tìm thấy job DEAD/FAILED với id=" + jobId));
                    return;
                }
                writeJson(resp, HttpServletResponse.SC_OK, Map.of(
                        "ok", true,
                        "success", true,
                        "id", jobId,
                        "message", "Đã đưa thông báo vào hàng đợi gửi lại."
                ));
                return;
            }

            if ("/packages".equals(path)) {
                JsonObject body = parseBody(req);
                Map<String, Object> created = pricingPackageService.createPackage(body);
                writeJson(resp, HttpServletResponse.SC_CREATED,
                        Map.of("ok", true, "success", true, "package", created));
                return;
            }

            if ("/pool/sync".equals(path)) {
                Map<String, Object> syncResult = LeadPoolSyncService.getInstance().syncNow();
                Map<String, Object> statusSnapshot = LeadPoolSyncService.getInstance().getStatusSnapshot();
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("ok", Boolean.TRUE.equals(syncResult.get("ok")));
                out.put("success", Boolean.TRUE.equals(syncResult.get("ok")));
                out.put("result", syncResult);
                out.put("status", statusSnapshot);
                writeJson(resp, HttpServletResponse.SC_OK, out);
                return;
            }

            if (path.startsWith("/packages/") && path.endsWith("/toggle-status")) {
                handleTogglePackageStatus(resp, path);
                return;
            }

            writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                    Map.of("ok", false, "success", false, "error", "Endpoint not found"));
        } catch (AccessDeniedException ex) {
            writeForbidden(resp, ex.getMessage());
        } catch (IllegalArgumentException ex) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                    Map.of("ok", false, "success", false, "message", ex.getMessage(), "error", ex.getMessage()));
        } catch (SQLException ex) {
            LOGGER.error("Admin POST API database error on {}", path, ex);
            writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    Map.of("ok", false, "success", false, "error", "Không thể tạo mới dữ liệu"));
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding(StandardCharsets.UTF_8.name());
        prepareJsonResponse(resp);
        String path = normalizePathInfo(req.getPathInfo());
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("authUserId") == null) {
            writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    Map.of("success", false, "ok", false, "error", "Unauthorized"));
            return;
        }
        String role = String.valueOf(session.getAttribute("authRole"));
        List<Integer> allowedPageIds = extractAllowedPageIds(session);

        try {
            if ("/clients".equals(path) || path.startsWith("/clients/")
                    || "/pages".equals(path) || path.startsWith("/pages/")) {
                if (!isAdmin(role)) {
                    writeForbidden(resp);
                    return;
                }
                JsonObject body = parseBody(req);
                String prefix = path.startsWith("/pages") ? "/pages/" : "/clients/";
                Integer clientId = extractTrailingIntId(path, prefix);
                if (clientId == null) {
                    clientId = getInt(body, "clientId");
                    if (clientId == null) {
                        clientId = getInt(body, "pageId");
                    }
                }
                if (clientId == null || clientId <= 0) {
                    writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                            Map.of("ok", false, "success", false, "error", "Missing clientId"));
                    return;
                }
                Map<String, Object> updated = analyticsService.updateClient(clientId, body);
                if (updated == null) {
                    writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                            Map.of("ok", false, "success", false, "error", "Landing Page not found"));
                    return;
                }
                writeJson(resp, HttpServletResponse.SC_OK,
                        Map.of("ok", true, "success", true, "client", updated, "page", updated));
                return;
            }

            if (path.startsWith("/users/") && path.endsWith("/email")) {
                if (!isAdmin(role)) {
                    writeForbidden(resp);
                    return;
                }
                Long targetUserId = extractLongIdFromSegment(path, "/users/", "/email");
                if (targetUserId == null || targetUserId <= 0) {
                    writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                            Map.of("ok", false, "success", false, "error", "Invalid userId"));
                    return;
                }
                JsonObject body = parseBody(req);
                String email = getString(body, "email");
                Map<String, Object> res = authService.updateUserEmail(targetUserId, email);
                if (res == null) {
                    writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                            Map.of("ok", false, "success", false, "error", "Không tìm thấy tài khoản."));
                    return;
                }
                Map<String, Object> out = new LinkedHashMap<>(res);
                out.put("ok", true);
                out.put("success", true);
                out.put("message", "Đã cập nhật email tài khoản.");
                writeJson(resp, HttpServletResponse.SC_OK, out);
                return;
            }

            if ("/leads".equals(path) || path.startsWith("/leads/")) {
                List<Integer> scope = AnalyticsService.resolveEffectiveScope(role, allowedPageIds, null);
                handleLeadUpdate(req, resp, path, scope);
                return;
            }

            if ("/packages".equals(path) || path.startsWith("/packages/")) {
                if (!isAdmin(role)) {
                    writeForbidden(resp);
                    return;
                }
                JsonObject body = parseBody(req);
                Long pkgId = extractTrailingLongId(path, "/packages/");
                if (pkgId == null) {
                    pkgId = getLong(body, "id");
                }
                if (pkgId == null || pkgId <= 0) {
                    writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                            Map.of("ok", false, "success", false, "error", "Missing package id"));
                    return;
                }
                Map<String, Object> updated = pricingPackageService.updatePackage(pkgId, body);
                if (updated == null) {
                    writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                            Map.of("ok", false, "success", false, "error", "Không tìm thấy gói dịch vụ."));
                    return;
                }
                writeJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true, "success", true, "package", updated));
                return;
            }

            writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                    Map.of("ok", false, "success", false, "error", "Endpoint not found"));
        } catch (AccessDeniedException ex) {
            writeForbidden(resp, ex.getMessage());
        } catch (IllegalArgumentException ex) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                    Map.of("ok", false, "success", false, "message", ex.getMessage(), "error", ex.getMessage()));
        } catch (SQLException ex) {
            LOGGER.error("Admin PUT API database error on {}", path, ex);
            writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    Map.of("ok", false, "success", false, "error", "Không thể cập nhật dữ liệu"));
        }
    }

    protected void handlePatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding(StandardCharsets.UTF_8.name());
        prepareJsonResponse(resp);
        String path = normalizePathInfo(req.getPathInfo());
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("authUserId") == null) {
            writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    Map.of("success", false, "ok", false, "error", "Unauthorized"));
            return;
        }
        String role = String.valueOf(session.getAttribute("authRole"));
        long currentUserId = ((Number) session.getAttribute("authUserId")).longValue();
        List<Integer> allowedPageIds = extractAllowedPageIds(session);

        try {
            if ("/leads".equals(path) || path.startsWith("/leads/")) {
                List<Integer> scope = AnalyticsService.resolveEffectiveScope(role, allowedPageIds, null);
                handleLeadUpdate(req, resp, path, scope);
                return;
            }
            if (path.startsWith("/users/") && path.endsWith("/toggle-status")) {
                if (!isAdmin(role)) {
                    writeForbidden(resp);
                    return;
                }
                handleToggleUserStatus(resp, path, currentUserId);
                return;
            }
            if (path.startsWith("/packages/") && path.endsWith("/toggle-status")) {
                if (!isAdmin(role)) {
                    writeForbidden(resp);
                    return;
                }
                handleTogglePackageStatus(resp, path);
                return;
            }
            writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                    Map.of("ok", false, "success", false, "error", "Endpoint not found"));
        } catch (AccessDeniedException ex) {
            writeForbidden(resp, ex.getMessage());
        } catch (IllegalArgumentException ex) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                    Map.of("ok", false, "success", false, "message", ex.getMessage(), "error", ex.getMessage()));
        } catch (SQLException ex) {
            LOGGER.error("Admin PATCH API database error on {}", path, ex);
            writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    Map.of("ok", false, "success", false, "error", "Không thể cập nhật dữ liệu"));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        prepareJsonResponse(resp);
        String path = normalizePathInfo(req.getPathInfo());
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("authUserId") == null) {
            writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    Map.of("success", false, "ok", false, "error", "Unauthorized"));
            return;
        }
        String role = String.valueOf(session.getAttribute("authRole"));
        List<Integer> allowedPageIds = extractAllowedPageIds(session);

        try {
            if (path.startsWith("/ad-spend/")) {
                Long spendId = extractTrailingLongId(path, "/ad-spend/");
                if (spendId == null || spendId <= 0) {
                    writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                            Map.of("ok", false, "success", false, "error", "Invalid ad-spend id"));
                    return;
                }
                List<Integer> scope = AnalyticsService.resolveEffectiveScope(role, allowedPageIds, null);
                boolean deleted = analyticsService.deleteAdSpend(spendId, scope);
                if (!deleted) {
                    writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                            Map.of("ok", false, "success", false, "error", "Không tìm thấy khoản chi phí."));
                    return;
                }
                writeJson(resp, HttpServletResponse.SC_OK,
                        Map.of("ok", true, "success", true, "id", spendId, "message", "Đã xóa khoản chi phí Ads."));
                return;
            }

            if (!isAdmin(role)) {
                writeForbidden(resp);
                return;
            }

            if (path.startsWith("/packages/")) {
                Long pkgId = extractTrailingLongId(path, "/packages/");
                if (pkgId == null || pkgId <= 0) {
                    writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                            Map.of("ok", false, "success", false, "error", "Invalid package id"));
                    return;
                }
                boolean deleted = pricingPackageService.deletePackage(pkgId);
                if (!deleted) {
                    writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                            Map.of("ok", false, "success", false, "error", "Không tìm thấy gói dịch vụ."));
                    return;
                }
                writeJson(resp, HttpServletResponse.SC_OK,
                        Map.of("ok", true, "success", true, "id", pkgId, "message", "Đã xóa gói dịch vụ."));
                return;
            }
            writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                    Map.of("ok", false, "success", false, "error", "Endpoint not found"));
        } catch (AccessDeniedException ex) {
            writeForbidden(resp, ex.getMessage());
        } catch (SQLException ex) {
            LOGGER.error("Admin DELETE API database error on {}", path, ex);
            writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    Map.of("ok", false, "success", false, "error", "Không thể xóa dữ liệu"));
        }
    }

    private void handleTogglePackageStatus(HttpServletResponse resp, String path) throws IOException, SQLException {
        Long pkgId = extractLongIdFromSegment(path, "/packages/", "/toggle-status");
        if (pkgId == null || pkgId <= 0) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                    Map.of("ok", false, "success", false, "error", "Invalid package id"));
            return;
        }
        Map<String, Object> res = pricingPackageService.togglePackageStatus(pkgId);
        if (res == null) {
            writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                    Map.of("ok", false, "success", false, "error", "Không tìm thấy gói dịch vụ."));
            return;
        }
        Map<String, Object> out = new LinkedHashMap<>(res);
        out.put("ok", true);
        out.put("success", true);
        out.put("message", Boolean.TRUE.equals(res.get("isActive"))
                ? "Đã bật hiển thị gói trên trang chủ."
                : "Đã ẩn gói khỏi trang chủ.");
        writeJson(resp, HttpServletResponse.SC_OK, out);
    }

    private void handleToggleUserStatus(HttpServletResponse resp, String path, long currentUserId)
            throws IOException, SQLException {
        Long targetUserId = extractLongIdFromSegment(path, "/users/", "/toggle-status");
        if (targetUserId == null || targetUserId <= 0) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                    Map.of("ok", false, "success", false, "error", "Invalid userId"));
            return;
        }
        Map<String, Object> res = authService.toggleUserStatus(targetUserId, currentUserId);
        if (res == null) {
            writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                    Map.of("ok", false, "success", false, "error", "Không tìm thấy tài khoản."));
            return;
        }
        Map<String, Object> out = new LinkedHashMap<>(res);
        out.put("ok", true);
        out.put("success", true);
        out.put("message", Boolean.TRUE.equals(res.get("isActive"))
                ? "Đã mở khóa tài khoản."
                : "Đã khóa quyền đăng nhập của tài khoản.");
        writeJson(resp, HttpServletResponse.SC_OK, out);
    }

    private void handleLeadUpdate(
            HttpServletRequest req,
            HttpServletResponse resp,
            String path,
            List<Integer> scopedPageIds
    ) throws IOException, SQLException {
        JsonObject body = parseBody(req);
        Long leadId = extractTrailingLongId(path, "/leads/");
        if (leadId == null) {
            leadId = getLong(body, "leadId");
        }
        if (leadId == null || leadId <= 0) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                    Map.of("ok", false, "success", false, "error", "Missing leadId"));
            return;
        }

        boolean hasStatus = body.has("status");
        boolean hasAdminNote = body.has("adminNote");
        boolean hasDealValue = body.has("dealValueVnd");
        String status = getString(body, "status");
        String adminNote = getString(body, "adminNote");
        Long dealValueVnd = hasDealValue ? getLong(body, "dealValueVnd") : null;

        boolean updated = analyticsService.updateLead(
                leadId, status, adminNote, hasStatus, hasAdminNote, hasDealValue, dealValueVnd, scopedPageIds);
        if (!updated) {
            writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                    Map.of("ok", false, "success", false, "error", "Lead not found"));
            return;
        }
        writeJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true, "success", true, "leadId", leadId));
    }

    public static LeadFilter buildLeadFilterFromRequest(
            HttpServletRequest req,
            String role,
            List<Integer> allowedPageIds
    ) {
        LocalDate today = LocalDate.now(AnalyticsService.VN_ZONE);
        Integer requestedPageId = parseRequestedPageId(req);
        List<Integer> scope = AnalyticsService.resolveEffectiveScope(role, allowedPageIds, requestedPageId);

        LeadFilter filter = new LeadFilter();
        filter.scopedPageIds = scope;
        filter.allTime = "true".equalsIgnoreCase(req.getParameter("allTime"))
                || "ALL".equalsIgnoreCase(req.getParameter("preset"));
        filter.toDate = AnalyticsService.parseDateOrDefault(req.getParameter("toDate"), today);
        filter.fromDate = AnalyticsService.parseDateOrDefault(req.getParameter("fromDate"), filter.toDate.minusDays(29));
        filter.keyword = firstNonBlank(req.getParameter("keyword"), req.getParameter("q"));
        filter.status = req.getParameter("status");
        filter.utmSource = req.getParameter("utmSource");
        filter.utmCampaign = req.getParameter("utmCampaign");
        filter.sortBy = req.getParameter("sortBy");
        filter.sortDir = req.getParameter("sortDir");
        filter.page = parseIntOrDefault(req.getParameter("page"), 1);
        filter.pageSize = parseIntOrDefault(
                firstNonBlank(req.getParameter("pageSize"), req.getParameter("limit")), 20);
        return filter;
    }

    public static TrafficFilter buildTrafficFilterFromRequest(
            HttpServletRequest req,
            String role,
            List<Integer> allowedPageIds
    ) {
        LocalDate today = LocalDate.now(AnalyticsService.VN_ZONE);
        Integer requestedPageId = parseRequestedPageId(req);
        List<Integer> scope = AnalyticsService.resolveEffectiveScope(role, allowedPageIds, requestedPageId);

        TrafficFilter filter = new TrafficFilter();
        filter.scopedPageIds = scope;
        filter.allTime = "true".equalsIgnoreCase(req.getParameter("allTime"))
                || "ALL".equalsIgnoreCase(req.getParameter("preset"));
        filter.toDate = AnalyticsService.parseDateOrDefault(req.getParameter("toDate"), today);
        filter.fromDate = AnalyticsService.parseDateOrDefault(req.getParameter("fromDate"), filter.toDate.minusDays(29));
        filter.utmSource = req.getParameter("utmSource");
        filter.utmMedium = req.getParameter("utmMedium");
        filter.utmCampaign = req.getParameter("utmCampaign");
        filter.deviceType = req.getParameter("deviceType");
        filter.eventType = req.getParameter("eventType");
        filter.browser = req.getParameter("browser");
        filter.keyword = firstNonBlank(req.getParameter("keyword"), req.getParameter("q"));
        filter.page = parseIntOrDefault(req.getParameter("page"), 1);
        filter.pageSize = parseIntOrDefault(req.getParameter("pageSize"), 20);
        return filter;
    }

    public static Integer parseRequestedPageId(HttpServletRequest req) {
        String raw = firstNonBlank(req.getParameter("pageId"), req.getParameter("clientId"));
        return AnalyticsService.parseClientId(raw);
    }

    @SuppressWarnings("unchecked")
    public static List<Integer> extractAllowedPageIds(HttpSession session) {
        Object attr = session != null ? session.getAttribute("allowedPageIds") : null;
        if (attr instanceof List<?> list) {
            return (List<Integer>) list;
        }
        return List.of();
    }

    private static boolean isAdmin(String role) {
        return "ADMIN".equalsIgnoreCase(role);
    }

    private static void writeForbidden(HttpServletResponse resp) throws IOException {
        writeForbidden(resp, "Bạn không có quyền thực hiện thao tác này");
    }

    private static void writeForbidden(HttpServletResponse resp, String message) throws IOException {
        writeJson(resp, HttpServletResponse.SC_FORBIDDEN,
                Map.of("success", false, "ok", false, "message", message, "error", message));
    }

    private static JsonObject parseBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder(512);
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        String raw = sb.toString().trim();
        if (raw.isEmpty()) {
            throw new IllegalArgumentException("Request body trống.");
        }
        try {
            JsonElement parsed = JsonParser.parseString(raw);
            if (!parsed.isJsonObject()) {
                throw new IllegalArgumentException("Payload phải là JSON object.");
            }
            return parsed.getAsJsonObject();
        } catch (JsonParseException ex) {
            throw new IllegalArgumentException("JSON không hợp lệ.");
        }
    }

    private static void prepareJsonResponse(HttpServletResponse resp) {
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
    }

    private static void writeJson(HttpServletResponse resp, int status, Object payload) throws IOException {
        resp.setStatus(status);
        try (PrintWriter out = resp.getWriter()) {
            out.write(GSON.toJson(payload));
        }
    }

    private static String normalizePathInfo(String pathInfo) {
        if (pathInfo == null || pathInfo.isBlank()) {
            return "/";
        }
        return pathInfo.trim();
    }

    private static Integer extractTrailingIntId(String path, String prefix) {
        if (!path.startsWith(prefix)) {
            return null;
        }
        String tail = path.substring(prefix.length()).trim();
        if (tail.isEmpty() || tail.contains("/")) {
            return null;
        }
        try {
            return Integer.parseInt(tail);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static Long extractTrailingLongId(String path, String prefix) {
        if (!path.startsWith(prefix)) {
            return null;
        }
        String tail = path.substring(prefix.length()).trim();
        if (tail.isEmpty() || tail.contains("/")) {
            return null;
        }
        try {
            return Long.parseLong(tail);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static Integer extractIdFromSegment(String path, String prefix, String suffix) {
        if (!path.startsWith(prefix) || !path.endsWith(suffix)) {
            return null;
        }
        String mid = path.substring(prefix.length(), path.length() - suffix.length()).trim();
        if (mid.isEmpty() || mid.contains("/")) {
            return null;
        }
        try {
            return Integer.parseInt(mid);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static Long extractLongIdFromSegment(String path, String prefix, String suffix) {
        if (!path.startsWith(prefix) || !path.endsWith(suffix)) {
            return null;
        }
        String mid = path.substring(prefix.length(), path.length() - suffix.length()).trim();
        if (mid.isEmpty() || mid.contains("/")) {
            return null;
        }
        try {
            return Long.parseLong(mid);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static int parseIntOrDefault(String raw, int fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private static String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) {
            return a.trim();
        }
        if (b != null && !b.isBlank()) {
            return b.trim();
        }
        return null;
    }

    private static Integer getInt(JsonObject obj, String key) {
        if (obj == null || !obj.has(key)) {
            return null;
        }
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull()) {
            return null;
        }
        try {
            return el.getAsInt();
        } catch (RuntimeException ex) {
            return null;
        }
    }

    private static Long getLong(JsonObject obj, String key) {
        if (obj == null || !obj.has(key)) {
            return null;
        }
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull()) {
            return null;
        }
        try {
            return el.getAsLong();
        } catch (RuntimeException ex) {
            return null;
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
        String val = el.getAsString().trim();
        return val.isEmpty() ? null : val;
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
}
