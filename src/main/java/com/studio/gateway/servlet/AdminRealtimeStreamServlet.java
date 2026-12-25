package com.studio.gateway.servlet;

import com.studio.gateway.service.AnalyticsService;
import com.studio.gateway.service.AnalyticsService.AccessDeniedException;
import com.studio.gateway.service.RealtimeEventBus;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * RBAC-enforced Server-Sent Events (SSE) stream for live traffic, lead alerts,
 * and dashboard KPI updates without polling delays.
 */
@WebServlet(
        name = "AdminRealtimeStreamServlet",
        urlPatterns = {"/api/v1/admin/stream", "/api/admin/stream"},
        asyncSupported = true
)
public class AdminRealtimeStreamServlet extends HttpServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminRealtimeStreamServlet.class);
    private final AnalyticsService analyticsService = new AnalyticsService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("authUserId") == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write("{\"ok\":false,\"error\":\"Unauthorized\"}");
            return;
        }

        String role = String.valueOf(session.getAttribute("authRole"));
        boolean isAdmin = "ADMIN".equalsIgnoreCase(role);
        List<Integer> allowedPageIds = AdminApiServlet.extractAllowedPageIds(session);
        Integer requestedPageId = AdminApiServlet.parseRequestedPageId(req);

        try {
            List<Integer> scope = AnalyticsService.resolveEffectiveScope(role, allowedPageIds, requestedPageId);
            Map<String, Object> initialSnapshot = analyticsService.getRealtimeSnapshot(scope);
            RealtimeEventBus.getInstance().register(req, resp, isAdmin, allowedPageIds, requestedPageId, initialSnapshot);
        } catch (AccessDeniedException ex) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write("{\"ok\":false,\"error\":\"" + ex.getMessage().replace("\"", "\\\"") + "\"}");
        } catch (SQLException ex) {
            LOGGER.error("Failed to open realtime SSE stream", ex);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write("{\"ok\":false,\"error\":\"Internal server error\"}");
        }
    }
}
