<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="vi" class="dark">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>NEXTGEN SUMMIT 2026 — Hội Nghị Công Nghệ &amp; AI</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=JetBrains+Mono:wght@400;600&family=Plus+Jakarta+Sans:wght@400;500;600;700&family=Space+Grotesk:wght@600;700&display=swap" rel="stylesheet">
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/lenis@1.1.18/dist/lenis.css">
    <script src="https://cdn.jsdelivr.net/npm/lenis@1.1.18/dist/lenis.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/gsap@3.12.7/dist/gsap.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/gsap@3.12.7/dist/ScrollTrigger.min.js"></script>
    <script>
        tailwind.config = {
            darkMode: "class",
            theme: {
                extend: {
                    colors: {
                        abyss: "#050816",
                        neonPurple: "#8B5CF6",
                        neonCyan: "#06B6D4"
                    },
                    fontFamily: {
                        display: ["'Space Grotesk'", "sans-serif"],
                        sans: ["'Plus Jakarta Sans'", "sans-serif"],
                        mono: ["'JetBrains Mono'", "monospace"]
                    }
                }
            }
        };
    </script>
</head>
<body class="bg-abyss font-sans text-slate-100 antialiased selection:bg-neonCyan/30 selection:text-neonCyan">

<header class="sticky top-0 z-40 border-b border-white/10 bg-abyss/80 backdrop-blur-md">
    <div class="mx-auto flex max-w-6xl items-center justify-between px-6 py-4">
        <span class="font-display text-lg font-bold tracking-tight text-white">
            NEXTGEN <span class="text-neonCyan">SUMMIT 2026</span>
        </span>
        <button type="button"
                onclick="lenis.scrollTo('#tickets')"
                class="rounded-xl bg-gradient-to-r from-neonPurple to-neonCyan px-4 py-2 font-display text-xs font-bold text-abyss transition hover:brightness-110">
            Giữ vé sớm
        </button>
    </div>
</header>

<main>
    <!-- Hero -->
    <section id="hero-section" class="relative overflow-hidden py-24 md:py-32">
        <div class="pointer-events-none absolute inset-0 -z-10 overflow-hidden" aria-hidden="true">
            <img src="https://images.unsplash.com/photo-1540575467063-178a50c2df87?auto=format&fit=crop&w=1200&q=85"
                 alt="NextGen Summit 2026 Stage"
                 class="h-full w-full object-cover opacity-35">
            <div class="absolute inset-0 bg-gradient-to-b from-abyss/85 via-abyss/75 to-abyss"></div>
            <div class="hero-parallax-glow absolute -top-24 left-1/3 h-96 w-96 rounded-full bg-neonPurple/25 blur-[120px] will-change-transform" data-depth="20"></div>
            <div class="hero-parallax-glow absolute bottom-0 right-1/4 h-80 w-80 rounded-full bg-neonCyan/20 blur-[120px] will-change-transform" data-depth="-16"></div>
        </div>

        <div class="mx-auto max-w-6xl px-6">
            <span class="hero-anim inline-flex items-center gap-2 rounded-full border border-neonCyan/35 bg-neonCyan/10 px-4 py-1.5 font-mono text-xs text-neonCyan">
                18.08.2026 &bull; TP. HỒ CHÍ MINH &amp; LIVESTREAM
            </span>

            <h1 class="mt-6 font-display text-4xl font-bold leading-tight text-white sm:text-6xl lg:text-7xl">
                <span class="block overflow-hidden">
                    <span class="hero-line block">Kỷ Nguyên AI Agents</span>
                </span>
                <span class="block overflow-hidden">
                    <span class="hero-line block bg-gradient-to-r from-neonPurple to-neonCyan bg-clip-text text-transparent">
                        &amp; Hạ Tầng Doanh Nghiệp
                    </span>
                </span>
            </h1>

            <p class="hero-anim mt-6 max-w-2xl text-base leading-relaxed text-slate-300 sm:text-lg">
                Quy tụ hơn 20+ lãnh đạo công nghệ, kiến trúc sư AI và Founder chia sẻ thực chiến về tự động hóa vận hành và mở rộng quy mô sản phẩm.
            </p>

            <div class="hero-anim mt-10 flex flex-wrap items-center gap-4">
                <button type="button"
                        onclick="lenis.scrollTo('#tickets')"
                        class="rounded-xl bg-gradient-to-r from-neonPurple to-neonCyan px-7 py-3.5 font-display text-sm font-bold text-abyss shadow-lg shadow-neonPurple/25 transition hover:brightness-110">
                    Chọn hạng vé tham dự
                </button>
                <button type="button"
                        onclick="lenis.scrollTo('#register-form')"
                        class="rounded-xl border border-white/15 bg-white/5 px-6 py-3.5 font-display text-sm font-semibold text-white transition hover:border-neonCyan">
                    Đăng ký giữ chỗ ngay
                </button>
            </div>
        </div>
    </section>

    <!-- Event Scale Counters -->
    <section id="stats-section" class="mx-auto max-w-6xl px-6 pb-16">
        <div class="grid grid-cols-2 gap-4 rounded-3xl border border-white/10 bg-white/[0.03] p-6 backdrop-blur-md lg:grid-cols-4 lg:gap-8">
            <div class="scroll-card p-3">
                <div class="font-display text-3xl font-bold text-neonCyan sm:text-4xl">
                    <span class="stat-number" data-target="1500" data-decimals="0">0</span>+
                </div>
                <p class="mt-1 font-mono text-xs text-slate-400">Khách tham dự</p>
            </div>
            <div class="scroll-card p-3">
                <div class="font-display text-3xl font-bold text-neonPurple sm:text-4xl">
                    <span class="stat-number" data-target="24" data-decimals="0">0</span>
                </div>
                <p class="mt-1 font-mono text-xs text-slate-400">Diễn giả đầu ngành</p>
            </div>
            <div class="scroll-card p-3">
                <div class="font-display text-3xl font-bold text-white sm:text-4xl">
                    <span class="stat-number" data-target="12" data-decimals="0">0</span>
                </div>
                <p class="mt-1 font-mono text-xs text-slate-400">Phiên Deep-Dive Tech</p>
            </div>
            <div class="scroll-card p-3">
                <div class="font-display text-3xl font-bold text-neonCyan sm:text-4xl">
                    <span class="stat-number" data-target="48" data-decimals="0">0</span>h
                </div>
                <p class="mt-1 font-mono text-xs text-slate-400">Ưu đãi Early Bird còn lại</p>
            </div>
        </div>
    </section>

    <!-- Infinite Speaker Marquee -->
    <section class="border-y border-white/10 bg-slate-950/60 py-6">
        <div class="marquee-wrapper relative overflow-hidden" data-duration="22">
            <div class="marquee-track flex w-max items-center will-change-transform">
                <div class="marquee-group flex shrink-0 items-center gap-6 pr-6">
                    <span class="rounded-full border border-neonPurple/35 bg-neonPurple/10 px-5 py-2 font-mono text-xs text-purple-200">
                        Nguyễn Hoàng Nam &bull; VP of AI, NexusTech
                    </span>
                    <span class="rounded-full border border-neonCyan/35 bg-neonCyan/10 px-5 py-2 font-mono text-xs text-cyan-200">
                        Lê Minh Phương &bull; Chief Architect, CloudVN
                    </span>
                    <span class="rounded-full border border-neonPurple/35 bg-neonPurple/10 px-5 py-2 font-mono text-xs text-purple-200">
                        David Tran &bull; Principal ML Engineer
                    </span>
                    <span class="rounded-full border border-neonCyan/35 bg-neonCyan/10 px-5 py-2 font-mono text-xs text-cyan-200">
                        Phạm Gia Huy &bull; Founder, AutomateOps
                    </span>
                </div>
                <div class="marquee-group flex shrink-0 items-center gap-6 pr-6" aria-hidden="true">
                    <span class="rounded-full border border-neonPurple/35 bg-neonPurple/10 px-5 py-2 font-mono text-xs text-purple-200">
                        Nguyễn Hoàng Nam &bull; VP of AI, NexusTech
                    </span>
                    <span class="rounded-full border border-neonCyan/35 bg-neonCyan/10 px-5 py-2 font-mono text-xs text-cyan-200">
                        Lê Minh Phương &bull; Chief Architect, CloudVN
                    </span>
                    <span class="rounded-full border border-neonPurple/35 bg-neonPurple/10 px-5 py-2 font-mono text-xs text-purple-200">
                        David Tran &bull; Principal ML Engineer
                    </span>
                    <span class="rounded-full border border-neonCyan/35 bg-neonCyan/10 px-5 py-2 font-mono text-xs text-cyan-200">
                        Phạm Gia Huy &bull; Founder, AutomateOps
                    </span>
                </div>
            </div>
        </div>
    </section>

    <!-- Interactive Tickets (Standard vs VIP) -->
    <section id="tickets" class="mx-auto max-w-5xl px-6 py-20">
        <div class="mb-12 text-center">
            <span class="font-mono text-xs uppercase tracking-widest text-neonCyan">// PASSES &amp; ACCESS</span>
            <h2 class="mt-2 font-display text-3xl font-bold text-white sm:text-4xl">Chọn Hạng Vé Tham Dự</h2>
        </div>

        <div class="grid gap-6 md:grid-cols-2">
            <article class="scroll-card flex flex-col justify-between rounded-3xl border border-white/10 bg-white/[0.03] p-8">
                <div>
                    <h3 class="font-display text-2xl font-bold text-white">STANDARD PASS</h3>
                    <div class="mt-4 font-display text-3xl font-bold text-neonCyan">790.000đ</div>
                    <ul class="mt-6 space-y-3 text-sm text-slate-300">
                        <li>&check; Tham dự toàn bộ phiên Keynote &amp; Expo</li>
                        <li>&check; Tài liệu Slide PDF &amp; Record sau sự kiện</li>
                        <li>&check; Teabreak &amp; Networking Zone</li>
                    </ul>
                </div>
                <button type="button"
                        data-select-plan="Vé STANDARD PASS (790.000đ)"
                        class="mt-8 w-full rounded-xl border border-neonCyan/40 bg-neonCyan/10 px-5 py-3 font-display text-sm font-bold text-neonCyan transition hover:bg-neonCyan hover:text-abyss">
                    Chọn Standard Pass
                </button>
            </article>

            <article class="scroll-card flex flex-col justify-between rounded-3xl border-2 border-neonPurple bg-gradient-to-b from-neonPurple/15 to-abyss p-8 shadow-2xl shadow-neonPurple/20">
                <div>
                    <div class="flex items-center justify-between">
                        <h3 class="font-display text-2xl font-bold text-white">VIP EXECUTIVE</h3>
                        <span class="rounded-full bg-neonPurple px-3 py-1 font-mono text-[11px] font-bold text-white">Giới hạn 100 vé</span>
                    </div>
                    <div class="mt-4 font-display text-3xl font-bold text-white">2.490.000đ</div>
                    <ul class="mt-6 space-y-3 text-sm text-slate-200">
                        <li>&check; Ghế ngồi hàng đầu VIP Zone</li>
                        <li>&check; Tham gia Workshop thực hành AI Agents 1:1</li>
                        <li>&check; Tiệc tối Private Networking cùng 24 Diễn giả</li>
                    </ul>
                </div>
                <button type="button"
                        data-select-plan="Vé VIP EXECUTIVE (2.490.000đ)"
                        class="mt-8 w-full rounded-xl bg-gradient-to-r from-neonPurple to-neonCyan px-5 py-3 font-display text-sm font-bold text-abyss transition hover:brightness-110">
                    Chọn VIP Executive
                </button>
            </article>
        </div>
    </section>

    <!-- Lead Form -->
    <section id="register-form" class="mx-auto max-w-6xl px-6 pb-32 pt-8">
        <div class="mx-auto max-w-2xl rounded-3xl border border-white/10 bg-slate-950/90 p-8 shadow-2xl sm:p-10">
            <span class="font-mono text-xs uppercase tracking-widest text-neonCyan">// RESERVE YOUR SEAT</span>
            <h2 class="mt-2 font-display text-2xl font-bold text-white sm:text-3xl">Đăng ký giữ vé tham dự</h2>

            <form id="lead-capture-form"
                  data-endpoint="${pageContext.request.contextPath}/api/v1/leads"
                  class="mt-7 space-y-5"
                  novalidate>
                <div class="hidden" aria-hidden="true">
                    <label for="website_url">Website URL</label>
                    <input type="text" id="website_url" name="website_url" tabindex="-1" autocomplete="off">
                </div>

                <div>
                    <label for="fullName" class="mb-2 block text-sm font-medium text-slate-200">
                        Họ và tên <span class="text-rose-400">*</span>
                    </label>
                    <input type="text" id="fullName" name="fullName" required placeholder="Ví dụ: Đỗ Quang Minh"
                           class="w-full rounded-xl border border-white/15 bg-abyss px-4 py-3 text-sm text-white placeholder-slate-500 outline-none focus:border-neonCyan">
                </div>

                <div>
                    <label for="phone" class="mb-2 block text-sm font-medium text-slate-200">
                        Số điện thoại <span class="text-rose-400">*</span>
                    </label>
                    <input type="tel" id="phone" name="phone" required placeholder="Ví dụ: 0912345678"
                           class="w-full rounded-xl border border-white/15 bg-abyss px-4 py-3 text-sm text-white placeholder-slate-500 outline-none focus:border-neonCyan">
                </div>

                <div>
                    <label for="note" class="mb-2 block text-sm font-medium text-slate-200">
                        Hạng vé &amp; thông tin xuất hóa đơn (nếu có)
                    </label>
                    <textarea id="note" name="note" rows="3"
                              placeholder="Ví dụ: Đăng ký 2 vé VIP Executive..."
                              class="w-full rounded-xl border border-white/15 bg-abyss px-4 py-3 text-sm text-white placeholder-slate-500 outline-none focus:border-neonCyan"></textarea>
                </div>

                <button type="submit" id="submit-btn"
                        class="w-full rounded-xl bg-gradient-to-r from-neonPurple to-neonCyan px-6 py-3.5 font-display text-sm font-bold text-abyss transition hover:brightness-110 disabled:opacity-60">
                    <span id="submit-btn-text">Giữ vé ngay</span>
                </button>

                <div id="form-feedback" class="hidden rounded-xl border px-4 py-3 text-sm" role="status" aria-live="polite"></div>
            </form>
        </div>
    </section>
</main>

<!-- Floating Demo Bar -->
<div id="floating-demo-bar" class="fixed bottom-4 left-1/2 z-50 w-[94%] max-w-2xl -translate-x-1/2 rounded-2xl border border-[#DFE1E6] bg-white/90 px-4 py-3 text-[#172B4D] shadow-lg backdrop-blur-xl">
    <div class="flex flex-wrap items-center justify-between gap-3 text-xs">
        <div class="flex items-center gap-2 text-[#44546F]">
            <span class="inline-flex items-baseline text-[14px] tracking-[-0.03em]">
                <span class="font-bold text-[#0C66E4]">landing</span><span class="font-normal text-[#172B4D]">studio.</span>
            </span>
            <span class="text-[#DFE1E6]">&mdash;</span>
            <a href="${pageContext.request.contextPath}/" class="font-semibold text-[#0C66E4] hover:underline">
                &larr; Quay lại trang chủ
            </a>
        </div>
        <a href="${pageContext.request.contextPath}/?note=Đặt+làm+trang+tương+tự+Demo+Sự+Kiện+NextGen+Summit#register-form"
           class="rounded-full bg-[#0C66E4] px-4 py-1.5 font-semibold text-white transition hover:bg-[#0055CC]">
            Đặt làm trang tương tự
        </a>
    </div>
</div>

<script src="${pageContext.request.contextPath}/assets/js/motion-core.js"></script>
</body>
</html>
