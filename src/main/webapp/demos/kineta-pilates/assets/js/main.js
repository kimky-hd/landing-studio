(function (global) {
    "use strict";

    function initImageFallbacks() {
        var images = document.querySelectorAll("img[data-fallback-src]");
        images.forEach(function (img) {
            img.addEventListener("error", function () {
                if (img.dataset.fallbackApplied === "true") {
                    return;
                }
                var fallback = img.getAttribute("data-fallback-src");
                if (fallback) {
                    img.dataset.fallbackApplied = "true";
                    img.src = fallback;
                }
            });
        });
    }

    document.addEventListener("DOMContentLoaded", function () {
        var app = global.KinetaApp || {};
        initImageFallbacks();

        if (typeof app.initMotion === "function") {
            app.initMotion();
        }
        if (typeof app.initNavigation === "function") {
            app.initNavigation();
        }
        if (typeof app.initLeadForm === "function") {
            app.initLeadForm();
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
