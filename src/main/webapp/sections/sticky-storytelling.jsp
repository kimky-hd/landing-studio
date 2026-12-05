<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!-- Sticky Storytelling Section -->
<section id="storytelling" class="mx-auto max-w-6xl px-6 py-24">
    <div class="mb-14 max-w-2xl">
        <span class="text-xs font-semibold uppercase tracking-wider text-indigo-400">Quy trình vận hành khép kín</span>
        <h2 class="mt-2 text-3xl font-bold tracking-tight text-white sm:text-4xl">
            Từ trải nghiệm thị giác đến chuyển đổi Lead thực tế
        </h2>
        <p class="mt-3 text-sm leading-relaxed text-slate-400 sm:text-base">
            Mỗi bước đều được tối ưu đồng bộ giữa chuyển động mượt mà ở Frontend và tốc độ xử lý ở Backend.
        </p>
    </div>

    <div class="grid items-start gap-10 lg:grid-cols-12 lg:gap-12">
        <!-- Sticky Left Visual Frame -->
        <div class="lg:sticky lg:top-24 lg:col-span-5">
            <div class="relative min-h-[300px] overflow-hidden rounded-3xl border border-slate-800 bg-panel/85 p-7 shadow-2xl shadow-black/40 backdrop-blur-md sm:min-h-[340px]">
                <div class="story-visual will-change-transform" data-story-panel="0">
                    <span class="inline-flex rounded-full bg-indigo-500/15 px-3 py-1 text-xs font-semibold text-indigo-300">
                        Bước 01 &bull; Motion Core
                    </span>
                    <h3 class="mt-5 text-2xl font-bold text-white">Tương tác 60fps giữ chân người dùng</h3>
                    <p class="mt-3 text-sm leading-relaxed text-slate-300">
                        Lenis kết hợp GSAP ScrollTrigger giúp mọi chuyển động chỉ dùng GPU transform &amp; opacity,
                        không giật khung hình trên cả desktop và thiết bị di động.
                    </p>
                    <div class="mt-6 rounded-2xl border border-slate-800 bg-slate-950/80 p-4 font-mono text-xs text-cyan-300">
                        gsap.matchMedia() &rarr; Desktop Parallax + Mobile Light
                    </div>
                </div>

                <div class="story-visual pointer-events-none absolute inset-7 opacity-0 will-change-transform" data-story-panel="1">
                    <span class="inline-flex rounded-full bg-cyan-500/15 px-3 py-1 text-xs font-semibold text-cyan-300">
                        Bước 02 &bull; Lead Gateway
                    </span>
                    <h3 class="mt-5 text-2xl font-bold text-white">Chuẩn hóa &amp; Chống Spam đa lớp</h3>
                    <p class="mt-3 text-sm leading-relaxed text-slate-300">
                        Xác thực API key theo từng chiến dịch qua <code class="text-cyan-300">X-Client-Key</code>,
                        chặn bot tự động bằng Honeypot và kiểm tra số điện thoại Việt Nam trước khi lưu MySQL.
                    </p>
                    <div class="mt-6 rounded-2xl border border-slate-800 bg-slate-950/80 p-4 font-mono text-xs text-emerald-300">
                        HikariCP Pool &rarr; INSERT INTO Leads (UTM + IP)
                    </div>
                </div>

                <div class="story-visual pointer-events-none absolute inset-7 opacity-0 will-change-transform" data-story-panel="2">
                    <span class="inline-flex rounded-full bg-emerald-500/15 px-3 py-1 text-xs font-semibold text-emerald-300">
                        Bước 03 &bull; Instant Alert
                    </span>
                    <h3 class="mt-5 text-2xl font-bold text-white">Đẩy thông báo Zalo OA &amp; Webhook</h3>
                    <p class="mt-3 text-sm leading-relaxed text-slate-300">
                        Ngay khi khách bấm gửi, thông tin Lead được gửi bất đồng bộ qua Zalo OA OpenAPI v3
                        (tự động refresh token khi hết hạn) và Webhook tới đội ngũ tư vấn.
                    </p>
                    <div class="mt-6 rounded-2xl border border-slate-800 bg-slate-950/80 p-4 font-mono text-xs text-amber-300">
                        Zalo OA v3 + OAuth v4 Auto-Refresh + Webhook
                    </div>
                </div>
            </div>
        </div>

        <!-- Right Scrollable Story Steps -->
        <div class="space-y-8 lg:col-span-7 lg:space-y-12">
            <article class="story-step rounded-2xl border border-slate-800 bg-panel/60 p-7 transition-colors" data-story-step="0">
                <div class="flex items-center gap-3">
                    <span class="flex h-9 w-9 items-center justify-center rounded-xl bg-indigo-500/15 text-sm font-bold text-indigo-300">01</span>
                    <h3 class="text-xl font-semibold text-white">Thu hút ngay từ giây đầu tiên</h3>
                </div>
                <p class="mt-3 text-sm leading-relaxed text-slate-400">
                    Hero Parallax phản hồi theo con trỏ chuột và hiệu ứng chữ stagger dẫn dắt ánh nhìn tự nhiên vào
                    thông điệp giá trị cốt lõi và nút kêu gọi hành động.
                </p>
            </article>

            <article class="story-step rounded-2xl border border-slate-800 bg-panel/60 p-7 transition-colors" data-story-step="1">
                <div class="flex items-center gap-3">
                    <span class="flex h-9 w-9 items-center justify-center rounded-xl bg-cyan-500/15 text-sm font-bold text-cyan-300">02</span>
                    <h3 class="text-xl font-semibold text-white">Thu thập dữ liệu sạch &amp; chính xác</h3>
                </div>
                <p class="mt-3 text-sm leading-relaxed text-slate-400">
                    Mọi lead đều đi kèm nguồn chiến dịch (<code class="text-slate-300">utm_source</code>,
                    <code class="text-slate-300">utm_medium</code>, <code class="text-slate-300">utm_campaign</code>)
                    và URL trang gốc để đội Marketing đo lường hiệu quả chính xác.
                </p>
            </article>

            <article class="story-step rounded-2xl border border-slate-800 bg-panel/60 p-7 transition-colors" data-story-step="2">
                <div class="flex items-center gap-3">
                    <span class="flex h-9 w-9 items-center justify-center rounded-xl bg-emerald-500/15 text-sm font-bold text-emerald-300">03</span>
                    <h3 class="text-xl font-semibold text-white">Chốt sale nhanh trong khung giờ vàng</h3>
                </div>
                <p class="mt-3 text-sm leading-relaxed text-slate-400">
                    Báo Lead trực tiếp về Zalo OA hoặc n8n/Make Webhook trong vài trăm mili-giây, giúp nhân viên kinh doanh
                    liên hệ khách hàng ngay khi nhu cầu còn nóng nhất.
                </p>
            </article>
        </div>
    </div>
</section>
