(() => {
    "use strict";

    // Hide Floating Demo Bar & Floating Zalo Pill automatically when rendered inside a portfolio iframe
    const demoBar = document.getElementById("floating-demo-bar");
    const floatingZalo = document.getElementById("floating-zalo-btn");
    if (window.self !== window.top) {
        if (demoBar) demoBar.classList.add("hidden");
        if (floatingZalo) floatingZalo.classList.add("hidden");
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

    const isTouchDevice =
        window.matchMedia &&
        window.matchMedia("(pointer: coarse)").matches;

    if (!prefersReducedMotion && !isTouchDevice && typeof Lenis !== "undefined" && hasGsap) {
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

    window.lsScrollTo = (target) => {
        if (window.lenis && typeof window.lenis.scrollTo === "function") {
            window.lenis.scrollTo(target);
        }
    };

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
                window.lenis.scrollTo("#lead-capture-form");
            }
            if (nameInput && !isTouchDevice) {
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
        const nameInput = document.getElementById("fullName");
        const phoneInput = document.getElementById("phone");
        const nameErrorEl = document.getElementById("fullName-error");
        const phoneErrorEl = document.getElementById("phone-error");
        const endpoint = form.dataset.endpoint;

        if (!endpoint) {
            return;
        }

        const vnPhoneRegex = /^(0|\+84|84)(3|5|7|8|9)[0-9]{8}$/;

        const setFieldError = (inputEl, errorEl, message) => {
            if (inputEl) {
                inputEl.classList.toggle("border-rose-500", Boolean(message));
                inputEl.classList.toggle("border-[#DFE1E6]", !message);
                inputEl.setAttribute("aria-invalid", message ? "true" : "false");
            }
            if (errorEl) {
                errorEl.textContent = message || "";
                errorEl.classList.toggle("hidden", !message);
            }
        };

        if (nameInput) {
            nameInput.addEventListener("input", () => setFieldError(nameInput, nameErrorEl, ""));
        }
        if (phoneInput) {
            phoneInput.addEventListener("input", () => setFieldError(phoneInput, phoneErrorEl, ""));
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

            const rawName = ((nameInput || {}).value || "").trim();
            const rawPhone = ((phoneInput || {}).value || "").trim();
            const cleanedPhone = rawPhone.replace(/[\s.-]+/g, "");

            let firstInvalid = null;
            if (rawName.length < 2) {
                setFieldError(nameInput, nameErrorEl, t("form.errName", "Vui lòng nhập họ và tên (tối thiểu 2 ký tự)."));
                firstInvalid = firstInvalid || nameInput;
            } else {
                setFieldError(nameInput, nameErrorEl, "");
            }

            if (!vnPhoneRegex.test(cleanedPhone)) {
                setFieldError(phoneInput, phoneErrorEl, t("form.errPhone", "Số điện thoại chưa đúng định dạng Việt Nam (10 số, bắt đầu bằng 03, 05, 07, 08, 09)."));
                firstInvalid = firstInvalid || phoneInput;
            } else {
                setFieldError(phoneInput, phoneErrorEl, "");
            }

            if (firstInvalid) {
                if (feedbackEl) {
                    feedbackEl.classList.add("hidden");
                }
                firstInvalid.focus({ preventScroll: false });
                return;
            }

            const params = new URLSearchParams(window.location.search);
            const trackerAttr = (window.LandingStudioTracker && typeof window.LandingStudioTracker.getAttribution === "function")
                ? window.LandingStudioTracker.getAttribution()
                : null;
            const payload = {
                website_url: (document.getElementById("website_url") || {}).value || "",
                fullName: rawName,
                phone: cleanedPhone,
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

    const initImageLightbox = () => {
        const modal = document.getElementById("image-lightbox-modal");
        const img = document.getElementById("lightbox-img");
        const closeBtn = document.getElementById("lightbox-close-btn");
        if (!modal || !img) {
            return;
        }

        const closeModal = () => {
            modal.classList.add("hidden");
            modal.classList.remove("flex");
            document.body.style.overflow = "";
            if (window.lenis && typeof window.lenis.start === "function") {
                window.lenis.start();
            }
        };

        document.addEventListener("click", (event) => {
            const trigger = event.target.closest("[data-lightbox-src]");
            if (!trigger) return;
            const src = trigger.getAttribute("data-lightbox-src");
            const alt = trigger.getAttribute("data-lightbox-alt") || "";
            if (!src) return;
            img.src = src;
            img.alt = alt;
            modal.classList.remove("hidden");
            modal.classList.add("flex");
            document.body.style.overflow = "hidden";
            if (window.lenis && typeof window.lenis.stop === "function") {
                window.lenis.stop();
            }
        });

        if (closeBtn) {
            closeBtn.addEventListener("click", closeModal);
        }
        modal.addEventListener("click", (event) => {
            if (event.target === modal) {
                closeModal();
            }
        });
        document.addEventListener("keydown", (event) => {
            if (event.key === "Escape" && !modal.classList.contains("hidden")) {
                closeModal();
            }
        });
    };

    const initMobileStickyBar = () => {
        const bar = document.getElementById("mobile-sticky-bar");
        const heroSection = document.getElementById("hero-section");
        const formSection = document.getElementById("register-form");
        if (!bar || !formSection || !("IntersectionObserver" in window)) {
            return;
        }
        if (window.self !== window.top) {
            return;
        }

        let heroVisible = Boolean(heroSection);
        let formVisible = false;

        const syncBar = () => {
            const hide = heroVisible || formVisible;
            bar.classList.toggle("translate-y-full", hide);
            bar.classList.toggle("opacity-0", hide);
            bar.classList.toggle("pointer-events-none", hide);
        };

        const observer = new IntersectionObserver((entries) => {
            entries.forEach((entry) => {
                if (heroSection && entry.target === heroSection) {
                    heroVisible = entry.isIntersecting;
                } else if (entry.target === formSection) {
                    formVisible = entry.isIntersecting;
                }
            });
            syncBar();
        }, { threshold: 0.12 });

        if (heroSection) {
            observer.observe(heroSection);
        }
        observer.observe(formSection);
        syncBar();
    };

    const initMobileCarousels = () => {
        const carousels = document.querySelectorAll("[data-mobile-carousel]");
        if (carousels.length === 0) {
            return;
        }

        carousels.forEach((container) => {
            const cards = Array.from(container.children).filter((el) => el.tagName === "ARTICLE");
            if (cards.length < 2) {
                return;
            }

            const parent = container.parentElement;
            const dotsHost = parent ? parent.querySelector("[data-carousel-dots]") : null;
            let dotButtons = [];

            const updateActiveDot = () => {
                if (dotButtons.length === 0) {
                    return;
                }
                const center = container.scrollLeft + container.clientWidth / 2;
                let closestIdx = 0;
                let closestDist = Infinity;
                cards.forEach((card, idx) => {
                    const cardCenter = card.offsetLeft + card.offsetWidth / 2;
                    const dist = Math.abs(cardCenter - center);
                    if (dist < closestDist) {
                        closestDist = dist;
                        closestIdx = idx;
                    }
                });
                dotButtons.forEach((btn, idx) => {
                    btn.classList.toggle("is-active", idx === closestIdx);
                });
            };

            if (dotsHost) {
                dotsHost.innerHTML = "";
                dotButtons = cards.map((card, idx) => {
                    const dot = document.createElement("button");
                    dot.type = "button";
                    dot.className = "carousel-dot" + (idx === 0 ? " is-active" : "");
                    dot.setAttribute("tabindex", "-1");
                    dot.addEventListener("click", () => {
                        const targetLeft = card.offsetLeft - (container.clientWidth - card.offsetWidth) / 2;
                        container.scrollTo({ left: Math.max(0, targetLeft), behavior: "smooth" });
                    });
                    dotsHost.appendChild(dot);
                    return dot;
                });
            }

            let ticking = false;
            container.addEventListener("scroll", () => {
                if (ticking) return;
                ticking = true;
                requestAnimationFrame(() => {
                    updateActiveDot();
                    ticking = false;
                });
            }, { passive: true });

            if (window.innerWidth < 1024) {
                const featuredCard = cards.find((c) => c.getAttribute("data-featured") === "true");
                if (featuredCard) {
                    requestAnimationFrame(() => {
                        const targetLeft = featuredCard.offsetLeft - (container.clientWidth - featuredCard.offsetWidth) / 2;
                        container.scrollLeft = Math.max(0, targetLeft);
                        updateActiveDot();
                    });
                } else {
                    updateActiveDot();
                }
            }
        });
    };

    const initMotion = () => {
        initMobileNav();
        initImageLightbox();
        initMobileStickyBar();
        initMobileCarousels();
        initScaledIframes();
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
            const isMobileCarouselViewport = window.innerWidth < 1024;
            const scrollCards = gsap.utils.toArray(".scroll-card").filter((el) => {
                if (isMobileCarouselViewport && el.closest("[data-mobile-carousel]")) {
                    return false;
                }
                return true;
            });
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
                    { x: 12, y: 10 },
                    { x: Math.max(12, Math.round((bw - nodes[1].offsetWidth) / 2)), y: 68 },
                    { x: Math.max(12, bw - nodes[2].offsetWidth - 12), y: 126 }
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
            const isStackedMobile = window.innerWidth < 640;
            finalPos.forEach((pos, idx) => {
                if (isStackedMobile) {
                    nodes[idx].style.left = "";
                    nodes[idx].style.top = "";
                } else {
                    placeNode(nodes[idx], pos.x, pos.y);
                }
                nodes[idx].style.opacity = "1";
                nodes[idx].classList.toggle("is-selected", idx === 1);
                nodes[idx].classList.toggle("bg-blue-50/45", idx === 1);
                nodes[idx].classList.toggle("bg-white", idx !== 1);
            });
            if (!isStackedMobile) {
                updateWires();
                wire12.style.opacity = "1";
                wire23.style.opacity = "1";
            }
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
            if (secRect.width < 640) {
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
                // Keep Hero headline, subtitle, and CTAs 100% readable & clickable at 0.00s
                if (titleWrap) titleWrap.classList.remove("is-typing");
                if (titleLive) titleLive.innerHTML = "";
                if (subtitleWrap) subtitleWrap.classList.remove("is-typing");
                if (subtitleLive) subtitleLive.innerHTML = "";
                if (headlineFrame) headlineFrame.classList.remove("is-active-frame");
                if (subtitleFrame) subtitleFrame.classList.remove("is-active-frame");
                if (ctaPrimaryWrap) {
                    ctaPrimaryWrap.classList.remove("is-selected");
                    gsap.set(ctaPrimaryWrap, { x: 0, y: 0, opacity: 1 });
                }
                if (ctaSecondaryWrap) {
                    ctaSecondaryWrap.classList.remove("is-selected");
                    gsap.set(ctaSecondaryWrap, { x: 0, y: 0, opacity: 1 });
                }

                if (node2Wrap) node2Wrap.classList.add("is-typing");
                if (node2Live) node2Live.innerHTML = "";

                nodes.forEach((n, idx) => {
                    placeNode(n, draftPos[idx].x, draftPos[idx].y);
                    n.style.opacity = "0.55";
                    n.classList.remove("is-selected", "bg-blue-50/45");
                    n.classList.add("bg-white");
                });
                wire12.style.opacity = "0";
                wire23.style.opacity = "0";
                if (guideH) guideH.classList.remove("visible");
                if (guideV) guideV.classList.remove("visible");
                updateWires();

                allCursors.forEach((c) => c.classList.remove("is-grabbing"));
                gsap.set(cursorCopy, { x: cornerBL.x, y: boardOffY + 18, opacity: 0 });
                gsap.set(cursorDesign, { x: cornerTR.x, y: cornerTR.y, opacity: 0 });
                gsap.set(cursorLayout, { x: cornerBL.x, y: cornerBL.y, opacity: 0 });
                gsap.set(cursorGrowth, { x: cornerBR.x, y: cornerBR.y, opacity: 0 });
                if (progressBar) gsap.set(progressBar, { scaleX: 0 });
            };

            masterTl = gsap.timeline({
                repeat: -1,
                repeatDelay: 4.5,
                onStart: resetFrameZero,
                onRepeat: resetFrameZero
            });

            // Smooth progress bar across the 6.80s artboard timelapse
            if (progressBar) {
                masterTl.to(progressBar, { scaleX: 1, duration: 6.80, ease: "none" }, 0);
            }

            // Animate ONLY inside the artboard so Hero headline & CTAs stay untouched and clickable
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
            animateNodeDrag(cursorLayout, 0, n1DraftAnchor, n1FinalAnchor, 0.15, 0.70, true, 0.90, 0.98, 0.95, 2.02, false);
            animateNodeDrag(cursorLayout, 1, n2DraftAnchor, n2FinalAnchor, 2.15, 0.40, false, 2.60, 2.68, 0.95, 3.74, true);
            masterTl.to(wire12, { opacity: 1, duration: 0.40, ease: "power1.out" }, 3.55);

            // Bottom-Right ("Chuyển đổi"): Node 03
            animateNodeDrag(cursorGrowth, 2, n3DraftAnchor, n3FinalAnchor, 1.45, 0.85, true, 2.38, 2.48, 1.00, 3.60, false);
            masterTl.to(wire23, { opacity: 1, duration: 0.40, ease: "power1.out" }, 3.72);

            // Copywriter cursor types inside Node 02 only
            masterTl.to(cursorCopy, {
                x: n2TypeStart.x,
                y: n2TypeStart.y,
                opacity: 1,
                duration: 0.70,
                ease: "power2.out"
            }, 3.65);

            showCaretReady(masterTl, node2Wrap, node2Live, 4.35);

            addTypingStep(
                masterTl,
                node2Wrap,
                node2Live,
                () => ({
                    line1: t("board.n2", "Thiết kế làm riêng"),
                    line2: ""
                }),
                1.00,
                4.45
            );

            masterTl.to(cursorCopy, {
                x: n2TypeEnd.x,
                y: n2TypeEnd.y,
                duration: 1.00,
                ease: "power1.inOut"
            }, 4.45);

            // Clean resting state & exit
            masterTl.call(() => {
                selectSingleNode(1);
                if (node2Wrap) node2Wrap.classList.remove("is-typing");
                updateWires();
            }, null, 5.70);

            masterTl.to(cursorCopy, { x: cornerBL.x, y: boardOffY + 18, opacity: 0, duration: 0.90, ease: "power2.inOut" }, 5.85);
            masterTl.to(cursorLayout, { x: cornerBL.x, y: cornerBL.y, opacity: 0, duration: 0.90, ease: "power2.inOut" }, 5.85);
            masterTl.to(cursorGrowth, { x: cornerBR.x, y: cornerBR.y, opacity: 0, duration: 0.90, ease: "power2.inOut" }, 5.85);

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
