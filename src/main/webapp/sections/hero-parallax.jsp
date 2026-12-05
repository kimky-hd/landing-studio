<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!-- Hero Parallax Section -->
<section id="hero-section" class="relative flex min-h-[88vh] items-center overflow-hidden">
    <!-- Mouse-reactive ambient glow layers (desktop GPU transform only) -->
    <div class="pointer-events-none absolute inset-0 -z-10 overflow-hidden" aria-hidden="true">
        <div class="hero-parallax-glow absolute -top-28 left-1/4 h-[28rem] w-[28rem] rounded-full bg-indigo-600/25 blur-3xl will-change-transform"
             data-depth="24"></div>
        <div class="hero-parallax-glow absolute bottom-0 right-1/5 h-[24rem] w-[24rem] rounded-full bg-cyan-500/15 blur-3xl will-change-transform"
             data-depth="-18"></div>
    </div>

    <div class="mx-auto w-full max-w-6xl px-6 py-20 md:py-28">
        <div class="max-w-3xl">
            <span class="hero-anim inline-flex items-center gap-2 rounded-full border border-indigo-500/30 bg-indigo-500/10 px-3.5 py-1 text-xs font-medium text-indigo-300">
                <span class="h-1.5 w-1.5 rounded-full bg-cyan-400"></span>
                Motion Experience &amp; Centralized Lead Gateway
            </span>

            <h1 class="hero-anim mt-6 text-4xl font-bold leading-tight tracking-tight text-white sm:text-5xl md:text-6xl">
                Chuyển đổi khách hàng vượt trội với
                <span class="bg-gradient-to-r from-indigo-400 via-cyan-300 to-emerald-300 bg-clip-text text-transparent">
                    Motion Landing Page
                </span>
            </h1>

            <p class="hero-anim mt-6 max-w-2xl text-base leading-relaxed text-slate-300 sm:text-lg">
                Kết hợp chuyển động mượt mà 60fps từ Lenis &amp; GSAP ScrollTrigger cùng hệ thống Lead Gateway tập trung
                chuẩn Jakarta EE 10 — lọc spam bằng Honeypot và báo Lead qua Zalo OA &amp; Webhook theo thời gian thực.
            </p>

            <div class="hero-anim mt-10 flex flex-wrap items-center gap-4">
                <button type="button"
                        onclick="lenis.scrollTo('#register-form')"
                        class="inline-flex items-center gap-2 rounded-xl bg-gradient-to-r from-indigo-500 to-cyan-500 px-6 py-3.5 text-sm font-semibold text-slate-950 shadow-lg shadow-indigo-500/25 transition hover:brightness-110 active:scale-[0.99]">
                    Nhận tư vấn triển khai ngay
                    <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M19 9l-7 7-7-7"/>
                    </svg>
                </button>
                <button type="button"
                        onclick="lenis.scrollTo('#pricing')"
                        class="inline-flex items-center gap-2 rounded-xl border border-slate-700/80 bg-slate-900/70 px-5 py-3.5 text-sm font-medium text-slate-200 transition hover:border-cyan-400/50 hover:text-white">
                    Xem bảng giá dịch vụ
                </button>
            </div>
        </div>
    </div>
</section>
