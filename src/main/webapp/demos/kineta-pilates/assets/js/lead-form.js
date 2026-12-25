(function (global) {
    "use strict";

    var app = global.KinetaApp || {};
    var VN_PHONE_REGEX = /^(0|\+84)[35789][0-9]{8}$/;
    var EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    var UTM_STORAGE_KEY = "kineta_utms";

    function persistAndGetUtms() {
        var stored = {};
        try {
            var rawStored = sessionStorage.getItem(UTM_STORAGE_KEY);
            if (rawStored) {
                stored = JSON.parse(rawStored) || {};
            }
        } catch (e) {
            stored = {};
        }

        try {
            var params = new URLSearchParams(window.location.search || "");
            var keys = ["utm_source", "utm_medium", "utm_campaign"];
            var updated = false;
            keys.forEach(function (key) {
                var value = (params.get(key) || "").trim();
                if (value) {
                    stored[key] = value;
                    updated = true;
                }
            });
            if (updated) {
                sessionStorage.setItem(UTM_STORAGE_KEY, JSON.stringify(stored));
            }
        } catch (e) {
            // Ignore URL/storage access failures
        }

        return {
            utm_source: stored.utm_source || null,
            utm_medium: stored.utm_medium || null,
            utm_campaign: stored.utm_campaign || null
        };
    }

    function initChipGroups() {
        var chipGroups = document.querySelectorAll("[data-chip-group]");
        var resetHelpers = [];
        var setters = {};

        chipGroups.forEach(function (group) {
            var targetId = group.getAttribute("data-chip-group");
            var hiddenInput = targetId ? document.getElementById(targetId) : null;
            var chips = Array.prototype.slice.call(group.querySelectorAll(".choice-chip"));
            if (!hiddenInput || !chips.length) {
                return;
            }

            var defaultValue = hiddenInput.getAttribute("value") || chips[0].getAttribute("data-chip-value") || "";

            var setSelected = function (val) {
                hiddenInput.value = val;
                chips.forEach(function (chip) {
                    var isMatch = chip.getAttribute("data-chip-value") === val;
                    chip.setAttribute("aria-pressed", isMatch ? "true" : "false");
                });
            };

            if (targetId) {
                setters[targetId] = setSelected;
            }

            chips.forEach(function (chip) {
                chip.addEventListener("click", function () {
                    var val = chip.getAttribute("data-chip-value") || "";
                    setSelected(val);
                });
            });

            resetHelpers.push(function () {
                setSelected(defaultValue);
            });
        });

        app.selectGoal = function (goalVal) {
            if (setters.goal) {
                setters.goal(goalVal);
            }
        };

        return function resetAllChips() {
            resetHelpers.forEach(function (fn) {
                fn();
            });
        };
    }

    app.initLeadForm = function () {
        var config = app.STUDIO_CONFIG || {};
        var leadForm = document.getElementById("kineta-lead-form");
        var formError = document.getElementById("form-error");
        var formSuccess = document.getElementById("form-success");
        var successName = document.getElementById("success-name");
        var resetFormBtn = document.getElementById("reset-form-btn");
        var submitBtn = document.getElementById("submit-btn");
        var submitText = document.getElementById("submit-text");
        var submitSpinner = document.getElementById("submit-spinner");

        if (!leadForm || !formError || !formSuccess || !submitBtn || !submitText || !submitSpinner) {
            return;
        }

        var utms = persistAndGetUtms();
        var resetAllChips = initChipGroups();
        var isSubmitting = false;
        var defaultBtnText = submitText.textContent || "Xác nhận giữ suất 299.000đ";

        var fullNameEl = document.getElementById("fullName");
        var phoneEl = document.getElementById("phone");
        var emailEl = document.getElementById("email");
        var goalEl = document.getElementById("goal");
        var timeSlotEl = document.getElementById("timeSlot");
        var noteEl = document.getElementById("note");
        var honeypotEl = document.getElementById("website_url");

        app.prefillNote = function (text) {
            if (noteEl) {
                noteEl.value = text || "";
            }
        };

        var showError = function (message) {
            formError.textContent = message;
            formError.classList.remove("hidden");
        };

        var hideError = function () {
            formError.textContent = "";
            formError.classList.add("hidden");
        };

        var setLoading = function (loading) {
            isSubmitting = loading;
            submitBtn.disabled = loading;
            submitText.textContent = loading ? "Đang gửi thông tin..." : defaultBtnText;
            submitSpinner.classList.toggle("hidden", !loading);
        };

        [fullNameEl, phoneEl, emailEl].forEach(function (inputEl) {
            if (inputEl) {
                inputEl.addEventListener("input", hideError);
            }
        });

        leadForm.addEventListener("submit", async function (event) {
            event.preventDefault();
            if (isSubmitting) {
                return;
            }
            hideError();

            var fullName = fullNameEl ? fullNameEl.value.trim() : "";
            var rawPhone = phoneEl ? phoneEl.value.trim() : "";
            var phoneClean = rawPhone.replace(/[\s.-]+/g, "");
            var email = emailEl ? emailEl.value.trim() : "";
            var goal = goalEl ? goalEl.value : "";
            var timeSlot = timeSlotEl ? timeSlotEl.value : "";
            var freeNote = noteEl ? noteEl.value.trim() : "";
            var websiteUrl = honeypotEl ? honeypotEl.value : "";

            if (!fullName || fullName.length < 2) {
                showError("Vui lòng nhập họ và tên của bạn.");
                if (fullNameEl) fullNameEl.focus();
                return;
            }

            if (!phoneClean || !VN_PHONE_REGEX.test(phoneClean)) {
                showError("Vui lòng nhập số điện thoại Việt Nam hợp lệ (ví dụ: 0912 345 678).");
                if (phoneEl) phoneEl.focus();
                return;
            }

            if (email && !EMAIL_REGEX.test(email)) {
                showError("Địa chỉ email chưa đúng định dạng. Bạn có thể bỏ trống nếu không sử dụng.");
                if (emailEl) emailEl.focus();
                return;
            }

            var noteParts = [];
            if (goal) {
                noteParts.push("Mục tiêu: " + goal);
            }
            if (timeSlot) {
                noteParts.push("Khung giờ: " + timeSlot);
            }
            if (freeNote) {
                noteParts.push("Ghi chú: " + freeNote);
            }

            var trackerAttr = (window.LandingStudioTracker && typeof window.LandingStudioTracker.getAttribution === "function")
                ? window.LandingStudioTracker.getAttribution()
                : null;
            var payload = {
                fullName: fullName,
                phone: phoneClean,
                email: email || null,
                note: noteParts.join(" | "),
                utm_source: utms.utm_source || (trackerAttr && trackerAttr.lastUtm && trackerAttr.lastUtm.utmSource) || null,
                utm_medium: utms.utm_medium || (trackerAttr && trackerAttr.lastUtm && trackerAttr.lastUtm.utmMedium) || null,
                utm_campaign: utms.utm_campaign || (trackerAttr && trackerAttr.lastUtm && trackerAttr.lastUtm.utmCampaign) || null,
                page_url: window.location.href,
                website_url: websiteUrl,
                sessionId: trackerAttr ? trackerAttr.sessionId : null,
                visitorId: trackerAttr ? trackerAttr.visitorId : null,
                journey: trackerAttr
            };

            var endpoint =
                config.LEADS_ENDPOINT ||
                ((config.API_BASE_URL || "").replace(/\/+$/, "") + "/api/v1/leads");

            setLoading(true);

            try {
                var response = await fetch(endpoint, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json; charset=UTF-8",
                        Accept: "application/json",
                        "X-Client-Key": config.CLIENT_API_KEY || ""
                    },
                    body: JSON.stringify(payload)
                });

                var data = null;
                try {
                    data = await response.json();
                } catch (parseErr) {
                    data = null;
                }

                if (response.ok && data && data.success) {
                    if (successName) {
                        successName.textContent = fullName;
                    }
                    leadForm.classList.add("hidden");
                    formSuccess.classList.remove("hidden");

                    var prefersReduced =
                        global.matchMedia && global.matchMedia("(prefers-reduced-motion: reduce)").matches;
                    if (!prefersReduced && typeof global.gsap !== "undefined") {
                        global.gsap.fromTo(
                            formSuccess,
                            { y: 16, opacity: 0 },
                            { y: 0, opacity: 1, duration: 0.55, ease: "power3.out", clearProps: "transform,opacity" }
                        );
                    }

                    leadForm.reset();
                    resetAllChips();
                } else {
                    var serverMsg =
                        data && data.message
                            ? data.message
                            : "Không thể gửi thông tin đăng ký lúc này. Vui lòng thử lại sau ít phút.";
                    console.error("Lead gateway error:", response.status, data);
                    showError(serverMsg);
                }
            } catch (networkErr) {
                console.error("Lỗi kết nối gửi form KINETA:", networkErr);
                showError(
                    "Kết nối tạm thời bị gián đoạn. Vui lòng kiểm tra đường truyền hoặc liên hệ hotline 090 123 4567 để được giữ suất ngay."
                );
            } finally {
                setLoading(false);
            }
        });

        if (resetFormBtn) {
            resetFormBtn.addEventListener("click", function () {
                formSuccess.classList.add("hidden");
                leadForm.classList.remove("hidden");
                hideError();
                resetAllChips();
                if (fullNameEl) {
                    fullNameEl.focus();
                }
            });
        }
    };

    global.KinetaApp = app;
})(window);
