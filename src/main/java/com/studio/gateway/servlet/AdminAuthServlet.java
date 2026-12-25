package com.studio.gateway.servlet;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.studio.gateway.service.AuthService;
import com.studio.gateway.service.AuthService.AuthUser;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles BCrypt authentication, session management, password changes,
 * 2-step OTP password recovery, and role-aware Admin/Client portal routing.
 * Public self-registration (/register) is intentionally disabled.
 */
@WebServlet(
        name = "AdminAuthServlet",
        urlPatterns = {"/login", "/admin/login", "/admin/logout", "/admin/dashboard", "/admin/client-portal", "/api/auth/*"}
)
public class AdminAuthServlet extends HttpServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminAuthServlet.class);
    private static final Gson GSON = new Gson();
    private static final int SESSION_TIMEOUT_SECONDS = 8 * 3600;

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String servletPath = req.getServletPath();
        String pathInfo = normalizePathInfo(req.getPathInfo());
        String ctx = req.getContextPath() == null ? "" : req.getContextPath();

        if ("/admin/logout".equals(servletPath)) {
            logoutHtml(req, resp, ctx);
            return;
        }

        if ("/login".equals(servletPath) || "/admin/login".equals(servletPath)) {
            HttpSession session = req.getSession(false);
            if (AuthService.isUserSessionValid(session)) {
                String role = String.valueOf(session.getAttribute("authRole"));
                resp.sendRedirect(resolveRoleHome(ctx, role));
                return;
            }
            req.getRequestDispatcher("/admin/login.jsp").forward(req, resp);
            return;
        }

        if ("/admin/dashboard".equals(servletPath) || "/admin/client-portal".equals(servletPath)) {
            HttpSession session = req.getSession(false);
            if (!AuthService.isUserSessionValid(session)) {
                resp.sendRedirect(ctx + "/admin/login.jsp");
                return;
            }
            String role = String.valueOf(session.getAttribute("authRole"));
            if ("/admin/dashboard".equals(servletPath) && "CLIENT".equals(role)) {
                resp.sendRedirect(ctx + "/admin/client-portal");
                return;
            }
            req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
            return;
        }

        if ("/api/auth".equals(servletPath)) {
            prepareJsonResponse(resp);
            if ("/register".equalsIgnoreCase(pathInfo)) {
                writeJson(resp, HttpServletResponse.SC_FORBIDDEN,
                        Map.of("success", false, "ok", false, "message", "Đăng ký công khai đã bị vô hiệu hóa."));
                return;
            }
            if ("/me".equals(pathInfo)) {
                HttpSession session = req.getSession(false);
                if (!AuthService.isUserSessionValid(session)) {
                    writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED,
                            Map.of("success", false, "ok", false, "message", "Chưa đăng nhập."));
                    return;
                }
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("success", true);
                out.put("ok", true);
                out.put("userId", session.getAttribute("authUserId"));
                out.put("username", session.getAttribute("authUsername"));
                out.put("fullName", session.getAttribute("authFullName"));
                out.put("role", session.getAttribute("authRole"));
                out.put("allowedPageIds", session.getAttribute("allowedPageIds"));
                writeJson(resp, HttpServletResponse.SC_OK, out);
                return;
            }
            writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                    Map.of("success", false, "ok", false, "message", "Endpoint not found"));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String servletPath = req.getServletPath();
        String pathInfo = normalizePathInfo(req.getPathInfo());
        String ctx = req.getContextPath() == null ? "" : req.getContextPath();

        if ("/admin/logout".equals(servletPath)) {
            logoutHtml(req, resp, ctx);
            return;
        }

        if ("/admin/login".equals(servletPath)) {
            handleFormOrJsonLogin(req, resp, ctx);
            return;
        }

        if (!"/api/auth".equals(servletPath)) {
            prepareJsonResponse(resp);
            writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                    Map.of("success", false, "ok", false, "message", "Endpoint not found"));
            return;
        }

        prepareJsonResponse(resp);

        try {
            switch (pathInfo) {
                case "/login" -> handleApiLogin(req, resp, ctx);
                case "/logout" -> handleApiLogout(req, resp);
                case "/change-password" -> handleChangePassword(req, resp);
                case "/forgot-password" -> handleForgotPassword(req, resp);
                case "/reset-password" -> handleResetPassword(req, resp);
                case "/register" -> writeJson(resp, HttpServletResponse.SC_FORBIDDEN,
                        Map.of("success", false, "ok", false, "message", "Đăng ký công khai đã bị vô hiệu hóa."));
                default -> writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                        Map.of("success", false, "ok", false, "message", "Endpoint not found"));
            }
        } catch (IllegalArgumentException ex) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                    Map.of("success", false, "ok", false, "message", ex.getMessage(), "error", ex.getMessage()));
        } catch (SQLException ex) {
            LOGGER.error("Database failure in AdminAuthServlet on {}", pathInfo, ex);
            writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    Map.of("success", false, "ok", false, "message", "Lỗi kết nối cơ sở dữ liệu."));
        }
    }

    private void handleFormOrJsonLogin(HttpServletRequest req, HttpServletResponse resp, String ctx) throws IOException {
        String contentType = req.getContentType();
        if (contentType != null && contentType.toLowerCase().contains("application/json")) {
            prepareJsonResponse(resp);
            try {
                handleApiLogin(req, resp, ctx);
            } catch (SQLException ex) {
                LOGGER.error("Database failure during JSON login", ex);
                writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        Map.of("success", false, "ok", false, "message", "Lỗi kết nối cơ sở dữ liệu."));
            }
            return;
        }

        String username = trimToEmpty(req.getParameter("username"));
        String password = req.getParameter("password");
        if (username.isEmpty() || password == null || password.isEmpty()) {
            resp.sendRedirect(ctx + "/admin/login.jsp?error=invalid");
            return;
        }

        try {
            AuthUser user = authService.authenticate(username, password);
            if (user == null) {
                resp.sendRedirect(ctx + "/admin/login.jsp?error=invalid");
                return;
            }
            establishAuthenticatedSession(req, user);
            resp.sendRedirect(resolveRoleHome(ctx, user.getRole()));
        } catch (SQLException ex) {
            LOGGER.error("Database failure during form login", ex);
            resp.sendRedirect(ctx + "/admin/login.jsp?error=server");
        }
    }

    private void handleApiLogin(HttpServletRequest req, HttpServletResponse resp, String ctx)
            throws IOException, SQLException {
        JsonObject body = parseBody(req);
        String username = trimToEmpty(getString(body, "username"));
        String password = getRawString(body, "password");

        if (username.isEmpty() || password == null || password.isEmpty()) {
            writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    Map.of("success", false, "ok", false,
                            "message", "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu."));
            return;
        }

        AuthUser user = authService.authenticate(username, password);
        if (user == null) {
            writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    Map.of("success", false, "ok", false,
                            "message", "Tên đăng nhập hoặc mật khẩu không chính xác, hoặc tài khoản đang bị khóa."));
            return;
        }

        establishAuthenticatedSession(req, user);
        String redirectUrl = resolveRoleHome(ctx, user.getRole());

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("ok", true);
        out.put("role", user.getRole());
        out.put("username", user.getUsername());
        out.put("fullName", user.getFullName());
        out.put("allowedPageIds", user.getAllowedPageIds());
        out.put("redirectUrl", redirectUrl);
        writeJson(resp, HttpServletResponse.SC_OK, out);
    }

    private void handleApiLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        writeJson(resp, HttpServletResponse.SC_OK, Map.of("success", true, "ok", true));
    }

    private void handleChangePassword(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {
        HttpSession session = req.getSession(false);
        if (!AuthService.isUserSessionValid(session)) {
            writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    Map.of("success", false, "ok", false, "message", "Vui lòng đăng nhập để đổi mật khẩu."));
            return;
        }
        long userId = ((Number) session.getAttribute("authUserId")).longValue();
        JsonObject body = parseBody(req);
        String currentPassword = getRawString(body, "currentPassword");
        String newPassword = getRawString(body, "newPassword");
        String confirmPassword = getRawString(body, "confirmPassword");

        authService.changePassword(userId, currentPassword, newPassword, confirmPassword);
        writeJson(resp, HttpServletResponse.SC_OK,
                Map.of("success", true, "ok", true, "message", "Đổi mật khẩu thành công."));
    }

    private void handleForgotPassword(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {
        JsonObject body = parseBody(req);
        String username = trimToEmpty(getString(body, "username"));
        if (username.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập tên đăng nhập hoặc email tài khoản.");
        }
        authService.requestPasswordResetOtp(username);
        writeJson(resp, HttpServletResponse.SC_OK,
                Map.of("success", true, "ok", true,
                        "message", "Nếu tài khoản tồn tại và đã cấu hình email, mã OTP 6 chữ số đã được gửi tới hộp thư của tài khoản đó."));
    }

    private void handleResetPassword(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, SQLException {
        JsonObject body = parseBody(req);
        String username = getString(body, "username");
        String otpCode = getString(body, "otpCode");
        String newPassword = getRawString(body, "newPassword");

        authService.resetPasswordWithOtp(username, otpCode, newPassword);
        writeJson(resp, HttpServletResponse.SC_OK,
                Map.of("success", true, "ok", true,
                        "message", "Đặt lại mật khẩu thành công. Vui lòng đăng nhập lại."));
    }

    private static void establishAuthenticatedSession(HttpServletRequest req, AuthUser user) {
        HttpSession oldSession = req.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = req.getSession(true);
        session.setMaxInactiveInterval(SESSION_TIMEOUT_SECONDS);
        session.setAttribute("authUserId", user.getId());
        session.setAttribute("authUsername", user.getUsername());
        session.setAttribute("authFullName", user.getFullName());
        session.setAttribute("authRole", user.getRole());
        session.setAttribute("allowedPageIds", List.copyOf(user.getAllowedPageIds()));
        session.setAttribute("sessionTokenVersion", AuthService.nextSessionTokenVersion());

        // Backward-compatibility attributes
        session.setAttribute("adminAuthenticated", Boolean.TRUE);
        session.setAttribute("adminUserId", user.getId());
        session.setAttribute("adminUsername", user.getUsername());
        session.setAttribute("adminFullName", user.getFullName());
    }

    private static String resolveRoleHome(String ctx, String role) {
        return "ADMIN".equalsIgnoreCase(role)
                ? ctx + "/admin/dashboard"
                : ctx + "/admin/client-portal";
    }

    private static void logoutHtml(HttpServletRequest req, HttpServletResponse resp, String ctx) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.sendRedirect(ctx + "/admin/login.jsp?loggedOut=1");
    }

    private static JsonObject parseBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder(256);
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        String raw = sb.toString().trim();
        if (raw.isEmpty()) {
            throw new IllegalArgumentException("Dữ liệu gửi lên đang trống.");
        }
        try {
            JsonElement parsed = JsonParser.parseString(raw);
            if (!parsed.isJsonObject()) {
                throw new IllegalArgumentException("Payload phải là JSON object.");
            }
            return parsed.getAsJsonObject();
        } catch (JsonParseException ex) {
            throw new IllegalArgumentException("Định dạng JSON không hợp lệ.");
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

    private static String getString(JsonObject obj, String key) {
        if (obj == null || !obj.has(key)) {
            return null;
        }
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) {
            return null;
        }
        return el.getAsString().trim();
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

    private static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
