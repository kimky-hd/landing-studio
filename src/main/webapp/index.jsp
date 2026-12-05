<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>landingstudio. - Thiết Kế Landing Page Độc Bản, Lọc Số Ảo &amp; Báo Zalo Telegram</title>
    <meta name="description" content="Dịch vụ thiết kế Landing Page độc bản không dùng mẫu kéo thả rập khuôn. Tích hợp sẵn lọc số điện thoại ảo, ghi nhận nguồn quảng cáo và báo khách mới ngay về Zalo, Telegram.">
    <meta name="keywords" content="thiết kế landing page theo yêu cầu, thiết kế landing page độc bản, landing page chạy quảng cáo, lọc số điện thoại ảo, báo lead zalo telegram">
    <meta name="robots" content="index, follow">
    <link rel="canonical" href="${pageContext.request.scheme}://${pageContext.request.serverName}${pageContext.request.contextPath}/">

    <!-- Open Graph -->
    <meta property="og:type" content="website">
    <meta property="og:locale" content="vi_VN">
    <meta property="og:title" content="landingstudio. - Thiết Kế Landing Page Độc Bản, Lọc Số Ảo &amp; Báo Zalo Telegram">
    <meta property="og:description" content="Thiết kế Landing Page riêng theo thương hiệu, lọc sẵn số điện thoại ảo, ghi nguồn quảng cáo và báo khách mới ngay về Zalo, Telegram.">
    <meta property="og:url" content="${pageContext.request.scheme}://${pageContext.request.serverName}${pageContext.request.contextPath}/">

    <!-- Twitter Card -->
    <meta name="twitter:card" content="summary_large_image">
    <meta name="twitter:title" content="landingstudio. - Thiết Kế Landing Page Độc Bản &amp; Báo Khách Zalo Telegram">
    <meta name="twitter:description" content="Giao diện thiết kế riêng không trùng lặp, lọc sẵn số ảo và tự động báo khách về Zalo, Telegram.">

    <link rel="icon" type="image/svg+xml" href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 64 64'%3E%3Crect width='64' height='64' rx='16' fill='%23FFFFFF' stroke='%23DFE1E6' stroke-width='2'/%3E%3Ctext x='50%25' y='54%25' dominant-baseline='middle' text-anchor='middle' font-family='Plus Jakarta Sans,Inter,sans-serif' font-size='28' letter-spacing='-1'%3E%3Ctspan font-weight='700' fill='%230C66E4'%3El%3C/tspan%3E%3Ctspan font-weight='400' fill='%23172B4D'%3Es.%3C/tspan%3E%3C/text%3E%3C/svg%3E">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Newsreader:ital,opsz,wght@1,6..72,400;1,6..72,500;1,6..72,600&family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/lenis@1.1.18/dist/lenis.css">
    <script src="https://cdn.jsdelivr.net/npm/lenis@1.1.18/dist/lenis.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/gsap@3.12.7/dist/gsap.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/gsap@3.12.7/dist/ScrollTrigger.min.js"></script>
    <script>
        tailwind.config = {
            theme: {
                extend: {
                    fontFamily: {
                        sans: ["'Plus Jakarta Sans'", "sans-serif"],
                        editorial: ["'Newsreader'", "serif"]
                    }
                }
            }
        };
    </script>
    <style>
        .bg-stitch-dots {
            background-color: #FFFFFF;
            background-image: radial-gradient(#CBD5E1 1.2px, transparent 1.2px);
            background-size: 24px 24px;
            -webkit-mask-image: radial-gradient(ellipse 92% 84% at 50% 48%, #000 42%, transparent 100%);
            mask-image: radial-gradient(ellipse 92% 84% at 50% 48%, #000 42%, transparent 100%);
        }
        .canvas-dashed-frame {
            border: 1.5px dashed #7C8DB5;
        }
        .dashed-arrow-line {
            stroke-dasharray: 4 4;
            animation: dashFlow 1.4s linear infinite;
        }
        .dashed-marquee-rect {
            stroke-dasharray: 6 5;
            animation: dashFlow 1.1s linear infinite;
        }
        @keyframes dashFlow {
            to {
                stroke-dashoffset: -24;
            }
        }
        @media (prefers-reduced-motion: reduce) {
            .dashed-arrow-line,
            .dashed-marquee-rect {
                animation: none;
            }
        }
    </style>

    <!-- Structured Data: ProfessionalService + FAQPage -->
    <script type="application/ld+json">
    {
      "@context": "https://schema.org",
      "@graph": [
        {
          "@type": "ProfessionalService",
          "name": "landingstudio.",
          "description": "Dịch vụ thiết kế Landing Page độc bản không dùng mẫu kéo thả rập khuôn, tích hợp lọc số điện thoại ảo, ghi nguồn quảng cáo và báo khách mới ngay về Zalo, Telegram.",
          "url": "https://landingstudio.vn/",
          "areaServed": "VN",
          "telephone": "+84968293081",
          "email": "contact@landingstudio.vn",
          "hasOfferCatalog": {
            "@type": "OfferCatalog",
            "name": "Dịch vụ Thiết kế và Chăm sóc Landing Page",
            "itemListElement": [
              {
                "@type": "Offer",
                "itemOffered": {
                  "@type": "Service",
                  "name": "Studio Start - Thiết kế Landing Page trọn gói"
                },
                "price": "3900000",
                "priceCurrency": "VND"
              },
              {
                "@type": "Offer",
                "itemOffered": {
                  "@type": "Service",
                  "name": "Studio Growth - Thiết kế Landing Page tối ưu chuyển đổi"
                },
                "price": "6900000",
                "priceCurrency": "VND"
              },
              {
                "@type": "Offer",
                "itemOffered": {
                  "@type": "Service",
                  "name": "Studio Signature - Thiết kế Landing Page độc bản"
                },
                "price": "11900000",
                "priceCurrency": "VND"
              },
              {
                "@type": "Offer",
                "itemOffered": {
                  "@type": "Service",
                  "name": "Gói An Tâm - Chăm sóc Landing Page sau bàn giao"
                },
                "price": "490000",
                "priceCurrency": "VND"
              },
              {
                "@type": "Offer",
                "itemOffered": {
                  "@type": "Service",
                  "name": "Gói Đồng Hành - Chăm sóc và nhân bản chiến dịch"
                },
                "price": "990000",
                "priceCurrency": "VND"
              },
              {
                "@type": "Offer",
                "itemOffered": {
                  "@type": "Service",
                  "name": "Gói Tăng Trưởng - Tối ưu chuyển đổi định kỳ"
                },
                "price": "1990000",
                "priceCurrency": "VND"
              }
            ]
          }
        },
        {
          "@type": "FAQPage",
          "mainEntity": [
            {
              "@type": "Question",
              "name": "Thiết kế Landing Page tại landingstudio. khác gì với tự làm bằng công cụ kéo thả?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Giao diện được thiết kế riêng theo đúng nhận diện thương hiệu của bạn nên không bị trùng lặp. Ngoài ra trang được tích hợp sẵn bộ lọc số điện thoại ảo và hệ thống báo khách về Zalo, Telegram mà bạn không cần trả thêm tiền thuê nhiều ứng dụng rời rạc."
              }
            },
            {
              "@type": "Question",
              "name": "Tính năng lọc số ảo và báo khách về Zalo, Telegram hoạt động ra sao?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Khi khách bấm gửi, hệ thống kiểm tra đúng đầu số di động Việt Nam và chặn các lượt spam tự động. Đơn hợp lệ sẽ được lưu lại kèm tên chiến dịch quảng cáo và gửi tin nhắn ngay tới Zalo của bạn hoặc nhóm Telegram cho đội Sale gọi chốt."
              }
            },
            {
              "@type": "Question",
              "name": "Thời gian hoàn thành một Landing Page là bao lâu?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Tùy theo gói bạn chọn, thời gian thiết kế và kết nối hệ thống từ 3 đến 7 ngày làm việc kể từ lúc hai bên chốt thông điệp và hình ảnh sản phẩm."
              }
            },
            {
              "@type": "Question",
              "name": "Sau này tôi muốn thay chữ hay cập nhật khuyến mãi thì làm thế nào?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Bạn sẽ nhận hướng dẫn đầy đủ để tự thay đổi nội dung cơ bản, hoặc chỉ cần nhắn qua Zalo trong thời gian bảo hành hay gói chăm sóc để đội ngũ hỗ trợ cập nhật giúp bạn."
              }
            },
            {
              "@type": "Question",
              "name": "Chi phí thiết kế trọn gói đã bao gồm gắn mã đo lường quảng cáo chưa?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Đã bao gồm đầy đủ. Chúng tôi hỗ trợ gắn mã theo dõi chuyển đổi cho Facebook, Google, TikTok và tối ưu các thẻ tiêu đề chuẩn SEO trước khi bàn giao."
              }
            }
          ]
        }
      ]
    }
    </script>
</head>
<body class="bg-[#FFFFFF] font-sans text-[#172B4D] antialiased selection:bg-[#E9F2FF] selection:text-[#0C66E4]">

<!-- Minimalist Navbar -->
<header class="sticky top-0 z-50 border-b border-[#DFE1E6] bg-white/88 backdrop-blur-xl">
    <div class="mx-auto flex max-w-6xl items-center justify-between px-6 py-3.5">
        <a href="${pageContext.request.contextPath}/" class="inline-flex items-baseline text-[20px] tracking-[-0.035em] select-none group">
            <span class="font-bold text-[#0C66E4] transition-colors duration-200 group-hover:text-[#0055CC]">landing</span>
            <span class="font-normal text-[#172B4D]">studio.</span>
        </a>

        <nav class="hidden items-center gap-8 text-sm font-medium text-[#44546F] md:flex" aria-label="Điều hướng chính">
            <button type="button" onclick="lenis.scrollTo('#chapter-2')" data-i18n="nav.story" class="transition-colors duration-200 hover:text-[#0C66E4]">
                Sứ mệnh
            </button>
            <button type="button" onclick="lenis.scrollTo('#chapter-3')" data-i18n="nav.demos" class="transition-colors duration-200 hover:text-[#0C66E4]">
                Tham khảo
            </button>
            <button type="button" onclick="lenis.scrollTo('#pricing')" data-i18n="nav.pricing" class="transition-colors duration-200 hover:text-[#0C66E4]">
                Bảng giá
            </button>
            <button type="button" onclick="lenis.scrollTo('#faq')" data-i18n="nav.faq" class="transition-colors duration-200 hover:text-[#0C66E4]">
                Hỏi đáp
            </button>
        </nav>

        <div class="flex items-center gap-3">
            <div class="inline-flex items-center rounded-full border border-[#DFE1E6] bg-[#F7F8F9] p-1" role="group" aria-label="Chuyển đổi ngôn ngữ">
                <button type="button" data-lang-btn="vi"
                        class="rounded-full bg-white px-2.5 py-1 text-xs font-semibold text-[#0C66E4] shadow-xs transition-colors duration-200">
                    VI
                </button>
                <button type="button" data-lang-btn="en"
                        class="rounded-full px-2.5 py-1 text-xs font-medium text-[#44546F] transition-colors duration-200">
                    EN
                </button>
            </div>

            <button type="button"
                    onclick="lenis.scrollTo('#register-form')"
                    data-i18n="nav.cta"
                    class="rounded-full bg-[#0C66E4] px-5 py-2 text-sm font-medium text-white transition-colors duration-200 hover:bg-[#0055CC]">
                Liên hệ
            </button>
        </div>
    </div>
</header>

<main>
    <!-- Hero Section (#FFFFFF + .bg-stitch-dots) -->
    <section id="hero-section" class="relative overflow-hidden bg-[#FFFFFF] pb-24 pt-20 md:pb-28 md:pt-28">
        <div class="bg-stitch-dots pointer-events-none absolute inset-0" aria-hidden="true"></div>

        <div class="relative mx-auto max-w-6xl px-6">
            <div class="mx-auto max-w-3xl text-center">
                <p data-i18n="hero.eyebrow" class="hero-anim text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                    DỊCH VỤ THIẾT KẾ LANDING PAGE THEO YÊU CẦU
                </p>

                <h1 class="mt-6 text-4xl font-extrabold leading-[1.08] tracking-[-0.035em] text-[#172B4D] sm:text-5xl md:text-[60px]">
                    <span class="hero-line block">
                        <span data-i18n="hero.titlePrefix">Thiết kế Landing Page </span><span class="font-editorial font-medium italic tracking-[-0.01em] text-[#0C66E4]" data-i18n="hero.titleItalic">độc bản</span><span data-i18n="hero.titleSuffix">, biến lượt xem quảng cáo thành đơn hàng thật.</span>
                    </span>
                </h1>

                <p data-i18n="hero.subtitle"
                   class="hero-anim mx-auto mt-6 max-w-2xl text-base leading-relaxed text-[#44546F] sm:text-lg">
                    Không dùng mẫu kéo thả rập khuôn. landingstudio. thiết kế giao diện riêng theo thương hiệu của bạn, lọc sẵn số điện thoại ảo, ghi nhận nguồn quảng cáo và báo khách mới ngay về Zalo, Telegram.
                </p>

                <div class="hero-anim mt-10 flex flex-wrap items-center justify-center gap-4">
                    <button type="button"
                            onclick="lenis.scrollTo('#register-form')"
                            data-i18n="hero.ctaPrimary"
                            class="rounded-full bg-[#0C66E4] px-7 py-3.5 text-sm font-semibold text-white transition-colors duration-200 hover:bg-[#0055CC]">
                        Nhận tư vấn miễn phí
                    </button>
                    <button type="button"
                            onclick="lenis.scrollTo('#chapter-3')"
                            data-i18n="hero.ctaSecondary"
                            class="rounded-full border border-[#DFE1E6] bg-white px-7 py-3.5 text-sm font-semibold text-[#172B4D] transition-colors duration-200 hover:border-[#0C66E4] hover:text-[#0C66E4]">
                        Xem chuẩn thẩm mỹ
                    </button>
                </div>
            </div>

            <!-- Interactive Blueprint Lead System Stage -->
            <div class="mx-auto mt-16 max-w-5xl md:mt-20">
                <div id="hero-canvas-stage"
                     class="canvas-dashed-frame relative rounded-2xl bg-white/92 p-6 sm:p-10 md:py-11">
                    <div class="mb-6 flex items-center justify-between border-b border-[#DFE1E6] pb-3">
                        <span data-i18n="canvas.label" class="text-[11px] font-semibold uppercase tracking-widest text-[#0C66E4]">
                            00 - Hệ thống thu khách khép kín
                        </span>
                        <span class="text-[11px] font-medium text-[#44546F]">landingstudio.</span>
                    </div>

                    <!-- Actor Cursor 1: Design (Desktop only) -->
                    <div id="actor-cursor-1"
                         class="pointer-events-none absolute left-0 top-0 z-30 hidden md:flex items-start gap-1 opacity-0"
                         aria-hidden="true">
                        <svg class="h-4 w-4 shrink-0" viewBox="0 0 24 24" fill="none">
                            <path d="M4 3L20 11L12.5 13.5L10 21L4 3Z" fill="#0C66E4" stroke="#FFFFFF" stroke-width="1.6" stroke-linejoin="round"/>
                        </svg>
                        <div class="mt-2.5 inline-flex items-center gap-1.5 whitespace-nowrap rounded-md border border-[#DFE1E6] bg-white px-2.5 py-1 text-[11px] font-medium text-[#172B4D] shadow-sm">
                            <span class="h-1.5 w-1.5 rounded-full bg-[#0C66E4]"></span>
                            <span data-i18n="cursor.heroLeft">Thiết kế - Độc bản</span>
                        </div>
                    </div>

                    <!-- Actor Cursor 2: Zalo Alert (Desktop only) -->
                    <div id="actor-cursor-2"
                         class="pointer-events-none absolute left-0 top-0 z-30 hidden md:flex items-start gap-1 opacity-0"
                         aria-hidden="true">
                        <svg class="h-4 w-4 shrink-0" viewBox="0 0 24 24" fill="none">
                            <path d="M4 3L20 11L12.5 13.5L10 21L4 3Z" fill="#10B981" stroke="#FFFFFF" stroke-width="1.6" stroke-linejoin="round"/>
                        </svg>
                        <div class="mt-2.5 inline-flex items-center gap-1.5 whitespace-nowrap rounded-md border border-[#DFE1E6] bg-white px-2.5 py-1 text-[11px] font-medium text-[#172B4D] shadow-sm">
                            <span class="h-1.5 w-1.5 rounded-full bg-[#10B981]"></span>
                            <span data-i18n="cursor.heroRight">Zalo - Đơn mới +1</span>
                        </div>
                    </div>

                    <!-- 3 USP Slots -->
                    <div class="flex flex-col items-stretch gap-4 md:flex-row md:items-center md:gap-3">
                        <div id="canvas-slot-1" class="relative flex-1">
                            <div id="canvas-marquee-1" class="pointer-events-none absolute left-0 top-0 z-20 overflow-hidden opacity-0" aria-hidden="true">
                                <svg class="h-full w-full" preserveAspectRatio="none">
                                    <rect class="dashed-marquee-rect" x="1" y="1" width="99%" height="98%" rx="12" fill="rgba(12,102,228,0.03)" stroke="#0C66E4" stroke-width="1.5"/>
                                </svg>
                            </div>
                            <div id="canvas-card-1" class="rounded-xl border border-[#DFE1E6] bg-white p-5">
                                <h3 data-i18n="canvas.flow1Title" class="text-base font-bold text-[#172B4D]">Thiết kế riêng theo ngành</h3>
                                <p data-i18n="canvas.flow1Desc" class="mt-1 text-xs font-medium text-[#44546F]">Không đụng hàng mẫu kéo thả</p>
                            </div>
                        </div>

                        <div id="canvas-arrow-1" class="flex items-center justify-center py-1 md:px-1" aria-hidden="true">
                            <svg class="h-5 w-9 rotate-90 md:rotate-0" viewBox="0 0 36 16" fill="none">
                                <line class="dashed-arrow-line" x1="2" y1="8" x2="28" y2="8" stroke="#0C66E4" stroke-width="1.5"/>
                                <path d="M25 4L31 8L25 12" stroke="#0C66E4" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                            </svg>
                        </div>

                        <div id="canvas-slot-2" class="relative flex-1">
                            <div id="canvas-marquee-2" class="pointer-events-none absolute inset-0 z-20 opacity-0" aria-hidden="true">
                                <svg class="h-full w-full" preserveAspectRatio="none">
                                    <rect class="dashed-marquee-rect" x="1" y="1" width="99%" height="98%" rx="12" fill="rgba(12,102,228,0.03)" stroke="#0C66E4" stroke-width="1.5"/>
                                </svg>
                            </div>
                            <div id="canvas-card-2" class="rounded-xl border border-[#DFE1E6] bg-white p-5">
                                <h3 class="min-h-[24px] text-base font-bold text-[#172B4D]">
                                    <span id="canvas-typed-title" data-i18n="canvas.flow2Title">Lọc số ảo và ghi nguồn Ads</span><span id="canvas-typed-caret" class="ml-0.5 inline-block h-4 w-[2px] align-middle bg-[#0C66E4] opacity-0"></span>
                                </h3>
                                <p data-i18n="canvas.flow2Desc" class="mt-1 text-xs font-medium text-[#44546F]">Chỉ nhận số điện thoại thật</p>
                            </div>
                        </div>

                        <div id="canvas-arrow-2" class="flex items-center justify-center py-1 md:px-1" aria-hidden="true">
                            <svg class="h-5 w-9 rotate-90 md:rotate-0" viewBox="0 0 36 16" fill="none">
                                <line class="dashed-arrow-line" x1="2" y1="8" x2="28" y2="8" stroke="#0C66E4" stroke-width="1.5"/>
                                <path d="M25 4L31 8L25 12" stroke="#0C66E4" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                            </svg>
                        </div>

                        <div id="canvas-slot-3" class="relative flex-1">
                            <div id="canvas-marquee-3" class="pointer-events-none absolute left-0 top-0 z-20 overflow-hidden opacity-0" aria-hidden="true">
                                <svg class="h-full w-full" preserveAspectRatio="none">
                                    <rect class="dashed-marquee-rect" x="1" y="1" width="99%" height="98%" rx="12" fill="rgba(16,185,129,0.04)" stroke="#10B981" stroke-width="1.5"/>
                                </svg>
                            </div>
                            <div id="canvas-card-3" class="relative rounded-xl border border-[#0C66E4]/35 bg-[#F4F8FE] p-5">
                                <span id="canvas-zalo-ping"
                                      class="absolute right-4 top-4 text-xs font-bold text-[#10B981]">
                                    +1
                                </span>
                                <h3 data-i18n="canvas.flow3Title" class="text-base font-bold text-[#172B4D]">Báo ngay Zalo và Telegram</h3>
                                <p data-i18n="canvas.flow3Desc" class="mt-1 text-xs font-semibold text-[#0C66E4]">Đội Sale gọi chốt kịp lúc</p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- Section 01: Editorial Manifesto + Zero-Clip 3-Tab USP Showcase (#F7F8F9) -->
    <section id="chapter-2" class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-24 md:py-32">
        <div class="mx-auto max-w-6xl px-6">
            <!-- Asymmetric Editorial Manifesto -->
            <div class="mb-14 grid items-start gap-8 lg:grid-cols-12 lg:gap-12">
                <div class="lg:col-span-5">
                    <p data-i18n="ch2.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                        01 - SỨ MỆNH CỦA LANDINGSTUDIO.
                    </p>
                    <h2 data-i18n="ch2.title" class="mt-3 text-3xl font-bold leading-[1.16] tracking-[-0.03em] text-[#172B4D] sm:text-4xl">
                        Khách hàng đánh giá uy tín doanh nghiệp ngay từ trang đích họ bấm vào.
                    </h2>
                </div>
                <div class="space-y-4 text-base leading-relaxed text-[#44546F] lg:col-span-7 lg:pt-6">
                    <p data-i18n="ch2.p1">
                        Nhiều doanh nghiệp chi hàng chục triệu chạy Facebook, Google, TikTok nhưng lại dùng các trang mẫu kéo thả làm sẵn na ná nhau. Khách vào xem thấy thiếu chỉn chu nên đóng ngay, còn khách đã gửi số lại nằm chờ trong bảng tính tới cuối ngày.
                    </p>
                    <p data-i18n="ch2.p2" class="font-medium text-[#172B4D]">
                        landingstudio. giải quyết trọn vẹn cả hai nút thắt: thiết kế giao diện riêng xứng tầm thương hiệu, đồng thời kết nối thẳng vào hệ thống lọc đơn ảo và báo tin tức thì về Zalo, Telegram cho đội bán hàng.
                    </p>
                </div>
            </div>

            <!-- Full-Width 3-Tab Interactive USP Architecture (Auto-Height, Zero Overflow Clip) -->
            <div class="scroll-card overflow-hidden rounded-2xl border border-[#DFE1E6] bg-white">
                <!-- 3 Horizontal Tabs -->
                <div class="grid divide-y divide-[#DFE1E6] border-b border-[#DFE1E6] md:grid-cols-3 md:divide-x md:divide-y-0" role="tablist" aria-label="Giá trị cốt lõi">
                    <button type="button"
                            data-usp-tab="0"
                            role="tab"
                            aria-selected="true"
                            class="border-b-2 border-[#0C66E4] bg-[#F4F8FE]/55 px-6 py-5 text-left transition-colors duration-200">
                        <span class="font-editorial text-xl font-medium italic text-[#0C66E4]">01</span>
                        <span data-i18n="ch2.tab1.title" class="mt-1 block text-sm font-bold text-[#172B4D]">Thiết kế riêng theo thương hiệu</span>
                        <span data-i18n="ch2.tab1.sub" class="mt-0.5 block text-xs text-[#44546F]">Tạm biệt giao diện kéo thả rập khuôn</span>
                    </button>

                    <button type="button"
                            data-usp-tab="1"
                            role="tab"
                            aria-selected="false"
                            class="border-b-2 border-transparent bg-white px-6 py-5 text-left transition-colors duration-200 hover:bg-[#F7F8F9]">
                        <span class="font-editorial text-xl font-medium italic text-[#44546F]">02</span>
                        <span data-i18n="ch2.tab2.title" class="mt-1 block text-sm font-bold text-[#172B4D]">Lọc số ảo và đo nguồn quảng cáo</span>
                        <span data-i18n="ch2.tab2.sub" class="mt-0.5 block text-xs text-[#44546F]">Chỉ nhận số thật, rõ khách từ kênh nào</span>
                    </button>

                    <button type="button"
                            data-usp-tab="2"
                            role="tab"
                            aria-selected="false"
                            class="border-b-2 border-transparent bg-white px-6 py-5 text-left transition-colors duration-200 hover:bg-[#F7F8F9]">
                        <span class="font-editorial text-xl font-medium italic text-[#44546F]">03</span>
                        <span data-i18n="ch2.tab3.title" class="mt-1 block text-sm font-bold text-[#172B4D]">Báo đơn tức thì về Zalo và Telegram</span>
                        <span data-i18n="ch2.tab3.sub" class="mt-0.5 block text-xs text-[#44546F]">Đội Sale nhận tin ngay khi khách bấm gửi</span>
                    </button>
                </div>

                <!-- Panel 0: Custom Brand Design -->
                <div data-usp-panel="0" class="grid items-center gap-8 p-6 sm:p-10 lg:grid-cols-12">
                    <div class="lg:col-span-5">
                        <h3 data-i18n="ch2.u1.title" class="text-2xl font-bold leading-snug tracking-[-0.02em] text-[#172B4D]">
                            Tạo cảm giác thương hiệu lớn ngay lần đầu khách ghé thăm.
                        </h3>
                        <p data-i18n="ch2.u1.desc" class="mt-3 text-sm leading-relaxed text-[#44546F] sm:text-base">
                            Mỗi ngành hàng như bất động sản, nha khoa, thẩm mỹ hay sự kiện đều có cách kể chuyện khác nhau. Chúng tôi thiết kế bố cục, màu sắc và kiểu chữ riêng thay vì nhồi chữ vào khung có sẵn.
                        </p>
                        <ul class="mt-6 space-y-2.5 border-t border-[#DFE1E6] pt-5 text-sm text-[#172B4D]">
                            <li data-i18n="ch2.u1.b1">- Giao diện thiết kế riêng, không trùng lặp với đối thủ chạy cùng ngành</li>
                            <li data-i18n="ch2.u1.b2">- Hiển thị sắc nét, dễ đọc và dễ bấm trên cả điện thoại lẫn máy tính</li>
                            <li data-i18n="ch2.u1.b3">- Cấu trúc tiêu đề và nội dung chuẩn SEO giúp tìm kiếm Google dễ nhận diện</li>
                        </ul>
                    </div>

                    <div class="lg:col-span-7">
                        <div class="canvas-dashed-frame rounded-xl bg-[#F7F8F9]/60 p-5 sm:p-6">
                            <div class="mb-4 rounded-lg border border-[#DFE1E6] bg-white/80 px-4 py-3">
                                <span data-i18n="ch2.u1.oldTag" class="text-[11px] font-semibold uppercase tracking-wider text-[#44546F] line-through">
                                    Trang mẫu kéo thả phổ thông
                                </span>
                                <p data-i18n="ch2.u1.oldNote" class="mt-0.5 text-xs text-[#44546F]">
                                    Bố cục giống hàng trăm bên khác, chớp nháy rối mắt, khó tạo lòng tin.
                                </p>
                            </div>

                            <div class="overflow-hidden rounded-xl border border-[#0C66E4]/35 bg-white shadow-sm">
                                <div class="aspect-[16/9] w-full overflow-hidden bg-[#F4F8FE]">
                                    <img src="https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?auto=format&fit=crop&w=1000&q=85"
                                         alt="Giao diện thiết kế riêng chuẩn thẩm mỹ cao tại landingstudio."
                                         loading="lazy"
                                         class="h-full w-full object-cover">
                                </div>
                                <div class="p-4 sm:p-5">
                                    <span data-i18n="ch2.u1.newTag" class="text-[11px] font-semibold uppercase tracking-wider text-[#0C66E4]">
                                        Thiết kế riêng tại landingstudio.
                                    </span>
                                    <h4 data-i18n="ch2.u1.newTitle" class="mt-1 text-base font-bold text-[#172B4D]">
                                        The Aurelia - Biệt thự hướng biển
                                    </h4>
                                    <p data-i18n="ch2.u1.newNote" class="mt-1 text-xs text-[#44546F]">
                                        Khoảng trắng tinh tế, ảnh sắc nét, tập trung đúng một hành động đăng ký.
                                    </p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Panel 1: Spam Filter & Ad Source Tracking -->
                <div data-usp-panel="1" class="hidden grid items-center gap-8 p-6 sm:p-10 lg:grid-cols-12">
                    <div class="lg:col-span-5">
                        <h3 data-i18n="ch2.u2.title" class="text-2xl font-bold leading-snug tracking-[-0.02em] text-[#172B4D]">
                            Đội Sale chỉ gọi cho khách thật, chủ doanh nghiệp biết rõ kênh nào ra đơn.
                        </h3>
                        <p data-i18n="ch2.u2.desc" class="mt-3 text-sm leading-relaxed text-[#44546F] sm:text-base">
                            Hệ thống tự động kiểm tra định dạng số điện thoại Việt Nam, chặn các lượt gửi tự động từ bot spam và gắn kèm đúng tên chiến dịch khách vừa bấm.
                        </p>
                        <ul class="mt-6 space-y-2.5 border-t border-[#DFE1E6] pt-5 text-sm text-[#172B4D]">
                            <li data-i18n="ch2.u2.b1">- Kiểm tra chuẩn đầu số di động Việt Nam (03, 05, 07, 08, 09) trước khi lưu</li>
                            <li data-i18n="ch2.u2.b2">- Chặn bot phá form ngầm, giữ danh sách khách hàng luôn sạch sẽ</li>
                            <li data-i18n="ch2.u2.b3">- Ghi tự động nguồn Facebook, Google hay TikTok Ads cho từng số điện thoại</li>
                        </ul>
                    </div>

                    <div class="lg:col-span-7">
                        <div class="canvas-dashed-frame rounded-xl bg-[#F7F8F9]/60 p-5 sm:p-6">
                            <p data-i18n="ch2.u2.vHeader" class="mb-4 text-[11px] font-semibold uppercase tracking-wider text-[#0C66E4]">
                                Kiểm tra tự động trước khi đẩy về Sale
                            </p>
                            <div class="space-y-3">
                                <div class="flex flex-wrap items-center justify-between gap-2 rounded-xl border border-[#DFE1E6] bg-white px-4 py-3.5">
                                    <div>
                                        <p class="text-sm font-bold text-[#172B4D]">Nguyễn Minh Tuấn - 0912 *** 678</p>
                                        <p data-i18n="ch2.u2.r1Src" class="text-xs text-[#44546F]">Nguồn: Facebook Ads</p>
                                    </div>
                                    <span data-i18n="ch2.u2.r1Status" class="rounded-md bg-emerald-50 px-2.5 py-1 text-xs font-semibold text-emerald-700">
                                        Số hợp lệ
                                    </span>
                                </div>

                                <div class="flex flex-wrap items-center justify-between gap-2 rounded-xl border border-[#DFE1E6] bg-white/70 px-4 py-3.5 opacity-75">
                                    <div>
                                        <p class="text-sm font-semibold text-[#44546F] line-through">Spam Bot - 0123 000 000</p>
                                        <p data-i18n="ch2.u2.r2Src" class="text-xs text-[#44546F]">Không làm phiền Sale</p>
                                    </div>
                                    <span data-i18n="ch2.u2.r2Status" class="rounded-md bg-rose-50 px-2.5 py-1 text-xs font-semibold text-rose-700">
                                        Đã chặn số ảo
                                    </span>
                                </div>

                                <div class="flex flex-wrap items-center justify-between gap-2 rounded-xl border border-[#0C66E4]/35 bg-[#F4F8FE] px-4 py-3.5">
                                    <div>
                                        <p class="text-sm font-bold text-[#172B4D]">Lê Thu Hà - 0987 *** 210</p>
                                        <p data-i18n="ch2.u2.r3Src" class="text-xs text-[#0C66E4]">Nguồn: Google Search</p>
                                    </div>
                                    <span data-i18n="ch2.u2.r3Status" class="rounded-md bg-white px-2.5 py-1 text-xs font-semibold text-[#0C66E4]">
                                        Số hợp lệ
                                    </span>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Panel 2: Instant Zalo & Telegram Dispatch -->
                <div data-usp-panel="2" class="hidden grid items-center gap-8 p-6 sm:p-10 lg:grid-cols-12">
                    <div class="lg:col-span-5">
                        <h3 data-i18n="ch2.u3.title" class="text-2xl font-bold leading-snug tracking-[-0.02em] text-[#172B4D]">
                            Khách vừa điền xong, Zalo và Telegram nhóm Sale ting tin nhắn ngay.
                        </h3>
                        <p data-i18n="ch2.u3.desc" class="mt-3 text-sm leading-relaxed text-[#44546F] sm:text-base">
                            Gọi lại trong 2 phút đầu luôn dễ chốt hơn rất nhiều so với để qua hôm sau. Thông tin khách được đẩy song song về điện thoại và lưu an toàn trên hệ thống riêng.
                        </p>
                        <ul class="mt-6 space-y-2.5 border-t border-[#DFE1E6] pt-5 text-sm text-[#172B4D]">
                            <li data-i18n="ch2.u3.b1">- Báo đồng thời qua Zalo và nhóm Telegram của đội kinh doanh</li>
                            <li data-i18n="ch2.u3.b2">- Hiện đủ họ tên, số điện thoại, gói quan tâm và tên chiến dịch Ads</li>
                            <li data-i18n="ch2.u3.b3">- Lưu trữ trên máy chủ riêng, không sợ mất dữ liệu hay bị khóa tài khoản</li>
                        </ul>
                    </div>

                    <div class="lg:col-span-7">
                        <div class="canvas-dashed-frame rounded-xl bg-[#F4F8FE]/55 p-5 sm:p-6">
                            <div class="rounded-xl border border-[#DFE1E6] bg-white p-4">
                                <p data-i18n="ch2.u3.formLabel" class="text-[11px] font-semibold uppercase tracking-wider text-[#0C66E4]">
                                    Form trên Landing Page
                                </p>
                                <p data-i18n="ch2.u3.formSub" class="mt-1 text-sm font-bold text-[#172B4D]">
                                    Chị Thảo Vy vừa bấm gửi số điện thoại
                                </p>
                            </div>

                            <div class="flex justify-center py-2" aria-hidden="true">
                                <svg class="h-6 w-6" viewBox="0 0 24 24" fill="none">
                                    <line class="dashed-arrow-line" x1="12" y1="2" x2="12" y2="18" stroke="#0C66E4" stroke-width="1.6"/>
                                    <path d="M8 14.5L12 19L16 14.5" stroke="#0C66E4" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/>
                                </svg>
                            </div>

                            <div class="grid gap-4 sm:grid-cols-2">
                                <div class="rounded-xl border border-[#0C66E4]/35 bg-white p-4 shadow-xs">
                                    <div class="flex items-center gap-2">
                                        <span class="h-2 w-2 rounded-full bg-[#0C66E4]"></span>
                                        <span data-i18n="ch2.u3.zaloTitle" class="text-xs font-bold text-[#0C66E4]">Zalo Chủ Doanh Nghiệp</span>
                                    </div>
                                    <p data-i18n="ch2.u3.zaloBody" class="mt-2 text-xs leading-relaxed text-[#172B4D]">
                                        Chị Thảo Vy - 0912 *** 678 - Quan tâm: Bọc răng sứ
                                    </p>
                                </div>

                                <div class="rounded-xl border border-emerald-500/35 bg-white p-4 shadow-xs">
                                    <div class="flex items-center gap-2">
                                        <span class="h-2 w-2 rounded-full bg-emerald-500"></span>
                                        <span data-i18n="ch2.u3.teleTitle" class="text-xs font-bold text-emerald-700">Telegram Nhóm Sale</span>
                                    </div>
                                    <p data-i18n="ch2.u3.teleBody" class="mt-2 text-xs leading-relaxed text-[#172B4D]">
                                        Đơn mới từ TikTok Ads - Đã lưu bảng tính
                                    </p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- Section 02: A1.Gallery Design Benchmarks (#FFFFFF) -->
    <section id="chapter-3" class="border-t border-[#DFE1E6] bg-[#FFFFFF] py-24 md:py-32">
        <div class="mx-auto max-w-6xl px-6">
            <div class="mb-12 max-w-3xl">
                <p data-i18n="ch3.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                    02 - CHUẨN THẨM MỸ THAM KHẢO
                </p>
                <h2 data-i18n="ch3.title" class="mt-3 text-3xl font-bold leading-tight tracking-[-0.03em] text-[#172B4D] sm:text-4xl">
                    Thước đo thẩm mỹ từ các trang web tuyển chọn trên A1.Gallery.
                </h2>
                <p data-i18n="ch3.subtitle" class="mt-3 text-base leading-relaxed text-[#44546F]">
                    Thay vì chạy theo kiểu dàn trang chớp nháy rối mắt, đây là chuẩn mực bố cục, khoảng trắng và kiểu chữ mà chúng tôi áp dụng khi thiết kế cho khách hàng.
                </p>
            </div>

            <!-- Interactive Live Reference Stage -->
            <div id="live-demo-stage" class="scroll-card canvas-dashed-frame rounded-2xl bg-white p-4 sm:p-6">
                <div class="mb-4 flex flex-col items-stretch justify-between gap-3 border-b border-[#DFE1E6] pb-4 lg:flex-row lg:items-center">
                    <div class="flex flex-wrap items-center gap-1.5" role="group" aria-label="Chọn trang tham khảo A1.Gallery">
                        <button type="button"
                                data-stage-demo
                                data-stage-url="https://www.fruitful.com/?ref=a1.gallery"
                                data-i18n="stage.a1_1"
                                aria-pressed="true"
                                class="rounded-lg bg-[#0C66E4] px-3.5 py-1.5 text-xs font-semibold text-white transition-colors duration-200">
                            Fruitful
                        </button>
                        <button type="button"
                                data-stage-demo
                                data-stage-url="https://duyucare.dops.agency/?ref=a1.gallery"
                                data-i18n="stage.a1_2"
                                aria-pressed="false"
                                class="rounded-lg px-3.5 py-1.5 text-xs font-medium text-[#44546F] transition-colors duration-200 hover:bg-[#F7F8F9] hover:text-[#172B4D]">
                            Duyu Care
                        </button>
                        <button type="button"
                                data-stage-demo
                                data-stage-url="https://www.impastofornoantico.com/?ref=a1.gallery"
                                data-i18n="stage.a1_3"
                                aria-pressed="false"
                                class="rounded-lg px-3.5 py-1.5 text-xs font-medium text-[#44546F] transition-colors duration-200 hover:bg-[#F7F8F9] hover:text-[#172B4D]">
                            Impasto
                        </button>
                        <button type="button"
                                data-stage-demo
                                data-stage-url="https://markee.gallery/?ref=a1.gallery"
                                data-i18n="stage.a1_4"
                                aria-pressed="false"
                                class="rounded-lg px-3.5 py-1.5 text-xs font-medium text-[#44546F] transition-colors duration-200 hover:bg-[#F7F8F9] hover:text-[#172B4D]">
                            Markee
                        </button>
                    </div>

                    <div class="flex items-center justify-between gap-3 lg:justify-end">
                        <div class="inline-flex items-center rounded-full border border-[#DFE1E6] bg-[#F7F8F9] p-1" role="group" aria-label="Chế độ màn hình">
                            <button type="button"
                                    data-stage-viewport="desktop"
                                    data-i18n="stage.desktop"
                                    aria-pressed="true"
                                    class="rounded-full bg-white px-3 py-1 text-xs font-semibold text-[#0C66E4] transition-colors duration-200">
                                Máy tính
                            </button>
                            <button type="button"
                                    data-stage-viewport="mobile"
                                    data-i18n="stage.mobile"
                                    aria-pressed="false"
                                    class="rounded-full px-3 py-1 text-xs font-medium text-[#44546F] transition-colors duration-200">
                                Điện thoại
                            </button>
                        </div>

                        <a id="stage-fullscreen-link"
                           href="https://www.fruitful.com/?ref=a1.gallery"
                           target="_blank"
                           rel="noopener"
                           data-i18n="stage.fullscreen"
                           class="text-xs font-semibold text-[#0C66E4] transition-colors duration-200 hover:text-[#0055CC]">
                            Mở trang gốc ↗
                        </a>
                    </div>
                </div>

                <div class="rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] p-3 md:p-5">
                    <div id="stage-frame"
                         data-scaled-host
                         data-base-width="1440"
                         data-base-height="900"
                         class="relative mx-auto aspect-[16/10] w-full max-w-5xl overflow-hidden rounded-lg border border-[#DFE1E6] bg-white transition-all duration-500 ease-out">

                        <div id="stage-skeleton"
                             class="absolute inset-0 z-20 flex flex-col items-center justify-center gap-3 bg-[#F4F8FE] transition-opacity duration-300">
                            <div class="h-7 w-7 animate-spin rounded-full border-2 border-[#0C66E4]/25 border-t-[#0C66E4]"></div>
                            <span data-i18n="stage.loading" class="text-xs font-medium text-[#44546F]">
                                Đang tải trang tham khảo...
                            </span>
                        </div>

                        <iframe id="stage-iframe"
                                src="https://www.fruitful.com/?ref=a1.gallery"
                                title="Khung xem trước trang web tham khảo từ A1.Gallery"
                                referrerpolicy="no-referrer-when-downgrade"
                                class="block border-0"
                                loading="eager"></iframe>
                    </div>
                </div>
            </div>

            <!-- 4 Clean A1.Gallery Editorial Cards -->
            <div class="mt-10 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
                <article data-a1-card="https://www.fruitful.com/?ref=a1.gallery"
                         class="scroll-card flex flex-col justify-between rounded-xl border border-[#0C66E4] bg-white p-3.5 transition-colors duration-200">
                    <div>
                        <div class="aspect-[4/5] w-full overflow-hidden rounded-lg border border-[#DFE1E6] bg-[#F7F8F9]">
                            <img src="https://img.a1.gallery/websites/fruitful/derived/thumb-v2-desktop-full-att389giejl0mDjZi.webp"
                                 alt="Fruitful - Mẫu tham khảo thiết kế tối giản trên A1.Gallery"
                                 loading="lazy"
                                 class="h-full w-full object-cover object-top">
                        </div>
                        <h3 data-i18n="a1.c1.title" class="mt-3.5 text-sm font-bold text-[#172B4D]">Fruitful</h3>
                        <p data-i18n="a1.c1.tag" class="mt-0.5 text-xs text-[#44546F]">Tài chính - Kể chuyện tối giản</p>
                    </div>
                    <div class="mt-3 flex items-center justify-between border-t border-[#DFE1E6] pt-2.5">
                        <button type="button" data-load-stage-url="https://www.fruitful.com/?ref=a1.gallery" data-i18n="a1.previewBtn"
                                class="text-xs font-semibold text-[#0C66E4] transition-colors duration-200 hover:text-[#0055CC]">
                            Xem thử
                        </button>
                        <a href="https://www.fruitful.com/?ref=a1.gallery" target="_blank" rel="noopener"
                           class="text-xs font-medium text-[#44546F] transition-colors duration-200 hover:text-[#172B4D]">
                            ↗
                        </a>
                    </div>
                </article>

                <article data-a1-card="https://duyucare.dops.agency/?ref=a1.gallery"
                         class="scroll-card flex flex-col justify-between rounded-xl border border-[#DFE1E6] bg-white p-3.5 transition-colors duration-200 hover:border-[#0C66E4]">
                    <div>
                        <div class="aspect-[4/5] w-full overflow-hidden rounded-lg border border-[#DFE1E6] bg-[#F7F8F9]">
                            <img src="https://img.a1.gallery/websites/duyu-care/derived/thumb-v2-desktop-full-attIrxts7XQ7JnhLz.webp"
                                 alt="Duyu Care - Mẫu tham khảo chăm sóc sức khỏe trên A1.Gallery"
                                 loading="lazy"
                                 class="h-full w-full object-cover object-top">
                        </div>
                        <h3 data-i18n="a1.c2.title" class="mt-3.5 text-sm font-bold text-[#172B4D]">Duyu Care</h3>
                        <p data-i18n="a1.c2.tag" class="mt-0.5 text-xs text-[#44546F]">Sức khỏe - Typography thanh lịch</p>
                    </div>
                    <div class="mt-3 flex items-center justify-between border-t border-[#DFE1E6] pt-2.5">
                        <button type="button" data-load-stage-url="https://duyucare.dops.agency/?ref=a1.gallery" data-i18n="a1.previewBtn"
                                class="text-xs font-semibold text-[#0C66E4] transition-colors duration-200 hover:text-[#0055CC]">
                            Xem thử
                        </button>
                        <a href="https://duyucare.dops.agency/?ref=a1.gallery" target="_blank" rel="noopener"
                           class="text-xs font-medium text-[#44546F] transition-colors duration-200 hover:text-[#172B4D]">
                            ↗
                        </a>
                    </div>
                </article>

                <article data-a1-card="https://www.impastofornoantico.com/?ref=a1.gallery"
                         class="scroll-card flex flex-col justify-between rounded-xl border border-[#DFE1E6] bg-white p-3.5 transition-colors duration-200 hover:border-[#0C66E4]">
                    <div>
                        <div class="aspect-[4/5] w-full overflow-hidden rounded-lg border border-[#DFE1E6] bg-[#F7F8F9]">
                            <img src="https://img.a1.gallery/websites/impasto/derived/thumb-v2-desktop-full-att12u7zvFEck74J8.webp"
                                 alt="Impasto - Mẫu tham khảo ẩm thực và thương hiệu trên A1.Gallery"
                                 loading="lazy"
                                 class="h-full w-full object-cover object-top">
                        </div>
                        <h3 data-i18n="a1.c3.title" class="mt-3.5 text-sm font-bold text-[#172B4D]">Impasto</h3>
                        <p data-i18n="a1.c3.tag" class="mt-0.5 text-xs text-[#44546F]">Ẩm thực - Chữ lớn và nhiếp ảnh</p>
                    </div>
                    <div class="mt-3 flex items-center justify-between border-t border-[#DFE1E6] pt-2.5">
                        <button type="button" data-load-stage-url="https://www.impastofornoantico.com/?ref=a1.gallery" data-i18n="a1.previewBtn"
                                class="text-xs font-semibold text-[#0C66E4] transition-colors duration-200 hover:text-[#0055CC]">
                            Xem thử
                        </button>
                        <a href="https://www.impastofornoantico.com/?ref=a1.gallery" target="_blank" rel="noopener"
                           class="text-xs font-medium text-[#44546F] transition-colors duration-200 hover:text-[#172B4D]">
                            ↗
                        </a>
                    </div>
                </article>

                <article data-a1-card="https://markee.gallery/?ref=a1.gallery"
                         class="scroll-card flex flex-col justify-between rounded-xl border border-[#DFE1E6] bg-white p-3.5 transition-colors duration-200 hover:border-[#0C66E4]">
                    <div>
                        <div class="aspect-[4/5] w-full overflow-hidden rounded-lg border border-[#DFE1E6] bg-[#F7F8F9]">
                            <img src="https://img.a1.gallery/websites/markee/derived/thumb-v2-desktop-full-atte3jZ71dBEQWc4X.webp"
                                 alt="Markee - Mẫu tham khảo thiết kế tương phản sắc nét trên A1.Gallery"
                                 loading="lazy"
                                 class="h-full w-full object-cover object-top">
                        </div>
                        <h3 data-i18n="a1.c4.title" class="mt-3.5 text-sm font-bold text-[#172B4D]">Markee</h3>
                        <p data-i18n="a1.c4.tag" class="mt-0.5 text-xs text-[#44546F]">Sáng tạo - Tương phản sắc nét</p>
                    </div>
                    <div class="mt-3 flex items-center justify-between border-t border-[#DFE1E6] pt-2.5">
                        <button type="button" data-load-stage-url="https://markee.gallery/?ref=a1.gallery" data-i18n="a1.previewBtn"
                                class="text-xs font-semibold text-[#0C66E4] transition-colors duration-200 hover:text-[#0055CC]">
                            Xem thử
                        </button>
                        <a href="https://markee.gallery/?ref=a1.gallery" target="_blank" rel="noopener"
                           class="text-xs font-medium text-[#44546F] transition-colors duration-200 hover:text-[#172B4D]">
                            ↗
                        </a>
                    </div>
                </article>
            </div>
        </div>
    </section>

    <!-- Section 03: Open Process + Turnkey Pricing (#F7F8F9) -->
    <section id="chapter-4" class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-24 md:py-32">
        <div class="mx-auto max-w-6xl px-6">
            <div class="mb-12 max-w-2xl">
                <p data-i18n="ch4.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                    03 - QUY TRÌNH VÀ BẢNG GIÁ
                </p>
                <h2 data-i18n="ch4.title" class="mt-3 text-3xl font-bold tracking-[-0.03em] text-[#172B4D] sm:text-4xl">
                    Làm gọn qua 4 bước, chi phí rõ ràng ngay từ đầu.
                </h2>
            </div>

            <!-- Open 4-Step Editorial Hairline Strip -->
            <div class="grid gap-8 border-t border-[#DFE1E6] pt-10 md:grid-cols-2 lg:grid-cols-4">
                <article class="scroll-card">
                    <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">01</span>
                    <h3 data-i18n="process.s1.title" class="mt-3 text-base font-bold text-[#172B4D]">01 - Chốt thông điệp bán hàng</h3>
                    <p data-i18n="process.s1.desc" class="mt-2 text-sm leading-relaxed text-[#44546F]">
                        Tìm ra điểm đắt giá nhất của sản phẩm và lời hứa khiến khách muốn liên hệ ngay.
                    </p>
                </article>

                <article class="scroll-card">
                    <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">02</span>
                    <h3 data-i18n="process.s2.title" class="mt-3 text-base font-bold text-[#172B4D]">02 - Thiết kế giao diện riêng</h3>
                    <p data-i18n="process.s2.desc" class="mt-2 text-sm leading-relaxed text-[#44546F]">
                        Dựng bố cục, phông chữ và hình ảnh mang bản sắc riêng của thương hiệu bạn.
                    </p>
                </article>

                <article class="scroll-card">
                    <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">03</span>
                    <h3 data-i18n="process.s3.title" class="mt-3 text-base font-bold text-[#172B4D]">03 - Nối Zalo, Telegram và lọc số ảo</h3>
                    <p data-i18n="process.s3.desc" class="mt-2 text-sm leading-relaxed text-[#44546F]">
                        Tích hợp kiểm tra số điện thoại Việt Nam, chặn đơn rác và báo khách về đội Sale.
                    </p>
                </article>

                <article class="scroll-card">
                    <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">04</span>
                    <h3 data-i18n="process.s4.title" class="mt-3 text-base font-bold text-[#172B4D]">04 - Nghiệm thu và chạy quảng cáo</h3>
                    <p data-i18n="process.s4.desc" class="mt-2 text-sm leading-relaxed text-[#44546F]">
                        Gắn sẵn mã theo dõi chiến dịch, kiểm tra thực tế trên điện thoại và bàn giao từ A - Z.
                    </p>
                </article>
            </div>

            <!-- Turnkey Design Pricing -->
            <div id="pricing" class="pt-24">
                <div class="mb-12 max-w-2xl">
                    <p data-i18n="pricing.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                        BẢNG GIÁ THIẾT KẾ TRỌN GÓI
                    </p>
                    <h2 data-i18n="pricing.title" class="mt-3 text-2xl font-bold tracking-[-0.03em] text-[#172B4D] sm:text-3xl">
                        Chi phí một lần, sử dụng lâu dài.
                    </h2>
                    <p data-i18n="pricing.subtitle" class="mt-2 text-sm text-[#44546F]">
                        Chọn gói phù hợp để tự động điền xuống mục liên hệ bên dưới.
                    </p>
                </div>

                <div class="grid gap-6 lg:grid-cols-3">
                    <article class="scroll-card flex flex-col justify-between rounded-2xl border border-[#DFE1E6] bg-white p-8">
                        <div>
                            <div class="flex items-baseline justify-between">
                                <h3 data-i18n="pricing.p1.name" class="text-lg font-bold text-[#172B4D]">Studio Start</h3>
                                <span data-i18n="pricing.p1.time" class="text-xs font-medium text-[#44546F]">3 ngày</span>
                            </div>
                            <div data-i18n="pricing.p1.price" class="mt-5 text-3xl font-extrabold tracking-[-0.03em] text-[#172B4D]">
                                3.900.000đ
                            </div>
                            <p data-i18n="pricing.p1.desc" class="mt-2 text-sm text-[#44546F]">
                                Hợp với sản phẩm mới ra mắt hoặc chiến dịch cần lên trang nhanh.
                            </p>
                            <ul class="mt-6 space-y-3 border-t border-[#DFE1E6] pt-5 text-sm text-[#172B4D]">
                                <li data-i18n="pricing.p1.f1">- Giao diện thiết kế gọn gàng, không dùng mẫu kéo thả</li>
                                <li data-i18n="pricing.p1.f2">- Form đăng ký có kiểm tra số điện thoại và chặn spam</li>
                                <li data-i18n="pricing.p1.f3">- Tự động ghi nhận nguồn chiến dịch quảng cáo</li>
                                <li data-i18n="pricing.p1.f4">- Lưu danh sách khách hàng an toàn về hệ thống</li>
                            </ul>
                        </div>
                        <button type="button"
                                data-select-plan="Studio Start (3.900.000đ)"
                                data-i18n="pricing.p1.btn"
                                class="mt-8 w-full rounded-full border border-[#DFE1E6] bg-white px-5 py-3 text-sm font-semibold text-[#172B4D] transition-colors duration-200 hover:border-[#0C66E4] hover:text-[#0C66E4]">
                            Chọn Studio Start
                        </button>
                    </article>

                    <!-- Studio Growth inside Animated Dashed SVG Outline -->
                    <article class="scroll-card relative flex flex-col justify-between rounded-2xl bg-white p-8 shadow-[0_12px_32px_rgba(12,102,228,0.06)]">
                        <svg class="pointer-events-none absolute inset-0 h-full w-full" preserveAspectRatio="none" aria-hidden="true">
                            <rect class="dashed-marquee-rect" x="1" y="1" width="99%" height="99%" rx="16" fill="none" stroke="#0C66E4" stroke-width="1.6"/>
                        </svg>
                        <div>
                            <div class="flex items-baseline justify-between gap-2">
                                <h3 data-i18n="pricing.p2.name" class="text-lg font-bold text-[#172B4D]">Studio Growth</h3>
                                <span data-i18n="pricing.p2.badge" class="text-xs font-semibold text-[#0C66E4]">
                                    Phổ biến nhất
                                </span>
                            </div>
                            <div class="mt-5 flex items-baseline gap-2.5">
                                <span data-i18n="pricing.p2.price" class="text-3xl font-extrabold tracking-[-0.03em] text-[#0C66E4]">6.900.000đ</span>
                                <span data-i18n="pricing.p2.time" class="text-xs font-medium text-[#44546F]">5 ngày</span>
                            </div>
                            <p data-i18n="pricing.p2.desc" class="mt-2 text-sm text-[#44546F]">
                                Dành cho doanh nghiệp chạy quảng cáo thường xuyên, cần tối ưu chốt đơn.
                            </p>
                            <ul class="mt-6 space-y-3 border-t border-[#DFE1E6] pt-5 text-sm text-[#172B4D]">
                                <li data-i18n="pricing.p2.f1">- Thiết kế riêng theo ngành với hiệu ứng cuộn trang tinh tế</li>
                                <li data-i18n="pricing.p2.f2">- Báo khách đăng ký mới về ngay Zalo và nhóm Telegram</li>
                                <li data-i18n="pricing.p2.f3">- Lọc số điện thoại ảo và ghi rõ nguồn Facebook, Google, TikTok</li>
                                <li data-i18n="pricing.p2.f4">- Cấu trúc tiêu đề chuẩn SEO hỗ trợ tìm kiếm Google</li>
                            </ul>
                        </div>
                        <button type="button"
                                data-select-plan="Studio Growth (6.900.000đ)"
                                data-i18n="pricing.p2.btn"
                                class="mt-8 w-full rounded-full bg-[#0C66E4] px-5 py-3 text-sm font-semibold text-white transition-colors duration-200 hover:bg-[#0055CC]">
                            Chọn Studio Growth
                        </button>
                    </article>

                    <article class="scroll-card flex flex-col justify-between rounded-2xl border border-[#DFE1E6] bg-white p-8">
                        <div>
                            <div class="flex items-baseline justify-between">
                                <h3 data-i18n="pricing.p3.name" class="text-lg font-bold text-[#172B4D]">Studio Signature</h3>
                                <span data-i18n="pricing.p3.time" class="text-xs font-medium text-[#44546F]">7 ngày</span>
                            </div>
                            <div data-i18n="pricing.p3.price" class="mt-5 text-3xl font-extrabold tracking-[-0.03em] text-[#172B4D]">
                                11.900.000đ
                            </div>
                            <p data-i18n="pricing.p3.desc" class="mt-2 text-sm text-[#44546F]">
                                Thiết kế độc bản cho dự án bất động sản, thẩm mỹ viện hoặc sự kiện lớn.
                            </p>
                            <ul class="mt-6 space-y-3 border-t border-[#DFE1E6] pt-5 text-sm text-[#172B4D]">
                                <li data-i18n="pricing.p3.f1">- Giao diện độc bản toàn diện, hỗ trợ song ngữ Anh - Việt</li>
                                <li data-i18n="pricing.p3.f2">- Quản lý tập trung nhiều Landing Page cho từng sản phẩm</li>
                                <li data-i18n="pricing.p3.f3">- Báo khách đa kênh Zalo, Telegram và phần mềm bán hàng</li>
                                <li data-i18n="pricing.p3.f4">- Cài đặt hoàn chỉnh và bảo hành kỹ thuật 12 tháng</li>
                            </ul>
                        </div>
                        <button type="button"
                                data-select-plan="Studio Signature (11.900.000đ)"
                                data-i18n="pricing.p3.btn"
                                class="mt-8 w-full rounded-full border border-[#DFE1E6] bg-white px-5 py-3 text-sm font-semibold text-[#172B4D] transition-colors duration-200 hover:border-[#0C66E4] hover:text-[#0C66E4]">
                            Chọn Studio Signature
                        </button>
                    </article>
                </div>
            </div>
        </div>
    </section>

    <!-- Section 04: Care Plans (#FFFFFF + .bg-stitch-dots) -->
    <section id="care-plans" class="relative overflow-hidden border-t border-[#DFE1E6] bg-[#FFFFFF] py-24 md:py-28">
        <div class="bg-stitch-dots pointer-events-none absolute inset-0" aria-hidden="true"></div>

        <div class="relative mx-auto max-w-6xl px-6">
            <div class="mx-auto mb-10 max-w-2xl text-center">
                <p data-i18n="care.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                    04 - CHĂM SÓC SAU BÀN GIAO
                </p>
                <h2 data-i18n="care.title" class="mt-3 text-3xl font-bold tracking-[-0.03em] text-[#172B4D] sm:text-4xl">
                    Hoặc để chúng tôi lo vận hành và cập nhật giúp bạn.
                </h2>
                <p data-i18n="care.freeNote" class="mt-3 text-sm font-medium text-[#0C66E4]">
                    Tặng miễn phí 3 tháng đầu cho mọi dự án thiết kế mới.
                </p>
            </div>

            <div class="mb-12 flex justify-center">
                <div id="care-billing-toggle"
                     class="inline-flex items-center rounded-full border border-[#DFE1E6] bg-[#F7F8F9] p-1"
                     role="group"
                     aria-label="Chu kỳ thanh toán">
                    <button type="button"
                            data-care-cycle="monthly"
                            data-i18n="care.monthly"
                            aria-pressed="true"
                            class="rounded-full bg-white px-5 py-2 text-xs font-semibold text-[#0C66E4] transition-colors duration-200">
                        Theo Tháng
                    </button>
                    <button type="button"
                            data-care-cycle="yearly"
                            data-i18n="care.yearly"
                            aria-pressed="false"
                            class="rounded-full px-5 py-2 text-xs font-medium text-[#44546F] transition-colors duration-200">
                        Theo Năm -20%
                    </button>
                </div>
            </div>

            <div class="grid gap-6 lg:grid-cols-3">
                <article class="scroll-card flex flex-col justify-between rounded-2xl border border-[#DFE1E6] bg-white/95 p-8">
                    <div>
                        <h3 data-i18n="care.c1.name" class="text-lg font-bold text-[#172B4D]">Gói An Tâm</h3>
                        <div class="mt-5 flex items-baseline gap-1">
                            <span class="care-price-value text-3xl font-extrabold tracking-[-0.03em] text-[#172B4D]"
                                  data-monthly="490000"
                                  data-yearly="390000"
                                  data-current-price="490000">490.000đ</span>
                            <span data-i18n="care.perMonth" class="text-sm font-medium text-[#44546F]">/tháng</span>
                        </div>
                        <p data-care-cycle-note data-i18n="care.monthlyNote" class="mt-1 text-xs text-[#44546F]">
                            Đóng linh hoạt từng tháng
                        </p>
                        <ul class="mt-6 space-y-3 border-t border-[#DFE1E6] pt-5 text-sm text-[#172B4D]">
                            <li data-i18n="care.c1.f1">- Duy trì máy chủ ổn định và bảo mật 24/7</li>
                            <li data-i18n="care.c1.f2">- Sao lưu dữ liệu khách hàng định kỳ hàng tuần</li>
                            <li data-i18n="care.c1.f3">- Theo dõi luồng báo khách Zalo và Telegram liên tục</li>
                            <li data-i18n="care.c1.f4">- Hỗ trợ sửa chữ, ảnh, bảng giá 2 lần mỗi tháng</li>
                        </ul>
                    </div>
                    <button type="button"
                            data-care-plan
                            data-care-name-vi="Gói An Tâm"
                            data-care-name-en="Care Basic"
                            data-price-monthly-label="490.000đ/tháng"
                            data-price-yearly-label="390.000đ/tháng"
                            data-select-plan="Gói An Tâm"
                            data-i18n="care.btn"
                            class="mt-8 w-full rounded-full border border-[#DFE1E6] bg-white px-5 py-3 text-sm font-semibold text-[#172B4D] transition-colors duration-200 hover:border-[#0C66E4] hover:text-[#0C66E4]">
                        Đăng ký gói này
                    </button>
                </article>

                <article class="scroll-card relative flex flex-col justify-between rounded-2xl bg-white p-8 shadow-[0_12px_32px_rgba(12,102,228,0.06)]">
                    <svg class="pointer-events-none absolute inset-0 h-full w-full" preserveAspectRatio="none" aria-hidden="true">
                        <rect class="dashed-marquee-rect" x="1" y="1" width="99%" height="99%" rx="16" fill="none" stroke="#0C66E4" stroke-width="1.6"/>
                    </svg>
                    <div>
                        <div class="flex items-baseline justify-between gap-2">
                            <h3 data-i18n="care.c2.name" class="text-lg font-bold text-[#172B4D]">Gói Đồng Hành</h3>
                            <span data-i18n="care.c2.badge" class="text-xs font-semibold text-[#0C66E4]">Khuyên dùng</span>
                        </div>
                        <div class="mt-5 flex items-baseline gap-1">
                            <span class="care-price-value text-3xl font-extrabold tracking-[-0.03em] text-[#0C66E4]"
                                  data-monthly="990000"
                                  data-yearly="790000"
                                  data-current-price="990000">990.000đ</span>
                            <span data-i18n="care.perMonth" class="text-sm font-medium text-[#44546F]">/tháng</span>
                        </div>
                        <p data-care-cycle-note data-i18n="care.monthlyNote" class="mt-1 text-xs text-[#44546F]">
                            Đóng linh hoạt từng tháng
                        </p>
                        <ul class="mt-6 space-y-3 border-t border-[#DFE1E6] pt-5 text-sm text-[#172B4D]">
                            <li data-i18n="care.c2.f1">- Bao gồm toàn bộ quyền lợi của Gói An Tâm</li>
                            <li data-i18n="care.c2.f2">- Đổi banner, ưu đãi không giới hạn trong 4 giờ</li>
                            <li data-i18n="care.c2.f3">- Tặng 1 trang nhân bản theo chiến dịch mới mỗi tháng</li>
                            <li data-i18n="care.c2.f4">- Tổng hợp nguồn khách hàng hiệu quả cuối mỗi tháng</li>
                        </ul>
                    </div>
                    <button type="button"
                            data-care-plan
                            data-care-name-vi="Gói Đồng Hành"
                            data-care-name-en="Care Growth"
                            data-price-monthly-label="990.000đ/tháng"
                            data-price-yearly-label="790.000đ/tháng"
                            data-select-plan="Gói Đồng Hành"
                            data-i18n="care.btn"
                            class="mt-8 w-full rounded-full bg-[#0C66E4] px-5 py-3 text-sm font-semibold text-white transition-colors duration-200 hover:bg-[#0055CC]">
                        Đăng ký gói này
                    </button>
                </article>

                <article class="scroll-card flex flex-col justify-between rounded-2xl border border-[#DFE1E6] bg-white/95 p-8">
                    <div>
                        <h3 data-i18n="care.c3.name" class="text-lg font-bold text-[#172B4D]">Gói Tăng Trưởng</h3>
                        <div class="mt-5 flex items-baseline gap-1">
                            <span class="care-price-value text-3xl font-extrabold tracking-[-0.03em] text-[#172B4D]"
                                  data-monthly="1990000"
                                  data-yearly="1590000"
                                  data-current-price="1990000">1.990.000đ</span>
                            <span data-i18n="care.perMonth" class="text-sm font-medium text-[#44546F]">/tháng</span>
                        </div>
                        <p data-care-cycle-note data-i18n="care.monthlyNote" class="mt-1 text-xs text-[#44546F]">
                            Đóng linh hoạt từng tháng
                        </p>
                        <ul class="mt-6 space-y-3 border-t border-[#DFE1E6] pt-5 text-sm text-[#172B4D]">
                            <li data-i18n="care.c3.f1">- Phù hợp bên chạy ngân sách quảng cáo lớn quanh năm</li>
                            <li data-i18n="care.c3.f2">- Làm mới giao diện theo từng mùa chiến dịch</li>
                            <li data-i18n="care.c3.f3">- Thử nghiệm tiêu đề và nút đăng ký để tăng tỷ lệ chốt đơn</li>
                            <li data-i18n="care.c3.f4">- Hỗ trợ ưu tiên trực tiếp 24/7 qua Zalo và Telegram</li>
                        </ul>
                    </div>
                    <button type="button"
                            data-care-plan
                            data-care-name-vi="Gói Tăng Trưởng"
                            data-care-name-en="Care Scale"
                            data-price-monthly-label="1.990.000đ/tháng"
                            data-price-yearly-label="1.590.000đ/tháng"
                            data-select-plan="Gói Tăng Trưởng"
                            data-i18n="care.btn"
                            class="mt-8 w-full rounded-full border border-[#DFE1E6] bg-white px-5 py-3 text-sm font-semibold text-[#172B4D] transition-colors duration-200 hover:border-[#0C66E4] hover:text-[#0C66E4]">
                        Đăng ký gói này
                    </button>
                </article>
            </div>
        </div>
    </section>

    <!-- Section 05: Clean Hairline FAQ (#F7F8F9) -->
    <section id="faq" class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-24 md:py-28">
        <div class="mx-auto max-w-3xl px-6">
            <div class="mb-10">
                <p data-i18n="faq.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                    05 - HỎI ĐÁP
                </p>
                <h2 data-i18n="faq.title" class="mt-3 text-3xl font-bold tracking-[-0.03em] text-[#172B4D] sm:text-4xl">
                    Câu hỏi thường gặp khi thiết kế Landing Page.
                </h2>
            </div>

            <div class="divide-y divide-[#DFE1E6] border-b border-t border-[#DFE1E6]">
                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="true"
                                class="flex w-full items-center justify-between gap-4 py-5 text-left text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q1">Thiết kế Landing Page tại landingstudio. khác gì với tự làm bằng công cụ kéo thả?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#0C66E4] rotate-45 transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="pb-5 pr-8 text-sm leading-relaxed text-[#44546F]">
                        <p data-i18n="faq.a1">Giao diện được thiết kế riêng theo đúng nhận diện thương hiệu của bạn nên không bị trùng lặp. Ngoài ra trang được tích hợp sẵn bộ lọc số điện thoại ảo và hệ thống báo khách về Zalo, Telegram mà bạn không cần trả thêm tiền thuê nhiều ứng dụng rời rạc.</p>
                    </div>
                </article>

                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 py-5 text-left text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q2">Tính năng lọc số ảo và báo khách về Zalo, Telegram hoạt động ra sao?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden pb-5 pr-8 text-sm leading-relaxed text-[#44546F]">
                        <p data-i18n="faq.a2">Khi khách bấm gửi, hệ thống kiểm tra đúng đầu số di động Việt Nam và chặn các lượt spam tự động. Đơn hợp lệ sẽ được lưu lại kèm tên chiến dịch quảng cáo và gửi tin nhắn ngay tới Zalo của bạn hoặc nhóm Telegram cho đội Sale gọi chốt.</p>
                    </div>
                </article>

                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 py-5 text-left text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q3">Thời gian hoàn thành một Landing Page là bao lâu?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden pb-5 pr-8 text-sm leading-relaxed text-[#44546F]">
                        <p data-i18n="faq.a3">Tùy theo gói bạn chọn, thời gian thiết kế và kết nối hệ thống từ 3 đến 7 ngày làm việc kể từ lúc hai bên chốt thông điệp và hình ảnh sản phẩm.</p>
                    </div>
                </article>

                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 py-5 text-left text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q4">Sau này tôi muốn thay chữ hay cập nhật khuyến mãi thì làm thế nào?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden pb-5 pr-8 text-sm leading-relaxed text-[#44546F]">
                        <p data-i18n="faq.a4">Bạn sẽ nhận hướng dẫn đầy đủ để tự thay đổi nội dung cơ bản, hoặc chỉ cần nhắn qua Zalo trong thời gian bảo hành hay gói chăm sóc để đội ngũ hỗ trợ cập nhật giúp bạn.</p>
                    </div>
                </article>

                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 py-5 text-left text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q5">Chi phí thiết kế trọn gói đã bao gồm gắn mã đo lường quảng cáo chưa?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden pb-5 pr-8 text-sm leading-relaxed text-[#44546F]">
                        <p data-i18n="faq.a5">Đã bao gồm đầy đủ. Chúng tôi hỗ trợ gắn mã theo dõi chuyển đổi cho Facebook, Google, TikTok và tối ưu các thẻ tiêu đề chuẩn SEO trước khi bàn giao.</p>
                    </div>
                </article>
            </div>
        </div>
    </section>

    <!-- Section 06: Contact Split & Dashed Blueprint Form (#FFFFFF) -->
    <section id="register-form" class="border-t border-[#DFE1E6] bg-[#FFFFFF] py-24 md:py-32">
        <div class="mx-auto grid max-w-6xl items-start gap-12 px-6 lg:grid-cols-12">
            <div class="lg:col-span-5">
                <p data-i18n="form.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                    06 - LIÊN HỆ
                </p>
                <h2 data-i18n="form.title" class="mt-3 text-3xl font-bold leading-tight tracking-[-0.03em] text-[#172B4D] sm:text-4xl">
                    Sẵn sàng cho một Landing Page xứng tầm thương hiệu của bạn?
                </h2>
                <p data-i18n="form.subtitle" class="mt-4 text-base leading-relaxed text-[#44546F]">
                    Để lại số điện thoại, mình sẽ nhắn Zalo hoặc gọi trao đổi trực tiếp phương án thiết kế và báo khách phù hợp nhất cho bạn.
                </p>
            </div>

            <div class="lg:col-span-7">
                <div class="canvas-dashed-frame rounded-2xl bg-white p-7 sm:p-10">
                    <form id="lead-capture-form"
                          data-endpoint="${pageContext.request.contextPath}/api/v1/leads"
                          data-theme="light"
                          class="space-y-5"
                          novalidate>
                        <div class="hidden" aria-hidden="true">
                            <label for="website_url">Website URL</label>
                            <input type="text" id="website_url" name="website_url" tabindex="-1" autocomplete="off">
                        </div>

                        <div>
                            <label for="fullName" class="mb-2 block text-sm font-semibold text-[#172B4D]">
                                <span data-i18n="form.nameLabel">Họ và tên</span> <span class="text-rose-500">*</span>
                            </label>
                            <input type="text" id="fullName" name="fullName" required
                                   data-i18n-placeholder="form.namePlaceholder"
                                   placeholder="Ví dụ: Nguyễn Văn An"
                                   class="w-full rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] px-4 py-3 text-sm text-[#172B4D] placeholder-[#44546F]/60 outline-none transition-colors duration-200 focus:border-[#0C66E4] focus:bg-white focus:ring-4 focus:ring-[#0C66E4]/15">
                        </div>

                        <div>
                            <label for="phone" class="mb-2 block text-sm font-semibold text-[#172B4D]">
                                <span data-i18n="form.phoneLabel">Số điện thoại</span> <span class="text-rose-500">*</span>
                            </label>
                            <input type="tel" id="phone" name="phone" required
                                   data-i18n-placeholder="form.phonePlaceholder"
                                   placeholder="Ví dụ: 0912345678"
                                   class="w-full rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] px-4 py-3 text-sm text-[#172B4D] placeholder-[#44546F]/60 outline-none transition-colors duration-200 focus:border-[#0C66E4] focus:bg-white focus:ring-4 focus:ring-[#0C66E4]/15">
                        </div>

                        <div>
                            <label for="note" class="mb-2 block text-sm font-semibold text-[#172B4D]">
                                <span data-i18n="form.noteLabel">Gói quan tâm hoặc nhu cầu của bạn</span>
                            </label>
                            <textarea id="note" name="note" rows="3"
                                      data-i18n-placeholder="form.notePlaceholder"
                                      placeholder="Ví dụ: Mình muốn thiết kế Landing Page chạy Ads cho nha khoa..."
                                      class="w-full rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] px-4 py-3 text-sm text-[#172B4D] placeholder-[#44546F]/60 outline-none transition-colors duration-200 focus:border-[#0C66E4] focus:bg-white focus:ring-4 focus:ring-[#0C66E4]/15"></textarea>
                        </div>

                        <button type="submit" id="submit-btn"
                                class="flex w-full items-center justify-center rounded-full bg-[#0C66E4] px-6 py-3.5 text-sm font-semibold text-white transition-colors duration-200 hover:bg-[#0055CC] disabled:cursor-not-allowed disabled:opacity-60">
                            <span id="submit-btn-text" data-i18n="form.submit">Gửi yêu cầu tư vấn</span>
                        </button>

                        <div id="form-feedback" class="hidden rounded-xl border px-4 py-3 text-sm" role="status" aria-live="polite"></div>
                    </form>
                </div>
            </div>
        </div>
    </section>
</main>

<!-- Minimalist Footer (#F7F8F9) -->
<footer class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-10">
    <div class="mx-auto flex max-w-6xl flex-col items-center justify-between gap-4 px-6 sm:flex-row">
        <a href="${pageContext.request.contextPath}/" class="inline-flex items-baseline text-[18px] tracking-[-0.035em] select-none group">
            <span class="font-bold text-[#0C66E4] transition-colors duration-200 group-hover:text-[#0055CC]">landing</span>
            <span class="font-normal text-[#172B4D]">studio.</span>
        </a>
        <div data-i18n="footer.contact" class="text-xs text-[#44546F]">
            contact@landingstudio.vn - Zalo/Hotline: 0968 293 081
        </div>
        <div data-i18n="footer.copy" class="text-xs text-[#44546F]">
            &copy; 2026 landingstudio.
        </div>
    </div>
</footer>

<script src="${pageContext.request.contextPath}/assets/js/i18n.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/motion-core.js"></script>
</body>
</html>
