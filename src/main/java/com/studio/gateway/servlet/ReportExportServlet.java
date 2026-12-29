package com.studio.gateway.servlet;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;
import com.studio.gateway.service.AnalyticsService;
import com.studio.gateway.service.AnalyticsService.AccessDeniedException;
import com.studio.gateway.service.AnalyticsService.LeadFilter;
import com.studio.gateway.service.AnalyticsService.TrafficFilter;
import com.studio.gateway.service.StudioFinanceService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Exports filtered landingstudio. Leads or Traffic reports to Excel (.xlsx) or PDF (.pdf)
 * with strict RBAC tenant scoping, Vietnamese UTF-8 TrueType embedding, and active filter metadata.
 */
@WebServlet(name = "ReportExportServlet", urlPatterns = {"/api/v1/admin/export", "/api/admin/export"})
public class ReportExportServlet extends HttpServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReportExportServlet.class);
    private static final DateTimeFormatter FILE_STAMP_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmm");
    private static final DateTimeFormatter PRINT_TIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATE_VN_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final Color BRAND_BLUE = new Color(12, 102, 228);
    private static final Color BRAND_INK = new Color(23, 43, 77);
    private static final Color BORDER_GRAY = new Color(223, 225, 230);
    private static final Color ZEBRA_BG = new Color(248, 249, 250);
    private static final Color MUTED_TEXT = new Color(94, 108, 132);
    private static final Color POSITIVE_GREEN = new Color(16, 126, 62);

    private final AnalyticsService analyticsService = new AnalyticsService();
    private final StudioFinanceService financeService = new StudioFinanceService();

    public static final class ExportMeta {
        public String pageDisplayName;
        public String exporterDisplay;
        public String exportedAtDisplay;
        public String filterSummary;

        public ExportMeta(String pageDisplayName, String exporterDisplay, String exportedAtDisplay, String filterSummary) {
            this.pageDisplayName = pageDisplayName;
            this.exporterDisplay = exporterDisplay;
            this.exportedAtDisplay = exportedAtDisplay;
            this.filterSummary = filterSummary;
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("authUserId") == null) {
            writeJsonError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Chưa đăng nhập.");
            return;
        }

        String role = String.valueOf(session.getAttribute("authRole"));
        List<Integer> allowedPageIds = AdminApiServlet.extractAllowedPageIds(session);
        String exporterName = buildExporterDisplay(session);

        String typeRaw = req.getParameter("type");
        String exportType = (typeRaw == null || typeRaw.isBlank()) ? "leads" : typeRaw.trim().toLowerCase(Locale.ROOT);
        if (!"leads".equals(exportType) && !"traffic".equals(exportType)
                && !"overview".equals(exportType) && !"cashflow".equals(exportType)) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Loại báo cáo không hợp lệ. Dùng leads, traffic, overview hoặc cashflow.");
            return;
        }

        String formatRaw = req.getParameter("format");
        String format = (formatRaw == null || formatRaw.isBlank()) ? "xlsx" : formatRaw.trim().toLowerCase(Locale.ROOT);
        if (!"xlsx".equals(format) && !"pdf".equals(format)) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Định dạng xuất không hợp lệ. Dùng xlsx hoặc pdf.");
            return;
        }

        LocalDateTime now = LocalDateTime.now(AnalyticsService.VN_ZONE);
        String stamp = FILE_STAMP_FMT.format(now);
        String exportedAtStr = PRINT_TIME_FMT.format(now);

        try {
            if ("cashflow".equals(exportType)) {
                if (!"ADMIN".equalsIgnoreCase(role)) {
                    writeJsonError(resp, HttpServletResponse.SC_FORBIDDEN,
                            "Chỉ Quản trị viên mới có quyền xuất báo cáo tài chính.");
                    return;
                }
                if (!"xlsx".equals(format)) {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Báo cáo dòng tiền hiện chỉ hỗ trợ định dạng Excel (.xlsx).");
                    return;
                }
                LocalDate today = now.toLocalDate();
                boolean allTime = "true".equalsIgnoreCase(req.getParameter("allTime"))
                        || "ALL".equalsIgnoreCase(req.getParameter("preset"));
                LocalDate toDate = AnalyticsService.parseDateOrDefault(req.getParameter("toDate"), today);
                LocalDate fromDate = AnalyticsService.parseDateOrDefault(req.getParameter("fromDate"), toDate.withDayOfMonth(1));

                Map<String, Object> summary = financeService.getCashflowSummary(fromDate, toDate, allTime);
                Map<String, Object> entriesRes = financeService.listCashflowEntries(
                        fromDate, toDate, allTime, "ALL", "ALL", "ALL", null, null, 1, 5000);
                Map<String, Object> projectsRes = financeService.listProjects("ALL", "ALL", null);

                List<Map<String, Object>> entries = asList(entriesRes.get("items"));
                List<Map<String, Object>> projects = asList(projectsRes.get("projects"));
                String periodSummary = allTime
                        ? "Kỳ thống kê: Toàn thời gian"
                        : ("Kỳ thống kê: " + DATE_VN_FMT.format(fromDate) + " đến " + DATE_VN_FMT.format(toDate));
                ExportMeta meta = new ExportMeta("Landing Studio", exporterName, exportedAtStr, periodSummary);
                String fileName = buildExportFileName("LandingStudio", "ThuChi_DuAn", stamp, "xlsx");
                applyExportHeaders(resp, "xlsx", fileName);
                writeCashflowExcel(resp.getOutputStream(), meta, summary, entries, projects);
                return;
            }

            if ("leads".equals(exportType)) {
                LeadFilter filter = AdminApiServlet.buildLeadFilterFromRequest(req, role, allowedPageIds);
                Map<String, Object> result = analyticsService.searchLeads(filter, false);
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> leads = (List<Map<String, Object>>) result.get("leads");

                String pageLabel = resolvePageDisplayLabel(filter.scopedPageIds);
                String filterSummary = buildLeadFilterSummary(filter);
                ExportMeta meta = new ExportMeta(pageLabel, exporterName, exportedAtStr, filterSummary);

                String fileName = buildExportFileName(pageLabel, "Leads", stamp, format);
                applyExportHeaders(resp, format, fileName);

                if ("xlsx".equals(format)) {
                    writeLeadsExcel(resp.getOutputStream(), meta, leads);
                } else {
                    writeLeadsPdf(resp.getOutputStream(), meta, leads);
                }
            } else if ("overview".equals(exportType)) {
                LeadFilter leadFilter = AdminApiServlet.buildLeadFilterFromRequest(req, role, allowedPageIds);
                Map<String, Object> overview = analyticsService.getOverview(
                        leadFilter.scopedPageIds,
                        leadFilter.fromDate,
                        leadFilter.toDate,
                        leadFilter.allTime,
                        leadFilter.utmSource
                );
                Map<String, Object> leadRes = analyticsService.searchLeads(leadFilter, false);
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> leads = (List<Map<String, Object>>) leadRes.get("leads");
                String pageLabel = resolvePageDisplayLabel(leadFilter.scopedPageIds);
                String fileName = buildExportFileName(pageLabel, "TongHop", stamp, format);
                applyExportHeaders(resp, format, fileName);
                if ("xlsx".equals(format)) {
                    writeExcelReport(resp.getOutputStream(), overview, leads);
                } else {
                    writePdfReport(resp.getOutputStream(), overview);
                }
            } else {
                TrafficFilter filter = AdminApiServlet.buildTrafficFilterFromRequest(req, role, allowedPageIds);
                Map<String, Object> result = analyticsService.searchTraffic(filter, false);
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> traffic = (List<Map<String, Object>>) result.get("traffic");
                @SuppressWarnings("unchecked")
                Map<String, Object> kpis = (Map<String, Object>) result.get("kpis");

                String pageLabel = resolvePageDisplayLabel(filter.scopedPageIds);
                String filterSummary = buildTrafficFilterSummary(filter);
                ExportMeta meta = new ExportMeta(pageLabel, exporterName, exportedAtStr, filterSummary);

                String fileName = buildExportFileName(pageLabel, "Traffic", stamp, format);
                applyExportHeaders(resp, format, fileName);

                if ("xlsx".equals(format)) {
                    writeTrafficExcel(resp.getOutputStream(), meta, kpis, traffic);
                } else {
                    writeTrafficPdf(resp.getOutputStream(), meta, kpis, traffic);
                }
            }
        } catch (AccessDeniedException ex) {
            writeJsonError(resp, HttpServletResponse.SC_FORBIDDEN, ex.getMessage());
        } catch (SQLException ex) {
            LOGGER.error("Database failure while generating {} {} export", exportType, format, ex);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Không thể xuất báo cáo từ cơ sở dữ liệu.");
        }
    }

    public static void writeLeadsExcel(
            OutputStream out,
            ExportMeta meta,
            List<Map<String, Object>> leads
    ) throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            DataFormat dataFormat = wb.createDataFormat();
            short textFmt = dataFormat.getFormat("@");

            XSSFCellStyle titleStyle = createTitleStyle(wb);
            XSSFCellStyle metaStyle = createMetaStyle(wb);
            XSSFCellStyle headerStyle = createDarkHeaderStyle(wb, HorizontalAlignment.LEFT);
            XSSFCellStyle headerCenterStyle = createDarkHeaderStyle(wb, HorizontalAlignment.CENTER);
            XSSFCellStyle textStyle = createBodyStyle(wb, HorizontalAlignment.LEFT, (short) 0);
            XSSFCellStyle centerTextStyle = createBodyStyle(wb, HorizontalAlignment.CENTER, (short) 0);
            XSSFCellStyle phoneTextStyle = createBodyStyle(wb, HorizontalAlignment.LEFT, textFmt);

            XSSFSheet sheet = wb.createSheet("Bao_Cao_Leads");
            sheet.setDisplayGridlines(true);

            String[] headers = {
                "STT", "Landing Page", "Họ và tên", "Số điện thoại",
                "Email", "Nhu cầu / Ghi chú", "Nguồn UTM", "Chiến dịch", "Trạng thái", "Thời gian đăng ký",
                "Giá trị đơn (VNĐ)", "Phản hồi (phút)"
            };
            int lastCol = headers.length - 1;

            Row r0 = sheet.createRow(0);
            r0.setHeightInPoints(26);
            Cell c0 = r0.createCell(0);
            c0.setCellValue("BÁO CÁO DANH SÁCH KHÁCH HÀNG ĐĂNG KÝ - " + safeUpper(meta.pageDisplayName));
            c0.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, lastCol));

            Row r1 = sheet.createRow(1);
            r1.setHeightInPoints(18);
            Cell c1 = r1.createCell(0);
            c1.setCellValue("Thời gian xuất: " + meta.exportedAtDisplay + "   |   Người xuất: " + meta.exporterDisplay
                    + "   |   Tổng số bản ghi: " + leads.size());
            c1.setCellStyle(metaStyle);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, lastCol));

            Row r2 = sheet.createRow(2);
            r2.setHeightInPoints(18);
            Cell c2 = r2.createCell(0);
            c2.setCellValue("Điều kiện lọc: " + meta.filterSummary);
            c2.setCellStyle(metaStyle);
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, lastCol));

            Row headerRow = sheet.createRow(4);
            headerRow.setHeightInPoints(24);
            for (int i = 0; i < headers.length; i++) {
                Cell hc = headerRow.createCell(i);
                hc.setCellValue(headers[i]);
                hc.setCellStyle(i == 0 ? headerCenterStyle : headerStyle);
            }
            sheet.createFreezePane(0, 5);

            int rowIdx = 5;
            int stt = 1;
            for (Map<String, Object> lead : leads) {
                Row row = sheet.createRow(rowIdx++);
                row.setHeightInPoints(20);
                createStringCell(row, 0, String.valueOf(stt++), centerTextStyle);
                createStringCell(row, 1, str(lead.get("clientName"), "—"), textStyle);
                createStringCell(row, 2, str(lead.get("fullName"), "—"), textStyle);
                createStringCell(row, 3, str(lead.get("phone"), ""), phoneTextStyle);
                createStringCell(row, 4, str(lead.get("email"), "—"), textStyle);
                createStringCell(row, 5, str(lead.get("note"), "—"), textStyle);
                createStringCell(row, 6, str(lead.get("utmSource"), "Direct"), textStyle);
                createStringCell(row, 7, str(lead.get("utmCampaign"), "—"), textStyle);
                createStringCell(row, 8, translateLeadStatus(str(lead.get("status"))), textStyle);
                createStringCell(row, 9, str(lead.get("createdAt"), ""), textStyle);
                createStringCell(row, 10, lead.get("dealValueVnd") != null ? formatInt(num(lead.get("dealValueVnd"))) : "—", textStyle);
                createStringCell(row, 11, lead.get("responseMinutes") != null ? (num(lead.get("responseMinutes")) + " phút") : "—", textStyle);
            }

            autoSizeColumnsSafely(sheet, headers.length);
            wb.write(out);
            out.flush();
        }
    }

    @SuppressWarnings("unchecked")
    public static void writeCashflowExcel(
            OutputStream out,
            ExportMeta meta,
            Map<String, Object> summary,
            List<Map<String, Object>> entries,
            List<Map<String, Object>> projects
    ) throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            DataFormat dataFormat = wb.createDataFormat();
            short intFmt = dataFormat.getFormat("#,##0");
            short pctFmt = dataFormat.getFormat("0.0\"%\"");
            short textFmt = dataFormat.getFormat("@");

            XSSFCellStyle titleStyle = createTitleStyle(wb);
            XSSFCellStyle metaStyle = createMetaStyle(wb);
            XSSFCellStyle headerStyle = createDarkHeaderStyle(wb, HorizontalAlignment.LEFT);
            XSSFCellStyle headerRightStyle = createDarkHeaderStyle(wb, HorizontalAlignment.RIGHT);
            XSSFCellStyle headerCenterStyle = createDarkHeaderStyle(wb, HorizontalAlignment.CENTER);
            XSSFCellStyle textStyle = createBodyStyle(wb, HorizontalAlignment.LEFT, (short) 0);
            XSSFCellStyle centerStyle = createBodyStyle(wb, HorizontalAlignment.CENTER, (short) 0);
            XSSFCellStyle phoneStyle = createBodyStyle(wb, HorizontalAlignment.LEFT, textFmt);
            XSSFCellStyle intStyle = createBodyStyle(wb, HorizontalAlignment.RIGHT, intFmt);
            XSSFCellStyle pctStyle = createBodyStyle(wb, HorizontalAlignment.RIGHT, pctFmt);
            XSSFCellStyle totalLabelStyle = createTotalStyle(wb, HorizontalAlignment.LEFT, (short) 0);
            XSSFCellStyle totalIntStyle = createTotalStyle(wb, HorizontalAlignment.RIGHT, intFmt);

            // Sheet 1: Tong_Quan_Dong_Tien
            XSSFSheet s1 = wb.createSheet("Tong_Quan_Dong_Tien");
            s1.setDisplayGridlines(true);

            Row s1r0 = s1.createRow(0);
            s1r0.setHeightInPoints(26);
            Cell s1c0 = s1r0.createCell(0);
            s1c0.setCellValue("BÁO CÁO DÒNG TIỀN & CÔNG NỢ — LANDING STUDIO");
            s1c0.setCellStyle(titleStyle);
            s1.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));

            Row s1r1 = s1.createRow(1);
            s1r1.setHeightInPoints(18);
            Cell s1c1 = s1r1.createCell(0);
            s1c1.setCellValue(meta.filterSummary + "   |   Xuất lúc: " + meta.exportedAtDisplay + "   |   Người xuất: " + meta.exporterDisplay);
            s1c1.setCellStyle(metaStyle);
            s1.addMergedRegion(new CellRangeAddress(1, 1, 0, 3));

            Row kpiHead = s1.createRow(3);
            kpiHead.setHeightInPoints(22);
            createStringCell(kpiHead, 0, "Chỉ số tài chính", headerStyle);
            createStringCell(kpiHead, 1, "Giá trị", headerRightStyle);

            Object[][] kpiRows = {
                {"Tổng thu thực tế (PAID)", num(summary.get("incomePaidVnd")), false},
                {"Tổng chi thực tế (PAID)", num(summary.get("expensePaidVnd")), false},
                {"Lợi nhuận ròng (Thu - Chi)", num(summary.get("netProfitVnd")), false},
                {"Biên lợi nhuận (%)", dbl(summary.get("profitMarginPct")), true},
                {"Dự kiến thu (PLANNED)", num(summary.get("plannedIncomeVnd")), false},
                {"Dự kiến chi (PLANNED)", num(summary.get("plannedExpenseVnd")), false},
                {"Tổng công nợ cần thu hiện tại", num(summary.get("totalReceivableVnd")), false}
            };
            int kRow = 4;
            for (Object[] item : kpiRows) {
                Row r = s1.createRow(kRow++);
                r.setHeightInPoints(20);
                createStringCell(r, 0, (String) item[0], textStyle);
                if ((Boolean) item[2]) {
                    createNumberCell(r, 1, (Double) item[1], pctStyle);
                } else {
                    createNumberCell(r, 1, (Long) item[1], intStyle);
                }
            }

            int mStart = kRow + 1;
            Row mTitle = s1.createRow(mStart++);
            mTitle.setHeightInPoints(22);
            Cell mtc = mTitle.createCell(0);
            mtc.setCellValue("Xu hướng Thu - Chi 6 tháng gần nhất (Đã thanh toán)");
            mtc.setCellStyle(metaStyle);
            s1.addMergedRegion(new CellRangeAddress(mStart - 1, mStart - 1, 0, 3));

            String[] mHeaders = {"Tháng", "Thực thu (VNĐ)", "Thực chi (VNĐ)", "Lợi nhuận ròng (VNĐ)"};
            Row mhRow = s1.createRow(mStart++);
            mhRow.setHeightInPoints(22);
            for (int i = 0; i < mHeaders.length; i++) {
                Cell hc = mhRow.createCell(i);
                hc.setCellValue(mHeaders[i]);
                hc.setCellStyle(i == 0 ? headerCenterStyle : headerRightStyle);
            }

            for (Map<String, Object> m : asList(summary.get("monthlySeries"))) {
                Row r = s1.createRow(mStart++);
                r.setHeightInPoints(20);
                createStringCell(r, 0, str(m.get("label"), ""), centerStyle);
                createNumberCell(r, 1, num(m.get("incomeVnd")), intStyle);
                createNumberCell(r, 2, num(m.get("expenseVnd")), intStyle);
                createNumberCell(r, 3, num(m.get("netVnd")), intStyle);
            }
            autoSizeColumnsSafely(s1, 4);

            // Sheet 2: So_Cai_Thu_Chi
            XSSFSheet s2 = wb.createSheet("So_Cai_Thu_Chi");
            s2.setDisplayGridlines(true);
            String[] cfHeaders = {
                "STT", "Ngày", "Loại", "Danh mục", "Nội dung giao dịch",
                "Dự án", "Đối tác", "Phương thức", "Trạng thái", "Số tiền (VNĐ)", "Ghi chú"
            };
            Row s2r0 = s2.createRow(0);
            s2r0.setHeightInPoints(24);
            Cell s2c0 = s2r0.createCell(0);
            s2c0.setCellValue("SỔ CÁI THU / CHI CHI TIẾT (" + entries.size() + " giao dịch)");
            s2c0.setCellStyle(titleStyle);
            s2.addMergedRegion(new CellRangeAddress(0, 0, 0, cfHeaders.length - 1));

            Row s2r1 = s2.createRow(1);
            s2r1.setHeightInPoints(18);
            Cell s2c1 = s2r1.createCell(0);
            s2c1.setCellValue(meta.filterSummary);
            s2c1.setCellStyle(metaStyle);
            s2.addMergedRegion(new CellRangeAddress(1, 1, 0, cfHeaders.length - 1));

            Row s2Head = s2.createRow(3);
            s2Head.setHeightInPoints(22);
            for (int i = 0; i < cfHeaders.length; i++) {
                Cell hc = s2Head.createCell(i);
                hc.setCellValue(cfHeaders[i]);
                if (i == 0) hc.setCellStyle(headerCenterStyle);
                else if (i == 9) hc.setCellStyle(headerRightStyle);
                else hc.setCellStyle(headerStyle);
            }
            s2.createFreezePane(0, 4);

            int cfIdx = 4;
            int cfStt = 1;
            long totalInc = 0L;
            long totalExp = 0L;
            for (Map<String, Object> e : entries) {
                Row r = s2.createRow(cfIdx++);
                r.setHeightInPoints(20);
                String entryType = str(e.get("entryType"));
                String status = str(e.get("status"));
                long amount = num(e.get("amountVnd"));
                if ("PAID".equalsIgnoreCase(status)) {
                    if ("INCOME".equalsIgnoreCase(entryType)) totalInc += amount;
                    else totalExp += amount;
                }
                String projLabel = str(e.get("projectCode"), "");
                if (!projLabel.isEmpty() && !str(e.get("projectName"), "").isEmpty()) {
                    projLabel += " — " + str(e.get("projectName"));
                } else if (projLabel.isEmpty()) {
                    projLabel = "Studio chung";
                }
                createStringCell(r, 0, String.valueOf(cfStt++), centerStyle);
                createStringCell(r, 1, str(e.get("entryDate"), ""), centerStyle);
                createStringCell(r, 2, "INCOME".equalsIgnoreCase(entryType) ? "Khoản thu" : "Khoản chi", textStyle);
                createStringCell(r, 3, translateFinanceCategory(str(e.get("category"))), textStyle);
                createStringCell(r, 4, str(e.get("title"), ""), textStyle);
                createStringCell(r, 5, projLabel, textStyle);
                createStringCell(r, 6, str(e.get("counterparty"), "—"), textStyle);
                createStringCell(r, 7, translatePaymentMethod(str(e.get("paymentMethod"))), textStyle);
                createStringCell(r, 8, "PLANNED".equalsIgnoreCase(status) ? "Dự kiến" : "Đã thu/chi", textStyle);
                createNumberCell(r, 9, amount, intStyle);
                createStringCell(r, 10, str(e.get("note"), ""), textStyle);
            }

            Row cfTotalRow = s2.createRow(cfIdx);
            cfTotalRow.setHeightInPoints(22);
            createStringCell(cfTotalRow, 0, "", totalLabelStyle);
            createStringCell(cfTotalRow, 1, "TỔNG THỰC THU - THỰC CHI (PAID)", totalLabelStyle);
            for (int c = 2; c <= 8; c++) {
                createStringCell(cfTotalRow, c, c == 4 ? ("Thu: " + formatInt(totalInc) + " | Chi: " + formatInt(totalExp)) : "", totalLabelStyle);
            }
            createNumberCell(cfTotalRow, 9, totalInc - totalExp, totalIntStyle);
            createStringCell(cfTotalRow, 10, "", totalLabelStyle);
            autoSizeColumnsSafely(s2, cfHeaders.length);

            // Sheet 3: Du_An_Va_Cong_No
            XSSFSheet s3 = wb.createSheet("Du_An_Va_Cong_No");
            s3.setDisplayGridlines(true);
            String[] pHeaders = {
                "STT", "Mã DA", "Tên dự án", "Khách hàng", "SĐT", "Gói dịch vụ",
                "Giai đoạn", "Tiến độ (%)", "Hạn bàn giao", "Giá trị HĐ (VNĐ)",
                "Đã thu (VNĐ)", "Còn nợ (VNĐ)", "Trạng thái TT"
            };
            Row s3r0 = s3.createRow(0);
            s3r0.setHeightInPoints(24);
            Cell s3c0 = s3r0.createCell(0);
            s3c0.setCellValue("DANH SÁCH DỰ ÁN & CÔNG NỢ KHÁCH HÀNG (" + projects.size() + " dự án)");
            s3c0.setCellStyle(titleStyle);
            s3.addMergedRegion(new CellRangeAddress(0, 0, 0, pHeaders.length - 1));

            Row s3Head = s3.createRow(2);
            s3Head.setHeightInPoints(22);
            for (int i = 0; i < pHeaders.length; i++) {
                Cell hc = s3Head.createCell(i);
                hc.setCellValue(pHeaders[i]);
                if (i == 0 || i == 7 || i == 8) hc.setCellStyle(headerCenterStyle);
                else if (i >= 9 && i <= 11) hc.setCellStyle(headerRightStyle);
                else hc.setCellStyle(headerStyle);
            }
            s3.createFreezePane(0, 3);

            int pIdx = 3;
            int pStt = 1;
            long sumContract = 0L;
            long sumPaid = 0L;
            long sumRemaining = 0L;
            for (Map<String, Object> p : projects) {
                Row r = s3.createRow(pIdx++);
                r.setHeightInPoints(20);
                String stage = str(p.get("stage"));
                long contract = num(p.get("contractValueVnd"));
                long paid = num(p.get("paidVnd"));
                long remaining = num(p.get("remainingVnd"));
                if (!"CANCELLED".equalsIgnoreCase(stage)) {
                    sumContract += contract;
                    sumPaid += paid;
                    sumRemaining += remaining;
                }
                createStringCell(r, 0, String.valueOf(pStt++), centerStyle);
                createStringCell(r, 1, str(p.get("projectCode"), ""), textStyle);
                createStringCell(r, 2, str(p.get("projectName"), ""), textStyle);
                createStringCell(r, 3, str(p.get("customerName"), ""), textStyle);
                createStringCell(r, 4, str(p.get("customerPhone"), "—"), phoneStyle);
                createStringCell(r, 5, str(p.get("packageName"), "—"), textStyle);
                createStringCell(r, 6, translateProjectStage(stage), textStyle);
                createNumberCell(r, 7, num(p.get("progressPct")), intStyle);
                createStringCell(r, 8, str(p.get("dueDate"), "—"), centerStyle);
                createNumberCell(r, 9, contract, intStyle);
                createNumberCell(r, 10, paid, intStyle);
                createNumberCell(r, 11, remaining, intStyle);
                createStringCell(r, 12, translatePaymentStatus(str(p.get("paymentStatus"))), textStyle);
            }

            Row pTotal = s3.createRow(pIdx);
            pTotal.setHeightInPoints(22);
            createStringCell(pTotal, 0, "", totalLabelStyle);
            createStringCell(pTotal, 1, "TỔNG CỘNG", totalLabelStyle);
            for (int c = 2; c <= 8; c++) {
                createStringCell(pTotal, c, "", totalLabelStyle);
            }
            createNumberCell(pTotal, 9, sumContract, totalIntStyle);
            createNumberCell(pTotal, 10, sumPaid, totalIntStyle);
            createNumberCell(pTotal, 11, sumRemaining, totalIntStyle);
            createStringCell(pTotal, 12, "", totalLabelStyle);
            autoSizeColumnsSafely(s3, pHeaders.length);

            wb.write(out);
            out.flush();
        }
    }

    public static void writeTrafficExcel(
            OutputStream out,
            ExportMeta meta,
            Map<String, Object> kpis,
            List<Map<String, Object>> traffic
    ) throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFCellStyle titleStyle = createTitleStyle(wb);
            XSSFCellStyle metaStyle = createMetaStyle(wb);
            XSSFCellStyle headerStyle = createDarkHeaderStyle(wb, HorizontalAlignment.LEFT);
            XSSFCellStyle headerCenterStyle = createDarkHeaderStyle(wb, HorizontalAlignment.CENTER);
            XSSFCellStyle textStyle = createBodyStyle(wb, HorizontalAlignment.LEFT, (short) 0);
            XSSFCellStyle centerTextStyle = createBodyStyle(wb, HorizontalAlignment.CENTER, (short) 0);

            XSSFSheet sheet = wb.createSheet("Bao_Cao_Traffic");
            sheet.setDisplayGridlines(true);

            String[] headers = {
                "STT", "Landing Page", "Thời gian", "Sự kiện", "Thiết bị",
                "Nguồn UTM", "Medium", "Chiến dịch", "Trang truy cập (URL)", "Referrer", "Địa chỉ IP",
                "Trình duyệt / OS", "Mục / Nhãn CTA"
            };
            int lastCol = headers.length - 1;

            Row r0 = sheet.createRow(0);
            r0.setHeightInPoints(26);
            Cell c0 = r0.createCell(0);
            c0.setCellValue("BÁO CÁO LỊCH SỬ TRUY CẬP TRAFFIC - " + safeUpper(meta.pageDisplayName));
            c0.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, lastCol));

            Row r1 = sheet.createRow(1);
            r1.setHeightInPoints(18);
            Cell c1 = r1.createCell(0);
            c1.setCellValue("Thời gian xuất: " + meta.exportedAtDisplay + "   |   Người xuất: " + meta.exporterDisplay
                    + "   |   Tổng sự kiện: " + traffic.size());
            c1.setCellStyle(metaStyle);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, lastCol));

            Row r2 = sheet.createRow(2);
            r2.setHeightInPoints(18);
            Cell c2 = r2.createCell(0);
            String kpiLine = String.format(Locale.US,
                    "Lượt xem: %s | Khách duy nhất: %s | Leads: %s | Chuyển đổi: %.2f%%",
                    formatInt(num(kpis.get("totalViews"))),
                    formatInt(num(kpis.get("uniqueVisitors"))),
                    formatInt(num(kpis.get("totalLeads"))),
                    dbl(kpis.get("conversionRate")));
            c2.setCellValue("Điều kiện lọc: " + meta.filterSummary + "   |   " + kpiLine);
            c2.setCellStyle(metaStyle);
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, lastCol));

            Row headerRow = sheet.createRow(4);
            headerRow.setHeightInPoints(24);
            for (int i = 0; i < headers.length; i++) {
                Cell hc = headerRow.createCell(i);
                hc.setCellValue(headers[i]);
                hc.setCellStyle(i == 0 ? headerCenterStyle : headerStyle);
            }
            sheet.createFreezePane(0, 5);

            int rowIdx = 5;
            int stt = 1;
            for (Map<String, Object> item : traffic) {
                Row row = sheet.createRow(rowIdx++);
                row.setHeightInPoints(20);
                createStringCell(row, 0, String.valueOf(stt++), centerTextStyle);
                createStringCell(row, 1, str(item.get("clientName"), "—"), textStyle);
                createStringCell(row, 2, str(item.get("createdAt"), ""), textStyle);
                createStringCell(row, 3, str(item.get("eventType"), "PAGE_VIEW"), textStyle);
                createStringCell(row, 4, str(item.get("deviceType"), "DESKTOP"), textStyle);
                createStringCell(row, 5, str(item.get("utmSource"), "Direct"), textStyle);
                createStringCell(row, 6, str(item.get("utmMedium"), "—"), textStyle);
                createStringCell(row, 7, str(item.get("utmCampaign"), "—"), textStyle);
                createStringCell(row, 8, str(item.get("pageUrl"), "—"), textStyle);
                createStringCell(row, 9, str(item.get("referrer"), "Direct"), textStyle);
                createStringCell(row, 10, str(item.get("ipAddress"), "—"), textStyle);
                String tech = str(item.get("browser"), "—") + " / " + str(item.get("os"), "—");
                String ctxMeta = str(item.get("sectionId"), "")
                        + (item.get("elementLabel") != null ? (" • " + item.get("elementLabel")) : "");
                createStringCell(row, 11, tech, textStyle);
                createStringCell(row, 12, ctxMeta.isBlank() ? "—" : ctxMeta, textStyle);
            }

            autoSizeColumnsSafely(sheet, headers.length);
            wb.write(out);
            out.flush();
        }
    }

    public static void writeLeadsPdf(
            OutputStream out,
            ExportMeta meta,
            List<Map<String, Object>> leads
    ) throws IOException {
        Document document = new Document(PageSize.A4.rotate(), 28, 28, 30, 38);
        try {
            BaseFont regularBase = loadUnicodeBaseFont(false);
            BaseFont boldBase = loadUnicodeBaseFont(true);

            PdfWriter writer = PdfWriter.getInstance(document, out);
            writer.setPageEvent(new FooterPageEvent(regularBase));
            document.open();

            Font brandBlueFont = new Font(boldBase, 15, Font.BOLD, BRAND_BLUE);
            Font brandDarkFont = new Font(regularBase, 15, Font.NORMAL, BRAND_INK);
            Font titleFont = new Font(boldBase, 13, Font.BOLD, BRAND_INK);
            Font metaFont = new Font(regularBase, 8.8f, Font.NORMAL, MUTED_TEXT);
            Font kpiLabelFont = new Font(regularBase, 8f, Font.NORMAL, MUTED_TEXT);
            Font kpiValueFont = new Font(boldBase, 12, Font.BOLD, BRAND_INK);
            Font thFont = new Font(boldBase, 8.2f, Font.BOLD, Color.WHITE);
            Font tdFont = new Font(regularBase, 8f, Font.NORMAL, BRAND_INK);
            Font tdMutedFont = new Font(regularBase, 7.8f, Font.NORMAL, MUTED_TEXT);

            Paragraph headerPara = new Paragraph();
            headerPara.add(new Chunk("landing", brandBlueFont));
            headerPara.add(new Chunk("studio.", brandDarkFont));
            headerPara.add(new Chunk("  —  BÁO CÁO DANH SÁCH KHÁCH HÀNG ĐĂNG KÝ", titleFont));
            headerPara.setSpacingAfter(4f);
            document.add(headerPara);

            Paragraph infoPara = new Paragraph(
                    "Landing Page: " + meta.pageDisplayName
                            + "   |   Xuất lúc: " + meta.exportedAtDisplay
                            + "   |   Người xuất: " + meta.exporterDisplay,
                    metaFont
            );
            infoPara.setSpacingAfter(2f);
            document.add(infoPara);

            Paragraph filterPara = new Paragraph("Điều kiện lọc: " + meta.filterSummary, metaFont);
            filterPara.setSpacingAfter(10f);
            document.add(filterPara);

            PdfPTable summaryTable = new PdfPTable(3);
            summaryTable.setWidthPercentage(100);
            summaryTable.setSpacingAfter(12f);
            addKpiCell(summaryTable, "Phạm vi Landing Page", meta.pageDisplayName, kpiLabelFont, kpiValueFont);
            addKpiCell(summaryTable, "Tổng số Leads khớp bộ lọc", formatInt(leads.size()), kpiLabelFont,
                    new Font(boldBase, 12, Font.BOLD, POSITIVE_GREEN));
            addKpiCell(summaryTable, "Thời gian xuất báo cáo", meta.exportedAtDisplay, kpiLabelFont, kpiValueFont);
            document.add(summaryTable);

            PdfPTable table = new PdfPTable(new float[]{0.55f, 1.65f, 1.5f, 1.15f, 1.55f, 1.95f, 1.1f, 1.0f, 1.25f});
            table.setWidthPercentage(100);
            table.setHeaderRows(1);

            String[] cols = {"STT", "Landing Page", "Họ và tên", "SĐT", "Email", "Nhu cầu / Ghi chú", "Nguồn UTM", "Trạng thái", "Thời gian"};
            for (int i = 0; i < cols.length; i++) {
                PdfPCell cell = new PdfPCell(new Phrase(cols[i], thFont));
                cell.setBackgroundColor(BRAND_INK);
                cell.setBorderColor(BRAND_INK);
                cell.setPadding(6f);
                cell.setHorizontalAlignment(i == 0 ? Element.ALIGN_CENTER : Element.ALIGN_LEFT);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                table.addCell(cell);
            }

            if (leads.isEmpty()) {
                PdfPCell emptyCell = new PdfPCell(new Phrase("Không có bản ghi Lead nào khớp với điều kiện lọc.", tdMutedFont));
                emptyCell.setColspan(cols.length);
                emptyCell.setPadding(12f);
                emptyCell.setBorderColor(BORDER_GRAY);
                emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(emptyCell);
            } else {
                for (int i = 0; i < leads.size(); i++) {
                    Map<String, Object> lead = leads.get(i);
                    Color bg = (i % 2 == 1) ? ZEBRA_BG : Color.WHITE;
                    String utm = str(lead.get("utmSource"), "Direct");
                    String camp = str(lead.get("utmCampaign"), "");
                    String sourceText = camp.isEmpty() ? utm : (utm + " / " + camp);

                    addDataCell(table, String.valueOf(i + 1), tdMutedFont, bg, Element.ALIGN_CENTER);
                    addDataCell(table, str(lead.get("clientName"), "—"), tdFont, bg, Element.ALIGN_LEFT);
                    addDataCell(table, str(lead.get("fullName"), "—"), tdFont, bg, Element.ALIGN_LEFT);
                    addDataCell(table, str(lead.get("phone"), ""), tdFont, bg, Element.ALIGN_LEFT);
                    addDataCell(table, str(lead.get("email"), "—"), tdMutedFont, bg, Element.ALIGN_LEFT);
                    addDataCell(table, str(lead.get("note"), "—"), tdFont, bg, Element.ALIGN_LEFT);
                    addDataCell(table, sourceText, tdMutedFont, bg, Element.ALIGN_LEFT);
                    addDataCell(table, translateLeadStatus(str(lead.get("status"))), tdFont, bg, Element.ALIGN_LEFT);
                    addDataCell(table, str(lead.get("createdAt"), ""), tdMutedFont, bg, Element.ALIGN_LEFT);
                }
            }

            document.add(table);
        } catch (DocumentException ex) {
            throw new IOException("Không thể khởi tạo file PDF báo cáo Leads", ex);
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
        out.flush();
    }

    public static void writeTrafficPdf(
            OutputStream out,
            ExportMeta meta,
            Map<String, Object> kpis,
            List<Map<String, Object>> traffic
    ) throws IOException {
        Document document = new Document(PageSize.A4.rotate(), 28, 28, 30, 38);
        try {
            BaseFont regularBase = loadUnicodeBaseFont(false);
            BaseFont boldBase = loadUnicodeBaseFont(true);

            PdfWriter writer = PdfWriter.getInstance(document, out);
            writer.setPageEvent(new FooterPageEvent(regularBase));
            document.open();

            Font brandBlueFont = new Font(boldBase, 15, Font.BOLD, BRAND_BLUE);
            Font brandDarkFont = new Font(regularBase, 15, Font.NORMAL, BRAND_INK);
            Font titleFont = new Font(boldBase, 13, Font.BOLD, BRAND_INK);
            Font metaFont = new Font(regularBase, 8.8f, Font.NORMAL, MUTED_TEXT);
            Font kpiLabelFont = new Font(regularBase, 8f, Font.NORMAL, MUTED_TEXT);
            Font kpiValueFont = new Font(boldBase, 12, Font.BOLD, BRAND_INK);
            Font thFont = new Font(boldBase, 8.2f, Font.BOLD, Color.WHITE);
            Font tdFont = new Font(regularBase, 8f, Font.NORMAL, BRAND_INK);
            Font tdMutedFont = new Font(regularBase, 7.8f, Font.NORMAL, MUTED_TEXT);

            Paragraph headerPara = new Paragraph();
            headerPara.add(new Chunk("landing", brandBlueFont));
            headerPara.add(new Chunk("studio.", brandDarkFont));
            headerPara.add(new Chunk("  —  BÁO CÁO LỊCH SỬ TRUY CẬP TRAFFIC", titleFont));
            headerPara.setSpacingAfter(4f);
            document.add(headerPara);

            Paragraph infoPara = new Paragraph(
                    "Landing Page: " + meta.pageDisplayName
                            + "   |   Xuất lúc: " + meta.exportedAtDisplay
                            + "   |   Người xuất: " + meta.exporterDisplay,
                    metaFont
            );
            infoPara.setSpacingAfter(2f);
            document.add(infoPara);

            Paragraph filterPara = new Paragraph("Điều kiện lọc: " + meta.filterSummary, metaFont);
            filterPara.setSpacingAfter(10f);
            document.add(filterPara);

            PdfPTable kpiTable = new PdfPTable(4);
            kpiTable.setWidthPercentage(100);
            kpiTable.setSpacingAfter(12f);
            addKpiCell(kpiTable, "Tổng lượt xem (Pageviews)", formatInt(num(kpis.get("totalViews"))), kpiLabelFont, kpiValueFont);
            addKpiCell(kpiTable, "Khách duy nhất (Unique)", formatInt(num(kpis.get("uniqueVisitors"))), kpiLabelFont,
                    new Font(boldBase, 12, Font.BOLD, BRAND_BLUE));
            addKpiCell(kpiTable, "Tổng Leads", formatInt(num(kpis.get("totalLeads"))), kpiLabelFont,
                    new Font(boldBase, 12, Font.BOLD, POSITIVE_GREEN));
            addKpiCell(kpiTable, "Tỷ lệ chuyển đổi", String.format(Locale.US, "%.2f%%", dbl(kpis.get("conversionRate"))),
                    kpiLabelFont, kpiValueFont);
            document.add(kpiTable);

            PdfPTable table = new PdfPTable(new float[]{0.55f, 1.5f, 1.3f, 0.9f, 0.85f, 1.15f, 1.2f, 1.95f, 1.55f, 0.95f});
            table.setWidthPercentage(100);
            table.setHeaderRows(1);

            String[] cols = {"STT", "Landing Page", "Thời gian", "Sự kiện", "Thiết bị", "Nguồn UTM", "Chiến dịch", "Trang URL", "Referrer", "IP"};
            for (int i = 0; i < cols.length; i++) {
                PdfPCell cell = new PdfPCell(new Phrase(cols[i], thFont));
                cell.setBackgroundColor(BRAND_INK);
                cell.setBorderColor(BRAND_INK);
                cell.setPadding(6f);
                cell.setHorizontalAlignment(i == 0 ? Element.ALIGN_CENTER : Element.ALIGN_LEFT);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                table.addCell(cell);
            }

            if (traffic.isEmpty()) {
                PdfPCell emptyCell = new PdfPCell(new Phrase("Không có dữ liệu truy cập nào khớp với điều kiện lọc.", tdMutedFont));
                emptyCell.setColspan(cols.length);
                emptyCell.setPadding(12f);
                emptyCell.setBorderColor(BORDER_GRAY);
                emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(emptyCell);
            } else {
                for (int i = 0; i < traffic.size(); i++) {
                    Map<String, Object> item = traffic.get(i);
                    Color bg = (i % 2 == 1) ? ZEBRA_BG : Color.WHITE;

                    addDataCell(table, String.valueOf(i + 1), tdMutedFont, bg, Element.ALIGN_CENTER);
                    addDataCell(table, str(item.get("clientName"), "—"), tdFont, bg, Element.ALIGN_LEFT);
                    addDataCell(table, str(item.get("createdAt"), ""), tdMutedFont, bg, Element.ALIGN_LEFT);
                    addDataCell(table, str(item.get("eventType"), "PAGE_VIEW"), tdFont, bg, Element.ALIGN_LEFT);
                    addDataCell(table, str(item.get("deviceType"), "DESKTOP"), tdFont, bg, Element.ALIGN_LEFT);
                    addDataCell(table, str(item.get("utmSource"), "Direct"), tdFont, bg, Element.ALIGN_LEFT);
                    addDataCell(table, str(item.get("utmCampaign"), "—"), tdMutedFont, bg, Element.ALIGN_LEFT);
                    addDataCell(table, str(item.get("pageUrl"), "—"), tdMutedFont, bg, Element.ALIGN_LEFT);
                    addDataCell(table, str(item.get("referrer"), "Direct"), tdMutedFont, bg, Element.ALIGN_LEFT);
                    addDataCell(table, str(item.get("ipAddress"), "—"), tdMutedFont, bg, Element.ALIGN_LEFT);
                }
            }

            document.add(table);
        } catch (DocumentException ex) {
            throw new IOException("Không thể khởi tạo file PDF báo cáo Traffic", ex);
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
        out.flush();
    }

    /**
     * Backward-compatible overload preserved for existing tests and callers.
     */
    @SuppressWarnings("unchecked")
    public static void writeExcelReport(
            OutputStream out,
            Map<String, Object> overview,
            List<Map<String, Object>> leads
    ) throws IOException {
        Map<String, Object> filters = asMap(overview.get("filters"));
        Map<String, Object> kpis = asMap(overview.get("kpis"));
        List<Map<String, Object>> pages = asList(overview.get("pages"));

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            DataFormat dataFormat = wb.createDataFormat();
            short intFmt = dataFormat.getFormat("#,##0");
            short pctFmt = dataFormat.getFormat("0.00\"%\"");
            short textFmt = dataFormat.getFormat("@");

            XSSFCellStyle titleStyle = createTitleStyle(wb);
            XSSFCellStyle metaStyle = createMetaStyle(wb);
            XSSFCellStyle headerStyle = createHeaderStyle(wb, HorizontalAlignment.LEFT);
            XSSFCellStyle headerRightStyle = createHeaderStyle(wb, HorizontalAlignment.RIGHT);
            XSSFCellStyle textCellStyle = createBodyStyle(wb, HorizontalAlignment.LEFT, (short) 0);
            XSSFCellStyle phoneCellStyle = createBodyStyle(wb, HorizontalAlignment.LEFT, textFmt);
            XSSFCellStyle intCellStyle = createBodyStyle(wb, HorizontalAlignment.RIGHT, intFmt);
            XSSFCellStyle pctCellStyle = createBodyStyle(wb, HorizontalAlignment.RIGHT, pctFmt);
            XSSFCellStyle totalLabelStyle = createTotalStyle(wb, HorizontalAlignment.LEFT, (short) 0);
            XSSFCellStyle totalIntStyle = createTotalStyle(wb, HorizontalAlignment.RIGHT, intFmt);
            XSSFCellStyle totalPctStyle = createTotalStyle(wb, HorizontalAlignment.RIGHT, pctFmt);

            XSSFSheet sheet1 = wb.createSheet("Tong_Quan_Landing_Page");
            sheet1.setDisplayGridlines(true);

            Row r0 = sheet1.createRow(0);
            r0.setHeightInPoints(26);
            Cell c0 = r0.createCell(0);
            c0.setCellValue("landingstudio. — Báo Cáo Hiệu Suất & Traffic Landing Page");
            c0.setCellStyle(titleStyle);
            sheet1.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));

            Row r1 = sheet1.createRow(1);
            r1.setHeightInPoints(18);
            Cell c1 = r1.createCell(0);
            c1.setCellValue(buildFilterSummaryText(filters));
            c1.setCellStyle(metaStyle);
            sheet1.addMergedRegion(new CellRangeAddress(1, 1, 0, 9));

            String[] pageHeaders = {
                "STT", "Tên Landing Page", "Domain", "Trạng thái", "Gói bảo trì",
                "Lượt xem (Views)", "Khách duy nhất", "Bấm CTA", "Tổng Leads", "Tỷ lệ chuyển đổi (%)"
            };
            Row headerRow1 = sheet1.createRow(3);
            headerRow1.setHeightInPoints(24);
            for (int i = 0; i < pageHeaders.length; i++) {
                Cell hc = headerRow1.createCell(i);
                hc.setCellValue(pageHeaders[i]);
                hc.setCellStyle(i >= 5 ? headerRightStyle : headerStyle);
            }
            sheet1.createFreezePane(0, 4);

            int rowIdx = 4;
            int stt = 1;
            for (Map<String, Object> page : pages) {
                Row row = sheet1.createRow(rowIdx++);
                row.setHeightInPoints(20);

                createStringCell(row, 0, String.valueOf(stt++), textCellStyle);
                createStringCell(row, 1, str(page.get("clientName")), textCellStyle);
                createStringCell(row, 2, str(page.get("domainUrl"), "—"), textCellStyle);
                createStringCell(row, 3, translateClientStatus(str(page.get("status"))), textCellStyle);
                createStringCell(row, 4, str(page.get("carePlan"), "NONE"), textCellStyle);
                createNumberCell(row, 5, num(page.get("views")), intCellStyle);
                createNumberCell(row, 6, num(page.get("uniqueVisitors")), intCellStyle);
                createNumberCell(row, 7, num(page.get("ctaClicks")), intCellStyle);
                createNumberCell(row, 8, num(page.get("leads")), intCellStyle);
                createNumberCell(row, 9, dbl(page.get("conversionRate")), pctCellStyle);
            }

            Row totalRow = sheet1.createRow(rowIdx);
            totalRow.setHeightInPoints(22);
            createStringCell(totalRow, 0, "", totalLabelStyle);
            createStringCell(totalRow, 1, "TỔNG CỘNG TOÀN BỘ BỘ LỌC", totalLabelStyle);
            createStringCell(totalRow, 2, "", totalLabelStyle);
            createStringCell(totalRow, 3, "", totalLabelStyle);
            createStringCell(totalRow, 4, "", totalLabelStyle);
            createNumberCell(totalRow, 5, num(kpis.get("totalViews")), totalIntStyle);
            createNumberCell(totalRow, 6, num(kpis.get("uniqueVisitors")), totalIntStyle);
            createNumberCell(totalRow, 7, num(kpis.get("ctaClicks")), totalIntStyle);
            createNumberCell(totalRow, 8, num(kpis.get("totalLeads")), totalIntStyle);
            createNumberCell(totalRow, 9, dbl(kpis.get("conversionRate")), totalPctStyle);

            autoSizeColumnsSafely(sheet1, pageHeaders.length);

            XSSFSheet sheet2 = wb.createSheet("Chi_Tiet_Leads");
            sheet2.setDisplayGridlines(true);

            Row s2r0 = sheet2.createRow(0);
            s2r0.setHeightInPoints(24);
            Cell s2c0 = s2r0.createCell(0);
            s2c0.setCellValue("landingstudio. — Danh Sách Chi Tiết Leads Khách Hàng");
            s2c0.setCellStyle(titleStyle);
            sheet2.addMergedRegion(new CellRangeAddress(0, 0, 0, 10));

            Row s2r1 = sheet2.createRow(1);
            s2r1.setHeightInPoints(18);
            Cell s2c1 = s2r1.createCell(0);
            s2c1.setCellValue(buildFilterSummaryText(filters));
            s2c1.setCellStyle(metaStyle);
            sheet2.addMergedRegion(new CellRangeAddress(1, 1, 0, 10));

            String[] leadHeaders = {
                "Lead ID", "Thời gian", "Trang Landing Page", "Họ và tên", "Số điện thoại",
                "Email", "Nội dung / Ghi chú", "Nguồn Ads (UTM Source)", "Chiến dịch (UTM Campaign)",
                "Trạng thái", "Ghi chú nội bộ"
            };
            Row headerRow2 = sheet2.createRow(3);
            headerRow2.setHeightInPoints(24);
            for (int i = 0; i < leadHeaders.length; i++) {
                Cell hc = headerRow2.createCell(i);
                hc.setCellValue(leadHeaders[i]);
                hc.setCellStyle(headerStyle);
            }
            sheet2.createFreezePane(0, 4);

            int lIdx = 4;
            for (Map<String, Object> lead : leads) {
                Row row = sheet2.createRow(lIdx++);
                row.setHeightInPoints(20);
                createNumberCell(row, 0, num(lead.get("leadId")), intCellStyle);
                createStringCell(row, 1, str(lead.get("createdAt")), textCellStyle);
                createStringCell(row, 2, str(lead.get("clientName")), textCellStyle);
                createStringCell(row, 3, str(lead.get("fullName")), textCellStyle);
                createStringCell(row, 4, str(lead.get("phone")), phoneCellStyle);
                createStringCell(row, 5, str(lead.get("email"), "—"), textCellStyle);
                createStringCell(row, 6, str(lead.get("note"), "—"), textCellStyle);
                createStringCell(row, 7, str(lead.get("utmSource"), "Direct"), textCellStyle);
                createStringCell(row, 8, str(lead.get("utmCampaign"), "—"), textCellStyle);
                createStringCell(row, 9, translateLeadStatus(str(lead.get("status"))), textCellStyle);
                createStringCell(row, 10, str(lead.get("adminNote"), ""), textCellStyle);
            }

            autoSizeColumnsSafely(sheet2, leadHeaders.length);

            XSSFSheet sheet3 = wb.createSheet("Hanh_Vi_VA_Chien_Dich");
            sheet3.setDisplayGridlines(true);
            Row s3r0 = sheet3.createRow(0);
            s3r0.setHeightInPoints(24);
            Cell s3c0 = s3r0.createCell(0);
            s3c0.setCellValue("landingstudio. — Phân tích Tương tác GA4, Phễu & Hiệu suất Chiến dịch (ROAS)");
            s3c0.setCellStyle(titleStyle);
            sheet3.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

            String[] engSummaryHeaders = {
                "Số phiên", "Tỷ lệ tương tác (%)", "Bounce Rate (%)", "Thời gian đọc TB (s)",
                "Độ sâu cuộn TB (%)", "Hoàn tất Form (%)", "Doanh thu chốt (VNĐ)", "Chi phí Ads (VNĐ)"
            };
            Row s3r2 = sheet3.createRow(2);
            s3r2.setHeightInPoints(22);
            for (int i = 0; i < engSummaryHeaders.length; i++) {
                Cell hc = s3r2.createCell(i);
                hc.setCellValue(engSummaryHeaders[i]);
                hc.setCellStyle(headerRightStyle);
            }
            Row s3r3 = sheet3.createRow(3);
            s3r3.setHeightInPoints(20);
            createNumberCell(s3r3, 0, num(kpis.get("sessions")), intCellStyle);
            createNumberCell(s3r3, 1, dbl(kpis.get("engagedRate")), pctCellStyle);
            createNumberCell(s3r3, 2, dbl(kpis.get("bounceRate")), pctCellStyle);
            createNumberCell(s3r3, 3, dbl(kpis.get("avgEngagedSeconds")), intCellStyle);
            createNumberCell(s3r3, 4, dbl(kpis.get("avgMaxScrollPct")), pctCellStyle);
            createNumberCell(s3r3, 5, dbl(kpis.get("formCompletionRate")), pctCellStyle);
            createNumberCell(s3r3, 6, num(kpis.get("totalRevenueVnd")), intCellStyle);
            createNumberCell(s3r3, 7, num(kpis.get("totalAdSpendVnd")), intCellStyle);

            String[] campHeaders = {"Nguồn", "Chiến dịch", "Phiên", "Tương tác (%)", "Leads", "Đã chốt", "Doanh thu (VNĐ)", "Chi phí Ads (VNĐ)"};
            Row s3r5 = sheet3.createRow(5);
            s3r5.setHeightInPoints(22);
            for (int i = 0; i < campHeaders.length; i++) {
                Cell hc = s3r5.createCell(i);
                hc.setCellValue(campHeaders[i]);
                hc.setCellStyle(i >= 2 ? headerRightStyle : headerStyle);
            }
            int cIdx = 6;
            for (Map<String, Object> camp : asList(overview.get("campaignBreakdown"))) {
                Row row = sheet3.createRow(cIdx++);
                row.setHeightInPoints(20);
                createStringCell(row, 0, str(camp.get("utmSource"), "Direct"), textCellStyle);
                createStringCell(row, 1, str(camp.get("utmCampaign"), "—"), textCellStyle);
                createNumberCell(row, 2, num(camp.get("sessions")), intCellStyle);
                createNumberCell(row, 3, dbl(camp.get("engagedRate")), pctCellStyle);
                createNumberCell(row, 4, num(camp.get("leads")), intCellStyle);
                createNumberCell(row, 5, num(camp.get("convertedLeads")), intCellStyle);
                createNumberCell(row, 6, num(camp.get("revenueVnd")), intCellStyle);
                createNumberCell(row, 7, num(camp.get("adSpendVnd")), intCellStyle);
            }
            autoSizeColumnsSafely(sheet3, 8);

            wb.write(out);
            out.flush();
        }
    }

    /**
     * Backward-compatible PDF overload preserved for existing callers and smoke tests.
     */
    public static void writePdfReport(OutputStream out, Map<String, Object> overview) throws IOException {
        Map<String, Object> filters = asMap(overview.get("filters"));
        Map<String, Object> kpis = asMap(overview.get("kpis"));
        List<Map<String, Object>> pages = asList(overview.get("pages"));

        Document document = new Document(PageSize.A4.rotate(), 34, 34, 36, 40);
        try {
            BaseFont regularBase = loadUnicodeBaseFont(false);
            BaseFont boldBase = loadUnicodeBaseFont(true);

            PdfWriter writer = PdfWriter.getInstance(document, out);
            writer.setPageEvent(new FooterPageEvent(regularBase));
            document.open();

            Font brandBlueFont = new Font(boldBase, 17, Font.BOLD, BRAND_BLUE);
            Font brandDarkFont = new Font(regularBase, 17, Font.NORMAL, BRAND_INK);
            Font titleDashFont = new Font(boldBase, 14, Font.BOLD, BRAND_INK);
            Font metaFont = new Font(regularBase, 9.5f, Font.NORMAL, MUTED_TEXT);
            Font sectionFont = new Font(boldBase, 11, Font.BOLD, BRAND_INK);
            Font kpiLabelFont = new Font(regularBase, 8.5f, Font.NORMAL, MUTED_TEXT);
            Font kpiValueFont = new Font(boldBase, 15, Font.BOLD, BRAND_INK);
            Font kpiBlueValueFont = new Font(boldBase, 15, Font.BOLD, BRAND_BLUE);
            Font kpiGreenValueFont = new Font(boldBase, 15, Font.BOLD, POSITIVE_GREEN);
            Font thFont = new Font(boldBase, 9f, Font.BOLD, Color.WHITE);
            Font tdFont = new Font(regularBase, 9f, Font.NORMAL, BRAND_INK);
            Font tdMutedFont = new Font(regularBase, 8.5f, Font.NORMAL, MUTED_TEXT);

            Paragraph headerPara = new Paragraph();
            headerPara.add(new Chunk("landing", brandBlueFont));
            headerPara.add(new Chunk("studio.", brandDarkFont));
            headerPara.add(new Chunk("  —  Báo Cáo Hiệu Suất & Traffic", titleDashFont));
            headerPara.setSpacingAfter(6f);
            document.add(headerPara);

            Paragraph metaPara = new Paragraph(
                    buildFilterSummaryText(filters) + "   |   Xuất lúc: "
                            + PRINT_TIME_FMT.format(LocalDateTime.now(AnalyticsService.VN_ZONE)),
                    metaFont
            );
            metaPara.setSpacingAfter(14f);
            document.add(metaPara);

            PdfPTable kpiTable = new PdfPTable(4);
            kpiTable.setWidthPercentage(100);
            kpiTable.setSpacingAfter(16f);

            addKpiCell(kpiTable, "Tổng lượt truy cập", formatInt(num(kpis.get("totalViews"))), kpiLabelFont, kpiValueFont);
            addKpiCell(kpiTable, "Khách duy nhất", formatInt(num(kpis.get("uniqueVisitors"))), kpiLabelFont, kpiBlueValueFont);
            addKpiCell(kpiTable, "Tổng Leads thu được", formatInt(num(kpis.get("totalLeads"))), kpiLabelFont, kpiGreenValueFont);
            addKpiCell(kpiTable, "Tỷ lệ chuyển đổi", String.format(Locale.US, "%.2f%%", dbl(kpis.get("conversionRate"))),
                    kpiLabelFont, kpiValueFont);
            document.add(kpiTable);

            Paragraph tableHeading = new Paragraph("Chi tiết hiệu suất từng Landing Page", sectionFont);
            tableHeading.setSpacingAfter(8f);
            document.add(tableHeading);

            PdfPTable table = new PdfPTable(new float[]{2.4f, 2.0f, 1.15f, 1.05f, 1.15f, 0.9f, 1.1f});
            table.setWidthPercentage(100);
            table.setHeaderRows(1);

            String[] cols = {"Tên Landing Page", "Domain", "Trạng thái", "Lượt xem", "Khách duy nhất", "Leads", "Chuyển đổi"};
            for (int i = 0; i < cols.length; i++) {
                PdfPCell cell = new PdfPCell(new Phrase(cols[i], thFont));
                cell.setBackgroundColor(BRAND_BLUE);
                cell.setBorderColor(BRAND_BLUE);
                cell.setPadding(7f);
                cell.setHorizontalAlignment(i >= 3 ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                table.addCell(cell);
            }

            if (pages.isEmpty()) {
                PdfPCell emptyCell = new PdfPCell(new Phrase("Không có dữ liệu trong khoảng thời gian đã chọn.", tdMutedFont));
                emptyCell.setColspan(7);
                emptyCell.setPadding(12f);
                emptyCell.setBorderColor(BORDER_GRAY);
                emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(emptyCell);
            } else {
                for (int i = 0; i < pages.size(); i++) {
                    Map<String, Object> page = pages.get(i);
                    Color rowBg = (i % 2 == 1) ? ZEBRA_BG : Color.WHITE;

                    addDataCell(table, str(page.get("clientName")), tdFont, rowBg, Element.ALIGN_LEFT);
                    addDataCell(table, str(page.get("domainUrl"), "—"), tdMutedFont, rowBg, Element.ALIGN_LEFT);
                    addDataCell(table, translateClientStatus(str(page.get("status"))), tdFont, rowBg, Element.ALIGN_LEFT);
                    addDataCell(table, formatInt(num(page.get("views"))), tdFont, rowBg, Element.ALIGN_RIGHT);
                    addDataCell(table, formatInt(num(page.get("uniqueVisitors"))), tdFont, rowBg, Element.ALIGN_RIGHT);
                    addDataCell(table, formatInt(num(page.get("leads"))), tdFont, rowBg, Element.ALIGN_RIGHT);
                    addDataCell(table, String.format(Locale.US, "%.2f%%", dbl(page.get("conversionRate"))),
                            tdFont, rowBg, Element.ALIGN_RIGHT);
                }
            }

            document.add(table);
        } catch (DocumentException ex) {
            throw new IOException("Không thể khởi tạo file PDF", ex);
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
        out.flush();
    }

    private static final class FooterPageEvent extends PdfPageEventHelper {
        private final BaseFont baseFont;
        private final Font footerFont;
        private PdfTemplate totalTemplate;

        private FooterPageEvent(BaseFont baseFont) {
            this.baseFont = baseFont;
            this.footerFont = new Font(baseFont, 8f, Font.NORMAL, MUTED_TEXT);
        }

        @Override
        public void onOpenDocument(PdfWriter writer, Document document) {
            totalTemplate = writer.getDirectContent().createTemplate(32, 12);
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            float left = document.left();
            float right = document.right();
            float bottom = document.bottom() - 16f;

            ColumnText.showTextAligned(
                    cb, Element.ALIGN_LEFT,
                    new Phrase("landingstudio. — Báo cáo hệ thống", footerFont),
                    left, bottom, 0
            );

            String pagePrefix = "Trang " + writer.getPageNumber() + " / ";
            float prefixWidth = baseFont.getWidthPoint(pagePrefix, 8f);
            float textX = right - 18f;
            ColumnText.showTextAligned(
                    cb, Element.ALIGN_RIGHT,
                    new Phrase(pagePrefix, footerFont),
                    textX, bottom, 0
            );
            cb.addTemplate(totalTemplate, textX + 2f, bottom);
            if (prefixWidth < 0) {
                cb.addTemplate(totalTemplate, right, bottom);
            }
        }

        @Override
        public void onCloseDocument(PdfWriter writer, Document document) {
            ColumnText.showTextAligned(
                    totalTemplate, Element.ALIGN_LEFT,
                    new Phrase(String.valueOf(writer.getPageNumber() - 1), footerFont),
                    0, 0, 0
            );
        }
    }

    private static BaseFont loadUnicodeBaseFont(boolean bold) throws DocumentException, IOException {
        String[] fileCandidates = bold
                ? new String[]{
                    "C:\\Windows\\Fonts\\arialbd.ttf",
                    "C:\\Windows\\Fonts\\tahomabd.ttf",
                    "C:\\Windows\\Fonts\\segoeuib.ttf",
                    "C:\\Windows\\Fonts\\arial.ttf",
                    "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
                    "/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf"
                }
                : new String[]{
                    "C:\\Windows\\Fonts\\arial.ttf",
                    "C:\\Windows\\Fonts\\tahoma.ttf",
                    "C:\\Windows\\Fonts\\segoeui.ttf",
                    "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
                    "/usr/share/fonts/truetype/liberation/LiberationSans-Regular.ttf"
                };

        for (String path : fileCandidates) {
            if (Files.isRegularFile(Path.of(path))) {
                return BaseFont.createFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            }
        }

        String[] classpathCandidates = bold
                ? new String[]{"fonts/DejaVuSans-Bold.ttf", "fonts/Roboto-Bold.ttf", "fonts/DejaVuSans.ttf"}
                : new String[]{"fonts/DejaVuSans.ttf", "fonts/Roboto-Regular.ttf"};
        for (String cp : classpathCandidates) {
            try (InputStream in = ReportExportServlet.class.getClassLoader().getResourceAsStream(cp)) {
                if (in != null) {
                    byte[] fontBytes = in.readAllBytes();
                    return BaseFont.createFont(cp, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, fontBytes, null);
                }
            }
        }

        return BaseFont.createFont(bold ? BaseFont.HELVETICA_BOLD : BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
    }

    private String resolvePageDisplayLabel(List<Integer> scopedPageIds) throws SQLException {
        if (scopedPageIds != null && scopedPageIds.size() == 1) {
            String name = analyticsService.getPageDisplayName(scopedPageIds.get(0));
            if (name != null && !name.isBlank()) {
                return name.trim();
            }
            return "Page_" + scopedPageIds.get(0);
        }
        return "Tất cả Landing Page";
    }

    private static String buildExportFileName(String pageLabel, String typeLabel, String stamp, String format) {
        String slug = sanitizeFileSegment(pageLabel);
        return "BaoCao_" + slug + "_" + typeLabel + "_" + stamp + "." + format;
    }

    private static String sanitizeFileSegment(String input) {
        if (input == null || input.isBlank() || "Tất cả Landing Page".equalsIgnoreCase(input.trim())) {
            return "TatCaTrang";
        }
        String normalized = Normalizer.normalize(input.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .replaceAll("[^A-Za-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        return normalized.isEmpty() ? "LandingPage" : (normalized.length() > 40 ? normalized.substring(0, 40) : normalized);
    }

    private static void applyExportHeaders(HttpServletResponse resp, String format, String fileName) {
        if ("xlsx".equals(format)) {
            resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        } else {
            resp.setContentType("application/pdf");
        }
        String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
        resp.setHeader("Content-Disposition",
                "attachment; filename=\"" + fileName + "\"; filename*=UTF-8''" + encoded);
        resp.setHeader("Cache-Control", "no-store");
    }

    private static String buildExporterDisplay(HttpSession session) {
        Object fullObj = session.getAttribute("authFullName");
        Object userObj = session.getAttribute("authUsername");
        String full = fullObj != null ? fullObj.toString() : "";
        String user = userObj != null ? userObj.toString() : "";
        if (!full.isBlank() && !user.isBlank() && !full.equals(user)) {
            return full + " (" + user + ")";
        }
        return !full.isBlank() ? full : (!user.isBlank() ? user : "System User");
    }

    private static String buildLeadFilterSummary(LeadFilter f) {
        List<String> parts = new ArrayList<>();
        if (f.allTime) {
            parts.add("Thời gian: Toàn thời gian");
        } else if (f.fromDate != null && f.toDate != null) {
            parts.add("Từ ngày " + DATE_VN_FMT.format(f.fromDate) + " đến " + DATE_VN_FMT.format(f.toDate));
        }
        if (f.utmSource != null && !f.utmSource.isBlank() && !"ALL".equalsIgnoreCase(f.utmSource)) {
            parts.add("Nguồn: " + f.utmSource.trim());
        }
        if (f.utmCampaign != null && !f.utmCampaign.isBlank()) {
            parts.add("Chiến dịch: " + f.utmCampaign.trim());
        }
        if (f.status != null && !f.status.isBlank() && !"ALL".equalsIgnoreCase(f.status)) {
            parts.add("Trạng thái: " + translateLeadStatus(f.status));
        }
        if (f.keyword != null && !f.keyword.isBlank()) {
            parts.add("Từ khóa: \"" + f.keyword.trim() + "\"");
        }
        return String.join(" | ", parts);
    }

    private static String buildTrafficFilterSummary(TrafficFilter f) {
        List<String> parts = new ArrayList<>();
        if (f.allTime) {
            parts.add("Thời gian: Toàn thời gian");
        } else if (f.fromDate != null && f.toDate != null) {
            parts.add("Từ ngày " + DATE_VN_FMT.format(f.fromDate) + " đến " + DATE_VN_FMT.format(f.toDate));
        }
        if (f.utmSource != null && !f.utmSource.isBlank() && !"ALL".equalsIgnoreCase(f.utmSource)) {
            parts.add("Nguồn: " + f.utmSource.trim());
        }
        if (f.utmMedium != null && !f.utmMedium.isBlank()) {
            parts.add("Medium: " + f.utmMedium.trim());
        }
        if (f.utmCampaign != null && !f.utmCampaign.isBlank()) {
            parts.add("Chiến dịch: " + f.utmCampaign.trim());
        }
        if (f.deviceType != null && !f.deviceType.isBlank() && !"ALL".equalsIgnoreCase(f.deviceType)) {
            parts.add("Thiết bị: " + f.deviceType.trim().toUpperCase(Locale.ROOT));
        }
        if (f.keyword != null && !f.keyword.isBlank()) {
            parts.add("Từ khóa: \"" + f.keyword.trim() + "\"");
        }
        return String.join(" | ", parts);
    }

    private static void addKpiCell(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell cell = new PdfPCell();
        cell.setBorderColor(BORDER_GRAY);
        cell.setBorderWidth(0.75f);
        cell.setBackgroundColor(Color.WHITE);
        cell.setPadding(8f);

        Paragraph pLabel = new Paragraph(label, labelFont);
        pLabel.setSpacingAfter(3f);
        Paragraph pValue = new Paragraph(value, valueFont);
        cell.addElement(pLabel);
        cell.addElement(pValue);
        table.addCell(cell);
    }

    private static void addDataCell(PdfPTable table, String text, Font font, Color bg, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bg);
        cell.setBorderColor(BORDER_GRAY);
        cell.setBorderWidth(0.5f);
        cell.setPadding(5.5f);
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBorder(Rectangle.BOX);
        table.addCell(cell);
    }

    private static XSSFCellStyle createTitleStyle(XSSFWorkbook wb) {
        XSSFCellStyle style = wb.createCellStyle();
        XSSFFont font = wb.createFont();
        font.setFontName("Arial");
        font.setFontHeightInPoints((short) 14);
        font.setBold(true);
        font.setColor(new XSSFColor(new byte[]{23, 43, 77}, null));
        style.setFont(font);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private static XSSFCellStyle createMetaStyle(XSSFWorkbook wb) {
        XSSFCellStyle style = wb.createCellStyle();
        XSSFFont font = wb.createFont();
        font.setFontName("Arial");
        font.setFontHeightInPoints((short) 10);
        font.setColor(new XSSFColor(new byte[]{94, 108, (byte) 132}, null));
        style.setFont(font);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private static XSSFCellStyle createDarkHeaderStyle(XSSFWorkbook wb, HorizontalAlignment align) {
        XSSFCellStyle style = wb.createCellStyle();
        XSSFFont font = wb.createFont();
        font.setFontName("Arial");
        font.setFontHeightInPoints((short) 10);
        font.setBold(true);
        font.setColor(new XSSFColor(new byte[]{(byte) 255, (byte) 255, (byte) 255}, null));
        style.setFont(font);
        style.setFillForegroundColor(new XSSFColor(new byte[]{23, 43, 77}, null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(align);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        applyThinBorder(style);
        return style;
    }

    private static XSSFCellStyle createHeaderStyle(XSSFWorkbook wb, HorizontalAlignment align) {
        XSSFCellStyle style = wb.createCellStyle();
        XSSFFont font = wb.createFont();
        font.setFontName("Arial");
        font.setFontHeightInPoints((short) 10);
        font.setBold(true);
        font.setColor(new XSSFColor(new byte[]{(byte) 255, (byte) 255, (byte) 255}, null));
        style.setFont(font);
        style.setFillForegroundColor(new XSSFColor(new byte[]{12, 102, (byte) 228}, null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(align);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        applyThinBorder(style);
        return style;
    }

    private static XSSFCellStyle createBodyStyle(XSSFWorkbook wb, HorizontalAlignment align, short dataFormat) {
        XSSFCellStyle style = wb.createCellStyle();
        XSSFFont font = wb.createFont();
        font.setFontName("Arial");
        font.setFontHeightInPoints((short) 10);
        font.setColor(new XSSFColor(new byte[]{23, 43, 77}, null));
        style.setFont(font);
        style.setAlignment(align);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        if (dataFormat > 0) {
            style.setDataFormat(dataFormat);
        }
        applyThinBorder(style);
        return style;
    }

    private static XSSFCellStyle createTotalStyle(XSSFWorkbook wb, HorizontalAlignment align, short dataFormat) {
        XSSFCellStyle style = createBodyStyle(wb, align, dataFormat);
        XSSFFont font = wb.createFont();
        font.setFontName("Arial");
        font.setFontHeightInPoints((short) 10);
        font.setBold(true);
        font.setColor(new XSSFColor(new byte[]{23, 43, 77}, null));
        style.setFont(font);
        style.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 245, (byte) 246, (byte) 247}, null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private static void applyThinBorder(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        if (style instanceof XSSFCellStyle xs) {
            XSSFColor borderColor = new XSSFColor(new byte[]{(byte) 223, (byte) 225, (byte) 230}, null);
            xs.setTopBorderColor(borderColor);
            xs.setBottomBorderColor(borderColor);
            xs.setLeftBorderColor(borderColor);
            xs.setRightBorderColor(borderColor);
        }
    }

    private static void autoSizeColumnsSafely(XSSFSheet sheet, int count) {
        for (int i = 0; i < count; i++) {
            try {
                sheet.autoSizeColumn(i);
                int width = Math.min(sheet.getColumnWidth(i) + 1024, 16_000);
                sheet.setColumnWidth(i, Math.max(width, 3000));
            } catch (Throwable ex) {
                sheet.setColumnWidth(i, 4800);
            }
        }
    }

    private static void createStringCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }

    private static void createNumberCell(Row row, int col, double value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private static String buildFilterSummaryText(Map<String, Object> filters) {
        String from = str(filters.get("fromDate"), "");
        String to = str(filters.get("toDate"), "");
        String utm = str(filters.get("utmSource"), "ALL");
        Object clientId = filters.get("clientId");
        String scope = clientId == null ? "Tất cả Landing Page" : "Landing Page #" + clientId;
        String utmLabel = "ALL".equalsIgnoreCase(utm) ? "Tất cả nguồn" : utm;
        return "Khoảng thời gian: " + from + " đến " + to + "   |   Phạm vi: " + scope + "   |   Nguồn UTM: " + utmLabel;
    }

    private static String translateClientStatus(String status) {
        return "PAUSED".equalsIgnoreCase(status) ? "Tạm dừng" : "Đang chạy";
    }

    private static String translateLeadStatus(String status) {
        if (status == null) {
            return "Mới";
        }
        return switch (status.toUpperCase(Locale.ROOT)) {
            case "CONTACTED" -> "Đã gọi";
            case "CONVERTED" -> "Đã chuyển đổi";
            case "QUALIFIED" -> "Chốt đơn";
            case "CANCELLED" -> "Đã hủy";
            case "SPAM" -> "Spam";
            default -> "Mới";
        };
    }

    private static String translateFinanceCategory(String cat) {
        if (cat == null) return "Khác";
        return switch (cat.toUpperCase(Locale.ROOT)) {
            case "DEPOSIT" -> "Tiền cọc dự án";
            case "FINAL_PAYMENT" -> "Tất toán dự án";
            case "MAINTENANCE" -> "Phí bảo trì / Hosting";
            case "UPSELL" -> "Nâng cấp / Upsell";
            case "OTHER_INCOME" -> "Thu khác";
            case "HOSTING_DOMAIN" -> "Hosting, VPS & Domain";
            case "TOOLS_AI" -> "Công cụ, AI & License";
            case "ADS" -> "Chạy quảng cáo";
            case "OUTSOURCE" -> "Thuê ngoài / CTV";
            case "OFFICE_TAX" -> "Thuế & Chi phí vận hành";
            case "OTHER_EXPENSE" -> "Chi khác";
            default -> cat;
        };
    }

    private static String translatePaymentMethod(String method) {
        if (method == null) return "Chuyển khoản";
        return switch (method.toUpperCase(Locale.ROOT)) {
            case "CASH" -> "Tiền mặt";
            case "MOMO_EWALLET" -> "MoMo / Ví điện tử";
            case "CARD" -> "Thẻ";
            case "OTHER" -> "Khác";
            default -> "Chuyển khoản";
        };
    }

    private static String translateProjectStage(String stage) {
        if (stage == null) return "Mới nhận";
        return switch (stage.toUpperCase(Locale.ROOT)) {
            case "BRIEFING" -> "Lấy brief";
            case "DESIGN" -> "Thiết kế UI";
            case "DEV" -> "Code & Tích hợp";
            case "REVIEW" -> "Khách duyệt";
            case "LAUNCHED" -> "Đã bàn giao";
            case "MAINTENANCE" -> "Đang bảo trì";
            case "CANCELLED" -> "Đã hủy";
            default -> "Mới nhận";
        };
    }

    private static String translatePaymentStatus(String status) {
        if (status == null) return "Chưa cọc";
        return switch (status.toUpperCase(Locale.ROOT)) {
            case "PAID" -> "Đã thu đủ";
            case "PARTIAL" -> "Đã cọc một phần";
            case "ZERO" -> "0đ";
            default -> "Chưa cọc";
        };
    }

    private static String safeUpper(String s) {
        return s == null ? "" : s.toUpperCase(Locale.ROOT);
    }

    private static String formatInt(long val) {
        return String.format(Locale.US, "%,d", val);
    }

    private static void writeJsonError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resp.setContentType("application/json;charset=UTF-8");
        try (PrintWriter out = resp.getWriter()) {
            out.write("{\"success\":false,\"ok\":false,\"message\":\""
                    + message.replace("\\", "\\\\").replace("\"", "\\\"") + "\"}");
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asMap(Object obj) {
        return obj instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of();
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> asList(Object obj) {
        return obj instanceof List<?> l ? (List<Map<String, Object>>) l : List.of();
    }

    private static String str(Object val) {
        return val == null ? "" : val.toString();
    }

    private static String str(Object val, String fallback) {
        if (val == null) {
            return fallback;
        }
        String s = val.toString().trim();
        return s.isEmpty() ? fallback : s;
    }

    private static long num(Object val) {
        return val instanceof Number n ? n.longValue() : 0L;
    }

    private static double dbl(Object val) {
        return val instanceof Number n ? n.doubleValue() : 0.0;
    }
}
