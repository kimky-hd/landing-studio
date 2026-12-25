package com.studio.gateway;

import com.google.gson.JsonObject;
import com.studio.gateway.config.AdminSchemaInitializer;
import com.studio.gateway.config.DBContext;
import com.studio.gateway.service.AnalyticsService;
import com.studio.gateway.service.AnalyticsService.AccessDeniedException;
import com.studio.gateway.service.AnalyticsService.LeadFilter;
import com.studio.gateway.service.AnalyticsService.TrafficFilter;
import com.studio.gateway.service.AuthService;
import com.studio.gateway.service.AuthService.AuthUser;
import com.studio.gateway.service.NotificationOutboxService;
import com.studio.gateway.service.NotificationOutboxService.DeliveryOutcome;
import com.studio.gateway.service.PricingPackageService;
import com.studio.gateway.service.RealtimeEventBus;
import com.studio.gateway.service.StockMediaService;
import com.studio.gateway.service.TrafficRollupService;
import com.studio.gateway.servlet.LeadCaptureServlet;
import com.studio.gateway.servlet.ReportExportServlet;
import com.studio.gateway.servlet.ReportExportServlet.ExportMeta;
import com.studio.gateway.servlet.TrafficTrackServlet;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminCockpitSmokeTest {

    @AfterAll
    static void tearDown() {
        DBContext.shutdown();
    }

    @Test
    void schemaMigrationSeedsAdminAndSupportsExportsWithVietnameseUtf8() throws Exception {
        AdminSchemaInitializer.initializeSchema();

        try (Connection conn = DBContext.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("SHOW TABLES LIKE 'admin_users'");
                 ResultSet rs = ps.executeQuery()) {
                assertEquals(false, rs.next(), "Legacy admin_users table should be dropped");
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT username, password_hash, full_name, role, is_active FROM users WHERE role = 'ADMIN' ORDER BY id ASC LIMIT 1");
                 ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "At least one ADMIN user should exist in users table");
                assertEquals("ADMIN", rs.getString("role"));
                assertTrue(rs.getBoolean("is_active"));
                String hash = rs.getString("password_hash");
                assertNotNull(hash, "Admin password hash should not be null");
                assertTrue(hash.startsWith("$2a$") || hash.startsWith("$2b$") || hash.startsWith("$2y$"),
                        "Admin password should use BCrypt hash");
                if ("admin".equals(rs.getString("username"))) {
                    assertTrue(BCrypt.checkpw("Admin@123456", hash),
                            "Seeded BCrypt hash should verify Admin@123456");
                }
                assertNotNull(rs.getString("full_name"));
            }

            for (String table : List.of("page_traffic", "daily_traffic_stats", "users", "user_landing_pages", "password_reset_tokens", "notification_outbox")) {
                try (PreparedStatement ps = conn.prepareStatement("SHOW TABLES LIKE ?")) {
                    ps.setString(1, table);
                    try (ResultSet rs = ps.executeQuery()) {
                        assertTrue(rs.next(), table + " table should exist");
                    }
                }
            }
        }

        AnalyticsService service = new AnalyticsService();
        LocalDate today = LocalDate.now(AnalyticsService.VN_ZONE);
        Map<String, Object> overview = service.getOverview(null, today.minusDays(29), today, "ALL");
        assertEquals(Boolean.TRUE, overview.get("ok"));

        List<Map<String, Object>> leads = service.listLeads(null, today.minusDays(29), today, "ALL", "ALL", null, 100);

        ByteArrayOutputStream xlsxOut = new ByteArrayOutputStream();
        ReportExportServlet.writeExcelReport(xlsxOut, overview, leads);
        byte[] xlsxBytes = xlsxOut.toByteArray();
        assertTrue(xlsxBytes.length > 1000, "Generated XLSX should be non-empty");

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsxBytes))) {
            XSSFSheet sheet1 = wb.getSheet("Tong_Quan_Landing_Page");
            XSSFSheet sheet2 = wb.getSheet("Chi_Tiet_Leads");
            XSSFSheet sheet3 = wb.getSheet("Hanh_Vi_VA_Chien_Dich");
            assertNotNull(sheet1);
            assertNotNull(sheet2);
            assertNotNull(sheet3);
            assertTrue(sheet1.getRow(0).getCell(0).getStringCellValue().contains("Báo Cáo Hiệu Suất"));
            assertEquals("Tên Landing Page", sheet1.getRow(3).getCell(1).getStringCellValue());
        }

        ByteArrayOutputStream pdfOut = new ByteArrayOutputStream();
        ReportExportServlet.writePdfReport(pdfOut, overview);
        byte[] pdfBytes = pdfOut.toByteArray();
        assertTrue(pdfBytes.length > 1000, "Generated PDF should be non-empty");
        String header = new String(pdfBytes, 0, 5, StandardCharsets.US_ASCII);
        assertEquals("%PDF-", header);
    }

    @Test
    @SuppressWarnings("unchecked")
    void rbacAuthOtpFiltersAndFilteredReportsWorkEndToEnd() throws Exception {
        AdminSchemaInitializer.initializeSchema();

        AuthService authService = new AuthService();
        AnalyticsService analyticsService = new AnalyticsService();
        String suffix = String.valueOf(System.currentTimeMillis());
        String clientUsername = "smoke_client_" + suffix + "@test.vn";
        Integer page1Id = null;
        Integer page2Id = null;
        Long clientUserId = null;

        try {
            // 1. Transactional Landing Page + CLIENT Account provisioning
            JsonObject p1Payload = new JsonObject();
            p1Payload.addProperty("clientName", "KINETA Pilates Smoke " + suffix);
            p1Payload.addProperty("domainUrl", "https://kineta-smoke.vn");
            p1Payload.addProperty("status", "ACTIVE");
            p1Payload.addProperty("clientFullName", "Chị Lan Smoke");
            p1Payload.addProperty("clientUsername", clientUsername);
            p1Payload.addProperty("clientPassword", "ClientPass123");

            Map<String, Object> created1 = analyticsService.createClient(p1Payload);
            assertNotNull(created1);
            page1Id = ((Number) created1.get("clientId")).intValue();
            Map<String, Object> acc1 = (Map<String, Object>) created1.get("clientAccount");
            assertNotNull(acc1);
            clientUserId = ((Number) acc1.get("userId")).longValue();
            assertEquals("CLIENT", acc1.get("role"));
            assertEquals(Boolean.FALSE, acc1.get("reusedExisting"));

            // 2. Second page reusing same CLIENT username
            JsonObject p2Payload = new JsonObject();
            p2Payload.addProperty("clientName", "Aurora Spa Smoke " + suffix);
            p2Payload.addProperty("domainUrl", "https://aurora-smoke.vn");
            p2Payload.addProperty("status", "PAUSED");
            p2Payload.addProperty("clientUsername", clientUsername);
            Map<String, Object> created2 = analyticsService.createClient(p2Payload);
            page2Id = ((Number) created2.get("clientId")).intValue();
            Map<String, Object> acc2 = (Map<String, Object>) created2.get("clientAccount");
            assertEquals(Boolean.TRUE, acc2.get("reusedExisting"));
            assertEquals(clientUserId, ((Number) acc2.get("userId")).longValue());

            // 3. Authenticate CLIENT & verify allowedPageIds
            AuthUser user = authService.authenticate(clientUsername, "ClientPass123");
            assertNotNull(user);
            assertEquals("CLIENT", user.getRole());
            assertTrue(user.getAllowedPageIds().contains(page1Id));
            assertTrue(user.getAllowedPageIds().contains(page2Id));

            // 4. Change password & OTP 5-attempt lockout + recovery
            authService.changePassword(clientUserId, "ClientPass123", "ChangedPass99", "ChangedPass99");
            assertNull(authService.authenticate(clientUsername, "ClientPass123"));
            assertNotNull(authService.authenticate(clientUsername, "ChangedPass99"));

            assertTrue(authService.requestPasswordResetOtp(clientUsername));
            for (int attempt = 0; attempt < 5; attempt++) {
                assertThrows(IllegalArgumentException.class,
                        () -> authService.resetPasswordWithOtp(clientUsername, "999999", "Recovered88"));
            }
            // Request new OTP and fetch from DB for verification
            assertTrue(authService.requestPasswordResetOtp(clientUsername));
            String realOtp = null;
            try (Connection conn = DBContext.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT otp_code FROM password_reset_tokens WHERE user_id = ? AND is_used = FALSE ORDER BY id DESC LIMIT 1")) {
                ps.setLong(1, clientUserId);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    realOtp = rs.getString("otp_code");
                }
            }
            authService.resetPasswordWithOtp(clientUsername, realOtp, "Recovered88");
            assertNotNull(authService.authenticate(clientUsername, "Recovered88"));

            // 5. RBAC Scope Enforcement check
            List<Integer> restrictedScope = List.of(page1Id);
            final int forbiddenPage = page2Id;
            assertThrows(AccessDeniedException.class,
                    () -> AnalyticsService.resolveEffectiveScope("CLIENT", restrictedScope, forbiddenPage));

            // 6. Toggle lock/unlock
            Map<String, Object> locked = authService.toggleUserStatus(clientUserId, -1L);
            assertEquals(Boolean.FALSE, locked.get("isActive"));
            assertNull(authService.authenticate(clientUsername, "Recovered88"));
            Map<String, Object> unlocked = authService.toggleUserStatus(clientUserId, -1L);
            assertEquals(Boolean.TRUE, unlocked.get("isActive"));

            // 7. Seed sample Lead & Traffic on page1Id and verify filters + pagination + exports
            try (Connection conn = DBContext.getConnection()) {
                try (PreparedStatement insLead = conn.prepareStatement("""
                        INSERT INTO leads (client_id, full_name, phone, email, note, utm_source, utm_campaign, status)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                        """)) {
                    insLead.setInt(1, page1Id);
                    insLead.setString(2, "Nguyễn Thị Thúy An");
                    insLead.setString(3, "0987654321");
                    insLead.setString(4, "an.nguyen@example.com");
                    insLead.setString(5, "Đăng ký gói trải nghiệm 299k Reformer Ă Â Đ Ê Ô Ơ Ư");
                    insLead.setString(6, "facebook");
                    insLead.setString(7, "khai_truong_q4");
                    insLead.setString(8, "NEW");
                    insLead.executeUpdate();
                }

                try (PreparedStatement insTraffic = conn.prepareStatement("""
                        INSERT INTO page_traffic (client_id, visitor_hash, event_type, utm_source, utm_medium, utm_campaign, device_type, page_url, referrer, ip_address)
                        VALUES (?, ?, 'PAGE_VIEW', 'facebook', 'cpc', 'khai_truong_q4', 'MOBILE', 'https://kineta-smoke.vn/#booking', 'https://m.facebook.com', '113.190.10.22')
                        """)) {
                    insTraffic.setInt(1, page1Id);
                    insTraffic.setString(2, "vis_" + suffix);
                    insTraffic.executeUpdate();
                }
            }

            LeadFilter leadFilter = new LeadFilter();
            leadFilter.scopedPageIds = List.of(page1Id);
            leadFilter.allTime = true;
            leadFilter.keyword = "0987654321";
            leadFilter.status = "NEW";
            leadFilter.utmSource = "FACEBOOK";
            leadFilter.page = 1;
            leadFilter.pageSize = 20;

            Map<String, Object> leadRes = analyticsService.searchLeads(leadFilter, true);
            assertEquals(1L, ((Number) leadRes.get("total")).longValue());
            List<Map<String, Object>> filteredLeads = (List<Map<String, Object>>) leadRes.get("leads");
            assertEquals("0987654321", filteredLeads.get(0).get("phone"));

            TrafficFilter trafficFilter = new TrafficFilter();
            trafficFilter.scopedPageIds = List.of(page1Id);
            trafficFilter.allTime = true;
            trafficFilter.deviceType = "MOBILE";
            trafficFilter.keyword = "113.190.10.22";
            trafficFilter.page = 1;
            trafficFilter.pageSize = 20;

            Map<String, Object> trafficRes = analyticsService.searchTraffic(trafficFilter, true);
            assertEquals(1L, ((Number) trafficRes.get("total")).longValue());
            List<Map<String, Object>> filteredTraffic = (List<Map<String, Object>>) trafficRes.get("traffic");
            Map<String, Object> trafficKpis = (Map<String, Object>) trafficRes.get("kpis");
            assertEquals(1L, ((Number) trafficKpis.get("totalViews")).longValue());

            // 8. Export Excel & PDF for filtered Leads and Traffic
            ExportMeta meta = new ExportMeta(
                    "KINETA Pilates Smoke",
                    "Chị Lan Smoke (" + clientUsername + ")",
                    "06/12/2026 06:00",
                    "Nguồn: Facebook | Trạng thái: Mới"
            );

            ByteArrayOutputStream leadsXlsx = new ByteArrayOutputStream();
            ReportExportServlet.writeLeadsExcel(leadsXlsx, meta, filteredLeads);
            try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(leadsXlsx.toByteArray()))) {
                XSSFSheet sheet = wb.getSheet("Bao_Cao_Leads");
                assertNotNull(sheet);
                assertNotNull(sheet.getPaneInformation(), "Freeze pane should be enabled at row 5");
                assertEquals("0987654321", sheet.getRow(5).getCell(3).getStringCellValue(),
                        "Leading zero in phone number must be preserved as text");
            }

            ByteArrayOutputStream trafficXlsx = new ByteArrayOutputStream();
            ReportExportServlet.writeTrafficExcel(trafficXlsx, meta, trafficKpis, filteredTraffic);
            try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(trafficXlsx.toByteArray()))) {
                XSSFSheet sheet = wb.getSheet("Bao_Cao_Traffic");
                assertNotNull(sheet);
                assertEquals("MOBILE", sheet.getRow(5).getCell(4).getStringCellValue());
            }

            ByteArrayOutputStream leadsPdf = new ByteArrayOutputStream();
            ReportExportServlet.writeLeadsPdf(leadsPdf, meta, filteredLeads);
            byte[] leadsPdfBytes = leadsPdf.toByteArray();
            assertTrue(leadsPdfBytes.length > 1000);
            assertEquals("%PDF-", new String(leadsPdfBytes, 0, 5, StandardCharsets.US_ASCII));

            ByteArrayOutputStream trafficPdf = new ByteArrayOutputStream();
            ReportExportServlet.writeTrafficPdf(trafficPdf, meta, trafficKpis, filteredTraffic);
            byte[] trafficPdfBytes = trafficPdf.toByteArray();
            assertTrue(trafficPdfBytes.length > 1000);
            assertEquals("%PDF-", new String(trafficPdfBytes, 0, 5, StandardCharsets.US_ASCII));

            // 9. ListClients owner keyword filter
            List<Map<String, Object>> foundPages = analyticsService.listClients(
                    LocalDate.now().minusDays(1), LocalDate.now(), null, clientUsername, "ACTIVE");
            assertEquals(1, foundPages.size());
            assertEquals(page1Id, foundPages.get(0).get("clientId"));
        } finally {
            try (Connection conn = DBContext.getConnection()) {
                for (Integer pid : List.of(
                        page1Id != null ? page1Id : -1,
                        page2Id != null ? page2Id : -1
                )) {
                    if (pid > 0) {
                        try (PreparedStatement del = conn.prepareStatement("DELETE FROM leads WHERE client_id = ?")) {
                            del.setInt(1, pid);
                            del.executeUpdate();
                        }
                        try (PreparedStatement del = conn.prepareStatement("DELETE FROM page_traffic WHERE client_id = ?")) {
                            del.setInt(1, pid);
                            del.executeUpdate();
                        }
                        try (PreparedStatement del = conn.prepareStatement("DELETE FROM clients WHERE client_id = ?")) {
                            del.setInt(1, pid);
                            del.executeUpdate();
                        }
                    }
                }
                if (clientUserId != null) {
                    try (PreparedStatement del = conn.prepareStatement("DELETE FROM notification_outbox WHERE payload_json LIKE ?")) {
                        del.setString(1, "%" + clientUsername + "%");
                        del.executeUpdate();
                    }
                    try (PreparedStatement del = conn.prepareStatement("DELETE FROM users WHERE id = ?")) {
                        del.setLong(1, clientUserId);
                        del.executeUpdate();
                    }
                }
            }
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void stockMediaPresetsOpenverseAndBookmarksWorkCleanly() throws Exception {
        AdminSchemaInitializer.initializeSchema();
        StockMediaService mediaService = new StockMediaService();

        Map<String, Object> providersResp = mediaService.getProvidersAndCategories();
        assertEquals(Boolean.TRUE, providersResp.get("ok"));

        String picked = StockMediaService.pickPresetUrl("real-estate", 0);
        assertTrue(picked.startsWith("https://"), "Preset helper should return valid HTTPS URL");

        Map<String, Object> curatedSearch = mediaService.search("curated", "bất động sản", "all", "all", 1, 12);
        List<Map<String, Object>> curatedItems = (List<Map<String, Object>>) curatedSearch.get("items");
        assertTrue(curatedItems.size() >= 3, "Curated Vietnamese search should match real estate presets");

        try {
            Map<String, Object> openverseSearch = mediaService.search("openverse", "bất động sản", "real-estate", "landscape", 1, 5);
            List<Map<String, Object>> ovItems = (List<Map<String, Object>>) openverseSearch.get("items");
            assertNotNull(ovItems);
            assertTrue(ovItems.size() > 0, "Openverse CC0 search should return results when online");
        } catch (Exception networkEx) {
            // Do not fail offline builds on transient external network availability
            System.out.println("Skipping live Openverse network assertion: " + networkEx.getMessage());
        }

        JsonObject bookmarkReq = new JsonObject();
        bookmarkReq.addProperty("title", "Ảnh Test Thư Viện");
        bookmarkReq.addProperty("category", "real-estate");
        bookmarkReq.addProperty("url", "https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?smoke_test=1");
        bookmarkReq.addProperty("source", "curated");
        bookmarkReq.addProperty("license", "Unsplash License");
        bookmarkReq.addProperty("author", "Test Author");
        bookmarkReq.addProperty("orientation", "landscape");

        Map<String, Object> saved = mediaService.saveBookmark(bookmarkReq);
        assertNotNull(saved.get("bookmarkId"));
        int bookmarkId = ((Number) saved.get("bookmarkId")).intValue();

        List<Map<String, Object>> bookmarks = mediaService.listBookmarks("real-estate", "Test");
        assertTrue(bookmarks.stream().anyMatch(b -> Integer.valueOf(bookmarkId).equals(b.get("bookmarkId"))));

        assertTrue(mediaService.deleteBookmark(bookmarkId));
    }

    @Test
    void pricingPackagesCrudWorksEndToEnd() throws Exception {
        PricingPackageService pkgService = new PricingPackageService();
        String suffix = String.valueOf(System.currentTimeMillis());
        Long designId = null;
        Long careId = null;

        try {
            Map<String, List<Map<String, Object>>> grouped = pkgService.listActivePackagesGrouped();
            assertNotNull(grouped);
            assertTrue(grouped.get("design").size() >= 3);
            assertTrue(grouped.get("care").size() >= 3);

            JsonObject designReq = new JsonObject();
            designReq.addProperty("packageType", "DESIGN");
            designReq.addProperty("nameVi", "Test Design " + suffix);
            designReq.addProperty("nameEn", "Test Design EN " + suffix);
            designReq.addProperty("badgeVi", "Thử nghiệm");
            designReq.addProperty("badgeEn", "Testing");
            designReq.addProperty("deliveryTimeVi", "5 ngày");
            designReq.addProperty("deliveryTimeEn", "5 days");
            designReq.addProperty("descriptionVi", "Mô tả gói test");
            designReq.addProperty("descriptionEn", "Test package description");
            designReq.addProperty("priceVnd", 7500000L);
            com.google.gson.JsonArray featsVi = new com.google.gson.JsonArray();
            featsVi.add("Giao diện riêng");
            featsVi.add("Báo cáo tuần");
            designReq.add("featuresVi", featsVi);
            com.google.gson.JsonArray featsEn = new com.google.gson.JsonArray();
            featsEn.add("Custom layout");
            featsEn.add("Weekly report");
            designReq.add("featuresEn", featsEn);
            designReq.addProperty("isFeatured", false);
            designReq.addProperty("isActive", true);
            designReq.addProperty("sortOrder", 99);

            Map<String, Object> createdDesign = pkgService.createPackage(designReq);
            designId = ((Number) createdDesign.get("id")).longValue();
            assertEquals("DESIGN", createdDesign.get("packageType"));
            assertEquals(7500000L, ((Number) createdDesign.get("priceVnd")).longValue());

            JsonObject careReq = new JsonObject();
            careReq.addProperty("packageType", "CARE");
            careReq.addProperty("nameVi", "Test Care " + suffix);
            careReq.addProperty("nameEn", "Test Care EN " + suffix);
            careReq.addProperty("descriptionVi", "Chăm sóc định kỳ test");
            careReq.addProperty("descriptionEn", "Test recurring care");
            careReq.addProperty("priceVnd", 1000000L);
            careReq.add("featuresVi", featsVi);
            careReq.add("featuresEn", featsEn);
            careReq.addProperty("isActive", true);
            careReq.addProperty("sortOrder", 98);

            Map<String, Object> createdCare = pkgService.createPackage(careReq);
            careId = ((Number) createdCare.get("id")).longValue();
            assertEquals("CARE", createdCare.get("packageType"));
            assertEquals(800000L, ((Number) createdCare.get("yearlyPriceVnd")).longValue());

            List<Map<String, Object>> filtered = pkgService.listPackages("CARE", "ACTIVE", suffix);
            assertEquals(1, filtered.size());
            assertEquals(careId, ((Number) filtered.get(0).get("id")).longValue());

            JsonObject updateReq = new JsonObject();
            updateReq.addProperty("packageType", "DESIGN");
            updateReq.addProperty("nameVi", "Test Design Updated " + suffix);
            updateReq.addProperty("nameEn", "Test Design EN Updated " + suffix);
            updateReq.addProperty("priceVnd", 8200000L);
            com.google.gson.JsonArray updatedFeatsVi = new com.google.gson.JsonArray();
            updatedFeatsVi.add("Giao diện nâng cấp");
            updateReq.add("featuresVi", updatedFeatsVi);
            updateReq.add("featuresEn", featsEn);
            updateReq.addProperty("isActive", true);
            updateReq.addProperty("sortOrder", 99);

            Map<String, Object> updatedDesign = pkgService.updatePackage(designId, updateReq);
            assertEquals("Test Design Updated " + suffix, updatedDesign.get("nameVi"));
            assertEquals(8200000L, ((Number) updatedDesign.get("priceVnd")).longValue());

            Map<String, Object> toggled = pkgService.togglePackageStatus(designId);
            assertEquals(Boolean.FALSE, toggled.get("isActive"));

            final Long hiddenId = designId;
            Map<String, List<Map<String, Object>>> afterToggle = pkgService.listActivePackagesGrouped();
            assertTrue(afterToggle.get("design").stream().noneMatch(p -> hiddenId.equals(((Number) p.get("id")).longValue())));
        } finally {
            if (designId != null) {
                pkgService.deletePackage(designId);
            }
            if (careId != null) {
                pkgService.deletePackage(careId);
            }
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void ga4TelemetryFunnelJourneySlaAndRbacIsolationWorkEndToEnd() throws Exception {
        AdminSchemaInitializer.initializeSchema();

        AnalyticsService service = new AnalyticsService();
        String suffix = String.valueOf(System.currentTimeMillis());
        Integer pageAId = null;
        Integer pageBId = null;
        Long spendId = null;

        try {
            JsonObject pA = new JsonObject();
            pA.addProperty("clientName", "GA4 Test Page A " + suffix);
            pA.addProperty("domainUrl", "https://pagea.vn");
            pA.addProperty("status", "ACTIVE");
            Map<String, Object> createdA = service.createClient(pA);
            pageAId = ((Number) createdA.get("clientId")).intValue();
            String apiKeyA = String.valueOf(createdA.get("apiKey"));

            JsonObject pB = new JsonObject();
            pB.addProperty("clientName", "GA4 Test Page B " + suffix);
            pB.addProperty("domainUrl", "https://pageb.vn");
            pB.addProperty("status", "ACTIVE");
            Map<String, Object> createdB = service.createClient(pB);
            pageBId = ((Number) createdB.get("clientId")).intValue();

            // 1. Bot filtering should silently drop crawler requests
            JsonObject botPayload = new JsonObject();
            botPayload.addProperty("apiKey", apiKeyA);
            botPayload.addProperty("eventType", "PAGE_VIEW");
            try (Connection conn = DBContext.getConnection()) {
                TrafficTrackServlet.TrackResult botRes = TrafficTrackServlet.processTrackRequest(
                        conn, botPayload, null, "facebookexternalhit/1.1 (+http://www.facebook.com/externalhit_uatext.php)", "66.220.144.1", null);
                assertTrue(botRes.authorized);
                assertTrue(botRes.botFiltered);
                assertEquals(0, botRes.acceptedEvents);
            }

            // 2. Batch v2 telemetry from Facebook In-App iOS Mobile browser
            String sessionId = "s_test_" + suffix;
            String visitorId = "v_test_" + suffix;
            JsonObject batchPayload = new JsonObject();
            batchPayload.addProperty("apiKey", apiKeyA);
            batchPayload.addProperty("sessionId", sessionId);
            batchPayload.addProperty("visitorId", visitorId);
            batchPayload.addProperty("isReturning", true);
            batchPayload.addProperty("utmSource", "facebook");
            batchPayload.addProperty("utmMedium", "paid_social");
            batchPayload.addProperty("utmCampaign", "tet_2027");
            batchPayload.addProperty("pageUrl", "https://pagea.vn/?utm_source=facebook&utm_campaign=tet_2027");
            batchPayload.addProperty("engagedSeconds", 45);
            batchPayload.addProperty("maxScrollPct", 75);

            com.google.gson.JsonArray events = new com.google.gson.JsonArray();
            JsonObject ev1 = new JsonObject(); ev1.addProperty("type", "PAGE_VIEW");
            JsonObject ev2 = new JsonObject(); ev2.addProperty("type", "SECTION_VIEW"); ev2.addProperty("sectionId", "hero");
            JsonObject ev3 = new JsonObject(); ev3.addProperty("type", "SECTION_VIEW"); ev3.addProperty("sectionId", "pricing");
            JsonObject ev4 = new JsonObject(); ev4.addProperty("type", "SCROLL_DEPTH"); ev4.addProperty("value", 75);
            JsonObject ev5 = new JsonObject(); ev5.addProperty("type", "CTA_CLICK"); ev5.addProperty("sectionId", "pricing"); ev5.addProperty("label", "Đặt lịch ngay");
            JsonObject ev6 = new JsonObject(); ev6.addProperty("type", "FORM_START"); ev6.addProperty("sectionId", "pricing");
            JsonObject ev7 = new JsonObject(); ev7.addProperty("type", "HEARTBEAT"); ev7.addProperty("engagedSeconds", 45);
            events.add(ev1); events.add(ev2); events.add(ev3); events.add(ev4); events.add(ev5); events.add(ev6); events.add(ev7);
            batchPayload.add("events", events);

            String fbInAppUa = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_2 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Mobile/21C62 [FBAN/FBIOS;FBAV/445.0.0]";
            try (Connection conn = DBContext.getConnection()) {
                TrafficTrackServlet.TrackResult batchRes = TrafficTrackServlet.processTrackRequest(
                        conn, batchPayload, null, fbInAppUa, "113.190.55.10", "https://m.facebook.com");
                assertTrue(batchRes.authorized);
                assertEquals(7, batchRes.acceptedEvents);
                assertEquals(sessionId, batchRes.sessionId);
            }

            // 3. Lead linked to session + Lead on Page B for RBAC isolation testing
            long leadAId = 0;
            long leadBId = 0;
            try (Connection conn = DBContext.getConnection()) {
                try (PreparedStatement ps = conn.prepareStatement("""
                        INSERT INTO leads (client_id, full_name, phone, note, utm_source, utm_medium, utm_campaign, page_url, session_id, visitor_id, journey_json)
                        VALUES (?, 'Trần Mai Phương', '0968293081', 'Đặt may Xuân Đan', 'facebook', 'paid_social', 'tet_2027', 'https://pagea.vn', ?, ?, ?)
                        """, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, pageAId);
                    ps.setString(2, sessionId);
                    ps.setString(3, visitorId);
                    ps.setString(4, "{\"visitCount\":2,\"engagedSeconds\":45,\"maxScrollPct\":75,\"sectionsViewed\":[\"hero\",\"pricing\"]}");
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        assertTrue(keys.next());
                        leadAId = keys.getLong(1);
                    }
                }
                LeadCaptureServlet.markSessionHasLead(conn, pageAId, sessionId);

                try (PreparedStatement psB = conn.prepareStatement("""
                        INSERT INTO leads (client_id, full_name, phone, status)
                        VALUES (?, 'Khách Page B', '0912345678', 'NEW')
                        """, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                    psB.setInt(1, pageBId);
                    psB.executeUpdate();
                    try (ResultSet keys = psB.getGeneratedKeys()) {
                        assertTrue(keys.next());
                        leadBId = keys.getLong(1);
                    }
                }
            }

            // 4. Update Lead A with CONVERTED + deal value under Page A CLIENT scope
            List<Integer> clientAScope = List.of(pageAId);
            assertTrue(service.updateLead(leadAId, "CONVERTED", "Đã cọc 50%", true, true, true, 4_500_000L, clientAScope));

            // 5. Ad Spend CRUD under Page A scope
            JsonObject spendReq = new JsonObject();
            spendReq.addProperty("clientId", pageAId);
            spendReq.addProperty("spendDate", LocalDate.now(AnalyticsService.VN_ZONE).toString());
            spendReq.addProperty("utmSource", "facebook");
            spendReq.addProperty("utmCampaign", "tet_2027");
            spendReq.addProperty("amountVnd", 1_500_000L);
            Map<String, Object> createdSpend = service.createAdSpend(spendReq, clientAScope);
            spendId = ((Number) createdSpend.get("id")).longValue();

            // 6. Strict RBAC isolation assertions for CLIENT scoped to pageAId trying to touch pageBId
            final long forbiddenLeadB = leadBId;
            final int forbiddenPageB = pageBId;
            assertThrows(AccessDeniedException.class,
                    () -> AnalyticsService.resolveEffectiveScope("CLIENT", clientAScope, forbiddenPageB));
            assertThrows(AccessDeniedException.class,
                    () -> service.updateLead(forbiddenLeadB, "CONTACTED", null, true, false, false, null, clientAScope));
            JsonObject crossSpendReq = new JsonObject();
            crossSpendReq.addProperty("clientId", forbiddenPageB);
            crossSpendReq.addProperty("amountVnd", 500_000L);
            assertThrows(AccessDeniedException.class,
                    () -> service.createAdSpend(crossSpendReq, clientAScope));
            final long ownedSpendId = spendId;
            assertThrows(AccessDeniedException.class,
                    () -> service.deleteAdSpend(ownedSpendId, List.of(forbiddenPageB)));

            // 7. Verify Overview GA4 metrics, Funnels, CTA Leaderboard, Browser breakdown, ROAS & Realtime
            LocalDate today = LocalDate.now(AnalyticsService.VN_ZONE);
            Map<String, Object> overview = service.getOverview(clientAScope, today.minusDays(6), today, false, "ALL");
            Map<String, Object> kpis = (Map<String, Object>) overview.get("kpis");
            assertEquals(1L, ((Number) kpis.get("sessions")).longValue());
            assertEquals(100.0, ((Number) kpis.get("engagedRate")).doubleValue());
            assertEquals(75.0, ((Number) kpis.get("avgMaxScrollPct")).doubleValue());
            assertEquals(4_500_000L, ((Number) kpis.get("totalRevenueVnd")).longValue());
            assertEquals(1_500_000L, ((Number) kpis.get("totalAdSpendVnd")).longValue());
            assertEquals(3.0, ((Number) kpis.get("roas")).doubleValue());
            assertEquals(1_500_000L, ((Number) kpis.get("cplVnd")).longValue());

            List<Map<String, Object>> sections = (List<Map<String, Object>>) overview.get("sectionFunnel");
            assertTrue(sections.stream().anyMatch(s -> "pricing".equals(s.get("sectionId"))));

            List<Map<String, Object>> ctaBoard = (List<Map<String, Object>>) overview.get("ctaLeaderboard");
            assertTrue(ctaBoard.stream().anyMatch(c -> "Đặt lịch ngay".equals(c.get("label"))));

            Map<String, Object> tech = (Map<String, Object>) overview.get("techBreakdown");
            List<Map<String, Object>> browsers = (List<Map<String, Object>>) tech.get("browsers");
            assertTrue(browsers.stream().anyMatch(b -> "Facebook In-App".equals(b.get("name"))));

            List<Map<String, Object>> heatmap = (List<Map<String, Object>>) overview.get("hourlyHeatmap");
            assertEquals(24, heatmap.size());

            Map<String, Object> rtA = service.getRealtimeSnapshot(clientAScope);
            assertEquals(1L, ((Number) rtA.get("activeVisitors5m")).longValue());
            Map<String, Object> rtB = service.getRealtimeSnapshot(List.of(pageBId));
            assertEquals(0L, ((Number) rtB.get("activeVisitors5m")).longValue());

            // 8. Verify SSE RealtimeEventBus RBAC scoping + Legacy session backfill
            assertTrue(RealtimeEventBus.isAuthorizedForClient(false, java.util.Set.of(pageAId), null, pageAId));
            assertTrue(!RealtimeEventBus.isAuthorizedForClient(false, java.util.Set.of(pageAId), null, pageBId));
            assertTrue(!RealtimeEventBus.isAuthorizedForClient(true, java.util.Set.of(), pageAId, pageBId));
            assertTrue(RealtimeEventBus.isAuthorizedForClient(true, java.util.Set.of(), null, pageBId));

            try (Connection conn = DBContext.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM page_traffic WHERE session_id IS NULL");
                 ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(0L, rs.getLong(1), "All legacy page_traffic rows should be backfilled with session_id");
            }

            assertTrue(service.deleteAdSpend(spendId, clientAScope));
            spendId = null;
        } finally {
            try (Connection conn = DBContext.getConnection()) {
                for (Integer pid : List.of(pageAId != null ? pageAId : -1, pageBId != null ? pageBId : -1)) {
                    if (pid > 0) {
                        for (String tbl : List.of("campaign_ad_spend", "leads", "page_sessions", "page_traffic")) {
                            try (PreparedStatement del = conn.prepareStatement("DELETE FROM " + tbl + " WHERE client_id = ?")) {
                                del.setInt(1, pid);
                                del.executeUpdate();
                            }
                        }
                        try (PreparedStatement del = conn.prepareStatement("DELETE FROM clients WHERE client_id = ?")) {
                            del.setInt(1, pid);
                            del.executeUpdate();
                        }
                    }
                }
            }
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void pageTypeOptimizationWorksForLeadGenSalesAndClickThrough() throws Exception {
        AdminSchemaInitializer.initializeSchema();
        AnalyticsService service = new AnalyticsService();
        String suffix = String.valueOf(System.currentTimeMillis());
        Integer leadPageId = null;
        Integer salesPageId = null;
        Integer clickPageId = null;

        try {
            // 1. Create 3 distinct landing page types
            JsonObject leadReq = new JsonObject();
            leadReq.addProperty("clientName", "LeadGen Page " + suffix);
            leadReq.addProperty("pageType", "LEAD_GEN");
            leadReq.addProperty("status", "ACTIVE");
            Map<String, Object> leadPage = service.createClient(leadReq);
            leadPageId = ((Number) leadPage.get("clientId")).intValue();
            assertEquals("LEAD_GEN", leadPage.get("pageType"));

            JsonObject salesReq = new JsonObject();
            salesReq.addProperty("clientName", "Sales Page " + suffix);
            salesReq.addProperty("pageType", "SALES");
            salesReq.addProperty("status", "ACTIVE");
            Map<String, Object> salesPage = service.createClient(salesReq);
            salesPageId = ((Number) salesPage.get("clientId")).intValue();
            String salesKey = String.valueOf(salesPage.get("apiKey"));
            assertEquals("SALES", salesPage.get("pageType"));

            JsonObject clickReq = new JsonObject();
            clickReq.addProperty("clientName", "ClickThrough Page " + suffix);
            clickReq.addProperty("pageType", "CLICK_THROUGH");
            clickReq.addProperty("status", "ACTIVE");
            Map<String, Object> clickPage = service.createClient(clickReq);
            clickPageId = ((Number) clickPage.get("clientId")).intValue();
            String clickKey = String.valueOf(clickPage.get("apiKey"));
            assertEquals("CLICK_THROUGH", clickPage.get("pageType"));

            // Filter listClients by pageType
            LocalDate today = LocalDate.now(AnalyticsService.VN_ZONE);
            List<Map<String, Object>> onlyClick = service.listClients(
                    today.minusDays(1), today, null, suffix, "ACTIVE", "CLICK_THROUGH");
            assertEquals(1, onlyClick.size());
            assertEquals(clickPageId, onlyClick.get(0).get("clientId"));

            // 2. CLICK_THROUGH flow: PAGE_VIEW + SCROLL_DEPTH + 2 OUTBOUND_CLICK + Ad Spend
            String ctSession = "s_ct_" + suffix;
            JsonObject ctBatch = new JsonObject();
            ctBatch.addProperty("apiKey", clickKey);
            ctBatch.addProperty("sessionId", ctSession);
            ctBatch.addProperty("visitorId", "v_ct_" + suffix);
            ctBatch.addProperty("utmSource", "tiktok");
            ctBatch.addProperty("utmCampaign", "shopee_mega");
            ctBatch.addProperty("engagedSeconds", 28);
            ctBatch.addProperty("maxScrollPct", 75);
            com.google.gson.JsonArray ctEvents = new com.google.gson.JsonArray();
            JsonObject ce1 = new JsonObject(); ce1.addProperty("type", "PAGE_VIEW");
            JsonObject ce2 = new JsonObject(); ce2.addProperty("type", "SCROLL_DEPTH"); ce2.addProperty("value", 75);
            JsonObject ce3 = new JsonObject(); ce3.addProperty("type", "OUTBOUND_CLICK"); ce3.addProperty("sectionId", "hero"); ce3.addProperty("label", "Mua trên Shopee");
            JsonObject ce4 = new JsonObject(); ce4.addProperty("type", "OUTBOUND_CLICK"); ce4.addProperty("sectionId", "footer"); ce4.addProperty("label", "Chat Zalo");
            ctEvents.add(ce1); ctEvents.add(ce2); ctEvents.add(ce3); ctEvents.add(ce4);
            ctBatch.add("events", ctEvents);

            try (Connection conn = DBContext.getConnection()) {
                TrafficTrackServlet.TrackResult res = TrafficTrackServlet.processTrackRequest(
                        conn, ctBatch, null, "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) Mobile", "113.190.22.10", null);
                assertTrue(res.authorized);
                assertEquals(4, res.acceptedEvents);
            }

            JsonObject ctSpend = new JsonObject();
            ctSpend.addProperty("clientId", clickPageId);
            ctSpend.addProperty("spendDate", today.toString());
            ctSpend.addProperty("utmSource", "tiktok");
            ctSpend.addProperty("utmCampaign", "shopee_mega");
            ctSpend.addProperty("amountVnd", 200_000L);
            service.createAdSpend(ctSpend, List.of(clickPageId));

            Map<String, Object> ctOverview = service.getOverview(List.of(clickPageId), today.minusDays(2), today, false, "ALL");
            assertEquals("CLICK_THROUGH", ctOverview.get("activePageType"));
            Map<String, Object> ctKpis = (Map<String, Object>) ctOverview.get("kpis");
            assertEquals(2L, ((Number) ctKpis.get("outboundClicks")).longValue());
            assertEquals(1L, ((Number) ctKpis.get("outboundSessions")).longValue());
            assertEquals(100.0, ((Number) ctKpis.get("outboundCtr")).doubleValue());
            assertEquals(100_000L, ((Number) ctKpis.get("costPerOutboundClickVnd")).longValue());
            List<Map<String, Object>> ctFunnel = (List<Map<String, Object>>) ctOverview.get("conversionFunnel");
            assertEquals(3, ctFunnel.size());
            List<Map<String, Object>> ctCta = (List<Map<String, Object>>) ctOverview.get("ctaLeaderboard");
            assertTrue(ctCta.stream().anyMatch(r -> "OUTBOUND_CLICK".equals(r.get("eventType")) && "Mua trên Shopee".equals(r.get("label"))));
            List<Map<String, Object>> ctDaily = (List<Map<String, Object>>) ctOverview.get("dailySeries");
            assertTrue(ctDaily.stream().anyMatch(d -> ((Number) d.get("outboundClicks")).longValue() == 2L));
            List<Map<String, Object>> ctCampaigns = (List<Map<String, Object>>) ctOverview.get("campaignBreakdown");
            assertTrue(ctCampaigns.stream().anyMatch(c -> ((Number) c.get("cpocVnd")).longValue() == 100_000L));

            // 3. SALES flow: direct order + legacy plain lead (dispatchAlerts = false to avoid spamming Telegram/Zalo)
            JsonObject orderPayload = new JsonObject();
            orderPayload.addProperty("fullName", "Lê Hoàng Nam");
            orderPayload.addProperty("phone", "0988111222");
            orderPayload.addProperty("productName", "Serum Phục Hồi B5");
            orderPayload.addProperty("quantity", 2);
            orderPayload.addProperty("orderAmountVnd", 900_000L);
            orderPayload.addProperty("shippingAddress", "12 Nguyễn Trãi, Hà Nội");
            orderPayload.addProperty("utm_source", "facebook");

            JsonObject plainLeadPayload = new JsonObject();
            plainLeadPayload.addProperty("fullName", "Phạm Thu Hà");
            plainLeadPayload.addProperty("phone", "0977333444");
            plainLeadPayload.addProperty("note", "Tư vấn da dầu");

            long orderLeadId;
            try (Connection conn = DBContext.getConnection()) {
                LeadCaptureServlet.LeadResult orderRes = LeadCaptureServlet.processLeadRequest(
                        conn, salesKey, orderPayload.toString(), "113.190.22.11", false);
                assertTrue(orderRes.success);
                assertNotNull(orderRes.leadId);
                orderLeadId = orderRes.leadId;

                LeadCaptureServlet.LeadResult plainRes = LeadCaptureServlet.processLeadRequest(
                        conn, salesKey, plainLeadPayload.toString(), "113.190.22.12", false);
                assertTrue(plainRes.success);
            }

            assertTrue(service.updateLead(orderLeadId, "CONVERTED", "Đã giao COD", true, true, false, null, List.of(salesPageId)));

            LeadFilter salesLeadFilter = new LeadFilter();
            salesLeadFilter.scopedPageIds = List.of(salesPageId);
            salesLeadFilter.allTime = true;
            salesLeadFilter.keyword = "Serum";
            Map<String, Object> salesLeads = service.searchLeads(salesLeadFilter, true);
            assertEquals(1L, ((Number) salesLeads.get("total")).longValue());
            Map<String, Object> savedOrder = ((List<Map<String, Object>>) salesLeads.get("leads")).get(0);
            assertEquals("SALES", savedOrder.get("pageType"));
            assertEquals("Serum Phục Hồi B5", savedOrder.get("productName"));
            assertEquals(2, ((Number) savedOrder.get("quantity")).intValue());
            assertEquals(900_000L, ((Number) savedOrder.get("dealValueVnd")).longValue());

            Map<String, Object> salesOverview = service.getOverview(List.of(salesPageId), today.minusDays(2), today, false, "ALL");
            assertEquals("SALES", salesOverview.get("activePageType"));
            Map<String, Object> salesKpis = (Map<String, Object>) salesOverview.get("kpis");
            assertEquals(900_000L, ((Number) salesKpis.get("totalRevenueVnd")).longValue());
            assertEquals(900_000L, ((Number) salesKpis.get("aovVnd")).longValue());
            List<Map<String, Object>> salesFunnel = (List<Map<String, Object>>) salesOverview.get("conversionFunnel");
            assertEquals(5, salesFunnel.size());

            // 4. Combined scope with different pageTypes -> MIXED
            Map<String, Object> mixedOverview = service.getOverview(
                    List.of(leadPageId, salesPageId, clickPageId), today.minusDays(2), today, false, "ALL");
            assertEquals("MIXED", mixedOverview.get("activePageType"));
        } finally {
            try (Connection conn = DBContext.getConnection()) {
                for (Integer pid : List.of(
                        leadPageId != null ? leadPageId : -1,
                        salesPageId != null ? salesPageId : -1,
                        clickPageId != null ? clickPageId : -1
                )) {
                    if (pid > 0) {
                        for (String tbl : List.of("campaign_ad_spend", "leads", "page_sessions", "page_traffic")) {
                            try (PreparedStatement del = conn.prepareStatement("DELETE FROM " + tbl + " WHERE client_id = ?")) {
                                del.setInt(1, pid);
                                del.executeUpdate();
                            }
                        }
                        try (PreparedStatement del = conn.prepareStatement("DELETE FROM clients WHERE client_id = ?")) {
                            del.setInt(1, pid);
                            del.executeUpdate();
                        }
                    }
                }
            }
        }
    }

    @Test
    void notificationOutboxRetriesBackoffHandlesDeadAndManualRetry() throws Exception {
        AdminSchemaInitializer.initializeSchema();
        NotificationOutboxService outbox = NotificationOutboxService.getInstance();
        String suffix = String.valueOf(System.currentTimeMillis());
        String dedupePrefix = "smoke_outbox_" + suffix + "_";
        Long retryJobId = null;
        Long permJobId = null;
        Long expiredOtpJobId = null;
        Long staleJobId = null;

        try (Connection conn = DBContext.getConnection()) {
            // Isolate test from any pre-existing PENDING rows
            String tag = "outbox-smoke-" + suffix;

            // 1. Enqueue retryable job & dedupe check
            retryJobId = NotificationOutboxService.enqueueEmail(
                    conn, NotificationOutboxService.EVENT_GENERIC_EMAIL,
                    tag + "@retry.local", "Retry test", "<p>Hello</p>", 3, null, dedupePrefix + "retry");
            assertNotNull(retryJobId);
            Long duplicateId = NotificationOutboxService.enqueueEmail(
                    conn, NotificationOutboxService.EVENT_GENERIC_EMAIL,
                    tag + "@retry.local", "Retry test", "<p>Hello</p>", 3, null, dedupePrefix + "retry");
            assertNull(duplicateId, "Duplicate dedupe_key should be ignored");

            final Long rId = retryJobId;
            outbox.processBatchOnce(job -> job.id == rId
                    ? DeliveryOutcome.retryable(503, "Temporary outage")
                    : DeliveryOutcome.sent(), 50);

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT status, attempt_count, next_attempt_at > NOW() AS is_future, last_error FROM notification_outbox WHERE id = ?")) {
                ps.setLong(1, retryJobId);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("PENDING", rs.getString("status"));
                    assertEquals(1, rs.getInt("attempt_count"));
                    assertTrue(rs.getBoolean("is_future"), "Retry should schedule next_attempt_at in the future");
                    assertTrue(rs.getString("last_error").contains("503"));
                }
            }

            // Force due now and succeed
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE notification_outbox SET next_attempt_at = TIMESTAMPADD(SECOND, -5, NOW()) WHERE id = ?")) {
                upd.setLong(1, retryJobId);
                upd.executeUpdate();
            }
            outbox.processBatchOnce(job -> DeliveryOutcome.sent(), 50);
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT status, sent_at FROM notification_outbox WHERE id = ?")) {
                ps.setLong(1, retryJobId);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("SENT", rs.getString("status"));
                    assertNotNull(rs.getTimestamp("sent_at"));
                }
            }

            // 2. Permanent failure -> DEAD immediately, then manual retry -> SENT
            permJobId = NotificationOutboxService.enqueueEmail(
                    conn, NotificationOutboxService.EVENT_GENERIC_EMAIL,
                    tag + "@perm.local", "Perm test", "<p>Hi</p>", 5, null, dedupePrefix + "perm");
            assertNotNull(permJobId);
            final Long pId = permJobId;
            outbox.processBatchOnce(job -> job.id == pId
                    ? DeliveryOutcome.permanent(400, "Bad recipient")
                    : DeliveryOutcome.sent(), 50);
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT status, attempt_count FROM notification_outbox WHERE id = ?")) {
                ps.setLong(1, permJobId);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("DEAD", rs.getString("status"));
                    assertEquals(1, rs.getInt("attempt_count"));
                }
            }
            assertTrue(outbox.retryJob(permJobId));
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT status, attempt_count FROM notification_outbox WHERE id = ?")) {
                ps.setLong(1, permJobId);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("PENDING", rs.getString("status"));
                    assertEquals(0, rs.getInt("attempt_count"));
                }
            }
            outbox.processBatchOnce(job -> DeliveryOutcome.sent(), 50);
            try (PreparedStatement ps = conn.prepareStatement("SELECT status FROM notification_outbox WHERE id = ?")) {
                ps.setLong(1, permJobId);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("SENT", rs.getString("status"));
                }
            }

            // 3. Expired OTP -> DEAD without invoking dispatcher
            expiredOtpJobId = NotificationOutboxService.enqueue(
                    conn, NotificationOutboxService.CHANNEL_EMAIL, NotificationOutboxService.EVENT_AUTH_OTP,
                    null, null, dedupePrefix + "expired",
                    "{\"toEmail\":\"" + tag + "@otp.local\",\"subject\":\"OTP\",\"htmlBody\":\"<p>000000</p>\"}",
                    3, java.sql.Timestamp.from(java.time.Instant.now().minusSeconds(60)));
            assertNotNull(expiredOtpJobId);
            final Long eId = expiredOtpJobId;
            boolean[] calledForExpired = {false};
            outbox.processBatchOnce(job -> {
                if (job.id == eId) {
                    calledForExpired[0] = true;
                }
                return DeliveryOutcome.sent();
            }, 50);
            assertEquals(false, calledForExpired[0], "Dispatcher must not be invoked for expired OTP");
            try (PreparedStatement ps = conn.prepareStatement("SELECT status, last_error FROM notification_outbox WHERE id = ?")) {
                ps.setLong(1, expiredOtpJobId);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("DEAD", rs.getString("status"));
                    assertTrue(rs.getString("last_error").contains("Expired"));
                }
            }

            // 4. Stale PROCESSING lock recovery
            staleJobId = NotificationOutboxService.enqueueEmail(
                    conn, NotificationOutboxService.EVENT_GENERIC_EMAIL,
                    tag + "@stale.local", "Stale test", "<p>Hi</p>", 3, null, dedupePrefix + "stale");
            assertNotNull(staleJobId);
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE notification_outbox SET status = 'PROCESSING', locked_by = 'crashed-node', locked_at = TIMESTAMPADD(SECOND, -180, NOW()) WHERE id = ?")) {
                upd.setLong(1, staleJobId);
                upd.executeUpdate();
            }
            outbox.processBatchOnce(job -> DeliveryOutcome.sent(), 50);
            try (PreparedStatement ps = conn.prepareStatement("SELECT status FROM notification_outbox WHERE id = ?")) {
                ps.setLong(1, staleJobId);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("SENT", rs.getString("status"));
                }
            }

            // Verify snapshot query returns counts cleanly
            Map<String, Object> snap = outbox.getOutboxSnapshot("ALL", "EMAIL", 10);
            assertEquals(Boolean.TRUE, snap.get("ok"));
            assertNotNull(snap.get("counts"));
        } finally {
            try (Connection conn = DBContext.getConnection()) {
                for (Long id : List.of(
                        retryJobId != null ? retryJobId : -1L,
                        permJobId != null ? permJobId : -1L,
                        expiredOtpJobId != null ? expiredOtpJobId : -1L,
                        staleJobId != null ? staleJobId : -1L
                )) {
                    if (id > 0) {
                        try (PreparedStatement del = conn.prepareStatement("DELETE FROM notification_outbox WHERE id = ?")) {
                            del.setLong(1, id);
                            del.executeUpdate();
                        }
                    }
                }
            }
        }
    }

    @Test
    void databaseOptimizationsAndTrafficRollupWork() throws Exception {
        AdminSchemaInitializer.initializeSchema();

        try (Connection conn = DBContext.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'leads' AND INDEX_NAME = 'IX_Leads_Client_Created'");
                 ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(0, rs.getInt(1), "Redundant index IX_Leads_Client_Created should be dropped");
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'leads' AND INDEX_NAME = 'idx_leads_client_created_status'");
                 ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertTrue(rs.getInt(1) > 0, "idx_leads_client_created_status should exist");
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND INDEX_NAME = 'idx_users_email'");
                 ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertTrue(rs.getInt(1) > 0, "idx_users_email should exist");
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT NON_UNIQUE FROM INFORMATION_SCHEMA.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'campaign_ad_spend' AND INDEX_NAME = 'uk_cas_client_date_utm' LIMIT 1");
                 ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "uk_cas_client_date_utm should exist on campaign_ad_spend");
                assertEquals(0, rs.getInt("NON_UNIQUE"), "uk_cas_client_date_utm must be UNIQUE");
            }
        }

        AnalyticsService analytics = new AnalyticsService();
        String tag = "dbopt_" + System.currentTimeMillis();
        JsonObject clientPayload = new JsonObject();
        clientPayload.addProperty("clientName", "DB Opt Smoke " + tag);
        clientPayload.addProperty("domainUrl", "https://" + tag + ".example.com");
        Map<String, Object> createdClient = analytics.createClient(clientPayload);
        int clientId = ((Number) createdClient.get("clientId")).intValue();

        try {
            // 1. Ad spend upsert deduplication
            LocalDate today = LocalDate.now(AnalyticsService.VN_ZONE);
            JsonObject spend1 = new JsonObject();
            spend1.addProperty("clientId", clientId);
            spend1.addProperty("spendDate", today.toString());
            spend1.addProperty("utmSource", "facebook");
            spend1.addProperty("utmCampaign", "smoke_" + tag);
            spend1.addProperty("amountVnd", 150000L);
            Map<String, Object> res1 = analytics.createAdSpend(spend1, null);
            long id1 = ((Number) res1.get("id")).longValue();

            JsonObject spend2 = spend1.deepCopy();
            spend2.addProperty("amountVnd", 250000L);
            Map<String, Object> res2 = analytics.createAdSpend(spend2, null);
            long id2 = ((Number) res2.get("id")).longValue();

            assertEquals(id1, id2, "Duplicate ad spend upsert should reuse the same row id");
            try (Connection conn = DBContext.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT COUNT(*), MAX(amount_vnd) FROM campaign_ad_spend WHERE client_id = ?")) {
                ps.setInt(1, clientId);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals(1, rs.getInt(1));
                    assertEquals(250000L, rs.getLong(2));
                }
            }

            // 2. Client status <-> is_active sync when only isActive is sent
            JsonObject deactivate = new JsonObject();
            deactivate.addProperty("isActive", false);
            analytics.updateClient(clientId, deactivate);
            try (Connection conn = DBContext.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT status, is_active FROM clients WHERE client_id = ?")) {
                ps.setInt(1, clientId);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("PAUSED", rs.getString("status"));
                    assertEquals(0, rs.getInt("is_active"));
                }
            }

            // 3. Traffic rollup + 90-day retention pruning
            try (Connection conn = DBContext.getConnection();
                 PreparedStatement ins = conn.prepareStatement(
                         "INSERT INTO page_traffic (client_id, visitor_hash, event_type, device_type, created_at) VALUES (?, ?, ?, ?, ?)")) {
                ins.setInt(1, clientId);
                ins.setString(2, "old_visitor_" + tag);
                ins.setString(3, "PAGE_VIEW");
                ins.setString(4, "MOBILE");
                ins.setTimestamp(5, java.sql.Timestamp.from(java.time.Instant.now().minusSeconds(100L * 86400L)));
                ins.executeUpdate();

                ins.setInt(1, clientId);
                ins.setString(2, "new_visitor_" + tag);
                ins.setString(3, "CTA_CLICK");
                ins.setString(4, "DESKTOP");
                ins.setTimestamp(5, java.sql.Timestamp.from(java.time.Instant.now()));
                ins.executeUpdate();
            }

            TrafficRollupService.getInstance().rollupAndPrune(90);

            try (Connection conn = DBContext.getConnection()) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT COUNT(*), SUM(page_views), SUM(cta_clicks), SUM(total_events) FROM daily_traffic_stats WHERE client_id = ?")) {
                    ps.setInt(1, clientId);
                    try (ResultSet rs = ps.executeQuery()) {
                        assertTrue(rs.next());
                        assertEquals(2, rs.getInt(1), "Both old and new dates should be rolled up");
                        assertEquals(1, rs.getInt(2));
                        assertEquals(1, rs.getInt(3));
                        assertEquals(2, rs.getInt(4));
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT COUNT(*), MAX(event_type) FROM page_traffic WHERE client_id = ?")) {
                    ps.setInt(1, clientId);
                    try (ResultSet rs = ps.executeQuery()) {
                        assertTrue(rs.next());
                        assertEquals(1, rs.getInt(1), "100-day-old raw row should be pruned while today's row remains");
                        assertEquals("CTA_CLICK", rs.getString(2));
                    }
                }
            }
        } finally {
            try (Connection conn = DBContext.getConnection();
                 PreparedStatement del = conn.prepareStatement("DELETE FROM clients WHERE client_id = ?")) {
                del.setInt(1, clientId);
                del.executeUpdate();
            }
        }
    }
}
