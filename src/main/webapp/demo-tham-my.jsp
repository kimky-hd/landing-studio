<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AURA CLINIC — Viện Thẩm Mỹ &amp; Nha Khoa Chuẩn Y Khoa</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Playfair+Display:wght@600;700&family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap" rel="stylesheet">
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/lenis@1.1.18/dist/lenis.css">
    <script src="https://cdn.jsdelivr.net/npm/lenis@1.1.18/dist/lenis.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/gsap@3.12.7/dist/gsap.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/gsap@3.12.7/dist/ScrollTrigger.min.js"></script>
    <script>
        tailwind.config = {
            theme: {
                extend: {
                    colors: {
                        pearl: "#FAF9F6",
                        charcoal: "#1C1917",
                        champagne: "#C5A059"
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
<body class="bg-pearl font-sans text-charcoal antialiased selection:bg-champagne/25 selection:text-charcoal">

<header class="sticky top-0 z-40 border-b border-stone-200/80 bg-pearl/85 backdrop-blur-md">
    <div class="mx-auto flex max-w-6xl items-center justify-between px-6 py-4">
        <span class="font-serif text-xl font-bold tracking-wide text-charcoal">
            AURA <span class="text-champagne">CLINIC</span>
        </span>
        <button type="button"
                onclick="lenis.scrollTo('#register-form')"
                class="rounded-full bg-charcoal px-5 py-2.5 text-xs font-semibold text-pearl transition hover:bg-champagne hover:text-charcoal">
            Đặt lịch thăm khám
        </button>
    </div>
</header>

<main>
    <!-- Gentle Luxury Hero -->
    <section id="hero-section" class="relative overflow-hidden py-24 md:py-32">
        <div class="pointer-events-none absolute inset-0 -z-10" aria-hidden="true">
            <img src="https://images.unsplash.com/photo-1629909613654-28e377c37b09?auto=format&fit=crop&w=1200&q=85"
                 alt="Aura Clinic Interior"
                 class="h-full w-full object-cover opacity-35">
            <div class="absolute inset-0 bg-gradient-to-r from-pearl via-pearl/92 to-pearl/65"></div>
        </div>
        <div class="mx-auto max-w-6xl px-6">
            <div class="max-w-3xl">
                <span class="hero-anim inline-flex items-center gap-2 rounded-full border border-champagne/40 bg-white px-4 py-1.5 text-xs font-medium text-champagne">
                    Medical Aesthetics &amp; Porcelain Dentistry
                </span>

                <h1 class="mt-6 font-serif text-4xl font-bold leading-tight text-charcoal sm:text-6xl">
                    <span class="block overflow-hidden">
                        <span class="hero-line block">Vẻ đẹp tự nhiên,</span>
                    </span>
                    <span class="block overflow-hidden">
                        <span class="hero-line block text-champagne">An toàn chuẩn y khoa.</span>
                    </span>
                </h1>

                <p class="hero-anim mt-6 max-w-2xl text-base leading-relaxed text-stone-600 sm:text-lg">
                    Tại AURA CLINIC, mọi phác đồ trẻ hóa da và thẩm mỹ nụ cười đều được cá nhân hóa 1:1 bởi đội ngũ bác sĩ chuyên khoa trên 12 năm kinh nghiệm.
                </p>

                <div class="hero-anim mt-10 flex flex-wrap items-center gap-4">
                    <button type="button"
                            onclick="lenis.scrollTo('#register-form')"
                            class="rounded-xl bg-charcoal px-7 py-3.5 text-sm font-semibold text-pearl shadow-lg shadow-stone-900/10 transition hover:bg-champagne hover:text-charcoal">
                        Đặt lịch thăm khám ưu tiên
                    </button>
                    <button type="button"
                            onclick="lenis.scrollTo('#journey')"
                            class="rounded-xl border border-stone-300 bg-white px-6 py-3.5 text-sm font-medium text-charcoal transition hover:border-champagne">
                        Xem quy trình 4 bước
                    </button>
                </div>
            </div>
        </div>
    </section>

    <!-- 4-Step Medical Treatment Journey -->
    <section id="journey" class="mx-auto max-w-6xl px-6 py-20">
        <div class="mb-14 max-w-2xl">
            <span class="text-xs font-semibold uppercase tracking-widest text-champagne">Quy trình điều trị 4 bước</span>
            <h2 class="mt-2 font-serif text-3xl font-bold text-charcoal sm:text-4xl">
                Minh bạch từng bước — An tâm trọn vẹn
            </h2>
        </div>

        <div class="grid gap-6 md:grid-cols-2 lg:grid-cols-4">
            <article class="scroll-card rounded-3xl border border-stone-200 bg-white p-7 shadow-sm">
                <span class="font-serif text-2xl font-bold text-champagne">01</span>
                <h3 class="mt-4 text-lg font-bold text-charcoal">Soi da &amp; Scan 3D</h3>
                <p class="mt-2 text-sm leading-relaxed text-stone-600">
                    Phân tích cấu trúc da đa tầng hoặc quét cung hàm 3D iTero, dự đoán trước kết quả trực quan.
                </p>
            </article>

            <article class="scroll-card rounded-3xl border border-stone-200 bg-white p-7 shadow-sm">
                <span class="font-serif text-2xl font-bold text-champagne">02</span>
                <h3 class="mt-4 text-lg font-bold text-charcoal">Phác đồ Bác sĩ 1:1</h3>
                <p class="mt-2 text-sm leading-relaxed text-stone-600">
                    Bác sĩ chuyên khoa trực tiếp hội chẩn, minh bạch chi phí trọn gói và vật liệu chính hãng.
                </p>
            </article>

            <article class="scroll-card rounded-3xl border border-stone-200 bg-white p-7 shadow-sm">
                <span class="font-serif text-2xl font-bold text-champagne">03</span>
                <h3 class="mt-4 text-lg font-bold text-charcoal">Thực hiện vô trùng</h3>
                <p class="mt-2 text-sm leading-relaxed text-stone-600">
                    Phòng điều trị riêng biệt đạt chuẩn vô khuẩn, nhẹ nhàng không đau và không mất thời gian nghỉ dưỡng.
                </p>
            </article>

            <article class="scroll-card rounded-3xl border border-stone-200 bg-white p-7 shadow-sm">
                <span class="font-serif text-2xl font-bold text-champagne">04</span>
                <h3 class="mt-4 text-lg font-bold text-charcoal">Chăm sóc &amp; Bảo hành</h3>
                <p class="mt-2 text-sm leading-relaxed text-stone-600">
                    Theo dõi định kỳ sau liệu trình với thẻ bảo hành điện tử chính hãng lên đến 15 năm.
                </p>
            </article>
        </div>
    </section>

    <!-- Warranty & Commitment Cards -->
    <section class="border-y border-stone-200 bg-white/80 py-16">
        <div class="mx-auto grid max-w-6xl gap-6 px-6 md:grid-cols-3">
            <div class="scroll-card rounded-2xl border border-champagne/30 bg-pearl p-6">
                <h3 class="font-serif text-xl font-bold text-charcoal">100% Bác sĩ chuyên khoa</h3>
                <p class="mt-2 text-sm text-stone-600">Có chứng chỉ hành nghề và trực tiếp theo sát suốt liệu trình.</p>
            </div>
            <div class="scroll-card rounded-2xl border border-champagne/30 bg-pearl p-6">
                <h3 class="font-serif text-xl font-bold text-charcoal">Vật liệu FDA &amp; CE</h3>
                <p class="mt-2 text-sm text-stone-600">Kiểm tra tem mã vạch chính hãng ngay trước khi thực hiện.</p>
            </div>
            <div class="scroll-card rounded-2xl border border-champagne/30 bg-pearl p-6">
                <h3 class="font-serif text-xl font-bold text-charcoal">Bảo hành bằng văn bản</h3>
                <p class="mt-2 text-sm text-stone-600">Cam kết hiệu quả rõ ràng, không phát sinh phụ phí ẩn.</p>
            </div>
        </div>
    </section>

    <!-- Priority Booking Form -->
    <section id="register-form" class="mx-auto max-w-6xl px-6 pb-32 pt-20">
        <div class="mx-auto max-w-2xl rounded-3xl border border-stone-200 bg-white p-8 shadow-xl shadow-stone-900/5 sm:p-10">
            <span class="text-xs font-semibold uppercase tracking-widest text-champagne">Priority Appointment</span>
            <h2 class="mt-2 font-serif text-2xl font-bold text-charcoal sm:text-3xl">
                Đặt lịch thăm khám ưu tiên cùng Bác sĩ
            </h2>
            <p class="mt-2 text-sm text-stone-500">
                Miễn phí soi da / chụp phim 3D khi đặt lịch trước qua biểu mẫu trực tuyến.
            </p>

            <form id="lead-capture-form"
                  data-endpoint="${pageContext.request.contextPath}/api/v1/leads"
                  data-theme="light"
                  class="mt-7 space-y-5"
                  novalidate>
                <div class="hidden" aria-hidden="true">
                    <label for="website_url">Website URL</label>
                    <input type="text" id="website_url" name="website_url" tabindex="-1" autocomplete="off">
                </div>

                <div>
                    <label for="fullName" class="mb-2 block text-sm font-medium text-charcoal">
                        Họ và tên <span class="text-rose-500">*</span>
                    </label>
                    <input type="text" id="fullName" name="fullName" required placeholder="Ví dụ: Lê Thảo Vy"
                           class="w-full rounded-xl border border-stone-300 bg-pearl px-4 py-3 text-sm text-charcoal placeholder-stone-400 outline-none focus:border-champagne">
                </div>

                <div>
                    <label for="phone" class="mb-2 block text-sm font-medium text-charcoal">
                        Số điện thoại <span class="text-rose-500">*</span>
                    </label>
                    <input type="tel" id="phone" name="phone" required placeholder="Ví dụ: 0912345678"
                           class="w-full rounded-xl border border-stone-300 bg-pearl px-4 py-3 text-sm text-charcoal placeholder-stone-400 outline-none focus:border-champagne">
                </div>

                <div>
                    <label for="note" class="mb-2 block text-sm font-medium text-charcoal">
                        Dịch vụ quan tâm &amp; khung giờ mong muốn
                    </label>
                    <textarea id="note" name="note" rows="3"
                              placeholder="Ví dụ: Bọc răng sứ thẩm mỹ / Trẻ hóa da vào cuối tuần..."
                              class="w-full rounded-xl border border-stone-300 bg-pearl px-4 py-3 text-sm text-charcoal placeholder-stone-400 outline-none focus:border-champagne"></textarea>
                </div>

                <button type="submit" id="submit-btn"
                        class="w-full rounded-xl bg-charcoal px-6 py-3.5 text-sm font-semibold text-pearl transition hover:bg-champagne hover:text-charcoal disabled:opacity-60">
                    <span id="submit-btn-text">Xác nhận đặt lịch ưu tiên</span>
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
        <a href="${pageContext.request.contextPath}/?note=Đặt+làm+trang+tương+tự+Demo+Thẩm+Mỹ+Aura+Clinic#register-form"
           class="rounded-full bg-[#0C66E4] px-4 py-1.5 font-semibold text-white transition hover:bg-[#0055CC]">
            Đặt làm trang tương tự
        </a>
    </div>
</div>

<script src="${pageContext.request.contextPath}/assets/js/motion-core.js"></script>
</body>
</html>
