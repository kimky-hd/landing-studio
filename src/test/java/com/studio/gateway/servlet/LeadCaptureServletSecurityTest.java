package com.studio.gateway.servlet;

import com.google.gson.JsonObject;
import com.studio.gateway.config.DBContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class LeadCaptureServletSecurityTest {

    @AfterEach
    void tearDown() {
        System.clearProperty("ALLOWED_ORIGINS");
        System.clearProperty("BLOCK_LOCALHOST_ORIGINS");
        LeadCaptureServlet.resetRateLimitsForTest();
    }

    @Test
    void defaultCorsWhitelistAllowsOfficialDomainsAndLocalhost() {
        assertTrue(LeadCaptureServlet.isOriginAllowed("https://landingstudio.info.vn"));
        assertTrue(LeadCaptureServlet.isOriginAllowed("https://www.landingstudio.info.vn/"));
        assertTrue(LeadCaptureServlet.isOriginAllowed("https://tohien.landingstudio.info.vn"));
        assertTrue(LeadCaptureServlet.isOriginAllowed("https://kineta.landingstudio.info.vn"));
        assertTrue(LeadCaptureServlet.isOriginAllowed("http://localhost:8080"));
        assertTrue(LeadCaptureServlet.isOriginAllowed("http://127.0.0.1:5173"));
    }

    @Test
    void defaultCorsWhitelistRejectsUntrustedOrigins() {
        assertFalse(LeadCaptureServlet.isOriginAllowed("https://evil.example.com"));
        assertFalse(LeadCaptureServlet.isOriginAllowed("https://landingstudio.info.vn.evil.com"));
        assertFalse(LeadCaptureServlet.isOriginAllowed("null"));
        assertFalse(LeadCaptureServlet.isOriginAllowed(""));
    }

    @Test
    void corsOverrideAndBlockLocalhostFlagsAreRespected() {
        System.setProperty("ALLOWED_ORIGINS", "https://custom.example.org/, https://partner.example.net");
        System.setProperty("BLOCK_LOCALHOST_ORIGINS", "true");

        assertTrue(LeadCaptureServlet.isOriginAllowed("https://custom.example.org"));
        assertTrue(LeadCaptureServlet.isOriginAllowed("https://partner.example.net"));
        assertFalse(LeadCaptureServlet.isOriginAllowed("https://landingstudio.info.vn"));
        assertFalse(LeadCaptureServlet.isOriginAllowed("http://localhost:8080"));
    }

    @Test
    void ipRateLimitAllowsFivePerMinuteThenResetsAfterWindow() {
        long t0 = 1_000_000L;
        for (int i = 0; i < 5; i++) {
            assertTrue(LeadCaptureServlet.allowIpRequest("203.0.113.10", t0 + i * 1_000L));
        }
        assertFalse(LeadCaptureServlet.allowIpRequest("203.0.113.10", t0 + 10_000L));
        assertTrue(LeadCaptureServlet.allowIpRequest("203.0.113.11", t0 + 10_000L));
        assertTrue(LeadCaptureServlet.allowIpRequest("203.0.113.10", t0 + 60_001L));
    }

    @Test
    void clientPhoneRateLimitAllowsThreePerTenMinutesThenResetsAfterWindow() {
        long t0 = 2_000_000L;
        assertTrue(LeadCaptureServlet.allowClientPhoneRequest(7, "0901234567", t0));
        assertTrue(LeadCaptureServlet.allowClientPhoneRequest(7, "0901234567", t0 + 1_000L));
        assertTrue(LeadCaptureServlet.allowClientPhoneRequest(7, "0901234567", t0 + 2_000L));
        assertFalse(LeadCaptureServlet.allowClientPhoneRequest(7, "0901234567", t0 + 3_000L));

        assertTrue(LeadCaptureServlet.allowClientPhoneRequest(7, "0909876543", t0 + 3_000L));
        assertTrue(LeadCaptureServlet.allowClientPhoneRequest(8, "0901234567", t0 + 3_000L));
        assertTrue(LeadCaptureServlet.allowClientPhoneRequest(7, "0901234567", t0 + 600_001L));
    }

    @Test
    void rollbackClientPhoneRequestRestoresQuotaOnServerFailure() {
        long t0 = 3_000_000L;
        assertTrue(LeadCaptureServlet.allowClientPhoneRequest(11, "0912345678", t0));
        assertTrue(LeadCaptureServlet.allowClientPhoneRequest(11, "0912345678", t0 + 1_000L));
        assertTrue(LeadCaptureServlet.allowClientPhoneRequest(11, "0912345678", t0 + 2_000L));

        LeadCaptureServlet.rollbackClientPhoneRequest(11, "0912345678", t0 + 2_000L);

        assertTrue(LeadCaptureServlet.allowClientPhoneRequest(11, "0912345678", t0 + 3_000L));
        assertFalse(LeadCaptureServlet.allowClientPhoneRequest(11, "0912345678", t0 + 4_000L));
    }

    @Test
    void processLeadRequestTruncatesOversizedFieldsWithoutSqlError() throws Exception {
        try (Connection conn = DBContext.getConnection()) {
            String apiKey = null;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT api_key FROM Clients WHERE is_active = 1 ORDER BY client_id ASC LIMIT 1");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    apiKey = rs.getString("api_key");
                }
            }
            assumeTrue(apiKey != null && !apiKey.isBlank(), "No active client seed available");

            JsonObject payload = new JsonObject();
            payload.addProperty("fullName", "A".repeat(220));
            payload.addProperty("phone", "0968293081");
            payload.addProperty("email", "u".repeat(210) + "@example.vn");
            payload.addProperty("note", "N".repeat(1200));
            payload.addProperty("utm_source", "S".repeat(180));
            payload.addProperty("utm_medium", "M".repeat(180));
            payload.addProperty("utm_campaign", "C".repeat(180));
            payload.addProperty("page_url", "https://landingstudio.info.vn/?" + "q=".repeat(450));

            conn.setAutoCommit(false);
            try {
                LeadCaptureServlet.LeadResult result = LeadCaptureServlet.processLeadRequest(
                        conn,
                        apiKey,
                        payload.toString(),
                        "2001:db8:" + "a".repeat(70),
                        false
                );
                assertEquals(200, result.statusCode);
                assertTrue(result.success);
                assertNotNull(result.leadId);
                assertTrue(result.leadId > 0L);
            } finally {
                conn.rollback();
                conn.setAutoCommit(true);
            }
        }
    }
}
