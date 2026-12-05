<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!-- Standalone Lead Capture Form Section -->
<section id="register-form" class="mx-auto max-w-6xl px-6 pb-28 pt-16">
    <div class="mx-auto max-w-2xl rounded-3xl border border-slate-800 bg-panel/85 p-8 shadow-2xl shadow-black/40 backdrop-blur-md sm:p-10">
        <div class="mb-8">
            <span class="text-xs font-semibold uppercase tracking-wider text-cyan-400">Centralized Lead Capture</span>
            <h2 class="mt-2 text-2xl font-bold text-white sm:text-3xl">Đăng ký nhận tư vấn</h2>
            <p class="mt-2 text-sm text-slate-400">
                Để lại thông tin liên hệ, đội ngũ của chúng tôi sẽ kết nối và tư vấn giải pháp phù hợp nhất.
            </p>
        </div>

        <form id="lead-capture-form" class="space-y-5" novalidate>
            <!-- Honeypot field: hidden from human users -->
            <div class="hidden" aria-hidden="true">
                <label for="website_url">Website URL</label>
                <input type="text" id="website_url" name="website_url" tabindex="-1" autocomplete="off">
            </div>

            <div>
                <label for="fullName" class="mb-2 block text-sm font-medium text-slate-200">
                    Họ và tên <span class="text-rose-400">*</span>
                </label>
                <input type="text"
                       id="fullName"
                       name="fullName"
                       required
                       placeholder="Ví dụ: Nguyễn Văn An"
                       class="w-full rounded-xl border border-slate-700 bg-slate-900/90 px-4 py-3 text-sm text-white placeholder-slate-500 outline-none transition focus:border-indigo-400 focus:ring-2 focus:ring-indigo-500/20">
            </div>

            <div>
                <label for="phone" class="mb-2 block text-sm font-medium text-slate-200">
                    Số điện thoại <span class="text-rose-400">*</span>
                </label>
                <input type="tel"
                       id="phone"
                       name="phone"
                       required
                       placeholder="Ví dụ: 0912345678 hoặc +84912345678"
                       class="w-full rounded-xl border border-slate-700 bg-slate-900/90 px-4 py-3 text-sm text-white placeholder-slate-500 outline-none transition focus:border-indigo-400 focus:ring-2 focus:ring-indigo-500/20">
            </div>

            <div>
                <label for="note" class="mb-2 block text-sm font-medium text-slate-200">
                    Nhu cầu / Ghi chú
                </label>
                <textarea id="note"
                          name="note"
                          rows="3"
                          placeholder="Mô tả ngắn gọn nhu cầu triển khai landing page hoặc chiến dịch của bạn..."
                          class="w-full rounded-xl border border-slate-700 bg-slate-900/90 px-4 py-3 text-sm text-white placeholder-slate-500 outline-none transition focus:border-indigo-400 focus:ring-2 focus:ring-indigo-500/20"></textarea>
            </div>

            <button type="submit"
                    id="submit-btn"
                    class="flex w-full items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-indigo-500 to-cyan-500 px-6 py-3.5 text-sm font-semibold text-slate-950 shadow-lg shadow-indigo-500/20 transition hover:brightness-110 disabled:cursor-not-allowed disabled:opacity-60">
                <span id="submit-btn-text">Gửi thông tin đăng ký</span>
            </button>

            <div id="form-feedback" class="hidden rounded-xl border px-4 py-3 text-sm" role="status" aria-live="polite"></div>
        </form>
    </div>
</section>

<script>
    (() => {
        "use strict";

        const form = document.getElementById("lead-capture-form");
        if (!form) {
            return;
        }
        const submitBtn = document.getElementById("submit-btn");
        const submitBtnText = document.getElementById("submit-btn-text");
        const feedbackEl = document.getElementById("form-feedback");
        const endpoint = "${pageContext.request.contextPath}/api/v1/leads";

        const setLoading = (isLoading) => {
            submitBtn.disabled = isLoading;
            submitBtnText.textContent = isLoading ? "Đang gửi thông tin..." : "Gửi thông tin đăng ký";
        };

        const showFeedback = (isSuccess, message) => {
            feedbackEl.textContent = message;
            feedbackEl.classList.remove(
                "hidden",
                "border-emerald-500/40",
                "bg-emerald-500/10",
                "text-emerald-300",
                "border-rose-500/40",
                "bg-rose-500/10",
                "text-rose-300"
            );
            if (isSuccess) {
                feedbackEl.classList.add("border-emerald-500/40", "bg-emerald-500/10", "text-emerald-300");
            } else {
                feedbackEl.classList.add("border-rose-500/40", "bg-rose-500/10", "text-rose-300");
            }
        };

        form.addEventListener("submit", async (event) => {
            event.preventDefault();

            const params = new URLSearchParams(window.location.search);
            const payload = {
                website_url: document.getElementById("website_url").value,
                fullName: document.getElementById("fullName").value.trim(),
                phone: document.getElementById("phone").value.trim(),
                note: document.getElementById("note").value.trim(),
                utm_source: params.get("utm_source") || "",
                utm_medium: params.get("utm_medium") || "",
                utm_campaign: params.get("utm_campaign") || "",
                page_url: window.location.href
            };

            setLoading(true);
            feedbackEl.classList.add("hidden");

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
                    showFeedback(true, data.message || "Đăng ký thành công! Chúng tôi sẽ liên hệ ngay.");
                    form.reset();
                } else {
                    showFeedback(false, data.message || "Không thể gửi thông tin. Vui lòng kiểm tra lại.");
                }
            } catch (error) {
                showFeedback(false, "Lỗi kết nối máy chủ. Vui lòng thử lại sau.");
            } finally {
                setLoading(false);
            }
        });
    })();
</script>
