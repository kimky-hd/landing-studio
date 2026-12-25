(function () {
    "use strict";

    var scriptEl = document.currentScript || document.querySelector("script[data-api-key]");
    if (!scriptEl) {
        return;
    }

    var apiKey = (scriptEl.getAttribute("data-api-key") || "").trim();
    if (!apiKey) {
        return;
    }

    var endpoint = (scriptEl.getAttribute("data-endpoint") || "").trim();
    if (!endpoint) {
        endpoint = resolveDefaultEndpoint(scriptEl.getAttribute("src") || "");
    }

    var KEY_SUFFIX = apiKey.slice(-8);
    var SESSION_TIMEOUT_MS = 30 * 60 * 1000;
    var FLUSH_INTERVAL_MS = 10000;
    var HEARTBEAT_INTERVAL_SEC = 30;

    var memStore = {};
    function safeGet(storage, k) {
        try {
            return storage ? storage.getItem(k) : (memStore[k] || null);
        } catch (e) {
            return memStore[k] || null;
        }
    }
    function safeSet(storage, k, v) {
        memStore[k] = v;
        try {
            if (storage) storage.setItem(k, v);
        } catch (e) {
            // Ignore private-mode storage quota errors
        }
    }

    function genId(prefix) {
        var rnd = Math.random().toString(36).slice(2, 10);
        return prefix + "_" + Date.now().toString(36) + "_" + rnd;
    }

    function resolveDefaultEndpoint(scriptSrc) {
        if (!scriptSrc) {
            return "/api/v1/track";
        }
        try {
            var url = new URL(scriptSrc, window.location.href);
            var marker = "/assets/js/ls-tracker.js";
            var idx = url.pathname.indexOf(marker);
            var basePath = idx >= 0 ? url.pathname.substring(0, idx) : "";
            return url.origin + basePath + "/api/v1/track";
        } catch (e) {
            return "/api/v1/track";
        }
    }

    function extractUtms() {
        var params;
        try {
            params = new URLSearchParams(window.location.search || "");
        } catch (e) {
            return { utmSource: "", utmMedium: "", utmCampaign: "" };
        }
        return {
            utmSource: (params.get("utm_source") || "").trim(),
            utmMedium: (params.get("utm_medium") || "").trim(),
            utmCampaign: (params.get("utm_campaign") || "").trim()
        };
    }

    function initVisitorAndSession() {
        var vidKey = "ls_vid_" + KEY_SUFFIX;
        var countKey = "ls_vcount_" + KEY_SUFFIX;
        var sidKey = "ls_sid_" + KEY_SUFFIX;
        var sidTsKey = "ls_sid_ts_" + KEY_SUFFIX;
        var firstUtmKey = "ls_first_utm_" + KEY_SUFFIX;
        var lastUtmKey = "ls_last_utm_" + KEY_SUFFIX;

        var visitorId = safeGet(window.localStorage, vidKey);
        if (!visitorId) {
            visitorId = genId("v");
            safeSet(window.localStorage, vidKey, visitorId);
        }

        var visitCount = parseInt(safeGet(window.localStorage, countKey) || "0", 10) || 0;
        var now = Date.now();
        var sessionId = safeGet(window.sessionStorage, sidKey) || safeGet(window.localStorage, sidKey);
        var lastTs = parseInt(safeGet(window.localStorage, sidTsKey) || "0", 10) || 0;
        var isNewSession = !sessionId || !lastTs || (now - lastTs > SESSION_TIMEOUT_MS);

        if (isNewSession) {
            sessionId = genId("s");
            visitCount += 1;
            safeSet(window.localStorage, countKey, String(visitCount));
        }

        safeSet(window.sessionStorage, sidKey, sessionId);
        safeSet(window.localStorage, sidKey, sessionId);
        safeSet(window.localStorage, sidTsKey, String(now));

        var currentUtm = extractUtms();
        var hasUrlUtm = Boolean(currentUtm.utmSource || currentUtm.utmMedium || currentUtm.utmCampaign);

        var firstUtm = null;
        try {
            var rawFirst = safeGet(window.localStorage, firstUtmKey);
            if (rawFirst) firstUtm = JSON.parse(rawFirst);
        } catch (e) {
            firstUtm = null;
        }
        if (!firstUtm && hasUrlUtm) {
            firstUtm = currentUtm;
            safeSet(window.localStorage, firstUtmKey, JSON.stringify(firstUtm));
        }

        var lastUtm = currentUtm;
        if (hasUrlUtm) {
            safeSet(window.sessionStorage, lastUtmKey, JSON.stringify(currentUtm));
        } else {
            try {
                var rawLast = safeGet(window.sessionStorage, lastUtmKey);
                if (rawLast) lastUtm = JSON.parse(rawLast);
            } catch (e) {
                lastUtm = currentUtm;
            }
        }

        return {
            visitorId: visitorId,
            sessionId: sessionId,
            visitCount: Math.max(1, visitCount),
            isReturning: visitCount > 1,
            firstUtm: firstUtm || lastUtm,
            lastUtm: lastUtm
        };
    }

    var state = initVisitorAndSession();
    var engagedSeconds = 0;
    var lastEngagedSent = 0;
    var lastActivityAt = Date.now();
    var maxScrollPct = 0;
    var ctaCount = 0;
    var outboundCount = 0;
    var formStarted = false;
    var pageViewQueued = false;
    var firedMilestones = {};
    var seenSections = {};
    var sectionsOrder = [];
    var queue = [];
    var lastCtaAt = 0;

    function touchActivity() {
        lastActivityAt = Date.now();
        safeSet(window.localStorage, "ls_sid_ts_" + KEY_SUFFIX, String(lastActivityAt));
    }

    function sendPayload(eventsBatch, useBeaconOnly) {
        if (!eventsBatch || eventsBatch.length === 0) {
            return;
        }
        var utm = state.lastUtm || {};
        var body = JSON.stringify({
            apiKey: apiKey,
            visitorId: state.visitorId,
            sessionId: state.sessionId,
            isReturning: state.isReturning,
            engagedSeconds: engagedSeconds,
            maxScrollPct: maxScrollPct,
            utmSource: utm.utmSource || null,
            utmMedium: utm.utmMedium || null,
            utmCampaign: utm.utmCampaign || null,
            pageUrl: window.location.href || null,
            referrer: document.referrer || null,
            events: eventsBatch
        });

        try {
            if (navigator.sendBeacon) {
                var blob = new Blob([body], { type: "text/plain;charset=UTF-8" });
                if (navigator.sendBeacon(endpoint, blob)) {
                    return;
                }
            }
        } catch (e) {
            // Fall through to fetch
        }

        if (!useBeaconOnly && window.fetch) {
            window.fetch(endpoint, {
                method: "POST",
                headers: { "Content-Type": "text/plain;charset=UTF-8" },
                body: body,
                keepalive: true,
                mode: "cors"
            }).catch(function () {
                // Non-blocking telemetry
            });
        } else if (window.fetch) {
            window.fetch(endpoint, {
                method: "POST",
                headers: { "Content-Type": "text/plain;charset=UTF-8" },
                body: body,
                keepalive: true,
                mode: "cors"
            }).catch(function () {});
        }
    }

    var quickFlushTimer = null;

    function scheduleQuickFlush(delayMs) {
        if (quickFlushTimer) {
            return;
        }
        quickFlushTimer = setTimeout(function () {
            quickFlushTimer = null;
            flushQueue(false);
        }, delayMs || 700);
    }

    function flushQueue(includeExitHeartbeat) {
        if (quickFlushTimer) {
            clearTimeout(quickFlushTimer);
            quickFlushTimer = null;
        }
        if (includeExitHeartbeat) {
            if (engagedSeconds > lastEngagedSent) {
                lastEngagedSent = engagedSeconds;
                queue.push({
                    type: "PAGE_EXIT",
                    engagedSeconds: engagedSeconds,
                    value: maxScrollPct
                });
            }
        }
        if (queue.length === 0) {
            return;
        }
        var batch = queue.splice(0, 30);
        sendPayload(batch, Boolean(includeExitHeartbeat));
    }

    function enqueue(type, sectionId, label, value) {
        var ev = { type: type };
        if (sectionId) ev.sectionId = String(sectionId).slice(0, 100);
        if (label) ev.label = String(label).slice(0, 160);
        if (typeof value === "number" && !isNaN(value)) ev.value = Math.round(value);
        queue.push(ev);
        if (queue.length >= 10) {
            flushQueue(false);
        } else if (type !== "PAGE_VIEW") {
            scheduleQuickFlush(700);
        }
    }

    function findSectionId(el) {
        if (!el || !el.closest) {
            return null;
        }
        var sec = el.closest("section[id], [data-ls-section]");
        if (!sec) {
            return null;
        }
        return (sec.getAttribute("data-ls-section") || sec.getAttribute("id") || "").trim() || null;
    }

    var OUTBOUND_HOST_MARKERS = [
        "zalo.me", "m.me", "messenger.com", "wa.me",
        "shopee.vn", "shope.ee", "lazada.vn", "tiki.vn", "sendo.vn", "tiktok.com"
    ];

    function isOutboundConversionTarget(el) {
        if (!el || !el.getAttribute) {
            return false;
        }
        if (el.hasAttribute("data-ls-outbound")) {
            return true;
        }
        if (el.tagName && el.tagName.toLowerCase() === "a") {
            var rawHref = (el.getAttribute("href") || "").trim();
            if (!rawHref) {
                return false;
            }
            var lowHref = rawHref.toLowerCase();
            if (lowHref.indexOf("tel:") === 0 || lowHref.indexOf("mailto:") === 0) {
                return true;
            }
            for (var i = 0; i < OUTBOUND_HOST_MARKERS.length; i++) {
                if (lowHref.indexOf(OUTBOUND_HOST_MARKERS[i]) >= 0) {
                    return true;
                }
            }
            if (lowHref.indexOf("http://") === 0 || lowHref.indexOf("https://") === 0) {
                try {
                    var parsed = new URL(rawHref, window.location.href);
                    var hasExplicitCta = el.hasAttribute("data-ls-cta")
                        || (el.classList && el.classList.contains("ls-cta"))
                        || el.hasAttribute("data-cta-label");
                    if (parsed.origin !== window.location.origin && hasExplicitCta) {
                        return true;
                    }
                } catch (e) {
                    return false;
                }
            }
        }
        return false;
    }

    function extractCtaLabel(el) {
        if (!el) return "CTA";
        var explicit = (el.getAttribute("data-ls-outbound") || el.getAttribute("data-ls-cta") || el.getAttribute("data-cta-label") || el.getAttribute("aria-label") || "").trim();
        if (explicit && explicit.toLowerCase() !== "true") {
            return explicit.replace(/\s+/g, " ").slice(0, 60);
        }
        var text = (el.innerText || el.textContent || "").replace(/\s+/g, " ").trim();
        if (text) {
            return text.slice(0, 60);
        }
        var href = (el.getAttribute("href") || "").trim();
        return href ? href.slice(0, 60) : "CTA";
    }

    function updateScrollProgress() {
        var docEl = document.documentElement;
        var body = document.body;
        var scrollTop = window.pageYOffset || docEl.scrollTop || (body ? body.scrollTop : 0) || 0;
        var scrollHeight = Math.max(docEl.scrollHeight || 0, body ? body.scrollHeight : 0);
        var clientHeight = window.innerHeight || docEl.clientHeight || 0;
        var scrollable = Math.max(1, scrollHeight - clientHeight);
        var pct = Math.min(100, Math.max(0, Math.round(((scrollTop + clientHeight) / Math.max(1, scrollHeight)) * 100)));
        if (scrollable <= 40) {
            pct = 100;
        }
        if (pct > maxScrollPct) {
            maxScrollPct = pct;
        }
        var milestones = [25, 50, 75, 100];
        for (var i = 0; i < milestones.length; i++) {
            var m = milestones[i];
            if (maxScrollPct >= m && !firedMilestones[m]) {
                firedMilestones[m] = true;
                enqueue("SCROLL_DEPTH", null, m + "%", m);
            }
        }
    }

    function setupSectionObserver() {
        if (typeof window.IntersectionObserver !== "function") {
            return;
        }
        var sections = document.querySelectorAll("section[id], [data-ls-section]");
        if (!sections || sections.length === 0) {
            return;
        }
        var dwellTimers = {};
        var observer = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                var el = entry.target;
                var secId = (el.getAttribute("data-ls-section") || el.getAttribute("id") || "").trim();
                if (!secId || seenSections[secId]) {
                    return;
                }
                if (entry.isIntersecting && entry.intersectionRatio >= 0.25) {
                    if (!dwellTimers[secId]) {
                        dwellTimers[secId] = setTimeout(function () {
                            if (!seenSections[secId]) {
                                seenSections[secId] = true;
                                sectionsOrder.push(secId);
                                enqueue("SECTION_VIEW", secId, secId, engagedSeconds);
                            }
                        }, 650);
                    }
                } else if (dwellTimers[secId]) {
                    clearTimeout(dwellTimers[secId]);
                    delete dwellTimers[secId];
                }
            });
        }, { threshold: [0.25, 0.5] });

        for (var i = 0; i < sections.length; i++) {
            observer.observe(sections[i]);
        }
    }

    function bindInteractions() {
        var ctaSelector = "[data-ls-outbound], [data-ls-cta], .ls-cta, button[type='submit'], a[href^='tel:'], a[href^='mailto:'], a[href*='zalo.me'], a[href*='m.me'], a[href*='messenger.com'], a[href*='wa.me'], a[href*='shopee.vn'], a[href*='shope.ee'], a[href*='lazada.vn'], a[href*='tiki.vn'], a[href*='sendo.vn'], a[href*='tiktok.com'], a[href^='#contact'], a[href^='#booking'], a[href^='#dat-lich'], a[href^='#bo-suu-tap'], [data-cta-label]";
        document.addEventListener("click", function (event) {
            touchActivity();
            var target = event.target;
            if (!target || !target.closest) return;
            var cta = target.closest(ctaSelector);
            if (!cta) return;
            var now = Date.now();
            if (now - lastCtaAt < 450) return;
            lastCtaAt = now;
            ctaCount += 1;
            if (isOutboundConversionTarget(cta)) {
                outboundCount += 1;
                enqueue("OUTBOUND_CLICK", findSectionId(cta), extractCtaLabel(cta), null);
            } else {
                enqueue("CTA_CLICK", findSectionId(cta), extractCtaLabel(cta), null);
            }
            flushQueue(false);
        }, { passive: true });

        document.addEventListener("focusin", function (event) {
            touchActivity();
            if (formStarted) return;
            var el = event.target;
            if (!el || !el.matches) return;
            if (!el.matches("form input:not([type='hidden']):not([name='website_url']), form select, form textarea")) {
                return;
            }
            if ((el.name || "").toLowerCase() === "website_url") return;
            formStarted = true;
            enqueue("FORM_START", findSectionId(el), el.name || el.id || "form", null);
        }, { passive: true });

        var scrollTicking = false;
        window.addEventListener("scroll", function () {
            touchActivity();
            if (scrollTicking) return;
            scrollTicking = true;
            setTimeout(function () {
                scrollTicking = false;
                updateScrollProgress();
            }, 250);
        }, { passive: true });

        ["pointerdown", "keydown", "touchstart"].forEach(function (evtName) {
            window.addEventListener(evtName, touchActivity, { passive: true });
        });

        setInterval(function () {
            if (document.visibilityState === "visible" && (Date.now() - lastActivityAt) < 30000) {
                engagedSeconds += 1;
                var delta = engagedSeconds - lastEngagedSent;
                if ((engagedSeconds === 5 && delta >= 5)
                        || (engagedSeconds === 10 && delta >= 5)
                        || delta >= HEARTBEAT_INTERVAL_SEC) {
                    lastEngagedSent = engagedSeconds;
                    enqueue("HEARTBEAT", null, null, engagedSeconds);
                    flushQueue(false);
                }
            }
        }, 1000);

        setInterval(function () {
            if (queue.length > 0) {
                flushQueue(false);
            }
        }, FLUSH_INTERVAL_MS);

        document.addEventListener("visibilitychange", function () {
            if (document.visibilityState === "hidden") {
                updateScrollProgress();
                flushQueue(true);
            }
        });
        window.addEventListener("pagehide", function () {
            updateScrollProgress();
            flushQueue(true);
        });
    }

    function boot() {
        if (!pageViewQueued) {
            pageViewQueued = true;
            enqueue("PAGE_VIEW", null, null, null);
        }
        updateScrollProgress();
        setupSectionObserver();
        bindInteractions();
        flushQueue(false);
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", boot);
    } else {
        boot();
    }

    window.LandingStudioTracker = {
        track: function (eventType, meta) {
            var m = meta || {};
            enqueue(eventType || "CTA_CLICK", m.sectionId || null, m.label || null, m.value);
            flushQueue(false);
        },
        flush: function () {
            flushQueue(false);
        },
        getAttribution: function () {
            updateScrollProgress();
            return {
                sessionId: state.sessionId,
                visitorId: state.visitorId,
                isReturning: state.isReturning,
                visitCount: state.visitCount,
                engagedSeconds: engagedSeconds,
                maxScrollPct: maxScrollPct,
                sectionsViewed: sectionsOrder.slice(0, 20),
                ctaCount: ctaCount,
                outboundCount: outboundCount,
                formStarted: formStarted,
                firstUtm: state.firstUtm,
                lastUtm: state.lastUtm
            };
        }
    };
})();
