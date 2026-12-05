<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="vi" class="dark">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>THE AURELIA RESIDENCES — Biểu tượng sống thượng lưu ven biển</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,600;0,700;1,600&family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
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
                        noir: "#0A0A0C",
                        gold: "#D4AF37",
                        goldSoft: "#F3E5AB"
                    },
                    fontFamily: {
                        serif: ["'Playfair Display'", "serif"],
                        sans: ["'Plus Jakarta Sans'", "sans-serif"]
                    }
                }
            }
        };
    </script>
</head>
<body class="bg-noir font-sans text-stone-100 antialiased selection:bg-gold/30 selection:text-goldSoft">

<!-- Luxury Minimal Header -->
<header class="fixed inset-x-0 top-0 z-40 border-b border-gold/15 bg-noir/80 backdrop-blur-md">
    <div class="mx-auto flex max-w-6xl items-center justify-between px-6 py-4">
        <span class="font-serif text-lg font-bold tracking-wider text-gold">THE AURELIA</span>
        <button type="button"
                onclick="lenis.scrollTo('#register-form')"
                class="rounded-full border border-gold/50 bg-gold/10 px-5 py-2 text-xs font-semibold uppercase tracking-widest text-gold transition hover:bg-gold hover:text-noir">
            Nhận bảng giá VIP
        </button>
    </div>
</header>

<main>
    <!-- Fullscreen Architectural Parallax Hero -->
    <section id="hero-section" class="relative flex min-h-screen items-center overflow-hidden pt-20">
        <!-- Layered Architectural Visual Backdrop -->
        <div class="parallax-layer pointer-events-none absolute inset-0 -z-10 will-change-transform" data-speed="-18" aria-hidden="true">
            <img src="https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?auto=format&fit=crop&w=1200&q=85"
                 alt="The Aurelia Residences Architectural Villa"
                 class="h-full w-full object-cover opacity-45">
            <div class="absolute inset-0 bg-gradient-to-b from-noir/85 via-noir/65 to-noir"></div>
        </div>

        <div class="mx-auto w-full max-w-6xl px-6 py-24">
            <p class="hero-anim text-xs font-semibold uppercase tracking-[0.28em] text-gold">
                Oceanfront Signature Collection
            </p>

            <h1 class="mt-5 font-serif text-4xl font-bold leading-tight text-white sm:text-6xl lg:text-7xl">
                <span class="block overflow-hidden">
                    <span class="hero-line block">THE AURELIA</span>
                </span>
                <span class="block overflow-hidden">
                    <span class="hero-line block italic text-gold">Residences</span>
                </span>
            </h1>

            <p class="hero-anim mt-6 max-w-xl text-base leading-relaxed text-stone-300 sm:text-lg">
                Tuyệt tác kiến trúc 45 tầng hướng vịnh biển, kiến tạo chuẩn mực sống riêng tư và giá trị truyền đời cho 180 chủ nhân tinh hoa.
            </p>

            <div class="hero-anim mt-10 flex flex-wrap items-center gap-4">
                <button type="button"
                        onclick="lenis.scrollTo('#register-form')"
                        class="rounded-xl bg-gold px-7 py-3.5 text-sm font-bold uppercase tracking-wider text-noir shadow-lg shadow-gold/20 transition hover:brightness-110">
                    Tải Mặt Bằng &amp; Bảng Giá
                </button>
                <button type="button"
                        onclick="lenis.scrollTo('#amenities')"
                        class="rounded-xl border border-gold/35 px-6 py-3.5 text-sm font-medium text-goldSoft transition hover:border-gold">
                    Khám phá 3 phân khu tiện ích
                </button>
            </div>
        </div>
    </section>

    <!-- Project Scale Counters -->
    <section id="stats-section" class="border-y border-gold/15 bg-stone-950/70 py-14">
        <div class="mx-auto grid max-w-6xl grid-cols-2 gap-6 px-6 lg:grid-cols-4">
            <div class="scroll-card rounded-2xl border border-gold/20 bg-noir/80 p-6">
                <div class="font-serif text-4xl font-bold text-gold">
                    <span class="stat-number" data-target="45" data-decimals="0">0</span>
                </div>
                <p class="mt-2 text-xs uppercase tracking-widest text-stone-400">Tầng kiến trúc</p>
            </div>
            <div class="scroll-card rounded-2xl border border-gold/20 bg-noir/80 p-6">
                <div class="font-serif text-4xl font-bold text-gold">
                    <span class="stat-number" data-target="100" data-decimals="0">0</span>%
                </div>
                <p class="mt-2 text-xs uppercase tracking-widest text-stone-400">Căn hộ View Biển</p>
            </div>
            <div class="scroll-card rounded-2xl border border-gold/20 bg-noir/80 p-6">
                <div class="font-serif text-4xl font-bold text-gold">
                    <span class="stat-number" data-target="180" data-decimals="0">0</span>
                </div>
                <p class="mt-2 text-xs uppercase tracking-widest text-stone-400">Phiên bản giới hạn</p>
            </div>
            <div class="scroll-card rounded-2xl border border-gold/20 bg-noir/80 p-6">
                <div class="font-serif text-4xl font-bold text-gold">
                    <span class="stat-number" data-target="24" data-decimals="0">0</span>/7
                </div>
                <p class="mt-2 text-xs uppercase tracking-widest text-stone-400">Private Concierge</p>
            </div>
        </div>
    </section>

    <!-- 3 Amenity Zones (ScrollTrigger) -->
    <section id="amenities" class="mx-auto max-w-6xl px-6 py-24">
        <div class="mb-14 max-w-2xl">
            <span class="text-xs font-semibold uppercase tracking-[0.25em] text-gold">Đặc quyền cư dân</span>
            <h2 class="mt-3 font-serif text-3xl font-bold text-white sm:text-4xl">
                3 Phân Khu Tiện Ích Chuẩn Resort 6 Sao
            </h2>
        </div>

        <div class="grid gap-6 md:grid-cols-3">
            <article class="scroll-card rounded-3xl border border-gold/20 bg-stone-950/80 p-8">
                <span class="text-xs font-semibold tracking-widest text-gold">01 &bull; TẦNG 45</span>
                <h3 class="mt-3 font-serif text-2xl font-bold text-white">Skyline Infinity Pool</h3>
                <p class="mt-3 text-sm leading-relaxed text-stone-400">
                    Hồ bơi vô cực tràn bờ ở độ cao 180m ôm trọn đường chân trời vịnh biển cùng quầy Champagne Lounge riêng tư.
                </p>
            </article>

            <article class="scroll-card rounded-3xl border border-gold/20 bg-stone-950/80 p-8">
                <span class="text-xs font-semibold tracking-widest text-gold">02 &bull; TẦNG 12</span>
                <h3 class="mt-3 font-serif text-2xl font-bold text-white">Aurelia Wellness Spa</h3>
                <p class="mt-3 text-sm leading-relaxed text-stone-400">
                    Tổ hợp khoáng nóng Onsen Nhật Bản, phòng xông hơi đá muối Himalaya và liệu trình phục hồi năng lượng cá nhân hóa.
                </p>
            </article>

            <article class="scroll-card rounded-3xl border border-gold/20 bg-stone-950/80 p-8">
                <span class="text-xs font-semibold tracking-widest text-gold">03 &bull; BẾN DU THUYỀN</span>
                <h3 class="mt-3 font-serif text-2xl font-bold text-white">Private Marina Club</h3>
                <p class="mt-3 text-sm leading-relaxed text-stone-400">
                    Bến du thuyền định danh dành riêng cho cư dân cùng sảnh đón khách sang trọng kết nối trực tiếp đại lộ ven biển.
                </p>
            </article>
        </div>
    </section>

    <!-- Lead Form -->
    <section id="register-form" class="mx-auto max-w-6xl px-6 pb-32 pt-8">
        <div class="mx-auto max-w-2xl rounded-3xl border border-gold/30 bg-stone-950/90 p-8 shadow-2xl shadow-black/70 sm:p-10">
            <span class="text-xs font-semibold uppercase tracking-[0.22em] text-gold">Private Consultation</span>
            <h2 class="mt-2 font-serif text-2xl font-bold text-white sm:text-3xl">
                Nhận Bảng Giá &amp; Mặt Bằng Căn Hộ Đẹp Nhất
            </h2>
            <p class="mt-2 text-sm text-stone-400">
                Đăng ký để nhận bộ tài liệu chi tiết và lịch tham quan nhà mẫu riêng tư cùng chuyên viên cấp cao.
            </p>

            <form id="lead-capture-form"
                  data-endpoint="${pageContext.request.contextPath}/api/v1/leads"
                  class="mt-7 space-y-5"
                  novalidate>
                <div class="hidden" aria-hidden="true">
                    <label for="website_url">Website URL</label>
                    <input type="text" id="website_url" name="website_url" tabindex="-1" autocomplete="off">
                </div>

                <div>
                    <label for="fullName" class="mb-2 block text-sm font-medium text-stone-200">
                        Quý danh <span class="text-rose-400">*</span>
                    </label>
                    <input type="text" id="fullName" name="fullName" required placeholder="Ví dụ: Trần Minh Quân"
                           class="w-full rounded-xl border border-gold/25 bg-noir px-4 py-3 text-sm text-white placeholder-stone-500 outline-none focus:border-gold">
                </div>

                <div>
                    <label for="phone" class="mb-2 block text-sm font-medium text-stone-200">
                        Số điện thoại <span class="text-rose-400">*</span>
                    </label>
                    <input type="tel" id="phone" name="phone" required placeholder="Ví dụ: 0912345678"
                           class="w-full rounded-xl border border-gold/25 bg-noir px-4 py-3 text-sm text-white placeholder-stone-500 outline-none focus:border-gold">
                </div>

                <div>
                    <label for="note" class="mb-2 block text-sm font-medium text-stone-200">
                        Loại căn hộ quan tâm
                    </label>
                    <textarea id="note" name="note" rows="3"
                              placeholder="Ví dụ: Căn 3PN View Biển trực diện hoặc Penthouse..."
                              class="w-full rounded-xl border border-gold/25 bg-noir px-4 py-3 text-sm text-white placeholder-stone-500 outline-none focus:border-gold"></textarea>
                </div>

                <button type="submit" id="submit-btn"
                        class="w-full rounded-xl bg-gold px-6 py-3.5 text-sm font-bold uppercase tracking-wider text-noir transition hover:brightness-110 disabled:opacity-60">
                    <span id="submit-btn-text">Nhận Tài Liệu &amp; Bảng Giá</span>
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
        <a href="${pageContext.request.contextPath}/?note=Đặt+làm+trang+tương+tự+Demo+Bất+Động+Sản#register-form"
           class="rounded-full bg-[#0C66E4] px-4 py-1.5 font-semibold text-white transition hover:bg-[#0055CC]">
            Đặt làm trang tương tự
        </a>
    </div>
</div>

<script src="${pageContext.request.contextPath}/assets/js/motion-core.js"></script>
</body>
</html>
