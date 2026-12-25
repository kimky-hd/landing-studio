(function (global) {
    "use strict";

    var app = global.KinetaApp || {};

    app.initNavigation = function () {
        var siteNav = document.getElementById("site-nav");
        if (siteNav) {
            var darkSections = Array.prototype.slice.call(
                document.querySelectorAll("[data-dark-section]")
            );

            var handleNavScroll = function () {
                var scrollY = window.scrollY || window.pageYOffset || 0;
                siteNav.classList.toggle("scrolled", scrollY > 28);

                var isOnDark = false;
                var probeY = 44;
                for (var i = 0; i < darkSections.length; i++) {
                    var rect = darkSections[i].getBoundingClientRect();
                    if (rect.top <= probeY && rect.bottom >= probeY) {
                        isOnDark = true;
                        break;
                    }
                }
                siteNav.classList.toggle("nav-on-dark", isOnDark);
            };
            window.addEventListener("scroll", handleNavScroll, { passive: true });
            window.addEventListener("resize", handleNavScroll, { passive: true });
            handleNavScroll();
        }

        // Smooth anchor navigation via Lenis (with reduced-motion fallback)
        var anchorLinks = document.querySelectorAll('a[href^="#"]');
        anchorLinks.forEach(function (link) {
            link.addEventListener("click", function (event) {
                var href = link.getAttribute("href");
                if (!href || href === "#") {
                    return;
                }
                var target = document.querySelector(href);
                if (!target) {
                    return;
                }
                event.preventDefault();

                if (app.lenis && typeof app.lenis.scrollTo === "function") {
                    app.lenis.scrollTo(target, { offset: href === "#top" ? 0 : -16 });
                } else if (typeof target.scrollIntoView === "function") {
                    target.scrollIntoView({ behavior: "smooth", block: "start" });
                }
            });
        });

        // Active section highlight in desktop navigation
        var navLinks = document.querySelectorAll("#site-nav .nav-link");
        if (navLinks.length > 0 && "IntersectionObserver" in window) {
            var sectionMap = [];
            navLinks.forEach(function (link) {
                var id = link.getAttribute("href");
                var sectionEl = id ? document.querySelector(id) : null;
                if (sectionEl) {
                    sectionMap.push({ link: link, section: sectionEl });
                }
            });

            var navObserver = new IntersectionObserver(
                function (entries) {
                    entries.forEach(function (entry) {
                        if (entry.isIntersecting) {
                            sectionMap.forEach(function (item) {
                                item.link.setAttribute(
                                    "data-current",
                                    item.section === entry.target ? "true" : "false"
                                );
                            });
                        }
                    });
                },
                { rootMargin: "-38% 0px -52% 0px" }
            );

            sectionMap.forEach(function (item) {
                navObserver.observe(item.section);
            });
        }

        // GPU-animated Mobile Drawer
        var mobileMenuBtn = document.getElementById("mobile-menu-btn");
        var mobileCloseBtn = document.getElementById("mobile-close-btn");
        var mobileDrawer = document.getElementById("mobile-drawer");
        var mobileLinks = document.querySelectorAll(".mobile-link");

        if (!mobileMenuBtn || !mobileCloseBtn || !mobileDrawer) {
            return;
        }

        var toggleMobileDrawer = function (open) {
            mobileDrawer.classList.toggle("is-open", open);
            mobileDrawer.setAttribute("aria-hidden", open ? "false" : "true");
            mobileMenuBtn.setAttribute("aria-expanded", open ? "true" : "false");
            document.body.style.overflow = open ? "hidden" : "";
            if (app.lenis) {
                if (open && typeof app.lenis.stop === "function") {
                    app.lenis.stop();
                } else if (!open && typeof app.lenis.start === "function") {
                    app.lenis.start();
                }
            }
        };

        mobileMenuBtn.addEventListener("click", function () {
            toggleMobileDrawer(true);
        });

        mobileCloseBtn.addEventListener("click", function () {
            toggleMobileDrawer(false);
        });

        mobileLinks.forEach(function (link) {
            link.addEventListener("click", function () {
                toggleMobileDrawer(false);
            });
        });

        document.addEventListener("keydown", function (event) {
            if (event.key === "Escape" && mobileDrawer.classList.contains("is-open")) {
                toggleMobileDrawer(false);
            }
        });
    };

    global.KinetaApp = app;
})(window);
