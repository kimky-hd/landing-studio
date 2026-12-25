package com.studio.gateway.servlet;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
}
