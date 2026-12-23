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
                    featEl.innerHTML = feats.map((f) => '<li class="flex items-start gap-2.5"><span class="mt-[7px] h-1.5 w-1.5 shrink-0 rounded-full bg-[#0C66E4]/75" aria-hidden="true"></span><span>' + escapeDynamicHtml(f) + '</span></li>').join("");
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
                        careBtn.textContent = (isEn ? "Select " : "Chọn ") + name;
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
            const trackerAttr = (window.LandingStudioTracker && typeof window.LandingStudioTracker.getAttribution === "function")
                ? window.LandingStudioTracker.getAttribution()
                : null;
            const payload = {
                website_url: (document.getElementById("website_url") || {}).value || "",
                fullName: ((document.getElementById("fullName") || {}).value || "").trim(),
                phone: ((document.getElementById("phone") || {}).value || "").trim(),
                note: ((document.getElementById("note") || {}).value || "").trim(),
                utm_source: params.get("utm_source") || (trackerAttr && trackerAttr.lastUtm && trackerAttr.lastUtm.utmSource) || "",
                utm_medium: params.get("utm_medium") || (trackerAttr && trackerAttr.lastUtm && trackerAttr.lastUtm.utmMedium) || "",
                utm_campaign: params.get("utm_campaign") || (trackerAttr && trackerAttr.lastUtm && trackerAttr.lastUtm.utmCampaign) || "",
                page_url: window.location.href,
                sessionId: trackerAttr ? trackerAttr.sessionId : null,
                visitorId: trackerAttr ? trackerAttr.visitorId : null,
                journey: trackerAttr
            };

            setLoading(true);
            if (feedbackEl) {
                feedbackEl.classList.add("hidden");
            }

            try {
                const clientKey = (form.dataset.clientKey || "").trim() || "sk_live_3bbf22e8c9cee5645bc466c5";
                const response = await fetch(endpoint, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "X-Client-Key": clientKey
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
        initHeroStudioFilm();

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

    function initHeroStudioFilm() {
        const heroSection = document.getElementById("hero-section");
        const cursorStage = document.getElementById("hero-cursor-stage");
        const cursorCopy = document.getElementById("hero-cursor-copy");
        const cursorDesign = document.getElementById("hero-cursor-design");
        const cursorLayout = document.getElementById("hero-cursor-layout");
        const cursorGrowth = document.getElementById("hero-cursor-growth");
        const headlineFrame = document.getElementById("hero-headline-frame");
        const titleWrap = document.getElementById("hero-title-wrap");
        const titleLive = document.getElementById("hero-title-live");
        const subtitleFrame = document.getElementById("hero-subtitle-frame");
        const subtitleWrap = document.getElementById("hero-subtitle-wrap");
        const subtitleLive = document.getElementById("hero-subtitle-live");
        const ctaGroup = document.getElementById("hero-cta-group");
        const ctaPrimaryWrap = document.getElementById("hero-cta-primary-wrap");
        const ctaSecondaryWrap = document.getElementById("hero-cta-secondary-wrap");

        const artboard = document.getElementById("hero-artboard");
        const nodes = [
            document.getElementById("node-1"),
            document.getElementById("node-2"),
            document.getElementById("node-3")
        ];
        const node2Wrap = document.getElementById("node-2-title-wrap");
        const node2Live = document.getElementById("node-2-live");
        const wire12 = document.getElementById("wire-1-2");
        const wire23 = document.getElementById("wire-2-3");
        const guideH = document.getElementById("guide-h");
        const guideV = document.getElementById("guide-v");
        const toggleBtn = document.getElementById("hero-film-toggle");
        const replayBtn = document.getElementById("hero-film-replay");
        const progressBar = document.getElementById("hero-film-progress");
        const progressTrack = document.getElementById("hero-film-progress-track");
        const filmDot = document.getElementById("hero-film-dot");

        if (!heroSection || !artboard || nodes.some((n) => !n) || !wire12 || !wire23) {
            return;
        }

        const escapeHtml = (str) =>
            String(str == null ? "" : str)
                .replace(/&/g, "&amp;")
                .replace(/</g, "&lt;")
                .replace(/>/g, "&gt;")
                .replace(/"/g, "&quot;")
                .replace(/'/g, "&#39;");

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

        const computeFinalNodePositions = () => {
            const bw = artboard.clientWidth;
            const bh = artboard.clientHeight;
            if (bw <= 0 || bh <= 0) {
                return [
                    { x: 16, y: 80 },
                    { x: 240, y: 74 },
                    { x: 460, y: 80 }
                ];
            }
            if (bw < 620) {
                return [
                    { x: 14, y: 42 },
                    { x: Math.max(14, Math.round((bw - nodes[1].offsetWidth) / 2)), y: 134 },
                    { x: Math.max(14, bw - nodes[2].offsetWidth - 14), y: 226 }
                ];
            }
            const gap = Math.min(56, Math.max(16, (bw - nodes[0].offsetWidth - nodes[1].offsetWidth - nodes[2].offsetWidth) / 4));
            const totalW = nodes[0].offsetWidth + nodes[1].offsetWidth + nodes[2].offsetWidth + gap * 2;
            const startX = (bw - totalW) / 2;
            const centerY = (bh - nodes[0].offsetHeight) / 2 + 10;

            return [
                { x: startX, y: centerY },
                { x: startX + nodes[0].offsetWidth + gap, y: centerY - 6 },
                { x: startX + nodes[0].offsetWidth + nodes[1].offsetWidth + gap * 2, y: centerY }
            ];
        };

        const computeDraftNodePositions = (finalPos) => {
            const bw = artboard.clientWidth;
            const bh = artboard.clientHeight;
            const pad = 12;
            const minTop = 38;
            const clampNode = (idx, dx, dy) => {
                const nw = nodes[idx].offsetWidth || 150;
                const nh = nodes[idx].offsetHeight || 72;
                const maxX = Math.max(pad, bw - nw - pad);
                const maxY = Math.max(minTop, bh - nh - pad);
                return {
                    x: Math.max(pad, Math.min(maxX, finalPos[idx].x + dx)),
                    y: Math.max(minTop, Math.min(maxY, finalPos[idx].y + dy))
                };
            };

            if (bw < 620) {
                return [
                    clampNode(0, 38, 18),
                    clampNode(1, -38, 16),
                    clampNode(2, -46, -22)
                ];
            }
            return [
                clampNode(0, -44, -30),
                clampNode(1, 26, 38),
                clampNode(2, -36, -32)
            ];
        };

        const applyRestingState = (finalPos) => {
            finalPos.forEach((pos, idx) => {
                placeNode(nodes[idx], pos.x, pos.y);
                nodes[idx].style.opacity = "1";
                nodes[idx].classList.toggle("is-selected", idx === 1);
                nodes[idx].classList.toggle("bg-blue-50/45", idx === 1);
                nodes[idx].classList.toggle("bg-white", idx !== 1);
            });
            updateWires();
            wire12.style.opacity = "1";
            wire23.style.opacity = "1";
            if (guideH) guideH.classList.remove("visible");
            if (guideV) guideV.classList.remove("visible");
            if (headlineFrame) headlineFrame.classList.remove("is-active-frame");
            if (subtitleFrame) subtitleFrame.classList.remove("is-active-frame");
            if (titleWrap) titleWrap.classList.remove("is-typing");
            if (subtitleWrap) subtitleWrap.classList.remove("is-typing");
            if (node2Wrap) node2Wrap.classList.remove("is-typing");
            if (ctaPrimaryWrap) {
                ctaPrimaryWrap.classList.remove("is-selected");
                if (typeof gsap !== "undefined") {
                    gsap.set(ctaPrimaryWrap, { clearProps: "transform,opacity" });
                }
            }
            if (ctaSecondaryWrap) {
                ctaSecondaryWrap.classList.remove("is-selected");
                if (typeof gsap !== "undefined") {
                    gsap.set(ctaSecondaryWrap, { clearProps: "transform,opacity" });
                }
            }
        };

        // Fallback cleanly to finished state if user prefers reduced motion or GSAP is missing
        if (prefersReducedMotion || !hasGsap || !cursorStage || !cursorCopy || !cursorDesign || !cursorLayout || !cursorGrowth) {
            if (cursorStage) cursorStage.classList.add("hidden");
            if (toggleBtn) toggleBtn.classList.add("hidden");
            if (replayBtn) replayBtn.classList.add("hidden");
            if (progressTrack) progressTrack.classList.add("hidden");

            const syncStatic = () => applyRestingState(computeFinalNodePositions());
            syncStatic();
            window.addEventListener("resize", syncStatic, { passive: true });
            document.addEventListener("landingstudio:langchange", () => requestAnimationFrame(syncStatic));
            if (document.fonts && document.fonts.ready) {
                document.fonts.ready.then(syncStatic);
            }
            return;
        }

        let masterTl = null;
        let userPaused = false;
        let isInViewport = true;
        let isHoveringCta = false;
        let resizeTimer = null;

        const allCursors = [cursorCopy, cursorDesign, cursorLayout, cursorGrowth];

        const updateToggleUi = () => {
            if (toggleBtn) {
                toggleBtn.textContent = userPaused
                    ? t("board.play", "Phát tiếp")
                    : t("board.pause", "Tạm dừng");
            }
            if (filmDot) {
                filmDot.classList.toggle("is-paused", userPaused);
            }
        };

        const syncPlaybackState = () => {
            if (!masterTl) return;
            if (userPaused || !isInViewport || isHoveringCta) {
                masterTl.pause();
            } else {
                masterTl.resume();
            }
        };

        const selectSingleNode = (selectedIdx) => {
            nodes.forEach((n, idx) => {
                const isSel = idx === selectedIdx;
                n.classList.toggle("is-selected", isSel);
                n.classList.toggle("bg-blue-50/45", isSel);
                n.classList.toggle("bg-white", !isSel);
            });
        };

        const showCaretReady = (tl, targetWrap, liveEl, atTime) => {
            if (!targetWrap || !liveEl) return;
            tl.call(() => {
                targetWrap.classList.add("is-typing");
                liveEl.innerHTML = '<span class="hero-caret" aria-hidden="true"></span>';
            }, null, atTime);
        };

        const addTypingStep = (tl, targetWrap, liveEl, getStrings, duration, atTime) => {
            if (!targetWrap || !liveEl) return;
            const state = { p: 0 };
            tl.call(() => {
                targetWrap.classList.add("is-typing");
                liveEl.innerHTML = '<span class="hero-caret" aria-hidden="true"></span>';
            }, null, atTime);

            tl.to(state, {
                p: 1,
                duration,
                ease: "none",
                onUpdate: () => {
                    const parts = getStrings();
                    const l1 = parts.line1 || "";
                    const l2 = parts.line2 || "";
                    const total = l1.length + (l2 ? 1 + l2.length : 0);
                    const count = Math.max(0, Math.min(total, Math.floor(state.p * total)));

                    const caret = '<span class="hero-caret" aria-hidden="true"></span>';
                    if (!l2) {
                        liveEl.innerHTML = escapeHtml(l1.slice(0, count)) + caret;
                    } else if (count <= l1.length) {
                        liveEl.innerHTML = '<span class="sm:whitespace-nowrap">' + escapeHtml(l1.slice(0, count)) + caret + "</span>";
                    } else {
                        const rem = Math.max(0, count - l1.length - 1);
                        liveEl.innerHTML = '<span class="sm:whitespace-nowrap">' + escapeHtml(l1) + '</span><br class="hidden sm:block"> <span class="sm:whitespace-nowrap">' + escapeHtml(l2.slice(0, rem)) + caret + "</span>";
                    }
                },
                onComplete: () => {
                    const parts = getStrings();
                    const l1 = parts.line1 || "";
                    const l2 = parts.line2 || "";
                    liveEl.innerHTML = l2
                        ? '<span class="sm:whitespace-nowrap">' + escapeHtml(l1) + '</span><br class="hidden sm:block"> <span class="sm:whitespace-nowrap">' + escapeHtml(l2) + "</span>"
                        : escapeHtml(l1);
                }
            }, atTime);
        };

        const buildFilmTimeline = () => {
            if (masterTl) {
                masterTl.kill();
                masterTl = null;
            }

            if (ctaPrimaryWrap) gsap.set(ctaPrimaryWrap, { clearProps: "transform,opacity" });
            if (ctaSecondaryWrap) gsap.set(ctaSecondaryWrap, { clearProps: "transform,opacity" });
            gsap.set(allCursors, { clearProps: "transform,opacity" });
            if (progressBar) gsap.set(progressBar, { scaleX: 0 });

            const finalPos = computeFinalNodePositions();
            const draftPos = computeDraftNodePositions(finalPos);
            applyRestingState(finalPos);

            const secRect = heroSection.getBoundingClientRect();
            const boardRect = artboard.getBoundingClientRect();
            if (secRect.width <= 0 || boardRect.width <= 0) {
                return;
            }

            const clampSecX = (x) => Math.max(12, Math.min(secRect.width - 110, x));
            const clampSecY = (y) => Math.max(12, Math.min(secRect.height - 34, y));
            const relPoint = (el, rx, ry) => {
                if (!el) return { x: secRect.width / 2, y: 120 };
                const r = el.getBoundingClientRect();
                return {
                    x: clampSecX(r.left - secRect.left + r.width * rx),
                    y: clampSecY(r.top - secRect.top + r.height * ry)
                };
            };

            // 4 dramatic outer corner anchor points (clipped cleanly by #hero-cursor-stage)
            const cornerTL = { x: -16, y: -8 };
            const cornerTR = { x: secRect.width - 44, y: -8 };
            const cornerBL = { x: -16, y: secRect.height - 20 };
            const cornerBR = { x: secRect.width - 44, y: secRect.height - 20 };

            const boardOffX = boardRect.left - secRect.left;
            const boardOffY = boardRect.top - secRect.top;
            const nodeAnchorInSec = (pos, idx, rx, ry) => ({
                x: clampSecX(boardOffX + pos[idx].x + nodes[idx].offsetWidth * rx),
                y: clampSecY(boardOffY + pos[idx].y + nodes[idx].offsetHeight * ry)
            });

            const headStart = relPoint(headlineFrame, 0.12, 0.34);
            const headMid = relPoint(headlineFrame, 0.56, 0.52);
            const headEnd = relPoint(headlineFrame, 0.88, 0.68);
            const subStart = relPoint(subtitleFrame, 0.14, 0.52);
            const subEnd = relPoint(subtitleFrame, 0.86, 0.56);

            const cta1Rest = relPoint(ctaPrimaryWrap, 0.58, 0.56);
            const cta2Rest = relPoint(ctaSecondaryWrap, 0.58, 0.56);
            const isMobile = secRect.width < 640;
            const dx1 = isMobile ? -22 : -72;
            const dy1 = isMobile ? 18 : 30;
            const dx2 = isMobile ? 22 : 72;
            const dy2 = isMobile ? 20 : 32;

            const n1DraftAnchor = nodeAnchorInSec(draftPos, 0, 0.56, 0.55);
            const n1FinalAnchor = nodeAnchorInSec(finalPos, 0, 0.56, 0.55);
            const n2DraftAnchor = nodeAnchorInSec(draftPos, 1, 0.54, 0.58);
            const n2FinalAnchor = nodeAnchorInSec(finalPos, 1, 0.54, 0.58);
            const n2TypeStart = nodeAnchorInSec(finalPos, 1, 0.22, 0.56);
            const n2TypeEnd = nodeAnchorInSec(finalPos, 1, 0.84, 0.58);
            const n3DraftAnchor = nodeAnchorInSec(draftPos, 2, 0.56, 0.55);
            const n3FinalAnchor = nodeAnchorInSec(finalPos, 2, 0.56, 0.55);

            const resetFrameZero = () => {
                if (titleWrap) titleWrap.classList.add("is-typing");
                if (titleLive) titleLive.innerHTML = "";
                if (subtitleWrap) subtitleWrap.classList.add("is-typing");
                if (subtitleLive) subtitleLive.innerHTML = "";
                if (node2Wrap) node2Wrap.classList.add("is-typing");
                if (node2Live) node2Live.innerHTML = "";
                if (headlineFrame) headlineFrame.classList.remove("is-active-frame");
                if (subtitleFrame) subtitleFrame.classList.remove("is-active-frame");

                if (!isHoveringCta) {
                    if (ctaPrimaryWrap) {
                        ctaPrimaryWrap.classList.remove("is-selected");
                        gsap.set(ctaPrimaryWrap, { x: dx1, y: dy1, opacity: 0.3 });
                    }
                    if (ctaSecondaryWrap) {
                        ctaSecondaryWrap.classList.remove("is-selected");
                        gsap.set(ctaSecondaryWrap, { x: dx2, y: dy2, opacity: 0.3 });
                    }
                }

                nodes.forEach((n, idx) => {
                    placeNode(n, draftPos[idx].x, draftPos[idx].y);
                    n.style.opacity = "0.45";
                    n.classList.remove("is-selected", "bg-blue-50/45");
                    n.classList.add("bg-white");
                });
                wire12.style.opacity = "0";
                wire23.style.opacity = "0";
                if (guideH) guideH.classList.remove("visible");
                if (guideV) guideV.classList.remove("visible");
                updateWires();

                allCursors.forEach((c) => c.classList.remove("is-grabbing"));
                gsap.set(cursorCopy, { x: cornerTL.x, y: cornerTL.y, opacity: 0 });
                gsap.set(cursorDesign, { x: cornerTR.x, y: cornerTR.y, opacity: 0 });
                gsap.set(cursorLayout, { x: cornerBL.x, y: cornerBL.y, opacity: 0 });
                gsap.set(cursorGrowth, { x: cornerBR.x, y: cornerBR.y, opacity: 0 });
                if (progressBar) gsap.set(progressBar, { scaleX: 0 });
            };

            masterTl = gsap.timeline({
                repeat: -1,
                repeatDelay: 5.0,
                onStart: resetFrameZero,
                onRepeat: resetFrameZero
            });

            // Smooth cinematic progress bar across the 12.75s active film
            if (progressBar) {
                masterTl.to(progressBar, { scaleX: 1, duration: 12.75, ease: "none" }, 0);
            }

            // ------------------------------------------------------------
            // ACT 1 (0.00s - 5.82s): Top-Left Cursor ("Biên tập") types H1 & Subtitle
            // ------------------------------------------------------------
            masterTl.to(cursorCopy, {
                x: headStart.x,
                y: headStart.y,
                opacity: 1,
                duration: 0.90,
                ease: "power2.out"
            }, 0);

            masterTl.call(() => {
                if (headlineFrame) headlineFrame.classList.add("is-active-frame");
            }, null, 0.90);

            showCaretReady(masterTl, titleWrap, titleLive, 0.90);

            addTypingStep(
                masterTl,
                titleWrap,
                titleLive,
                () => ({
                    line1: t("hero.titleLine1", "Landing Page làm riêng."),
                    line2: t("hero.titleLine2", "Gọn một trang, dễ ra đơn.")
                }),
                2.43,
                1.12
            );

            masterTl.to(cursorCopy, { x: headMid.x, y: headMid.y, duration: 1.22, ease: "power1.inOut" }, 1.12);
            masterTl.to(cursorCopy, { x: headEnd.x, y: headEnd.y, duration: 1.21, ease: "power1.inOut" }, 2.34);

            masterTl.call(() => {
                if (headlineFrame) headlineFrame.classList.remove("is-active-frame");
                if (subtitleFrame) subtitleFrame.classList.add("is-active-frame");
            }, null, 3.82);

            masterTl.to(cursorCopy, {
                x: subStart.x,
                y: subStart.y,
                duration: 0.38,
                ease: "power2.inOut"
            }, 3.82);

            showCaretReady(masterTl, subtitleWrap, subtitleLive, 4.16);

            addTypingStep(
                masterTl,
                subtitleWrap,
                subtitleLive,
                () => ({
                    line1: t("hero.subtitle", "Một trang web tập trung vào đúng 1 sản phẩm, lọc sẵn số ảo và báo khách ngay về Zalo, Telegram."),
                    line2: ""
                }),
                1.42,
                4.22
            );

            masterTl.to(cursorCopy, { x: subEnd.x, y: subEnd.y, duration: 1.42, ease: "power1.inOut" }, 4.22);

            masterTl.call(() => {
                if (subtitleFrame) subtitleFrame.classList.remove("is-active-frame");
            }, null, 5.82);

            // ------------------------------------------------------------
            // ACT 2 (3.15s - 7.36s): Top-Right Cursor ("Thiết kế") drags & drops CTAs
            // ------------------------------------------------------------
            if (ctaPrimaryWrap && ctaSecondaryWrap) {
                masterTl.to(cursorDesign, {
                    x: clampSecX(cta1Rest.x + dx1),
                    y: clampSecY(cta1Rest.y + dy1),
                    opacity: 1,
                    duration: 0.95,
                    ease: "power2.out"
                }, 3.15);

                masterTl.call(() => {
                    cursorDesign.classList.add("is-grabbing");
                    ctaPrimaryWrap.classList.add("is-selected");
                }, null, 4.20);

                masterTl.to(ctaPrimaryWrap, {
                    x: 0,
                    y: 0,
                    opacity: 1,
                    duration: 1.05,
                    ease: "power2.inOut"
                }, 4.35);

                masterTl.to(cursorDesign, {
                    x: cta1Rest.x,
                    y: cta1Rest.y,
                    duration: 1.05,
                    ease: "power2.inOut"
                }, 4.35);

                masterTl.call(() => {
                    cursorDesign.classList.remove("is-grabbing");
                    ctaPrimaryWrap.classList.remove("is-selected");
                }, null, 5.48);

                masterTl.to(cursorDesign, {
                    x: clampSecX(cta2Rest.x + dx2),
                    y: clampSecY(cta2Rest.y + dy2),
                    duration: 0.45,
                    ease: "power2.inOut"
                }, 5.65);

                masterTl.call(() => {
                    cursorDesign.classList.add("is-grabbing");
                    ctaSecondaryWrap.classList.add("is-selected");
                }, null, 6.15);

                masterTl.to(ctaSecondaryWrap, {
                    x: 0,
                    y: 0,
                    opacity: 1,
                    duration: 1.00,
                    ease: "power2.inOut"
                }, 6.28);

                masterTl.to(cursorDesign, {
                    x: cta2Rest.x,
                    y: cta2Rest.y,
                    duration: 1.00,
                    ease: "power2.inOut"
                }, 6.28);

                masterTl.call(() => {
                    cursorDesign.classList.remove("is-grabbing");
                    ctaSecondaryWrap.classList.remove("is-selected");
                }, null, 7.36);
            }

            // ------------------------------------------------------------
            // ACT 3 (5.85s - 11.55s): Bottom-Left ("Bố cục"), Bottom-Right ("Chuyển đổi") & Top-Left ("Biên tập")
            // ------------------------------------------------------------
            const animateNodeDrag = (
                cursorEl,
                idx,
                draftAnchor,
                finalAnchor,
                entryStartAt,
                entryDur,
                fadeInCursor,
                grabAt,
                dragStartAt,
                dragDur,
                releaseAt,
                showVerticalGuide
            ) => {
                const nodeEl = nodes[idx];
                const nodeState = { x: draftPos[idx].x, y: draftPos[idx].y };

                const entryVars = {
                    x: draftAnchor.x,
                    y: draftAnchor.y,
                    duration: entryDur,
                    ease: fadeInCursor ? "power2.out" : "power2.inOut"
                };
                if (fadeInCursor) {
                    entryVars.opacity = 1;
                }
                masterTl.to(cursorEl, entryVars, entryStartAt);

                masterTl.call(() => {
                    cursorEl.classList.add("is-grabbing");
                    selectSingleNode(idx);
                    nodeEl.style.opacity = "1";
                }, null, grabAt);

                masterTl.to(nodeState, {
                    x: finalPos[idx].x,
                    y: finalPos[idx].y,
                    duration: dragDur,
                    ease: "power2.inOut",
                    onUpdate: () => {
                        placeNode(nodeEl, nodeState.x, nodeState.y);
                        updateWires();
                    }
                }, dragStartAt);

                masterTl.to(cursorEl, {
                    x: finalAnchor.x,
                    y: finalAnchor.y,
                    duration: dragDur,
                    ease: "power2.inOut"
                }, dragStartAt);

                const snapAt = dragStartAt + dragDur - 0.14;
                masterTl.call(() => {
                    if (guideH) {
                        guideH.style.top = Math.round(finalPos[idx].y + nodeEl.offsetHeight / 2) + "px";
                        guideH.classList.add("visible");
                    }
                    if (showVerticalGuide && guideV) {
                        guideV.style.left = Math.round(finalPos[idx].x + nodeEl.offsetWidth / 2) + "px";
                        guideV.classList.add("visible");
                    }
                }, null, snapAt);

                masterTl.call(() => {
                    cursorEl.classList.remove("is-grabbing");
                    if (guideH) guideH.classList.remove("visible");
                    if (guideV) guideV.classList.remove("visible");
                }, null, releaseAt);
            };

            // Bottom-Left ("Bố cục"): Node 01 -> Node 02
            animateNodeDrag(cursorLayout, 0, n1DraftAnchor, n1FinalAnchor, 5.85, 0.95, true, 6.86, 6.95, 1.10, 8.18, false);
            animateNodeDrag(cursorLayout, 1, n2DraftAnchor, n2FinalAnchor, 8.32, 0.46, false, 8.82, 8.94, 1.10, 10.18, true);
            masterTl.to(wire12, { opacity: 1, duration: 0.45, ease: "power1.out" }, 9.95);

            // Bottom-Right ("Chuyển đổi"): sweeps in simultaneously for Node 03
            animateNodeDrag(cursorGrowth, 2, n3DraftAnchor, n3FinalAnchor, 7.55, 1.05, true, 8.66, 8.75, 1.15, 10.05, false);
            masterTl.to(wire23, { opacity: 1, duration: 0.45, ease: "power1.out" }, 10.12);

            // Top-Left ("Biên tập") glides leisurely down to Node 02 and types "Chế tác độc bản"
            masterTl.to(cursorCopy, {
                x: n2TypeStart.x,
                y: n2TypeStart.y,
                duration: 0.65,
                ease: "power2.inOut"
            }, 9.65);

            showCaretReady(masterTl, node2Wrap, node2Live, 10.30);

            addTypingStep(
                masterTl,
                node2Wrap,
                node2Live,
                () => ({
                    line1: t("board.n2", "Thiết kế làm riêng"),
                    line2: ""
                }),
                1.05,
                10.45
            );

            masterTl.to(cursorCopy, {
                x: n2TypeEnd.x,
                y: n2TypeEnd.y,
                duration: 1.05,
                ease: "power1.inOut"
            }, 10.45);

            // ------------------------------------------------------------
            // FINALE (11.65s - 12.75s): Clean resting focus & 4-corner exit
            // ------------------------------------------------------------
            masterTl.call(() => {
                selectSingleNode(1);
                if (titleWrap) titleWrap.classList.remove("is-typing");
                if (subtitleWrap) subtitleWrap.classList.remove("is-typing");
                if (node2Wrap) node2Wrap.classList.remove("is-typing");
                updateWires();
            }, null, 11.65);

            masterTl.to(cursorCopy, { x: cornerTL.x, y: cornerTL.y, opacity: 0, duration: 1.00, ease: "power2.inOut" }, 11.75);
            masterTl.to(cursorDesign, { x: cornerTR.x, y: cornerTR.y, opacity: 0, duration: 1.00, ease: "power2.inOut" }, 11.75);
            masterTl.to(cursorLayout, { x: cornerBL.x, y: cornerBL.y, opacity: 0, duration: 1.00, ease: "power2.inOut" }, 11.75);
            masterTl.to(cursorGrowth, { x: cornerBR.x, y: cornerBR.y, opacity: 0, duration: 1.00, ease: "power2.inOut" }, 11.75);

            if (userPaused || !isInViewport || isHoveringCta) {
                masterTl.pause();
            }
        };

        // Interactive Controls
        if (toggleBtn) {
            toggleBtn.addEventListener("click", () => {
                userPaused = !userPaused;
                updateToggleUi();
                syncPlaybackState();
            });
        }

        if (replayBtn) {
            replayBtn.addEventListener("click", () => {
                userPaused = false;
                updateToggleUi();
                if (masterTl) {
                    masterTl.restart(true);
                    masterTl.resume();
                } else {
                    buildFilmTimeline();
                }
            });
        }

        // CTA Hover / Focus Safety Guard so buttons stay stationary and clickable when hovered
        if (ctaGroup) {
            ctaGroup.addEventListener("mouseenter", () => {
                isHoveringCta = true;
                if (ctaPrimaryWrap) gsap.to(ctaPrimaryWrap, { x: 0, y: 0, opacity: 1, duration: 0.2, overwrite: "auto" });
                if (ctaSecondaryWrap) gsap.to(ctaSecondaryWrap, { x: 0, y: 0, opacity: 1, duration: 0.2, overwrite: "auto" });
                syncPlaybackState();
            });
            ctaGroup.addEventListener("mouseleave", () => {
                isHoveringCta = false;
                syncPlaybackState();
            });
            ctaGroup.addEventListener("focusin", () => {
                isHoveringCta = true;
                if (ctaPrimaryWrap) gsap.set(ctaPrimaryWrap, { x: 0, y: 0, opacity: 1 });
                if (ctaSecondaryWrap) gsap.set(ctaSecondaryWrap, { x: 0, y: 0, opacity: 1 });
                syncPlaybackState();
            });
            ctaGroup.addEventListener("focusout", () => {
                isHoveringCta = false;
                syncPlaybackState();
            });
        }

        // Auto-pause when Hero is scrolled out of view
        if ("IntersectionObserver" in window) {
            const heroObserver = new IntersectionObserver((entries) => {
                entries.forEach((entry) => {
                    isInViewport = entry.isIntersecting;
                    syncPlaybackState();
                });
            }, { threshold: 0.15 });
            heroObserver.observe(heroSection);
        }

        // Initial launch + debounced resize + language swap rebuild
        updateToggleUi();
        requestAnimationFrame(buildFilmTimeline);

        window.addEventListener("resize", () => {
            clearTimeout(resizeTimer);
            resizeTimer = setTimeout(buildFilmTimeline, 200);
        }, { passive: true });

        document.addEventListener("landingstudio:langchange", () => {
            updateToggleUi();
            requestAnimationFrame(buildFilmTimeline);
        });

        if (document.fonts && document.fonts.ready) {
            document.fonts.ready.then(() => {
                requestAnimationFrame(buildFilmTimeline);
            });
        }
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initMotion);
    } else {
        initMotion();
    }
})();
