(() => {
    "use strict";

    // Hide Floating Demo Bar automatically when rendered inside a portfolio iframe
    const demoBar = document.getElementById("floating-demo-bar");
    if (demoBar && window.self !== window.top) {
        demoBar.classList.add("hidden");
    }

    if (typeof gsap === "undefined" || typeof ScrollTrigger === "undefined") {
        return;
    }

    gsap.registerPlugin(ScrollTrigger);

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

    if (!prefersReducedMotion && typeof Lenis !== "undefined") {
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

    const initLiveDemoStage = () => {
        const stage = document.getElementById("live-demo-stage");
        const frame = document.getElementById("stage-frame");
        const iframe = document.getElementById("stage-iframe");
        const skeleton = document.getElementById("stage-skeleton");
        const fullscreenLink = document.getElementById("stage-fullscreen-link");
        const demoBtns = document.querySelectorAll("[data-stage-demo]");
        const viewportBtns = document.querySelectorAll("[data-stage-viewport]");

        if (!stage || !frame || !iframe) {
            return;
        }

        let activeSrc = iframe.getAttribute("src") || "";
        let activeViewport = "desktop";
        let skeletonFallbackTimer = null;

        const showSkeleton = () => {
            if (!skeleton) {
                return;
            }
            skeleton.classList.remove("opacity-0", "pointer-events-none");
            if (skeletonFallbackTimer) {
                clearTimeout(skeletonFallbackTimer);
            }
            skeletonFallbackTimer = setTimeout(hideSkeleton, 3500);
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

        const updateDemoButtonStyles = (selectedBtn) => {
            demoBtns.forEach((btn) => {
                const isActive = btn === selectedBtn;
                btn.setAttribute("aria-pressed", isActive ? "true" : "false");
                btn.classList.toggle("bg-[#0C66E4]", isActive);
                btn.classList.toggle("text-white", isActive);
                btn.classList.toggle("text-[#44546F]", !isActive);
                btn.classList.toggle("hover:text-[#172B4D]", !isActive);
            });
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
                frame.classList.remove("max-w-5xl", "aspect-[16/10]", "rounded-[16px]", "border-[#DFE1E6]");
                frame.classList.add(
                    "max-w-[300px]",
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
                    "max-w-[300px]",
                    "sm:max-w-[330px]",
                    "aspect-[390/844]",
                    "rounded-[34px]",
                    "border-[6px]",
                    "border-[#172B4D]"
                );
                frame.classList.add("max-w-5xl", "aspect-[16/10]", "rounded-[16px]", "border-[#DFE1E6]");
            }

            if (typeof frame._rescale === "function") {
                requestAnimationFrame(() => frame._rescale());
            }
        };

        demoBtns.forEach((btn) => {
            btn.addEventListener("click", () => {
                const targetUrl = btn.getAttribute("data-stage-url");
                if (!targetUrl || targetUrl === activeSrc) {
                    return;
                }
                activeSrc = targetUrl;
                updateDemoButtonStyles(btn);
                showSkeleton();
                iframe.setAttribute("src", targetUrl);
                if (fullscreenLink) {
                    fullscreenLink.setAttribute("href", targetUrl);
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

                if (prefersReducedMotion) {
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

    const bindPlanSelection = () => {
        const noteInput = document.getElementById("note");
        const nameInput = document.getElementById("fullName");

        const params = new URLSearchParams(window.location.search);
        const presetNote = params.get("note");
        if (noteInput && presetNote) {
            noteInput.value = presetNote;
        }

        document.querySelectorAll("[data-select-plan]").forEach((btn) => {
            btn.addEventListener("click", () => {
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
                        other.classList.remove("border-[#0C66E4]/50", "bg-[#F4F8FE]/45");
                        other.classList.add("border-[#DFE1E6]", "bg-white");
                        if (otherIcon) {
                            otherIcon.classList.remove("rotate-45", "text-[#0C66E4]");
                        }
                    }
                });

                if (willOpen) {
                    btn.setAttribute("aria-expanded", "true");
                    body.classList.remove("hidden");
                    item.classList.remove("border-[#DFE1E6]", "bg-white");
                    item.classList.add("border-[#0C66E4]/50", "bg-[#F4F8FE]/45");
                    if (icon) {
                        icon.classList.add("rotate-45", "text-[#0C66E4]");
                    }
                }
            });
        });
    };

    const setFinalStatValues = () => {
        document.querySelectorAll(".stat-number").forEach((el) => {
            const target = parseFloat(el.dataset.target || "0");
            const decimals = parseInt(el.dataset.decimals || "0", 10);
            el.textContent = decimals > 0 ? target.toFixed(decimals) : String(Math.round(target));
        });
    };

    const initMotion = () => {
        initScaledIframes();
        initLiveDemoStage();
        initCareBillingToggle();
        bindPlanSelection();
        bindLeadForm();
        initFaqAccordion();

        if (prefersReducedMotion) {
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

            // Chapter 02: Editorial Phone Scrollytelling + Vertical Progress Rail
            const ch2Grid = document.getElementById("chapter-2-grid");
            const ch2Progress = document.getElementById("ch2-progress-line");
            if (ch2Grid && ch2Progress) {
                gsap.fromTo(
                    ch2Progress,
                    { scaleY: 0 },
                    {
                        scaleY: 1,
                        ease: "none",
                        scrollTrigger: {
                            trigger: ch2Grid,
                            start: "top 65%",
                            end: "bottom 65%",
                            scrub: true
                        }
                    }
                );
            }

            const stagePanels = gsap.utils.toArray("[data-stage-panel]");
            const stageFloats = gsap.utils.toArray("[data-stage-float]");
            const stageBeats = gsap.utils.toArray("[data-stage-beat]");
            const stageDots = gsap.utils.toArray("[data-stage-dot]");
            const ch2ZaloToast = document.getElementById("ch2-zalo-toast");
            const ch2BtnHighlight = document.getElementById("ch2-btn-highlight");
            if (stagePanels.length > 0 && stageBeats.length > 0) {
                let currentStage = -1;

                const activateStage = (idx) => {
                    if (idx === currentStage) {
                        return;
                    }
                    currentStage = idx;

                    stagePanels.forEach((panel, pIdx) => {
                        const isActive = pIdx === idx;
                        panel.classList.toggle("pointer-events-none", !isActive);
                        gsap.to(panel, {
                            opacity: isActive ? 1 : 0,
                            y: isActive ? 0 : 18,
                            scale: isActive ? 1 : 0.97,
                            duration: 0.5,
                            ease: "power3.out",
                            overwrite: "auto"
                        });
                    });

                    stageFloats.forEach((badge) => {
                        const floatIdx = Number(badge.getAttribute("data-stage-float"));
                        const isActive = floatIdx === idx;
                        gsap.to(badge, {
                            opacity: isActive ? 1 : 0,
                            y: isActive ? 0 : 14,
                            scale: isActive ? 1 : 0.94,
                            duration: isActive ? 0.52 : 0.3,
                            delay: isActive ? 0.12 : 0,
                            ease: isActive ? "back.out(1.4)" : "power2.out",
                            overwrite: "auto"
                        });
                    });

                    if (ch2ZaloToast && idx === 2) {
                        gsap.fromTo(
                            ch2ZaloToast,
                            { y: -14, opacity: 0 },
                            { y: 0, opacity: 1, duration: 0.5, delay: 0.14, ease: "power3.out", overwrite: "auto" }
                        );
                    }

                    if (ch2BtnHighlight && idx === 1) {
                        gsap.fromTo(
                            ch2BtnHighlight,
                            { scale: 0.95 },
                            { scale: 1, duration: 0.45, delay: 0.16, ease: "power2.out", overwrite: "auto" }
                        );
                    }

                    stageBeats.forEach((beat, bIdx) => {
                        const isActive = bIdx === idx;
                        beat.classList.toggle("border-[#0C66E4]", isActive);
                        beat.classList.toggle("bg-white", isActive);
                        beat.classList.toggle("shadow-[0_14px_34px_rgba(12,102,228,0.10)]", isActive);
                        beat.classList.toggle("border-[#DFE1E6]", !isActive);
                        beat.classList.toggle("bg-[#F7F8F9]/75", !isActive);
                        gsap.to(beat, {
                            opacity: isActive ? 1 : 0.6,
                            duration: 0.35,
                            ease: "power2.out",
                            overwrite: "auto"
                        });
                    });

                    stageDots.forEach((dot, dIdx) => {
                        const isActive = dIdx === idx;
                        dot.setAttribute("aria-pressed", isActive ? "true" : "false");
                        dot.classList.toggle("bg-[#0C66E4]", isActive);
                        dot.classList.toggle("text-white", isActive);
                        dot.classList.toggle("shadow-xs", isActive);
                        dot.classList.toggle("bg-white", !isActive);
                        dot.classList.toggle("text-[#44546F]", !isActive);
                    });
                };

                activateStage(0);

                stageBeats.forEach((beat, idx) => {
                    beat.addEventListener("click", () => {
                        activateStage(idx);
                    });

                    ScrollTrigger.create({
                        trigger: beat,
                        start: "top 58%",
                        end: "bottom 42%",
                        onEnter: () => activateStage(idx),
                        onEnterBack: () => activateStage(idx)
                    });
                });

                stageDots.forEach((dot, idx) => {
                    dot.addEventListener("click", () => {
                        activateStage(idx);
                        if (window.lenis && stageBeats[idx]) {
                            window.lenis.scrollTo(stageBeats[idx], { offset: -120 });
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

        // Desktop-only choreographed Hero Canvas ("video-like" drag, dashed marquee & typing) + demo parallax
        mm.add("(min-width: 768px) and (prefers-reduced-motion: no-preference)", () => {
            const cleanups = [];

            const stage = document.getElementById("hero-canvas-stage");
            const cursor1 = document.getElementById("actor-cursor-1");
            const cursor2 = document.getElementById("actor-cursor-2");
            const slot1 = document.getElementById("canvas-slot-1");
            const slot2 = document.getElementById("canvas-slot-2");
            const slot3 = document.getElementById("canvas-slot-3");
            const card1 = document.getElementById("canvas-card-1");
            const card2 = document.getElementById("canvas-card-2");
            const card3 = document.getElementById("canvas-card-3");
            const marquee1 = document.getElementById("canvas-marquee-1");
            const marquee2 = document.getElementById("canvas-marquee-2");
            const marquee3 = document.getElementById("canvas-marquee-3");
            const arrow1 = document.getElementById("canvas-arrow-1");
            const arrow2 = document.getElementById("canvas-arrow-2");
            const typedTitle = document.getElementById("canvas-typed-title");
            const typedCaret = document.getElementById("canvas-typed-caret");
            const zaloPing = document.getElementById("canvas-zalo-ping");

            if (stage && cursor1 && cursor2 && slot1 && slot2 && slot3 && card1 && card2 && card3) {
                if (typedTitle) {
                    typedTitle.dataset.fullText = typedTitle.textContent.trim();
                }

                const onLangChange = () => {
                    if (typedTitle) {
                        typedTitle.dataset.fullText = typedTitle.textContent.trim();
                    }
                };
                document.addEventListener("landingstudio:langchange", onLangChange);
                cleanups.push(() => document.removeEventListener("landingstudio:langchange", onLangChange));

                const rel = (el, fx, fy, ox, oy) => {
                    const s = stage.getBoundingClientRect();
                    const r = el.getBoundingClientRect();
                    return {
                        x: r.left - s.left + r.width * fx + (ox || 0),
                        y: r.top - s.top + r.height * fy + (oy || 0)
                    };
                };

                const resetElements = () => {
                    gsap.set(card1, { opacity: 0, scale: 0.94 });
                    gsap.set(card2, { opacity: 0, x: 26, y: -22 });
                    gsap.set(card3, { opacity: 0, scale: 0.95 });
                    if (arrow1) gsap.set(arrow1, { opacity: 0, scaleX: 0.4, transformOrigin: "left center" });
                    if (arrow2) gsap.set(arrow2, { opacity: 0, scaleX: 0.4, transformOrigin: "left center" });
                    if (marquee1) gsap.set(marquee1, { width: "0%", height: "0%", opacity: 0 });
                    if (marquee2) gsap.set(marquee2, { opacity: 0 });
                    if (marquee3) gsap.set(marquee3, { width: "0%", height: "0%", opacity: 0 });
                    if (zaloPing) gsap.set(zaloPing, { opacity: 0, scale: 0.6 });
                    if (typedTitle) typedTitle.textContent = "";
                    if (typedCaret) gsap.set(typedCaret, { opacity: 0 });
                };

                resetElements();

                const typingState = { progress: 0 };
                const tl = gsap.timeline({
                    repeat: -1,
                    repeatDelay: 2.4,
                    delay: 0.5,
                    onRepeat: () => {
                        resetElements();
                        tl.invalidate();
                    }
                });

                // Scene 1: Cursor 1 moves to Slot 1 and drags a running dashed marquee box
                tl.set(cursor1, {
                    x: () => rel(slot1, 0.0, 0.0, -14, -18).x,
                    y: () => rel(slot1, 0.0, 0.0, -14, -18).y,
                    opacity: 0
                })
                .set(cursor2, {
                    x: () => rel(slot3, 0.85, 0.95, 0, 14).x,
                    y: () => rel(slot3, 0.85, 0.95, 0, 14).y,
                    opacity: 0
                })
                .to(cursor1, { opacity: 1, duration: 0.3, ease: "power2.out" })
                .to(cursor1, {
                    x: () => rel(slot1, 0.04, 0.06).x,
                    y: () => rel(slot1, 0.04, 0.06).y,
                    duration: 0.45,
                    ease: "power2.inOut"
                })
                .set(marquee1, { opacity: 1 })
                .to(cursor1, {
                    x: () => rel(slot1, 0.96, 0.94).x,
                    y: () => rel(slot1, 0.96, 0.94).y,
                    duration: 0.75,
                    ease: "power2.inOut"
                }, "drag1")
                .to(marquee1, {
                    width: "100%",
                    height: "100%",
                    duration: 0.75,
                    ease: "power2.inOut"
                }, "drag1")
                .to(card1, { opacity: 1, scale: 1, duration: 0.35, ease: "power2.out" })
                .to(marquee1, { opacity: 0, duration: 0.25 }, "-=0.1")

                // Scene 2: Arrow 1 draws in, Cursor 1 drags Card 2 into Slot 2 & types heading
                .to(arrow1, { opacity: 1, scaleX: 1, duration: 0.35, ease: "power2.out" }, "-=0.1")
                .to(cursor1, {
                    x: () => rel(slot2, 0.5, 0.2, 26, -22).x,
                    y: () => rel(slot2, 0.5, 0.2, 26, -22).y,
                    duration: 0.5,
                    ease: "power2.inOut"
                })
                .to([card2, marquee2], { opacity: 1, duration: 0.25 })
                .to(cursor1, {
                    x: () => rel(slot2, 0.5, 0.2).x,
                    y: () => rel(slot2, 0.5, 0.2).y,
                    duration: 0.65,
                    ease: "power3.out"
                }, "drag2")
                .to(card2, {
                    x: 0,
                    y: 0,
                    duration: 0.65,
                    ease: "power3.out"
                }, "drag2")
                .to(marquee2, { opacity: 0, duration: 0.25 })
                .set(typedCaret, { opacity: 1 })
                .fromTo(typingState, { progress: 0 }, {
                    progress: 1,
                    duration: 0.85,
                    ease: "none",
                    onUpdate: () => {
                        if (!typedTitle) return;
                        const full = typedTitle.dataset.fullText || "";
                        const count = Math.round(typingState.progress * full.length);
                        typedTitle.textContent = full.slice(0, count);
                    }
                })
                .to(typedCaret, { opacity: 0, duration: 0.2 })
                .to(cursor1, {
                    x: () => rel(slot1, 0.1, 1.0, 0, 12).x,
                    y: () => rel(slot1, 0.1, 1.0, 0, 12).y,
                    duration: 0.45,
                    ease: "power2.out"
                })

                // Scene 3: Cursor 2 drags running dashed box around Slot 3 & triggers Zalo +1
                .to(arrow2, { opacity: 1, scaleX: 1, duration: 0.35, ease: "power2.out" }, "-=0.25")
                .to(cursor2, {
                    opacity: 1,
                    x: () => rel(slot3, 0.04, 0.06).x,
                    y: () => rel(slot3, 0.04, 0.06).y,
                    duration: 0.5,
                    ease: "power2.inOut"
                })
                .set(marquee3, { opacity: 1 })
                .to(cursor2, {
                    x: () => rel(slot3, 0.96, 0.94).x,
                    y: () => rel(slot3, 0.96, 0.94).y,
                    duration: 0.75,
                    ease: "power2.inOut"
                }, "drag3")
                .to(marquee3, {
                    width: "100%",
                    height: "100%",
                    duration: 0.75,
                    ease: "power2.inOut"
                }, "drag3")
                .to(card3, { opacity: 1, scale: 1, duration: 0.35, ease: "power2.out" })
                .to(zaloPing, { opacity: 1, scale: 1, duration: 0.35, ease: "back.out(2)" }, "-=0.2")
                .to(marquee3, { opacity: 0, duration: 0.25 })
                .to(cursor2, {
                    x: () => rel(slot3, 0.78, 1.0, 0, 12).x,
                    y: () => rel(slot3, 0.78, 1.0, 0, 12).y,
                    duration: 0.45,
                    ease: "power2.out"
                });

                cleanups.push(() => {
                    tl.kill();
                    gsap.set([card1, card2, card3], { clearProps: "all", opacity: 1 });
                    if (arrow1) gsap.set(arrow1, { clearProps: "all", opacity: 1 });
                    if (arrow2) gsap.set(arrow2, { clearProps: "all", opacity: 1 });
                    if (marquee1) gsap.set(marquee1, { opacity: 0 });
                    if (marquee2) gsap.set(marquee2, { opacity: 0 });
                    if (marquee3) gsap.set(marquee3, { opacity: 0 });
                    if (zaloPing) gsap.set(zaloPing, { clearProps: "all", opacity: 1 });
                    if (typedTitle && typedTitle.dataset.fullText) {
                        typedTitle.textContent = typedTitle.dataset.fullText;
                    }
                    if (typedCaret) gsap.set(typedCaret, { opacity: 0 });
                });
            }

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

            return () => cleanups.forEach((fn) => fn());
        });
    };

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initMotion);
    } else {
        initMotion();
    }
})();
