(function (global) {
    "use strict";

    var app = (global.ToHienApp = global.ToHienApp || {});

    function wrapScrubWords(el) {
        if (!el || el.dataset.wrapped === "true") {
            return;
        }
        var raw = el.textContent.trim();
        var words = raw.split(/\s+/);
        el.innerHTML = words
            .map(function (w) {
                return '<span class="scrub-word">' + w + "</span>";
            })
            .join(" ");
        el.dataset.wrapped = "true";
    }

    app.scrollToTarget = function (selectorOrEl) {
        var el = typeof selectorOrEl === "string" ? document.querySelector(selectorOrEl) : selectorOrEl;
        if (!el) {
            return;
        }
        if (app.lenis && typeof app.lenis.scrollTo === "function") {
            app.lenis.scrollTo(el, { offset: 0, duration: 1.05 });
        } else {
            el.scrollIntoView({ behavior: "smooth" });
        }
    };

    app.initMotion = function () {
        var reducedMotion = global.matchMedia("(prefers-reduced-motion: reduce)").matches;
        var hasLenis = typeof global.Lenis === "function";
        var hasGsap = typeof global.gsap !== "undefined" && typeof global.ScrollTrigger !== "undefined";

        // 1. Lenis + ScrollTrigger 1:1 RAF sync
        if (hasLenis && !reducedMotion) {
            var lenis = new global.Lenis({
                duration: 1.1,
                easing: function (t) {
                    return Math.min(1, 1.001 - Math.pow(2, -10 * t));
                },
                smoothWheel: true,
                touchMultiplier: 1.4
            });
            app.lenis = lenis;

            if (hasGsap) {
                lenis.on("scroll", global.ScrollTrigger.update);
                global.gsap.ticker.add(function (time) {
                    lenis.raf(time * 1000);
                });
                global.gsap.ticker.lagSmoothing(0);
            } else {
                function raf(time) {
                    lenis.raf(time);
                    global.requestAnimationFrame(raf);
                }
                global.requestAnimationFrame(raf);
            }
        }

        // 2. 3-Zone Adaptive Header (Video Transparent -> Light Gallery -> Dark Obsidian Section)
        var nav = document.getElementById("site-nav");
        var runwayEl = document.getElementById("runway-stage");
        var darkSections = document.querySelectorAll("[data-dark-section]");

        function updateHeaderContrast() {
            if (!nav || !runwayEl) {
                return;
            }
            var probeY = 44;
            var overDark = false;
            for (var i = 0; i < darkSections.length; i++) {
                var darkRect = darkSections[i].getBoundingClientRect();
                if (darkRect.top <= probeY && darkRect.bottom >= probeY) {
                    overDark = true;
                    break;
                }
            }

            if (overDark) {
                nav.classList.remove("nav-on-light");
                nav.classList.add("nav-on-dark");
                return;
            }

            nav.classList.remove("nav-on-dark");
            var runwayRect = runwayEl.getBoundingClientRect();
            nav.classList.toggle("nav-on-light", runwayRect.top <= 48);
        }

        global.addEventListener("scroll", updateHeaderContrast, { passive: true });
        global.addEventListener("resize", updateHeaderContrast, { passive: true });
        updateHeaderContrast();

        // 3. Mobile Nav Drawer & Anchor Smooth Scroll
        var menuBtn = document.getElementById("mobile-menu-btn");
        var closeBtn = document.getElementById("mobile-close-btn");
        var mobileDrawer = document.getElementById("mobile-nav-drawer");

        function toggleMobileMenu(open) {
            if (!mobileDrawer) {
                return;
            }
            mobileDrawer.classList.toggle("is-open", open);
            mobileDrawer.setAttribute("aria-hidden", open ? "false" : "true");
            if (menuBtn) {
                menuBtn.setAttribute("aria-expanded", open ? "true" : "false");
            }
            if (app.lenis) {
                if (open) {
                    app.lenis.stop();
                } else {
                    app.lenis.start();
                }
            }
        }

        if (menuBtn) {
            menuBtn.addEventListener("click", function () {
                var willOpen = mobileDrawer && !mobileDrawer.classList.contains("is-open");
                toggleMobileMenu(Boolean(willOpen));
            });
        }
        if (closeBtn) {
            closeBtn.addEventListener("click", function () {
                toggleMobileMenu(false);
            });
        }
        document.querySelectorAll("[data-mobile-nav-link]").forEach(function (link) {
            link.addEventListener("click", function () {
                toggleMobileMenu(false);
            });
        });

        document.querySelectorAll('a[href^="#"]').forEach(function (anchor) {
            anchor.addEventListener("click", function (e) {
                var id = anchor.getAttribute("href");
                if (!id || id === "#") {
                    return;
                }
                var target = document.querySelector(id);
                if (target) {
                    e.preventDefault();
                    app.scrollToTarget(target);
                }
            });
        });

        var enterRunwayBtn = document.getElementById("enter-runway-btn");
        if (enterRunwayBtn) {
            enterRunwayBtn.addEventListener("click", function () {
                app.scrollToTarget("#runway-stage");
            });
        }

        // 3b. Opening Video Ready Fade-in & Audio Control
        var heroVideo = document.getElementById("opening-hero-video");
        var soundBtn = document.getElementById("video-sound-btn");
        var soundLabel = document.getElementById("video-sound-label");
        var soundBars = document.querySelectorAll("#video-sound-icon span");
        var openingSection = document.getElementById("opening-scene");
        var userWantsSound = true;
        var userManuallyMuted = false;

        if (heroVideo && !reducedMotion) {
            var markVideoReady = function () {
                heroVideo.classList.add("is-ready");
            };
            if (heroVideo.readyState >= 2) {
                markVideoReady();
            } else {
                heroVideo.addEventListener("loadeddata", markVideoReady, { once: true });
                heroVideo.addEventListener("canplay", markVideoReady, { once: true });
            }
        }

        function renderSoundUi(isUnmuted) {
            if (soundBtn) {
                soundBtn.setAttribute("aria-pressed", isUnmuted ? "true" : "false");
            }
            if (soundLabel) {
                soundLabel.textContent = isUnmuted ? "Tắt tiếng" : "Bật tiếng";
            }
            soundBars.forEach(function (bar, i) {
                bar.style.opacity = isUnmuted ? "1" : "0.5";
                bar.style.height = isUnmuted ? (i === 1 ? "12px" : "8px") : (i === 1 ? "10px" : "6px");
            });
        }

        function isOpeningVisible() {
            if (!openingSection) {
                return true;
            }
            var rect = openingSection.getBoundingClientRect();
            return rect.bottom > 80;
        }

        function tryEnableSound() {
            if (!heroVideo || userManuallyMuted || !userWantsSound || !isOpeningVisible()) {
                return;
            }
            heroVideo.muted = false;
            var playRes = heroVideo.play();
            if (playRes && typeof playRes.then === "function") {
                playRes
                    .then(function () {
                        renderSoundUi(true);
                    })
                    .catch(function () {
                        heroVideo.muted = true;
                        heroVideo.play().catch(function () {});
                        renderSoundUi(false);
                    });
            } else {
                renderSoundUi(!heroVideo.muted);
            }
        }

        if (heroVideo) {
            tryEnableSound();

            if (soundBtn) {
                soundBtn.addEventListener("click", function (e) {
                    e.stopPropagation();
                    if (heroVideo.muted) {
                        userManuallyMuted = false;
                        userWantsSound = true;
                        heroVideo.muted = false;
                        heroVideo.play().catch(function () {});
                        renderSoundUi(true);
                    } else {
                        userManuallyMuted = true;
                        userWantsSound = false;
                        heroVideo.muted = true;
                        renderSoundUi(false);
                    }
                });
            }

            if (openingSection) {
                openingSection.addEventListener("click", function (e) {
                    if (e.target.closest("#enter-runway-btn") || e.target.closest("#video-sound-btn")) {
                        return;
                    }
                    if (heroVideo.muted && !userManuallyMuted) {
                        tryEnableSound();
                    }
                });
            }

            // Automatically unmute on very first pointer gesture on page if still on hero
            var unlockOnGesture = function (e) {
                if (e && e.target && e.target.closest && e.target.closest("#video-sound-btn")) {
                    global.removeEventListener("pointerdown", unlockOnGesture);
                    global.removeEventListener("keydown", unlockOnGesture);
                    return;
                }
                if (heroVideo.muted && userWantsSound && !userManuallyMuted && isOpeningVisible()) {
                    tryEnableSound();
                }
                global.removeEventListener("pointerdown", unlockOnGesture);
                global.removeEventListener("keydown", unlockOnGesture);
            };
            global.addEventListener("pointerdown", unlockOnGesture, { passive: true });
            global.addEventListener("keydown", unlockOnGesture, { passive: true });

            // Pause audio gently when scrolled down out of #opening-scene
            global.addEventListener(
                "scroll",
                function () {
                    if (!heroVideo) {
                        return;
                    }
                    if (!isOpeningVisible() && !heroVideo.muted) {
                        heroVideo.muted = true;
                        renderSoundUi(false);
                    } else if (isOpeningVisible() && userWantsSound && !userManuallyMuted && heroVideo.muted) {
                        tryEnableSound();
                    }
                },
                { passive: true }
            );
        }

        // 4. GSAP Motion Choreography
        if (!hasGsap) {
            return;
        }

        var gsap = global.gsap;
        var ScrollTrigger = global.ScrollTrigger;
        gsap.registerPlugin(ScrollTrigger);

        if (reducedMotion) {
            gsap.set(".stage-line, .reveal-up, .hero-cue-anim, .scrub-word, .maren-hero-line, .maren-hero-copy", {
                clearProps: "all",
                opacity: 1,
                y: 0
            });
            return;
        }

        gsap.from("#site-nav", {
            y: -14,
            opacity: 0,
            duration: 0.55,
            ease: "expo.out",
            clearProps: "transform,opacity"
        });

        gsap.from(".maren-hero-line", {
            y: 22,
            opacity: 0,
            duration: 0.65,
            stagger: 0.08,
            delay: 0.1,
            ease: "expo.out",
            clearProps: "transform,opacity"
        });

        gsap.from(".maren-hero-copy", {
            y: 14,
            opacity: 0,
            duration: 0.58,
            delay: 0.24,
            ease: "expo.out",
            clearProps: "transform,opacity"
        });

        gsap.from(".hero-cue-anim", {
            y: 12,
            opacity: 0,
            duration: 0.6,
            delay: 0.3,
            ease: "expo.out",
            clearProps: "transform"
        });

        gsap.from(".stage-line", {
            yPercent: 105,
            opacity: 0,
            duration: 0.58,
            stagger: 0.05,
            ease: "expo.out",
            clearProps: "transform",
            scrollTrigger: {
                trigger: "#runway-stage",
                start: "top 75%",
                once: true
            }
        });

        // Scrub Reading Manifesto + Tailoring Ruler cm Counter
        var scrubEl = document.querySelector(".scrub-reading");
        var rulerCm = document.getElementById("tailoring-ruler-cm");
        if (scrubEl) {
            wrapScrubWords(scrubEl);
            var words = scrubEl.querySelectorAll(".scrub-word");
            gsap.to(words, {
                opacity: 1,
                stagger: 0.07,
                ease: "none",
                scrollTrigger: {
                    trigger: scrubEl,
                    start: "top 80%",
                    end: "bottom 45%",
                    scrub: true,
                    onUpdate: function (self) {
                        if (rulerCm) {
                            var cm = Math.round(self.progress * 142);
                            rulerCm.textContent = (cm < 10 ? "00" : cm < 100 ? "0" : "") + cm + " cm";
                        }
                    }
                }
            });
        }

        // Fast GPU-only scroll reveals
        gsap.utils.toArray(".reveal-up").forEach(function (el) {
            gsap.from(el, {
                y: 18,
                opacity: 0,
                duration: 0.52,
                ease: "power3.out",
                clearProps: "transform",
                scrollTrigger: {
                    trigger: el,
                    start: "top 88%",
                    once: true
                }
            });
        });

        // Desktop-only Smooth Video Curtain Lift (>= 1024px)
        var mm = gsap.matchMedia();
        mm.add("(min-width: 1024px)", function () {
            var openingScene = document.getElementById("opening-scene");
            var videoCurtain = document.querySelector(".video-curtain");
            if (openingScene && videoCurtain) {
                gsap.fromTo(
                    videoCurtain,
                    { clipPath: "inset(0% 0% 0% 0%)" },
                    {
                        clipPath: "inset(0% 0% 100% 0%)",
                        ease: "none",
                        scrollTrigger: {
                            trigger: openingScene,
                            start: "bottom 96%",
                            end: "bottom 14%",
                            scrub: 0.5
                        }
                    }
                );
            }
        });
    };
})(window);
