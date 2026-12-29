package com.studio.gateway.servlet;

import com.google.gson.Gson;
import com.studio.gateway.service.PricingPackageService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Public read-only endpoint exposing active Design and Care packages for homepage consumption.
 */
@WebServlet(name = "PublicPricingServlet", urlPatterns = {"/api/v1/pricing", "/api/pricing"})
public class PublicPricingServlet extends HttpServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(PublicPricingServlet.class);
    private static final Gson GSON = new Gson();
    private final PricingPackageService pricingPackageService = new PricingPackageService();

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!handleCors(req, resp)) {
            return;
        }
        resp.setHeader("Access-Control-Max-Age", "86400");
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!handleCors(req, resp)) {
            return;
        }
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "public, max-age=60, stale-while-revalidate=300");

        try {
            Map<String, List<Map<String, Object>>> grouped = pricingPackageService.listActivePackagesGrouped();
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("ok", true);
            out.put("success", true);
            out.put("design", grouped.getOrDefault("design", List.of()));
            out.put("care", grouped.getOrDefault("care", List.of()));
            resp.setStatus(HttpServletResponse.SC_OK);
            try (PrintWriter outWriter = resp.getWriter()) {
                outWriter.write(GSON.toJson(out));
            }
        } catch (SQLException ex) {
            LOGGER.error("Failed to fetch public pricing packages", ex);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            try (PrintWriter outWriter = resp.getWriter()) {
                outWriter.write("{\"ok\":false,\"success\":false,\"error\":\"Database error\"}");
            }
        }
    }

    private static boolean handleCors(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String rawOrigin = req.getHeader("Origin");
        String origin = rawOrigin == null ? null : rawOrigin.trim();
        if (origin == null || origin.isEmpty()) {
            return true;
        }
        if (!LeadCaptureServlet.isOriginAllowed(origin)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
            resp.setContentType("application/json;charset=UTF-8");
            try (PrintWriter outWriter = resp.getWriter()) {
                outWriter.write("{\"ok\":false,\"success\":false,\"error\":\"Origin không được phép truy cập.\"}");
            }
            return false;
        }
        resp.setHeader("Access-Control-Allow-Origin", origin);
        resp.setHeader("Vary", "Origin");
        resp.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Accept, Content-Type");
        return true;
    }
}
