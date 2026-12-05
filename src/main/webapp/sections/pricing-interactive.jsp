<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!-- Interactive Pricing Section -->
<section id="pricing" class="mx-auto max-w-6xl px-6 py-20">
    <div class="mx-auto mb-14 max-w-2xl text-center">
        <span class="text-xs font-semibold uppercase tracking-wider text-cyan-400">Gói triển khai linh hoạt</span>
        <h2 class="mt-2 text-3xl font-bold tracking-tight text-white sm:text-4xl">
            Chọn giải pháp phù hợp với chiến dịch của bạn
        </h2>
        <p class="mt-3 text-sm text-slate-400 sm:text-base">
            Bấm chọn gói để tự động điền thông tin vào biểu mẫu đăng ký bên dưới.
        </p>
    </div>

    <div class="grid gap-6 lg:grid-cols-3">
        <!-- Standard Plan -->
        <article class="scroll-card flex flex-col justify-between rounded-3xl border border-slate-800 bg-panel/70 p-8 backdrop-blur-sm">
            <div>
                <h3 class="text-lg font-semibold text-white">Tiêu Chuẩn</h3>
                <p class="mt-2 text-sm text-slate-400">Phù hợp cho chiến dịch ra mắt sản phẩm hoặc sự kiện ngắn hạn.</p>
                <div class="mt-6 flex items-baseline gap-1">
                    <span class="text-3xl font-bold text-white">4.900.000đ</span>
                    <span class="text-xs text-slate-400">/ dự án</span>
                </div>
                <ul class="mt-6 space-y-3 text-sm text-slate-300">
                    <li>&check; Motion Landing Page chuẩn 60fps</li>
                    <li>&check; Tích hợp Lead Gateway &amp; MySQL 8</li>
                    <li>&check; Chống spam Honeypot &amp; UTM Tracking</li>
                    <li>&check; Hỗ trợ Webhook cơ bản</li>
                </ul>
            </div>
            <button type="button"
                    data-select-plan="Gói Tiêu Chuẩn"
                    class="mt-8 w-full rounded-xl border border-slate-700 bg-slate-900 px-5 py-3 text-sm font-semibold text-white transition hover:border-indigo-400 hover:bg-slate-800">
                Chọn Gói Tiêu Chuẩn
            </button>
        </article>

        <!-- Pro Plan (Highlighted) -->
        <article class="scroll-card relative flex flex-col justify-between rounded-3xl bg-gradient-to-b from-indigo-500/70 via-cyan-500/50 to-slate-800 p-[1.5px] shadow-2xl shadow-indigo-500/20">
            <div class="flex h-full flex-col justify-between rounded-[22px] bg-slate-950/95 p-8">
                <div>
                    <div class="flex items-center justify-between gap-2">
                        <h3 class="text-lg font-semibold text-white">Chuyên Nghiệp</h3>
                        <span class="rounded-full bg-gradient-to-r from-indigo-500 to-cyan-400 px-3 py-0.5 text-[11px] font-bold text-slate-950">
                            Đề xuất
                        </span>
                    </div>
                    <p class="mt-2 text-sm text-slate-400">Tối ưu chuyển đổi toàn diện cho doanh nghiệp chạy Ads đa kênh.</p>
                    <div class="mt-6 flex items-baseline gap-1">
                        <span class="text-3xl font-bold text-white">9.900.000đ</span>
                        <span class="text-xs text-slate-400">/ dự án</span>
                    </div>
                    <ul class="mt-6 space-y-3 text-sm text-slate-200">
                        <li>&check; Trọn bộ 6 Motion Section tương tác</li>
                        <li>&check; Zalo OA OpenAPI v3 + Auto Refresh Token</li>
                        <li>&check; Đồng bộ Webhook (n8n / Make / CRM)</li>
                        <li>&check; Tối ưu tốc độ &amp; SEO kỹ thuật</li>
                    </ul>
                </div>
                <button type="button"
                        data-select-plan="Gói Chuyên Nghiệp"
                        class="mt-8 w-full rounded-xl bg-gradient-to-r from-indigo-500 to-cyan-500 px-5 py-3 text-sm font-semibold text-slate-950 shadow-lg shadow-indigo-500/25 transition hover:brightness-110">
                    Chọn Gói Chuyên Nghiệp
                </button>
            </div>
        </article>

        <!-- Enterprise Plan -->
        <article class="scroll-card flex flex-col justify-between rounded-3xl border border-slate-800 bg-panel/70 p-8 backdrop-blur-sm">
            <div>
                <h3 class="text-lg font-semibold text-white">Cao Cấp</h3>
                <p class="mt-2 text-sm text-slate-400">Kiến trúc đa thương hiệu, phân quyền nhiều Landing Page tập trung.</p>
                <div class="mt-6 flex items-baseline gap-1">
                    <span class="text-3xl font-bold text-white">18.500.000đ</span>
                    <span class="text-xs text-slate-400">/ hệ thống</span>
                </div>
                <ul class="mt-6 space-y-3 text-sm text-slate-300">
                    <li>&check; Thiết kế Motion Storytelling độc quyền</li>
                    <li>&check; Multi-tenant API Key Gateway</li>
                    <li>&check; Báo Lead Zalo OA + Telegram + Webhook</li>
                    <li>&check; Triển khai Tomcat &amp; hỗ trợ vận hành 6 tháng</li>
                </ul>
            </div>
            <button type="button"
                    data-select-plan="Gói Cao Cấp"
                    class="mt-8 w-full rounded-xl border border-slate-700 bg-slate-900 px-5 py-3 text-sm font-semibold text-white transition hover:border-cyan-400 hover:bg-slate-800">
                Chọn Gói Cao Cấp
            </button>
        </article>
    </div>
</section>
