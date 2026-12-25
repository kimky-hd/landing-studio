(function (global) {
    "use strict";

    var app = (global.KinetaApp = global.KinetaApp || {});

    function splitTextToSafeChars(el) {
        if (!el || el.dataset.charReady === "true") {
            return;
        }
        var text = el.textContent.trim();
        var words = text.split(/\s+/);
        el.innerHTML = words
            .map(function (word) {
                var chars = Array.from(word)
                    .map(function (ch) {
                        return '<span class="char-letter">' + ch + "</span>";
                    })
                    .join("");
                return '<span class="char-word">' + chars + "</span>";
            })
            .join(" ");
        el.dataset.charReady = "true";
    }

    function initHeroMagnet() {
        var wrap = document.getElementById("hero-magnet");
        if (!wrap) {
            return;
        }
        var reduced = global.matchMedia("(prefers-reduced-motion: reduce)").matches;
        var finePointer = global.matchMedia("(min-width: 1024px) and (pointer: fine)").matches;
        if (reduced || !finePointer) {
            return;
        }

        var padding = 150;
        var strength = 3;

        global.addEventListener(
            "mousemove",
            function (e) {
                var rect = wrap.getBoundingClientRect();
                var centerX = rect.left + rect.width / 2;
                var centerY = rect.top + rect.height / 2;
                var distX = Math.abs(centerX - e.clientX);
                var distY = Math.abs(centerY - e.clientY);

                if (distX < rect.width / 2 + padding && distY < rect.height / 2 + padding) {
                    wrap.classList.add("is-active");
                    var offsetX = (e.clientX - centerX) / (strength * 5.5);
                    var offsetY = (e.clientY - centerY) / (strength * 5.5);
                    wrap.style.transform = "translate3d(" + offsetX.toFixed(1) + "px, " + offsetY.toFixed(1) + "px, 0)";
                } else {
                    wrap.classList.remove("is-active");
                    wrap.style.transform = "translate3d(0px, 0px, 0)";
                }
            },
            { passive: true }
        );
    }

    app.initMotion = function () {
        var reducedMotion = global.matchMedia("(prefers-reduced-motion: reduce)").matches;
        var hasLenis = typeof global.Lenis === "function";
        var hasGsap = typeof global.gsap !== "undefined" && typeof global.ScrollTrigger !== "undefined";

        // 1. Lenis + ScrollTrigger 1:1 RAF Sync
        if (hasLenis && !reducedMotion) {
            var lenis = new global.Lenis({
                duration: 1.12,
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

        // Scroll Progress Hairline
        var progressBar = document.getElementById("scroll-progress-bar");
        if (progressBar) {
            var updateProgress = function () {
                var doc = document.documentElement;
                var maxScroll = Math.max(1, doc.scrollHeight - global.innerHeight);
                var ratio = Math.min(1, Math.max(0, (global.scrollY || 0) / maxScroll));
                progressBar.style.transform = "scaleX(" + ratio + ")";
            };
            global.addEventListener("scroll", updateProgress, { passive: true });
            updateProgress();
        }

        initHeroMagnet();

        if (!hasGsap) {
            return;
        }

        var gsap = global.gsap;
        var ScrollTrigger = global.ScrollTrigger;
        gsap.registerPlugin(ScrollTrigger);

        if (reducedMotion) {
            gsap.set(".hero-fade-up, .hero-nav-anim, .hero-portrait-anim, .motion-reveal, .char-letter", {
                clearProps: "all",
                opacity: 1,
                y: 0
            });
            return;
        }

        // 2. Crisp Kinetic Hero Stagger Entrance (adapted from MotionSites timings)
        gsap.from(".hero-nav-anim", {
            y: -18,
            opacity: 0,
            duration: 0.55,
            ease: "expo.out",
            clearProps: "transform"
        });

        gsap.from(".hero-heading-anim", {
            y: 38,
            opacity: 0,
            duration: 0.65,
            delay: 0.12,
            ease: "expo.out",
            clearProps: "transform"
        });

        gsap.from(".hero-fade-up", {
            y: 20,
            opacity: 0,
            duration: 0.58,
            delay: 0.3,
            stagger: 0.1,
            ease: "expo.out",
            clearProps: "transform"
        });

        gsap.from(".hero-portrait-anim", {
            y: 28,
            opacity: 0,
            duration: 0.65,
            delay: 0.42,
            ease: "power3.out",
            clearProps: "transform"
        });

        // 3. Dual Opposite Horizontal Scroll-Driven Marquee
        var marqueeSection = document.getElementById("marquee-section");
        var row1 = document.getElementById("marquee-row-1");
        var row2 = document.getElementById("marquee-row-2");

        if (marqueeSection && row1 && row2) {
            gsap.fromTo(
                row1,
                { x: -240 },
                {
                    x: 40,
                    ease: "none",
                    scrollTrigger: {
                        trigger: marqueeSection,
                        start: "top bottom",
                        end: "bottom top",
                        scrub: true
                    }
                }
            );

            gsap.fromTo(
                row2,
                { x: 40 },
                {
                    x: -240,
                    ease: "none",
                    scrollTrigger: {
                        trigger: marqueeSection,
                        start: "top bottom",
                        end: "bottom top",
                        scrub: true
                    }
                }
            );
        }

        // 4. Word-Safe Character-by-Character Scroll Opacity Manifesto
        var charTarget = document.getElementById("about-char-text");
        if (charTarget) {
            splitTextToSafeChars(charTarget);
            var letters = charTarget.querySelectorAll(".char-letter");
            gsap.to(letters, {
                opacity: 1,
                stagger: 0.04,
                ease: "none",
                scrollTrigger: {
                    trigger: charTarget,
                    start: "top 82%",
                    end: "bottom 28%",
                    scrub: true
                }
            });
        }

        // 5. Crisp Staggered Reveals for Service Rows & Booking Blocks
        gsap.utils.toArray(".motion-reveal").forEach(function (el, idx) {
            gsap.from(el, {
                y: 22,
                opacity: 0,
                duration: 0.52,
                delay: Math.min(0.24, (idx % 5) * 0.06),
                ease: "power3.out",
                clearProps: "transform",
                scrollTrigger: {
                    trigger: el,
                    start: "top 88%",
                    once: true
                }
            });
        });

        // 6. Desktop-only Sticky Stacking Cards Depth Scale (>= 1024px)
        var mm = gsap.matchMedia();
        mm.add("(min-width: 1024px)", function () {
            var cards = gsap.utils.toArray(".stack-card-inner");
            var slots = gsap.utils.toArray(".stack-card-slot");
            var total = cards.length;

            cards.forEach(function (card, index) {
                card.style.top = 96 + index * 26 + "px";
                var targetScale = 1 - (total - 1 - index) * 0.03;

                if (slots[index] && index < total - 1) {
                    gsap.to(card, {
                        scale: targetScale,
                        ease: "none",
                        scrollTrigger: {
                            trigger: slots[index],
                            start: "top top",
                            endTrigger: "#lo-trinh-stack-end",
                            end: "bottom bottom",
                            scrub: true
                        }
                    });
                }
            });
        });
    };
})(window);
