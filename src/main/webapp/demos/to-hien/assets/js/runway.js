(function (global) {
    "use strict";

    var app = (global.ToHienApp = global.ToHienApp || {});

    var STUDIO_CONFIG = {
        CLIENT_SLUG: "tohien-xuan-dan-2027",
        LEADS_ENDPOINT: "",
        CLIENT_API_KEY: "",
        ZALO_OA_URL: "https://zalo.me/0968293081",
        UTM_STORAGE_KEY: "tohien_utms"
    };

    var DESIGNS = [
        {
            index: 0,
            shortNum: "01",
            sampleLabel: "MẪU 01",
            name: "01 · HẠ NẮNG",
            chipLabel: "01 Hạ Nắng",
            swatchColor: "#D6BE8A",
            auraTint: "rgba(214, 190, 138, 0.16)",
            image: "assets/images/hanang.jpg",
            alt: "Áo dài Tơ Hiên mẫu 01 Hạ Nắng lụa tơ tằm vàng rơm nhạt",
            material: "Lụa tơ tằm Bảo Lộc 2 lớp · Vàng rơm nhạt",
            fitDesc: "Dáng suông nhẹ che bụng, cổ thuyền nhỏ",
            pricePreorder: "1.910.000đ",
            priceOriginal: "2.250.000đ"
        },
        {
            index: 1,
            shortNum: "02",
            sampleLabel: "MẪU 02",
            name: "02 · SON TRẦM",
            chipLabel: "02 Son Trầm",
            swatchColor: "#8C2D2B",
            auraTint: "rgba(140, 45, 43, 0.11)",
            image: "assets/images/sontram.jpg",
            alt: "Áo dài Tơ Hiên mẫu 02 Son Trầm gấm tơ dệt hoa chìm đỏ son",
            material: "Gấm tơ dệt hoa chìm · Đỏ son trầm",
            fitDesc: "Tay lỡ gọn cổ tay, khuy bọc vải làm tay",
            pricePreorder: "2.420.000đ",
            priceOriginal: "2.850.000đ"
        },
        {
            index: 2,
            shortNum: "03",
            sampleLabel: "MẪU 03",
            name: "03 · SƯƠNG MAI",
            chipLabel: "03 Sương Mai",
            swatchColor: "#DCD7CC",
            auraTint: "rgba(200, 195, 184, 0.18)",
            image: "assets/images/suongmai.jpg",
            alt: "Áo dài Tơ Hiên mẫu 03 Sương Mai tơ sống trắng ngà",
            material: "Tơ sống dệt mộc · Trắng ngà ánh ngọc",
            fitDesc: "Tà kép bay nhẹ, cổ tròn 2cm thoáng nhẹ",
            pricePreorder: "1.785.000đ",
            priceOriginal: "2.100.000đ"
        },
        {
            index: 3,
            shortNum: "04",
            sampleLabel: "MẪU 04",
            name: "04 · TRÀ ĐÊM",
            chipLabel: "04 Trà Đêm",
            swatchColor: "#3A4939",
            auraTint: "rgba(58, 73, 57, 0.12)",
            image: "assets/images/tradem.jpg",
            alt: "Áo dài Tơ Hiên mẫu 04 Trà Đêm lụa nhung tơ xanh rêu trầm",
            material: "Lụa nhung tơ mỏng bắt sáng dịu · Xanh rêu trầm",
            fitDesc: "Phom chiết eo vừa, mặc gọn dáng tiệc tối",
            pricePreorder: "2.720.000đ",
            priceOriginal: "3.200.000đ"
        }
    ];

    var SLOT_STYLES = [
        { xPercent: -50, yPercent: -50, scale: 1, opacity: 1, blur: 0, zIndex: 30 },
        { xPercent: -86, yPercent: -48, scale: 0.76, opacity: 0.92, blur: 1.5, zIndex: 20 },
        { xPercent: -114, yPercent: -46, scale: 0.58, opacity: 0.72, blur: 5, zIndex: 10 },
        { xPercent: -136, yPercent: -44, scale: 0.44, opacity: 0.45, blur: 10, zIndex: 5 }
    ];

    var activeIndex = 0;
    var reservedCount = 0;
    var activeDrawer = null;

    function isDesktop() {
        return global.matchMedia("(min-width: 1024px)").matches;
    }

    function captureUtms() {
        var stored = {};
        try {
            var raw = global.sessionStorage.getItem(STUDIO_CONFIG.UTM_STORAGE_KEY);
            if (raw) {
                stored = JSON.parse(raw) || {};
            }
        } catch (e) {
            stored = {};
        }

        try {
            var params = new URLSearchParams(global.location.search || "");
            var keys = ["utm_source", "utm_medium", "utm_campaign", "utm_content", "utm_term"];
            var changed = false;
            keys.forEach(function (k) {
                var v = (params.get(k) || "").trim();
                if (v) {
                    stored[k] = v;
                    changed = true;
                }
            });
            if (changed) {
                global.sessionStorage.setItem(STUDIO_CONFIG.UTM_STORAGE_KEY, JSON.stringify(stored));
            }
        } catch (e) {
            // Bỏ qua nếu môi trường chặn storage
        }
        return stored;
    }

    function computeFitRecommendation(shape, height, weight, occasion) {
        var size = "Size M";
        if (weight <= 47 && height <= 160) {
            size = "Size S";
        } else if (weight <= 54 && height <= 165) {
            size = "Size M";
        } else if (weight <= 61 && height <= 169) {
            size = "Size L";
        } else if (weight <= 68) {
            size = "Size XL";
        } else {
            size = "May đo riêng miễn phí";
        }

        if ((height >= 170 && weight <= 50) || (height <= 152 && weight >= 58)) {
            size = "May đo riêng miễn phí";
        }

        var design = DESIGNS[1];
        var reason = "Gấm Son Trầm đứng phom vừa vặn, hợp với dáng người thanh mảnh.";

        if (occasion === "tiec-toi") {
            design = DESIGNS[3];
            reason = "Nhung lụa Trà Đêm bắt sáng dịu dưới đèn vàng, chiết eo vừa phải hợp mặc đi tiệc tất niên.";
        } else if (shape === "day-bung") {
            design = height < 158 ? DESIGNS[2] : DESIGNS[3];
            reason =
                design.index === 2
                    ? "Tơ sống Sương Mai có tà kép buông thẳng giúp người trông cao hơn và che gọn phần eo."
                    : "Lụa nhung Trà Đêm rủ mềm và màu trầm nên mặc rất gọn bụng mà không bị bó.";
        } else if (shape === "vai-nho") {
            design = DESIGNS[0];
            reason = "Cổ thuyền nhỏ trên nền lụa Bảo Lộc Hạ Nắng mở nhẹ phần vai và hợp da dưới nắng.";
        } else if (occasion === "lookbook") {
            design = DESIGNS[2];
            reason = "Sắc trắng ngà Sương Mai lên ảnh nắng sáng giữ màu trong và tự nhiên.";
        } else {
            design = height >= 164 ? DESIGNS[1] : DESIGNS[0];
            reason =
                design.index === 1
                    ? "Gấm tơ Son Trầm dệt hoa chìm đứng dáng, hợp không khí chúc Tết mùng Một."
                    : "Lụa vàng nắng Hạ Nắng nhẹ và thoáng khi đi lại chúc Tết cả ngày.";
        }

        var bust = Math.round(74 + (weight - 40) * 0.65);
        var waist = Math.round(58 + (weight - 40) * 0.72 + (shape === "day-bung" ? 3 : 0));
        var lengthCm = Math.round(height * 0.74);

        return {
            size: size,
            design: design,
            reason: reason,
            bust: bust,
            waist: waist,
            lengthCm: lengthCm
        };
    }

    function openDrawer(drawerId) {
        var backdrop = document.getElementById("drawer-backdrop");
        var target = document.getElementById(drawerId);
        if (!target) {
            return;
        }

        closeAllDrawers(true);
        activeDrawer = target;

        if (backdrop) {
            backdrop.classList.add("is-open");
            backdrop.setAttribute("aria-hidden", "false");
        }
        target.classList.add("is-open");
        target.setAttribute("aria-hidden", "false");

        if (app.lenis && typeof app.lenis.stop === "function") {
            app.lenis.stop();
        }
        document.body.style.overflow = "hidden";
    }

    function closeAllDrawers(skipScrollRestore) {
        var backdrop = document.getElementById("drawer-backdrop");
        document.querySelectorAll(".slide-drawer").forEach(function (drawer) {
            drawer.classList.remove("is-open");
            drawer.setAttribute("aria-hidden", "true");
        });
        if (backdrop) {
            backdrop.classList.remove("is-open");
            backdrop.setAttribute("aria-hidden", "true");
        }
        activeDrawer = null;

        if (!skipScrollRestore) {
            if (app.lenis && typeof app.lenis.start === "function") {
                app.lenis.start();
            }
            document.body.style.overflow = "";
        }
    }

    function syncRunwayCopy(design, instant) {
        var sampleTitleEl = document.getElementById("runway-sample-title");
        var sampleRatioEl = document.getElementById("runway-sample-ratio");
        var rightContent = document.getElementById("shop-look-content");
        var thumbEl = document.getElementById("shop-look-thumb");
        var nameEl = document.getElementById("shop-look-name");
        var swatchEl = document.getElementById("shop-look-swatch");
        var descEl = document.getElementById("shop-look-desc");
        var pricePreEl = document.getElementById("shop-look-price");
        var priceOrigEl = document.getElementById("shop-look-original");
        var ticks = document.querySelectorAll("[data-runway-tick]");

        document.documentElement.style.setProperty("--aura-tint", design.auraTint);

        if (sampleRatioEl) {
            sampleRatioEl.textContent = design.shortNum + " / 04";
        }
        ticks.forEach(function (tick) {
            var idx = parseInt(tick.getAttribute("data-runway-tick"), 10);
            tick.classList.toggle("is-active", idx === design.index);
            tick.setAttribute("aria-selected", idx === design.index ? "true" : "false");
        });

        var hasGsap = typeof global.gsap !== "undefined";
        var reduced = global.matchMedia("(prefers-reduced-motion: reduce)").matches;

        if (sampleTitleEl) {
            if (hasGsap && !reduced && !instant) {
                global.gsap.fromTo(
                    sampleTitleEl,
                    { yPercent: 45, opacity: 0 },
                    { yPercent: 0, opacity: 1, duration: 0.44, ease: "expo.out", clearProps: "transform" }
                );
            }
            sampleTitleEl.textContent = design.sampleLabel;
        }

        function applyRightColumnData() {
            if (thumbEl) {
                thumbEl.src = design.image;
                thumbEl.alt = design.alt;
            }
            if (nameEl) {
                nameEl.textContent = design.name;
            }
            if (swatchEl) {
                swatchEl.style.backgroundColor = design.swatchColor;
            }
            if (descEl) {
                descEl.textContent = design.material + " · " + design.fitDesc;
            }
            if (pricePreEl) {
                pricePreEl.textContent = design.pricePreorder;
            }
            if (priceOrigEl) {
                priceOrigEl.textContent = design.priceOriginal;
            }
        }

        if (rightContent && hasGsap && !reduced && !instant) {
            global.gsap.to(rightContent, {
                opacity: 0,
                y: 8,
                duration: 0.18,
                ease: "power2.in",
                onComplete: function () {
                    applyRightColumnData();
                    global.gsap.fromTo(
                        rightContent,
                        { opacity: 0, y: 8 },
                        { opacity: 1, y: 0, duration: 0.36, ease: "expo.out", clearProps: "transform" }
                    );
                }
            });
        } else {
            applyRightColumnData();
        }
    }

    function positionSlidesDesktop(instant) {
        var slides = document.querySelectorAll(".runway-slide");
        var hasGsap = typeof global.gsap !== "undefined";
        var reduced = global.matchMedia("(prefers-reduced-motion: reduce)").matches;
        var total = DESIGNS.length;

        slides.forEach(function (slide) {
            var idx = parseInt(slide.getAttribute("data-slide-index"), 10);
            var slot = (idx - activeIndex + total) % total;
            slide.setAttribute("data-slot", String(slot));
            var cfg = SLOT_STYLES[slot];

            if (!hasGsap) {
                slide.style.zIndex = String(cfg.zIndex);
                slide.style.opacity = String(cfg.opacity);
                slide.style.transform =
                    "translate(" + cfg.xPercent + "%, " + cfg.yPercent + "%) scale(" + cfg.scale + ")";
                slide.style.filter = "blur(" + cfg.blur + "px)";
                return;
            }

            var props = {
                xPercent: cfg.xPercent,
                yPercent: cfg.yPercent,
                scale: cfg.scale,
                opacity: cfg.opacity,
                filter: "blur(" + cfg.blur + "px)",
                zIndex: cfg.zIndex
            };

            if (instant || reduced) {
                global.gsap.set(slide, props);
            } else {
                global.gsap.to(slide, {
                    xPercent: props.xPercent,
                    yPercent: props.yPercent,
                    scale: props.scale,
                    opacity: props.opacity,
                    filter: props.filter,
                    zIndex: props.zIndex,
                    duration: 0.78,
                    ease: "expo.out",
                    overwrite: "auto"
                });
            }
        });
    }

    function clearSlideInlinePropsForMobile() {
        document.querySelectorAll(".runway-slide").forEach(function (slide) {
            if (typeof global.gsap !== "undefined") {
                global.gsap.set(slide, { clearProps: "all" });
            } else {
                slide.removeAttribute("style");
            }
        });
    }

    function setActiveDesign(nextIndex, options) {
        var total = DESIGNS.length;
        var targetIdx = ((nextIndex % total) + total) % total;
        var opts = options || {};

        if (targetIdx === activeIndex && !opts.force) {
            return;
        }
        activeIndex = targetIdx;

        var design = DESIGNS[activeIndex];
        syncRunwayCopy(design, Boolean(opts.instant));

        if (isDesktop()) {
            positionSlidesDesktop(Boolean(opts.instant));
        } else if (opts.scrollMobileCard) {
            var targetCard = document.querySelector('.runway-slide[data-slide-index="' + activeIndex + '"]');
            if (targetCard) {
                targetCard.scrollIntoView({ behavior: "smooth", inline: "center", block: "nearest" });
            }
        }
    }

    function syncFormChipGroup(groupAttr, hiddenId, value) {
        var hidden = document.getElementById(hiddenId);
        if (hidden) {
            hidden.value = value;
        }
        document.querySelectorAll("[" + groupAttr + "]").forEach(function (chip) {
            var match = chip.getAttribute(groupAttr) === value;
            chip.classList.toggle("is-active", match);
            chip.setAttribute("aria-pressed", match ? "true" : "false");
        });
    }

    function selectBookingChip(chipValue) {
        syncFormChipGroup("data-booking-chip", "booking-design-input", chipValue);

        var summaryImg = document.getElementById("booking-summary-img");
        var summaryName = document.getElementById("booking-summary-name");
        var summaryPrice = document.getElementById("booking-summary-price");
        var summaryOriginal = document.getElementById("booking-summary-original");

        var found = DESIGNS.find(function (d) {
            return d.chipLabel === chipValue || d.name === chipValue;
        }) || DESIGNS[activeIndex];

        if (summaryImg) {
            summaryImg.src = found.image;
            summaryImg.alt = found.alt;
        }
        if (summaryName) {
            summaryName.textContent = chipValue === "Tư vấn theo dáng người" ? "Tư vấn chọn mẫu & số đo riêng" : found.name;
        }
        if (summaryPrice) {
            summaryPrice.textContent = chipValue === "Tư vấn theo dáng người" ? "Ưu đãi -15% BST Xuân Đan" : found.pricePreorder;
        }
        if (summaryOriginal) {
            summaryOriginal.textContent = chipValue === "Tư vấn theo dáng người" ? "" : found.priceOriginal;
        }
    }

    function resolveChipLabel(designIndexOrLabel) {
        if (typeof designIndexOrLabel === "number" && DESIGNS[designIndexOrLabel]) {
            return DESIGNS[designIndexOrLabel].chipLabel;
        }
        if (typeof designIndexOrLabel === "string") {
            return designIndexOrLabel;
        }
        return DESIGNS[activeIndex].chipLabel;
    }

    function applyToInlineSectionAndScroll(designIndexOrLabel, prefillNote) {
        var chipVal = resolveChipLabel(designIndexOrLabel);
        syncFormChipGroup("data-inline-chip", "inline-design-input", chipVal);

        if (prefillNote) {
            var wrap = document.getElementById("inline-note-wrap");
            var toggle = document.getElementById("inline-note-toggle");
            var input = document.getElementById("inline-note");
            if (wrap && wrap.classList.contains("hidden")) {
                wrap.classList.remove("hidden");
                if (toggle) {
                    toggle.setAttribute("aria-expanded", "true");
                }
            }
            if (input) {
                input.value = prefillNote;
            }
        }

        var successPanel = document.getElementById("inline-success-panel");
        var formPanel = document.getElementById("inline-form-panel");
        if (successPanel && formPanel) {
            successPanel.classList.add("hidden");
            formPanel.classList.remove("hidden");
        }

        if (typeof app.scrollToTarget === "function") {
            app.scrollToTarget("#dat-lich");
        }
    }

    function openBookingWithDesign(designIndexOrLabel, prefillNote) {
        var chipVal = resolveChipLabel(designIndexOrLabel);
        selectBookingChip(chipVal);

        var successPanel = document.getElementById("booking-success-panel");
        var formPanel = document.getElementById("booking-form-panel");
        if (successPanel && formPanel) {
            successPanel.classList.add("hidden");
            formPanel.classList.remove("hidden");
        }

        if (prefillNote) {
            var noteWrap = document.getElementById("booking-note-wrap");
            var noteToggle = document.getElementById("booking-note-toggle");
            var noteInput = document.getElementById("booking-note");
            if (noteWrap && noteWrap.classList.contains("hidden")) {
                noteWrap.classList.remove("hidden");
                if (noteToggle) {
                    noteToggle.setAttribute("aria-expanded", "true");
                }
            }
            if (noteInput) {
                noteInput.value = prefillNote;
            }
        }

        openDrawer("booking-drawer");
    }

    function initRunwayStage() {
        var slides = document.querySelectorAll(".runway-slide");
        var prevBtn = document.getElementById("runway-prev-btn");
        var nextBtn = document.getElementById("runway-next-btn");
        var ticks = document.querySelectorAll("[data-runway-tick]");
        var viewport = document.querySelector(".runway-viewport");

        var dragStartX = null;
        var suppressNextClick = false;

        slides.forEach(function (slide) {
            slide.addEventListener("click", function () {
                if (suppressNextClick) {
                    suppressNextClick = false;
                    return;
                }
                if (!isDesktop()) {
                    return;
                }
                var idx = parseInt(slide.getAttribute("data-slide-index"), 10);
                if (!isNaN(idx) && idx !== activeIndex) {
                    setActiveDesign(idx);
                }
            });
        });

        if (viewport) {
            viewport.addEventListener("pointerdown", function (e) {
                if (!isDesktop()) {
                    return;
                }
                dragStartX = e.clientX;
            });

            viewport.addEventListener("pointerup", function (e) {
                if (dragStartX === null || !isDesktop()) {
                    dragStartX = null;
                    return;
                }
                var deltaX = e.clientX - dragStartX;
                dragStartX = null;
                if (Math.abs(deltaX) >= 42) {
                    suppressNextClick = true;
                    setActiveDesign(deltaX < 0 ? activeIndex + 1 : activeIndex - 1);
                }
            });

            viewport.addEventListener("pointercancel", function () {
                dragStartX = null;
            });
        }

        global.addEventListener("keydown", function (e) {
            if (activeDrawer) {
                return;
            }
            var tag = (e.target && e.target.tagName) || "";
            if (tag === "INPUT" || tag === "TEXTAREA" || tag === "SELECT") {
                return;
            }
            if (e.key === "ArrowRight") {
                setActiveDesign(activeIndex + 1, { scrollMobileCard: true });
            } else if (e.key === "ArrowLeft") {
                setActiveDesign(activeIndex - 1, { scrollMobileCard: true });
            }
        });

        if (prevBtn) {
            prevBtn.addEventListener("click", function () {
                setActiveDesign(activeIndex - 1, { scrollMobileCard: true });
            });
        }

        if (nextBtn) {
            nextBtn.addEventListener("click", function () {
                setActiveDesign(activeIndex + 1, { scrollMobileCard: true });
            });
        }

        ticks.forEach(function (tick) {
            tick.addEventListener("click", function () {
                var idx = parseInt(tick.getAttribute("data-runway-tick"), 10);
                if (!isNaN(idx)) {
                    setActiveDesign(idx, { scrollMobileCard: true });
                }
            });
        });

        if (viewport && typeof global.IntersectionObserver !== "undefined") {
            var observer = new global.IntersectionObserver(
                function (entries) {
                    if (isDesktop()) {
                        return;
                    }
                    entries.forEach(function (entry) {
                        if (entry.isIntersecting && entry.intersectionRatio >= 0.6) {
                            var idx = parseInt(entry.target.getAttribute("data-slide-index"), 10);
                            if (!isNaN(idx) && idx !== activeIndex) {
                                activeIndex = idx;
                                syncRunwayCopy(DESIGNS[activeIndex], false);
                            }
                        }
                    });
                },
                { root: viewport, threshold: 0.6 }
            );
            slides.forEach(function (s) {
                observer.observe(s);
            });
        }

        var wasDesktop = isDesktop();
        global.addEventListener(
            "resize",
            function () {
                var nowDesktop = isDesktop();
                if (nowDesktop && !wasDesktop) {
                    positionSlidesDesktop(true);
                } else if (!nowDesktop && wasDesktop) {
                    clearSlideInlinePropsForMobile();
                }
                wasDesktop = nowDesktop;
            },
            { passive: true }
        );

        setActiveDesign(0, { force: true, instant: true });
        if (!isDesktop()) {
            clearSlideInlinePropsForMobile();
        }
    }

    function wireReservationForm(cfg) {
        var form = document.getElementById(cfg.formId);
        if (!form) {
            return;
        }

        var nameInput = document.getElementById(cfg.nameId);
        var phoneInput = document.getElementById(cfg.phoneId);
        var designInput = document.getElementById(cfg.designInputId);
        var noteInput = document.getElementById(cfg.noteId);
        var noteToggle = document.getElementById(cfg.noteToggleId);
        var noteWrap = document.getElementById(cfg.noteWrapId);
        var errorEl = document.getElementById(cfg.errorId);
        var submitBtn = document.getElementById(cfg.submitId);
        var formPanel = document.getElementById(cfg.formPanelId);
        var successPanel = document.getElementById(cfg.successPanelId);
        var successCode = document.getElementById(cfg.successCodeId);
        var successInfo = document.getElementById(cfg.successInfoId);
        var zaloLink = document.getElementById(cfg.zaloId);
        var newBtn = document.getElementById(cfg.newBtnId);
        var headerCount = document.getElementById("header-reserve-count");

        document.querySelectorAll("[" + cfg.chipAttr + "]").forEach(function (chip) {
            chip.addEventListener("click", function () {
                var val = chip.getAttribute(cfg.chipAttr);
                if (cfg.onChipSelect) {
                    cfg.onChipSelect(val);
                } else {
                    syncFormChipGroup(cfg.chipAttr, cfg.designInputId, val);
                }
            });
        });

        if (noteToggle && noteWrap) {
            noteToggle.addEventListener("click", function () {
                var isHidden = noteWrap.classList.toggle("hidden");
                noteToggle.setAttribute("aria-expanded", isHidden ? "false" : "true");
            });
        }

        if (newBtn && formPanel && successPanel) {
            newBtn.addEventListener("click", function () {
                successPanel.classList.add("hidden");
                formPanel.classList.remove("hidden");
            });
        }

        function showError(msg) {
            if (!errorEl) {
                return;
            }
            errorEl.textContent = msg;
            errorEl.classList.remove("hidden");
        }

        form.addEventListener("submit", function (e) {
            e.preventDefault();
            if (submitBtn && submitBtn.disabled) {
                return;
            }

            var nameVal = nameInput ? nameInput.value.trim() : "";
            var phoneRaw = phoneInput ? phoneInput.value.replace(/[\s.-]/g, "").trim() : "";
            var chosenVal = designInput ? designInput.value : "01 Hạ Nắng";
            var noteVal = noteInput ? noteInput.value.trim() : "";
            var vn10Digits = /^0(3|5|7|8|9)[0-9]{8}$/;

            if (nameVal.length < 2) {
                showError("Vui lòng nhập họ và tên để Tơ Hiên giữ suất.");
                if (nameInput) {
                    nameInput.focus();
                }
                return;
            }

            if (!vn10Digits.test(phoneRaw)) {
                showError("Vui lòng nhập số điện thoại Zalo Việt Nam đủ 10 chữ số (ví dụ: 0968293081).");
                if (phoneInput) {
                    phoneInput.focus();
                }
                return;
            }

            if (errorEl) {
                errorEl.classList.add("hidden");
            }

            if (submitBtn) {
                submitBtn.disabled = true;
                submitBtn.dataset.origText = submitBtn.textContent;
                submitBtn.textContent = "Đang ghi nhận giữ suất...";
            }

            var utms = captureUtms();
            var trackerAttr = (global.LandingStudioTracker && typeof global.LandingStudioTracker.getAttribution === "function")
                ? global.LandingStudioTracker.getAttribution()
                : null;
            var combinedNote = "Mẫu giữ suất: " + chosenVal + (noteVal ? " | Ghi chú: " + noteVal : "");
            var payload = {
                fullName: nameVal,
                phone: phoneRaw,
                email: null,
                note: combinedNote,
                utm_source: utms.utm_source || (trackerAttr && trackerAttr.lastUtm && trackerAttr.lastUtm.utmSource) || null,
                utm_medium: utms.utm_medium || (trackerAttr && trackerAttr.lastUtm && trackerAttr.lastUtm.utmMedium) || null,
                utm_campaign: utms.utm_campaign || (trackerAttr && trackerAttr.lastUtm && trackerAttr.lastUtm.utmCampaign) || null,
                page_url: global.location.href,
                sessionId: trackerAttr ? trackerAttr.sessionId : null,
                visitorId: trackerAttr ? trackerAttr.visitorId : null,
                journey: trackerAttr
            };

            function restoreSubmitBtn() {
                if (submitBtn) {
                    submitBtn.disabled = false;
                    submitBtn.textContent = submitBtn.dataset.origText || "XÁC NHẬN GIỮ SUẤT (-15%)";
                }
            }

            function finalize() {
                reservedCount += 1;
                if (headerCount) {
                    headerCount.textContent = String(reservedCount);
                }
                var code = "XD27-" + phoneRaw.slice(-4);
                if (successCode) {
                    successCode.textContent = code;
                }
                if (successInfo) {
                    successInfo.textContent = nameVal + " · " + phoneRaw + " · " + chosenVal;
                }
                if (zaloLink) {
                    var msg = encodeURIComponent(
                        "Xin chào TƠ HIÊN, mình là " +
                            nameVal +
                            " (" +
                            phoneRaw +
                            "). Mã giữ suất -15%: " +
                            code +
                            " cho " +
                            chosenVal +
                            (noteVal ? ". Ghi chú: " + noteVal : "") +
                            ". Nhờ stylist gửi ảnh cận vải và tư vấn số đo ạ."
                    );
                    zaloLink.href = STUDIO_CONFIG.ZALO_OA_URL + "?text=" + msg;
                }
                restoreSubmitBtn();
                if (formPanel && successPanel) {
                    formPanel.classList.add("hidden");
                    successPanel.classList.remove("hidden");
                }
                form.reset();
                if (cfg.onChipSelect) {
                    cfg.onChipSelect(chosenVal);
                } else {
                    syncFormChipGroup(cfg.chipAttr, cfg.designInputId, chosenVal);
                }
            }

            fetch(STUDIO_CONFIG.LEADS_ENDPOINT, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json; charset=UTF-8",
                    "X-Client-Key": STUDIO_CONFIG.CLIENT_API_KEY
                },
                body: JSON.stringify(payload)
            })
                .then(function (response) {
                    return response
                        .json()
                        .catch(function () {
                            return null;
                        })
                        .then(function (data) {
                            if (response.ok && data && data.success) {
                                finalize();
                            } else {
                                restoreSubmitBtn();
                                var errMsg =
                                    data && data.message
                                        ? data.message
                                        : "Không thể gửi thông tin lúc này. Vui lòng thử lại hoặc nhắn Zalo 0968293081.";
                                showError(errMsg);
                            }
                        });
                })
                .catch(function (err) {
                    restoreSubmitBtn();
                    if (typeof console !== "undefined" && console.error) {
                        console.error("Lead gateway error:", err);
                    }
                    showError("Kết nối bị gián đoạn. Vui lòng thử lại hoặc nhắn thẳng Zalo OA 0968293081.");
                });
        });
    }

    function initDrawersInlineSandboxAndFaq() {
        var backdrop = document.getElementById("drawer-backdrop");
        if (backdrop) {
            backdrop.addEventListener("click", function () {
                closeAllDrawers(false);
            });
        }

        document.querySelectorAll("[data-close-drawer]").forEach(function (btn) {
            btn.addEventListener("click", function () {
                closeAllDrawers(false);
            });
        });

        global.addEventListener("keydown", function (e) {
            if (e.key === "Escape" && activeDrawer) {
                closeAllDrawers(false);
            }
        });

        document.querySelectorAll("[data-open-fit-drawer]").forEach(function (btn) {
            btn.addEventListener("click", function () {
                openDrawer("fit-drawer");
            });
        });

        // Quick-open Booking Drawer triggers
        var leftReserveBtn = document.getElementById("left-reserve-btn");
        if (leftReserveBtn) {
            leftReserveBtn.addEventListener("click", function () {
                openBookingWithDesign(activeIndex);
            });
        }
        var shopLookAddBtn = document.getElementById("shop-look-add-btn");
        if (shopLookAddBtn) {
            shopLookAddBtn.addEventListener("click", function () {
                openBookingWithDesign(activeIndex);
            });
        }
        var navReserveBtn = document.getElementById("nav-reserve-btn");
        if (navReserveBtn) {
            navReserveBtn.addEventListener("click", function () {
                openBookingWithDesign(activeIndex);
            });
        }

        // Lookbook & Pricing section buttons jump cleanly to inline booking section (#dat-lich)
        document.querySelectorAll("[data-select-inline-design]").forEach(function (btn) {
            btn.addEventListener("click", function () {
                var val = btn.getAttribute("data-select-inline-design");
                applyToInlineSectionAndScroll(val);
            });
        });

        // Quick Drawer Calculator (#fit-drawer)
        var drawerShapeBtns = document.querySelectorAll("[data-fit-shape]");
        var drawerHeight = document.getElementById("fit-height");
        var drawerWeight = document.getElementById("fit-weight");
        var drawerApplyBtn = document.getElementById("fit-apply-btn");
        var drawerState = { shape: "thanh-manh", shapeLabel: "Thanh mảnh", height: 160, weight: 50 };

        function renderDrawerFit() {
            var res = computeFitRecommendation(drawerState.shape, drawerState.height, drawerState.weight, "tet");
            drawerState.res = res;

            var hEl = document.getElementById("fit-height-val");
            var wEl = document.getElementById("fit-weight-val");
            var sEl = document.getElementById("fit-out-size");
            var dEl = document.getElementById("fit-out-design");
            var rEl = document.getElementById("fit-out-reason");
            var iEl = document.getElementById("fit-out-img");

            if (hEl) hEl.textContent = drawerState.height + " cm";
            if (wEl) wEl.textContent = drawerState.weight + " kg";
            if (sEl) sEl.textContent = res.size;
            if (dEl) dEl.textContent = res.design.name + " · " + res.design.pricePreorder;
            if (rEl) rEl.textContent = res.reason;
            if (iEl) {
                iEl.src = res.design.image;
                iEl.alt = res.design.alt;
            }
        }

        drawerShapeBtns.forEach(function (btn) {
            btn.addEventListener("click", function () {
                drawerShapeBtns.forEach(function (b) {
                    b.classList.remove("is-active");
                    b.setAttribute("aria-pressed", "false");
                });
                btn.classList.add("is-active");
                btn.setAttribute("aria-pressed", "true");
                drawerState.shape = btn.getAttribute("data-fit-shape") || "thanh-manh";
                drawerState.shapeLabel = btn.textContent.trim();
                renderDrawerFit();
            });
        });

        if (drawerHeight) {
            drawerHeight.addEventListener("input", function () {
                drawerState.height = parseInt(drawerHeight.value, 10) || 160;
                renderDrawerFit();
            });
        }
        if (drawerWeight) {
            drawerWeight.addEventListener("input", function () {
                drawerState.weight = parseInt(drawerWeight.value, 10) || 50;
                renderDrawerFit();
            });
        }
        if (drawerApplyBtn) {
            drawerApplyBtn.addEventListener("click", function () {
                var res = drawerState.res;
                var summary =
                    "Cao " +
                    drawerState.height +
                    "cm, Nặng " +
                    drawerState.weight +
                    "kg, Dáng: " +
                    drawerState.shapeLabel +
                    " (" +
                    res.size +
                    ")";
                setActiveDesign(res.design.index);
                openBookingWithDesign(res.design.chipLabel, summary);
            });
        }
        renderDrawerFit();

        // Inline Full Page Tailoring Workbench (#sandbox-size)
        var wbShapeBtns = document.querySelectorAll("[data-wb-shape]");
        var wbOccasionBtns = document.querySelectorAll("[data-wb-occasion]");
        var wbHeight = document.getElementById("wb-height");
        var wbWeight = document.getElementById("wb-weight");
        var wbApplyBtn = document.getElementById("wb-apply-btn");

        var wbState = {
            shape: "thanh-manh",
            shapeLabel: "Thanh mảnh",
            occasion: "tet",
            occasionLabel: "Chúc Tết gia đình",
            height: 160,
            weight: 50
        };

        function renderWorkbench() {
            var res = computeFitRecommendation(wbState.shape, wbState.height, wbState.weight, wbState.occasion);
            wbState.res = res;

            var hEl = document.getElementById("wb-height-val");
            var wEl = document.getElementById("wb-weight-val");
            var sEl = document.getElementById("wb-out-size");
            var dEl = document.getElementById("wb-out-design");
            var pEl = document.getElementById("wb-out-price");
            var rEl = document.getElementById("wb-out-reason");
            var iEl = document.getElementById("wb-out-img");
            var bustEl = document.getElementById("wb-metric-bust");
            var waistEl = document.getElementById("wb-metric-waist");
            var lenEl = document.getElementById("wb-metric-length");

            if (hEl) hEl.textContent = wbState.height + " cm";
            if (wEl) wEl.textContent = wbState.weight + " kg";
            if (sEl) sEl.textContent = res.size;
            if (dEl) dEl.textContent = res.design.name;
            if (pEl) pEl.textContent = res.design.pricePreorder;
            if (rEl) rEl.textContent = res.reason;
            if (iEl) {
                iEl.src = res.design.image;
                iEl.alt = res.design.alt;
            }
            if (bustEl) bustEl.textContent = res.bust + " cm";
            if (waistEl) waistEl.textContent = res.waist + " cm";
            if (lenEl) lenEl.textContent = res.lengthCm + " cm";
        }

        wbShapeBtns.forEach(function (btn) {
            btn.addEventListener("click", function () {
                wbShapeBtns.forEach(function (b) {
                    b.classList.remove("is-active");
                    b.setAttribute("aria-pressed", "false");
                });
                btn.classList.add("is-active");
                btn.setAttribute("aria-pressed", "true");
                wbState.shape = btn.getAttribute("data-wb-shape") || "thanh-manh";
                wbState.shapeLabel = btn.textContent.trim();
                renderWorkbench();
            });
        });

        wbOccasionBtns.forEach(function (btn) {
            btn.addEventListener("click", function () {
                wbOccasionBtns.forEach(function (b) {
                    b.classList.remove("is-active");
                    b.setAttribute("aria-pressed", "false");
                });
                btn.classList.add("is-active");
                btn.setAttribute("aria-pressed", "true");
                wbState.occasion = btn.getAttribute("data-wb-occasion") || "tet";
                wbState.occasionLabel = btn.textContent.trim();
                renderWorkbench();
            });
        });

        if (wbHeight) {
            wbHeight.addEventListener("input", function () {
                wbState.height = parseInt(wbHeight.value, 10) || 160;
                renderWorkbench();
            });
        }
        if (wbWeight) {
            wbWeight.addEventListener("input", function () {
                wbState.weight = parseInt(wbWeight.value, 10) || 50;
                renderWorkbench();
            });
        }
        if (wbApplyBtn) {
            wbApplyBtn.addEventListener("click", function () {
                var res = wbState.res;
                var summary =
                    "Cao " +
                    wbState.height +
                    "cm, Nặng " +
                    wbState.weight +
                    "kg, Dáng: " +
                    wbState.shapeLabel +
                    ", Dịp: " +
                    wbState.occasionLabel +
                    " (" +
                    res.size +
                    ")";
                setActiveDesign(res.design.index);
                applyToInlineSectionAndScroll(res.design.chipLabel, summary);
            });
        }
        renderWorkbench();

        // Wire Drawer Booking Form + Inline Page Booking Form via shared helper
        wireReservationForm({
            formId: "booking-form",
            nameId: "booking-name",
            phoneId: "booking-phone",
            designInputId: "booking-design-input",
            chipAttr: "data-booking-chip",
            onChipSelect: selectBookingChip,
            noteId: "booking-note",
            noteToggleId: "booking-note-toggle",
            noteWrapId: "booking-note-wrap",
            errorId: "booking-error",
            submitId: "booking-submit-btn",
            formPanelId: "booking-form-panel",
            successPanelId: "booking-success-panel",
            successCodeId: "booking-success-code",
            successInfoId: "booking-success-info",
            zaloId: "booking-zalo-link",
            newBtnId: "booking-new-btn"
        });

        wireReservationForm({
            formId: "inline-booking-form",
            nameId: "inline-name",
            phoneId: "inline-phone",
            designInputId: "inline-design-input",
            chipAttr: "data-inline-chip",
            noteId: "inline-note",
            noteToggleId: "inline-note-toggle",
            noteWrapId: "inline-note-wrap",
            errorId: "inline-error",
            submitId: "inline-submit-btn",
            formPanelId: "inline-form-panel",
            successPanelId: "inline-success-panel",
            successCodeId: "inline-success-code",
            successInfoId: "inline-success-info",
            zaloId: "inline-zalo-link",
            newBtnId: "inline-new-btn"
        });

        // FAQ Accordion
        document.querySelectorAll("[data-faq-trigger]").forEach(function (trigger) {
            trigger.addEventListener("click", function () {
                var item = trigger.closest(".faq-item");
                if (!item) {
                    return;
                }
                var isOpen = item.classList.toggle("is-open");
                trigger.setAttribute("aria-expanded", isOpen ? "true" : "false");
            });
        });
    }

    document.addEventListener("DOMContentLoaded", function () {
        captureUtms();
        initRunwayStage();
        initDrawersInlineSandboxAndFaq();

        if (typeof app.initMotion === "function") {
            app.initMotion();
        }

        if (document.fonts && document.fonts.ready && typeof global.ScrollTrigger !== "undefined") {
            document.fonts.ready.then(function () {
                global.ScrollTrigger.refresh();
            });
        }
    });

    global.addEventListener("load", function () {
        if (typeof global.ScrollTrigger !== "undefined") {
            global.ScrollTrigger.refresh();
        }
    });
})(window);
