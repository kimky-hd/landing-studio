package com.studio.gateway.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/**
 * Routes clean /demo/* URLs to their corresponding industry demo JSP pages.
 */
@WebServlet(urlPatterns = {"/demo/bat-dong-san", "/demo/tham-my", "/demo/su-kien"})
public class DemoPageServlet extends HttpServlet {

    private static final Map<String, String> ROUTE_MAP = Map.of(
            "/demo/bat-dong-san", "/demo-bat-dong-san.jsp",
            "/demo/tham-my", "/demo-tham-my.jsp",
            "/demo/su-kien", "/demo-su-kien.jsp"
    );

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        String targetJsp = ROUTE_MAP.get(path);
        if (targetJsp == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.getRequestDispatcher(targetJsp).forward(req, resp);
    }
}
