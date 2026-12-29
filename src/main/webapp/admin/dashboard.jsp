<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.google.gson.Gson" %>
<%@ page import="java.util.Collections" %>
<%@ page import="java.util.LinkedHashMap" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%
    String ctx = request.getContextPath();
    String authRole = (session != null && session.getAttribute("authRole") != null)
            ? session.getAttribute("authRole").toString()
            : "CLIENT";
    boolean isAdmin = "ADMIN".equalsIgnoreCase(authRole);
    String userName = (session != null && session.getAttribute("authUsername") != null)
            ? session.getAttribute("authUsername").toString()
            : "";
    String fullName = (session != null && session.getAttribute("authFullName") != null)
            ? session.getAttribute("authFullName").toString()
            : (isAdmin ? "Quản trị viên" : "Khách hàng");
    Object allowedAttr = session != null ? session.getAttribute("allowedPageIds") : null;
    List<?> allowedPageIds = (allowedAttr instanceof List) ? (List<?>) allowedAttr : Collections.emptyList();

    Map<String, Object> authBootstrap = new LinkedHashMap<>();
    authBootstrap.put("role", authRole);
    authBootstrap.put("isAdmin", isAdmin);
    authBootstrap.put("username", userName);
    authBootstrap.put("fullName", fullName);
    authBootstrap.put("allowedPageIds", allowedPageIds);
    String authJson = new Gson().toJson(authBootstrap);
%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>landingstudio. — <%= isAdmin ? "Admin Cockpit" : "Client Portal" %></title>
    <link rel="icon" type="image/svg+xml" href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 64 64'%3E%3Crect width='64' height='64' rx='16' fill='%23FFFFFF' stroke='%23DFE1E6' stroke-width='2'/%3E%3Ctext x='50%25' y='54%25' dominant-baseline='middle' text-anchor='middle' font-family='Plus Jakarta Sans,Inter,sans-serif' font-size='28' letter-spacing='-1'%3E%3Ctspan font-weight='700' fill='%230C66E4'%3El%3C/tspan%3E%3Ctspan font-weight='400' fill='%23172B4D'%3Es.%3C/tspan%3E%3C/text%3E%3C/svg%3E">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&family=Plus+Jakarta+Sans:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/admin.generated.css?v=20261225-tw4">
    <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
    <style>
        body {
            font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
            background-color: #F5F6F7;
            color: #172B4D;
        }
        .brand-wordmark {
            font-family: 'Plus Jakarta Sans', 'Inter', sans-serif;
        }
        .tabular-nums {
            font-variant-numeric: tabular-nums;
        }
        .fiori-tab-btn {
            position: relative;
            height: 44px;
            display: inline-flex;
            align-items: center;
            padding: 0 14px;
            font-size: 13px;
            font-weight: 500;
            color: #5E6C84;
            border-bottom: 2px solid transparent;
            transition: color 0.15s ease, border-color 0.15s ease;
            white-space: nowrap;
        }
        .fiori-tab-btn:hover {
            color: #172B4D;
        }
        .fiori-tab-btn.active {
            color: #0C66E4;
            font-weight: 600;
            border-bottom-color: #0C66E4;
        }
        .no-scrollbar {
            -ms-overflow-style: none;
            scrollbar-width: none;
        }
        .no-scrollbar::-webkit-scrollbar {
            display: none;
        }
        .sort-th {
            cursor: pointer;
            user-select: none;
        }
        .sort-th:hover {
            color: #0C66E4;
        }
    </style>
</head>
<body class="min-h-screen antialiased" data-role="<%= authRole %>">
    <!-- SAP Fiori Shell Bar (2-Tier Header + Tab Bar) -->
    <header class="sticky top-0 z-30 bg-white border-b border-[#E5E7EB]">
        <div class="border-b border-[#EBECF0]">
            <div class="max-w-[1440px] mx-auto h-14 px-4 sm:px-6 flex items-center justify-between gap-4">
                <div class="flex items-center gap-2.5 min-w-0">
                    <a href="<%= ctx %>/<%= isAdmin ? "admin/dashboard" : "admin/client-portal" %>" class="brand-wordmark inline-flex items-center gap-2 select-none group shrink-0">
                        <span class="w-8 h-8 rounded-lg bg-white border border-[#DFE1E6] shadow-[0_1px_2px_rgba(23,43,77,0.05)] inline-flex items-center justify-center text-[14px] tracking-[-0.04em] leading-none shrink-0 group-hover:border-[#0C66E4]/40 transition-colors">
                            <span class="font-bold text-[#0C66E4]">l</span><span class="font-normal text-[#172B4D]">s.</span>
                        </span>
                        <span class="inline-flex items-baseline text-[19px] tracking-[-0.035em] leading-none">
                            <span class="font-bold text-[#0C66E4] group-hover:text-[#0055CC] transition-colors">landing</span><span class="font-normal text-[#172B4D]">studio.</span>
                        </span>
                    </a>
                    <span class="hidden sm:inline-block h-4 w-px bg-[#DFE1E6] shrink-0"></span>
                    <span class="hidden sm:inline-block text-[12px] font-medium text-[#5E6C84] shrink-0">
                        <%= isAdmin ? "Admin Cockpit" : "Client Portal" %>
                    </span>
                    <% if (!isAdmin) { %>
                    <span id="headerClientPagePill" class="hidden md:inline-flex items-center px-2 py-0.5 rounded bg-[#EBF3FF] text-[#0C66E4] border border-[#BFD7F7] text-[11px] font-medium max-w-[220px] truncate">
                        Đang tải trang...
                    </span>
                    <% } %>
                </div>

                <div class="flex items-center gap-2 sm:gap-2.5 shrink-0">
                    <button
                        type="button"
                        id="realtimePillBtn"
                        class="hidden sm:inline-flex items-center gap-1.5 h-8 px-2.5 rounded-md border border-[#C5E2CE] bg-[#EBF5EE] hover:bg-[#DCEEE2] text-[12px] font-medium text-[#107E3E] tabular-nums transition-colors"
                        title="Đẩy dữ liệu thời gian thực (SSE) - Số người đang xem trang trong 5 phút gần nhất"
                    >
                        <span id="sseStatusDot" class="w-2 h-2 rounded-full bg-[#107E3E] animate-pulse"></span>
                        <span><span id="sseModeLabel">Live</span> • Online: <strong id="realtimeActiveCount">0</strong></span>
                    </button>
                    <div class="hidden md:inline-flex items-center gap-2 text-[13px] text-[#44546F] pr-1">
                        <span class="w-2 h-2 rounded-full <%= isAdmin ? "bg-[#0C66E4]" : "bg-[#107E3E]" %>"></span>
                        <span class="font-medium text-[#172B4D] max-w-[260px] truncate" id="shellFullName"></span>
                        <span class="px-1.5 py-0.5 rounded text-[10px] font-semibold uppercase tracking-wider border <%= isAdmin ? "bg-[#EBF3FF] text-[#0C66E4] border-[#BFD7F7]" : "bg-[#EBF5EE] text-[#107E3E] border-[#C5E2CE]" %>">
                            <%= authRole %>
                        </span>
                    </div>
                    <% if (isAdmin) { %>
                    <button
                        type="button"
                        id="syncLeadPoolBtn"
                        class="h-8 px-2.5 sm:px-3 inline-flex items-center gap-1.5 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] hover:border-[#0C66E4]/50 text-[12px] font-medium text-[#172B4D] transition-colors disabled:opacity-60"
                        title="Kéo toàn bộ lead đang chờ trong Cloudflare Lead Pool về database (giữ nguyên giờ gốc, không gửi trùng tin cho khách)"
                    >
                        <span id="syncLeadPoolLabel">Đồng bộ Pool</span>
                        <span id="leadPoolBadge" class="hidden px-1.5 py-0.5 rounded-full text-[10px] font-semibold bg-[#0C66E4] text-white tabular-nums leading-none">0</span>
                    </button>
                    <button
                        type="button"
                        id="openPortfolioEditorBtn"
                        class="h-8 px-2.5 sm:px-3 inline-flex items-center gap-1 rounded-md border border-[#BFD7F7] bg-[#EBF3FF] hover:bg-[#DCEBFF] text-[12px] font-medium text-[#0C66E4] transition-colors"
                        title="Mở trang Portfolio &amp; Trình chỉnh sửa CV động"
                    >
                        <span>Portfolio &amp; CV ↗</span>
                    </button>
                    <% } %>
                    <button
                        type="button"
                        id="openChangePasswordBtn"
                        class="h-8 px-2.5 sm:px-3 inline-flex items-center rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#172B4D] transition-colors"
                    >
                        Đổi mật khẩu
                    </button>
                    <button
                        type="button"
                        id="logoutBtn"
                        class="h-8 px-2.5 sm:px-3 inline-flex items-center rounded-md border border-[#DFE1E6] bg-white hover:bg-[#FDECEE] hover:border-[#F5C2C7] hover:text-[#B00020] text-[12px] font-medium text-[#172B4D] transition-colors"
                    >
                        Đăng xuất
                    </button>
                </div>
            </div>
        </div>

        <div class="max-w-[1440px] mx-auto px-4 sm:px-6">
            <nav class="flex items-center gap-1 sm:gap-2 overflow-x-auto no-scrollbar" aria-label="Điều hướng">
                <button type="button" data-tab="overview" class="fiori-tab-btn active">
                    01. Thống kê &amp; Traffic
                </button>
                <button type="button" data-tab="leads" id="navTabLeadsBtn" class="fiori-tab-btn">
                    02. Danh sách Leads
                </button>
                <% if (isAdmin) { %>
                <button type="button" data-tab="clients" class="fiori-tab-btn">
                    03. Quản lý Landing Pages
                </button>
                <button type="button" data-tab="packages" class="fiori-tab-btn">
                    04. Bảng giá &amp; Bảo trì
                </button>
                <button type="button" data-tab="users" class="fiori-tab-btn">
                    05. Quản lý Tài khoản
                </button>
                <button type="button" data-tab="finance" class="fiori-tab-btn">
                    06. Dự án &amp; Dòng tiền
                </button>
                <% } %>
            </nav>
        </div>
    </header>

    <!-- Main Content Container -->
    <main class="max-w-[1440px] mx-auto px-4 sm:px-6 py-6 space-y-5">
        <!-- Dynamic Page Header -->
        <section class="flex flex-col md:flex-row md:items-center md:justify-between gap-3">
            <div>
                <div class="flex flex-wrap items-center gap-2.5">
                    <h1 id="pageTitle" class="text-[20px] font-semibold text-[#172B4D] tracking-tight">
                        Thống kê Traffic &amp; Hiệu suất Chuyển đổi
                    </h1>
                    <span id="activePageBadge" class="hidden inline-flex items-center px-2.5 py-0.5 rounded-full text-[12px] font-medium bg-[#EBF3FF] text-[#0C66E4] border border-[#BFD7F7]"></span>
                </div>
                <p id="pageSubtitle" class="text-[13px] text-[#5E6C84] mt-0.5">
                    Theo dõi lưu lượng truy cập, khách duy nhất và tỷ lệ chốt đơn theo từng Landing Page.
                </p>
            </div>
            <div id="analyticsExportActions" class="flex flex-wrap items-center gap-2 shrink-0">
                <button
                    type="button"
                    id="exportOverviewExcelBtn"
                    class="h-9 px-3.5 inline-flex items-center gap-1.5 rounded-md border border-[#0C66E4]/30 bg-[#EBF3FF] hover:bg-[#DCEBFF] text-[13px] font-medium text-[#0C66E4] transition-colors"
                >
                    <span>Báo cáo Tổng hợp (.xlsx)</span>
                </button>
                <button
                    type="button"
                    id="exportExcelBtn"
                    class="h-9 px-3.5 inline-flex items-center gap-1.5 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F8F9FA] text-[13px] font-medium text-[#172B4D] transition-colors"
                >
                    <span>Xuất Excel (.xlsx)</span>
                </button>
                <button
                    type="button"
                    id="exportPdfBtn"
                    class="h-9 px-3.5 inline-flex items-center gap-1.5 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F8F9FA] text-[13px] font-medium text-[#172B4D] transition-colors"
                >
                    <span>Xuất PDF</span>
                </button>
            </div>
        </section>

        <!-- SAP Fiori Shared Filter Bar (Overview & Leads) -->
        <section id="analyticsFilterBar" class="bg-white border border-[#DFE1E6] rounded-lg p-4 space-y-3">
            <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-12 gap-3 items-end">
                <div class="lg:col-span-3">
                    <label for="filterClientId" class="block text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mb-1">
                        Trang Landing Page
                    </label>
                    <select
                        id="filterClientId"
                        class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] text-[#172B4D] focus:outline-none focus:border-[#0C66E4]"
                    >
                        <% if (isAdmin) { %>
                        <option value="ALL">Tất cả Landing Pages</option>
                        <% } %>
                    </select>
                </div>

                <div class="lg:col-span-2">
                    <label for="filterFromDate" class="block text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mb-1">
                        Từ ngày
                    </label>
                    <input
                        type="date"
                        id="filterFromDate"
                        class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] text-[#172B4D] tabular-nums focus:outline-none focus:border-[#0C66E4]"
                    >
                </div>

                <div class="lg:col-span-2">
                    <label for="filterToDate" class="block text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mb-1">
                        Đến ngày
                    </label>
                    <input
                        type="date"
                        id="filterToDate"
                        class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] text-[#172B4D] tabular-nums focus:outline-none focus:border-[#0C66E4]"
                    >
                </div>

                <div class="lg:col-span-2">
                    <label for="filterUtmSource" class="block text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mb-1">
                        Nguồn Traffic (UTM)
                    </label>
                    <select
                        id="filterUtmSource"
                        class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] text-[#172B4D] focus:outline-none focus:border-[#0C66E4]"
                    >
                        <option value="ALL">Tất cả nguồn</option>
                        <option value="FACEBOOK">Facebook</option>
                        <option value="GOOGLE">Google</option>
                        <option value="TIKTOK">TikTok</option>
                        <option value="DIRECT">Direct</option>
                        <option value="OTHER">Khác</option>
                    </select>
                </div>

                <div class="lg:col-span-3 flex items-center justify-end gap-2">
                    <button
                        type="button"
                        id="resetFilterBtn"
                        class="h-9 px-3 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[13px] font-medium text-[#44546F] transition-colors"
                    >
                        Đặt lại bộ lọc
                    </button>
                    <button
                        type="button"
                        id="applyFilterBtn"
                        class="h-9 px-4 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[13px] font-medium transition-colors"
                    >
                        Áp dụng lọc
                    </button>
                </div>
            </div>

            <!-- Quick Date Presets -->
            <div class="pt-2.5 border-t border-[#EBECF0] flex flex-wrap items-center justify-between gap-2">
                <div class="flex flex-wrap items-center gap-1.5">
                    <span class="text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mr-1">Chọn nhanh:</span>
                    <button type="button" data-range="today" class="preset-range-btn h-7 px-2.5 rounded border border-[#DFE1E6] bg-[#F8F9FA] hover:bg-white text-[12px] font-medium text-[#44546F] transition-colors">Hôm nay</button>
                    <button type="button" data-range="yesterday" class="preset-range-btn h-7 px-2.5 rounded border border-[#DFE1E6] bg-[#F8F9FA] hover:bg-white text-[12px] font-medium text-[#44546F] transition-colors">Hôm qua</button>
                    <button type="button" data-range="7" class="preset-range-btn h-7 px-2.5 rounded border border-[#DFE1E6] bg-[#F8F9FA] hover:bg-white text-[12px] font-medium text-[#44546F] transition-colors">7 ngày qua</button>
                    <button type="button" data-range="30" class="preset-range-btn h-7 px-2.5 rounded border border-[#0C66E4]/30 bg-white text-[12px] font-medium text-[#0C66E4] transition-colors">30 ngày qua</button>
                    <button type="button" data-range="month" class="preset-range-btn h-7 px-2.5 rounded border border-[#DFE1E6] bg-[#F8F9FA] hover:bg-white text-[12px] font-medium text-[#44546F] transition-colors">Tháng này</button>
                    <button type="button" data-range="all" class="preset-range-btn h-7 px-2.5 rounded border border-[#DFE1E6] bg-[#F8F9FA] hover:bg-white text-[12px] font-medium text-[#44546F] transition-colors">Toàn thời gian</button>
                </div>
                <span id="activeRangeSummary" class="text-[12px] text-[#5E6C84] tabular-nums"></span>
            </div>
        </section>

        <!-- TAB 01: Thống kê & Traffic -->
        <section id="tab-overview" class="tab-panel space-y-5">
            <!-- 6 Analytical KPI Tiles (Traffic + GA4 Engagement + Leads/ROI/SLA) -->
            <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                <div class="bg-white border border-[#DFE1E6] rounded-lg p-5">
                    <div class="flex items-center justify-between gap-2">
                        <div class="text-[12px] font-medium text-[#5E6C84]">Tổng lượt truy cập (Pageviews)</div>
                        <span id="kpiViewsDelta" class="hidden text-[11px] font-medium px-1.5 py-0.5 rounded tabular-nums"></span>
                    </div>
                    <div id="kpiTotalViews" class="mt-2 text-[28px] font-semibold text-[#172B4D] tabular-nums leading-none">0</div>
                    <div class="mt-2 text-[12px] text-[#5E6C84] tabular-nums">
                        Bấm nút CTA: <span id="kpiCtaClicks" class="font-medium text-[#172B4D]">0</span>
                    </div>
                </div>

                <div class="bg-white border border-[#DFE1E6] rounded-lg p-5">
                    <div class="flex items-center justify-between gap-2">
                        <div class="text-[12px] font-medium text-[#5E6C84]">Khách duy nhất (Unique)</div>
                        <span id="kpiVisitorsDelta" class="hidden text-[11px] font-medium px-1.5 py-0.5 rounded tabular-nums"></span>
                    </div>
                    <div id="kpiUniqueVisitors" class="mt-2 text-[28px] font-semibold text-[#0C66E4] tabular-nums leading-none">0</div>
                    <div id="kpiNewReturningLine" class="mt-2 text-[12px] text-[#5E6C84] tabular-nums">Tính theo thiết bị &amp; phiên</div>
                </div>

                <div class="bg-white border border-[#DFE1E6] rounded-lg p-5">
                    <div class="flex items-center justify-between gap-2">
                        <div class="text-[12px] font-medium text-[#5E6C84]">Tỷ lệ tương tác (GA4 Engaged)</div>
                        <span id="kpiEngagedDelta" class="hidden text-[11px] font-medium px-1.5 py-0.5 rounded tabular-nums"></span>
                    </div>
                    <div id="kpiEngagedRate" class="mt-2 text-[28px] font-semibold text-[#172B4D] tabular-nums leading-none">0.00%</div>
                    <div id="kpiAvgTimeScrollLine" class="mt-2 text-[12px] text-[#5E6C84] tabular-nums">Đọc TB: 0s • Cuộn TB: 0%</div>
                </div>

                <div class="bg-white border border-[#DFE1E6] rounded-lg p-5">
                    <div class="flex items-center justify-between gap-2">
                        <div id="kpiLeadsCardTitle" class="text-[12px] font-medium text-[#5E6C84]">Tổng Leads &amp; Chuyển đổi</div>
                        <span id="kpiLeadsDelta" class="hidden text-[11px] font-medium px-1.5 py-0.5 rounded tabular-nums"></span>
                    </div>
                    <div class="mt-2 flex items-baseline gap-2.5">
                        <span id="kpiTotalLeads" class="text-[28px] font-semibold text-[#107E3E] tabular-nums leading-none">0</span>
                        <span id="kpiCrWrap" class="text-[13px] font-medium text-[#172B4D] tabular-nums"><span id="kpiCrLabel">CR</span>: <span id="kpiConversionRate">0.00%</span></span>
                    </div>
                    <div id="kpiFormCompLine" class="mt-2 text-[12px] text-[#5E6C84] tabular-nums">Hoàn tất Form: 0.00%</div>
                </div>

                <div class="bg-white border border-[#DFE1E6] rounded-lg p-5">
                    <div class="flex items-center justify-between gap-2">
                        <div id="kpiRevenueCardTitle" class="text-[12px] font-medium text-[#5E6C84]">Doanh thu chốt ghi nhận</div>
                        <span id="kpiRevenueDelta" class="hidden text-[11px] font-medium px-1.5 py-0.5 rounded tabular-nums"></span>
                    </div>
                    <div id="kpiTotalRevenue" class="mt-2 text-[28px] font-semibold text-[#172B4D] tabular-nums leading-none">0đ</div>
                    <div id="kpiConvertedCloseLine" class="mt-2 text-[12px] text-[#5E6C84] tabular-nums">Chốt: 0 đơn • Tỷ lệ chốt: 0.00%</div>
                </div>

                <div class="bg-white border border-[#DFE1E6] rounded-lg p-5">
                    <div class="flex items-center justify-between gap-2">
                        <div id="kpiSlaCardTitle" class="text-[12px] font-medium text-[#5E6C84]">Tốc độ gọi (SLA) &amp; Hiệu quả Ads</div>
                        <span id="kpiOverdueBadge" class="hidden text-[11px] font-semibold px-2 py-0.5 rounded bg-[#FDECEE] text-[#B00020] border border-[#F5C2C7] tabular-nums"></span>
                    </div>
                    <div id="kpiAvgResponseTime" class="mt-2 text-[28px] font-semibold text-[#172B4D] tabular-nums leading-none">—</div>
                    <div id="kpiAdRoiLine" class="mt-2 text-[12px] text-[#5E6C84] tabular-nums">Chưa có chi phí Ads</div>
                </div>
            </div>

            <!-- Realtime Live Activity Push Feed (SSE) -->
            <div id="liveStreamCard" class="bg-white border border-[#DFE1E6] rounded-lg overflow-hidden">
                <div class="px-5 py-3 border-b border-[#EBECF0] flex flex-wrap items-center justify-between gap-2">
                    <div class="flex items-center gap-2.5">
                        <span id="liveFeedDot" class="w-2 h-2 rounded-full bg-[#107E3E] animate-pulse"></span>
                        <h2 class="text-[13.5px] font-semibold text-[#172B4D]">Luồng sự kiện trực tiếp (Realtime Stream)</h2>
                        <span id="liveStreamStatus" class="px-2 py-0.5 rounded bg-[#EBF5EE] text-[#107E3E] border border-[#C5E2CE] text-[11px] font-medium">Đang kết nối SSE...</span>
                    </div>
                    <button type="button" id="clearLiveFeedBtn" class="h-7 px-2.5 rounded border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[11.5px] font-medium text-[#5E6C84]">
                        Làm mới luồng
                    </button>
                </div>
                <div id="liveEventFeed" class="divide-y divide-[#EBECF0] max-h-[168px] overflow-y-auto text-[12px]">
                    <div class="px-5 py-4 text-[#5E6C84]">Đang lắng nghe tương tác &amp; Lead mới theo thời gian thực...</div>
                </div>
            </div>

            <!-- Charts Grid -->
            <div class="grid grid-cols-1 lg:grid-cols-12 gap-4">
                <div class="lg:col-span-8 bg-white border border-[#DFE1E6] rounded-lg p-5">
                    <div class="flex items-center justify-between mb-4">
                        <div>
                            <h2 id="dailyTrendTitle" class="text-[14px] font-semibold text-[#172B4D]">Xu hướng Traffic &amp; Leads theo ngày</h2>
                            <p id="dailyTrendSubtitle" class="text-[12px] text-[#5E6C84]">Đối chiếu lượt truy cập và số lượng khách đăng ký mỗi ngày</p>
                        </div>
                        <div class="flex items-center gap-4 text-[12px] text-[#5E6C84]">
                            <span class="inline-flex items-center gap-1.5">
                                <span class="w-2.5 h-0.5 bg-[#0C66E4]"></span> Lượt xem
                            </span>
                            <span id="dailyTrendSecondaryLegend" class="inline-flex items-center gap-1.5">
                                <span class="w-2.5 h-0.5 bg-[#107E3E]"></span> Leads
                            </span>
                        </div>
                    </div>
                    <div class="h-[260px] relative">
                        <canvas id="dailyTrendChart"></canvas>
                    </div>
                </div>

                <div class="lg:col-span-4 bg-white border border-[#DFE1E6] rounded-lg p-5 flex flex-col">
                    <div class="mb-4">
                        <h2 class="text-[14px] font-semibold text-[#172B4D]">Tỷ trọng nguồn Traffic</h2>
                        <p class="text-[12px] text-[#5E6C84]">Phân bổ lượt truy cập theo kênh quảng cáo</p>
                    </div>
                    <div class="h-[165px] relative flex items-center justify-center">
                        <canvas id="utmSourceChart"></canvas>
                    </div>
                    <div id="utmLegendList" class="mt-4 pt-3 border-t border-[#EBECF0] space-y-1.5 text-[12px]"></div>
                </div>
            </div>

            <!-- Conversion Funnel & Section Drop-off -->
            <div class="grid grid-cols-1 lg:grid-cols-12 gap-4">
                <div class="lg:col-span-6 bg-white border border-[#DFE1E6] rounded-lg p-5">
                    <div class="mb-4">
                        <h2 id="conversionFunnelTitle" class="text-[14px] font-semibold text-[#172B4D]">Phễu chuyển đổi Landing Page</h2>
                        <p id="conversionFunnelSubtitle" class="text-[12px] text-[#5E6C84]">Hành trình từ phiên truy cập → đọc sâu → điền form → chốt đơn</p>
                    </div>
                    <div id="conversionFunnelList" class="space-y-3 text-[13px]"></div>
                </div>

                <div class="lg:col-span-6 bg-white border border-[#DFE1E6] rounded-lg p-5">
                    <div class="mb-4">
                        <h2 class="text-[14px] font-semibold text-[#172B4D]">Phễu rớt khách theo từng Mục (Section Funnel)</h2>
                        <p class="text-[12px] text-[#5E6C84]">Tỷ lệ phiên đọc qua từng section giúp phát hiện điểm nghẽn chuyển đổi</p>
                    </div>
                    <div id="sectionFunnelList" class="space-y-2.5 text-[13px]"></div>
                </div>
            </div>

            <!-- CTA Leaderboard, Tech/In-App Breakdown & Hourly Heatmap -->
            <div class="grid grid-cols-1 lg:grid-cols-12 gap-4">
                <div class="lg:col-span-5 bg-white border border-[#DFE1E6] rounded-lg overflow-hidden">
                    <div class="px-5 py-3.5 border-b border-[#EBECF0]">
                        <h2 class="text-[14px] font-semibold text-[#172B4D]">Top nút CTA hiệu quả</h2>
                        <p class="text-[12px] text-[#5E6C84]">Những nút bấm được khách quan tâm nhất trên trang</p>
                    </div>
                    <div class="overflow-x-auto">
                        <table class="w-full text-left border-collapse text-[12px]">
                            <thead>
                                <tr class="bg-[#F8F9FA] border-b border-[#DFE1E6] text-[11px] font-semibold uppercase tracking-wider text-[#5E6C84]">
                                    <th class="px-4 py-2.5">Nhãn nút / Hành động</th>
                                    <th class="px-3 py-2.5">Mục</th>
                                    <th class="px-4 py-2.5 text-right">Lượt bấm</th>
                                </tr>
                            </thead>
                            <tbody id="ctaLeaderboardBody" class="divide-y divide-[#EBECF0]"></tbody>
                        </table>
                    </div>
                </div>

                <div class="lg:col-span-3 bg-white border border-[#DFE1E6] rounded-lg p-5">
                    <div class="mb-3">
                        <h2 class="text-[14px] font-semibold text-[#172B4D]">Thiết bị &amp; Trình duyệt</h2>
                        <p class="text-[12px] text-[#5E6C84]">Tách riêng FB / TikTok / Zalo In-App</p>
                    </div>
                    <div id="techBreakdownContainer" class="space-y-4 text-[12px]"></div>
                </div>

                <div class="lg:col-span-4 bg-white border border-[#DFE1E6] rounded-lg p-5">
                    <div class="mb-3">
                        <h2 class="text-[14px] font-semibold text-[#172B4D]">Khung giờ vàng (0h–23h)</h2>
                        <p id="hourlyHeatmapSubtitle" class="text-[12px] text-[#5E6C84]">Mật độ phiên truy cập &amp; Leads theo giờ Việt Nam</p>
                    </div>
                    <div class="h-[220px] relative">
                        <canvas id="hourlyHeatmapChart"></canvas>
                    </div>
                </div>
            </div>

            <!-- Campaign Performance & Ad Spend ROAS -->
            <div class="bg-white border border-[#DFE1E6] rounded-lg overflow-hidden">
                <div class="px-5 py-3.5 border-b border-[#EBECF0] flex flex-col sm:flex-row sm:items-center sm:justify-between gap-2">
                    <div>
                        <h2 id="campaignTableTitle" class="text-[14px] font-semibold text-[#172B4D]">Hiệu suất Chiến dịch Ads (CPL &amp; ROAS thật)</h2>
                        <p id="campaignTableSubtitle" class="text-[12px] text-[#5E6C84]">Đối chiếu chi phí chạy quảng cáo với số Lead và Doanh thu chốt thực tế</p>
                    </div>
                    <button
                        type="button"
                        id="openAdSpendModalBtn"
                        class="h-8 px-3 rounded-md border border-[#0C66E4]/30 bg-[#EBF3FF] hover:bg-[#DCEBFF] text-[12px] font-medium text-[#0C66E4] shrink-0"
                    >
                        + Nhập chi phí Ads
                    </button>
                </div>
                <div class="overflow-x-auto">
                    <table class="w-full text-left border-collapse">
                        <thead>
                            <tr class="bg-[#F8F9FA] border-b border-[#DFE1E6] text-[11px] font-semibold uppercase tracking-wider text-[#5E6C84]">
                                <th class="px-5 py-2.5">Nguồn / Chiến dịch</th>
                                <th class="px-3 py-2.5 text-right">Phiên</th>
                                <th class="px-3 py-2.5 text-right">Tương tác</th>
                                <th id="campaignThConversion" class="px-3 py-2.5 text-right">Leads</th>
                                <th id="campaignThClosed" class="px-3 py-2.5 text-right">Đã chốt</th>
                                <th id="campaignThRevenue" class="px-3 py-2.5 text-right">Doanh thu</th>
                                <th class="px-3 py-2.5 text-right">Chi phí Ads</th>
                                <th id="campaignThUnitCost" class="px-3 py-2.5 text-right">CPL</th>
                                <th class="px-5 py-2.5 text-right">ROAS</th>
                            </tr>
                        </thead>
                        <tbody id="campaignBreakdownBody" class="divide-y divide-[#EBECF0] text-[13px]"></tbody>
                    </table>
                </div>
            </div>

            <!-- Per-Page Performance Table -->
            <div class="bg-white border border-[#DFE1E6] rounded-lg overflow-hidden">
                <div class="px-5 py-3.5 border-b border-[#EBECF0] flex items-center justify-between">
                    <h2 class="text-[14px] font-semibold text-[#172B4D]">Hiệu suất chi tiết từng Landing Page</h2>
                    <span class="text-[12px] text-[#5E6C84]">Nhấp tiêu đề cột để sắp xếp</span>
                </div>
                <div class="overflow-x-auto">
                    <table class="w-full text-left border-collapse">
                        <thead>
                            <tr class="bg-[#F8F9FA] border-b border-[#DFE1E6] text-[11px] font-semibold uppercase tracking-wider text-[#5E6C84]">
                                <th class="px-5 py-3 sort-th" data-sort-key="clientName">Landing Page</th>
                                <th class="px-4 py-3">Trạng thái</th>
                                <th class="px-4 py-3 text-right sort-th" data-sort-key="views">Lượt xem</th>
                                <th class="px-4 py-3 text-right sort-th" data-sort-key="uniqueVisitors">Khách duy nhất</th>
                                <th class="px-4 py-3 text-right sort-th" data-sort-key="ctaClicks">Bấm CTA</th>
                                <th class="px-4 py-3 text-right sort-th" data-sort-key="leads">Tổng Leads</th>
                                <th class="px-5 py-3 text-right sort-th" data-sort-key="conversionRate">Chuyển đổi</th>
                            </tr>
                        </thead>
                        <tbody id="overviewPagesBody" class="divide-y divide-[#EBECF0] text-[13px]"></tbody>
                    </table>
                </div>
            </div>

            <!-- Detailed Traffic Log & Advanced Filters -->
            <div class="bg-white border border-[#DFE1E6] rounded-lg overflow-hidden">
                <div class="px-5 py-4 border-b border-[#EBECF0] space-y-3">
                    <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-2">
                        <div>
                            <h2 class="text-[14px] font-semibold text-[#172B4D]">Lịch sử truy cập chi tiết (Traffic Logs)</h2>
                            <p id="trafficFilteredKpiLine" class="text-[12px] text-[#5E6C84] mt-0.5 tabular-nums">
                                Tổng lượt xem: 0 • Khách duy nhất: 0 • Leads: 0 • Chuyển đổi: 0.00%
                            </p>
                        </div>
                        <div class="flex items-center gap-2">
                            <button type="button" id="exportTrafficExcelBtn" class="h-8 px-3 rounded border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#172B4D]">
                                Xuất Excel Traffic
                            </button>
                            <button type="button" id="exportTrafficPdfBtn" class="h-8 px-3 rounded border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#172B4D]">
                                Xuất PDF Traffic
                            </button>
                        </div>
                    </div>

                    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-12 gap-2.5 items-end">
                        <div class="lg:col-span-3">
                            <label for="trafficKeywordInput" class="block text-[11px] font-medium text-[#5E6C84] mb-1">Từ khóa (URL, Referrer, Mục, IP)</label>
                            <input type="text" id="trafficKeywordInput" placeholder="Tìm URL, referrer, nhãn CTA, IP..." class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] bg-white text-[13px] focus:outline-none focus:border-[#0C66E4]">
                        </div>
                        <div class="lg:col-span-2">
                            <label for="trafficEventFilter" class="block text-[11px] font-medium text-[#5E6C84] mb-1">Loại sự kiện</label>
                            <select id="trafficEventFilter" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] focus:outline-none focus:border-[#0C66E4]">
                                <option value="ALL">Tất cả sự kiện</option>
                                <option value="PAGE_VIEW">PAGE_VIEW</option>
                                <option value="CTA_CLICK">CTA_CLICK</option>
                                <option value="OUTBOUND_CLICK">OUTBOUND_CLICK</option>
                                <option value="SECTION_VIEW">SECTION_VIEW</option>
                                <option value="SCROLL_DEPTH">SCROLL_DEPTH</option>
                                <option value="FORM_START">FORM_START</option>
                            </select>
                        </div>
                        <div class="lg:col-span-2">
                            <label for="trafficDeviceFilter" class="block text-[11px] font-medium text-[#5E6C84] mb-1">Thiết bị</label>
                            <select id="trafficDeviceFilter" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] focus:outline-none focus:border-[#0C66E4]">
                                <option value="ALL">Tất cả thiết bị</option>
                                <option value="MOBILE">Mobile</option>
                                <option value="DESKTOP">Desktop</option>
                                <option value="TABLET">Tablet</option>
                            </select>
                        </div>
                        <div class="lg:col-span-2">
                            <label for="trafficUtmCampaignInput" class="block text-[11px] font-medium text-[#5E6C84] mb-1">UTM Campaign / Medium</label>
                            <input type="text" id="trafficUtmCampaignInput" placeholder="Tên chiến dịch..." class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] bg-white text-[13px] focus:outline-none focus:border-[#0C66E4]">
                            <input type="hidden" id="trafficUtmMediumInput" value="">
                        </div>
                        <div class="lg:col-span-3 flex items-center justify-end gap-2">
                            <button type="button" id="trafficResetBtn" class="h-9 px-3 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#44546F]">Đặt lại</button>
                            <button type="button" id="trafficApplyBtn" class="h-9 px-3.5 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[12px] font-medium">Áp dụng lọc</button>
                        </div>
                    </div>
                </div>

                <div class="overflow-x-auto">
                    <table class="w-full text-left border-collapse">
                        <thead>
                            <tr class="bg-[#F8F9FA] border-b border-[#DFE1E6] text-[11px] font-semibold uppercase tracking-wider text-[#5E6C84]">
                                <th class="px-4 py-3">Thời gian</th>
                                <th class="px-4 py-3">Landing Page</th>
                                <th class="px-4 py-3">Sự kiện / Thiết bị</th>
                                <th class="px-4 py-3">Nguồn / Chiến dịch (UTM)</th>
                                <th class="px-4 py-3">Trang URL / Referrer</th>
                                <th class="px-4 py-3">IP</th>
                            </tr>
                        </thead>
                        <tbody id="trafficTableBody" class="divide-y divide-[#EBECF0] text-[13px]"></tbody>
                    </table>
                </div>

                <!-- Traffic Pagination -->
                <div class="px-4 py-3 border-t border-[#EBECF0] bg-[#F8F9FA] flex items-center justify-between text-[12px] text-[#5E6C84]">
                    <span id="trafficCountSummary" class="tabular-nums">Hiển thị 0 / 0 bản ghi</span>
                    <div class="flex items-center gap-2">
                        <button type="button" id="trafficPrevBtn" class="h-8 px-3 rounded border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] font-medium text-[#172B4D] disabled:opacity-40">Trang trước</button>
                        <span id="trafficPageLabel" class="tabular-nums px-1">Trang 1 / 1</span>
                        <button type="button" id="trafficNextBtn" class="h-8 px-3 rounded border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] font-medium text-[#172B4D] disabled:opacity-40">Trang sau</button>
                    </div>
                </div>
            </div>
        </section>

        <!-- TAB 02: Danh sách Leads -->
        <section id="tab-leads" class="tab-panel hidden space-y-4">
            <div class="bg-white border border-[#DFE1E6] rounded-lg p-4 space-y-3">
                <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-12 gap-3 items-end">
                    <div class="lg:col-span-3">
                        <label for="leadSearchInput" class="block text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mb-1">Từ khóa</label>
                        <input
                            type="text"
                            id="leadSearchInput"
                            placeholder="Tìm tên khách, SĐT, email, ghi chú..."
                            class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] bg-white text-[13px] text-[#172B4D] placeholder-[#8993A4] focus:outline-none focus:border-[#0C66E4]"
                        >
                    </div>
                    <div class="lg:col-span-2">
                        <label for="leadStatusFilter" class="block text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mb-1">Trạng thái</label>
                        <select
                            id="leadStatusFilter"
                            class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] text-[#172B4D] focus:outline-none focus:border-[#0C66E4]"
                        >
                            <option value="ALL">Tất cả trạng thái</option>
                            <option value="NEW">Mới</option>
                            <option value="CONTACTED">Đã gọi</option>
                            <option value="CONVERTED">Đã chuyển đổi</option>
                            <option value="QUALIFIED">Chốt đơn</option>
                            <option value="CANCELLED">Đã hủy</option>
                            <option value="SPAM">Spam</option>
                        </select>
                    </div>
                    <div class="lg:col-span-2">
                        <label for="leadUtmCampaignInput" class="block text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mb-1">UTM Campaign</label>
                        <input
                            type="text"
                            id="leadUtmCampaignInput"
                            placeholder="Tên chiến dịch..."
                            class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] bg-white text-[13px] text-[#172B4D] placeholder-[#8993A4] focus:outline-none focus:border-[#0C66E4]"
                        >
                    </div>
                    <div class="lg:col-span-2">
                        <label for="leadSortBy" class="block text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mb-1">Sắp xếp</label>
                        <div class="flex gap-1.5">
                            <select id="leadSortBy" class="flex-1 h-9 px-2 rounded-md border border-[#DFE1E6] bg-white text-[12px] text-[#172B4D] focus:outline-none focus:border-[#0C66E4]">
                                <option value="created_at">Thời gian</option>
                                <option value="status">Trạng thái</option>
                                <option value="full_name">Họ tên</option>
                                <option value="deal_value_vnd">Giá trị đơn</option>
                            </select>
                            <select id="leadSortDir" class="w-20 h-9 px-1.5 rounded-md border border-[#DFE1E6] bg-white text-[12px] text-[#172B4D] focus:outline-none focus:border-[#0C66E4]">
                                <option value="DESC">Mới ↓</option>
                                <option value="ASC">Cũ ↑</option>
                            </select>
                        </div>
                    </div>
                    <div class="lg:col-span-3 flex items-center justify-end gap-2">
                        <button type="button" id="leadResetBtn" class="h-9 px-3 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#44546F]">Đặt lại</button>
                        <button type="button" id="leadApplyBtn" class="h-9 px-3.5 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[12px] font-medium">Áp dụng lọc</button>
                    </div>
                </div>
            </div>

            <div class="bg-white border border-[#DFE1E6] rounded-lg overflow-hidden">
                <div class="overflow-x-auto">
                    <table class="w-full text-left border-collapse">
                        <thead>
                            <tr class="bg-[#F8F9FA] border-b border-[#DFE1E6] text-[11px] font-semibold uppercase tracking-wider text-[#5E6C84]">
                                <th class="px-4 py-3">Thời gian &amp; SLA</th>
                                <th class="px-4 py-3">Landing Page</th>
                                <th class="px-4 py-3">Khách hàng</th>
                                <th class="px-4 py-3">Nhu cầu / Hành vi trang</th>
                                <th class="px-4 py-3">Trạng thái &amp; Giá trị đơn</th>
                                <th class="px-4 py-3">Ghi chú nội bộ</th>
                            </tr>
                        </thead>
                        <tbody id="leadsTableBody" class="divide-y divide-[#EBECF0] text-[13px] align-top"></tbody>
                    </table>
                </div>

                <!-- Leads Pagination -->
                <div class="px-4 py-3 border-t border-[#EBECF0] bg-[#F8F9FA] flex items-center justify-between text-[12px] text-[#5E6C84]">
                    <span class="tabular-nums">Hiển thị <span id="leadsCountLabel" class="font-semibold text-[#172B4D]">0</span> / <span id="leadsTotalLabel" class="font-semibold text-[#172B4D]">0</span> leads</span>
                    <div class="flex items-center gap-2">
                        <button type="button" id="leadsPrevBtn" class="h-8 px-3 rounded border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] font-medium text-[#172B4D] disabled:opacity-40">Trang trước</button>
                        <span id="leadsPageLabel" class="tabular-nums px-1">Trang 1 / 1</span>
                        <button type="button" id="leadsNextBtn" class="h-8 px-3 rounded border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] font-medium text-[#172B4D] disabled:opacity-40">Trang sau</button>
                    </div>
                </div>
            </div>
        </section>

        <% if (isAdmin) { %>
        <!-- TAB 03: Quản lý Landing Pages (ADMIN ONLY) -->
        <section id="tab-clients" class="tab-panel hidden space-y-4">
            <div class="bg-white border border-[#DFE1E6] rounded-lg p-4 flex flex-col lg:flex-row lg:items-center lg:justify-between gap-3">
                <div class="flex flex-wrap items-center gap-2.5 flex-1">
                    <input
                        type="text"
                        id="clientSearchInput"
                        placeholder="Tìm tên dự án, domain, tên hoặc username khách hàng..."
                        class="w-full sm:w-80 h-9 px-3 rounded-md border border-[#DFE1E6] bg-white text-[13px] text-[#172B4D] placeholder-[#8993A4] focus:outline-none focus:border-[#0C66E4]"
                    >
                    <select
                        id="clientStatusFilter"
                        class="h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] text-[#172B4D] focus:outline-none focus:border-[#0C66E4]"
                    >
                        <option value="ALL">Tất cả trạng thái</option>
                        <option value="ACTIVE">Đang chạy (ACTIVE)</option>
                        <option value="PAUSED">Tạm dừng (PAUSED)</option>
                    </select>
                    <select
                        id="clientPageTypeFilter"
                        class="h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] text-[#172B4D] focus:outline-none focus:border-[#0C66E4]"
                    >
                        <option value="ALL">Tất cả loại trang</option>
                        <option value="LEAD_GEN">01. Lead Generation</option>
                        <option value="SALES">02. Sales Page</option>
                        <option value="CLICK_THROUGH">03. Click-Through</option>
                        <option value="PORTFOLIO">04. Portfolio / CV</option>
                    </select>
                    <button type="button" id="clientApplyBtn" class="h-9 px-3.5 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[12px] font-medium">Áp dụng lọc</button>
                    <button type="button" id="clientResetBtn" class="h-9 px-3 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#44546F]">Đặt lại</button>
                </div>
                <button
                    type="button"
                    id="openCreateClientBtn"
                    class="h-9 px-4 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[13px] font-medium transition-colors shrink-0"
                >
                    + Tạo Landing Page mới
                </button>
            </div>

            <div class="bg-white border border-[#DFE1E6] rounded-lg overflow-hidden">
                <div class="overflow-x-auto">
                    <table class="w-full text-left border-collapse">
                        <thead>
                            <tr class="bg-[#F8F9FA] border-b border-[#DFE1E6] text-[11px] font-semibold uppercase tracking-wider text-[#5E6C84]">
                                <th class="px-5 py-3">Dự án / Tên miền</th>
                                <th class="px-4 py-3">Khách hàng sở hữu</th>
                                <th class="px-4 py-3">Trạng thái</th>
                                <th class="px-4 py-3">Gói bảo trì</th>
                                <th class="px-4 py-3 text-right">Traffic (kỳ lọc)</th>
                                <th class="px-4 py-3 text-right">Leads</th>
                                <th class="px-5 py-3 text-right">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody id="clientsTableBody" class="divide-y divide-[#EBECF0] text-[13px]"></tbody>
                    </table>
                </div>
            </div>
        </section>

        <!-- TAB 04: Quản lý Bảng giá Thiết kế & Bảo trì (ADMIN ONLY) -->
        <section id="tab-packages" class="tab-panel hidden space-y-4">
            <div class="bg-white border border-[#DFE1E6] rounded-lg p-4 flex flex-col lg:flex-row lg:items-center lg:justify-between gap-3">
                <div class="flex flex-wrap items-center gap-2.5 flex-1">
                    <select
                        id="pkgTypeFilter"
                        class="h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] text-[#172B4D] focus:outline-none focus:border-[#0C66E4]"
                    >
                        <option value="ALL">Tất cả loại gói</option>
                        <option value="DESIGN">Thiết kế Landing Page</option>
                        <option value="CARE">Chăm sóc &amp; Bảo trì</option>
                    </select>
                    <select
                        id="pkgStatusFilter"
                        class="h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] text-[#172B4D] focus:outline-none focus:border-[#0C66E4]"
                    >
                        <option value="ALL">Mọi trạng thái</option>
                        <option value="ACTIVE">Đang hiển thị</option>
                        <option value="HIDDEN">Đang ẩn</option>
                    </select>
                    <input
                        type="text"
                        id="pkgSearchInput"
                        placeholder="Tìm tên gói, mô tả hoặc quyền lợi..."
                        class="w-full sm:w-72 h-9 px-3 rounded-md border border-[#DFE1E6] bg-white text-[13px] text-[#172B4D] placeholder-[#8993A4] focus:outline-none focus:border-[#0C66E4]"
                    >
                    <button type="button" id="pkgApplyBtn" class="h-9 px-3.5 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[12px] font-medium">Áp dụng lọc</button>
                    <button type="button" id="pkgResetBtn" class="h-9 px-3 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#44546F]">Đặt lại</button>
                </div>
                <button
                    type="button"
                    id="openCreatePackageBtn"
                    class="h-9 px-4 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[13px] font-medium transition-colors shrink-0"
                >
                    + Thêm gói dịch vụ
                </button>
            </div>

            <div class="bg-white border border-[#DFE1E6] rounded-lg overflow-hidden">
                <div class="overflow-x-auto">
                    <table class="w-full text-left border-collapse">
                        <thead>
                            <tr class="bg-[#F8F9FA] border-b border-[#DFE1E6] text-[11px] font-semibold uppercase tracking-wider text-[#5E6C84]">
                                <th class="px-4 py-3 text-center">STT</th>
                                <th class="px-4 py-3">Phân loại</th>
                                <th class="px-4 py-3">Tên gói &amp; Nhãn nổi bật</th>
                                <th class="px-4 py-3 text-right">Giá bán (VNĐ)</th>
                                <th class="px-4 py-3">Quyền lợi nổi bật</th>
                                <th class="px-4 py-3">Hiển thị</th>
                                <th class="px-5 py-3 text-right">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody id="packagesTableBody" class="divide-y divide-[#EBECF0] text-[13px] align-top"></tbody>
                    </table>
                </div>
            </div>
        </section>

        <!-- TAB 04: Quản lý Tài khoản (ADMIN ONLY) -->
        <section id="tab-users" class="tab-panel hidden space-y-4">
            <div class="bg-white border border-[#DFE1E6] rounded-lg p-4 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
                <div class="flex flex-wrap items-center gap-2.5 flex-1">
                    <input
                        type="text"
                        id="userSearchInput"
                        placeholder="Tìm theo tên đăng nhập, email hoặc họ tên..."
                        class="w-full sm:w-72 h-9 px-3 rounded-md border border-[#DFE1E6] bg-white text-[13px] text-[#172B4D] placeholder-[#8993A4] focus:outline-none focus:border-[#0C66E4]"
                    >
                    <select id="userRoleFilter" class="h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] focus:outline-none focus:border-[#0C66E4]">
                        <option value="ALL">Tất cả vai trò</option>
                        <option value="CLIENT">Khách hàng (CLIENT)</option>
                        <option value="ADMIN">Quản trị (ADMIN)</option>
                    </select>
                    <select id="userActiveFilter" class="h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] focus:outline-none focus:border-[#0C66E4]">
                        <option value="ALL">Mọi trạng thái</option>
                        <option value="ACTIVE">Đang hoạt động</option>
                        <option value="LOCKED">Đang bị khóa</option>
                    </select>
                    <button type="button" id="userApplyBtn" class="h-9 px-3.5 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[12px] font-medium">Áp dụng lọc</button>
                    <button type="button" id="userResetBtn" class="h-9 px-3 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#44546F]">Đặt lại</button>
                </div>
                <span class="text-[12px] text-[#5E6C84] tabular-nums">Tổng: <strong id="usersCountLabel" class="text-[#172B4D]">0</strong> tài khoản</span>
            </div>

            <div class="bg-white border border-[#DFE1E6] rounded-lg overflow-hidden">
                <div class="overflow-x-auto">
                    <table class="w-full text-left border-collapse">
                        <thead>
                            <tr class="bg-[#F8F9FA] border-b border-[#DFE1E6] text-[11px] font-semibold uppercase tracking-wider text-[#5E6C84]">
                                <th class="px-5 py-3">Tài khoản / Họ tên</th>
                                <th class="px-4 py-3">Vai trò</th>
                                <th class="px-4 py-3">Landing Page được gán</th>
                                <th class="px-4 py-3">Đăng nhập gần nhất</th>
                                <th class="px-4 py-3">Trạng thái</th>
                                <th class="px-5 py-3 text-right">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody id="usersTableBody" class="divide-y divide-[#EBECF0] text-[13px]"></tbody>
                    </table>
                </div>
            </div>
        </section>

        <!-- TAB 06: Quản lý Dự án & Dòng tiền Studio (ADMIN ONLY) -->
        <section id="tab-finance" class="tab-panel hidden space-y-5">
            <!-- Sub-tab switcher & quick actions -->
            <div class="bg-white border border-[#DFE1E6] rounded-lg px-4 py-3 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
                <div class="inline-flex items-center rounded-md border border-[#DFE1E6] bg-[#F5F6F7] p-0.5 self-start">
                    <button type="button" data-finance-subtab="projects" class="fin-subtab-btn h-8 px-3.5 rounded text-[13px] font-semibold bg-white text-[#0C66E4] shadow-xs transition-colors">
                        Dự án thiết kế &amp; Tiến độ
                    </button>
                    <button type="button" data-finance-subtab="cashflow" class="fin-subtab-btn h-8 px-3.5 rounded text-[13px] font-medium text-[#5E6C84] hover:text-[#172B4D] transition-colors">
                        Thu chi &amp; Dòng tiền
                    </button>
                </div>
                <div class="flex flex-wrap items-center gap-2">
                    <button type="button" id="finSendTelegramRemindBtn" class="h-9 px-3.5 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F8F9FA] text-[13px] font-medium text-[#172B4D] transition-colors">
                        Nhắc Telegram
                    </button>
                    <button type="button" id="finOpenNewProjectBtn" class="h-9 px-3.5 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F8F9FA] text-[13px] font-medium text-[#172B4D] transition-colors">
                        + Tạo dự án mới
                    </button>
                    <button type="button" id="finOpenNewCashflowBtn" class="h-9 px-4 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[13px] font-medium transition-colors">
                        + Ghi thu / chi
                    </button>
                </div>
            </div>

            <!-- SUB-TAB A: Projects & Progress -->
            <div id="financeSubtabProjects" class="space-y-5">
                <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                    <div class="bg-white border border-[#DFE1E6] rounded-lg p-5">
                        <div class="text-[12px] font-medium text-[#5E6C84]">Dự án đang triển khai</div>
                        <div id="finProjKpiActive" class="mt-2 text-[28px] font-semibold text-[#0C66E4] tabular-nums leading-none">0</div>
                        <div id="finProjKpiOverdue" class="mt-2 text-[12px] text-[#5E6C84] tabular-nums">Quá hạn: 0</div>
                    </div>
                    <div class="bg-white border border-[#DFE1E6] rounded-lg p-5">
                        <div class="text-[12px] font-medium text-[#5E6C84]">Tổng giá trị hợp đồng</div>
                        <div id="finProjKpiContract" class="mt-2 text-[26px] font-semibold text-[#172B4D] tabular-nums leading-none">0đ</div>
                        <div class="mt-2 text-[12px] text-[#5E6C84]">Không tính dự án đã hủy</div>
                    </div>
                    <div class="bg-white border border-[#DFE1E6] rounded-lg p-5">
                        <div class="text-[12px] font-medium text-[#5E6C84]">Đã thực thu từ dự án</div>
                        <div id="finProjKpiPaid" class="mt-2 text-[26px] font-semibold text-[#107E3E] tabular-nums leading-none">0đ</div>
                        <div class="mt-2 text-[12px] text-[#5E6C84]">Tiền cọc &amp; tất toán đã vào ví</div>
                    </div>
                    <div class="bg-white border border-[#DFE1E6] rounded-lg p-5">
                        <div class="text-[12px] font-medium text-[#5E6C84]">Công nợ còn phải thu</div>
                        <div id="finProjKpiReceivable" class="mt-2 text-[26px] font-semibold text-[#9A6700] tabular-nums leading-none">0đ</div>
                        <div class="mt-2 text-[12px] text-[#5E6C84]">Tổng giá trị HĐ trừ đã thu</div>
                    </div>
                </div>

                <div class="bg-white border border-[#DFE1E6] rounded-lg p-4">
                    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-12 gap-3 items-end">
                        <div class="lg:col-span-5">
                            <label for="finProjSearchInput" class="block text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mb-1">Tìm dự án / Khách hàng</label>
                            <input type="text" id="finProjSearchInput" placeholder="Mã LS-..., tên dự án, tên khách hoặc SĐT..." class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                        </div>
                        <div class="lg:col-span-3">
                            <label for="finProjStageFilter" class="block text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mb-1">Giai đoạn</label>
                            <select id="finProjStageFilter" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] focus:outline-none focus:border-[#0C66E4]">
                                <option value="ALL">Tất cả giai đoạn</option>
                                <option value="ACTIVE">Đang làm (chưa bàn giao)</option>
                                <option value="NEW">Mới nhận</option>
                                <option value="BRIEFING">Lấy brief</option>
                                <option value="DESIGN">Thiết kế UI</option>
                                <option value="DEV">Code &amp; Tích hợp</option>
                                <option value="REVIEW">Khách duyệt</option>
                                <option value="LAUNCHED">Đã bàn giao (Live)</option>
                                <option value="MAINTENANCE">Đang bảo trì</option>
                                <option value="CANCELLED">Đã hủy</option>
                            </select>
                        </div>
                        <div class="lg:col-span-2">
                            <label for="finProjPayFilter" class="block text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mb-1">Thanh toán</label>
                            <select id="finProjPayFilter" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] focus:outline-none focus:border-[#0C66E4]">
                                <option value="ALL">Tất cả</option>
                                <option value="DEBT">Còn công nợ</option>
                                <option value="UNPAID">Chưa cọc</option>
                                <option value="PARTIAL">Đã cọc một phần</option>
                                <option value="PAID">Đã thu đủ</option>
                            </select>
                        </div>
                        <div class="lg:col-span-2 flex items-center justify-end gap-2">
                            <button type="button" id="finProjResetBtn" class="h-9 px-3 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[13px] font-medium text-[#44546F]">Đặt lại</button>
                            <button type="button" id="finProjApplyBtn" class="h-9 px-3.5 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[13px] font-medium">Lọc</button>
                        </div>
                    </div>
                </div>

                <div class="bg-white border border-[#DFE1E6] rounded-lg overflow-hidden">
                    <div class="px-5 py-3.5 border-b border-[#EBECF0] flex flex-wrap items-center justify-between gap-3">
                        <div class="flex items-center gap-3">
                            <h3 class="text-[14px] font-semibold text-[#172B4D]">Danh sách Dự án Thiết kế</h3>
                            <span id="finProjectsCountLabel" class="text-[12px] text-[#5E6C84] tabular-nums">0 dự án</span>
                        </div>
                        <div class="inline-flex items-center rounded-md border border-[#DFE1E6] bg-[#F5F6F7] p-0.5">
                            <button type="button" data-proj-view="table" class="fin-proj-view-btn h-7 px-3 rounded text-[12px] font-semibold bg-white text-[#0C66E4] shadow-xs transition-colors">Bảng</button>
                            <button type="button" data-proj-view="kanban" class="fin-proj-view-btn h-7 px-3 rounded text-[12px] font-medium text-[#5E6C84] hover:text-[#172B4D] transition-colors">Kanban</button>
                        </div>
                    </div>
                    <div id="finProjectsTableView" class="overflow-x-auto">
                        <table class="w-full text-left border-collapse">
                            <thead>
                                <tr class="bg-[#F8F9FA] border-b border-[#DFE1E6] text-[11px] font-semibold uppercase tracking-wider text-[#5E6C84]">
                                    <th class="px-4 py-3">Dự án &amp; Gói</th>
                                    <th class="px-4 py-3">Khách hàng</th>
                                    <th class="px-4 py-3">Giai đoạn</th>
                                    <th class="px-4 py-3">Tiến độ</th>
                                    <th class="px-4 py-3">Hạn bàn giao</th>
                                    <th class="px-4 py-3 text-right">Hợp đồng</th>
                                    <th class="px-4 py-3 text-right">Đã thu / Còn nợ</th>
                                    <th class="px-4 py-3 text-right">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody id="finProjectsTableBody" class="divide-y divide-[#EBECF0] text-[13px]"></tbody>
                        </table>
                    </div>
                    <div id="finProjectsKanbanView" class="hidden p-4 bg-[#F8F9FA]">
                        <div id="finProjectsKanbanBoard" class="flex gap-3.5 overflow-x-auto pb-3"></div>
                    </div>
                    <div id="finProjectsEmpty" class="hidden px-5 py-10 text-center text-[13px] text-[#5E6C84]">
                        Chưa có dự án nào phù hợp bộ lọc. Bấm "+ Tạo dự án mới" để bắt đầu theo dõi.
                    </div>
                </div>
            </div>

            <!-- SUB-TAB B: Studio Cashflow & Receivables -->
            <div id="financeSubtabCashflow" class="hidden space-y-5">
                <div class="bg-white border border-[#DFE1E6] rounded-lg p-4 space-y-3">
                    <div class="flex flex-wrap items-center justify-between gap-3">
                        <div class="flex flex-wrap items-center gap-1.5">
                            <span class="text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mr-1">Kỳ báo cáo:</span>
                            <button type="button" data-cf-range="month" class="fin-cf-preset-btn h-8 px-3 rounded border border-[#0C66E4]/30 bg-white text-[12px] font-medium text-[#0C66E4]">Tháng này</button>
                            <button type="button" data-cf-range="prevMonth" class="fin-cf-preset-btn h-8 px-3 rounded border border-[#DFE1E6] bg-[#F8F9FA] text-[12px] font-medium text-[#44546F]">Tháng trước</button>
                            <button type="button" data-cf-range="quarter" class="fin-cf-preset-btn h-8 px-3 rounded border border-[#DFE1E6] bg-[#F8F9FA] text-[12px] font-medium text-[#44546F]">Quý này</button>
                            <button type="button" data-cf-range="year" class="fin-cf-preset-btn h-8 px-3 rounded border border-[#DFE1E6] bg-[#F8F9FA] text-[12px] font-medium text-[#44546F]">Năm nay</button>
                            <button type="button" data-cf-range="all" class="fin-cf-preset-btn h-8 px-3 rounded border border-[#DFE1E6] bg-[#F8F9FA] text-[12px] font-medium text-[#44546F]">Toàn thời gian</button>
                        </div>
                        <div class="flex flex-wrap items-center gap-2">
                            <input type="date" id="finCfFromDate" class="h-8 px-2.5 rounded-md border border-[#DFE1E6] text-[12px] tabular-nums">
                            <span class="text-[12px] text-[#5E6C84]">đến</span>
                            <input type="date" id="finCfToDate" class="h-8 px-2.5 rounded-md border border-[#DFE1E6] text-[12px] tabular-nums">
                            <button type="button" id="finCfApplyDateBtn" class="h-8 px-3 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[12px] font-medium">Xem kỳ</button>
                            <button type="button" id="finCfExportExcelBtn" class="h-8 px-3 rounded-md border border-[#0C66E4]/30 bg-[#EBF3FF] hover:bg-[#DCEBFF] text-[#0C66E4] text-[12px] font-medium">Xuất Excel (.xlsx)</button>
                        </div>
                    </div>
                    <div id="finCfPresetSummary" class="text-[12px] text-[#5E6C84] tabular-nums"></div>
                </div>

                <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                    <div class="bg-white border border-[#DFE1E6] rounded-lg p-5">
                        <div class="text-[12px] font-medium text-[#5E6C84]">Tổng thu thực tế (Kỳ lọc)</div>
                        <div id="finCfKpiIncome" class="mt-2 text-[26px] font-semibold text-[#107E3E] tabular-nums leading-none">0đ</div>
                        <div class="mt-2 text-[12px] text-[#5E6C84]">Các khoản thu đã vào ví (PAID)</div>
                    </div>
                    <div class="bg-white border border-[#DFE1E6] rounded-lg p-5">
                        <div class="text-[12px] font-medium text-[#5E6C84]">Tổng chi thực tế (Kỳ lọc)</div>
                        <div id="finCfKpiExpense" class="mt-2 text-[26px] font-semibold text-[#B00020] tabular-nums leading-none">0đ</div>
                        <div class="mt-2 text-[12px] text-[#5E6C84]">Server, AI tools, Ads, Outsource...</div>
                    </div>
                    <div class="bg-white border border-[#DFE1E6] rounded-lg p-5">
                        <div class="text-[12px] font-medium text-[#5E6C84]">Lợi nhuận ròng (Thu - Chi)</div>
                        <div id="finCfKpiNet" class="mt-2 text-[26px] font-semibold text-[#0C66E4] tabular-nums leading-none">0đ</div>
                        <div id="finCfKpiMargin" class="mt-2 text-[12px] text-[#5E6C84] tabular-nums">Biên lợi nhuận: 0.0%</div>
                    </div>
                    <div class="bg-white border border-[#DFE1E6] rounded-lg p-5">
                        <div class="text-[12px] font-medium text-[#5E6C84]">Công nợ cần thu (Hiện tại)</div>
                        <div id="finCfKpiReceivable" class="mt-2 text-[26px] font-semibold text-[#9A6700] tabular-nums leading-none">0đ</div>
                        <div id="finCfKpiPlannedIncome" class="mt-2 text-[12px] text-[#5E6C84] tabular-nums">Dự kiến thu trong kỳ: 0đ</div>
                    </div>
                </div>

                <div class="grid grid-cols-1 lg:grid-cols-12 gap-5">
                    <div class="lg:col-span-7 bg-white border border-[#DFE1E6] rounded-lg p-5 flex flex-col">
                        <div class="flex items-center justify-between gap-2 mb-4">
                            <div>
                                <h3 class="text-[14px] font-semibold text-[#172B4D]">Biểu đồ Thu - Chi 6 tháng gần nhất</h3>
                                <p class="text-[12px] text-[#5E6C84]">Chỉ tính các giao dịch đã thực thu / thực chi (PAID)</p>
                            </div>
                        </div>
                        <div class="relative flex-1 min-h-[260px]">
                            <canvas id="finMonthlyChart"></canvas>
                        </div>
                    </div>

                    <div class="lg:col-span-5 space-y-5">
                        <div class="bg-white border border-[#DFE1E6] rounded-lg overflow-hidden">
                            <div class="px-4 py-3 border-b border-[#EBECF0] flex items-center justify-between">
                                <h3 class="text-[13px] font-semibold text-[#172B4D]">Khách chưa thanh toán đủ</h3>
                                <span class="text-[11px] text-[#5E6C84]">Bấm + Thu nhanh</span>
                            </div>
                            <div id="finReceivablesList" class="divide-y divide-[#EBECF0] max-h-[220px] overflow-y-auto"></div>
                        </div>

                        <div class="bg-white border border-[#DFE1E6] rounded-lg overflow-hidden">
                            <div class="px-4 py-3 border-b border-[#EBECF0]">
                                <h3 class="text-[13px] font-semibold text-[#172B4D]">Cơ cấu Thu / Chi theo danh mục</h3>
                            </div>
                            <div id="finCategoryBreakdown" class="p-4 space-y-2.5 max-h-[220px] overflow-y-auto text-[12px]"></div>
                        </div>
                    </div>
                </div>

                <div class="bg-white border border-[#DFE1E6] rounded-lg overflow-hidden">
                    <div class="p-4 border-b border-[#EBECF0] space-y-3">
                        <div class="flex flex-wrap items-center justify-between gap-2">
                            <h3 class="text-[14px] font-semibold text-[#172B4D]">Sổ cái Thu / Chi chi tiết</h3>
                            <span id="finCfFilteredSummary" class="text-[12px] text-[#5E6C84] tabular-nums"></span>
                        </div>
                        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-12 gap-2.5 items-end">
                            <div class="lg:col-span-2">
                                <label for="finCfTypeFilter" class="block text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mb-1">Loại</label>
                                <select id="finCfTypeFilter" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px]">
                                    <option value="ALL">Thu &amp; Chi</option>
                                    <option value="INCOME">Khoản Thu (+)</option>
                                    <option value="EXPENSE">Khoản Chi (-)</option>
                                </select>
                            </div>
                            <div class="lg:col-span-2">
                                <label for="finCfStatusFilter" class="block text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mb-1">Trạng thái</label>
                                <select id="finCfStatusFilter" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px]">
                                    <option value="ALL">Tất cả</option>
                                    <option value="PAID">Đã thu/chi (PAID)</option>
                                    <option value="PLANNED">Dự kiến (PLANNED)</option>
                                </select>
                            </div>
                            <div class="lg:col-span-2">
                                <label for="finCfCategoryFilter" class="block text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mb-1">Danh mục</label>
                                <select id="finCfCategoryFilter" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px]">
                                    <option value="ALL">Tất cả danh mục</option>
                                    <option value="DEPOSIT">Tiền cọc</option>
                                    <option value="FINAL_PAYMENT">Tất toán</option>
                                    <option value="MAINTENANCE">Phí bảo trì</option>
                                    <option value="UPSELL">Nâng cấp / Upsell</option>
                                    <option value="OTHER_INCOME">Thu khác</option>
                                    <option value="HOSTING_DOMAIN">Hosting &amp; Domain</option>
                                    <option value="TOOLS_AI">Công cụ / AI / License</option>
                                    <option value="ADS">Chạy quảng cáo</option>
                                    <option value="OUTSOURCE">Thuê ngoài (CTV)</option>
                                    <option value="OFFICE_TAX">Thuế / Văn phòng</option>
                                    <option value="OTHER_EXPENSE">Chi khác</option>
                                </select>
                            </div>
                            <div class="lg:col-span-2">
                                <label for="finCfProjectFilter" class="block text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mb-1">Dự án</label>
                                <select id="finCfProjectFilter" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px]">
                                    <option value="ALL">Tất cả dự án</option>
                                </select>
                            </div>
                            <div class="lg:col-span-2">
                                <label for="finCfKeywordInput" class="block text-[11px] font-medium uppercase tracking-wider text-[#5E6C84] mb-1">Từ khóa</label>
                                <input type="text" id="finCfKeywordInput" placeholder="Nội dung, đối tác..." class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] text-[13px]">
                            </div>
                            <div class="lg:col-span-2 flex items-center justify-end gap-1.5">
                                <button type="button" id="finCfResetBtn" class="h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#44546F]">Đặt lại</button>
                                <button type="button" id="finCfApplyBtn" class="h-9 px-3 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[12px] font-medium">Lọc</button>
                            </div>
                        </div>
                    </div>

                    <div class="overflow-x-auto">
                        <table class="w-full text-left border-collapse">
                            <thead>
                                <tr class="bg-[#F8F9FA] border-b border-[#DFE1E6] text-[11px] font-semibold uppercase tracking-wider text-[#5E6C84]">
                                    <th class="px-4 py-3">Ngày</th>
                                    <th class="px-4 py-3">Loại &amp; Danh mục</th>
                                    <th class="px-4 py-3">Nội dung giao dịch</th>
                                    <th class="px-4 py-3">Dự án / Đối tác</th>
                                    <th class="px-4 py-3">Trạng thái</th>
                                    <th class="px-4 py-3 text-right">Số tiền</th>
                                    <th class="px-4 py-3 text-right">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody id="finCfTableBody" class="divide-y divide-[#EBECF0] text-[13px]"></tbody>
                        </table>
                    </div>
                    <div id="finCfEmpty" class="hidden px-5 py-10 text-center text-[13px] text-[#5E6C84]">
                        Chưa có giao dịch thu chi nào trong kỳ lọc.
                    </div>
                    <div class="px-4 py-3 border-t border-[#EBECF0] bg-[#F8F9FA] flex items-center justify-between">
                        <span id="finCfPageInfo" class="text-[12px] text-[#5E6C84] tabular-nums">Trang 1 / 1</span>
                        <div class="flex items-center gap-2">
                            <button type="button" id="finCfPrevBtn" class="h-8 px-3 rounded border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#172B4D] disabled:opacity-40">Trước</button>
                            <button type="button" id="finCfNextBtn" class="h-8 px-3 rounded border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#172B4D] disabled:opacity-40">Sau</button>
                        </div>
                    </div>
                </div>
            </div>
        </section>
        <% } %>
    </main>

    <% if (isAdmin) { %>
    <!-- SAP Fiori Side Drawer Backdrop & Panel (ADMIN ONLY) -->
    <div id="clientDrawerBackdrop" class="hidden fixed inset-0 z-40 bg-[#172B4D]/25"></div>
    <aside
        id="clientDrawer"
        aria-hidden="true"
        class="hidden fixed top-0 right-0 z-50 h-full w-full max-w-[560px] bg-white border-l border-[#DFE1E6] shadow-xl flex flex-col"
    >
        <div class="px-6 py-4 border-b border-[#EBECF0] flex items-center justify-between">
            <div>
                <h2 id="drawerTitle" class="text-[16px] font-semibold text-[#172B4D]">Cấu hình Landing Page</h2>
                <p id="drawerSubtitle" class="text-[12px] text-[#5E6C84] mt-0.5">Thiết lập domain, tài khoản khách hàng, mã tracking và kênh báo Lead</p>
            </div>
            <button type="button" id="closeDrawerBtn" class="h-8 px-2.5 rounded-md border border-[#DFE1E6] text-[12px] font-medium text-[#5E6C84] hover:text-[#172B4D] hover:bg-[#F5F6F7]">Đóng</button>
        </div>

        <form id="clientDrawerForm" class="flex-1 overflow-y-auto px-6 py-5 space-y-5">
            <input type="hidden" id="drawerClientId" value="">

            <div id="drawerApiSection" class="hidden rounded-lg border border-[#DFE1E6] bg-[#F8F9FA] p-4 space-y-3">
                <div class="flex items-center justify-between gap-2">
                    <span class="text-[11px] font-semibold uppercase tracking-wider text-[#5E6C84]">API Key &amp; Mã nhúng Tracking</span>
                    <button type="button" id="regenerateKeyBtn" class="text-[12px] font-medium text-[#0C66E4] hover:underline">Tạo lại API Key</button>
                </div>
                <div class="flex items-center gap-2">
                    <input type="text" id="drawerApiKey" readonly class="flex-1 h-8 px-2.5 rounded border border-[#DFE1E6] bg-white font-mono text-[12px] text-[#172B4D]">
                    <button type="button" id="drawerCopyScriptBtn" class="h-8 px-3 rounded bg-white border border-[#DFE1E6] hover:bg-[#F5F6F7] text-[12px] font-medium text-[#172B4D]">Copy Mã Tracking</button>
                </div>
                <pre id="drawerEmbedPreview" class="p-2.5 rounded border border-[#DFE1E6] bg-white font-mono text-[11px] text-[#44546F] overflow-x-auto whitespace-pre-wrap break-all"></pre>
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div class="sm:col-span-2">
                    <label for="drawerClientName" class="block text-[12px] font-medium text-[#44546F] mb-1">
                        Tên dự án / Landing Page <span class="text-[#B00020]">*</span>
                    </label>
                    <input type="text" id="drawerClientName" required placeholder="Ví dụ: KINETA Pilates & Recovery" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                </div>

                <div class="sm:col-span-2">
                    <label for="drawerPageType" class="block text-[12px] font-medium text-[#44546F] mb-1">Loại Landing Page (Tự tối ưu KPI &amp; phễu)</label>
                    <select id="drawerPageType" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] bg-white text-[13px] focus:outline-none focus:border-[#0C66E4]">
                        <option value="LEAD_GEN">01. Lead Generation — Thu thập khách tiềm năng (có form đăng ký)</option>
                        <option value="SALES">02. Sales Page — Bán hàng trực tiếp (đơn hàng &amp; AOV)</option>
                        <option value="CLICK_THROUGH">03. Click-Through — Trung gian chuyển đổi (Zalo / Sàn / Giỏ hàng)</option>
                        <option value="PORTFOLIO">04. Portfolio / CV — Hồ sơ cá nhân &amp; liên hệ HR/đối tác</option>
                    </select>
                    <p class="text-[11px] text-[#5E6C84] mt-1">Dashboard sẽ tự đổi KPI, phễu chuyển đổi và các tab phù hợp khi xem trang này.</p>
                </div>

                <div>
                    <label for="drawerDomainUrl" class="block text-[12px] font-medium text-[#44546F] mb-1">Domain Landing Page</label>
                    <input type="text" id="drawerDomainUrl" placeholder="https://kinetapilates.vn" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                </div>

                <div>
                    <label for="drawerAllowedOrigin" class="block text-[12px] font-medium text-[#44546F] mb-1">Allowed Origin (CORS)</label>
                    <input type="text" id="drawerAllowedOrigin" placeholder="Tự lấy theo Domain hoặc *" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                </div>

                <div>
                    <label for="drawerStatus" class="block text-[12px] font-medium text-[#44546F] mb-1">Trạng thái</label>
                    <select id="drawerStatus" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] bg-white text-[13px] focus:outline-none focus:border-[#0C66E4]">
                        <option value="ACTIVE">Đang chạy (ACTIVE)</option>
                        <option value="PAUSED">Tạm dừng (PAUSED)</option>
                    </select>
                </div>

                <div>
                    <label for="drawerCarePlan" class="block text-[12px] font-medium text-[#44546F] mb-1">Gói chăm sóc / bảo trì</label>
                    <select id="drawerCarePlan" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] bg-white text-[13px] focus:outline-none focus:border-[#0C66E4]">
                        <option value="NONE">Chưa đăng ký (NONE)</option>
                        <option value="BASIC">Cơ bản (BASIC)</option>
                        <option value="PRO">Chuyên nghiệp (PRO)</option>
                        <option value="ENTERPRISE">Doanh nghiệp (ENTERPRISE)</option>
                    </select>
                </div>

                <div class="sm:col-span-2">
                    <label for="drawerPlanExpiresAt" class="block text-[12px] font-medium text-[#44546F] mb-1">Ngày hết hạn bảo trì</label>
                    <input type="date" id="drawerPlanExpiresAt" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] tabular-nums focus:outline-none focus:border-[#0C66E4]">
                </div>
            </div>

            <!-- Client Account Provisioning Section -->
            <div id="drawerClientAccountSection" class="pt-4 border-t border-[#EBECF0] space-y-3">
                <div class="flex items-center justify-between">
                    <h3 class="text-[12px] font-semibold uppercase tracking-wider text-[#0C66E4]">Cấp tài khoản đăng nhập cho khách (Client Portal)</h3>
                    <span class="text-[11px] text-[#5E6C84]">Tùy chọn / gán thêm</span>
                </div>
                <p class="text-[12px] text-[#5E6C84]">
                    Nếu nhập email/username chưa tồn tại, hệ thống sẽ tạo mới tài khoản <code class="px-1 rounded bg-[#F5F6F7] border border-[#DFE1E6]">CLIENT</code> và gán quyền xem báo cáo trang này. Nếu username đã có, trang này sẽ được gán thêm cho khách.
                </p>
                <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    <div>
                        <label for="drawerClientFullName" class="block text-[12px] font-medium text-[#44546F] mb-1">Tên khách hàng / Studio</label>
                        <input type="text" id="drawerClientFullName" placeholder="Ví dụ: Chị Linh — Kineta Studio" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                    </div>
                    <div>
                        <label for="drawerClientUsername" class="block text-[12px] font-medium text-[#44546F] mb-1">Email hoặc Username cấp cho khách</label>
                        <input type="text" id="drawerClientUsername" placeholder="kineta@client.vn" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                    </div>
                    <div class="sm:col-span-2">
                        <label for="drawerClientEmail" class="block text-[12px] font-medium text-[#44546F] mb-1">Email nhận OTP &amp; thông báo bảo mật (tùy chọn)</label>
                        <input type="email" id="drawerClientEmail" placeholder="Để trống nếu Username đã là email" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                    </div>
                    <div class="sm:col-span-2">
                        <label for="drawerClientPassword" class="block text-[12px] font-medium text-[#44546F] mb-1">Mật khẩu khởi tạo (≥ 8 ký tự gồm chữ &amp; số)</label>
                        <div class="flex flex-wrap items-center gap-2">
                            <input type="text" id="drawerClientPassword" placeholder="Nhập hoặc bấm Tự tạo mật khẩu" class="flex-1 min-w-[180px] h-9 px-3 rounded-md border border-[#DFE1E6] font-mono text-[13px] focus:outline-none focus:border-[#0C66E4]">
                            <button type="button" id="generateClientPwdBtn" class="h-9 px-3 rounded-md border border-[#0C66E4]/30 bg-[#EBF3FF] hover:bg-[#DCEBFF] text-[12px] font-medium text-[#0C66E4]">
                                Tự tạo MK ngẫu nhiên
                            </button>
                            <button type="button" id="copyClientCredsBtn" class="h-9 px-3 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#172B4D]">
                                Copy
                            </button>
                        </div>
                    </div>
                </div>
            </div>

            <div class="pt-4 border-t border-[#EBECF0] space-y-3">
                <h3 class="text-[12px] font-semibold uppercase tracking-wider text-[#5E6C84]">Kênh báo Lead về Telegram</h3>
                <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    <div>
                        <label for="drawerTelegramToken" class="block text-[12px] font-medium text-[#44546F] mb-1">Telegram Bot Token</label>
                        <input type="text" id="drawerTelegramToken" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                    </div>
                    <div>
                        <label for="drawerTelegramChatId" class="block text-[12px] font-medium text-[#44546F] mb-1">Telegram Chat ID</label>
                        <input type="text" id="drawerTelegramChatId" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                    </div>
                </div>
            </div>

            <div class="pt-4 border-t border-[#EBECF0] space-y-3">
                <h3 class="text-[12px] font-semibold uppercase tracking-wider text-[#5E6C84]">Kênh báo Lead về Zalo OA / Webhook</h3>
                <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    <div>
                        <label for="drawerZaloAppId" class="block text-[12px] font-medium text-[#44546F] mb-1">Zalo App ID</label>
                        <input type="text" id="drawerZaloAppId" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                    </div>
                    <div>
                        <label for="drawerZaloSecretKey" class="block text-[12px] font-medium text-[#44546F] mb-1">Zalo Secret Key</label>
                        <input type="text" id="drawerZaloSecretKey" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                    </div>
                    <div>
                        <label for="drawerZaloRecipientId" class="block text-[12px] font-medium text-[#44546F] mb-1">Zalo Recipient (User ID)</label>
                        <input type="text" id="drawerZaloRecipientId" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                    </div>
                    <div>
                        <label for="drawerZaloWebhookUrl" class="block text-[12px] font-medium text-[#44546F] mb-1">Zalo Webhook URL</label>
                        <input type="text" id="drawerZaloWebhookUrl" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                    </div>
                    <div class="sm:col-span-2">
                        <label for="drawerZaloAccessToken" class="block text-[12px] font-medium text-[#44546F] mb-1">Zalo Access Token</label>
                        <textarea id="drawerZaloAccessToken" rows="2" class="w-full px-3 py-2 rounded-md border border-[#DFE1E6] text-[12px] font-mono focus:outline-none focus:border-[#0C66E4]"></textarea>
                    </div>
                    <div class="sm:col-span-2">
                        <label for="drawerZaloRefreshToken" class="block text-[12px] font-medium text-[#44546F] mb-1">Zalo Refresh Token</label>
                        <textarea id="drawerZaloRefreshToken" rows="2" class="w-full px-3 py-2 rounded-md border border-[#DFE1E6] text-[12px] font-mono focus:outline-none focus:border-[#0C66E4]"></textarea>
                    </div>
                </div>
            </div>
        </form>

        <div class="px-6 py-4 border-t border-[#EBECF0] bg-[#F8F9FA] flex items-center justify-end gap-2.5">
            <button type="button" id="cancelDrawerBtn" class="h-9 px-4 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[13px] font-medium text-[#172B4D]">Hủy</button>
            <button type="submit" form="clientDrawerForm" id="saveDrawerBtn" class="h-9 px-4 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[13px] font-medium">Lưu cấu hình</button>
        </div>
    </aside>

    <!-- Package Create/Edit Side Drawer (ADMIN ONLY) -->
    <div id="packageDrawerBackdrop" class="hidden fixed inset-0 z-40 bg-[#172B4D]/25"></div>
    <aside
        id="packageDrawer"
        aria-hidden="true"
        class="hidden fixed top-0 right-0 z-50 h-full w-full max-w-[580px] bg-white border-l border-[#DFE1E6] shadow-xl flex flex-col"
    >
        <div class="px-6 py-4 border-b border-[#EBECF0] flex items-center justify-between">
            <div>
                <h2 id="pkgDrawerTitle" class="text-[16px] font-semibold text-[#172B4D]">Thêm gói dịch vụ mới</h2>
                <p id="pkgDrawerSubtitle" class="text-[12px] text-[#5E6C84] mt-0.5">Đồng bộ trực tiếp lên Bảng giá Thiết kế hoặc Bảo trì ở trang chủ</p>
            </div>
            <button type="button" id="closePkgDrawerBtn" class="h-8 px-2.5 rounded-md border border-[#DFE1E6] text-[12px] font-medium text-[#5E6C84] hover:text-[#172B4D] hover:bg-[#F5F6F7]">Đóng</button>
        </div>

        <form id="packageDrawerForm" class="flex-1 overflow-y-auto px-6 py-5 space-y-4">
            <input type="hidden" id="pkgId" value="">

            <div class="grid grid-cols-1 sm:grid-cols-3 gap-3">
                <div>
                    <label for="pkgType" class="block text-[12px] font-medium text-[#44546F] mb-1">Phân loại <span class="text-[#B00020]">*</span></label>
                    <select id="pkgType" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] focus:outline-none focus:border-[#0C66E4]">
                        <option value="DESIGN">Thiết kế trọn gói</option>
                        <option value="CARE">Chăm sóc &amp; Bảo trì</option>
                    </select>
                </div>
                <div>
                    <label for="pkgSortOrder" class="block text-[12px] font-medium text-[#44546F] mb-1">Thứ tự hiển thị</label>
                    <input type="number" id="pkgSortOrder" value="1" min="0" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] tabular-nums focus:outline-none focus:border-[#0C66E4]">
                </div>
                <div>
                    <label for="pkgIsActive" class="block text-[12px] font-medium text-[#44546F] mb-1">Trạng thái</label>
                    <select id="pkgIsActive" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] focus:outline-none focus:border-[#0C66E4]">
                        <option value="true">Đang hiển thị</option>
                        <option value="false">Ẩn tạm thời</option>
                    </select>
                </div>
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                    <label for="pkgNameVi" class="block text-[12px] font-medium text-[#44546F] mb-1">Tên gói (Tiếng Việt) <span class="text-[#B00020]">*</span></label>
                    <input type="text" id="pkgNameVi" required placeholder="Vd: Studio Growth" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                </div>
                <div>
                    <label for="pkgNameEn" class="block text-[12px] font-medium text-[#44546F] mb-1">Tên gói (English)</label>
                    <input type="text" id="pkgNameEn" placeholder="Vd: Studio Growth" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                </div>
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                    <label for="pkgPriceVnd" class="block text-[12px] font-medium text-[#44546F] mb-1">Giá chính (VNĐ) <span class="text-[#B00020]">*</span></label>
                    <input type="number" id="pkgPriceVnd" required min="0" step="1000" placeholder="6900000" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] tabular-nums focus:outline-none focus:border-[#0C66E4]">
                </div>
                <div id="pkgCareYearlyWrap" class="hidden">
                    <label for="pkgYearlyPriceVnd" class="block text-[12px] font-medium text-[#44546F] mb-1">Giá theo năm / tháng (VNĐ)</label>
                    <div class="flex items-center gap-1.5">
                        <input type="number" id="pkgYearlyPriceVnd" min="0" step="1000" placeholder="792000" class="flex-1 h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] tabular-nums focus:outline-none focus:border-[#0C66E4]">
                        <button type="button" id="pkgAutoYearlyBtn" class="h-9 px-2.5 rounded-md border border-[#0C66E4]/30 bg-[#EBF3FF] text-[11px] font-medium text-[#0C66E4] shrink-0">-20%</button>
                    </div>
                </div>
                <div id="pkgDesignTimeWrap" class="grid grid-cols-2 gap-2">
                    <div>
                        <label id="pkgDeliveryViLabel" for="pkgDeliveryVi" class="block text-[12px] font-medium text-[#44546F] mb-1">Thời gian (VI)</label>
                        <input type="text" id="pkgDeliveryVi" placeholder="5 ngày" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                    </div>
                    <div>
                        <label id="pkgDeliveryEnLabel" for="pkgDeliveryEn" class="block text-[12px] font-medium text-[#44546F] mb-1">Thời gian (EN)</label>
                        <input type="text" id="pkgDeliveryEn" placeholder="5 days" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                    </div>
                </div>
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-3 items-end">
                <div>
                    <label for="pkgBadgeVi" class="block text-[12px] font-medium text-[#44546F] mb-1">Nhãn nổi bật (VI)</label>
                    <input type="text" id="pkgBadgeVi" placeholder="Phổ biến nhất / Khuyên dùng" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                </div>
                <div>
                    <label for="pkgBadgeEn" class="block text-[12px] font-medium text-[#44546F] mb-1">Nhãn nổi bật (EN)</label>
                    <input type="text" id="pkgBadgeEn" placeholder="Most Popular / Recommended" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                </div>
            </div>

            <div class="flex items-center gap-2 pt-1">
                <input type="checkbox" id="pkgIsFeatured" class="w-4 h-4 rounded border-[#DFE1E6] text-[#0C66E4] focus:ring-[#0C66E4]">
                <label for="pkgIsFeatured" class="text-[13px] font-medium text-[#172B4D] select-none">Đánh dấu gói nổi bật (viền nét đứt xanh + nút chính nổi bật)</label>
            </div>

            <div id="pkgDesignDescWrap" class="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                    <label for="pkgDescVi" class="block text-[12px] font-medium text-[#44546F] mb-1">Mô tả ngắn (Tiếng Việt)</label>
                    <textarea id="pkgDescVi" rows="2" placeholder="Dành cho doanh nghiệp chạy Ads..." class="w-full px-3 py-2 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]"></textarea>
                </div>
                <div>
                    <label for="pkgDescEn" class="block text-[12px] font-medium text-[#44546F] mb-1">Mô tả ngắn (English)</label>
                    <textarea id="pkgDescEn" rows="2" placeholder="Built for ongoing advertisers..." class="w-full px-3 py-2 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]"></textarea>
                </div>
            </div>

            <div>
                <label for="pkgFeaturesVi" class="block text-[12px] font-medium text-[#44546F] mb-1">Quyền lợi nổi bật (Tiếng Việt, mỗi ý 1 dòng) <span class="text-[#B00020]">*</span></label>
                <textarea id="pkgFeaturesVi" rows="4" required placeholder="Thiết kế riêng theo ngành&#10;Báo tin ngay về Zalo, Telegram" class="w-full px-3 py-2 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]"></textarea>
            </div>

            <div>
                <label for="pkgFeaturesEn" class="block text-[12px] font-medium text-[#44546F] mb-1">Quyền lợi nổi bật (English, mỗi ý 1 dòng)</label>
                <textarea id="pkgFeaturesEn" rows="4" placeholder="Custom industry design&#10;Instant Zalo & Telegram alerts" class="w-full px-3 py-2 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]"></textarea>
            </div>
        </form>

        <div class="px-6 py-4 border-t border-[#EBECF0] bg-[#F8F9FA] flex items-center justify-end gap-2.5">
            <button type="button" id="cancelPkgDrawerBtn" class="h-9 px-4 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[13px] font-medium text-[#172B4D]">Hủy</button>
            <button type="submit" form="packageDrawerForm" id="savePkgDrawerBtn" class="h-9 px-4 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[13px] font-medium">Lưu gói dịch vụ</button>
        </div>
    </aside>

    <!-- Admin Reset Client Password Modal -->
    <div id="adminResetPwdModal" class="hidden fixed inset-0 z-50 flex items-center justify-center bg-[#172B4D]/35 px-4">
        <div class="w-full max-w-[420px] bg-white border border-[#DFE1E6] rounded-xl shadow-xl p-6 space-y-4">
            <div class="flex items-center justify-between pb-3 border-b border-[#EBECF0]">
                <div>
                    <h3 class="text-[16px] font-semibold text-[#172B4D]">Đặt lại mật khẩu tài khoản</h3>
                    <p id="adminResetTargetLabel" class="text-[12px] text-[#5E6C84] mt-0.5"></p>
                </div>
                <button type="button" id="closeAdminResetModalBtn" class="text-[12px] font-medium text-[#5E6C84] hover:text-[#172B4D]">Đóng</button>
            </div>
            <form id="adminResetPwdForm" class="space-y-4">
                <input type="hidden" id="adminResetUserId" value="">
                <div>
                    <label for="adminResetNewPassword" class="block text-[12px] font-medium text-[#44546F] mb-1">Mật khẩu mới (≥ 8 ký tự gồm chữ &amp; số)</label>
                    <div class="flex items-center gap-2">
                        <input type="text" id="adminResetNewPassword" required minlength="8" class="flex-1 h-9 px-3 rounded-md border border-[#DFE1E6] font-mono text-[13px] focus:outline-none focus:border-[#0C66E4]">
                        <button type="button" id="adminResetGenPwdBtn" class="h-9 px-2.5 rounded-md border border-[#0C66E4]/30 bg-[#EBF3FF] text-[12px] font-medium text-[#0C66E4]">Tự tạo</button>
                        <button type="button" id="adminResetCopyPwdBtn" class="h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[12px] font-medium text-[#172B4D]">Copy</button>
                    </div>
                </div>
                <div class="flex justify-end gap-2 pt-2">
                    <button type="button" id="cancelAdminResetModalBtn" class="h-9 px-4 rounded-md border border-[#DFE1E6] bg-white text-[13px] font-medium text-[#172B4D]">Hủy</button>
                    <button type="submit" class="h-9 px-4 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[13px] font-medium">Xác nhận đặt lại</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Admin Edit User Email Modal -->
    <div id="adminEditEmailModal" class="hidden fixed inset-0 z-50 flex items-center justify-center bg-[#172B4D]/35 px-4">
        <div class="w-full max-w-[420px] bg-white border border-[#DFE1E6] rounded-xl shadow-xl p-6 space-y-4">
            <div class="flex items-center justify-between pb-3 border-b border-[#EBECF0]">
                <div>
                    <h3 class="text-[16px] font-semibold text-[#172B4D]">Cập nhật email nhận OTP</h3>
                    <p id="adminEditEmailTargetLabel" class="text-[12px] text-[#5E6C84] mt-0.5"></p>
                </div>
                <button type="button" id="closeAdminEditEmailBtn" class="text-[12px] font-medium text-[#5E6C84] hover:text-[#172B4D]">Đóng</button>
            </div>
            <form id="adminEditEmailForm" class="space-y-4">
                <input type="hidden" id="adminEditEmailUserId" value="">
                <div>
                    <label for="adminEditEmailInput" class="block text-[12px] font-medium text-[#44546F] mb-1">Email nhận mã OTP &amp; thông báo đổi mật khẩu</label>
                    <input type="email" id="adminEditEmailInput" placeholder="user@example.com" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                </div>
                <div class="flex justify-end gap-2 pt-2">
                    <button type="button" id="cancelAdminEditEmailBtn" class="h-9 px-4 rounded-md border border-[#DFE1E6] bg-white text-[13px] font-medium text-[#172B4D]">Hủy</button>
                    <button type="submit" class="h-9 px-4 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[13px] font-medium">Lưu email</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Project Create/Edit Side Drawer (ADMIN ONLY) -->
    <div id="projectDrawerBackdrop" class="hidden fixed inset-0 z-40 bg-[#172B4D]/25"></div>
    <aside
        id="projectDrawer"
        aria-hidden="true"
        class="hidden fixed top-0 right-0 z-50 h-full w-full max-w-[600px] bg-white border-l border-[#DFE1E6] shadow-xl flex flex-col"
    >
        <div class="px-6 py-4 border-b border-[#EBECF0] flex items-center justify-between">
            <div>
                <h2 id="projectDrawerTitle" class="text-[16px] font-semibold text-[#172B4D]">Tạo dự án thiết kế mới</h2>
                <p id="projectDrawerSubtitle" class="text-[12px] text-[#5E6C84] mt-0.5">Theo dõi tiến độ bàn giao, deadline và giá trị hợp đồng</p>
            </div>
            <button type="button" id="closeProjectDrawerBtn" class="h-8 px-2.5 rounded-md border border-[#DFE1E6] text-[12px] font-medium text-[#5E6C84] hover:text-[#172B4D]">Đóng</button>
        </div>

        <form id="projectDrawerForm" class="flex-1 overflow-y-auto px-6 py-5 space-y-4">
            <input type="hidden" id="projId" value="">
            <input type="hidden" id="projSourceLeadId" value="">
            <div id="projSourceLeadBanner" class="hidden rounded-md border border-[#BFD7F7] bg-[#EBF3FF] px-3 py-2 text-[12px] text-[#0C66E4]"></div>
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-3.5">
                <div class="sm:col-span-2">
                    <label for="projName" class="block text-[12px] font-medium text-[#44546F] mb-1">Tên dự án <span class="text-[#B00020]">*</span></label>
                    <input type="text" id="projName" required placeholder="Ví dụ: Landing Page Nha Khoa Minh Tâm" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                </div>
                <div>
                    <label for="projCustomerName" class="block text-[12px] font-medium text-[#44546F] mb-1">Tên khách hàng <span class="text-[#B00020]">*</span></label>
                    <input type="text" id="projCustomerName" required placeholder="Anh Minh / Chị Lan" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                </div>
                <div>
                    <label for="projCustomerPhone" class="block text-[12px] font-medium text-[#44546F] mb-1">Số điện thoại</label>
                    <input type="text" id="projCustomerPhone" placeholder="09xx xxx xxx" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] tabular-nums focus:outline-none focus:border-[#0C66E4]">
                </div>
                <div class="sm:col-span-2">
                    <label for="projCustomerContact" class="block text-[12px] font-medium text-[#44546F] mb-1">Zalo / Email liên hệ</label>
                    <input type="text" id="projCustomerContact" placeholder="Zalo hoặc email khách hàng" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                </div>
                <div>
                    <label for="projClientId" class="block text-[12px] font-medium text-[#44546F] mb-1">Gắn Landing Page tracking (nếu có)</label>
                    <select id="projClientId" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px]">
                        <option value="">-- Chưa gắn Landing Page --</option>
                    </select>
                </div>
                <div>
                    <label for="projPackageId" class="block text-[12px] font-medium text-[#44546F] mb-1">Chọn từ Bảng giá dịch vụ</label>
                    <select id="projPackageId" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px]">
                        <option value="">-- Chọn gói (tự điền giá) --</option>
                    </select>
                </div>
                <div>
                    <label for="projPackageName" class="block text-[12px] font-medium text-[#44546F] mb-1">Tên gói hợp đồng</label>
                    <input type="text" id="projPackageName" placeholder="Ví dụ: Gói Chuyên Sâu / Custom" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px]">
                </div>
                <div>
                    <label for="projStage" class="block text-[12px] font-medium text-[#44546F] mb-1">Giai đoạn hiện tại</label>
                    <select id="projStage" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px]">
                        <option value="NEW">01. Mới nhận</option>
                        <option value="BRIEFING">02. Lấy brief &amp; tư liệu</option>
                        <option value="DESIGN">03. Thiết kế UI/UX</option>
                        <option value="DEV">04. Code &amp; Tích hợp</option>
                        <option value="REVIEW">05. Khách duyệt / Sửa</option>
                        <option value="LAUNCHED">06. Đã bàn giao (Live)</option>
                        <option value="MAINTENANCE">07. Đang bảo trì</option>
                        <option value="CANCELLED">08. Đã hủy</option>
                    </select>
                </div>
                <div>
                    <label for="projStartDate" class="block text-[12px] font-medium text-[#44546F] mb-1">Ngày bắt đầu</label>
                    <input type="date" id="projStartDate" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] tabular-nums">
                </div>
                <div>
                    <label for="projDueDate" class="block text-[12px] font-medium text-[#44546F] mb-1">Hạn bàn giao (Deadline)</label>
                    <input type="date" id="projDueDate" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] tabular-nums">
                </div>
                <div>
                    <label for="projDeliveredAt" class="block text-[12px] font-medium text-[#44546F] mb-1">Ngày bàn giao thực tế</label>
                    <input type="date" id="projDeliveredAt" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] tabular-nums">
                </div>
                <div>
                    <label for="projDemoUrl" class="block text-[12px] font-medium text-[#44546F] mb-1">Link bản nháp / Demo</label>
                    <input type="url" id="projDemoUrl" placeholder="https://demo.landingstudio.info.vn/..." class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px]">
                </div>
                <div class="sm:col-span-2">
                    <label for="projLiveUrl" class="block text-[12px] font-medium text-[#44546F] mb-1">Domain chạy thật (Live URL)</label>
                    <input type="url" id="projLiveUrl" placeholder="https://khachhang.vn" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px]">
                </div>
            </div>

            <div class="pt-3 border-t border-[#EBECF0] space-y-3">
                <h3 class="text-[12px] font-semibold uppercase tracking-wider text-[#0C66E4]">Tài chính hợp đồng (VNĐ)</h3>
                <div class="grid grid-cols-1 sm:grid-cols-3 gap-3">
                    <div>
                        <label for="projContractVnd" class="block text-[12px] font-medium text-[#44546F] mb-1">Tổng giá trị HĐ</label>
                        <input type="number" id="projContractVnd" min="0" step="50000" value="0" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] tabular-nums">
                    </div>
                    <div>
                        <label for="projDepositTargetVnd" class="block text-[12px] font-medium text-[#44546F] mb-1">Tiền cọc thỏa thuận</label>
                        <input type="number" id="projDepositTargetVnd" min="0" step="50000" value="0" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] tabular-nums">
                    </div>
                    <div>
                        <label for="projMaintenanceFeeVnd" class="block text-[12px] font-medium text-[#44546F] mb-1">Phí bảo trì / tháng</label>
                        <input type="number" id="projMaintenanceFeeVnd" min="0" step="50000" value="0" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] tabular-nums">
                    </div>
                </div>

                <div id="projInitialDepositWrap" class="grid grid-cols-1 sm:grid-cols-2 gap-3 bg-[#EBF5EE]/60 border border-[#C5E2CE] rounded-lg p-3">
                    <div>
                        <label for="projInitialDepositVnd" class="block text-[12px] font-medium text-[#107E3E] mb-1">Đã nhận cọc ngay khi tạo (VNĐ)</label>
                        <input type="number" id="projInitialDepositVnd" min="0" step="50000" value="0" class="w-full h-9 px-3 rounded-md border border-[#C5E2CE] bg-white text-[13px] tabular-nums">
                    </div>
                    <div>
                        <label for="projInitialDepositMethod" class="block text-[12px] font-medium text-[#107E3E] mb-1">Hình thức nhận cọc</label>
                        <select id="projInitialDepositMethod" class="w-full h-9 px-2.5 rounded-md border border-[#C5E2CE] bg-white text-[13px]">
                            <option value="BANK_TRANSFER">Chuyển khoản</option>
                            <option value="CASH">Tiền mặt</option>
                            <option value="MOMO_EWALLET">MoMo / Ví điện tử</option>
                            <option value="CARD">Thẻ</option>
                            <option value="OTHER">Khác</option>
                        </select>
                    </div>
                </div>

                <div>
                    <label for="projNotes" class="block text-[12px] font-medium text-[#44546F] mb-1">Ghi chú yêu cầu thiết kế</label>
                    <textarea id="projNotes" rows="3" placeholder="Tone màu, tính năng đặc biệt, yêu cầu domain/Zalo OA..." class="w-full px-3 py-2 rounded-md border border-[#DFE1E6] text-[13px]"></textarea>
                </div>
            </div>
        </form>

        <div class="px-6 py-4 border-t border-[#EBECF0] bg-[#F8F9FA] flex items-center justify-between gap-2.5">
            <button type="button" id="deleteProjectDrawerBtn" class="hidden h-9 px-3.5 rounded-md border border-[#F5C2C7] bg-[#FDECEE] hover:bg-[#FAD7DC] text-[13px] font-medium text-[#B00020]">Xóa dự án</button>
            <div class="flex items-center gap-2 ml-auto">
                <button type="button" id="cancelProjectDrawerBtn" class="h-9 px-4 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[13px] font-medium text-[#172B4D]">Hủy</button>
                <button type="submit" form="projectDrawerForm" id="saveProjectDrawerBtn" class="h-9 px-4 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[13px] font-medium">Lưu dự án</button>
            </div>
        </div>
    </aside>

    <!-- Project Detail & Milestones Drawer (ADMIN ONLY) -->
    <div id="projectDetailBackdrop" class="hidden fixed inset-0 z-40 bg-[#172B4D]/25"></div>
    <aside
        id="projectDetailDrawer"
        aria-hidden="true"
        class="hidden fixed top-0 right-0 z-50 h-full w-full max-w-[640px] bg-white border-l border-[#DFE1E6] shadow-xl flex flex-col"
    >
        <div class="px-6 py-4 border-b border-[#EBECF0] flex items-start justify-between gap-3">
            <div class="min-w-0">
                <div class="flex items-center gap-2">
                    <span id="projDetailCode" class="px-2 py-0.5 rounded bg-[#EBF3FF] text-[#0C66E4] font-mono text-[11px] font-semibold"></span>
                    <select id="projDetailStageSelect" class="h-7 px-2 rounded border border-[#DFE1E6] bg-white text-[12px] font-medium text-[#172B4D]">
                        <option value="NEW">Mới nhận</option>
                        <option value="BRIEFING">Lấy brief</option>
                        <option value="DESIGN">Thiết kế UI</option>
                        <option value="DEV">Code &amp; Tích hợp</option>
                        <option value="REVIEW">Khách duyệt</option>
                        <option value="LAUNCHED">Đã bàn giao (Live)</option>
                        <option value="MAINTENANCE">Đang bảo trì</option>
                        <option value="CANCELLED">Đã hủy</option>
                    </select>
                </div>
                <h2 id="projDetailTitle" class="text-[16px] font-semibold text-[#172B4D] mt-1.5 truncate"></h2>
                <p id="projDetailSubtitle" class="text-[12px] text-[#5E6C84] mt-0.5"></p>
            </div>
            <div class="flex items-center gap-2 shrink-0">
                <button type="button" id="projDetailEditBtn" class="h-8 px-3 rounded-md border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#172B4D]">Sửa TT</button>
                <button type="button" id="closeProjectDetailBtn" class="h-8 px-2.5 rounded-md border border-[#DFE1E6] text-[12px] font-medium text-[#5E6C84] hover:text-[#172B4D]">Đóng</button>
            </div>
        </div>

        <div class="flex-1 overflow-y-auto px-6 py-5 space-y-5">
            <!-- Payment summary strip -->
            <div class="grid grid-cols-3 gap-3">
                <div class="rounded-lg border border-[#DFE1E6] bg-[#F8F9FA] p-3">
                    <div class="text-[11px] font-medium text-[#5E6C84]">Giá trị hợp đồng</div>
                    <div id="projDetailContractVnd" class="mt-1 text-[16px] font-semibold text-[#172B4D] tabular-nums">0đ</div>
                </div>
                <div class="rounded-lg border border-[#C5E2CE] bg-[#EBF5EE]/50 p-3">
                    <div class="text-[11px] font-medium text-[#107E3E]">Đã thực thu</div>
                    <div id="projDetailPaidVnd" class="mt-1 text-[16px] font-semibold text-[#107E3E] tabular-nums">0đ</div>
                </div>
                <div class="rounded-lg border border-[#F2DFB3] bg-[#FFF8E6]/60 p-3 flex flex-col justify-between">
                    <div>
                        <div class="text-[11px] font-medium text-[#9A6700]">Còn phải thu</div>
                        <div id="projDetailRemainingVnd" class="mt-1 text-[16px] font-semibold text-[#9A6700] tabular-nums">0đ</div>
                    </div>
                    <button type="button" id="projDetailQuickCollectBtn" class="mt-2 h-7 px-2 rounded bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[11px] font-medium self-start">+ Ghi thu tiền</button>
                </div>
            </div>

            <!-- Milestones checklist -->
            <div class="border border-[#DFE1E6] rounded-lg p-4 space-y-3">
                <div class="flex items-center justify-between gap-2">
                    <h3 class="text-[13px] font-semibold text-[#172B4D]">Checklist tiến độ thiết kế</h3>
                    <span id="projDetailProgressText" class="text-[12px] font-semibold text-[#0C66E4] tabular-nums">0%</span>
                </div>
                <div class="w-full h-2 rounded-full bg-[#EBECF0] overflow-hidden">
                    <div id="projDetailProgressBar" class="h-full rounded-full bg-[#0C66E4] transition-all" style="width: 0%"></div>
                </div>
                <div id="projDetailMilestonesList" class="divide-y divide-[#EBECF0]"></div>
                <form id="projAddMilestoneForm" class="pt-2 flex items-center gap-2">
                    <input type="text" id="projNewMilestoneTitle" required placeholder="Thêm đầu việc phát sinh..." class="flex-1 h-8 px-2.5 rounded-md border border-[#DFE1E6] text-[12px] focus:outline-none focus:border-[#0C66E4]">
                    <button type="submit" class="h-8 px-3 rounded-md border border-[#0C66E4]/30 bg-[#EBF3FF] hover:bg-[#DCEBFF] text-[12px] font-medium text-[#0C66E4]">+ Thêm bước</button>
                </form>
            </div>

            <!-- Linked cashflow entries -->
            <div class="border border-[#DFE1E6] rounded-lg overflow-hidden">
                <div class="px-4 py-3 border-b border-[#EBECF0] bg-[#F8F9FA] flex items-center justify-between">
                    <h3 class="text-[13px] font-semibold text-[#172B4D]">Lịch sử thu / chi của dự án</h3>
                </div>
                <table class="w-full text-left border-collapse text-[12px]">
                    <thead>
                        <tr class="border-b border-[#EBECF0] text-[11px] font-semibold uppercase text-[#5E6C84]">
                            <th class="px-3 py-2">Ngày</th>
                            <th class="px-3 py-2">Nội dung</th>
                            <th class="px-3 py-2">Trạng thái</th>
                            <th class="px-3 py-2 text-right">Số tiền</th>
                        </tr>
                    </thead>
                    <tbody id="projDetailEntriesBody" class="divide-y divide-[#EBECF0]"></tbody>
                </table>
            </div>
        </div>
    </aside>

    <!-- Cashflow Create/Edit Modal (ADMIN ONLY) -->
    <div id="cashflowModal" class="hidden fixed inset-0 z-50 flex items-center justify-center bg-[#172B4D]/35 px-4">
        <div class="w-full max-w-[540px] bg-white border border-[#DFE1E6] rounded-xl shadow-xl overflow-hidden flex flex-col max-h-[90vh]">
            <div class="px-6 py-4 border-b border-[#EBECF0] flex items-center justify-between">
                <div>
                    <h3 id="cashflowModalTitle" class="text-[16px] font-semibold text-[#172B4D]">Ghi nhận giao dịch Thu / Chi</h3>
                    <p class="text-[12px] text-[#5E6C84] mt-0.5">Cập nhật trực tiếp vào báo cáo dòng tiền và công nợ dự án</p>
                </div>
                <button type="button" id="closeCashflowModalBtn" class="text-[12px] font-medium text-[#5E6C84] hover:text-[#172B4D]">Đóng</button>
            </div>
            <form id="cashflowForm" class="p-6 overflow-y-auto space-y-4">
                <input type="hidden" id="cfId" value="">
                <input type="hidden" id="cfEntryType" value="INCOME">

                <div class="grid grid-cols-2 gap-2 p-1 rounded-lg bg-[#F5F6F7] border border-[#DFE1E6]">
                    <button type="button" id="cfTypeIncomeBtn" class="h-9 rounded-md text-[13px] font-semibold bg-[#107E3E] text-white transition-colors">
                        + Khoản Thu (INCOME)
                    </button>
                    <button type="button" id="cfTypeExpenseBtn" class="h-9 rounded-md text-[13px] font-medium text-[#5E6C84] hover:text-[#172B4D] transition-colors">
                        - Khoản Chi (EXPENSE)
                    </button>
                </div>

                <div class="grid grid-cols-1 sm:grid-cols-2 gap-3.5">
                    <div>
                        <label for="cfCategory" class="block text-[12px] font-medium text-[#44546F] mb-1">Danh mục <span class="text-[#B00020]">*</span></label>
                        <select id="cfCategory" required class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px]"></select>
                    </div>
                    <div>
                        <label for="cfAmountVnd" class="block text-[12px] font-medium text-[#44546F] mb-1">Số tiền (VNĐ) <span class="text-[#B00020]">*</span></label>
                        <input type="number" id="cfAmountVnd" required min="1000" step="1000" placeholder="3000000" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] tabular-nums">
                    </div>
                    <div class="sm:col-span-2">
                        <label for="cfTitle" class="block text-[12px] font-medium text-[#44546F] mb-1">Nội dung giao dịch <span class="text-[#B00020]">*</span></label>
                        <input type="text" id="cfTitle" required placeholder="Ví dụ: Cọc đợt 1 thiết kế Landing Page..." class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px]">
                    </div>
                    <div>
                        <label for="cfEntryDate" class="block text-[12px] font-medium text-[#44546F] mb-1">Ngày giao dịch <span class="text-[#B00020]">*</span></label>
                        <input type="date" id="cfEntryDate" required class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] tabular-nums">
                    </div>
                    <div>
                        <label for="cfStatus" class="block text-[12px] font-medium text-[#44546F] mb-1">Trạng thái</label>
                        <select id="cfStatus" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px]">
                            <option value="PAID">Đã thanh toán (PAID)</option>
                            <option value="PLANNED">Dự kiến / Chờ thu chi (PLANNED)</option>
                        </select>
                    </div>
                    <div>
                        <label for="cfPaymentMethod" class="block text-[12px] font-medium text-[#44546F] mb-1">Phương thức</label>
                        <select id="cfPaymentMethod" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px]">
                            <option value="BANK_TRANSFER">Chuyển khoản</option>
                            <option value="CASH">Tiền mặt</option>
                            <option value="MOMO_EWALLET">MoMo / Ví điện tử</option>
                            <option value="CARD">Thẻ</option>
                            <option value="OTHER">Khác</option>
                        </select>
                    </div>
                    <div>
                        <label for="cfProjectId" class="block text-[12px] font-medium text-[#44546F] mb-1">Gắn với Dự án (tùy chọn)</label>
                        <select id="cfProjectId" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px]">
                            <option value="">-- Chi phí / Thu chung Studio --</option>
                        </select>
                    </div>
                    <div class="sm:col-span-2">
                        <label for="cfCounterparty" class="block text-[12px] font-medium text-[#44546F] mb-1">Khách hàng / Nhà cung cấp</label>
                        <input type="text" id="cfCounterparty" placeholder="Tên khách, Cloudflare, OpenAI, CTV..." class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px]">
                    </div>
                    <div class="sm:col-span-2">
                        <label for="cfNote" class="block text-[12px] font-medium text-[#44546F] mb-1">Ghi chú thêm</label>
                        <textarea id="cfNote" rows="2" class="w-full px-3 py-2 rounded-md border border-[#DFE1E6] text-[13px]"></textarea>
                    </div>
                </div>
                <div class="flex justify-end gap-2 pt-2 border-t border-[#EBECF0]">
                    <button type="button" id="cancelCashflowModalBtn" class="h-9 px-4 rounded-md border border-[#DFE1E6] bg-white text-[13px] font-medium text-[#172B4D]">Hủy</button>
                    <button type="submit" id="submitCashflowBtn" class="h-9 px-4 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[13px] font-medium">Lưu giao dịch</button>
                </div>
            </form>
        </div>
    </div>
    <% } %>

    <!-- Change Password Modal (All Roles) -->
    <div id="changePasswordModal" class="hidden fixed inset-0 z-50 flex items-center justify-center bg-[#172B4D]/35 px-4">
        <div class="w-full max-w-[420px] bg-white border border-[#DFE1E6] rounded-xl shadow-xl p-6 space-y-4">
            <div class="flex items-center justify-between pb-3 border-b border-[#EBECF0]">
                <div>
                    <h3 class="text-[16px] font-semibold text-[#172B4D]">Đổi mật khẩu cá nhân</h3>
                    <p class="text-[12px] text-[#5E6C84] mt-0.5">Mật khẩu mới tối thiểu 8 ký tự, gồm chữ cái và chữ số.</p>
                </div>
                <button type="button" id="closeChangePwdBtn" class="text-[12px] font-medium text-[#5E6C84] hover:text-[#172B4D]">Đóng</button>
            </div>
            <form id="changePasswordForm" class="space-y-3.5">
                <div>
                    <label for="cpCurrentPassword" class="block text-[12px] font-medium text-[#44546F] mb-1">Mật khẩu hiện tại</label>
                    <input type="password" id="cpCurrentPassword" required class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                </div>
                <div>
                    <label for="cpNewPassword" class="block text-[12px] font-medium text-[#44546F] mb-1">Mật khẩu mới</label>
                    <input type="password" id="cpNewPassword" required minlength="8" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                </div>
                <div>
                    <label for="cpConfirmPassword" class="block text-[12px] font-medium text-[#44546F] mb-1">Xác nhận mật khẩu mới</label>
                    <input type="password" id="cpConfirmPassword" required minlength="8" class="w-full h-9 px-3 rounded-md border border-[#DFE1E6] text-[13px] focus:outline-none focus:border-[#0C66E4]">
                </div>
                <div class="flex justify-end gap-2 pt-2">
                    <button type="button" id="cancelChangePwdBtn" class="h-9 px-4 rounded-md border border-[#DFE1E6] bg-white text-[13px] font-medium text-[#172B4D]">Hủy</button>
                    <button type="submit" id="submitChangePwdBtn" class="h-9 px-4 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[13px] font-medium">Cập nhật mật khẩu</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Realtime Active Visitors Modal (All Roles, RBAC Scoped) -->
    <div id="realtimeModal" class="hidden fixed inset-0 z-50 flex items-center justify-center bg-[#172B4D]/35 px-4">
        <div class="w-full max-w-[680px] bg-white border border-[#DFE1E6] rounded-xl shadow-xl overflow-hidden flex flex-col max-h-[85vh]">
            <div class="px-6 py-4 border-b border-[#EBECF0] flex items-center justify-between">
                <div>
                    <h3 class="text-[16px] font-semibold text-[#172B4D]">Khách đang hoạt động (5 phút gần nhất)</h3>
                    <p class="text-[12px] text-[#5E6C84] mt-0.5">Tự động cập nhật từ phiên đọc trên các Landing Page thuộc quyền xem</p>
                </div>
                <button type="button" id="closeRealtimeModalBtn" class="h-8 px-3 rounded-md border border-[#DFE1E6] text-[12px] font-medium text-[#5E6C84] hover:text-[#172B4D]">Đóng</button>
            </div>
            <div id="realtimeModalBody" class="p-6 overflow-y-auto space-y-4 text-[13px]"></div>
        </div>
    </div>

    <!-- Lead Journey Detail Modal (All Roles, RBAC Scoped) -->
    <div id="leadJourneyModal" class="hidden fixed inset-0 z-50 flex items-center justify-center bg-[#172B4D]/35 px-4">
        <div class="w-full max-w-[540px] bg-white border border-[#DFE1E6] rounded-xl shadow-xl overflow-hidden flex flex-col max-h-[85vh]">
            <div class="px-6 py-4 border-b border-[#EBECF0] flex items-center justify-between">
                <div>
                    <h3 id="journeyModalTitle" class="text-[16px] font-semibold text-[#172B4D]">Hành trình trước khi gửi Form</h3>
                    <p id="journeyModalSubtitle" class="text-[12px] text-[#5E6C84] mt-0.5"></p>
                </div>
                <button type="button" id="closeJourneyModalBtn" class="h-8 px-3 rounded-md border border-[#DFE1E6] text-[12px] font-medium text-[#5E6C84] hover:text-[#172B4D]">Đóng</button>
            </div>
            <div id="journeyModalBody" class="p-6 overflow-y-auto space-y-4 text-[13px]"></div>
        </div>
    </div>

    <!-- Ad Spend Management Modal (All Roles, RBAC Scoped) -->
    <div id="adSpendModal" class="hidden fixed inset-0 z-50 flex items-center justify-center bg-[#172B4D]/35 px-4">
        <div class="w-full max-w-[680px] bg-white border border-[#DFE1E6] rounded-xl shadow-xl overflow-hidden flex flex-col max-h-[88vh]">
            <div class="px-6 py-4 border-b border-[#EBECF0] flex items-center justify-between">
                <div>
                    <h3 class="text-[16px] font-semibold text-[#172B4D]">Quản lý chi phí Quảng cáo (CPL &amp; ROAS)</h3>
                    <p class="text-[12px] text-[#5E6C84] mt-0.5">Nhập ngân sách đã chi để hệ thống tự đối chiếu CPL và tỷ suất ROAS theo chiến dịch</p>
                </div>
                <button type="button" id="closeAdSpendModalBtn" class="h-8 px-3 rounded-md border border-[#DFE1E6] text-[12px] font-medium text-[#5E6C84] hover:text-[#172B4D]">Đóng</button>
            </div>
            <div class="p-6 overflow-y-auto space-y-5">
                <form id="adSpendForm" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-6 gap-3 items-end bg-[#F8F9FA] p-4 rounded-lg border border-[#DFE1E6]">
                    <div class="lg:col-span-2">
                        <label for="adSpendClientId" class="block text-[11px] font-medium text-[#44546F] mb-1">Landing Page</label>
                        <select id="adSpendClientId" required class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px]"></select>
                    </div>
                    <div class="lg:col-span-2">
                        <label for="adSpendDate" class="block text-[11px] font-medium text-[#44546F] mb-1">Ngày chi</label>
                        <input type="date" id="adSpendDate" required class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] tabular-nums">
                    </div>
                    <div class="lg:col-span-2">
                        <label for="adSpendSource" class="block text-[11px] font-medium text-[#44546F] mb-1">Nguồn (UTM Source)</label>
                        <input type="text" id="adSpendSource" value="Facebook" placeholder="Facebook, TikTok, Google..." class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px]">
                    </div>
                    <div class="lg:col-span-2">
                        <label for="adSpendCampaign" class="block text-[11px] font-medium text-[#44546F] mb-1">Chiến dịch (UTM Campaign)</label>
                        <input type="text" id="adSpendCampaign" placeholder="(Không bắt buộc)" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px]">
                    </div>
                    <div class="lg:col-span-2">
                        <label for="adSpendAmount" class="block text-[11px] font-medium text-[#44546F] mb-1">Số tiền (VNĐ)</label>
                        <input type="number" id="adSpendAmount" required min="1000" step="1000" placeholder="2000000" class="w-full h-9 px-2.5 rounded-md border border-[#DFE1E6] bg-white text-[13px] tabular-nums">
                    </div>
                    <div class="lg:col-span-2 flex items-end gap-2">
                        <button type="submit" class="w-full h-9 px-3 rounded-md bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[13px] font-medium">+ Lưu chi phí</button>
                    </div>
                </form>

                <div class="border border-[#DFE1E6] rounded-lg overflow-hidden">
                    <table class="w-full text-left border-collapse text-[12px]">
                        <thead>
                            <tr class="bg-[#F8F9FA] border-b border-[#DFE1E6] text-[11px] font-semibold uppercase tracking-wider text-[#5E6C84]">
                                <th class="px-3 py-2.5">Ngày</th>
                                <th class="px-3 py-2.5">Landing Page</th>
                                <th class="px-3 py-2.5">Nguồn / Chiến dịch</th>
                                <th class="px-3 py-2.5 text-right">Số tiền (VNĐ)</th>
                                <th class="px-3 py-2.5 text-right">Xóa</th>
                            </tr>
                        </thead>
                        <tbody id="adSpendTableBody" class="divide-y divide-[#EBECF0]"></tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <!-- SAP Fiori Toast Banner -->
    <div
        id="toastBanner"
        class="hidden fixed bottom-5 right-5 z-[60] max-w-sm px-4 py-2.5 rounded-lg border border-[#DFE1E6] bg-[#172B4D] text-white text-[13px] shadow-lg"
        role="status"
    ></div>

    <script>
        window.ADMIN_CTX = "<%= ctx %>";
        window.__LS_AUTH__ = <%= authJson %>;
    </script>
    <script src="<%= ctx %>/assets/js/admin-cockpit.js?v=20261226-leadpool"></script>
    <% if (isAdmin) { %>
    <script src="<%= ctx %>/assets/js/admin-finance.js?v=20261225-finance-p1"></script>
    <% } %>
</body>
</html>
