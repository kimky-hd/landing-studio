package com.studio.gateway.filter;

import com.studio.gateway.service.AuthService;
import com.studio.gateway.service.AuthService.AuthUser;
import com.studio.gateway.service.PortfolioTokenService;
import com.studio.gateway.servlet.PublicPortfolioServlet;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Guards Admin Cockpit views and REST APIs with session validation and strict RBAC enforcement.
 */
@WebFilter(
        filterName = "AdminAuthFilter",
        urlPatterns = {"/admin/*", "/api/admin/*", "/api/v1/admin/*", "/api/auth/change-password", "/api/auth/me"},
        asyncSupported = true
)
public class AdminAuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (!(request instanceof HttpServletRequest req) || !(response instanceof HttpServletResponse resp)) {
            chain.doFilter(request, response);
            return;
        }

        String contextPath = req.getContextPath();
        String uri = req.getRequestURI();
        String path = (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath))
                ? uri.substring(contextPath.length())
                : uri;

        if ("/admin/login.jsp".equals(path) || "/admin/login".equals(path) || "/admin/logout".equals(path)) {
            chain.doFilter(request, response);
            return;
        }

        if (path.startsWith("/api/v1/admin/portfolio")) {
            if ("OPTIONS".equalsIgnoreCase(req.getMethod())
                    || ("POST".equalsIgnoreCase(req.getMethod()) && "/api/v1/admin/portfolio/login".equals(path))) {
                chain.doFilter(request, response);
                return;
            }
        }

        HttpSession session = req.getSession(false);
        boolean hasValidSession = AuthService.isUserSessionValid(session);
        AuthUser portfolioTokenUser = (!hasValidSession && path.startsWith("/api/v1/admin/portfolio"))
                ? PortfolioTokenService.verifyAuthorizationHeader(req.getHeader("Authorization"))
                : null;

        if (!hasValidSession && portfolioTokenUser == null) {
            if (session != null) {
                try {
                    session.invalidate();
                } catch (IllegalStateException ignored) {
                    // Session already invalidated
                }
            }
            if (path.startsWith("/api/v1/admin/portfolio")) {
                if (!PublicPortfolioServlet.applyPortfolioCors(
                        req, resp, "GET, POST, PUT, DELETE, OPTIONS", "Content-Type, Authorization", true)) {
                    return;
                }
            }
            if (path.startsWith("/api/")) {
                writeJsonError(resp, HttpServletResponse.SC_UNAUTHORIZED,
                        "Phiên đăng nhập không hợp lệ hoặc đã hết hạn.", "Unauthorized");
                return;
            }
            String target = (contextPath == null ? "" : contextPath) + "/admin/login.jsp";
            resp.sendRedirect(target);
            return;
        }

        if (portfolioTokenUser != null) {
            req.setAttribute("portfolioAuthUser", portfolioTokenUser);
        }

        String role = hasValidSession
                ? String.valueOf(session.getAttribute("authRole")).toUpperCase(Locale.ROOT)
                : String.valueOf(portfolioTokenUser.getRole()).toUpperCase(Locale.ROOT);
        if (!"ADMIN".equals(role) && isAdminOnlyRequest(path, req.getMethod())) {
            if (path.startsWith("/api/v1/admin/portfolio")) {
                if (!PublicPortfolioServlet.applyPortfolioCors(
                        req, resp, "GET, POST, PUT, DELETE, OPTIONS", "Content-Type, Authorization", true)) {
                    return;
                }
            }
            if (path.startsWith("/api/")) {
                writeJsonError(resp, HttpServletResponse.SC_FORBIDDEN,
                        "Bạn không có quyền thực hiện thao tác này", "Forbidden");
            } else {
                String ctx = contextPath == null ? "" : contextPath;
                resp.sendRedirect(ctx + "/admin/client-portal");
            }
            return;
        }

        chain.doFilter(request, response);
    }

    public static boolean isAdminOnlyRequest(String path, String method) {
        String subPath = null;
        if (path.startsWith("/api/v1/admin")) {
            subPath = path.substring("/api/v1/admin".length());
        } else if (path.startsWith("/api/admin")) {
            subPath = path.substring("/api/admin".length());
        }
        if (subPath == null) {
            return false;
        }
        if (subPath.startsWith("/users")
                || subPath.startsWith("/config")
                || subPath.startsWith("/packages")
                || subPath.startsWith("/projects")
                || subPath.startsWith("/cashflow")
                || subPath.startsWith("/portfolio")
                || subPath.startsWith("/pool")) {
            return true;
        }
        if (subPath.startsWith("/pages") || subPath.startsWith("/clients")) {
            return !"GET".equalsIgnoreCase(method);
        }
        return false;
    }

    private static void writeJsonError(HttpServletResponse resp, int status, String message, String errorCode)
            throws IOException {
        resp.setStatus(status);
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        try (PrintWriter out = resp.getWriter()) {
            out.write("{\"success\":false,\"ok\":false,\"message\":\""
                    + escapeJson(message) + "\",\"error\":\"" + escapeJson(errorCode) + "\"}");
        }
    }

    private static String escapeJson(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
