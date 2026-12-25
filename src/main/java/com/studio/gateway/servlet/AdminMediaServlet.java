package com.studio.gateway.servlet;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.studio.gateway.service.StockMediaService;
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
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Authenticated Admin API for searching royalty-free photography and managing saved landing page media links.
 */
@WebServlet(name = "AdminMediaServlet", urlPatterns = {"/api/v1/admin/media/*", "/api/admin/media/*"})
public class AdminMediaServlet extends HttpServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminMediaServlet.class);
    private static final Gson GSON = new Gson();
    private final StockMediaService stockMediaService = new StockMediaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        prepareJsonResponse(resp);
        String path = normalizePathInfo(req.getPathInfo());

        try {
            if ("/providers".equals(path)) {
                writeJson(resp, HttpServletResponse.SC_OK, stockMediaService.getProvidersAndCategories());
                return;
            }

            if ("/search".equals(path) || "/".equals(path)) {
                String provider = req.getParameter("provider");
                String query = req.getParameter("q");
                String category = req.getParameter("category");
                String orientation = req.getParameter("orientation");
                int page = parseIntOrDefault(req.getParameter("page"), 1);
                int perPage = parseIntOrDefault(req.getParameter("perPage"), 12);

                Map<String, Object> result = new LinkedHashMap<>(
                        stockMediaService.search(provider, query, category, orientation, page, perPage));
                Set<String> bookmarkedUrls = stockMediaService.getBookmarkedUrls();
                result.put("bookmarkedUrls", bookmarkedUrls);
                writeJson(resp, HttpServletResponse.SC_OK, result);
                return;
            }

            if ("/bookmarks".equals(path)) {
                String category = req.getParameter("category");
                String query = req.getParameter("q");
                List<Map<String, Object>> items = stockMediaService.listBookmarks(category, query);
                writeJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true, "items", items));
                return;
            }

            writeJson(resp, HttpServletResponse.SC_NOT_FOUND, Map.of("ok", false, "error", "Endpoint not found"));
        } catch (IllegalStateException ex) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, Map.of("ok", false, "error", ex.getMessage()));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            writeJson(resp, HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    Map.of("ok", false, "error", "Yêu cầu tìm ảnh bị gián đoạn."));
        } catch (IOException ex) {
            LOGGER.warn("External stock media API request failed on {}", path, ex);
            writeJson(resp, HttpServletResponse.SC_BAD_GATEWAY,
                    Map.of("ok", false, "error", "Không thể kết nối kho ảnh trực tuyến: " + ex.getMessage()));
        } catch (SQLException ex) {
            LOGGER.error("Database failure in AdminMediaServlet GET {}", path, ex);
            writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    Map.of("ok", false, "error", "Lỗi truy vấn thư viện ảnh đã lưu."));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding(StandardCharsets.UTF_8.name());
        prepareJsonResponse(resp);
        String path = normalizePathInfo(req.getPathInfo());

        if (!"/bookmarks".equals(path)) {
            writeJson(resp, HttpServletResponse.SC_NOT_FOUND, Map.of("ok", false, "error", "Endpoint not found"));
            return;
        }

        try {
            JsonObject payload = parseBody(req);
            Map<String, Object> saved = stockMediaService.saveBookmark(payload);
            writeJson(resp, HttpServletResponse.SC_CREATED, Map.of("ok", true, "item", saved));
        } catch (IllegalArgumentException ex) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, Map.of("ok", false, "error", ex.getMessage()));
        } catch (SQLException ex) {
            LOGGER.error("Database failure while saving media bookmark", ex);
            writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    Map.of("ok", false, "error", "Không thể lưu ảnh vào thư viện dự án."));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        prepareJsonResponse(resp);
        String path = normalizePathInfo(req.getPathInfo());
        Integer id = extractTrailingIntId(path, "/bookmarks/");
        if (id == null || id <= 0) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, Map.of("ok", false, "error", "Thiếu bookmark ID hợp lệ."));
            return;
        }

        try {
            boolean deleted = stockMediaService.deleteBookmark(id);
            if (!deleted) {
                writeJson(resp, HttpServletResponse.SC_NOT_FOUND, Map.of("ok", false, "error", "Không tìm thấy ảnh đã lưu."));
                return;
            }
            writeJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true, "deletedId", id));
        } catch (SQLException ex) {
            LOGGER.error("Database failure while deleting media bookmark {}", id, ex);
            writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    Map.of("ok", false, "error", "Không thể xóa ảnh khỏi thư viện."));
        }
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
        return (pathInfo == null || pathInfo.isBlank()) ? "/" : pathInfo.trim();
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
}
