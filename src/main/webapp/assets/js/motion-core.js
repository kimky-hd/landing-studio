(() => {
    "use strict";

    // Hide Floating Demo Bar automatically when rendered inside a portfolio iframe
    const demoBar = document.getElementById("floating-demo-bar");
    if (demoBar && window.self !== window.top) {
        demoBar.classList.add("hidden");
    }

    const hasGsap = typeof gsap !== "undefined" && typeof ScrollTrigger !== "undefined";
    if (hasGsap) {
        gsap.registerPlugin(ScrollTrigger);
    }

    const prefersReducedMotion =
        window.matchMedia &&
        window.matchMedia("(prefers-reduced-motion: reduce)").matches;

    const t = (key, fallback) => {
        if (window.landingStudioI18n && typeof window.landingStudioI18n.t === "function") {
            const val = window.landingStudioI18n.t(key);
            return val !== key ? val : fallback;
        }
        return fallback;
    };

    const formatVnd = (amount) => {
        const rounded = Math.round(amount);
        return rounded.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ".") + "đ";
    };

    const createScrollFallback = (behavior) => ({
        scrollTo(target) {
            const el =
                typeof target === "string"
                    ? document.querySelector(target)
                    : target;
            if (el && typeof el.scrollIntoView === "function") {
                el.scrollIntoView({ behavior, block: "start" });
            }
        }
    });

    if (!prefersReducedMotion && typeof Lenis !== "undefined" && hasGsap) {
        const lenis = new Lenis({
            lerp: 0.09,
            smoothWheel: true
        });
        window.lenis = lenis;

        lenis.on("scroll", ScrollTrigger.update);
        gsap.ticker.add((time) => {
            lenis.raf(time * 1000);
        });
        gsap.ticker.lagSmoothing(0);
    } else {
        window.lenis = createScrollFallback(prefersReducedMotion ? "auto" : "smooth");
    }

    const initScaledIframes = () => {
        const hosts = document.querySelectorAll("[data-scaled-host]");
        if (hosts.length === 0) {
            return;
        }

        const rescaleHost = (host) => {
            const iframe = host.querySelector("iframe");
            if (!iframe) {
                return;
            }
            const baseWidth = parseFloat(host.dataset.baseWidth || "1440");
            const baseHeight = parseFloat(host.dataset.baseHeight || "900");
            const hostWidth = host.clientWidth;
            if (hostWidth <= 0) {
                return;
            }
            const scale = hostWidth / baseWidth;
            iframe.style.width = baseWidth + "px";
            iframe.style.height = baseHeight + "px";
            iframe.style.transformOrigin = "top left";
            iframe.style.transform = "scale(" + scale.toFixed(6) + ")";
        };

        const observer =
            typeof ResizeObserver !== "undefined"
                ? new ResizeObserver((entries) => {
                      entries.forEach((entry) => rescaleHost(entry.target));
                  })
                : null;

        hosts.forEach((host) => {
            rescaleHost(host);
            if (observer) {
                observer.observe(host);
            }
            host._rescale = () => rescaleHost(host);
        });

        window.addEventListener("resize", () => {
            hosts.forEach((host) => rescaleHost(host));
        });
    };

    const A1_REFERENCES = [
        {
            id: "fruitful",
            title: "Fruitful",
            url: "https://www.fruitful.com/?ref=a1.gallery",
            thumb: "https://img.a1.gallery/websites/fruitful/derived/thumb-v2-desktop-full-att389giejl0mDjZi.webp",
            tagVi: "Tài chính - Kể chuyện tối giản",
            tagEn: "Finance - Minimal Scrollytelling"
        },
        {
            id: "duyu-care",
            title: "Duyu Care",
            url: "https://duyucare.dops.agency/?ref=a1.gallery",
            thumb: "https://img.a1.gallery/websites/duyu-care/derived/thumb-v2-desktop-full-attIrxts7XQ7JnhLz.webp",
            tagVi: "Sức khỏe - Typography thanh lịch",
            tagEn: "Health - Editorial Typography"
        },
        {
            id: "impasto",
            title: "Impasto",
            url: "https://www.impastofornoantico.com/?ref=a1.gallery",
            thumb: "https://img.a1.gallery/websites/impasto/derived/thumb-v2-desktop-full-att12u7zvFEck74J8.webp",
            tagVi: "Ẩm thực - Chữ lớn và nhiếp ảnh",
            tagEn: "Food - Bold Type and Photo"
        },
        {
            id: "markee",
            title: "Markee",
            url: "https://markee.gallery/?ref=a1.gallery",
            thumb: "https://img.a1.gallery/websites/markee/derived/thumb-v2-desktop-full-atte3jZ71dBEQWc4X.webp",
            tagVi: "Sáng tạo - Tương phản sắc nét",
            tagEn: "Creative - High Contrast"
        },
        {
            id: "eessoo",
            title: "Eessoo",
            url: "https://eessoo.co/?ref=a1.gallery",
            thumb: "https://img.a1.gallery/websites/eessoo/derived/thumb-v2-desktop-full-attSuAZEKF45ueAsr.webp",
            tagVi: "Thương hiệu - Khoảng trắng thoáng",
            tagEn: "Brand Studio - Airy Whitespace"
        },
        {
            id: "creative-giants",
            title: "Creative Giants",
            url: "https://creativegiants.art/?ref=a1.gallery",
            thumb: "https://img.a1.gallery/websites/creative-giants/derived/thumb-v2-desktop-full-att39m96SXcR5kaBX.webp",
            tagVi: "Nghệ thuật & Sự kiện - Nhịp chuyển động",
            tagEn: "Art & Events - Expressive Flow"
        },
        {
            id: "alleyway-designs",
            title: "Alleyway Designs",
            url: "https://alleywaydesigns.com/?ref=a1.gallery",
            thumb: "https://img.a1.gallery/websites/alleyway-designs/derived/thumb-v2-desktop-full-attsUy2GkHvGY8EFR.webp",
            tagVi: "Thiết kế - Lưới bố cục tinh tế",
            tagEn: "Design Studio - Crisp Grid"
        },
        {
            id: "harvey",
            title: "Harvey",
            url: "https://www.harvey.ai/?ref=a1.gallery",
            thumb: "https://img.a1.gallery/websites/harvey/derived/thumb-v2-desktop-full-att85tOv6iH5if28R.webp",
            tagVi: "Doanh nghiệp & AI - Chuẩn mực uy tín",
            tagEn: "Enterprise & AI - Executive Trust"
        },
        {
            id: "enerblock",
            title: "Enerblock",
            url: "https://enerblock.net/en/?ref=a1.gallery",
            thumb: "https://img.a1.gallery/websites/enerblock/derived/thumb-v2-desktop-full-att18w7PqKDGq0Zrr.webp",
            tagVi: "Năng lượng - Trình bày hiện đại",
            tagEn: "Clean Energy - Structured Layout"
        },
        {
            id: "leandra-isler",
            title: "Leandra Isler",
            url: "https://www.leandra-isler.ch/en/?ref=a1.gallery",
            thumb: "https://img.a1.gallery/websites/leandra-isler/derived/thumb-v2-desktop-full-attnArUKLSKmhueEK.webp",
            tagVi: "Thương hiệu cá nhân - Tạp chí tinh tế",
            tagEn: "Personal Brand - Editorial Magazine"
        },
        {
            id: "design-theory",
            title: "Design Theory",
            url: "https://www.designtheory.com.au/?ref=a1.gallery",
            thumb: "https://img.a1.gallery/websites/design-theory/derived/thumb-v2-desktop-full-att0OZjod3OcEPTMk.webp",
            tagVi: "Kiến trúc & Nội thất - Nhịp cuộn chậm",
            tagEn: "Interior Architecture - Calm Pacing"
        },
        {
            id: "vast",
            title: "Vast",
            url: "https://www.vastspace.com/?ref=a1.gallery",
            thumb: "https://img.a1.gallery/websites/vast/derived/thumb-v2-desktop-full-attEqen6rJ9wVICw8.webp",
            tagVi: "Công nghệ cao - Hình ảnh chiều sâu",
            tagEn: "Deep Tech - Immersive Visuals"
        }
    ];

    const initLiveDemoStage = () => {
        const stage = document.getElementById("live-demo-stage");
        const frame = document.getElementById("stage-frame");
        const iframe = document.getElementById("stage-iframe");
        const skeleton = document.getElementById("stage-skeleton");
        const stageBtns = document.querySelectorAll("[data-stage-btn-idx]");
        const pillRail = document.getElementById("stage-pill-rail");
        const activeCountEl = document.getElementById("stage-active-count");
        const activeTitleEl = document.getElementById("stage-active-title");
        const activeTagEl = document.getElementById("stage-active-tag");
        const marqueeTrack = document.getElementById("a1-marquee-track");
        const viewportBtns = document.querySelectorAll("[data-stage-viewport]");

        if (!stage || !frame || !iframe) {
            return;
        }

        let activeIndex = 0;
        let activeSrc = iframe.getAttribute("src") || (A1_REFERENCES[0] ? A1_REFERENCES[0].url : "");
        let activeViewport = "desktop";
        let skeletonFallbackTimer = null;

        const isEnglish = () =>
            Boolean(window.landingStudioI18n && window.landingStudioI18n.getLanguage() === "en");

        const getLocalizedTag = (item) => (isEnglish() ? item.tagEn : item.tagVi);

        const formatCounter = (idx) => {
            const num = String(idx + 1).padStart(2, "0");
            const total = String(A1_REFERENCES.length).padStart(2, "0");
            return num + " / " + total;
        };

        const showSkeleton = () => {
            if (!skeleton) {
                return;
            }
            skeleton.classList.remove("opacity-0", "pointer-events-none");
            if (skeletonFallbackTimer) {
                clearTimeout(skeletonFallbackTimer);
            }
            skeletonFallbackTimer = setTimeout(hideSkeleton, 4500);
        };

        const hideSkeleton = () => {
            if (skeletonFallbackTimer) {
                clearTimeout(skeletonFallbackTimer);
                skeletonFallbackTimer = null;
            }
            if (skeleton) {
                skeleton.classList.add("opacity-0", "pointer-events-none");
            }
        };

        iframe.addEventListener("load", hideSkeleton);

        const buildCardElement = (item, idx, isClone) => {
            const card = document.createElement("article");
            card.setAttribute("data-a1-card-idx", String(idx));
            card.className =
                "flex w-[235px] sm:w-[255px] shrink-0 flex-col justify-between rounded-xl border border-[#DFE1E6] bg-white p-3.5 transition-colors duration-200 hover:border-[#0C66E4]";

            const topWrap = document.createElement("div");

            const thumbBtn = document.createElement("button");
            thumbBtn.type = "button";
            thumbBtn.setAttribute("data-load-stage-idx", String(idx));
            thumbBtn.setAttribute("aria-label", item.title);
            if (isClone) {
                thumbBtn.tabIndex = -1;
            }
            thumbBtn.className =
                "block aspect-[4/5] w-full overflow-hidden rounded-lg border border-[#DFE1E6] bg-[#F7F8F9] text-left cursor-pointer";

            const img = document.createElement("img");
            img.src = item.thumb;
            img.alt = item.title + " - A1.Gallery";
            img.loading = "lazy";
            img.className = "h-full w-full object-cover object-top";
            thumbBtn.appendChild(img);

            const titleEl = document.createElement("h3");
            titleEl.className = "mt-3.5 text-sm font-bold text-[#172B4D]";
            titleEl.textContent = item.title;

            const tagEl = document.createElement("p");
            tagEl.setAttribute("data-a1-card-tag", String(idx));
            tagEl.className = "mt-0.5 text-xs text-[#44546F]";
            tagEl.textContent = getLocalizedTag(item);

            topWrap.appendChild(thumbBtn);
            topWrap.appendChild(titleEl);
            topWrap.appendChild(tagEl);

            const footerWrap = document.createElement("div");
            footerWrap.className = "mt-3 border-t border-[#DFE1E6] pt-2.5";

            const actionBtn = document.createElement("button");
            actionBtn.type = "button";
            actionBtn.setAttribute("data-load-stage-idx", String(idx));
            actionBtn.setAttribute("data-a1-card-action", String(idx));
            if (isClone) {
                actionBtn.tabIndex = -1;
            }
            actionBtn.className =
                "w-full text-left text-xs font-semibold text-[#0C66E4] transition-colors duration-200 hover:text-[#0055CC]";
            actionBtn.textContent = t("a1.previewBtn", "Xem thử trong khung");

            footerWrap.appendChild(actionBtn);
            card.appendChild(topWrap);
            card.appendChild(footerWrap);

            return card;
        };

        const renderMarqueeCards = () => {
            if (!marqueeTrack) {
                return;
            }
            if (marqueeTrack.children.length === 0) {
                [false, true].forEach((isClone) => {
                    const group = document.createElement("div");
                    group.className = "a1-marquee-group";
                    if (isClone) {
                        group.setAttribute("aria-hidden", "true");
                    }
                    A1_REFERENCES.forEach((item, idx) => {
                        group.appendChild(buildCardElement(item, idx, isClone));
                    });
                    marqueeTrack.appendChild(group);
                });
            }

            if (marqueeTrack.dataset.bound !== "true") {
                marqueeTrack.dataset.bound = "true";
                marqueeTrack.addEventListener("click", (event) => {
                    const trigger = event.target.closest("[data-load-stage-idx]");
                    if (!trigger) {
                        return;
                    }
                    const idx = parseInt(trigger.getAttribute("data-load-stage-idx") || "-1", 10);
                    if (idx >= 0 && idx < A1_REFERENCES.length) {
                        selectStageIndex(idx, true);
                    }
                });
            }
        };

        const syncActiveStageMetadata = () => {
            const item = A1_REFERENCES[activeIndex];
            if (!item) {
                return;
            }
            if (activeCountEl) {
                activeCountEl.textContent = formatCounter(activeIndex);
            }
            if (activeTitleEl) {
                activeTitleEl.textContent = item.title;
            }
            if (activeTagEl) {
                activeTagEl.textContent = getLocalizedTag(item);
            }

            stageBtns.forEach((btn) => {
                const idx = parseInt(btn.getAttribute("data-stage-btn-idx") || "-1", 10);
                const isActive = idx === activeIndex;
                btn.setAttribute("aria-pressed", isActive ? "true" : "false");
                btn.classList.toggle("border-[#0C66E4]", isActive);
                btn.classList.toggle("bg-[#0C66E4]", isActive);
                btn.classList.toggle("text-white", isActive);
                btn.classList.toggle("font-semibold", isActive);
                btn.classList.toggle("border-[#DFE1E6]", !isActive);
                btn.classList.toggle("bg-[#F7F8F9]", !isActive);
                btn.classList.toggle("text-[#44546F]", !isActive);
                btn.classList.toggle("font-medium", !isActive);

                if (isActive && pillRail && window.innerWidth < 768) {
                    const targetLeft = btn.offsetLeft - (pillRail.clientWidth - btn.clientWidth) / 2;
                    pillRail.scrollTo({
                        left: Math.max(0, targetLeft),
                        behavior: prefersReducedMotion ? "auto" : "smooth"
                    });
                }
            });

            if (marqueeTrack) {
                marqueeTrack.querySelectorAll("[data-a1-card-idx]").forEach((card) => {
                    const idx = parseInt(card.getAttribute("data-a1-card-idx") || "-1", 10);
                    const isActive = idx === activeIndex;
                    card.classList.toggle("border-[#0C66E4]", isActive);
                    card.classList.toggle("shadow-sm", isActive);
                    card.classList.toggle("border-[#DFE1E6]", !isActive);
                });

                marqueeTrack.querySelectorAll("[data-a1-card-action]").forEach((btn) => {
                    const idx = parseInt(btn.getAttribute("data-a1-card-action") || "-1", 10);
                    const isActive = idx === activeIndex;
                    btn.textContent = isActive
                        ? t("a1.activeLabel", "Đang xem trong khung")
                        : t("a1.previewBtn", "Xem thử trong khung");
                    btn.classList.toggle("text-[#107E3E]", isActive);
                    btn.classList.toggle("text-[#0C66E4]", !isActive);
                });
            }
        };

        const refreshMarqueeTranslations = () => {
            if (marqueeTrack) {
                marqueeTrack.querySelectorAll("[data-a1-card-tag]").forEach((el) => {
                    const idx = parseInt(el.getAttribute("data-a1-card-tag") || "-1", 10);
                    if (A1_REFERENCES[idx]) {
                        el.textContent = getLocalizedTag(A1_REFERENCES[idx]);
                    }
                });
            }
            syncActiveStageMetadata();
        };

        const updateViewportButtonStyles = (mode) => {
            viewportBtns.forEach((btn) => {
                const isActive = btn.getAttribute("data-stage-viewport") === mode;
                btn.setAttribute("aria-pressed", isActive ? "true" : "false");
                btn.classList.toggle("bg-white", isActive);
                btn.classList.toggle("text-[#0C66E4]", isActive);
                btn.classList.toggle("font-semibold", isActive);
                btn.classList.toggle("text-[#44546F]", !isActive);
                btn.classList.toggle("font-medium", !isActive);
            });
        };

        const applyViewport = (mode) => {
            activeViewport = mode === "mobile" ? "mobile" : "desktop";
            updateViewportButtonStyles(activeViewport);

            if (activeViewport === "mobile") {
                frame.dataset.baseWidth = "390";
                frame.dataset.baseHeight = "844";
                frame.classList.remove("max-w-5xl", "aspect-[16/10]", "rounded-lg", "border-[#DFE1E6]");
                frame.classList.add(
                    "max-w-[280px]",
                    "sm:max-w-[330px]",
                    "aspect-[390/844]",
                    "rounded-[34px]",
                    "border-[6px]",
                    "border-[#172B4D]"
                );
            } else {
                frame.dataset.baseWidth = "1440";
                frame.dataset.baseHeight = "900";
                frame.classList.remove(
                    "max-w-[280px]",
                    "sm:max-w-[330px]",
                    "aspect-[390/844]",
                    "rounded-[34px]",
                    "border-[6px]",
                    "border-[#172B4D]"
                );
                frame.classList.add("max-w-5xl", "aspect-[16/10]", "rounded-lg", "border-[#DFE1E6]");
            }

            if (typeof frame._rescale === "function") {
                requestAnimationFrame(() => frame._rescale());
            }
        };

        const selectStageIndex = (idx, shouldScroll) => {
            const item = A1_REFERENCES[idx];
            if (!item) {
                return;
            }
            activeIndex = idx;
            if (item.url !== activeSrc) {
                activeSrc = item.url;
                showSkeleton();
                iframe.setAttribute("src", item.url);
            }
            syncActiveStageMetadata();
            if (shouldScroll && window.lenis) {
                window.lenis.scrollTo(stage, { offset: -96 });
            }
        };

        renderMarqueeCards();
        if (window.innerWidth < 768) {
            applyViewport("mobile");
        }
        syncActiveStageMetadata();

        stageBtns.forEach((btn) => {
            btn.addEventListener("click", () => {
                const idx = parseInt(btn.getAttribute("data-stage-btn-idx") || "-1", 10);
                if (idx >= 0 && idx < A1_REFERENCES.length) {
                    selectStageIndex(idx, false);
                }
            });
        });

        viewportBtns.forEach((btn) => {
            btn.addEventListener("click", () => {
                const mode = btn.getAttribute("data-stage-viewport");
                if (mode && mode !== activeViewport) {
                    applyViewport(mode);
                }
            });
        });

        document.addEventListener("landingstudio:langchange", refreshMarqueeTranslations);

        if (iframe.contentDocument && iframe.contentDocument.readyState === "complete") {
            hideSkeleton();
        }
    };

    const initCareBillingToggle = () => {
        const toggleButtons = document.querySelectorAll("[data-care-cycle]");
        const priceEls = document.querySelectorAll(".care-price-value");
        const cycleNoteEls = document.querySelectorAll("[data-care-cycle-note]");
        const careButtons = document.querySelectorAll("[data-care-plan]");

        if (toggleButtons.length === 0 || priceEls.length === 0) {
            return;
        }

        let currentCycle = "monthly";

        const updateCareButtons = (cycle) => {
            toggleButtons.forEach((btn) => {
                const isActive = btn.getAttribute("data-care-cycle") === cycle;
                btn.setAttribute("aria-pressed", isActive ? "true" : "false");
                btn.classList.toggle("bg-white", isActive);
                btn.classList.toggle("text-[#0C66E4]", isActive);
                btn.classList.toggle("font-semibold", isActive);
                btn.classList.toggle("text-[#44546F]", !isActive);
                btn.classList.toggle("font-medium", !isActive);
            });

            cycleNoteEls.forEach((el) => {
                const key = cycle === "yearly" ? "care.yearlyNote" : "care.monthlyNote";
                el.setAttribute("data-i18n", key);
                el.textContent = t(key, cycle === "yearly" ? "Thanh toán theo năm" : "Thanh toán linh hoạt từng tháng");
            });

            careButtons.forEach((btn) => {
                const nameVi = btn.getAttribute("data-care-name-vi") || "";
                const nameEn = btn.getAttribute("data-care-name-en") || nameVi;
                const price = btn.getAttribute(cycle === "yearly" ? "data-price-yearly-label" : "data-price-monthly-label") || "";
                const isEn = window.landingStudioI18n && window.landingStudioI18n.getLanguage() === "en";
                const cycleText = isEn
                    ? (cycle === "yearly" ? "Annual Billing -20%" : "Monthly Billing")
                    : (cycle === "yearly" ? "Thanh toán Theo Năm -20%" : "Thanh toán Theo Tháng");
                const planLabel = (isEn ? nameEn : nameVi) + " (" + price + " - " + cycleText + ")";
                btn.setAttribute("data-select-plan", planLabel);
            });
        };

        const updatePrices = (cycle) => {
            priceEls.forEach((el) => {
                const fromVal = parseFloat(el.dataset.currentPrice || el.dataset.monthly || "0");
                const toVal = parseFloat(cycle === "yearly" ? el.dataset.yearly : el.dataset.monthly);
                el.dataset.currentPrice = String(toVal);

                if (prefersReducedMotion || !hasGsap) {
                    el.textContent = formatVnd(toVal);
                    return;
                }

                const state = { val: fromVal };
                gsap.to(state, {
                    val: toVal,
                    duration: 0.4,
                    ease: "power2.out",
                    onUpdate: () => {
                        el.textContent = formatVnd(state.val);
                    }
                });
            });
        };

        toggleButtons.forEach((btn) => {
            btn.addEventListener("click", () => {
                const cycle = btn.getAttribute("data-care-cycle");
                if (!cycle || cycle === currentCycle) {
                    return;
                }
                currentCycle = cycle;
                updateCareButtons(currentCycle);
                updatePrices(currentCycle);
            });
        });

        document.addEventListener("landingstudio:langchange", () => {
            updateCareButtons(currentCycle);
        });

        updateCareButtons(currentCycle);
    };

    const escapeDynamicHtml = (str) => {
        return String(str == null ? "" : str)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    };

    const formatPackagePrice = (amount, isEn) => {
        const rounded = Math.round(Number(amount || 0));
        return rounded.toString().replace(/\B(?=(\d{3})+(?!\d))/g, isEn ? "," : ".") + "đ";
    };

    const initDynamicPackages = () => {
        const pkgData = window.__LS_PACKAGES__;
        if (!pkgData || (!Array.isArray(pkgData.design) && !Array.isArray(pkgData.care))) {
            return;
        }

        const applyPackageLang = (lang) => {
            const isEn = lang === "en";
            const allLists = []
                .concat(Array.isArray(pkgData.design) ? pkgData.design : [])
                .concat(Array.isArray(pkgData.care) ? pkgData.care : []);

            allLists.forEach((pkg) => {
                const card = document.querySelector('[data-pkg-card-id="' + pkg.id + '"]');
                if (!card) return;

                const name = isEn ? (pkg.nameEn || pkg.nameVi || "") : (pkg.nameVi || "");
                const badge = isEn ? (pkg.badgeEn || pkg.badgeVi || "") : (pkg.badgeVi || "");
                const time = isEn ? (pkg.deliveryTimeEn || pkg.deliveryTimeVi || "") : (pkg.deliveryTimeVi || "");
                const desc = isEn ? (pkg.descriptionEn || pkg.descriptionVi || "") : (pkg.descriptionVi || "");
                const feats = isEn
                    ? (Array.isArray(pkg.featuresEn) && pkg.featuresEn.length > 0 ? pkg.featuresEn : (pkg.featuresVi || []))
                    : (pkg.featuresVi || []);

                const nameEl = card.querySelector('[data-pkg-field="name"]');
                if (nameEl) nameEl.textContent = name;

                const badgeEl = card.querySelector('[data-pkg-field="badge"]');
                if (badgeEl) badgeEl.textContent = badge;

                const timeEl = card.querySelector('[data-pkg-field="time"]');
                if (timeEl) timeEl.textContent = time;

                const descEl = card.querySelector('[data-pkg-field="desc"]');
                if (descEl) descEl.textContent = desc;

                const featEl = card.querySelector('[data-pkg-field="features"]');
                if (featEl && Array.isArray(feats)) {
                    featEl.innerHTML = feats.map((f) => "<li>- " + escapeDynamicHtml(f) + "</li>").join("");
                }

                if (pkg.packageType === "DESIGN") {
                    const priceText = formatPackagePrice(pkg.priceVnd, isEn);
                    const priceEl = card.querySelector('[data-pkg-field="price"]');
                    if (priceEl) priceEl.textContent = priceText;

                    const btnEl = card.querySelector('[data-pkg-field="btn"]');
                    if (btnEl) {
                        btnEl.textContent = (isEn ? "Select " : "Chọn ") + name;
                        btnEl.setAttribute("data-select-plan", name + " (" + priceText + ")");
                    }
                } else {
                    const careBtn = card.querySelector("[data-care-plan]");
                    if (careBtn) {
                        const unit = isEn ? "/mo" : "/tháng";
                        const monthlyLabel = formatPackagePrice(pkg.priceVnd, isEn) + unit;
                        const yearlyLabel = formatPackagePrice(pkg.yearlyPriceVnd != null ? pkg.yearlyPriceVnd : pkg.priceVnd, isEn) + unit;
                        careBtn.setAttribute("data-price-monthly-label", monthlyLabel);
                        careBtn.setAttribute("data-price-yearly-label", yearlyLabel);
                    }
                }
            });
        };

        document.addEventListener("landingstudio:langchange", (e) => {
            const lang = (e && e.detail && e.detail.lang)
                || (window.landingStudioI18n && window.landingStudioI18n.getLanguage())
                || "vi";
            applyPackageLang(lang);
        });

        const currentLang = (window.landingStudioI18n && window.landingStudioI18n.getLanguage()) || "vi";
        if (currentLang === "en") {
            applyPackageLang("en");
        }
    };

    const bindPlanSelection = () => {
        const noteInput = document.getElementById("note");
        const nameInput = document.getElementById("fullName");

        const params = new URLSearchParams(window.location.search);
        const presetNote = params.get("note");
        if (noteInput && presetNote) {
            noteInput.value = presetNote;
        }

        if (document.body.dataset.planDelegated === "true") {
            return;
        }
        document.body.dataset.planDelegated = "true";

        document.addEventListener("click", (e) => {
            const btn = e.target.closest("[data-select-plan]");
            if (!btn) {
                return;
            }
            const planName = btn.getAttribute("data-select-plan");
            if (noteInput && planName) {
                noteInput.value = t("form.planPrefix", "Tôi muốn đăng ký tư vấn: ") + planName;
            }
            if (window.lenis) {
                window.lenis.scrollTo("#register-form");
            }
            if (nameInput) {
                setTimeout(() => nameInput.focus({ preventScroll: true }), 450);
            }
        });
    };

    const bindLeadForm = () => {
        const form = document.getElementById("lead-capture-form");
        if (!form || form.dataset.bound === "true") {
            return;
        }
        form.dataset.bound = "true";

        const submitBtn = document.getElementById("submit-btn");
        const submitBtnText = document.getElementById("submit-btn-text");
        const feedbackEl = document.getElementById("form-feedback");
        const endpoint = form.dataset.endpoint;

        if (!endpoint) {
            return;
        }

        const initialBtnLabel = submitBtnText ? submitBtnText.textContent : "Gửi thông tin";

        const setLoading = (isLoading) => {
            if (submitBtn) {
                submitBtn.disabled = isLoading;
            }
            if (submitBtnText) {
                if (isLoading) {
                    submitBtnText.textContent = t("form.submitting", "Đang gửi thông tin...");
                } else {
                    const key = submitBtnText.getAttribute("data-i18n");
                    submitBtnText.textContent = key ? t(key, initialBtnLabel) : initialBtnLabel;
                }
            }
        };

        const showFeedback = (isSuccess, message) => {
            if (!feedbackEl) {
                return;
            }
            feedbackEl.textContent = message;
            feedbackEl.classList.remove(
                "hidden",
                "border-emerald-500/40",
                "bg-emerald-500/10",
                "text-emerald-300",
                "text-emerald-700",
                "border-rose-500/40",
                "bg-rose-500/10",
                "text-rose-300",
                "text-rose-700"
            );
            const isLight = form.dataset.theme === "light";
            if (isSuccess) {
                feedbackEl.classList.add(
                    "border-emerald-500/40",
                    "bg-emerald-500/10",
                    isLight ? "text-emerald-700" : "text-emerald-300"
                );
            } else {
                feedbackEl.classList.add(
                    "border-rose-500/40",
                    "bg-rose-500/10",
                    isLight ? "text-rose-700" : "text-rose-300"
                );
            }
        };

        form.addEventListener("submit", async (event) => {
            event.preventDefault();

            const params = new URLSearchParams(window.location.search);
            const payload = {
                website_url: (document.getElementById("website_url") || {}).value || "",
                fullName: ((document.getElementById("fullName") || {}).value || "").trim(),
                phone: ((document.getElementById("phone") || {}).value || "").trim(),
                note: ((document.getElementById("note") || {}).value || "").trim(),
                utm_source: params.get("utm_source") || "",
                utm_medium: params.get("utm_medium") || "",
                utm_campaign: params.get("utm_campaign") || "",
                page_url: window.location.href
            };

            setLoading(true);
            if (feedbackEl) {
                feedbackEl.classList.add("hidden");
            }

            try {
                const response = await fetch(endpoint, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "X-Client-Key": "sk_live_demo_2026_local"
                    },
                    body: JSON.stringify(payload)
                });

                const data = await response.json().catch(() => ({}));
                if (response.ok && data.success) {
                    const isEn = window.landingStudioI18n && window.landingStudioI18n.getLanguage() === "en";
                    const successMsg = isEn
                        ? t("form.success", "Submitted successfully! We will contact you shortly.")
                        : (data.message || t("form.success", "Đăng ký thành công! Chúng tôi sẽ liên hệ ngay."));
                    showFeedback(true, successMsg);
                    form.reset();
                } else {
                    showFeedback(false, data.message || t("form.errorGeneric", "Không thể gửi thông tin. Vui lòng kiểm tra lại."));
                }
            } catch (error) {
                showFeedback(false, t("form.errorNetwork", "Lỗi kết nối máy chủ. Vui lòng thử lại sau."));
            } finally {
                setLoading(false);
            }
        });
    };

    const initFaqAccordion = () => {
        const items = document.querySelectorAll("[data-faq-item]");
        if (items.length === 0) {
            return;
        }

        items.forEach((item) => {
            const btn = item.querySelector("[data-faq-btn]");
            const body = item.querySelector("[data-faq-body]");
            const icon = item.querySelector("[data-faq-icon]");
            if (!btn || !body) {
                return;
            }

            btn.addEventListener("click", () => {
                const willOpen = btn.getAttribute("aria-expanded") !== "true";

                items.forEach((other) => {
                    const otherBtn = other.querySelector("[data-faq-btn]");
                    const otherBody = other.querySelector("[data-faq-body]");
                    const otherIcon = other.querySelector("[data-faq-icon]");
                    if (otherBtn && otherBody) {
                        otherBtn.setAttribute("aria-expanded", "false");
                        otherBody.classList.add("hidden");
                        if (otherIcon) {
                            otherIcon.classList.remove("rotate-45", "text-[#0C66E4]");
                        }
                    }
                });

                if (willOpen) {
                    btn.setAttribute("aria-expanded", "true");
                    body.classList.remove("hidden");
                    if (icon) {
                        icon.classList.add("rotate-45", "text-[#0C66E4]");
                    }
                }
            });
        });
    };

    const initUspShowcase = () => {
        const tabs = document.querySelectorAll("[data-usp-tab]");
        const panels = document.querySelectorAll("[data-usp-panel]");
        if (tabs.length === 0 || panels.length === 0) {
            return;
        }

        const activateUsp = (idx, animate) => {
            tabs.forEach((tab, tIdx) => {
                const isActive = tIdx === idx;
                tab.setAttribute("aria-selected", isActive ? "true" : "false");
                tab.classList.toggle("border-[#0C66E4]", isActive);
                tab.classList.toggle("bg-[#F4F8FE]/55", isActive);
                tab.classList.toggle("border-transparent", !isActive);
                tab.classList.toggle("bg-white", !isActive);

                const num = tab.querySelector(".font-editorial");
                if (num) {
                    num.classList.toggle("text-[#0C66E4]", isActive);
                    num.classList.toggle("text-[#44546F]", !isActive);
                }
            });

            panels.forEach((panel, pIdx) => {
                const isActive = pIdx === idx;
                panel.classList.toggle("hidden", !isActive);
                if (isActive && animate && !prefersReducedMotion && hasGsap) {
                    gsap.fromTo(
                        panel,
                        { y: 12, opacity: 0 },
                        { y: 0, opacity: 1, duration: 0.35, ease: "power2.out", clearProps: "transform,opacity" }
                    );
                }
            });
        };

        tabs.forEach((tab, idx) => {
            tab.addEventListener("click", () => activateUsp(idx, true));
        });
    };

    const setFinalStatValues = () => {
        document.querySelectorAll(".stat-number").forEach((el) => {
            const target = parseFloat(el.dataset.target || "0");
            const decimals = parseInt(el.dataset.decimals || "0", 10);
            el.textContent = decimals > 0 ? target.toFixed(decimals) : String(Math.round(target));
        });
    };

    const initMobileNav = () => {
        const btn = document.getElementById("mobile-nav-btn");
        const drawer = document.getElementById("mobile-nav-drawer");
        const iconOpen = document.getElementById("mobile-nav-icon-open");
        const iconClose = document.getElementById("mobile-nav-icon-close");
        if (!btn || !drawer) {
            return;
        }

        const setOpen = (open) => {
            drawer.classList.toggle("hidden", !open);
            btn.setAttribute("aria-expanded", open ? "true" : "false");
            if (iconOpen) iconOpen.classList.toggle("hidden", open);
            if (iconClose) iconClose.classList.toggle("hidden", !open);
        };

        btn.addEventListener("click", () => {
            const isCurrentlyOpen = !drawer.classList.contains("hidden");
            setOpen(!isCurrentlyOpen);
        });

        drawer.querySelectorAll("[data-mobile-nav-target]").forEach((linkBtn) => {
            linkBtn.addEventListener("click", () => {
                const target = linkBtn.getAttribute("data-mobile-nav-target");
                setOpen(false);
                if (target && window.lenis) {
                    window.lenis.scrollTo(target);
                }
            });
        });

        document.addEventListener("keydown", (event) => {
            if (event.key === "Escape" && !drawer.classList.contains("hidden")) {
                setOpen(false);
            }
        });

        document.addEventListener("click", (event) => {
            if (drawer.classList.contains("hidden")) {
                return;
            }
            if (!drawer.contains(event.target) && !btn.contains(event.target)) {
                setOpen(false);
            }
        });
    };

    const initMotion = () => {
        initMobileNav();
        initScaledIframes();
        initLiveDemoStage();
        initDynamicPackages();
        initCareBillingToggle();
        bindPlanSelection();
        bindLeadForm();
        initFaqAccordion();
        initUspShowcase();
        initHeroArtboard();

        if (prefersReducedMotion || !hasGsap) {
            setFinalStatValues();
            return;
        }

        const mm = gsap.matchMedia();

        mm.add("(prefers-reduced-motion: no-preference)", () => {
            // Hero editorial reveal
            const heroLines = gsap.utils.toArray(".hero-line");
            if (heroLines.length > 0) {
                gsap.from(heroLines, {
                    yPercent: 100,
                    opacity: 0,
                    duration: 0.85,
                    stagger: 0.12,
                    ease: "power3.out",
                    clearProps: "transform,opacity"
                });
            }

            const heroItems = gsap.utils.toArray(".hero-anim");
            if (heroItems.length > 0) {
                gsap.from(heroItems, {
                    y: 20,
                    opacity: 0,
                    duration: 0.75,
                    stagger: 0.1,
                    delay: heroLines.length > 0 ? 0.15 : 0,
                    ease: "power2.out",
                    clearProps: "transform,opacity"
                });
            }

            // Chapter 01: Reading Progress Opacity Reveal
            const readingBlocks = gsap.utils.toArray(".reading-reveal");
            if (readingBlocks.length > 0) {
                gsap.set(readingBlocks, { opacity: 0.22 });
                readingBlocks.forEach((block) => {
                    gsap.to(block, {
                        opacity: 1,
                        ease: "none",
                        scrollTrigger: {
                            trigger: block,
                            start: "top 82%",
                            end: "top 48%",
                            scrub: true
                        }
                    });
                });
            }

            // Subtle Fade-Up (y: 24, opacity: 0) for content blocks
            const scrollCards = gsap.utils.toArray(".scroll-card");
            if (scrollCards.length > 0) {
                gsap.set(scrollCards, { y: 24, opacity: 0 });
                ScrollTrigger.batch(scrollCards, {
                    start: "top 88%",
                    once: true,
                    onEnter: (batch) => {
                        gsap.to(batch, {
                            y: 0,
                            opacity: 1,
                            duration: 0.7,
                            stagger: 0.1,
                            ease: "power2.out",
                            overwrite: true,
                            clearProps: "transform,opacity"
                        });
                    }
                });
            }

            // Stats count-up (for demo pages)
            const statsSection = document.getElementById("stats-section");
            const statNumbers = gsap.utils.toArray(".stat-number");
            if (statsSection && statNumbers.length > 0) {
                ScrollTrigger.create({
                    trigger: statsSection,
                    start: "top 85%",
                    once: true,
                    onEnter: () => {
                        statNumbers.forEach((el) => {
                            const target = parseFloat(el.dataset.target || "0");
                            const decimals = parseInt(el.dataset.decimals || "0", 10);
                            if (decimals === 0) {
                                gsap.to(el, {
                                    innerText: target,
                                    duration: 1.35,
                                    ease: "power2.out",
                                    snap: { innerText: 1 }
                                });
                            } else {
                                const state = { val: 0 };
                                gsap.to(state, {
                                    val: target,
                                    duration: 1.35,
                                    ease: "power2.out",
                                    onUpdate: () => {
                                        el.textContent = state.val.toFixed(decimals);
                                    }
                                });
                            }
                        });
                    }
                });
            }

            // Infinite marquee (for demo pages)
            document.querySelectorAll(".marquee-wrapper").forEach((wrapper) => {
                const track = wrapper.querySelector(".marquee-track");
                if (!track) {
                    return;
                }
                const duration = parseFloat(wrapper.dataset.duration || "24");
                gsap.to(track, {
                    xPercent: -50,
                    duration,
                    ease: "none",
                    repeat: -1
                });
            });
        });

        // Desktop-only parallax layers
        mm.add("(min-width: 768px) and (prefers-reduced-motion: no-preference)", () => {
            gsap.utils.toArray(".parallax-layer").forEach((layer) => {
                const speed = parseFloat(layer.dataset.speed || "-15");
                gsap.to(layer, {
                    yPercent: speed,
                    ease: "none",
                    scrollTrigger: {
                        trigger: layer.closest("section") || layer,
                        start: "top bottom",
                        end: "bottom top",
                        scrub: true
                    }
                });
            });

            return () => {};
        });
    };

    function initHeroArtboard() {
        const artboard = document.getElementById("hero-artboard");
        const nodes = [
            document.getElementById("node-1"),
            document.getElementById("node-2"),
            document.getElementById("node-3")
        ];
        const wire12 = document.getElementById("wire-1-2");
        const wire23 = document.getElementById("wire-2-3");
        const guideH = document.getElementById("guide-h");
        const guideV = document.getElementById("guide-v");
        const resetBtn = document.getElementById("reset-board");

        if (!artboard || nodes.some((n) => !n) || !wire12 || !wire23) {
            return;
        }

        const placeNode = (el, x, y) => {
            el.style.left = Math.round(x) + "px";
            el.style.top = Math.round(y) + "px";
        };

        const connectBoxes = (pathEl, fromEl, toEl) => {
            const x1 = fromEl.offsetLeft + fromEl.offsetWidth;
            const y1 = fromEl.offsetTop + fromEl.offsetHeight / 2;
            const x2 = toEl.offsetLeft;
            const y2 = toEl.offsetTop + toEl.offsetHeight / 2;

            if (x2 - x1 < 18) {
                const cx1 = fromEl.offsetLeft + fromEl.offsetWidth / 2;
                const cy1 = fromEl.offsetTop + fromEl.offsetHeight;
                const cx2 = toEl.offsetLeft + toEl.offsetWidth / 2;
                const cy2 = toEl.offsetTop;
                const midY = (cy1 + cy2) / 2;
                pathEl.setAttribute("d", `M ${cx1} ${cy1} C ${cx1} ${midY}, ${cx2} ${midY}, ${cx2} ${cy2 - 4}`);
            } else {
                const dx = Math.max(24, (x2 - x1) * 0.45);
                pathEl.setAttribute("d", `M ${x1} ${y1} C ${x1 + dx} ${y1}, ${x2 - dx} ${y2}, ${x2 - 4} ${y2}`);
            }
        };

        const updateWires = () => {
            connectBoxes(wire12, nodes[0], nodes[1]);
            connectBoxes(wire23, nodes[1], nodes[2]);
        };

        const layoutDefaultNodes = () => {
            const bw = artboard.clientWidth;
            const bh = artboard.clientHeight;
            if (bw <= 0 || bh <= 0) {
                return;
            }
            if (bw < 620) {
                placeNode(nodes[0], 12, 42);
                placeNode(nodes[1], Math.max(12, (bw - nodes[1].offsetWidth) / 2), 134);
                placeNode(nodes[2], Math.max(12, bw - nodes[2].offsetWidth - 12), 228);
            } else {
                const gap = Math.min(56, Math.max(16, (bw - nodes[0].offsetWidth - nodes[1].offsetWidth - nodes[2].offsetWidth) / 4));
                const totalW = nodes[0].offsetWidth + nodes[1].offsetWidth + nodes[2].offsetWidth + gap * 2;
                const startX = (bw - totalW) / 2;
                const centerY = (bh - nodes[0].offsetHeight) / 2 + 10;

                placeNode(nodes[0], startX, centerY);
                placeNode(nodes[1], startX + nodes[0].offsetWidth + gap, centerY - 6);
                placeNode(nodes[2], startX + nodes[0].offsetWidth + nodes[1].offsetWidth + gap * 2, centerY);
            }
            updateWires();
        };

        const selectNode = (target) => {
            nodes.forEach((n) => {
                const isTarget = n === target;
                n.classList.toggle("is-selected", isTarget);
                n.classList.toggle("bg-blue-50/45", isTarget);
                n.classList.toggle("bg-white", !isTarget);
            });
        };

        let activeDrag = null;
        let dragOffsetX = 0;
        let dragOffsetY = 0;

        nodes.forEach((node) => {
            node.addEventListener("pointerdown", (e) => {
                e.preventDefault();
                selectNode(node);
                activeDrag = node;
                node.classList.add("is-dragging");
                try {
                    node.setPointerCapture(e.pointerId);
                } catch (err) {
                    // Ignore capture errors on synthetic pointer events
                }
                const boardRect = artboard.getBoundingClientRect();
                dragOffsetX = e.clientX - boardRect.left - node.offsetLeft;
                dragOffsetY = e.clientY - boardRect.top - node.offsetTop;
            });

            node.addEventListener("pointermove", (e) => {
                if (activeDrag !== node) return;

                const boardRect = artboard.getBoundingClientRect();
                const pad = 10;
                let nx = e.clientX - boardRect.left - dragOffsetX;
                let ny = e.clientY - boardRect.top - dragOffsetY;

                nx = Math.max(pad, Math.min(artboard.clientWidth - node.offsetWidth - pad, nx));
                ny = Math.max(38, Math.min(artboard.clientHeight - node.offsetHeight - pad, ny));

                let snappedH = false;
                let snappedV = false;
                const myCenterY = ny + node.offsetHeight / 2;
                const myCenterX = nx + node.offsetWidth / 2;

                nodes.forEach((other) => {
                    if (other === node) return;
                    const oCenterY = other.offsetTop + other.offsetHeight / 2;
                    const oCenterX = other.offsetLeft + other.offsetWidth / 2;

                    if (Math.abs(myCenterY - oCenterY) < 7) {
                        ny = oCenterY - node.offsetHeight / 2;
                        if (guideH) guideH.style.top = oCenterY + "px";
                        snappedH = true;
                    }
                    if (Math.abs(myCenterX - oCenterX) < 7) {
                        nx = oCenterX - node.offsetWidth / 2;
                        if (guideV) guideV.style.left = oCenterX + "px";
                        snappedV = true;
                    }
                });

                if (guideH) guideH.classList.toggle("visible", snappedH);
                if (guideV) guideV.classList.toggle("visible", snappedV);

                placeNode(node, nx, ny);
                updateWires();
            });

            const endDrag = () => {
                if (activeDrag !== node) return;
                node.classList.remove("is-dragging");
                activeDrag = null;
                if (guideH) guideH.classList.remove("visible");
                if (guideV) guideV.classList.remove("visible");
            };

            node.addEventListener("pointerup", endDrag);
            node.addEventListener("pointercancel", endDrag);
        });

        if (resetBtn) {
            resetBtn.addEventListener("click", () => {
                nodes.forEach((n) => {
                    n.style.transition = "left 0.45s cubic-bezier(0.16,1,0.3,1), top 0.45s cubic-bezier(0.16,1,0.3,1)";
                });
                layoutDefaultNodes();
                selectNode(nodes[1]);
                const start = performance.now();
                const tick = (now) => {
                    updateWires();
                    if (now - start < 480) {
                        requestAnimationFrame(tick);
                    } else {
                        nodes.forEach((n) => {
                            n.style.transition = "";
                        });
                    }
                };
                requestAnimationFrame(tick);
            });
        }

        layoutDefaultNodes();
        window.addEventListener("resize", layoutDefaultNodes, { passive: true });
        document.addEventListener("landingstudio:langchange", () => {
            requestAnimationFrame(updateWires);
        });
        if (document.fonts && document.fonts.ready) {
            document.fonts.ready.then(layoutDefaultNodes);
        }
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initMotion);
    } else {
        initMotion();
    }
})();
