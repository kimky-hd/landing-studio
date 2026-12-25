(function () {
    "use strict";

    var CTX = window.ADMIN_CTX || "";
    var AUTH = window.__LS_AUTH__ || { role: "ADMIN", isAdmin: true, fullName: "", username: "", allowedPageIds: [] };
    var API_BASE = CTX + "/api/admin";
    var AUTH_BASE = CTX + "/api/auth";

    var state = {
        activeTab: "overview",
        pageId: "ALL",
        fromDate: "",
        toDate: "",
        allTime: false,
        activePreset: "30",
        utmSource: "ALL",

        // Traffic log filters & pagination
        traffic: {
            utmMedium: "",
            utmCampaign: "",
            deviceType: "ALL",
            eventType: "ALL",
            keyword: "",
            page: 1,
            pageSize: 20,
            total: 0,
            totalPages: 1,
            items: []
        },

        // Leads filters & pagination
        leads: {
            status: "ALL",
            keyword: "",
            utmCampaign: "",
            sortBy: "created_at",
            sortDir: "DESC",
            page: 1,
            pageSize: 20,
            total: 0,
            totalPages: 1,
            items: []
        },

        // Clients (Pages) filters
        clientSearch: "",
        clientStatus: "ALL",
        clientPageType: "ALL",
        activePageType: "LEAD_GEN",
        clients: [],

        // Users (Admin only)
        userSearch: "",
        userRole: "ALL",
        userActive: "ALL",
        users: [],

        // Packages (Admin only)
        pkgType: "ALL",
        pkgStatus: "ALL",
        pkgSearch: "",
        packages: [],

        sortKey: "leads",
        sortDir: "desc",
        overview: null,
        realtime: null,
        eventSource: null,
        sseConnected: false,
        liveFeed: [],
        autoRefreshTimer: null,
        distinctUtmSources: [],
        dailyChart: null,
        utmChart: null,
        hourlyChart: null,

        media: {
            initialized: false,
            viewMode: "stock",
            provider: "auto",
            category: "all",
            orientation: "all",
            query: "",
            page: 1,
            perPage: 12,
            total: 0,
            items: [],
            providers: [],
            categories: [],
            bookmarkedUrls: []
        }
    };

    var TAB_HEADERS = {
        overview: {
            title: "Thống kê Traffic & Hiệu suất Chuyển đổi",
            subtitle: "Theo dõi lưu lượng truy cập, khách duy nhất, tỷ lệ chuyển đổi và lịch sử traffic chi tiết."
        },
        leads: {
            title: "Danh sách Leads Khách hàng",
            subtitle: "Lọc nâng cao, cập nhật trạng thái chăm sóc và xuất báo cáo danh sách khách hàng."
        },
        clients: {
            title: "Quản lý Danh sách Landing Pages",
            subtitle: "Quản lý tên miền, cấp tài khoản Client Portal, mã nhúng đo lường và kênh báo Lead."
        },
        packages: {
            title: "Quản lý Bảng giá Thiết kế & Bảo trì",
            subtitle: "Thêm, chỉnh sửa, sắp xếp, ẩn/hiện hoặc xóa các gói dịch vụ hiển thị trực tiếp trên trang chủ."
        },
        users: {
            title: "Quản lý Tài khoản Khách hàng & Quản trị",
            subtitle: "Theo dõi danh sách tài khoản, đặt lại mật khẩu và khóa/mở khóa quyền đăng nhập."
        },
        media: {
            title: "Thư viện Ảnh Miễn Phí Bản Quyền",
            subtitle: "Tìm và lấy nhanh đường dẫn ảnh chuẩn thương mại cho các dự án Landing Page."
        }
    };

    var UTM_COLORS = {
        Facebook: "#0C66E4",
        Google: "#107E3E",
        TikTok: "#172B4D",
        Direct: "#5E6C84",
        "Khác": "#B8C2CC"
    };

    function init() {
        var shellName = byId("shellFullName");
        if (shellName) {
            shellName.textContent = AUTH.fullName || AUTH.username || "User";
        }

        applyDatePreset("30", false);
        bindEvents();

        loadClients(false).then(function () {
            refreshAllActiveData();
            loadRealtime(false);
            connectRealtimeStream();
        });

        setInterval(function () {
            if (document.visibilityState === "visible") {
                if (!state.sseConnected) {
                    refreshAllActiveData();
                    loadRealtime(false);
                } else {
                    loadRealtime(false);
                }
            }
        }, 12000);
    }

    function bindEvents() {
        document.querySelectorAll(".fiori-tab-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                switchTab(btn.getAttribute("data-tab"));
            });
        });

        document.querySelectorAll(".preset-range-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                applyDatePreset(btn.getAttribute("data-range"), true);
            });
        });

        if (byId("applyFilterBtn")) {
            byId("applyFilterBtn").addEventListener("click", function () {
                syncFiltersFromInputs(false);
                state.traffic.page = 1;
                state.leads.page = 1;
                refreshAllActiveData();
            });
        }

        if (byId("resetFilterBtn")) {
            byId("resetFilterBtn").addEventListener("click", resetAllAnalyticsFilters);
        }

        if (byId("filterClientId")) {
            byId("filterClientId").addEventListener("change", function () {
                syncFiltersFromInputs(false);
                state.traffic.page = 1;
                state.leads.page = 1;
                refreshAllActiveData();
                connectRealtimeStream();
            });
        }

        if (byId("clearLiveFeedBtn")) {
            byId("clearLiveFeedBtn").addEventListener("click", function () {
                state.liveFeed = [];
                renderLiveEventFeed();
                loadRealtime(false);
                refreshAllActiveData();
            });
        }

        if (byId("filterUtmSource")) {
            byId("filterUtmSource").addEventListener("change", function () {
                syncFiltersFromInputs(false);
                state.traffic.page = 1;
                state.leads.page = 1;
                refreshAllActiveData();
            });
        }

        if (byId("exportExcelBtn")) {
            byId("exportExcelBtn").addEventListener("click", function () {
                var exportType = state.activeTab === "leads" ? "leads" : "traffic";
                triggerExport(exportType, "xlsx");
            });
        }
        if (byId("exportPdfBtn")) {
            byId("exportPdfBtn").addEventListener("click", function () {
                var exportType = state.activeTab === "leads" ? "leads" : "traffic";
                triggerExport(exportType, "pdf");
            });
        }
        if (byId("exportOverviewExcelBtn")) {
            byId("exportOverviewExcelBtn").addEventListener("click", function () {
                triggerExport("overview", "xlsx");
            });
        }

        if (byId("realtimePillBtn")) {
            byId("realtimePillBtn").addEventListener("click", function () {
                loadRealtime(true);
            });
        }
        if (byId("closeRealtimeModalBtn")) {
            byId("closeRealtimeModalBtn").addEventListener("click", function () {
                byId("realtimeModal").classList.add("hidden");
            });
        }
        if (byId("closeJourneyModalBtn")) {
            byId("closeJourneyModalBtn").addEventListener("click", function () {
                byId("leadJourneyModal").classList.add("hidden");
            });
        }
        if (byId("openAdSpendModalBtn")) {
            byId("openAdSpendModalBtn").addEventListener("click", openAdSpendModal);
        }
        if (byId("closeAdSpendModalBtn")) {
            byId("closeAdSpendModalBtn").addEventListener("click", function () {
                byId("adSpendModal").classList.add("hidden");
            });
        }
        if (byId("adSpendForm")) {
            byId("adSpendForm").addEventListener("submit", handleCreateAdSpend);
        }

        if (byId("exportTrafficExcelBtn")) {
            byId("exportTrafficExcelBtn").addEventListener("click", function () {
                triggerExport("traffic", "xlsx");
            });
        }
        if (byId("exportTrafficPdfBtn")) {
            byId("exportTrafficPdfBtn").addEventListener("click", function () {
                triggerExport("traffic", "pdf");
            });
        }

        document.querySelectorAll(".sort-th").forEach(function (th) {
            th.addEventListener("click", function () {
                var key = th.getAttribute("data-sort-key");
                if (state.sortKey === key) {
                    state.sortDir = state.sortDir === "asc" ? "desc" : "asc";
                } else {
                    state.sortKey = key;
                    state.sortDir = key === "clientName" ? "asc" : "desc";
                }
                renderOverviewPagesTable();
            });
        });

        // Traffic log filters & pagination
        if (byId("trafficApplyBtn")) {
            byId("trafficApplyBtn").addEventListener("click", function () {
                syncTrafficFiltersFromInputs();
                state.traffic.page = 1;
                loadTraffic();
            });
        }
        if (byId("trafficResetBtn")) {
            byId("trafficResetBtn").addEventListener("click", function () {
                byId("trafficKeywordInput").value = "";
                if (byId("trafficEventFilter")) byId("trafficEventFilter").value = "ALL";
                byId("trafficDeviceFilter").value = "ALL";
                if (byId("trafficUtmMediumInput")) byId("trafficUtmMediumInput").value = "";
                byId("trafficUtmCampaignInput").value = "";
                syncTrafficFiltersFromInputs();
                state.traffic.page = 1;
                loadTraffic();
            });
        }
        if (byId("trafficEventFilter")) {
            byId("trafficEventFilter").addEventListener("change", function () {
                syncTrafficFiltersFromInputs();
                state.traffic.page = 1;
                loadTraffic();
            });
        }
        if (byId("trafficKeywordInput")) {
            byId("trafficKeywordInput").addEventListener("keydown", function (e) {
                if (e.key === "Enter") {
                    e.preventDefault();
                    syncTrafficFiltersFromInputs();
                    state.traffic.page = 1;
                    loadTraffic();
                }
            });
        }
        if (byId("trafficPrevBtn")) {
            byId("trafficPrevBtn").addEventListener("click", function () {
                if (state.traffic.page > 1) {
                    state.traffic.page -= 1;
                    loadTraffic();
                }
            });
        }
        if (byId("trafficNextBtn")) {
            byId("trafficNextBtn").addEventListener("click", function () {
                if (state.traffic.page < state.traffic.totalPages) {
                    state.traffic.page += 1;
                    loadTraffic();
                }
            });
        }

        // Leads filters & pagination
        if (byId("leadApplyBtn")) {
            byId("leadApplyBtn").addEventListener("click", function () {
                syncLeadFiltersFromInputs();
                state.leads.page = 1;
                loadLeads();
            });
        }
        if (byId("leadResetBtn")) {
            byId("leadResetBtn").addEventListener("click", function () {
                byId("leadSearchInput").value = "";
                byId("leadStatusFilter").value = "ALL";
                byId("leadUtmCampaignInput").value = "";
                byId("leadSortBy").value = "created_at";
                byId("leadSortDir").value = "DESC";
                syncLeadFiltersFromInputs();
                state.leads.page = 1;
                loadLeads();
            });
        }
        if (byId("leadSearchInput")) {
            byId("leadSearchInput").addEventListener("keydown", function (e) {
                if (e.key === "Enter") {
                    e.preventDefault();
                    syncLeadFiltersFromInputs();
                    state.leads.page = 1;
                    loadLeads();
                }
            });
        }
        if (byId("leadStatusFilter")) {
            byId("leadStatusFilter").addEventListener("change", function () {
                syncLeadFiltersFromInputs();
                state.leads.page = 1;
                loadLeads();
            });
        }
        if (byId("leadsPrevBtn")) {
            byId("leadsPrevBtn").addEventListener("click", function () {
                if (state.leads.page > 1) {
                    state.leads.page -= 1;
                    loadLeads();
                }
            });
        }
        if (byId("leadsNextBtn")) {
            byId("leadsNextBtn").addEventListener("click", function () {
                if (state.leads.page < state.leads.totalPages) {
                    state.leads.page += 1;
                    loadLeads();
                }
            });
        }

        // Logout & Change Password (All Roles)
        if (byId("logoutBtn")) {
            byId("logoutBtn").addEventListener("click", function () {
                fetch(AUTH_BASE + "/logout", { method: "POST", credentials: "same-origin" })
                    .finally(function () {
                        window.location.href = CTX + "/admin/login.jsp?loggedOut=1";
                    });
            });
        }
        if (byId("openChangePasswordBtn")) {
            byId("openChangePasswordBtn").addEventListener("click", openChangePasswordModal);
        }
        if (byId("closeChangePwdBtn")) {
            byId("closeChangePwdBtn").addEventListener("click", closeChangePasswordModal);
        }
        if (byId("cancelChangePwdBtn")) {
            byId("cancelChangePwdBtn").addEventListener("click", closeChangePasswordModal);
        }
        if (byId("changePasswordForm")) {
            byId("changePasswordForm").addEventListener("submit", handleChangePasswordSubmit);
        }

        // Admin-only bindings
        if (AUTH.isAdmin) {
            bindAdminOnlyEvents();
        }
    }

    function bindAdminOnlyEvents() {
        if (byId("clientApplyBtn")) {
            byId("clientApplyBtn").addEventListener("click", function () {
                state.clientSearch = (byId("clientSearchInput").value || "").trim();
                state.clientStatus = byId("clientStatusFilter").value || "ALL";
                state.clientPageType = byId("clientPageTypeFilter") ? (byId("clientPageTypeFilter").value || "ALL") : "ALL";
                loadClients(true);
            });
        }
        if (byId("clientResetBtn")) {
            byId("clientResetBtn").addEventListener("click", function () {
                byId("clientSearchInput").value = "";
                byId("clientStatusFilter").value = "ALL";
                if (byId("clientPageTypeFilter")) byId("clientPageTypeFilter").value = "ALL";
                state.clientSearch = "";
                state.clientStatus = "ALL";
                state.clientPageType = "ALL";
                loadClients(true);
            });
        }
        if (byId("clientPageTypeFilter")) {
            byId("clientPageTypeFilter").addEventListener("change", function () {
                state.clientPageType = this.value || "ALL";
                loadClients(true);
            });
        }
        if (byId("clientSearchInput")) {
            byId("clientSearchInput").addEventListener("keydown", function (e) {
                if (e.key === "Enter") {
                    e.preventDefault();
                    state.clientSearch = (byId("clientSearchInput").value || "").trim();
                    state.clientStatus = byId("clientStatusFilter").value || "ALL";
                    state.clientPageType = byId("clientPageTypeFilter") ? (byId("clientPageTypeFilter").value || "ALL") : "ALL";
                    loadClients(true);
                }
            });
        }

        if (byId("openCreateClientBtn")) {
            byId("openCreateClientBtn").addEventListener("click", function () {
                openClientDrawer(null);
            });
        }
        if (byId("closeDrawerBtn")) byId("closeDrawerBtn").addEventListener("click", closeClientDrawer);
        if (byId("cancelDrawerBtn")) byId("cancelDrawerBtn").addEventListener("click", closeClientDrawer);
        if (byId("clientDrawerBackdrop")) byId("clientDrawerBackdrop").addEventListener("click", closeClientDrawer);

        if (byId("clientDrawerForm")) byId("clientDrawerForm").addEventListener("submit", handleSaveClient);
        if (byId("regenerateKeyBtn")) byId("regenerateKeyBtn").addEventListener("click", handleRegenerateKey);
        if (byId("drawerCopyScriptBtn")) {
            byId("drawerCopyScriptBtn").addEventListener("click", function () {
                var key = byId("drawerApiKey").value;
                if (key) copyTrackingSnippet(key);
            });
        }

        if (byId("generateClientPwdBtn")) {
            byId("generateClientPwdBtn").addEventListener("click", function () {
                byId("drawerClientPassword").value = generateStrongPassword(10);
            });
        }
        if (byId("copyClientCredsBtn")) {
            byId("copyClientCredsBtn").addEventListener("click", function () {
                var u = byId("drawerClientUsername").value.trim();
                var p = byId("drawerClientPassword").value;
                if (!u && !p) {
                    showToast("Chưa có thông tin tài khoản để copy", true);
                    return;
                }
                var text = u ? ("Tài khoản: " + u + (p ? "\nMật khẩu: " + p : "")) : p;
                copyTextValue(text, "Đã copy thông tin đăng nhập khách hàng");
            });
        }

        // Users tab
        if (byId("userApplyBtn")) {
            byId("userApplyBtn").addEventListener("click", function () {
                state.userSearch = (byId("userSearchInput").value || "").trim();
                state.userRole = byId("userRoleFilter").value || "ALL";
                state.userActive = byId("userActiveFilter").value || "ALL";
                loadUsers();
            });
        }
        if (byId("userResetBtn")) {
            byId("userResetBtn").addEventListener("click", function () {
                byId("userSearchInput").value = "";
                byId("userRoleFilter").value = "ALL";
                byId("userActiveFilter").value = "ALL";
                state.userSearch = "";
                state.userRole = "ALL";
                state.userActive = "ALL";
                loadUsers();
            });
        }
        if (byId("userSearchInput")) {
            byId("userSearchInput").addEventListener("keydown", function (e) {
                if (e.key === "Enter") {
                    e.preventDefault();
                    state.userSearch = (byId("userSearchInput").value || "").trim();
                    state.userRole = byId("userRoleFilter").value || "ALL";
                    state.userActive = byId("userActiveFilter").value || "ALL";
                    loadUsers();
                }
            });
        }

        // Admin reset user password modal
        if (byId("closeAdminResetModalBtn")) byId("closeAdminResetModalBtn").addEventListener("click", closeAdminResetModal);
        if (byId("cancelAdminResetModalBtn")) byId("cancelAdminResetModalBtn").addEventListener("click", closeAdminResetModal);
        if (byId("adminResetGenPwdBtn")) {
            byId("adminResetGenPwdBtn").addEventListener("click", function () {
                byId("adminResetNewPassword").value = generateStrongPassword(10);
            });
        }
        if (byId("adminResetCopyPwdBtn")) {
            byId("adminResetCopyPwdBtn").addEventListener("click", function () {
                var val = byId("adminResetNewPassword").value;
                if (val) copyTextValue(val, "Đã copy mật khẩu mới");
            });
        }
        if (byId("adminResetPwdForm")) {
            byId("adminResetPwdForm").addEventListener("submit", handleAdminResetPasswordSubmit);
        }
        if (byId("closeAdminEditEmailBtn")) {
            byId("closeAdminEditEmailBtn").addEventListener("click", closeAdminEditEmailModal);
        }
        if (byId("cancelAdminEditEmailBtn")) {
            byId("cancelAdminEditEmailBtn").addEventListener("click", closeAdminEditEmailModal);
        }
        if (byId("adminEditEmailForm")) {
            byId("adminEditEmailForm").addEventListener("submit", handleAdminEditEmailSubmit);
        }

        // Packages CRUD bindings
        if (byId("pkgApplyBtn")) {
            byId("pkgApplyBtn").addEventListener("click", function () {
                state.pkgType = byId("pkgTypeFilter").value || "ALL";
                state.pkgStatus = byId("pkgStatusFilter").value || "ALL";
                state.pkgSearch = (byId("pkgSearchInput").value || "").trim();
                loadPackages();
            });
        }
        if (byId("pkgResetBtn")) {
            byId("pkgResetBtn").addEventListener("click", function () {
                byId("pkgTypeFilter").value = "ALL";
                byId("pkgStatusFilter").value = "ALL";
                byId("pkgSearchInput").value = "";
                state.pkgType = "ALL";
                state.pkgStatus = "ALL";
                state.pkgSearch = "";
                loadPackages();
            });
        }
        if (byId("pkgSearchInput")) {
            byId("pkgSearchInput").addEventListener("keydown", function (e) {
                if (e.key === "Enter") {
                    e.preventDefault();
                    state.pkgType = byId("pkgTypeFilter").value || "ALL";
                    state.pkgStatus = byId("pkgStatusFilter").value || "ALL";
                    state.pkgSearch = (byId("pkgSearchInput").value || "").trim();
                    loadPackages();
                }
            });
        }
        if (byId("pkgTypeFilter")) {
            byId("pkgTypeFilter").addEventListener("change", function () {
                state.pkgType = this.value || "ALL";
                loadPackages();
            });
        }
        if (byId("pkgStatusFilter")) {
            byId("pkgStatusFilter").addEventListener("change", function () {
                state.pkgStatus = this.value || "ALL";
                loadPackages();
            });
        }
        if (byId("openCreatePackageBtn")) {
            byId("openCreatePackageBtn").addEventListener("click", function () {
                openPackageDrawer(null);
            });
        }
        if (byId("closePkgDrawerBtn")) byId("closePkgDrawerBtn").addEventListener("click", closePackageDrawer);
        if (byId("cancelPkgDrawerBtn")) byId("cancelPkgDrawerBtn").addEventListener("click", closePackageDrawer);
        if (byId("packageDrawerBackdrop")) byId("packageDrawerBackdrop").addEventListener("click", closePackageDrawer);
        if (byId("pkgType")) byId("pkgType").addEventListener("change", syncPackageDrawerTypeFields);
        if (byId("pkgAutoYearlyBtn")) {
            byId("pkgAutoYearlyBtn").addEventListener("click", function () {
                var base = Number(byId("pkgPriceVnd").value || 0);
                if (base > 0) {
                    byId("pkgYearlyPriceVnd").value = Math.round((base * 0.8) / 1000) * 1000;
                }
            });
        }
        if (byId("packageDrawerForm")) {
            byId("packageDrawerForm").addEventListener("submit", handleSavePackage);
        }

        bindMediaEvents();
    }

    function switchTab(tab) {
        if (!tab || !TAB_HEADERS[tab]) return;
        if (!AUTH.isAdmin && (tab === "clients" || tab === "packages" || tab === "users" || tab === "media")) {
            return;
        }
        state.activeTab = tab;

        document.querySelectorAll(".fiori-tab-btn").forEach(function (btn) {
            btn.classList.toggle("active", btn.getAttribute("data-tab") === tab);
        });
        document.querySelectorAll(".tab-panel").forEach(function (panel) {
            panel.classList.toggle("hidden", panel.id !== "tab-" + tab);
        });

        var showSharedAnalyticsBar = (tab === "overview" || tab === "leads");
        if (byId("analyticsExportActions")) {
            byId("analyticsExportActions").classList.toggle("hidden", !showSharedAnalyticsBar);
        }
        if (byId("analyticsFilterBar")) {
            byId("analyticsFilterBar").classList.toggle("hidden", !showSharedAnalyticsBar);
        }

        byId("pageTitle").textContent = TAB_HEADERS[tab].title;
        byId("pageSubtitle").textContent = TAB_HEADERS[tab].subtitle;
        updateExportButtonLabels(tab);

        if (tab === "overview") {
            loadOverview();
            loadTraffic();
        } else if (tab === "leads") {
            loadLeads();
        } else if (tab === "clients") {
            loadClients(true);
        } else if (tab === "packages") {
            loadPackages();
        } else if (tab === "users") {
            loadUsers();
        } else if (tab === "media") {
            ensureMediaTabReady();
        }
    }

    function updateExportButtonLabels(tab) {
        var excelBtn = byId("exportExcelBtn");
        var pdfBtn = byId("exportPdfBtn");
        if (!excelBtn || !pdfBtn) return;
        if (tab === "leads") {
            excelBtn.textContent = "Xuất Excel Leads (.xlsx)";
            pdfBtn.textContent = "Xuất PDF Leads";
        } else {
            excelBtn.textContent = "Xuất Excel Traffic (.xlsx)";
            pdfBtn.textContent = "Xuất PDF Traffic";
        }
    }

    function applyDatePreset(preset, refreshNow) {
        var now = new Date();
        state.activePreset = preset;
        state.allTime = (preset === "all");

        var fromInput = byId("filterFromDate");
        var toInput = byId("filterToDate");

        if (state.allTime) {
            state.fromDate = "";
            state.toDate = "";
            if (fromInput) fromInput.value = "";
            if (toInput) toInput.value = "";
        } else {
            var toDateObj = now;
            var fromDateObj;
            if (preset === "today") {
                fromDateObj = now;
            } else if (preset === "yesterday") {
                var yest = new Date(now.getFullYear(), now.getMonth(), now.getDate() - 1);
                fromDateObj = yest;
                toDateObj = yest;
            } else if (preset === "7") {
                fromDateObj = new Date(now.getFullYear(), now.getMonth(), now.getDate() - 6);
            } else if (preset === "month") {
                fromDateObj = new Date(now.getFullYear(), now.getMonth(), 1);
            } else {
                fromDateObj = new Date(now.getFullYear(), now.getMonth(), now.getDate() - 29);
            }
            state.fromDate = formatIsoDate(fromDateObj);
            state.toDate = formatIsoDate(toDateObj);
            if (fromInput) fromInput.value = state.fromDate;
            if (toInput) toInput.value = state.toDate;
        }

        highlightPresetButton(preset);
        updateRangeSummaryLabel();

        if (refreshNow) {
            state.traffic.page = 1;
            state.leads.page = 1;
            refreshAllActiveData();
        }
    }

    function highlightPresetButton(preset) {
        document.querySelectorAll(".preset-range-btn").forEach(function (btn) {
            var isMatch = btn.getAttribute("data-range") === preset;
            btn.classList.toggle("text-[#0C66E4]", isMatch);
            btn.classList.toggle("bg-white", isMatch);
            btn.classList.toggle("border-[#0C66E4]/30", isMatch);
            btn.classList.toggle("text-[#44546F]", !isMatch);
            btn.classList.toggle("bg-[#F8F9FA]", !isMatch);
        });
    }

    function updateRangeSummaryLabel() {
        var label = byId("activeRangeSummary");
        if (!label) return;
        if (state.allTime) {
            label.textContent = "Đang xem: Toàn thời gian";
        } else {
            label.textContent = "Khoảng lọc: " + formatShortDateYear(state.fromDate) + " – " + formatShortDateYear(state.toDate);
        }
    }

    function syncFiltersFromInputs(keepPreset) {
        var pageSelect = byId("filterClientId");
        state.pageId = pageSelect ? (pageSelect.value || "ALL") : "ALL";
        var f = byId("filterFromDate").value;
        var t = byId("filterToDate").value;
        if (!keepPreset && (f !== state.fromDate || t !== state.toDate)) {
            if (f || t) {
                state.allTime = false;
                state.activePreset = "custom";
                highlightPresetButton("");
            }
        }
        state.fromDate = f || "";
        state.toDate = t || "";
        if (!state.fromDate && !state.toDate) {
            state.allTime = true;
        } else {
            state.allTime = false;
        }
        state.utmSource = byId("filterUtmSource").value || "ALL";
        updateRangeSummaryLabel();
    }

    function resetAllAnalyticsFilters() {
        if (AUTH.isAdmin && byId("filterClientId")) {
            byId("filterClientId").value = "ALL";
            state.pageId = "ALL";
        }
        byId("filterUtmSource").value = "ALL";
        state.utmSource = "ALL";
        if (byId("trafficKeywordInput")) byId("trafficKeywordInput").value = "";
        if (byId("trafficEventFilter")) byId("trafficEventFilter").value = "ALL";
        if (byId("trafficDeviceFilter")) byId("trafficDeviceFilter").value = "ALL";
        if (byId("trafficUtmMediumInput")) byId("trafficUtmMediumInput").value = "";
        if (byId("trafficUtmCampaignInput")) byId("trafficUtmCampaignInput").value = "";
        syncTrafficFiltersFromInputs();
        if (byId("leadSearchInput")) byId("leadSearchInput").value = "";
        if (byId("leadStatusFilter")) byId("leadStatusFilter").value = "ALL";
        if (byId("leadUtmCampaignInput")) byId("leadUtmCampaignInput").value = "";
        if (byId("leadSortBy")) byId("leadSortBy").value = "created_at";
        if (byId("leadSortDir")) byId("leadSortDir").value = "DESC";
        syncLeadFiltersFromInputs();
        applyDatePreset("30", true);
    }

    function syncTrafficFiltersFromInputs() {
        state.traffic.keyword = byId("trafficKeywordInput") ? byId("trafficKeywordInput").value.trim() : "";
        state.traffic.eventType = byId("trafficEventFilter") ? byId("trafficEventFilter").value : "ALL";
        state.traffic.deviceType = byId("trafficDeviceFilter") ? byId("trafficDeviceFilter").value : "ALL";
        state.traffic.utmMedium = byId("trafficUtmMediumInput") ? byId("trafficUtmMediumInput").value.trim() : "";
        state.traffic.utmCampaign = byId("trafficUtmCampaignInput") ? byId("trafficUtmCampaignInput").value.trim() : "";
    }

    function syncLeadFiltersFromInputs() {
        state.leads.keyword = byId("leadSearchInput") ? byId("leadSearchInput").value.trim() : "";
        state.leads.status = byId("leadStatusFilter") ? byId("leadStatusFilter").value : "ALL";
        state.leads.utmCampaign = byId("leadUtmCampaignInput") ? byId("leadUtmCampaignInput").value.trim() : "";
        state.leads.sortBy = byId("leadSortBy") ? byId("leadSortBy").value : "created_at";
        state.leads.sortDir = byId("leadSortDir") ? byId("leadSortDir").value : "DESC";
    }

    function refreshAllActiveData() {
        if (state.activeTab === "overview") {
            loadOverview();
            loadTraffic();
        } else if (state.activeTab === "leads") {
            loadLeads();
        } else if (state.activeTab === "clients") {
            loadClients(true);
        } else if (state.activeTab === "packages") {
            loadPackages();
        } else if (state.activeTab === "users") {
            loadUsers();
        }
    }

    function buildCommonQueryParams() {
        var params = new URLSearchParams();
        if (state.pageId && state.pageId !== "ALL") {
            params.set("pageId", state.pageId);
            params.set("clientId", state.pageId);
        }
        if (state.allTime) {
            params.set("allTime", "true");
        } else {
            if (state.fromDate) params.set("fromDate", state.fromDate);
            if (state.toDate) params.set("toDate", state.toDate);
        }
        if (state.utmSource && state.utmSource !== "ALL") {
            params.set("utmSource", state.utmSource);
        }
        return params;
    }

    function buildLeadQueryParams(includePagination) {
        var params = buildCommonQueryParams();
        if (state.leads.status && state.leads.status !== "ALL") {
            params.set("status", state.leads.status);
        }
        if (state.leads.keyword) {
            params.set("keyword", state.leads.keyword);
        }
        if (state.leads.utmCampaign) {
            params.set("utmCampaign", state.leads.utmCampaign);
        }
        if (state.leads.sortBy) {
            params.set("sortBy", state.leads.sortBy);
        }
        if (state.leads.sortDir) {
            params.set("sortDir", state.leads.sortDir);
        }
        if (includePagination) {
            params.set("page", String(state.leads.page));
            params.set("pageSize", String(state.leads.pageSize));
        }
        return params;
    }

    function buildTrafficQueryParams(includePagination) {
        var params = buildCommonQueryParams();
        if (state.traffic.keyword) {
            params.set("keyword", state.traffic.keyword);
        }
        if (state.traffic.eventType && state.traffic.eventType !== "ALL") {
            params.set("eventType", state.traffic.eventType);
        }
        if (state.traffic.deviceType && state.traffic.deviceType !== "ALL") {
            params.set("deviceType", state.traffic.deviceType);
        }
        if (state.traffic.utmMedium) {
            params.set("utmMedium", state.traffic.utmMedium);
        }
        if (state.traffic.utmCampaign) {
            params.set("utmCampaign", state.traffic.utmCampaign);
        }
        if (includePagination) {
            params.set("page", String(state.traffic.page));
            params.set("pageSize", String(state.traffic.pageSize));
        }
        return params;
    }

    function apiFetch(url, options) {
        return fetch(url, Object.assign({
            credentials: "same-origin",
            headers: Object.assign({ "Accept": "application/json" }, (options && options.headers) || {})
        }, options || {})).then(function (res) {
            if (res.status === 401) {
                window.location.href = CTX + "/admin/login.jsp";
                throw new Error("Phiên đăng nhập đã hết hạn");
            }
            return res.json().then(function (data) {
                if (!res.ok || data.ok === false || data.success === false) {
                    throw new Error((data && (data.message || data.error)) || "Yêu cầu không thành công");
                }
                return data;
            });
        });
    }

    function populateUtmSourceDropdown(dbSources) {
        if (!Array.isArray(dbSources) || dbSources.length === 0) return;
        var select = byId("filterUtmSource");
        if (!select) return;
        var current = state.utmSource || "ALL";

        var fixed = [
            { val: "ALL", label: "Tất cả nguồn" },
            { val: "FACEBOOK", label: "Facebook / IG" },
            { val: "GOOGLE", label: "Google Ads" },
            { val: "TIKTOK", label: "TikTok" },
            { val: "DIRECT", label: "Direct" },
            { val: "OTHER", label: "Khác" }
        ];
        var seen = new Set(fixed.map(function (f) { return f.val.toLowerCase(); }));
        var html = fixed.map(function (f) {
            return '<option value="' + escapeAttr(f.val) + '">' + escapeHtml(f.label) + '</option>';
        }).join("");

        var custom = dbSources.filter(function (src) {
            var low = String(src || "").trim().toLowerCase();
            return low && !seen.has(low);
        });
        if (custom.length > 0) {
            html += '<optgroup label="Nguồn thực tế từ dữ liệu">';
            html += custom.map(function (src) {
                return '<option value="' + escapeAttr(src) + '">' + escapeHtml(src) + '</option>';
            }).join("");
            html += '</optgroup>';
        }

        select.innerHTML = html;
        select.value = current;
        if (select.value !== current) {
            select.value = "ALL";
            state.utmSource = "ALL";
        }
    }

    function loadOverview() {
        var qs = buildCommonQueryParams().toString();
        return apiFetch(API_BASE + "/overview?" + qs)
            .then(function (data) {
                state.overview = data;
                state.activePageType = data.activePageType || "LEAD_GEN";
                applyPageTypeUiMode(state.activePageType, data.kpis || {}, data.ctaLeaderboard || []);
                populateUtmSourceDropdown(data.utmSources || []);
                renderKpis(data.kpis || {}, data.comparison || {}, state.activePageType, data.ctaLeaderboard || []);
                renderDailyChart(data.dailySeries || [], state.activePageType);
                renderUtmChart(data.utmBreakdown || []);
                renderConversionFunnel(data.conversionFunnel || []);
                renderSectionFunnel(data.sectionFunnel || []);
                renderCtaLeaderboard(data.ctaLeaderboard || []);
                renderTechBreakdown(data.techBreakdown || {});
                renderHourlyChart(data.hourlyHeatmap || [], state.activePageType);
                renderCampaignBreakdown(data.campaignBreakdown || [], state.activePageType);
                renderOverviewPagesTable();
            })
            .catch(function (err) {
                showToast(err.message, true);
            });
    }

    function getPageTypeMeta(pageType) {
        var t = String(pageType || "LEAD_GEN").toUpperCase();
        if (t === "CLICK_THROUGH") {
            return { code: "CLICK_THROUGH", label: "Click-Through", cls: "bg-[#FFF8E6] text-[#9A6700] border-[#F2DFB3]" };
        }
        if (t === "SALES") {
            return { code: "SALES", label: "Sales Page", cls: "bg-[#EBF5EE] text-[#107E3E] border-[#C5E2CE]" };
        }
        return { code: "LEAD_GEN", label: "Lead Gen", cls: "bg-[#EBF3FF] text-[#0C66E4] border-[#BFD7F7]" };
    }

    function renderPageTypeBadge(pageType) {
        var meta = getPageTypeMeta(pageType);
        return '<span class="inline-flex items-center px-2 py-0.5 rounded border text-[10.5px] font-medium ' + meta.cls + '">' + escapeHtml(meta.label) + '</span>';
    }

    function applyPageTypeUiMode(pageType) {
        var isClick = pageType === "CLICK_THROUGH";
        var isSales = pageType === "SALES";
        var leadsTabBtn = byId("navTabLeadsBtn");
        if (leadsTabBtn) {
            leadsTabBtn.classList.toggle("hidden", isClick);
            leadsTabBtn.textContent = isSales ? "02. Danh sách Đơn hàng" : "02. Danh sách Leads";
        }
        if (isClick && state.activeTab === "leads") {
            switchTab("overview");
        }
        if (byId("kpiLeadsCardTitle")) {
            byId("kpiLeadsCardTitle").textContent = isClick
                ? "Lượt chuyển tiếp đích & CTR"
                : (isSales ? "Tổng Đơn hàng & Tỷ lệ đặt" : "Tổng Leads & Chuyển đổi");
        }
        if (byId("kpiCrLabel")) {
            byId("kpiCrLabel").textContent = isClick ? "CTR" : "CR";
        }
        if (byId("kpiRevenueCardTitle")) {
            byId("kpiRevenueCardTitle").textContent = isClick
                ? "Chi phí / lượt chuyển tiếp (CPOC)"
                : (isSales ? "Doanh thu chốt & Giá trị đơn TB (AOV)" : "Doanh thu chốt ghi nhận");
        }
        if (byId("kpiSlaCardTitle")) {
            byId("kpiSlaCardTitle").textContent = isClick
                ? "Đích đến nổi bật nhất"
                : (isSales ? "Tốc độ xác nhận đơn (SLA) & ROAS" : "Tốc độ gọi (SLA) & Hiệu quả Ads");
        }
        if (byId("dailyTrendTitle")) {
            byId("dailyTrendTitle").textContent = isClick
                ? "Xu hướng Traffic & Chuyển tiếp đích theo ngày"
                : (isSales ? "Xu hướng Traffic & Đơn hàng theo ngày" : "Xu hướng Traffic & Leads theo ngày");
        }
        if (byId("dailyTrendSubtitle")) {
            byId("dailyTrendSubtitle").textContent = isClick
                ? "Đối chiếu lượt truy cập và số lần khách bấm chuyển tiếp sang Zalo / Sàn / Giỏ hàng"
                : (isSales ? "Đối chiếu lượt truy cập và số đơn đặt hàng mỗi ngày" : "Đối chiếu lượt truy cập và số lượng khách đăng ký mỗi ngày");
        }
        if (byId("dailyTrendSecondaryLegend")) {
            byId("dailyTrendSecondaryLegend").innerHTML =
                '<span class="w-2.5 h-0.5 ' + (isClick ? 'bg-[#9A6700]' : 'bg-[#107E3E]') + '"></span> ' +
                (isClick ? "Chuyển tiếp" : (isSales ? "Đơn hàng" : "Leads"));
        }
        if (byId("conversionFunnelSubtitle")) {
            byId("conversionFunnelSubtitle").textContent = isClick
                ? "Hành trình từ phiên truy cập → đọc sâu → bấm chuyển tiếp đích"
                : (isSales ? "Hành trình từ phiên truy cập → đọc sâu → điền đơn → chốt đơn" : "Hành trình từ phiên truy cập → đọc sâu → điền form → chốt đơn");
        }
        if (byId("hourlyHeatmapSubtitle")) {
            byId("hourlyHeatmapSubtitle").textContent = isClick
                ? "Mật độ phiên truy cập & lượt chuyển tiếp theo giờ Việt Nam"
                : (isSales ? "Mật độ phiên truy cập & đơn hàng theo giờ Việt Nam" : "Mật độ phiên truy cập & Leads theo giờ Việt Nam");
        }
        if (byId("campaignTableTitle")) {
            byId("campaignTableTitle").textContent = isClick
                ? "Hiệu suất Chiến dịch Ads (Chuyển tiếp & CPOC)"
                : (isSales ? "Hiệu suất Chiến dịch Ads (Đơn hàng & ROAS thật)" : "Hiệu suất Chiến dịch Ads (CPL & ROAS thật)");
        }
        if (byId("campaignTableSubtitle")) {
            byId("campaignTableSubtitle").textContent = isClick
                ? "Đối chiếu chi phí chạy quảng cáo với lượt khách bấm chuyển tiếp sang đích"
                : (isSales ? "Đối chiếu chi phí chạy quảng cáo với số đơn đặt và doanh thu thực tế" : "Đối chiếu chi phí chạy quảng cáo với số Lead và Doanh thu chốt thực tế");
        }
        if (byId("campaignThConversion")) byId("campaignThConversion").textContent = isClick ? "Chuyển tiếp" : (isSales ? "Đơn hàng" : "Leads");
        if (byId("campaignThClosed")) byId("campaignThClosed").textContent = isClick ? "Leads phụ" : "Đã chốt";
        if (byId("campaignThRevenue")) byId("campaignThRevenue").textContent = isClick ? "Ghi nhận" : "Doanh thu";
        if (byId("campaignThUnitCost")) byId("campaignThUnitCost").textContent = isClick ? "CPOC" : (isSales ? "CPO" : "CPL");
    }

    function loadTraffic() {
        syncTrafficFiltersFromInputs();
        var qs = buildTrafficQueryParams(true).toString();
        return apiFetch(API_BASE + "/traffic?" + qs)
            .then(function (data) {
                state.traffic.items = data.traffic || [];
                state.traffic.total = Number(data.total || 0);
                state.traffic.page = Number(data.page || 1);
                state.traffic.totalPages = Number(data.totalPages || 1);
                populateUtmSourceDropdown(data.utmSources || []);
                renderTrafficSummaryLine(data.kpis || {});
                renderTrafficTable();
            })
            .catch(function (err) {
                showToast(err.message, true);
            });
    }

    function renderTrafficSummaryLine(kpis) {
        var el = byId("trafficFilteredKpiLine");
        if (!el) return;
        el.textContent =
            "Lượt xem: " + formatNumber(kpis.totalViews || 0) +
            " • Khách duy nhất: " + formatNumber(kpis.uniqueVisitors || 0) +
            " • Leads: " + formatNumber(kpis.totalLeads || 0) +
            " • Chuyển đổi: " + formatPercent(kpis.conversionRate || 0);
    }

    function renderTrafficTable() {
        var tbody = byId("trafficTableBody");
        if (!tbody) return;
        var rows = state.traffic.items || [];

        if (rows.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="px-5 py-8 text-center text-[#5E6C84]">Không có lịch sử truy cập nào khớp với bộ lọc hiện tại.</td></tr>';
        } else {
            tbody.innerHTML = rows.map(function (item) {
                var eventCls = item.eventType === "OUTBOUND_CLICK"
                    ? "bg-[#FFF8E6] text-[#9A6700] border-[#F2DFB3]"
                    : (item.eventType === "CTA_CLICK"
                        ? "bg-[#EBF3FF] text-[#0C66E4] border-[#BFD7F7]"
                        : (item.eventType === "FORM_START"
                            ? "bg-[#EBF5EE] text-[#107E3E] border-[#C5E2CE]"
                            : "bg-[#F5F6F7] text-[#44546F] border-[#DFE1E6]"));
                var utmParts = [];
                if (item.utmSource) utmParts.push(item.utmSource);
                if (item.utmMedium) utmParts.push(item.utmMedium);
                var utmLabel = utmParts.length > 0 ? utmParts.join(" / ") : "Direct";
                var metaParts = [];
                if (item.sectionId) metaParts.push("#" + item.sectionId);
                if (item.elementLabel && (item.eventType === "CTA_CLICK" || item.eventType === "OUTBOUND_CLICK")) metaParts.push(item.elementLabel);
                if (item.eventType === "SCROLL_DEPTH" && item.metricValue != null) metaParts.push("Cuộn " + item.metricValue + "%");
                var detailMeta = metaParts.length > 0 ? '<div class="text-[11px] text-[#0C66E4] truncate">' + escapeHtml(metaParts.join(" • ")) + '</div>' : '';
                var techLine = [item.deviceType || "DESKTOP", item.browser, item.os].filter(Boolean).join(" • ");
                return (
                    '<tr class="hover:bg-[#F8F9FA] transition-colors">' +
                    '  <td class="px-4 py-3 tabular-nums text-[12px] text-[#5E6C84] whitespace-nowrap">' + escapeHtml(item.createdAt || "") + '</td>' +
                    '  <td class="px-4 py-3 font-medium text-[#172B4D]">' + escapeHtml(item.clientName || "") + '</td>' +
                    '  <td class="px-4 py-3 whitespace-nowrap">' +
                    '    <span class="inline-flex items-center px-2 py-0.5 rounded border text-[11px] font-medium ' + eventCls + '">' + escapeHtml(item.eventType || "PAGE_VIEW") + '</span>' +
                    '    <div class="mt-1 text-[11px] text-[#5E6C84]">' + escapeHtml(techLine) + '</div>' +
                    detailMeta +
                    '  </td>' +
                    '  <td class="px-4 py-3">' +
                    '    <div class="text-[12px] font-medium text-[#172B4D]">' + escapeHtml(utmLabel) + '</div>' +
                    (item.utmCampaign ? '<div class="text-[11px] text-[#5E6C84]">' + escapeHtml(item.utmCampaign) + '</div>' : '') +
                    '  </td>' +
                    '  <td class="px-4 py-3 max-w-[260px]">' +
                    '    <div class="text-[12px] text-[#172B4D] truncate" title="' + escapeAttr(item.pageUrl || "") + '">' + escapeHtml(item.pageUrl || "—") + '</div>' +
                    '    <div class="text-[11px] text-[#5E6C84] truncate" title="' + escapeAttr(item.referrer || "Direct") + '">Ref: ' + escapeHtml(item.referrer || "Direct") + '</div>' +
                    '  </td>' +
                    '  <td class="px-4 py-3 text-[12px] font-mono text-[#5E6C84]">' + escapeHtml(item.ipAddress || "—") + '</td>' +
                    '</tr>'
                );
            }).join("");
        }

        byId("trafficCountSummary").textContent = "Hiển thị " + formatNumber(rows.length) + " / " + formatNumber(state.traffic.total) + " bản ghi";
        byId("trafficPageLabel").textContent = "Trang " + state.traffic.page + " / " + state.traffic.totalPages;
        byId("trafficPrevBtn").disabled = state.traffic.page <= 1;
        byId("trafficNextBtn").disabled = state.traffic.page >= state.traffic.totalPages;
    }

    function renderKpis(kpis, comparison, activePageType, ctaLeaderboard) {
        var comp = comparison || {};
        var isClick = activePageType === "CLICK_THROUGH";
        var isSales = activePageType === "SALES";
        byId("kpiTotalViews").textContent = formatNumber(kpis.totalViews || 0);
        byId("kpiCtaClicks").textContent = formatNumber(kpis.ctaClicks || 0);
        byId("kpiUniqueVisitors").textContent = formatNumber(kpis.uniqueVisitors || 0);

        if (isClick) {
            byId("kpiTotalLeads").textContent = formatNumber(kpis.outboundClicks || 0);
            byId("kpiConversionRate").textContent = formatPercent(kpis.outboundCtr || 0);
            renderDeltaBadge("kpiLeadsDelta", comp.enabled ? comp.outboundClicksDeltaPct : null);
            renderDeltaBadge("kpiRevenueDelta", null);
        } else {
            byId("kpiTotalLeads").textContent = formatNumber(kpis.totalLeads || 0);
            byId("kpiConversionRate").textContent = formatPercent(kpis.conversionRate || 0);
            renderDeltaBadge("kpiLeadsDelta", comp.enabled ? comp.leadsDeltaPct : null);
            renderDeltaBadge("kpiRevenueDelta", comp.enabled ? comp.revenueDeltaPct : null);
        }

        renderDeltaBadge("kpiViewsDelta", comp.enabled ? comp.viewsDeltaPct : null);
        renderDeltaBadge("kpiVisitorsDelta", comp.enabled ? comp.visitorsDeltaPct : null);
        renderDeltaBadge("kpiEngagedDelta", comp.enabled ? comp.engagedRateDeltaPct : null);

        var sessions = Number(kpis.sessions || 0);
        var newVis = Number(kpis.newVisitors || 0);
        var retVis = Number(kpis.returningVisitors || 0);
        if (byId("kpiNewReturningLine")) {
            byId("kpiNewReturningLine").textContent = sessions > 0
                ? ("Phiên: " + formatNumber(sessions) + " • Mới: " + formatNumber(newVis) + " • Quay lại: " + formatNumber(retVis))
                : "Tính theo thiết bị & phiên";
        }

        if (byId("kpiEngagedRate")) {
            byId("kpiEngagedRate").textContent = sessions > 0 ? formatPercent(kpis.engagedRate || 0) : "—";
        }
        if (byId("kpiAvgTimeScrollLine")) {
            byId("kpiAvgTimeScrollLine").textContent = sessions > 0
                ? ("Đọc TB: " + formatDuration(kpis.avgEngagedSeconds || 0) + " • Cuộn: " + Math.round(Number(kpis.avgMaxScrollPct || 0)) + "% • Bounce: " + formatPercent(kpis.bounceRate || 0))
                : "Đang chờ dữ liệu phiên mới";
        }
        if (byId("kpiFormCompLine")) {
            if (isClick) {
                byId("kpiFormCompLine").textContent =
                    "Phiên có chuyển tiếp: " + formatNumber(kpis.outboundSessions || 0) + " / " + formatNumber(sessions || kpis.uniqueVisitors || 0);
            } else {
                var starts = Number(kpis.formStarts || 0);
                byId("kpiFormCompLine").textContent = starts > 0
                    ? ("Bắt đầu điền: " + formatNumber(starts) + " • Hoàn tất: " + formatPercent(kpis.formCompletionRate || 0))
                    : (isSales ? "Đơn hàng / Khách duy nhất" : "Leads / Khách duy nhất");
            }
        }
        if (byId("kpiTotalRevenue")) {
            if (isClick) {
                var cpoc = Number(kpis.costPerOutboundClickVnd || 0);
                byId("kpiTotalRevenue").textContent = cpoc > 0 ? formatVnd(cpoc) : "—";
            } else {
                byId("kpiTotalRevenue").textContent = formatVnd(kpis.totalRevenueVnd || 0);
            }
        }
        if (byId("kpiConvertedCloseLine")) {
            if (isClick) {
                var outSpend = Number(kpis.totalAdSpendVnd || 0);
                byId("kpiConvertedCloseLine").textContent = outSpend > 0
                    ? ("Tổng chi Ads: " + formatVnd(outSpend) + " • " + formatNumber(kpis.outboundClicks || 0) + " lượt bấm")
                    : "Nhấn '+ Nhập chi phí Ads' để tính CPOC";
            } else if (isSales) {
                var aov = Number(kpis.aovVnd || 0);
                byId("kpiConvertedCloseLine").textContent =
                    "Chốt: " + formatNumber(kpis.convertedLeads || 0) + " đơn" +
                    (aov > 0 ? (" • AOV: " + formatVnd(aov)) : (" • Tỷ lệ chốt: " + formatPercent(kpis.closeRate || 0)));
            } else {
                byId("kpiConvertedCloseLine").textContent =
                    "Chốt: " + formatNumber(kpis.convertedLeads || 0) + " đơn • Tỷ lệ chốt: " + formatPercent(kpis.closeRate || 0);
            }
        }
        if (byId("kpiAvgResponseTime")) {
            if (isClick) {
                var topOutbound = (ctaLeaderboard || []).find(function (r) { return r.eventType === "OUTBOUND_CLICK"; }) || (ctaLeaderboard || [])[0];
                byId("kpiAvgResponseTime").textContent = topOutbound ? topOutbound.label : "Chưa có lượt bấm";
                byId("kpiAvgResponseTime").className = "mt-2 text-[19px] font-semibold text-[#172B4D] leading-snug truncate";
            } else {
                var avgMin = Number(kpis.avgResponseMinutes || 0);
                byId("kpiAvgResponseTime").textContent = avgMin > 0 ? (avgMin.toFixed(1) + " phút") : "Chưa có dữ liệu gọi";
                byId("kpiAvgResponseTime").className = "mt-2 text-[28px] font-semibold text-[#172B4D] tabular-nums leading-none";
            }
        }
        var overdueBadge = byId("kpiOverdueBadge");
        if (overdueBadge) {
            var overdue = isClick ? 0 : Number(kpis.overdueNewLeads || 0);
            if (overdue > 0) {
                overdueBadge.textContent = overdue + (isSales ? " đơn >15p chưa gọi" : " Lead >15p chưa gọi");
                overdueBadge.classList.remove("hidden");
            } else {
                overdueBadge.classList.add("hidden");
            }
        }
        if (byId("kpiAdRoiLine")) {
            if (isClick) {
                var topOut = (ctaLeaderboard || []).find(function (r) { return r.eventType === "OUTBOUND_CLICK"; });
                byId("kpiAdRoiLine").textContent = topOut
                    ? (formatNumber(topOut.clicks) + " lượt bấm (" + Number(topOut.sharePercent || 0).toFixed(0) + "% tổng CTA)")
                    : "Gắn data-ls-outbound hoặc link Zalo / Shopee để đo";
            } else {
                var spend = Number(kpis.totalAdSpendVnd || 0);
                if (spend > 0) {
                    byId("kpiAdRoiLine").textContent = "Chi: " + formatVnd(spend) + " • " + (isSales ? "CPO" : "CPL") + ": " + formatVnd(kpis.cplVnd || 0) + " • ROAS: " + Number(kpis.roas || 0).toFixed(2) + "x";
                } else {
                    byId("kpiAdRoiLine").textContent = isSales
                        ? "Nhấn '+ Nhập chi phí Ads' để đo CPO & ROAS"
                        : "Nhấn '+ Nhập chi phí Ads' để đo CPL & ROAS";
                }
            }
        }
    }

    function renderDeltaBadge(elId, delta) {
        var el = byId(elId);
        if (!el) return;
        if (delta == null || isNaN(delta)) {
            el.classList.add("hidden");
            return;
        }
        var num = Number(delta);
        var positive = num >= 0;
        el.textContent = (positive ? "↑ +" : "↓ ") + num.toFixed(1) + "%";
        el.className = "text-[11px] font-semibold px-1.5 py-0.5 rounded tabular-nums " +
            (positive ? "bg-[#EBF5EE] text-[#107E3E]" : "bg-[#FDECEE] text-[#B00020]");
    }

    function renderConversionFunnel(steps) {
        var el = byId("conversionFunnelList");
        if (!el) return;
        if (!steps || steps.length === 0) {
            el.innerHTML = '<div class="text-[12px] text-[#5E6C84]">Chưa có dữ liệu phễu.</div>';
            return;
        }
        el.innerHTML = steps.map(function (st, idx) {
            var pct = Math.min(100, Math.max(0, Number(st.pct || 0)));
            var barColor = idx === steps.length - 1 ? "bg-[#107E3E]" : "bg-[#0C66E4]";
            return (
                '<div class="space-y-1">' +
                '  <div class="flex items-center justify-between text-[12px]">' +
                '    <span class="font-medium text-[#172B4D]">' + (idx + 1) + '. ' + escapeHtml(st.label) + '</span>' +
                '    <span class="tabular-nums text-[#5E6C84]"><strong class="text-[#172B4D]">' + formatNumber(st.count) + '</strong> (' + pct.toFixed(1) + '%)</span>' +
                '  </div>' +
                '  <div class="h-2.5 w-full rounded bg-[#EBECF0] overflow-hidden">' +
                '    <div class="h-full rounded ' + barColor + '" style="width:' + pct + '%"></div>' +
                '  </div>' +
                '</div>'
            );
        }).join("");
    }

    function renderSectionFunnel(sections) {
        var el = byId("sectionFunnelList");
        if (!el) return;
        if (!sections || sections.length === 0) {
            el.innerHTML = '<div class="text-[12px] text-[#5E6C84] py-6 text-center">Chưa có dữ liệu section (chỉ cần trang có gắn &lt;section id="..."&gt; và tracker mới).</div>';
            return;
        }
        el.innerHTML = sections.map(function (sec) {
            var pct = Math.min(100, Math.max(0, Number(sec.pctOfSessions || 0)));
            return (
                '<div class="space-y-1">' +
                '  <div class="flex items-center justify-between text-[12px]">' +
                '    <span class="font-mono font-medium text-[#172B4D]">#' + escapeHtml(sec.sectionId) + '</span>' +
                '    <span class="tabular-nums text-[#5E6C84]"><strong class="text-[#172B4D]">' + formatNumber(sec.sessions) + '</strong> phiên (' + pct.toFixed(1) + '%)</span>' +
                '  </div>' +
                '  <div class="h-2 w-full rounded bg-[#EBECF0] overflow-hidden">' +
                '    <div class="h-full rounded bg-[#172B4D]" style="width:' + pct + '%"></div>' +
                '  </div>' +
                '</div>'
            );
        }).join("");
    }

    function renderCtaLeaderboard(rows) {
        var tbody = byId("ctaLeaderboardBody");
        if (!tbody) return;
        if (!rows || rows.length === 0) {
            tbody.innerHTML = '<tr><td colspan="3" class="px-4 py-6 text-center text-[#5E6C84]">Chưa có lượt bấm nút CTA nào.</td></tr>';
            return;
        }
        tbody.innerHTML = rows.map(function (r) {
            var isOut = r.eventType === "OUTBOUND_CLICK";
            var badge = isOut
                ? '<span class="ml-1.5 px-1.5 py-0.5 rounded bg-[#FFF8E6] text-[#9A6700] border border-[#F2DFB3] text-[10px] font-medium">Chuyển tiếp</span>'
                : '';
            return (
                '<tr class="hover:bg-[#F8F9FA]">' +
                '  <td class="px-4 py-2.5 font-medium text-[#172B4D] max-w-[210px] truncate" title="' + escapeAttr(r.label) + '">' + escapeHtml(r.label) + badge + '</td>' +
                '  <td class="px-3 py-2.5 font-mono text-[11px] text-[#5E6C84]">' + escapeHtml(r.sectionId || "—") + '</td>' +
                '  <td class="px-4 py-2.5 text-right tabular-nums"><strong class="' + (isOut ? 'text-[#9A6700]' : 'text-[#0C66E4]') + '">' + formatNumber(r.clicks) + '</strong> <span class="text-[11px] text-[#5E6C84]">(' + Number(r.sharePercent || 0).toFixed(0) + '%)</span></td>' +
                '</tr>'
            );
        }).join("");
    }

    function renderTechBreakdown(tech) {
        var el = byId("techBreakdownContainer");
        if (!el) return;
        var devices = tech.devices || [];
        var browsers = tech.browsers || [];
        if (devices.length === 0 && browsers.length === 0) {
            el.innerHTML = '<div class="text-[#5E6C84] py-4 text-center">Chưa có dữ liệu thiết bị / trình duyệt phiên mới.</div>';
            return;
        }
        var renderGroup = function (title, items) {
            if (!items || items.length === 0) return "";
            return (
                '<div>' +
                '  <div class="text-[11px] font-semibold uppercase tracking-wider text-[#5E6C84] mb-1.5">' + title + '</div>' +
                '  <div class="space-y-1.5">' +
                items.map(function (it) {
                    return (
                        '<div class="flex items-center justify-between gap-2">' +
                        '  <span class="text-[#172B4D] truncate">' + escapeHtml(it.name) + '</span>' +
                        '  <span class="tabular-nums text-[#5E6C84] shrink-0"><strong class="text-[#172B4D]">' + formatNumber(it.sessions) + '</strong> (' + Number(it.sharePercent || 0).toFixed(0) + '%)</span>' +
                        '</div>'
                    );
                }).join("") +
                '  </div>' +
                '</div>'
            );
        };
        el.innerHTML = renderGroup("Thiết bị", devices) + renderGroup("Trình duyệt & In-App", browsers);
    }

    function renderHourlyChart(hours, activePageType) {
        var canvas = byId("hourlyHeatmapChart");
        if (!canvas || typeof Chart === "undefined") return;
        var isClick = activePageType === "CLICK_THROUGH";
        var isSales = activePageType === "SALES";
        var labels = (hours || []).map(function (h) { return h.label; });
        var sessData = (hours || []).map(function (h) { return Number(h.sessions || 0); });
        var secondData = (hours || []).map(function (h) { return Number(isClick ? (h.outboundClicks || 0) : (h.leads || 0)); });
        var secondLabel = isClick ? "Chuyển tiếp" : (isSales ? "Đơn hàng" : "Leads");
        var secondColor = isClick ? "#9A6700" : "#107E3E";

        if (state.hourlyChart) state.hourlyChart.destroy();
        state.hourlyChart = new Chart(canvas.getContext("2d"), {
            type: "bar",
            data: {
                labels: labels,
                datasets: [
                    { label: "Phiên", data: sessData, backgroundColor: "rgba(12, 102, 228, 0.72)", borderRadius: 2, yAxisID: "y" },
                    { label: secondLabel, data: secondData, type: "line", borderColor: secondColor, backgroundColor: secondColor, borderWidth: 2, pointRadius: 2, tension: 0.25, yAxisID: "y1" }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: {
                    x: { grid: { display: false }, ticks: { color: "#5E6C84", font: { size: 10 }, maxTicksLimit: 8 } },
                    y: { beginAtZero: true, grid: { color: "#EBECF0" }, ticks: { color: "#5E6C84", font: { size: 10 }, precision: 0 } },
                    y1: { position: "right", beginAtZero: true, grid: { drawOnChartArea: false }, ticks: { color: secondColor, font: { size: 10 }, precision: 0 } }
                }
            }
        });
    }

    function renderCampaignBreakdown(rows, activePageType) {
        var tbody = byId("campaignBreakdownBody");
        if (!tbody) return;
        var isClick = activePageType === "CLICK_THROUGH";
        if (!rows || rows.length === 0) {
            tbody.innerHTML = '<tr><td colspan="9" class="px-5 py-6 text-center text-[#5E6C84]">Chưa có dữ liệu chiến dịch trong kỳ lọc.</td></tr>';
            return;
        }
        tbody.innerHTML = rows.map(function (r) {
            var roasTxt = Number(r.adSpendVnd || 0) > 0 && !isClick ? (Number(r.roas || 0).toFixed(2) + "x") : "—";
            var unitCost = isClick ? r.cpocVnd : r.cplVnd;
            return (
                '<tr class="hover:bg-[#F8F9FA]">' +
                '  <td class="px-5 py-3">' +
                '    <div class="font-medium text-[#172B4D]">' + escapeHtml(r.utmSource || "Direct") + '</div>' +
                '    <div class="text-[11px] text-[#5E6C84]">' + escapeHtml(r.utmCampaign || "(Không gắn chiến dịch)") + '</div>' +
                '  </td>' +
                '  <td class="px-3 py-3 text-right tabular-nums">' + formatNumber(r.sessions) + '</td>' +
                '  <td class="px-3 py-3 text-right tabular-nums text-[#5E6C84]">' + formatPercent(r.engagedRate) + '</td>' +
                '  <td class="px-3 py-3 text-right tabular-nums font-semibold ' + (isClick ? 'text-[#9A6700]' : 'text-[#0C66E4]') + '">' + formatNumber(isClick ? (r.outboundClicks || 0) : r.leads) + '</td>' +
                '  <td class="px-3 py-3 text-right tabular-nums font-semibold text-[#107E3E]">' + formatNumber(isClick ? r.leads : r.convertedLeads) + '</td>' +
                '  <td class="px-3 py-3 text-right tabular-nums font-medium text-[#172B4D]">' + (isClick ? "—" : formatVnd(r.revenueVnd)) + '</td>' +
                '  <td class="px-3 py-3 text-right tabular-nums text-[#5E6C84]">' + (r.adSpendVnd > 0 ? formatVnd(r.adSpendVnd) : "—") + '</td>' +
                '  <td class="px-3 py-3 text-right tabular-nums text-[#5E6C84]">' + (unitCost > 0 ? formatVnd(unitCost) : "—") + '</td>' +
                '  <td class="px-5 py-3 text-right tabular-nums font-semibold text-[#172B4D]">' + roasTxt + '</td>' +
                '</tr>'
            );
        }).join("");
    }

    function connectRealtimeStream() {
        if (state.eventSource) {
            try { state.eventSource.close(); } catch (e) {}
            state.eventSource = null;
        }
        if (typeof window.EventSource === "undefined") {
            setSseUiState(false, "Polling 12s");
            return;
        }

        var qs = new URLSearchParams();
        if (state.pageId && state.pageId !== "ALL") {
            qs.set("pageId", state.pageId);
        }
        var url = API_BASE + "/stream" + (qs.toString() ? ("?" + qs.toString()) : "");
        var es = new EventSource(url, { withCredentials: true });
        state.eventSource = es;

        es.addEventListener("open", function () {
            state.sseConnected = true;
            setSseUiState(true, "Live SSE (Đang nhận đẩy)");
        });

        es.addEventListener("snapshot", function (evt) {
            state.sseConnected = true;
            setSseUiState(true, "Live SSE (Thời gian thực)");
            try {
                var data = JSON.parse(evt.data);
                state.realtime = data;
                if (byId("realtimeActiveCount")) {
                    byId("realtimeActiveCount").textContent = formatNumber(data.activeVisitors5m || 0);
                }
                if (byId("realtimeModal") && !byId("realtimeModal").classList.contains("hidden")) {
                    renderRealtimeModal(data);
                }
            } catch (e) {}
        });

        es.addEventListener("telemetry", function (evt) {
            try {
                var item = JSON.parse(evt.data);
                pushLiveFeedItem(item);
                loadRealtime(false);
                scheduleAutoRefresh(false);
            } catch (e) {}
        });

        es.addEventListener("lead", function (evt) {
            try {
                var item = JSON.parse(evt.data);
                pushLiveFeedItem(item);
                showToast("Lead mới từ " + (item.clientName || "Landing Page") + ": " + (item.fullName || "") + " (" + (item.phone || "") + ")", false);
                loadRealtime(false);
                scheduleAutoRefresh(true);
            } catch (e) {}
        });

        es.addEventListener("mutated", function () {
            scheduleAutoRefresh(true);
        });

        es.addEventListener("error", function () {
            state.sseConnected = false;
            setSseUiState(false, "Đang kết nối lại (Auto-sync 12s)");
        });
    }

    function setSseUiState(connected, labelText) {
        var modeEl = byId("sseModeLabel");
        var statusEl = byId("liveStreamStatus");
        if (modeEl) {
            modeEl.textContent = connected ? "Live" : "Sync";
        }
        if (statusEl) {
            statusEl.textContent = labelText;
            statusEl.className = connected
                ? "px-2 py-0.5 rounded bg-[#EBF5EE] text-[#107E3E] border border-[#C5E2CE] text-[11px] font-medium"
                : "px-2 py-0.5 rounded bg-[#FFF8E6] text-[#9A6700] border border-[#F2DFB3] text-[11px] font-medium";
        }
    }

    function pushLiveFeedItem(item) {
        state.liveFeed.unshift(item);
        if (state.liveFeed.length > 15) {
            state.liveFeed.length = 15;
        }
        renderLiveEventFeed();
    }

    function renderLiveEventFeed() {
        var el = byId("liveEventFeed");
        if (!el) return;
        if (!state.liveFeed || state.liveFeed.length === 0) {
            el.innerHTML = '<div class="px-5 py-4 text-[#5E6C84]">Đang lắng nghe tương tác &amp; Lead mới theo thời gian thực...</div>';
            return;
        }
        el.innerHTML = state.liveFeed.map(function (ev) {
            if (ev.kind === "lead") {
                return (
                    '<div class="px-5 py-2.5 flex flex-wrap items-center justify-between gap-2 bg-[#EBF5EE]/50">' +
                    '  <div class="flex items-center gap-2 min-w-0">' +
                    '    <span class="tabular-nums text-[11px] text-[#5E6C84]">' + escapeHtml(ev.time || "") + '</span>' +
                    '    <span class="px-1.5 py-0.5 rounded bg-[#107E3E] text-white text-[10.5px] font-semibold">LEAD MỚI</span>' +
                    '    <span class="font-semibold text-[#172B4D]">' + escapeHtml(ev.clientName || "") + '</span>' +
                    '    <span class="text-[#172B4D]">' + escapeHtml(ev.fullName || "") + ' • <strong class="text-[#0C66E4] tabular-nums">' + escapeHtml(ev.phone || "") + '</strong></span>' +
                    '  </div>' +
                    '  <span class="text-[11px] text-[#5E6C84]">Nguồn: ' + escapeHtml(ev.utmSource || "Direct") + '</span>' +
                    '</div>'
                );
            }
            var badgeCls = ev.eventType === "OUTBOUND_CLICK"
                ? "bg-[#FFF8E6] text-[#9A6700] border-[#F2DFB3]"
                : (ev.eventType === "CTA_CLICK"
                    ? "bg-[#EBF3FF] text-[#0C66E4] border-[#BFD7F7]"
                    : (ev.eventType === "FORM_START" ? "bg-[#EBF5EE] text-[#107E3E] border-[#C5E2CE]" : "bg-[#F5F6F7] text-[#44546F] border-[#DFE1E6]"));
            var extra = [ev.detailLabel, ev.maxScrollPct > 0 ? ("Cuộn " + ev.maxScrollPct + "%") : "", ev.engagedSeconds > 0 ? formatDuration(ev.engagedSeconds) : ""].filter(Boolean).join(" • ");
            return (
                '<div class="px-5 py-2 flex flex-wrap items-center justify-between gap-2 hover:bg-[#F8F9FA]">' +
                '  <div class="flex items-center gap-2 min-w-0">' +
                '    <span class="tabular-nums text-[11px] text-[#5E6C84]">' + escapeHtml(ev.time || "") + '</span>' +
                '    <span class="px-1.5 py-0.5 rounded border text-[10.5px] font-medium ' + badgeCls + '">' + escapeHtml(ev.eventType || "PAGE_VIEW") + '</span>' +
                '    <span class="font-medium text-[#172B4D]">' + escapeHtml(ev.clientName || "") + '</span>' +
                '    <span class="text-[#5E6C84] truncate">' + escapeHtml(extra) + '</span>' +
                '  </div>' +
                '  <span class="text-[11px] text-[#5E6C84] shrink-0">' + escapeHtml([ev.deviceType, ev.browser, ev.utmSource].filter(Boolean).join(" • ")) + '</span>' +
                '</div>'
            );
        }).join("");
    }

    function scheduleAutoRefresh(includeLeads) {
        if (state.autoRefreshTimer) {
            clearTimeout(state.autoRefreshTimer);
        }
        state.autoRefreshTimer = setTimeout(function () {
            state.autoRefreshTimer = null;
            if (state.activeTab === "overview") {
                loadOverview();
                loadTraffic();
            } else if (state.activeTab === "leads" || includeLeads) {
                if (state.activeTab === "leads") loadLeads();
            }
        }, 1200);
    }

    function loadRealtime(openModalNow) {
        var qs = new URLSearchParams();
        if (state.pageId && state.pageId !== "ALL") {
            qs.set("pageId", state.pageId);
        }
        return apiFetch(API_BASE + "/realtime?" + qs.toString())
            .then(function (data) {
                state.realtime = data;
                if (byId("realtimeActiveCount")) {
                    byId("realtimeActiveCount").textContent = formatNumber(data.activeVisitors5m || 0);
                }
                if (openModalNow) {
                    renderRealtimeModal(data);
                    byId("realtimeModal").classList.remove("hidden");
                } else if (byId("realtimeModal") && !byId("realtimeModal").classList.contains("hidden")) {
                    renderRealtimeModal(data);
                }
            })
            .catch(function () {
                // Silent background poll failure
            });
    }

    function renderRealtimeModal(data) {
        var body = byId("realtimeModalBody");
        if (!body) return;
        var byPage = data.byPage || [];
        var recent = data.recentSessions || [];
        var pageBadges = byPage.length > 0
            ? '<div class="flex flex-wrap gap-2">' + byPage.map(function (p) {
                return '<span class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-md bg-[#EBF5EE] border border-[#C5E2CE] text-[12px] font-medium text-[#107E3E]">' +
                    escapeHtml(p.clientName) + ': <strong class="tabular-nums">' + formatNumber(p.activeVisitors) + '</strong></span>';
            }).join("") + '</div>'
            : '<div class="text-[#5E6C84]">Hiện chưa có khách nào hoạt động trong 5 phút qua.</div>';

        var tableHtml = recent.length > 0
            ? '<table class="w-full text-left border-collapse text-[12px] border border-[#DFE1E6] rounded-lg overflow-hidden">' +
              '<thead><tr class="bg-[#F8F9FA] border-b border-[#DFE1E6] text-[11px] uppercase text-[#5E6C84]">' +
              '<th class="px-3 py-2">Phiên</th><th class="px-3 py-2">Trang</th><th class="px-3 py-2">Thiết bị / Nguồn</th><th class="px-3 py-2 text-right">Đọc / Cuộn</th><th class="px-3 py-2 text-right">Hoạt động</th></tr></thead>' +
              '<tbody class="divide-y divide-[#EBECF0]">' +
              recent.map(function (s) {
                  return '<tr><td class="px-3 py-2 font-mono text-[#5E6C84]">' + escapeHtml(s.sessionShort || "") + '</td>' +
                      '<td class="px-3 py-2 font-medium text-[#172B4D]">' + escapeHtml(s.clientName) + '</td>' +
                      '<td class="px-3 py-2">' + escapeHtml((s.deviceType || "") + " • " + (s.browser || "") + " • " + (s.utmSource || "Direct")) + '</td>' +
                      '<td class="px-3 py-2 text-right tabular-nums">' + formatDuration(s.engagedSeconds) + ' • ' + Number(s.maxScrollPct || 0) + '%</td>' +
                      '<td class="px-3 py-2 text-right tabular-nums text-[#107E3E]">' + s.idleSeconds + 's trước</td></tr>';
              }).join("") +
              '</tbody></table>'
            : '';

        body.innerHTML = pageBadges + tableHtml;
    }

    function renderDailyChart(series, activePageType) {
        var canvas = byId("dailyTrendChart");
        if (!canvas || typeof Chart === "undefined") return;
        var isClick = activePageType === "CLICK_THROUGH";
        var isSales = activePageType === "SALES";

        var labels = series.map(function (pt) { return formatShortDate(pt.date); });
        var viewsData = series.map(function (pt) { return Number(pt.views || 0); });
        var secondData = series.map(function (pt) { return Number(isClick ? (pt.outboundClicks || 0) : (pt.leads || 0)); });
        var secondLabel = isClick ? "Chuyển tiếp" : (isSales ? "Đơn hàng" : "Leads");
        var secondColor = isClick ? "#9A6700" : "#107E3E";

        if (state.dailyChart) state.dailyChart.destroy();

        state.dailyChart = new Chart(canvas.getContext("2d"), {
            type: "line",
            data: {
                labels: labels,
                datasets: [
                    {
                        label: "Lượt xem",
                        data: viewsData,
                        borderColor: "#0C66E4",
                        backgroundColor: "rgba(12, 102, 228, 0.06)",
                        borderWidth: 2,
                        pointRadius: series.length > 20 ? 0 : 2.5,
                        pointHoverRadius: 4,
                        tension: 0.25,
                        fill: true,
                        yAxisID: "y"
                    },
                    {
                        label: secondLabel,
                        data: secondData,
                        borderColor: secondColor,
                        backgroundColor: secondColor,
                        borderWidth: 2,
                        pointRadius: series.length > 20 ? 0 : 2.5,
                        pointHoverRadius: 4,
                        tension: 0.25,
                        fill: false,
                        yAxisID: "y1"
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                interaction: { mode: "index", intersect: false },
                plugins: {
                    legend: { display: false },
                    tooltip: { backgroundColor: "#172B4D", padding: 10 }
                },
                scales: {
                    x: { grid: { display: false }, ticks: { color: "#5E6C84", font: { size: 11 }, maxTicksLimit: 10 } },
                    y: { type: "linear", position: "left", beginAtZero: true, grid: { color: "#EBECF0" }, ticks: { color: "#5E6C84", font: { size: 11 }, precision: 0 } },
                    y1: { type: "linear", position: "right", beginAtZero: true, grid: { drawOnChartArea: false }, ticks: { color: secondColor, font: { size: 11 }, precision: 0 } }
                }
            }
        });
    }

    function renderUtmChart(breakdown) {
        var canvas = byId("utmSourceChart");
        var legendEl = byId("utmLegendList");
        if (!canvas || typeof Chart === "undefined") return;

        var totalViews = breakdown.reduce(function (acc, item) { return acc + Number(item.views || 0); }, 0);
        var chartLabels = totalViews > 0 ? breakdown.map(function (b) { return b.source; }) : ["Chưa có traffic"];
        var chartData = totalViews > 0 ? breakdown.map(function (b) { return Number(b.views || 0); }) : [1];
        var chartColors = totalViews > 0 ? breakdown.map(function (b) { return UTM_COLORS[b.source] || "#B8C2CC"; }) : ["#EBECF0"];

        if (state.utmChart) state.utmChart.destroy();

        state.utmChart = new Chart(canvas.getContext("2d"), {
            type: "doughnut",
            data: { labels: chartLabels, datasets: [{ data: chartData, backgroundColor: chartColors, borderWidth: 2, borderColor: "#FFFFFF" }] },
            options: { responsive: true, maintainAspectRatio: false, cutout: "72%", plugins: { legend: { display: false }, tooltip: { enabled: totalViews > 0 } } }
        });

        legendEl.innerHTML = breakdown.map(function (item) {
            var color = UTM_COLORS[item.source] || "#B8C2CC";
            return (
                '<div class="flex items-center justify-between">' +
                '  <span class="inline-flex items-center gap-2 text-[#172B4D]">' +
                '    <span class="w-2.5 h-2.5 rounded-sm" style="background:' + color + '"></span>' +
                '    <span>' + escapeHtml(item.source) + '</span>' +
                '  </span>' +
                '  <span class="tabular-nums text-[#5E6C84]">' +
                '    <strong class="text-[#172B4D] font-medium">' + formatNumber(item.views) + '</strong>' +
                '    (' + formatPercent(item.sharePercent) + ')' +
                '  </span>' +
                '</div>'
            );
        }).join("");
    }

    function renderOverviewPagesTable() {
        var tbody = byId("overviewPagesBody");
        if (!tbody) return;
        var pages = (state.overview && state.overview.pages) ? state.overview.pages.slice() : [];

        pages.sort(function (a, b) {
            var key = state.sortKey;
            var dir = state.sortDir === "asc" ? 1 : -1;
            if (key === "clientName") {
                return String(a.clientName || "").localeCompare(String(b.clientName || ""), "vi") * dir;
            }
            return (Number(a[key] || 0) - Number(b[key] || 0)) * dir;
        });

        if (pages.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="px-5 py-8 text-center text-[#5E6C84]">Không có dữ liệu Landing Page trong bộ lọc hiện tại.</td></tr>';
            return;
        }

        tbody.innerHTML = pages.map(function (p) {
            var isClickPage = p.pageType === "CLICK_THROUGH";
            return (
                '<tr class="hover:bg-[#F8F9FA] transition-colors">' +
                '  <td class="px-5 py-3">' +
                '    <div class="flex flex-wrap items-center gap-2"><span class="font-medium text-[#172B4D]">' + escapeHtml(p.clientName) + '</span>' + renderPageTypeBadge(p.pageType) + '</div>' +
                '    <div class="text-[12px] text-[#5E6C84] mt-0.5">' + escapeHtml(p.domainUrl || "Chưa gắn tên miền") + '</div>' +
                '  </td>' +
                '  <td class="px-4 py-3">' + renderStatusBadge(p.status) + '</td>' +
                '  <td class="px-4 py-3 text-right tabular-nums font-medium text-[#172B4D]">' + formatNumber(p.views) + '</td>' +
                '  <td class="px-4 py-3 text-right tabular-nums text-[#0C66E4] font-medium">' + formatNumber(p.uniqueVisitors) + '</td>' +
                '  <td class="px-4 py-3 text-right tabular-nums text-[#5E6C84]">' + formatNumber(p.ctaClicks) + (isClickPage && p.outboundClicks > 0 ? '<div class="text-[10.5px] text-[#9A6700]">' + formatNumber(p.outboundClicks) + ' đích</div>' : '') + '</td>' +
                '  <td class="px-4 py-3 text-right tabular-nums font-semibold ' + (isClickPage ? 'text-[#9A6700]' : 'text-[#107E3E]') + '">' + formatNumber(isClickPage ? (p.outboundClicks || 0) : p.leads) + (isClickPage ? '<div class="text-[10.5px] font-normal text-[#5E6C84]">chuyển tiếp</div>' : '') + '</td>' +
                '  <td class="px-5 py-3 text-right tabular-nums font-medium text-[#172B4D]">' + formatPercent(p.conversionRate) + (isClickPage ? '<div class="text-[10.5px] font-normal text-[#5E6C84]">CTR</div>' : '') + '</td>' +
                '</tr>'
            );
        }).join("");
    }

    function loadClients(renderTable) {
        var qs = new URLSearchParams();
        if (state.fromDate && !state.allTime) qs.set("fromDate", state.fromDate);
        if (state.toDate && !state.allTime) qs.set("toDate", state.toDate);
        if (state.clientSearch) qs.set("keyword", state.clientSearch);
        if (state.clientStatus && state.clientStatus !== "ALL") qs.set("status", state.clientStatus);
        if (state.clientPageType && state.clientPageType !== "ALL") qs.set("pageType", state.clientPageType);

        return apiFetch(API_BASE + "/pages?" + qs.toString())
            .then(function (data) {
                state.clients = data.pages || data.clients || [];
                populateClientFilterDropdown();
                updateClientPortalHeaderBadge();
                if (AUTH.isAdmin && (renderTable || state.activeTab === "clients")) {
                    renderClientsTable();
                }
            })
            .catch(function (err) {
                showToast(err.message, true);
            });
    }

    function updateClientPortalHeaderBadge() {
        var headerPill = byId("headerClientPagePill");
        var badge = byId("activePageBadge");
        if (AUTH.isAdmin) {
            if (badge) badge.classList.add("hidden");
            return;
        }
        var labelText;
        if (state.clients.length === 1) {
            labelText = state.clients[0].clientName;
        } else if (state.clients.length > 1) {
            labelText = state.clients.length + " Landing Pages được cấp quyền";
        } else {
            labelText = "Chưa được gán Landing Page";
        }
        if (headerPill) headerPill.textContent = labelText;
        if (badge) {
            badge.textContent = labelText;
            badge.classList.remove("hidden");
        }
    }

    function populateClientFilterDropdown() {
        var select = byId("filterClientId");
        if (!select) return;
        var previous = state.pageId || "ALL";
        var html = "";
        if (AUTH.isAdmin || state.clients.length > 1) {
            html += '<option value="ALL">' + (AUTH.isAdmin ? "Tất cả Landing Pages" : "Tất cả trang của tôi") + '</option>';
        }
        html += state.clients.map(function (c) {
            return '<option value="' + c.clientId + '">' + escapeHtml(c.clientName) + '</option>';
        }).join("");

        if (!AUTH.isAdmin && state.clients.length === 0) {
            html = '<option value="ALL">Chưa có Landing Page được gán</option>';
        }

        select.innerHTML = html;
        if (!AUTH.isAdmin && state.clients.length === 1) {
            state.pageId = String(state.clients[0].clientId);
            select.value = state.pageId;
        } else {
            select.value = previous;
            if (select.value !== previous) {
                select.value = "ALL";
                state.pageId = "ALL";
            }
        }
    }

    function renderClientsTable() {
        var tbody = byId("clientsTableBody");
        if (!tbody) return;
        var rows = state.clients || [];

        if (rows.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="px-5 py-8 text-center text-[#5E6C84]">Không tìm thấy Landing Page nào phù hợp.</td></tr>';
            return;
        }

        tbody.innerHTML = rows.map(function (c) {
            var planText = (c.carePlan && c.carePlan !== "NONE")
                ? c.carePlan + (c.planExpiresAt ? " (đến " + c.planExpiresAt + ")" : "")
                : "Chưa đăng ký";
            var ownersHtml = (c.owners && c.owners.length > 0)
                ? c.owners.map(function (o) {
                    return '<div class="text-[12px] font-medium text-[#172B4D]">' + escapeHtml(o.fullName || o.username) +
                        ' <span class="text-[11px] font-mono text-[#5E6C84]">(' + escapeHtml(o.username) + ')</span></div>';
                }).join("")
                : '<span class="text-[12px] text-[#8993A4]">Chưa gán tài khoản</span>';

            var isClickPage = c.pageType === "CLICK_THROUGH";
            return (
                '<tr class="hover:bg-[#F8F9FA] transition-colors">' +
                '  <td class="px-5 py-3.5">' +
                '    <div class="flex flex-wrap items-center gap-2"><span class="font-medium text-[#172B4D]">' + escapeHtml(c.clientName) + '</span>' + renderPageTypeBadge(c.pageType) + '</div>' +
                '    <div class="text-[12px] text-[#5E6C84] mt-0.5">' +
                (c.domainUrl ? '<a href="' + escapeAttr(normalizeHref(c.domainUrl)) + '" target="_blank" rel="noopener" class="text-[#0C66E4] hover:underline">' + escapeHtml(c.domainUrl) + '</a>' : 'Chưa cấu hình domain') +
                '    </div>' +
                '  </td>' +
                '  <td class="px-4 py-3.5">' + ownersHtml + '</td>' +
                '  <td class="px-4 py-3.5">' + renderStatusBadge(c.status) + '</td>' +
                '  <td class="px-4 py-3.5 text-[12px] text-[#44546F] tabular-nums">' + escapeHtml(planText) + '</td>' +
                '  <td class="px-4 py-3.5 text-right tabular-nums text-[#172B4D]">' +
                '    <div class="font-medium">' + formatNumber(c.views) + ' views</div>' +
                '    <div class="text-[11px] text-[#5E6C84]">' + formatNumber(c.uniqueVisitors) + ' unique</div>' +
                '  </td>' +
                '  <td class="px-4 py-3.5 text-right tabular-nums font-semibold ' + (isClickPage ? 'text-[#9A6700]' : 'text-[#107E3E]') + '">' + formatNumber(isClickPage ? (c.outboundClicks || 0) : c.leads) + (isClickPage ? '<div class="text-[10.5px] font-normal text-[#5E6C84]">chuyển tiếp</div>' : '') + '</td>' +
                '  <td class="px-5 py-3.5 text-right">' +
                '    <div class="inline-flex items-center gap-2">' +
                '      <button type="button" data-copy-key="' + escapeAttr(c.apiKey) + '" class="copy-script-btn h-8 px-2.5 rounded border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#172B4D]">Copy Mã Tracking</button>' +
                '      <button type="button" data-edit-id="' + c.clientId + '" class="edit-client-btn h-8 px-3 rounded border border-[#0C66E4]/30 bg-[#EBF3FF] hover:bg-[#DCEBFF] text-[12px] font-medium text-[#0C66E4]">Cấu hình</button>' +
                '    </div>' +
                '  </td>' +
                '</tr>'
            );
        }).join("");

        tbody.querySelectorAll(".copy-script-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                copyTrackingSnippet(btn.getAttribute("data-copy-key"));
            });
        });

        tbody.querySelectorAll(".edit-client-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                var id = Number(btn.getAttribute("data-edit-id"));
                var client = state.clients.find(function (item) { return item.clientId === id; });
                openClientDrawer(client || null);
            });
        });
    }

    function loadLeads() {
        syncLeadFiltersFromInputs();
        var qs = buildLeadQueryParams(true).toString();
        return apiFetch(API_BASE + "/leads?" + qs)
            .then(function (data) {
                state.leads.items = data.leads || [];
                state.leads.total = Number(data.total || 0);
                state.leads.page = Number(data.page || 1);
                state.leads.totalPages = Number(data.totalPages || 1);
                populateUtmSourceDropdown(data.utmSources || []);
                renderLeadsTable();
            })
            .catch(function (err) {
                showToast(err.message, true);
            });
    }

    function renderLeadsTable() {
        var tbody = byId("leadsTableBody");
        if (!tbody) return;
        var rows = state.leads.items || [];
        byId("leadsCountLabel").textContent = formatNumber(rows.length);
        byId("leadsTotalLabel").textContent = formatNumber(state.leads.total);
        byId("leadsPageLabel").textContent = "Trang " + state.leads.page + " / " + state.leads.totalPages;
        byId("leadsPrevBtn").disabled = state.leads.page <= 1;
        byId("leadsNextBtn").disabled = state.leads.page >= state.leads.totalPages;

        if (rows.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="px-5 py-8 text-center text-[#5E6C84]">Không có Lead nào khớp với bộ lọc hiện tại.</td></tr>';
            return;
        }

        tbody.innerHTML = rows.map(function (lead, idx) {
            var utmLabel = lead.utmSource ? lead.utmSource : "Direct";
            var campLabel = lead.utmCampaign ? " • " + lead.utmCampaign : "";
            var slaHtml = "";
            if (lead.isOverdue) {
                slaHtml = '<div class="mt-1"><span class="inline-flex items-center px-1.5 py-0.5 rounded bg-[#FDECEE] border border-[#F5C2C7] text-[10.5px] font-semibold text-[#B00020]">Chờ &gt;15p chưa gọi</span></div>';
            } else if (lead.contactedAt && lead.responseMinutes != null) {
                slaHtml = '<div class="mt-1 text-[11px] text-[#107E3E]">Gọi sau ' + lead.responseMinutes + 'p</div>';
            }
            var jSummary = summarizeLeadJourney(lead.journeyJson);
            var journeyHtml = jSummary
                ? '<div class="mt-1.5 flex flex-wrap items-center gap-1.5">' +
                  '  <span class="inline-flex items-center px-1.5 py-0.5 rounded bg-[#EBF3FF] text-[#0C66E4] text-[10.5px] font-medium">' + escapeHtml(jSummary) + '</span>' +
                  '  <button type="button" data-journey-idx="' + idx + '" class="lead-journey-btn text-[11px] font-medium text-[#0C66E4] hover:underline">Chi tiết</button>' +
                  '</div>'
                : '';

            var orderHtml = "";
            if (lead.productName || lead.shippingAddress || lead.quantity) {
                var oLine = [];
                if (lead.productName) oLine.push(lead.productName + (lead.quantity ? (" ×" + lead.quantity) : ""));
                else if (lead.quantity) oLine.push("SL: " + lead.quantity);
                orderHtml =
                    '<div class="mb-1.5 px-2 py-1 rounded bg-[#EBF5EE] border border-[#C5E2CE] text-[11.5px] text-[#172B4D]">' +
                    (oLine.length > 0 ? '<div class="font-medium text-[#107E3E]">' + escapeHtml(oLine.join(" ")) + '</div>' : '') +
                    (lead.shippingAddress ? '<div class="text-[11px] text-[#44546F] truncate" title="' + escapeAttr(lead.shippingAddress) + '">Giao: ' + escapeHtml(lead.shippingAddress) + '</div>' : '') +
                    '</div>';
            }

            return (
                '<tr class="hover:bg-[#F8F9FA] transition-colors">' +
                '  <td class="px-4 py-3 tabular-nums text-[12px] text-[#5E6C84] whitespace-nowrap">' +
                '    <div>' + escapeHtml(lead.createdAt || "") + '</div>' +
                slaHtml +
                '  </td>' +
                '  <td class="px-4 py-3 font-medium text-[#172B4D]">' +
                '    <div>' + escapeHtml(lead.clientName || "") + '</div>' +
                '    <div class="mt-1">' + renderPageTypeBadge(lead.pageType) + '</div>' +
                '  </td>' +
                '  <td class="px-4 py-3">' +
                '    <div class="font-medium text-[#172B4D]">' + escapeHtml(lead.fullName || "") + '</div>' +
                '    <div class="text-[12px] text-[#0C66E4] tabular-nums">' + escapeHtml(lead.phone || "") + '</div>' +
                (lead.email ? '<div class="text-[12px] text-[#5E6C84]">' + escapeHtml(lead.email) + '</div>' : '') +
                '  </td>' +
                '  <td class="px-4 py-3 max-w-[270px]">' +
                orderHtml +
                '    <div class="text-[12px] text-[#172B4D] break-words">' + escapeHtml(lead.note || "—") + '</div>' +
                '    <div class="mt-1 text-[11px] text-[#5E6C84]">Nguồn: ' + escapeHtml(utmLabel + campLabel) + '</div>' +
                journeyHtml +
                '  </td>' +
                '  <td class="px-4 py-3 space-y-1.5 min-w-[165px]">' +
                '    <select data-lead-id="' + lead.leadId + '" class="lead-status-select w-full h-8 px-2 rounded border text-[12px] font-medium focus:outline-none ' + leadStatusClasses(lead.status) + '">' +
                '      <option value="NEW"' + selectedIf(lead.status, "NEW") + '>Mới</option>' +
                '      <option value="CONTACTED"' + selectedIf(lead.status, "CONTACTED") + '>Đã gọi</option>' +
                '      <option value="CONVERTED"' + selectedIf(lead.status, "CONVERTED") + '>Đã chuyển đổi</option>' +
                '      <option value="QUALIFIED"' + selectedIf(lead.status, "QUALIFIED") + '>Chốt đơn</option>' +
                '      <option value="CANCELLED"' + selectedIf(lead.status, "CANCELLED") + '>Đã hủy</option>' +
                '      <option value="SPAM"' + selectedIf(lead.status, "SPAM") + '>Spam</option>' +
                '    </select>' +
                '    <input type="number" min="0" step="10000" data-lead-id="' + lead.leadId + '" value="' + (lead.dealValueVnd != null ? lead.dealValueVnd : "") + '" placeholder="Giá trị đơn (VNĐ)" class="lead-deal-input w-full h-7 px-2 rounded border border-[#DFE1E6] bg-white text-[11.5px] tabular-nums text-[#172B4D] focus:outline-none focus:border-[#0C66E4]">' +
                '  </td>' +
                '  <td class="px-4 py-3 min-w-[200px]">' +
                '    <input type="text" data-lead-id="' + lead.leadId + '" value="' + escapeAttr(lead.adminNote || "") + '" placeholder="Thêm ghi chú xử lý..." class="lead-note-input w-full h-8 px-2.5 rounded border border-[#DFE1E6] bg-white text-[12px] text-[#172B4D] focus:outline-none focus:border-[#0C66E4]">' +
                '  </td>' +
                '</tr>'
            );
        }).join("");

        tbody.querySelectorAll(".lead-journey-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                var lead = rows[Number(btn.getAttribute("data-journey-idx"))];
                if (lead) openLeadJourneyModal(lead);
            });
        });

        tbody.querySelectorAll(".lead-status-select").forEach(function (sel) {
            sel.addEventListener("change", function () {
                var leadId = sel.getAttribute("data-lead-id");
                var newStatus = sel.value;
                sel.className = "lead-status-select w-full h-8 px-2 rounded border text-[12px] font-medium focus:outline-none " + leadStatusClasses(newStatus);
                patchLead(leadId, { status: newStatus }, "Đã cập nhật trạng thái Lead");
            });
        });

        tbody.querySelectorAll(".lead-deal-input").forEach(function (input) {
            var initialVal = input.value;
            input.addEventListener("keydown", function (e) {
                if (e.key === "Enter") {
                    e.preventDefault();
                    input.blur();
                }
            });
            input.addEventListener("blur", function () {
                if (input.value === initialVal) return;
                initialVal = input.value;
                var leadId = input.getAttribute("data-lead-id");
                var raw = input.value.trim();
                var val = raw === "" ? null : Number(raw);
                if (val !== null && (isNaN(val) || val < 0)) {
                    showToast("Giá trị đơn hàng không hợp lệ", true);
                    return;
                }
                patchLead(leadId, { dealValueVnd: val }, "Đã lưu doanh thu đơn hàng");
            });
        });

        tbody.querySelectorAll(".lead-note-input").forEach(function (input) {
            var initialVal = input.value;
            input.addEventListener("keydown", function (e) {
                if (e.key === "Enter") {
                    e.preventDefault();
                    input.blur();
                }
            });
            input.addEventListener("blur", function () {
                if (input.value === initialVal) return;
                initialVal = input.value;
                var leadId = input.getAttribute("data-lead-id");
                patchLead(leadId, { adminNote: input.value }, "Đã lưu ghi chú nội bộ");
            });
        });
    }

    function parseJourneyObj(rawJson) {
        if (!rawJson) return null;
        try {
            return typeof rawJson === "string" ? JSON.parse(rawJson) : rawJson;
        } catch (e) {
            return null;
        }
    }

    function summarizeLeadJourney(rawJson) {
        var j = parseJourneyObj(rawJson);
        if (!j) return "";
        var parts = [];
        if (j.maxScrollPct != null) parts.push("Cuộn " + j.maxScrollPct + "%");
        if (j.engagedSeconds != null) parts.push("Đọc " + formatDuration(j.engagedSeconds));
        if (j.visitCount != null && j.visitCount > 1) parts.push("Lần #" + j.visitCount);
        return parts.join(" • ");
    }

    function openLeadJourneyModal(lead) {
        var j = parseJourneyObj(lead.journeyJson) || {};
        byId("journeyModalTitle").textContent = "Hành trình: " + (lead.fullName || "Khách hàng");
        byId("journeyModalSubtitle").textContent = (lead.clientName || "") + " • " + (lead.phone || "");

        var sections = Array.isArray(j.sectionsViewed) ? j.sectionsViewed : [];
        var secHtml = sections.length > 0
            ? '<div class="flex flex-wrap gap-1.5">' + sections.map(function (s) {
                return '<span class="px-2 py-1 rounded bg-[#F5F6F7] border border-[#DFE1E6] font-mono text-[11px] text-[#172B4D]">#' + escapeHtml(s) + '</span>';
            }).join("") + '</div>'
            : '<div class="text-[#5E6C84]">Không có dữ liệu section.</div>';

        var firstUtm = j.firstUtm ? [j.firstUtm.utmSource, j.firstUtm.utmMedium, j.firstUtm.utmCampaign].filter(Boolean).join(" / ") : "Direct";
        var lastUtm = j.lastUtm ? [j.lastUtm.utmSource, j.lastUtm.utmMedium, j.lastUtm.utmCampaign].filter(Boolean).join(" / ") : (lead.utmSource || "Direct");

        byId("journeyModalBody").innerHTML =
            '<div class="grid grid-cols-2 sm:grid-cols-4 gap-3">' +
            '  <div class="p-3 rounded-lg bg-[#F8F9FA] border border-[#DFE1E6]"><div class="text-[11px] text-[#5E6C84]">Lần ghé</div><div class="text-[16px] font-semibold mt-0.5 tabular-nums">' + (j.visitCount || 1) + '</div></div>' +
            '  <div class="p-3 rounded-lg bg-[#F8F9FA] border border-[#DFE1E6]"><div class="text-[11px] text-[#5E6C84]">Thời gian đọc</div><div class="text-[16px] font-semibold mt-0.5 tabular-nums">' + formatDuration(j.engagedSeconds || 0) + '</div></div>' +
            '  <div class="p-3 rounded-lg bg-[#F8F9FA] border border-[#DFE1E6]"><div class="text-[11px] text-[#5E6C84]">Độ sâu cuộn</div><div class="text-[16px] font-semibold mt-0.5 tabular-nums">' + (j.maxScrollPct || 0) + '%</div></div>' +
            '  <div class="p-3 rounded-lg bg-[#F8F9FA] border border-[#DFE1E6]"><div class="text-[11px] text-[#5E6C84]">Lượt bấm CTA</div><div class="text-[16px] font-semibold mt-0.5 tabular-nums">' + (j.ctaCount || 0) + '</div></div>' +
            '</div>' +
            '<div><div class="text-[11px] font-semibold uppercase tracking-wider text-[#5E6C84] mb-1.5">Các mục đã dừng đọc trên trang</div>' + secHtml + '</div>' +
            '<div class="space-y-1.5 text-[12px] pt-2 border-t border-[#EBECF0]">' +
            '  <div><span class="text-[#5E6C84]">Nguồn chạm đầu (First-touch):</span> <strong class="text-[#172B4D]">' + escapeHtml(firstUtm || "Direct") + '</strong></div>' +
            '  <div><span class="text-[#5E6C84]">Nguồn chốt form (Last-touch):</span> <strong class="text-[#0C66E4]">' + escapeHtml(lastUtm || "Direct") + '</strong></div>' +
            (lead.pageUrl ? '<div class="truncate"><span class="text-[#5E6C84]">URL:</span> ' + escapeHtml(lead.pageUrl) + '</div>' : '') +
            '</div>';

        byId("leadJourneyModal").classList.remove("hidden");
    }

    function openAdSpendModal() {
        var select = byId("adSpendClientId");
        if (select) {
            select.innerHTML = (state.clients || []).map(function (c) {
                return '<option value="' + c.clientId + '">' + escapeHtml(c.clientName) + '</option>';
            }).join("");
            if (state.pageId && state.pageId !== "ALL") {
                select.value = state.pageId;
            }
        }
        if (byId("adSpendDate") && !byId("adSpendDate").value) {
            byId("adSpendDate").value = formatIsoDate(new Date());
        }
        loadAdSpendList();
        byId("adSpendModal").classList.remove("hidden");
    }

    function loadAdSpendList() {
        var qs = buildCommonQueryParams().toString();
        apiFetch(API_BASE + "/ad-spend?" + qs)
            .then(function (data) {
                var tbody = byId("adSpendTableBody");
                if (!tbody) return;
                var items = data.items || [];
                if (items.length === 0) {
                    tbody.innerHTML = '<tr><td colspan="5" class="px-4 py-6 text-center text-[#5E6C84]">Chưa có khoản chi phí nào trong kỳ lọc.</td></tr>';
                    return;
                }
                tbody.innerHTML = items.map(function (it) {
                    return (
                        '<tr class="hover:bg-[#F8F9FA]">' +
                        '  <td class="px-3 py-2.5 tabular-nums text-[#5E6C84]">' + escapeHtml(it.spendDate || "") + '</td>' +
                        '  <td class="px-3 py-2.5 font-medium text-[#172B4D]">' + escapeHtml(it.clientName || "") + '</td>' +
                        '  <td class="px-3 py-2.5">' + escapeHtml(it.utmSource || "Facebook") + (it.utmCampaign ? ' • ' + escapeHtml(it.utmCampaign) : '') + '</td>' +
                        '  <td class="px-3 py-2.5 text-right tabular-nums font-medium text-[#172B4D]">' + formatVnd(it.amountVnd) + '</td>' +
                        '  <td class="px-3 py-2.5 text-right">' +
                        '    <button type="button" data-del-spend="' + it.id + '" class="del-spend-btn text-[11px] font-medium text-[#B00020] hover:underline">Xóa</button>' +
                        '  </td>' +
                        '</tr>'
                    );
                }).join("");

                tbody.querySelectorAll(".del-spend-btn").forEach(function (btn) {
                    btn.addEventListener("click", function () {
                        var id = btn.getAttribute("data-del-spend");
                        apiFetch(API_BASE + "/ad-spend/" + id, { method: "DELETE" })
                            .then(function () {
                                showToast("Đã xóa chi phí Ads", false);
                                loadAdSpendList();
                                loadOverview();
                            })
                            .catch(function (err) {
                                showToast(err.message, true);
                            });
                    });
                });
            })
            .catch(function (err) {
                showToast(err.message, true);
            });
    }

    function handleCreateAdSpend(e) {
        e.preventDefault();
        var payload = {
            clientId: Number(byId("adSpendClientId").value),
            spendDate: byId("adSpendDate").value,
            utmSource: byId("adSpendSource").value.trim() || "Facebook",
            utmCampaign: byId("adSpendCampaign").value.trim(),
            amountVnd: Number(byId("adSpendAmount").value || 0)
        };
        apiFetch(API_BASE + "/ad-spend", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        }).then(function () {
            showToast("Đã thêm chi phí quảng cáo", false);
            byId("adSpendAmount").value = "";
            loadAdSpendList();
            loadOverview();
        }).catch(function (err) {
            showToast(err.message, true);
        });
    }

    function patchLead(leadId, payload, successMsg) {
        apiFetch(API_BASE + "/leads/" + leadId, {
            method: "PATCH",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        }).then(function () {
            showToast(successMsg, false);
        }).catch(function (err) {
            showToast(err.message, true);
        });
    }

    function loadUsers() {
        var qs = new URLSearchParams();
        if (state.userSearch) qs.set("keyword", state.userSearch);
        if (state.userRole && state.userRole !== "ALL") qs.set("role", state.userRole);
        if (state.userActive && state.userActive !== "ALL") qs.set("status", state.userActive);

        return apiFetch(API_BASE + "/users?" + qs.toString())
            .then(function (data) {
                state.users = data.users || [];
                renderUsersTable();
            })
            .catch(function (err) {
                showToast(err.message, true);
            });
    }

    function renderUsersTable() {
        var tbody = byId("usersTableBody");
        if (!tbody) return;
        var users = state.users || [];
        if (byId("usersCountLabel")) byId("usersCountLabel").textContent = formatNumber(users.length);

        if (users.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="px-5 py-8 text-center text-[#5E6C84]">Không tìm thấy tài khoản nào phù hợp.</td></tr>';
            return;
        }

        tbody.innerHTML = users.map(function (u) {
            var roleCls = u.role === "ADMIN"
                ? "bg-[#EBF3FF] text-[#0C66E4] border-[#BFD7F7]"
                : "bg-[#F5F6F7] text-[#172B4D] border-[#DFE1E6]";
            var statusCls = u.isActive
                ? "bg-[#EBF5EE] text-[#107E3E] border-[#C5E2CE]"
                : "bg-[#FDECEE] text-[#B00020] border-[#F5C2C7]";
            var statusLabel = u.isActive ? "Hoạt động" : "Đã khóa";
            var pagesHtml = u.role === "ADMIN"
                ? '<span class="text-[12px] text-[#5E6C84]">Toàn quyền hệ thống</span>'
                : ((u.assignedPages && u.assignedPages.length > 0)
                    ? u.assignedPages.map(function (p) {
                        return '<span class="inline-flex items-center px-2 py-0.5 mr-1 mb-1 rounded bg-[#F5F6F7] border border-[#DFE1E6] text-[11px] font-medium text-[#172B4D]">' + escapeHtml(p.clientName) + '</span>';
                    }).join("")
                    : '<span class="text-[12px] text-[#8993A4]">Chưa gán trang</span>');

            var isSelf = AUTH.username && u.username === AUTH.username;
            var toggleBtn = isSelf
                ? ''
                : '<button type="button" data-toggle-uid="' + u.userId + '" class="toggle-user-btn h-8 px-2.5 rounded border ' +
                  (u.isActive ? 'border-[#F5C2C7] bg-[#FDECEE] hover:bg-[#FAD6DB] text-[#B00020]' : 'border-[#C5E2CE] bg-[#EBF5EE] hover:bg-[#D9EFE0] text-[#107E3E]') +
                  ' text-[12px] font-medium">' + (u.isActive ? 'Khóa' : 'Mở khóa') + '</button>';

            var emailHtml = u.email
                ? '<div class="text-[11px] text-[#0C66E4] mt-0.5">' + escapeHtml(u.email) + '</div>'
                : '<div class="text-[11px] text-[#9A6700] mt-0.5">Chưa có email nhận OTP</div>';

            return (
                '<tr class="hover:bg-[#F8F9FA] transition-colors">' +
                '  <td class="px-5 py-3.5">' +
                '    <div class="font-medium text-[#172B4D]">' + escapeHtml(u.fullName) + '</div>' +
                '    <div class="text-[12px] font-mono text-[#5E6C84]">' + escapeHtml(u.username) + '</div>' +
                emailHtml +
                '  </td>' +
                '  <td class="px-4 py-3.5"><span class="inline-flex items-center px-2 py-0.5 rounded border text-[11px] font-semibold ' + roleCls + '">' + escapeHtml(u.role) + '</span></td>' +
                '  <td class="px-4 py-3.5 max-w-[300px]">' + pagesHtml + '</td>' +
                '  <td class="px-4 py-3.5 tabular-nums text-[12px] text-[#5E6C84]">' + escapeHtml(u.lastLoginAt || "Chưa đăng nhập") + '</td>' +
                '  <td class="px-4 py-3.5"><span class="inline-flex items-center px-2 py-0.5 rounded border text-[11px] font-medium ' + statusCls + '">' + statusLabel + '</span></td>' +
                '  <td class="px-5 py-3.5 text-right">' +
                '    <div class="inline-flex items-center gap-2">' +
                '      <button type="button" data-email-uid="' + u.userId + '" data-email-uname="' + escapeAttr(u.username) + '" data-email-val="' + escapeAttr(u.email || "") + '" class="edit-user-email-btn h-8 px-2.5 rounded border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#172B4D]">Sửa Email</button>' +
                '      <button type="button" data-reset-uid="' + u.userId + '" data-reset-uname="' + escapeAttr(u.username) + '" class="reset-user-pwd-btn h-8 px-2.5 rounded border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#172B4D]">Đặt lại MK</button>' +
                toggleBtn +
                '    </div>' +
                '  </td>' +
                '</tr>'
            );
        }).join("");

        tbody.querySelectorAll(".edit-user-email-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                openAdminEditEmailModal(
                    btn.getAttribute("data-email-uid"),
                    btn.getAttribute("data-email-uname"),
                    btn.getAttribute("data-email-val")
                );
            });
        });

        tbody.querySelectorAll(".reset-user-pwd-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                openAdminResetModal(btn.getAttribute("data-reset-uid"), btn.getAttribute("data-reset-uname"));
            });
        });

        tbody.querySelectorAll(".toggle-user-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                var uid = btn.getAttribute("data-toggle-uid");
                apiFetch(API_BASE + "/users/" + uid + "/toggle-status", { method: "PATCH" })
                    .then(function (res) {
                        showToast(res.message || "Đã cập nhật trạng thái tài khoản", false);
                        loadUsers();
                    })
                    .catch(function (err) {
                        showToast(err.message, true);
                    });
            });
        });
    }

    function openAdminEditEmailModal(userId, username, currentEmail) {
        if (!byId("adminEditEmailModal")) return;
        byId("adminEditEmailUserId").value = userId;
        byId("adminEditEmailTargetLabel").textContent = "Tài khoản: " + username;
        byId("adminEditEmailInput").value = currentEmail || "";
        byId("adminEditEmailModal").classList.remove("hidden");
    }

    function closeAdminEditEmailModal() {
        if (!byId("adminEditEmailModal")) return;
        byId("adminEditEmailModal").classList.add("hidden");
    }

    function handleAdminEditEmailSubmit(e) {
        e.preventDefault();
        var uid = byId("adminEditEmailUserId").value;
        var email = byId("adminEditEmailInput").value.trim();
        apiFetch(API_BASE + "/users/" + uid + "/email", {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ email: email })
        }).then(function (res) {
            closeAdminEditEmailModal();
            showToast(res.message || "Đã cập nhật email tài khoản", false);
            loadUsers();
        }).catch(function (err) {
            showToast(err.message, true);
        });
    }

    function openAdminResetModal(userId, username) {
        byId("adminResetUserId").value = userId;
        byId("adminResetTargetLabel").textContent = "Tài khoản: " + username;
        byId("adminResetNewPassword").value = generateStrongPassword(10);
        byId("adminResetPwdModal").classList.remove("hidden");
    }

    function closeAdminResetModal() {
        byId("adminResetPwdModal").classList.add("hidden");
    }

    function handleAdminResetPasswordSubmit(e) {
        e.preventDefault();
        var uid = byId("adminResetUserId").value;
        var newPassword = byId("adminResetNewPassword").value;
        apiFetch(API_BASE + "/users/" + uid + "/reset-password", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ newPassword: newPassword })
        }).then(function (res) {
            closeAdminResetModal();
            showToast(res.message || "Đã đặt lại mật khẩu thành công", false);
        }).catch(function (err) {
            showToast(err.message, true);
        });
    }

    function loadPackages() {
        var qs = new URLSearchParams();
        if (state.pkgType && state.pkgType !== "ALL") qs.set("type", state.pkgType);
        if (state.pkgStatus && state.pkgStatus !== "ALL") qs.set("status", state.pkgStatus);
        if (state.pkgSearch) qs.set("keyword", state.pkgSearch);

        return apiFetch(API_BASE + "/packages?" + qs.toString())
            .then(function (data) {
                state.packages = data.packages || [];
                renderPackagesTable();
            })
            .catch(function (err) {
                showToast(err.message, true);
            });
    }

    function renderPackagesTable() {
        var tbody = byId("packagesTableBody");
        if (!tbody) return;
        var rows = state.packages || [];

        if (rows.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="px-5 py-8 text-center text-[#5E6C84]">Chưa có gói dịch vụ nào khớp với bộ lọc.</td></tr>';
            return;
        }

        tbody.innerHTML = rows.map(function (pkg) {
            var isCare = pkg.packageType === "CARE";
            var typeBadge = isCare
                ? '<span class="inline-flex items-center px-2 py-0.5 rounded border text-[11px] font-medium bg-[#FFF8E6] text-[#9A6700] border-[#F2DFB3]">Bảo trì</span>'
                : '<span class="inline-flex items-center px-2 py-0.5 rounded border text-[11px] font-medium bg-[#EBF3FF] text-[#0C66E4] border-[#BFD7F7]">Thiết kế</span>';
            var statusBadge = pkg.isActive
                ? '<span class="inline-flex items-center px-2 py-0.5 rounded border text-[11px] font-medium bg-[#EBF5EE] text-[#107E3E] border-[#C5E2CE]">Hiển thị</span>'
                : '<span class="inline-flex items-center px-2 py-0.5 rounded border text-[11px] font-medium bg-[#F1F2F4] text-[#5E6C84] border-[#DFE1E6]">Đang ẩn</span>';

            var priceHtml = '<div class="font-semibold text-[#172B4D] tabular-nums">' + formatVndAdmin(pkg.priceVnd) + (isCare ? "/tháng" : "") + '</div>';
            if (isCare && pkg.yearlyPriceVnd != null) {
                priceHtml += '<div class="text-[11px] text-[#5E6C84] tabular-nums">Năm: ' + formatVndAdmin(pkg.yearlyPriceVnd) + '/tháng</div>';
            } else if (!isCare && pkg.deliveryTimeVi) {
                priceHtml += '<div class="text-[11px] text-[#5E6C84]">' + escapeHtml(pkg.deliveryTimeVi) + '</div>';
            }

            var feats = Array.isArray(pkg.featuresVi) ? pkg.featuresVi : [];
            var featsHtml = '<ul class="space-y-0.5 text-[12px] text-[#44546F]">' +
                feats.slice(0, 3).map(function (f) {
                    return '<li class="truncate max-w-[300px]">• ' + escapeHtml(f) + '</li>';
                }).join("") +
                (feats.length > 3 ? '<li class="text-[11px] text-[#8993A4]">+ ' + (feats.length - 3) + ' quyền lợi khác</li>' : '') +
                '</ul>';

            var labels = [];
            if (pkg.isFeatured) labels.push('<span class="px-1.5 py-0.5 rounded bg-[#EBF3FF] text-[#0C66E4] text-[10px] font-semibold">Nổi bật</span>');
            if (pkg.badgeVi) labels.push('<span class="px-1.5 py-0.5 rounded bg-[#F5F6F7] text-[#172B4D] border border-[#DFE1E6] text-[10px] font-medium">' + escapeHtml(pkg.badgeVi) + '</span>');

            return (
                '<tr class="hover:bg-[#F8F9FA] transition-colors">' +
                '  <td class="px-4 py-3.5 text-center tabular-nums font-medium text-[#5E6C84]">' + escapeHtml(pkg.sortOrder) + '</td>' +
                '  <td class="px-4 py-3.5 whitespace-nowrap">' + typeBadge + '</td>' +
                '  <td class="px-4 py-3.5">' +
                '    <div class="font-medium text-[#172B4D]">' + escapeHtml(pkg.nameVi) + '</div>' +
                (labels.length > 0 ? '<div class="mt-1 flex flex-wrap gap-1">' + labels.join("") + '</div>' : '') +
                (pkg.descriptionVi ? '<div class="mt-1 text-[11px] text-[#5E6C84] max-w-[230px] line-clamp-2">' + escapeHtml(pkg.descriptionVi) + '</div>' : '') +
                '  </td>' +
                '  <td class="px-4 py-3.5 text-right whitespace-nowrap">' + priceHtml + '</td>' +
                '  <td class="px-4 py-3.5">' + featsHtml + '</td>' +
                '  <td class="px-4 py-3.5 whitespace-nowrap">' + statusBadge + '</td>' +
                '  <td class="px-5 py-3.5 text-right whitespace-nowrap">' +
                '    <div class="inline-flex items-center gap-1.5">' +
                '      <button type="button" data-edit-pkg="' + pkg.id + '" class="edit-pkg-btn h-8 px-2.5 rounded border border-[#0C66E4]/30 bg-[#EBF3FF] hover:bg-[#DCEBFF] text-[12px] font-medium text-[#0C66E4]">Sửa</button>' +
                '      <button type="button" data-toggle-pkg="' + pkg.id + '" class="toggle-pkg-btn h-8 px-2.5 rounded border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#172B4D]">' + (pkg.isActive ? "Ẩn" : "Hiện") + '</button>' +
                '      <button type="button" data-del-pkg="' + pkg.id + '" data-del-name="' + escapeAttr(pkg.nameVi) + '" class="del-pkg-btn h-8 px-2.5 rounded border border-[#F5C2C7] bg-[#FDECEE] hover:bg-[#FAD6DB] text-[12px] font-medium text-[#B00020]">Xóa</button>' +
                '    </div>' +
                '  </td>' +
                '</tr>'
            );
        }).join("");

        tbody.querySelectorAll(".edit-pkg-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                var id = Number(btn.getAttribute("data-edit-pkg"));
                var found = state.packages.find(function (p) { return p.id === id; });
                if (found) openPackageDrawer(found);
            });
        });

        tbody.querySelectorAll(".toggle-pkg-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                handleTogglePackageStatus(btn.getAttribute("data-toggle-pkg"));
            });
        });

        tbody.querySelectorAll(".del-pkg-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                handleDeletePackage(btn.getAttribute("data-del-pkg"), btn.getAttribute("data-del-name"));
            });
        });
    }

    function syncPackageDrawerTypeFields() {
        var type = byId("pkgType").value;
        var isCare = type === "CARE";
        byId("pkgCareYearlyWrap").classList.toggle("hidden", !isCare);
        byId("pkgDesignTimeWrap").classList.remove("hidden");
        byId("pkgDesignDescWrap").classList.remove("hidden");
        if (byId("pkgDeliveryViLabel")) {
            byId("pkgDeliveryViLabel").textContent = isCare ? "Ưu đãi tháng đầu (VI)" : "Thời gian bàn giao (VI)";
        }
        if (byId("pkgDeliveryEnLabel")) {
            byId("pkgDeliveryEnLabel").textContent = isCare ? "First month offer (EN)" : "Delivery time (EN)";
        }
    }

    function openPackageDrawer(pkg) {
        var isEdit = Boolean(pkg && pkg.id);
        byId("pkgId").value = isEdit ? pkg.id : "";
        byId("pkgDrawerTitle").textContent = isEdit ? "Chỉnh sửa gói dịch vụ" : "Thêm gói dịch vụ mới";
        byId("pkgDrawerSubtitle").textContent = isEdit
            ? ("Mã gói #" + pkg.id + " - Thay đổi sẽ cập nhật lên trang chủ ngay sau khi lưu")
            : "Tạo mới gói Thiết kế Landing Page hoặc gói Chăm sóc & Bảo trì";

        byId("pkgType").value = isEdit ? (pkg.packageType || "DESIGN") : (state.pkgType !== "ALL" ? state.pkgType : "DESIGN");
        byId("pkgSortOrder").value = isEdit ? (pkg.sortOrder != null ? pkg.sortOrder : 1) : (state.packages.length + 1);
        byId("pkgIsActive").value = isEdit ? String(Boolean(pkg.isActive)) : "true";
        byId("pkgNameVi").value = isEdit ? (pkg.nameVi || "") : "";
        byId("pkgNameEn").value = isEdit ? (pkg.nameEn || "") : "";
        byId("pkgPriceVnd").value = isEdit && pkg.priceVnd != null ? pkg.priceVnd : "";
        byId("pkgYearlyPriceVnd").value = isEdit && pkg.yearlyPriceVnd != null ? pkg.yearlyPriceVnd : "";
        byId("pkgDeliveryVi").value = isEdit ? (pkg.deliveryTimeVi || "") : "";
        byId("pkgDeliveryEn").value = isEdit ? (pkg.deliveryTimeEn || "") : "";
        byId("pkgBadgeVi").value = isEdit ? (pkg.badgeVi || "") : "";
        byId("pkgBadgeEn").value = isEdit ? (pkg.badgeEn || "") : "";
        byId("pkgIsFeatured").checked = isEdit ? Boolean(pkg.isFeatured) : false;
        byId("pkgDescVi").value = isEdit ? (pkg.descriptionVi || "") : "";
        byId("pkgDescEn").value = isEdit ? (pkg.descriptionEn || "") : "";
        byId("pkgFeaturesVi").value = isEdit ? (pkg.featuresViText || (pkg.featuresVi || []).join("\n")) : "";
        byId("pkgFeaturesEn").value = isEdit ? (pkg.featuresEnText || (pkg.featuresEn || []).join("\n")) : "";

        syncPackageDrawerTypeFields();
        byId("packageDrawerBackdrop").classList.remove("hidden");
        byId("packageDrawer").classList.remove("hidden");
        byId("packageDrawer").setAttribute("aria-hidden", "false");
    }

    function closePackageDrawer() {
        byId("packageDrawerBackdrop").classList.add("hidden");
        byId("packageDrawer").classList.add("hidden");
        byId("packageDrawer").setAttribute("aria-hidden", "true");
    }

    function handleSavePackage(e) {
        e.preventDefault();
        var pkgId = byId("pkgId").value;
        var isEdit = Boolean(pkgId);
        var pkgType = byId("pkgType").value;

        var payload = {
            packageType: pkgType,
            sortOrder: Number(byId("pkgSortOrder").value || 0),
            isActive: byId("pkgIsActive").value === "true",
            nameVi: byId("pkgNameVi").value.trim(),
            nameEn: byId("pkgNameEn").value.trim(),
            priceVnd: Number(byId("pkgPriceVnd").value || 0),
            yearlyPriceVnd: pkgType === "CARE" && byId("pkgYearlyPriceVnd").value !== ""
                ? Number(byId("pkgYearlyPriceVnd").value)
                : null,
            deliveryTimeVi: byId("pkgDeliveryVi").value.trim(),
            deliveryTimeEn: byId("pkgDeliveryEn").value.trim(),
            badgeVi: byId("pkgBadgeVi").value.trim(),
            badgeEn: byId("pkgBadgeEn").value.trim(),
            isFeatured: byId("pkgIsFeatured").checked,
            descriptionVi: byId("pkgDescVi").value.trim(),
            descriptionEn: byId("pkgDescEn").value.trim(),
            featuresVi: byId("pkgFeaturesVi").value,
            featuresEn: byId("pkgFeaturesEn").value
        };

        var url = isEdit ? (API_BASE + "/packages/" + pkgId) : (API_BASE + "/packages");
        var method = isEdit ? "PUT" : "POST";

        apiFetch(url, {
            method: method,
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        }).then(function () {
            closePackageDrawer();
            showToast(isEdit ? "Đã cập nhật gói dịch vụ" : "Đã tạo gói dịch vụ mới", false);
            loadPackages();
        }).catch(function (err) {
            showToast(err.message, true);
        });
    }

    function handleTogglePackageStatus(pkgId) {
        apiFetch(API_BASE + "/packages/" + pkgId + "/toggle-status", { method: "PATCH" })
            .then(function (res) {
                showToast(res.message || "Đã cập nhật trạng thái hiển thị", false);
                loadPackages();
            })
            .catch(function (err) {
                showToast(err.message, true);
            });
    }

    function handleDeletePackage(pkgId, pkgName) {
        if (!window.confirm("Bạn có chắc chắn muốn xóa gói \"" + (pkgName || pkgId) + "\"? Gói bị xóa sẽ biến mất khỏi trang chủ.")) {
            return;
        }
        apiFetch(API_BASE + "/packages/" + pkgId, { method: "DELETE" })
            .then(function (res) {
                showToast(res.message || "Đã xóa gói dịch vụ", false);
                loadPackages();
            })
            .catch(function (err) {
                showToast(err.message, true);
            });
    }

    function formatVndAdmin(val) {
        return Math.round(Number(val || 0)).toString().replace(/\B(?=(\d{3})+(?!\d))/g, ".") + "đ";
    }

    function openChangePasswordModal() {
        byId("cpCurrentPassword").value = "";
        byId("cpNewPassword").value = "";
        byId("cpConfirmPassword").value = "";
        byId("changePasswordModal").classList.remove("hidden");
    }

    function closeChangePasswordModal() {
        byId("changePasswordModal").classList.add("hidden");
    }

    function handleChangePasswordSubmit(e) {
        e.preventDefault();
        var currentPassword = byId("cpCurrentPassword").value;
        var newPassword = byId("cpNewPassword").value;
        var confirmPassword = byId("cpConfirmPassword").value;
        if (newPassword !== confirmPassword) {
            showToast("Mật khẩu xác nhận không khớp", true);
            return;
        }
        apiFetch(AUTH_BASE + "/change-password", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                currentPassword: currentPassword,
                newPassword: newPassword,
                confirmPassword: confirmPassword
            })
        }).then(function (res) {
            closeChangePasswordModal();
            showToast(res.message || "Đổi mật khẩu thành công", false);
        }).catch(function (err) {
            showToast(err.message, true);
        });
    }

    function openClientDrawer(client) {
        var isEdit = Boolean(client && client.clientId);
        byId("drawerClientId").value = isEdit ? client.clientId : "";
        byId("drawerTitle").textContent = isEdit ? "Cấu hình Landing Page" : "Tạo Landing Page mới";
        byId("drawerSubtitle").textContent = isEdit
            ? ("Mã dự án #" + client.clientId + " — Chỉnh sửa thông tin và tài khoản sở hữu")
            : "Tạo mới Landing Page kèm cấp tài khoản Client Portal";

        byId("drawerApiSection").classList.toggle("hidden", !isEdit);
        if (isEdit) {
            updateDrawerKeyPreview(client.apiKey || "");
        }

        byId("drawerClientName").value = isEdit ? (client.clientName || "") : "";
        if (byId("drawerPageType")) byId("drawerPageType").value = isEdit ? (client.pageType || "LEAD_GEN") : "LEAD_GEN";
        byId("drawerDomainUrl").value = isEdit ? (client.domainUrl || "") : "";
        byId("drawerAllowedOrigin").value = isEdit ? (client.allowedOrigin || "") : "";
        byId("drawerStatus").value = isEdit ? (client.status || "ACTIVE") : "ACTIVE";
        byId("drawerCarePlan").value = isEdit ? (client.carePlan || "NONE") : "NONE";
        byId("drawerPlanExpiresAt").value = isEdit ? (client.planExpiresAt || "") : "";

        byId("drawerClientFullName").value = "";
        byId("drawerClientUsername").value = "";
        if (byId("drawerClientEmail")) byId("drawerClientEmail").value = "";
        byId("drawerClientPassword").value = "";

        byId("drawerTelegramToken").value = isEdit ? (client.telegramBotToken || "") : "";
        byId("drawerTelegramChatId").value = isEdit ? (client.telegramChatId || "") : "";
        byId("drawerZaloAppId").value = isEdit ? (client.zaloAppId || "") : "";
        byId("drawerZaloSecretKey").value = isEdit ? (client.zaloSecretKey || "") : "";
        byId("drawerZaloRecipientId").value = isEdit ? (client.zaloRecipientId || "") : "";
        byId("drawerZaloWebhookUrl").value = isEdit ? (client.zaloWebhookUrl || "") : "";
        byId("drawerZaloAccessToken").value = isEdit ? (client.zaloAccessToken || "") : "";
        byId("drawerZaloRefreshToken").value = isEdit ? (client.zaloRefreshToken || "") : "";

        byId("clientDrawerBackdrop").classList.remove("hidden");
        byId("clientDrawer").classList.remove("hidden");
        byId("clientDrawer").setAttribute("aria-hidden", "false");
    }

    function closeClientDrawer() {
        byId("clientDrawerBackdrop").classList.add("hidden");
        byId("clientDrawer").classList.add("hidden");
        byId("clientDrawer").setAttribute("aria-hidden", "true");
    }

    function updateDrawerKeyPreview(apiKey) {
        byId("drawerApiKey").value = apiKey;
        byId("drawerEmbedPreview").textContent = buildTrackingSnippet(apiKey);
    }

    function handleSaveClient(e) {
        e.preventDefault();
        var clientId = byId("drawerClientId").value;
        var isEdit = Boolean(clientId);

        var payload = {
            clientName: byId("drawerClientName").value.trim(),
            pageType: byId("drawerPageType") ? byId("drawerPageType").value : "LEAD_GEN",
            domainUrl: byId("drawerDomainUrl").value.trim(),
            allowedOrigin: byId("drawerAllowedOrigin").value.trim(),
            status: byId("drawerStatus").value,
            carePlan: byId("drawerCarePlan").value,
            planExpiresAt: byId("drawerPlanExpiresAt").value || null,
            clientFullName: byId("drawerClientFullName").value.trim(),
            clientUsername: byId("drawerClientUsername").value.trim(),
            clientEmail: byId("drawerClientEmail") ? byId("drawerClientEmail").value.trim() : "",
            clientPassword: byId("drawerClientPassword").value,
            telegramBotToken: byId("drawerTelegramToken").value.trim(),
            telegramChatId: byId("drawerTelegramChatId").value.trim(),
            zaloAppId: byId("drawerZaloAppId").value.trim(),
            zaloSecretKey: byId("drawerZaloSecretKey").value.trim(),
            zaloRecipientId: byId("drawerZaloRecipientId").value.trim(),
            zaloWebhookUrl: byId("drawerZaloWebhookUrl").value.trim(),
            zaloAccessToken: byId("drawerZaloAccessToken").value.trim(),
            zaloRefreshToken: byId("drawerZaloRefreshToken").value.trim()
        };

        var url = isEdit ? (API_BASE + "/pages/" + clientId) : (API_BASE + "/pages");
        var method = isEdit ? "PUT" : "POST";

        apiFetch(url, {
            method: method,
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        }).then(function (data) {
            closeClientDrawer();
            var pageObj = data.page || data.client || {};
            var msg = isEdit ? "Đã cập nhật Landing Page" : "Đã tạo Landing Page mới";
            if (pageObj.clientAccount && pageObj.clientAccount.username) {
                msg += " & gán tài khoản " + pageObj.clientAccount.username;
            }
            showToast(msg, false);
            return loadClients(true).then(function () {
                if (state.activeTab === "overview") loadOverview();
            });
        }).catch(function (err) {
            showToast(err.message, true);
        });
    }

    function handleRegenerateKey() {
        var clientId = byId("drawerClientId").value;
        if (!clientId) return;
        if (!window.confirm("Tạo lại API Key sẽ làm khóa cũ ngừng hoạt động ngay. Bạn có chắc chắn muốn đổi?")) {
            return;
        }
        apiFetch(API_BASE + "/pages/" + clientId + "/regenerate-key", {
            method: "POST"
        }).then(function (data) {
            updateDrawerKeyPreview(data.apiKey);
            showToast("Đã cấp phát API Key mới", false);
            loadClients(true);
        }).catch(function (err) {
            showToast(err.message, true);
        });
    }

    function generateStrongPassword(length) {
        var upper = "ABCDEFGHJKLMNPQRSTUVWXYZ";
        var lower = "abcdefghjkmnpqrstuvwxyz";
        var digits = "23456789";
        var symbols = "@#$%&*!";
        var all = upper + lower + digits + symbols;
        var chars = [
            upper.charAt(Math.floor(Math.random() * upper.length)),
            lower.charAt(Math.floor(Math.random() * lower.length)),
            digits.charAt(Math.floor(Math.random() * digits.length)),
            symbols.charAt(Math.floor(Math.random() * symbols.length))
        ];
        for (var i = chars.length; i < length; i++) {
            chars.push(all.charAt(Math.floor(Math.random() * all.length)));
        }
        for (var j = chars.length - 1; j > 0; j--) {
            var k = Math.floor(Math.random() * (j + 1));
            var tmp = chars[j];
            chars[j] = chars[k];
            chars[k] = tmp;
        }
        return chars.join("");
    }

    function buildTrackingSnippet(apiKey) {
        var scriptUrl = window.location.origin + CTX + "/assets/js/ls-tracker.js";
        return '<script src="' + scriptUrl + '" data-api-key="' + apiKey + '" defer><\/script>';
    }

    function copyTextValue(text, successMsg) {
        if (navigator.clipboard && navigator.clipboard.writeText) {
            navigator.clipboard.writeText(text).then(function () {
                showToast(successMsg || "Đã sao chép vào clipboard", false);
            }).catch(function () {
                fallbackCopyText(text, successMsg);
            });
        } else {
            fallbackCopyText(text, successMsg);
        }
    }

    function copyTrackingSnippet(apiKey) {
        copyTextValue(buildTrackingSnippet(apiKey), "Đã sao chép mã tracking vào clipboard");
    }

    function fallbackCopyText(text, successMsg) {
        var area = document.createElement("textarea");
        area.value = text;
        area.style.position = "fixed";
        area.style.left = "-9999px";
        document.body.appendChild(area);
        area.select();
        try {
            document.execCommand("copy");
            showToast(successMsg || "Đã sao chép", false);
        } catch (e) {
            showToast("Không thể tự động copy, vui lòng sao chép thủ công", true);
        }
        document.body.removeChild(area);
    }

    function bindMediaEvents() {
        var toggleGuide = byId("toggleMediaKeyGuideBtn");
        if (toggleGuide) {
            toggleGuide.addEventListener("click", function () {
                byId("mediaKeyGuideBox").classList.toggle("hidden");
            });
        }

        document.querySelectorAll(".media-view-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                var mode = btn.getAttribute("data-media-view");
                state.media.viewMode = mode;
                state.media.page = 1;
                document.querySelectorAll(".media-view-btn").forEach(function (b) {
                    var active = b.getAttribute("data-media-view") === mode;
                    b.classList.toggle("bg-white", active);
                    b.classList.toggle("text-[#0C66E4]", active);
                    b.classList.toggle("text-[#44546F]", !active);
                });
                if (mode === "bookmarks") loadMediaBookmarks();
                else loadMediaSearch(1);
            });
        });

        var form = byId("mediaSearchForm");
        if (form) {
            form.addEventListener("submit", function (e) {
                e.preventDefault();
                state.media.query = byId("mediaSearchInput").value.trim();
                state.media.provider = byId("mediaProviderSelect").value;
                state.media.orientation = byId("mediaOrientationSelect").value;
                state.media.page = 1;
                if (state.media.viewMode === "bookmarks") loadMediaBookmarks();
                else loadMediaSearch(1);
            });
        }

        if (byId("mediaProviderSelect")) {
            byId("mediaProviderSelect").addEventListener("change", function () {
                state.media.provider = this.value;
                if (state.media.viewMode === "stock") loadMediaSearch(1);
            });
        }
        if (byId("mediaOrientationSelect")) {
            byId("mediaOrientationSelect").addEventListener("change", function () {
                state.media.orientation = this.value;
                if (state.media.viewMode === "stock") loadMediaSearch(1);
            });
        }
        if (byId("mediaPrevPageBtn")) {
            byId("mediaPrevPageBtn").addEventListener("click", function () {
                if (state.media.page > 1) loadMediaSearch(state.media.page - 1);
            });
        }
        if (byId("mediaNextPageBtn")) {
            byId("mediaNextPageBtn").addEventListener("click", function () {
                loadMediaSearch(state.media.page + 1);
            });
        }
    }

    function ensureMediaTabReady() {
        if (state.media.initialized) return;
        state.media.initialized = true;
        loadMediaProviders().then(function () {
            loadMediaBookmarksCount();
            loadMediaSearch(1);
        });
    }

    function loadMediaProviders() {
        return apiFetch(API_BASE + "/media/providers")
            .then(function (data) {
                state.media.providers = data.providers || [];
                state.media.categories = data.categories || [];
                renderMediaProviderChips();
                renderMediaCategories();
            })
            .catch(function (err) {
                showToast(err.message, true);
            });
    }

    function loadMediaBookmarksCount() {
        apiFetch(API_BASE + "/media/bookmarks")
            .then(function (data) {
                var items = data.items || [];
                if (byId("mediaBookmarkCountBadge")) byId("mediaBookmarkCountBadge").textContent = String(items.length);
                state.media.bookmarkedUrls = items.map(function (i) { return i.url; });
            })
            .catch(function () {});
    }

    function renderMediaProviderChips() {
        var container = byId("mediaProviderChips");
        var select = byId("mediaProviderSelect");
        if (!container) return;

        container.innerHTML = state.media.providers
            .filter(function (p) { return p.id !== "auto"; })
            .map(function (p) {
                var badgeClass = p.configured
                    ? "bg-[#EBF5EE] text-[#107E3E] border-[#C5E2CE]"
                    : "bg-[#F1F2F4] text-[#5E6C84] border-[#DFE1E6]";
                var statusLabel = p.configured ? "Sẵn sàng" : "Chưa gắn key";
                return (
                    '<span title="' + escapeAttr(p.note) + '" class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded border text-[11px] font-medium ' + badgeClass + '">' +
                    '  <span>' + escapeHtml(p.label) + '</span>' +
                    '  <span class="opacity-75">• ' + statusLabel + '</span>' +
                    '</span>'
                );
            }).join("");

        if (select) {
            var current = state.media.provider || "auto";
            select.innerHTML = state.media.providers.map(function (p) {
                var disabledAttr = (!p.configured && p.requiresKey) ? " disabled" : "";
                var suffix = (!p.configured && p.requiresKey) ? " (Chưa gắn key)" : "";
                return '<option value="' + escapeAttr(p.id) + '"' + disabledAttr + '>' + escapeHtml(p.label + suffix) + '</option>';
            }).join("");
            select.value = current;
        }
    }

    function renderMediaCategories() {
        var container = byId("mediaCategoryPills");
        if (!container) return;

        container.innerHTML = state.media.categories.map(function (cat) {
            var active = state.media.category === cat.id;
            var cls = active
                ? "bg-[#0C66E4] text-white border-[#0C66E4]"
                : "bg-white text-[#44546F] border-[#DFE1E6] hover:bg-[#F5F6F7]";
            return '<button type="button" data-cat-id="' + escapeAttr(cat.id) + '" class="media-cat-pill h-7 px-3 rounded-full border text-[12px] font-medium transition-colors ' + cls + '">' + escapeHtml(cat.label) + '</button>';
        }).join("");

        container.querySelectorAll(".media-cat-pill").forEach(function (pill) {
            pill.addEventListener("click", function () {
                state.media.category = pill.getAttribute("data-cat-id") || "all";
                state.media.page = 1;
                renderMediaCategories();
                if (state.media.viewMode === "bookmarks") loadMediaBookmarks();
                else loadMediaSearch(1);
            });
        });
    }

    function loadMediaSearch(page) {
        state.media.page = page || 1;
        var grid = byId("mediaResultsGrid");
        if (!grid) return;
        grid.innerHTML = '<div class="col-span-full bg-white border border-[#DFE1E6] rounded-lg p-8 text-center text-[13px] text-[#5E6C84]">Đang tải danh sách ảnh...</div>';

        var params = new URLSearchParams();
        params.set("provider", state.media.provider || "auto");
        if (state.media.query) params.set("q", state.media.query);
        if (state.media.category) params.set("category", state.media.category);
        if (state.media.orientation) params.set("orientation", state.media.orientation);
        params.set("page", String(state.media.page));
        params.set("perPage", String(state.media.perPage));

        return apiFetch(API_BASE + "/media/search?" + params.toString())
            .then(function (data) {
                state.media.items = data.items || [];
                state.media.total = Number(data.total || state.media.items.length);
                state.media.bookmarkedUrls = data.bookmarkedUrls || [];
                byId("mediaResultSummary").textContent = "Nguồn: " + (data.providerLabel || data.provider) + " — " + formatNumber(state.media.total) + " kết quả";
                renderMediaGrid(false);
                updateMediaPagination();
            })
            .catch(function (err) {
                grid.innerHTML = '<div class="col-span-full bg-white border border-[#F5C2C7] rounded-lg p-6 text-center text-[13px] text-[#B00020]">' + escapeHtml(err.message) + '</div>';
                byId("mediaPaginationBar").classList.add("hidden");
            });
    }

    function loadMediaBookmarks() {
        var grid = byId("mediaResultsGrid");
        if (!grid) return;
        grid.innerHTML = '<div class="col-span-full bg-white border border-[#DFE1E6] rounded-lg p-8 text-center text-[13px] text-[#5E6C84]">Đang tải ảnh đã lưu...</div>';

        var params = new URLSearchParams();
        if (state.media.category && state.media.category !== "all") params.set("category", state.media.category);
        if (state.media.query) params.set("q", state.media.query);

        return apiFetch(API_BASE + "/media/bookmarks?" + params.toString())
            .then(function (data) {
                state.media.items = data.items || [];
                state.media.total = state.media.items.length;
                if (state.media.category === "all" && !state.media.query) {
                    byId("mediaBookmarkCountBadge").textContent = String(state.media.items.length);
                }
                byId("mediaResultSummary").textContent = "Thư viện ảnh đã lưu của dự án — " + formatNumber(state.media.items.length) + " ảnh";
                byId("mediaPageIndicator").textContent = "Đã lưu";
                byId("mediaPaginationBar").classList.add("hidden");
                renderMediaGrid(true);
            })
            .catch(function (err) {
                showToast(err.message, true);
            });
    }

    function renderMediaGrid(isBookmarkView) {
        var grid = byId("mediaResultsGrid");
        var items = state.media.items || [];
        var savedUrls = new Set(state.media.bookmarkedUrls || []);

        if (items.length === 0) {
            grid.innerHTML = '<div class="col-span-full bg-white border border-[#DFE1E6] rounded-lg p-8 text-center text-[13px] text-[#5E6C84]">Không tìm thấy ảnh phù hợp.</div>';
            return;
        }

        grid.innerHTML = items.map(function (item, idx) {
            var isSaved = isBookmarkView || savedUrls.has(item.url);
            var dims = (item.width && item.height) ? (item.width + "×" + item.height) : (item.orientation || "");
            var actionBtn = isBookmarkView
                ? '<button type="button" data-delete-idx="' + idx + '" class="media-delete-btn h-8 px-2.5 rounded border border-[#F5C2C7] bg-[#FDECEE] hover:bg-[#FAD6DB] text-[12px] font-medium text-[#B00020]">Xóa</button>'
                : '<button type="button" data-save-idx="' + idx + '" class="media-save-btn h-8 px-2.5 rounded border text-[12px] font-medium ' +
                  (isSaved ? 'border-[#C5E2CE] bg-[#EBF5EE] text-[#107E3E]' : 'border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[#172B4D]') + '">' +
                  (isSaved ? "Đã lưu" : "Lưu") + '</button>';

            return (
                '<article class="bg-white border border-[#DFE1E6] rounded-lg overflow-hidden flex flex-col">' +
                '  <a href="' + escapeAttr(item.url) + '" target="_blank" rel="noopener noreferrer" class="block aspect-[16/10] bg-[#F5F6F7] overflow-hidden border-b border-[#EBECF0]">' +
                '    <img src="' + escapeAttr(item.thumbUrl || item.url) + '" alt="' + escapeAttr(item.title) + '" loading="lazy" class="w-full h-full object-cover">' +
                '  </a>' +
                '  <div class="p-3.5 flex-1 flex flex-col justify-between gap-3">' +
                '    <div class="space-y-1.5">' +
                '      <div class="flex items-center justify-between gap-2 text-[11px]">' +
                '        <span class="inline-flex items-center px-2 py-0.5 rounded bg-[#EBF3FF] text-[#0C66E4] font-medium uppercase">' + escapeHtml(item.source || "curated") + '</span>' +
                '        <span class="text-[#5E6C84] tabular-nums">' + escapeHtml(dims) + '</span>' +
                '      </div>' +
                '      <h3 class="text-[13px] font-medium text-[#172B4D] line-clamp-2">' + escapeHtml(item.title) + '</h3>' +
                '      <div class="text-[11px] text-[#5E6C84] truncate">Tác giả: ' + escapeHtml(item.author || "Royalty-Free") + ' • ' + escapeHtml(item.license || "Miễn phí") + '</div>' +
                '    </div>' +
                '    <div class="flex items-center gap-1.5 pt-2 border-t border-[#EBECF0]">' +
                '      <button type="button" data-copy-url-idx="' + idx + '" class="media-copy-url-btn flex-1 h-8 px-2 rounded border border-[#0C66E4]/30 bg-[#EBF3FF] hover:bg-[#DCEBFF] text-[12px] font-medium text-[#0C66E4]">Copy Link</button>' +
                '      <button type="button" data-copy-html-idx="' + idx + '" class="media-copy-html-btn h-8 px-2.5 rounded border border-[#DFE1E6] bg-white hover:bg-[#F5F6F7] text-[12px] font-medium text-[#172B4D]">Copy &lt;img&gt;</button>' +
                '      ' + actionBtn +
                '    </div>' +
                '  </div>' +
                '</article>'
            );
        }).join("");

        grid.querySelectorAll(".media-copy-url-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                var item = state.media.items[Number(btn.getAttribute("data-copy-url-idx"))];
                if (item && item.url) copyTextValue(item.url, "Đã sao chép đường dẫn ảnh");
            });
        });
        grid.querySelectorAll(".media-copy-html-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                var item = state.media.items[Number(btn.getAttribute("data-copy-html-idx"))];
                if (item && item.htmlSnippet) copyTextValue(item.htmlSnippet, "Đã sao chép thẻ <img>");
            });
        });
        grid.querySelectorAll(".media-save-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                var item = state.media.items[Number(btn.getAttribute("data-save-idx"))];
                if (item) saveMediaBookmark(item, btn);
            });
        });
        grid.querySelectorAll(".media-delete-btn").forEach(function (btn) {
            btn.addEventListener("click", function () {
                var item = state.media.items[Number(btn.getAttribute("data-delete-idx"))];
                if (item && item.bookmarkId) deleteMediaBookmark(item.bookmarkId);
            });
        });
    }

    function updateMediaPagination() {
        var totalPages = Math.max(1, Math.ceil((state.media.total || 0) / state.media.perPage));
        byId("mediaPageIndicator").textContent = "Trang " + state.media.page + " / " + totalPages;
        byId("mediaPageStatus").textContent = "Trang " + state.media.page + " / " + totalPages;
        byId("mediaPrevPageBtn").disabled = state.media.page <= 1;
        byId("mediaNextPageBtn").disabled = state.media.page >= totalPages || state.media.items.length < state.media.perPage;
        byId("mediaPaginationBar").classList.toggle("hidden", totalPages <= 1 && state.media.page === 1);
    }

    function saveMediaBookmark(item, btnEl) {
        apiFetch(API_BASE + "/media/bookmarks", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                title: item.title,
                category: item.category || state.media.category || "general",
                url: item.url,
                thumbUrl: item.thumbUrl,
                source: item.source,
                license: item.license,
                author: item.author,
                orientation: item.orientation
            })
        }).then(function () {
            if (state.media.bookmarkedUrls.indexOf(item.url) === -1) state.media.bookmarkedUrls.push(item.url);
            if (btnEl) {
                btnEl.textContent = "Đã lưu";
                btnEl.className = "media-save-btn h-8 px-2.5 rounded border text-[12px] font-medium border-[#C5E2CE] bg-[#EBF5EE] text-[#107E3E]";
            }
            loadMediaBookmarksCount();
            showToast("Đã lưu ảnh vào thư viện dự án", false);
        }).catch(function (err) {
            showToast(err.message, true);
        });
    }

    function deleteMediaBookmark(bookmarkId) {
        apiFetch(API_BASE + "/media/bookmarks/" + bookmarkId, { method: "DELETE" })
            .then(function () {
                showToast("Đã xóa ảnh khỏi thư viện", false);
                loadMediaBookmarks();
            })
            .catch(function (err) {
                showToast(err.message, true);
            });
    }

    function triggerExport(type, format) {
        syncFiltersFromInputs(true);
        syncTrafficFiltersFromInputs();
        syncLeadFiltersFromInputs();

        var params = (type === "traffic")
            ? buildTrafficQueryParams(false)
            : (type === "overview" ? buildCommonQueryParams() : buildLeadQueryParams(false));
        params.set("type", type);
        params.set("format", format);

        window.location.href = API_BASE + "/export?" + params.toString();
    }

    function renderStatusBadge(status) {
        var isPaused = String(status || "").toUpperCase() === "PAUSED";
        if (isPaused) {
            return '<span class="inline-flex items-center px-2 py-0.5 rounded text-[11px] font-medium bg-[#F1F2F4] text-[#5E6C84] border border-[#DFE1E6]">PAUSED</span>';
        }
        return '<span class="inline-flex items-center px-2 py-0.5 rounded text-[11px] font-medium bg-[#EBF5EE] text-[#107E3E] border border-[#C5E2CE]">ACTIVE</span>';
    }

    function leadStatusClasses(status) {
        switch (String(status || "NEW").toUpperCase()) {
            case "QUALIFIED":
            case "CONVERTED":
                return "border-[#C5E2CE] bg-[#EBF5EE] text-[#107E3E]";
            case "CONTACTED":
                return "border-[#F2DFB3] bg-[#FFF8E6] text-[#9A6700]";
            case "CANCELLED":
                return "border-[#DFE1E6] bg-[#F5F6F7] text-[#5E6C84]";
            case "SPAM":
                return "border-[#F5C2C7] bg-[#FDECEE] text-[#B00020]";
            default:
                return "border-[#BFD7F7] bg-[#EBF3FF] text-[#0C66E4]";
        }
    }

    var toastTimer = null;
    function showToast(message, isError) {
        var el = byId("toastBanner");
        if (!el) return;
        el.textContent = message;
        el.className = "fixed bottom-5 right-5 z-[60] max-w-sm px-4 py-2.5 rounded-lg border text-[13px] shadow-lg " +
            (isError ? "border-[#F5C2C7] bg-[#B00020] text-white" : "border-[#172B4D] bg-[#172B4D] text-white");
        el.classList.remove("hidden");
        clearTimeout(toastTimer);
        toastTimer = setTimeout(function () {
            el.classList.add("hidden");
        }, 3400);
    }

    function byId(id) {
        return document.getElementById(id);
    }

    function formatIsoDate(date) {
        var y = date.getFullYear();
        var m = String(date.getMonth() + 1).padStart(2, "0");
        var d = String(date.getDate()).padStart(2, "0");
        return y + "-" + m + "-" + d;
    }

    function formatShortDate(iso) {
        if (!iso || iso.length < 10) return iso || "";
        return iso.substring(8, 10) + "/" + iso.substring(5, 7);
    }

    function formatShortDateYear(iso) {
        if (!iso || iso.length < 10) return iso || "";
        return iso.substring(8, 10) + "/" + iso.substring(5, 7) + "/" + iso.substring(0, 4);
    }

    function formatNumber(n) {
        return Number(n || 0).toLocaleString("en-US");
    }

    function formatVnd(n) {
        return Math.round(Number(n || 0)).toLocaleString("vi-VN") + "đ";
    }

    function formatDuration(sec) {
        var s = Math.max(0, Math.round(Number(sec || 0)));
        if (s < 60) return s + "s";
        var m = Math.floor(s / 60);
        var rem = s % 60;
        return m + "p " + (rem < 10 ? "0" : "") + rem + "s";
    }

    function formatPercent(n) {
        return Number(n || 0).toFixed(2) + "%";
    }

    function selectedIf(current, target) {
        return String(current || "").toUpperCase() === target ? " selected" : "";
    }

    function normalizeHref(url) {
        if (!url) return "#";
        return /^https?:\/\//i.test(url) ? url : "https://" + url;
    }

    function escapeHtml(str) {
        return String(str == null ? "" : str)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    }

    function escapeAttr(str) {
        return escapeHtml(str);
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", init);
    } else {
        init();
    }
})();
