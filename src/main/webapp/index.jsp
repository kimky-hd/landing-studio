<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>landingstudio. — Thiết Kế Landing Page Chốt Đơn &amp; Báo Khách Zalo Tức Thì</title>
    <meta name="description" content="Dịch vụ thiết kế Landing Page chuyên nghiệp cho doanh nghiệp chạy quảng cáo Facebook, Google, TikTok. Giao diện gọn đẹp trên điện thoại, mở mượt 4G và báo khách mới về Zalo chỉ trong 1 giây.">
    <meta name="keywords" content="thiết kế landing page, dịch vụ làm landing page, thiết kế landing page bán hàng, landing page chạy quảng cáo, báo lead zalo">
    <meta name="robots" content="index, follow">
    <link rel="canonical" href="${pageContext.request.scheme}://${pageContext.request.serverName}${pageContext.request.contextPath}/">

    <!-- Open Graph -->
    <meta property="og:type" content="website">
    <meta property="og:locale" content="vi_VN">
    <meta property="og:title" content="landingstudio. — Thiết Kế Landing Page Chốt Đơn &amp; Báo Khách Zalo Tức Thì">
    <meta property="og:description" content="Dịch vụ thiết kế Landing Page chuyên nghiệp giúp tối ưu tỷ lệ chuyển đổi quảng cáo. Mở nhanh trên điện thoại và báo khách mới về Zalo trong 1 giây.">
    <meta property="og:url" content="${pageContext.request.scheme}://${pageContext.request.serverName}${pageContext.request.contextPath}/">

    <!-- Twitter Card -->
    <meta name="twitter:card" content="summary_large_image">
    <meta name="twitter:title" content="landingstudio. — Thiết Kế Landing Page Chốt Đơn &amp; Báo Khách Zalo Tức Thì">
    <meta name="twitter:description" content="Thiết kế Landing Page tối giản, mở mượt 4G và tự động báo khách mới về Zalo trong 1 giây.">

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
            background-image: radial-gradient(#CBD5E1 1.25px, transparent 1.25px);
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
          "description": "Dịch vụ thiết kế Landing Page chuyển đổi cao cho doanh nghiệp chạy quảng cáo, mở nhanh trên điện thoại và báo khách mới về Zalo trong 1 giây.",
          "url": "https://landingstudio.vn/",
          "areaServed": "VN",
          "telephone": "+84968293081",
          "email": "contact@landingstudio.vn",
          "hasOfferCatalog": {
            "@type": "OfferCatalog",
            "name": "Dịch vụ Thiết kế & Chăm sóc Landing Page",
            "itemListElement": [
              {
                "@type": "Offer",
                "itemOffered": {
                  "@type": "Service",
                  "name": "Studio Start — Thiết kế Landing Page trọn gói"
                },
                "price": "3900000",
                "priceCurrency": "VND"
              },
              {
                "@type": "Offer",
                "itemOffered": {
                  "@type": "Service",
                  "name": "Studio Growth — Thiết kế Landing Page kể chuyện chuyển đổi cao"
                },
                "price": "6900000",
                "priceCurrency": "VND"
              },
              {
                "@type": "Offer",
                "itemOffered": {
                  "@type": "Service",
                  "name": "Studio Signature — Thiết kế Landing Page độc bản toàn diện"
                },
                "price": "11900000",
                "priceCurrency": "VND"
              },
              {
                "@type": "Offer",
                "itemOffered": {
                  "@type": "Service",
                  "name": "Gói An Tâm — Chăm sóc & Vận hành Landing Page"
                },
                "price": "490000",
                "priceCurrency": "VND"
              },
              {
                "@type": "Offer",
                "itemOffered": {
                  "@type": "Service",
                  "name": "Gói Đồng Hành — Chăm sóc & Nhân bản chiến dịch hàng tháng"
                },
                "price": "990000",
                "priceCurrency": "VND"
              },
              {
                "@type": "Offer",
                "itemOffered": {
                  "@type": "Service",
                  "name": "Gói Tăng Trưởng — Tối ưu chuyển đổi chiến dịch định kỳ"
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
              "name": "Thiết kế Landing Page mất bao lâu thì xong?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Tùy gói bạn chọn, thời gian hoàn thiện thường từ 3 đến 7 ngày làm việc kể từ lúc hai bên thống nhất nội dung và hình ảnh sản phẩm."
              }
            },
            {
              "@type": "Question",
              "name": "Tôi không rành kỹ thuật, sau này muốn sửa chữ hay đổi khuyến mãi có dễ không?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Hoàn toàn dễ. Bạn được bàn giao hướng dẫn cụ thể để tự thay nội dung cơ bản, hoặc chỉ cần nhắn qua Zalo để đội ngũ cập nhật giúp bạn."
              }
            },
            {
              "@type": "Question",
              "name": "Tính năng báo khách về Zalo hoạt động như thế nào?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Ngay khi khách bấm gửi form trên Landing Page, tên, số điện thoại, ghi chú và nguồn quảng cáo sẽ tự động gửi về tin nhắn Zalo của bạn và lưu vào bảng tính."
              }
            },
            {
              "@type": "Question",
              "name": "Tôi đã có website công ty rồi thì có cần làm thêm Landing Page không?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Rất nên có nếu bạn đang chạy quảng cáo. Landing Page tập trung phục vụ đúng 1 sản phẩm hoặc ưu đãi cụ thể nên tỷ lệ giữ chân và để lại số cao hơn website thông thường."
              }
            },
            {
              "@type": "Question",
              "name": "Chi phí thiết kế đã bao gồm gắn mã đo quảng cáo chưa?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Đã bao gồm. Trước khi bàn giao, chúng tôi hỗ trợ gắn sẵn mã theo dõi chuyển đổi cho Facebook, Google hoặc TikTok."
              }
            }
          ]
        }
      ]
    }
    </script>
</head>
<body class="bg-[#FFFFFF] font-sans text-[#172B4D] antialiased selection:bg-[#E9F2FF] selection:text-[#0C66E4]">

<!-- Minimalist White-Blue Navbar -->
<header class="sticky top-0 z-50 border-b border-[#DFE1E6] bg-white/85 backdrop-blur-xl">
    <div class="mx-auto flex max-w-6xl items-center justify-between px-6 py-3.5">
        <a href="${pageContext.request.contextPath}/" class="inline-flex items-baseline text-[20px] tracking-[-0.035em] select-none group">
            <span class="font-bold text-[#0C66E4] transition-colors duration-200 group-hover:text-[#0055CC]">landing</span>
            <span class="font-normal text-[#172B4D]">studio.</span>
        </a>

        <nav class="hidden items-center gap-6 text-sm font-medium text-[#44546F] md:flex" aria-label="Điều hướng chính">
            <button type="button" onclick="lenis.scrollTo('#chapter-2')" data-i18n="nav.story" class="transition-colors duration-200 hover:text-[#0C66E4]">
                Giải pháp
            </button>
            <button type="button" onclick="lenis.scrollTo('#why-landing-page')" data-i18n="nav.why" class="transition-colors duration-200 hover:text-[#0C66E4]">
                Điểm khác biệt
            </button>
            <button type="button" onclick="lenis.scrollTo('#chapter-3')" data-i18n="nav.demos" class="transition-colors duration-200 hover:text-[#0C66E4]">
                Mẫu thực tế
            </button>
            <button type="button" onclick="lenis.scrollTo('#pricing')" data-i18n="nav.pricing" class="transition-colors duration-200 hover:text-[#0C66E4]">
                Bảng giá
            </button>
            <button type="button" onclick="lenis.scrollTo('#care-plans')" data-i18n="nav.care" class="transition-colors duration-200 hover:text-[#0C66E4]">
                Chăm sóc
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
                Tư vấn làm trang
            </button>
        </div>
    </div>
</header>

<main>
    <!-- Prologue — Editorial Hero + Minimal Stitch Dot Canvas -->
    <section id="hero-section" class="relative overflow-hidden bg-[#FFFFFF] pb-24 pt-24 md:pt-28">
        <div class="bg-stitch-dots pointer-events-none absolute inset-0" aria-hidden="true"></div>
        <div class="pointer-events-none absolute inset-x-0 top-0 h-[480px] bg-[radial-gradient(ellipse_at_top,rgba(12,102,228,0.05),transparent_70%)]" aria-hidden="true"></div>

        <div class="relative mx-auto max-w-6xl px-6">
            <!-- Unobstructed Editorial Hero Typography -->
            <div class="mx-auto max-w-4xl text-center">
                <span data-i18n="hero.badge"
                      class="hero-anim inline-flex items-center rounded-full bg-[#E9F2FF] px-4 py-1.5 text-xs font-semibold tracking-wider text-[#0C66E4]">
                    DỊCH VỤ THIẾT KẾ LANDING PAGE CHỐT ĐƠN
                </span>

                <h1 class="mt-8 text-4xl font-extrabold leading-[1.15] tracking-[-0.03em] text-[#172B4D] sm:text-5xl md:text-[56px]">
                    <span class="hero-line block">
                        <span data-i18n="hero.titlePrefix">Thiết kế Landing Page </span><span class="font-editorial font-medium italic tracking-[-0.01em] text-[#0C66E4]" data-i18n="hero.titleItalic">đủ cuốn</span><span data-i18n="hero.titleSuffix"> để khách xem xong là muốn để lại số.</span>
                    </span>
                </h1>

                <p data-i18n="hero.subtitle"
                   class="hero-anim mx-auto mt-7 max-w-2xl text-base leading-relaxed text-[#44546F] sm:text-lg">
                    Thay vì gửi khách chạy quảng cáo vào một trang web rối mắt, landingstudio. dựng sẵn cho bạn một Landing Page gọn đẹp, mở mượt trên điện thoại và báo khách mới về Zalo chỉ trong 1 giây.
                </p>

                <div class="hero-anim mt-10 flex flex-wrap items-center justify-center gap-5">
                    <button type="button"
                            onclick="lenis.scrollTo('#register-form')"
                            data-i18n="hero.ctaPrimary"
                            class="rounded-full bg-[#0C66E4] px-7 py-3.5 text-sm font-semibold text-white transition-colors duration-200 hover:bg-[#0055CC]">
                        Tư vấn cho tôi
                    </button>
                    <button type="button"
                            onclick="lenis.scrollTo('#chapter-3')"
                            data-i18n="hero.ctaSecondary"
                            class="rounded-full border border-[#DFE1E6] bg-white px-7 py-3.5 text-sm font-semibold text-[#172B4D] transition-colors duration-200 hover:border-[#0C66E4] hover:text-[#0C66E4]">
                        Xem 3 mẫu thật
                    </button>
                </div>
            </div>

            <!-- Interactive Self-Playing Canvas Stage (video-like drag, dashed marquee & typing) -->
            <div class="mx-auto mt-16 max-w-5xl md:mt-20">
                <div id="hero-canvas-stage"
                     class="canvas-dashed-frame relative rounded-[22px] bg-white/85 p-6 backdrop-blur-xs sm:p-10 md:py-12">
                    <span data-i18n="canvas.flowPill"
                          class="absolute -top-3.5 left-6 rounded-full bg-[#0C66E4] px-3 py-1 text-[11px] font-semibold tracking-wide text-white shadow-xs">
                        ✦ Cách một Landing Page kéo khách ở lại
                    </span>

                    <!-- Actor Cursor 1: Designer Drag & Type (Desktop only) -->
                    <div id="actor-cursor-1"
                         class="pointer-events-none absolute left-0 top-0 z-30 hidden md:flex items-start gap-1 opacity-0"
                         aria-hidden="true">
                        <svg class="h-4 w-4 shrink-0 drop-shadow-sm" viewBox="0 0 24 24" fill="none">
                            <path d="M4 3L20 11L12.5 13.5L10 21L4 3Z" fill="#0C66E4" stroke="#FFFFFF" stroke-width="1.6" stroke-linejoin="round"/>
                        </svg>
                        <div class="mt-2.5 inline-flex items-center gap-2 whitespace-nowrap rounded-full border border-[#DFE1E6] bg-white px-3 py-1 text-[11px] font-medium text-[#172B4D] shadow-[0_8px_24px_rgba(23,43,77,0.10)]">
                            <span class="h-2 w-2 rounded-full bg-[#0C66E4]"></span>
                            <span data-i18n="cursor.heroLeft">Bố cục · Sắp xếp điểm nhấn</span>
                        </div>
                    </div>

                    <!-- Actor Cursor 2: Zalo Trigger (Desktop only) -->
                    <div id="actor-cursor-2"
                         class="pointer-events-none absolute left-0 top-0 z-30 hidden md:flex items-start gap-1 opacity-0"
                         aria-hidden="true">
                        <svg class="h-4 w-4 shrink-0 drop-shadow-sm" viewBox="0 0 24 24" fill="none">
                            <path d="M4 3L20 11L12.5 13.5L10 21L4 3Z" fill="#10B981" stroke="#FFFFFF" stroke-width="1.6" stroke-linejoin="round"/>
                        </svg>
                        <div class="mt-2.5 inline-flex items-center gap-2 whitespace-nowrap rounded-full border border-[#DFE1E6] bg-white px-3 py-1 text-[11px] font-medium text-[#172B4D] shadow-[0_8px_24px_rgba(23,43,77,0.10)]">
                            <span class="h-2 w-2 rounded-full bg-[#10B981]"></span>
                            <span data-i18n="cursor.heroRight">Zalo · Khách mới +1</span>
                        </div>
                    </div>

                    <!-- 3 Canvas Slots -->
                    <div class="flex flex-col items-stretch gap-4 md:flex-row md:items-center md:gap-3">
                        <!-- Slot 1 -->
                        <div id="canvas-slot-1" class="relative flex-1">
                            <!-- Running Dashed Marquee Box 1 -->
                            <div id="canvas-marquee-1" class="pointer-events-none absolute left-0 top-0 z-20 overflow-hidden opacity-0" aria-hidden="true">
                                <svg class="h-full w-full" preserveAspectRatio="none">
                                    <rect class="dashed-marquee-rect" x="1" y="1" width="99%" height="98%" rx="16" fill="rgba(12,102,228,0.04)" stroke="#0C66E4" stroke-width="1.5"/>
                                </svg>
                            </div>

                            <div id="canvas-card-1" class="rounded-2xl border border-[#DFE1E6] bg-white p-5 shadow-xs">
                                <h3 data-i18n="canvas.flow1Title" class="text-base font-bold text-[#172B4D]">Nổi bật trong 3 giây đầu</h3>
                                <p data-i18n="canvas.flow1Desc" class="mt-1 text-xs font-medium text-[#44546F]">Khách thấy ngay thứ họ cần, không bỏ đi</p>
                            </div>
                        </div>

                        <!-- Dashed Connector 1 -->
                        <div id="canvas-arrow-1" class="flex items-center justify-center py-1 md:px-1" aria-hidden="true">
                            <svg class="h-6 w-10 rotate-90 md:rotate-0" viewBox="0 0 40 16" fill="none">
                                <line class="dashed-arrow-line" x1="2" y1="8" x2="32" y2="8" stroke="#0C66E4" stroke-width="1.6"/>
                                <path d="M29 3.5L36 8L29 12.5" stroke="#0C66E4" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/>
                            </svg>
                        </div>

                        <!-- Slot 2 -->
                        <div id="canvas-slot-2" class="relative flex-1">
                            <!-- Running Dashed Drag Outline 2 -->
                            <div id="canvas-marquee-2" class="pointer-events-none absolute inset-0 z-20 opacity-0" aria-hidden="true">
                                <svg class="h-full w-full" preserveAspectRatio="none">
                                    <rect class="dashed-marquee-rect" x="1" y="1" width="99%" height="98%" rx="16" fill="rgba(12,102,228,0.04)" stroke="#0C66E4" stroke-width="1.5"/>
                                </svg>
                            </div>

                            <div id="canvas-card-2" class="rounded-2xl border border-[#DFE1E6] bg-white p-5 shadow-xs">
                                <h3 class="min-h-[24px] text-base font-bold text-[#172B4D]">
                                    <span id="canvas-typed-title" data-i18n="canvas.flow2Title">Kể chuyện mạch lạc</span><span id="canvas-typed-caret" class="ml-0.5 inline-block h-4 w-[2px] align-middle bg-[#0C66E4] opacity-0"></span>
                                </h3>
                                <p data-i18n="canvas.flow2Desc" class="mt-1 text-xs font-medium text-[#44546F]">Đọc mượt trên màn hình điện thoại</p>
                            </div>
                        </div>

                        <!-- Dashed Connector 2 -->
                        <div id="canvas-arrow-2" class="flex items-center justify-center py-1 md:px-1" aria-hidden="true">
                            <svg class="h-6 w-10 rotate-90 md:rotate-0" viewBox="0 0 40 16" fill="none">
                                <line class="dashed-arrow-line" x1="2" y1="8" x2="32" y2="8" stroke="#0C66E4" stroke-width="1.6"/>
                                <path d="M29 3.5L36 8L29 12.5" stroke="#0C66E4" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/>
                            </svg>
                        </div>

                        <!-- Slot 3 -->
                        <div id="canvas-slot-3" class="relative flex-1">
                            <!-- Running Dashed Marquee Box 3 -->
                            <div id="canvas-marquee-3" class="pointer-events-none absolute left-0 top-0 z-20 overflow-hidden opacity-0" aria-hidden="true">
                                <svg class="h-full w-full" preserveAspectRatio="none">
                                    <rect class="dashed-marquee-rect" x="1" y="1" width="99%" height="98%" rx="16" fill="rgba(16,185,129,0.05)" stroke="#10B981" stroke-width="1.5"/>
                                </svg>
                            </div>

                            <div id="canvas-card-3" class="relative rounded-2xl border border-[#0C66E4]/35 bg-[#E9F2FF]/75 p-5 shadow-xs">
                                <span id="canvas-zalo-ping"
                                      class="absolute -right-2 -top-2.5 rounded-full bg-[#10B981] px-2 py-0.5 text-[10px] font-bold text-white shadow-xs">
                                    +1
                                </span>
                                <h3 data-i18n="canvas.flow3Title" class="text-base font-bold text-[#172B4D]">Ting Zalo ngay khi gửi</h3>
                                <p data-i18n="canvas.flow3Desc" class="mt-1 text-xs font-semibold text-[#0C66E4]">Sale gọi chốt đơn khi khách còn nhớ</p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- Chapter 01: Purpose & Business Reality (#F7F8F9) -->
    <section id="chapter-1" class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-24 md:py-32">
        <div class="mx-auto max-w-4xl px-6">
            <span data-i18n="ch1.eyebrow" class="text-xs font-semibold uppercase tracking-widest text-[#0C66E4]">
                01 · VÌ SAO QUẢNG CÁO CHƯA RA ĐƠN
            </span>

            <h2 data-i18n="ch1.title" class="mt-4 text-3xl font-bold leading-tight tracking-[-0.03em] text-[#172B4D] sm:text-5xl">
                Khách bấm vào quảng cáo, liếc qua 3 giây rồi lặng lẽ đóng lại.
            </h2>

            <div class="mt-12 space-y-10">
                <p data-i18n="ch1.p1" class="reading-reveal text-2xl font-medium leading-relaxed tracking-[-0.02em] text-[#172B4D] sm:text-3xl">
                    Tiền chạy Facebook, Google hay TikTok Ads vẫn trừ đều mỗi ngày. Nhưng khi khách bấm vào link, nhiều trang web tải chậm, chữ nhỏ li ti và nhồi nhét quá nhiều thứ chẳng liên quan.
                </p>

                <p data-i18n="ch1.p2" class="reading-reveal text-2xl font-medium leading-relaxed tracking-[-0.02em] text-[#172B4D] sm:text-3xl">
                    Người mua không có thời gian để tự mày mò. Chỉ cần thấy rối hoặc phải chờ vài giây trên 4G, họ thoát ra ngay và bạn mất trắng tiền cho lượt bấm đó.
                </p>
            </div>
        </div>
    </section>

    <!-- Chapter 02: Fruitful-Inspired Scrollytelling Visual Stage (#FFFFFF + .bg-stitch-dots) -->
    <section id="chapter-2" class="relative overflow-x-clip border-t border-[#DFE1E6] bg-[#FFFFFF] py-24 md:py-32">
        <div class="bg-stitch-dots pointer-events-none absolute inset-0" aria-hidden="true"></div>

        <div class="relative mx-auto max-w-6xl px-6">
            <div class="mb-14 max-w-3xl">
                <span data-i18n="ch2.eyebrow" class="text-xs font-semibold uppercase tracking-widest text-[#0C66E4]">
                    02 · SỨ MỆNH CỦA LANDINGSTUDIO.
                </span>
                <h2 data-i18n="ch2.title" class="mt-3 text-3xl font-bold leading-[1.18] tracking-[-0.03em] text-[#172B4D] sm:text-4xl">
                    Chúng tôi không chỉ làm web cho đẹp. Chúng tôi thiết kế Landing Page để ra đơn.
                </h2>
                <p data-i18n="ch2.mission" class="mt-4 text-base leading-relaxed text-[#44546F] sm:text-lg">
                    Mỗi trang được dựng ra với một nhiệm vụ duy nhất: giúp khách hàng hiểu nhanh giá trị sản phẩm, tin tưởng bạn và bấm gửi thông tin dễ dàng.
                </p>
            </div>

            <div id="chapter-2-grid" class="grid items-start gap-10 lg:grid-cols-12 lg:gap-12">
                <!-- Left Sticky Rich Visual Canvas (3 Contrasting Scenes: Photo Contrast -> Conversion Flow -> Cobalt Zalo Stage) -->
                <div class="lg:sticky lg:top-24 lg:col-span-6">
                    <div class="relative rounded-[32px] border border-[#DFE1E6] bg-white p-4 shadow-[0_24px_64px_-16px_rgba(12,102,228,0.12)] sm:p-6">
                        <!-- Top Interactive Story Step Pills -->
                        <div class="mb-5 flex flex-wrap items-center justify-center gap-2" role="group" aria-label="Chọn chặng câu chuyện">
                            <button type="button" data-stage-dot="0" data-i18n="ch2.step1Pill" aria-pressed="true"
                                    class="rounded-full bg-[#0C66E4] px-3.5 py-1.5 text-xs font-semibold text-white shadow-xs transition-colors duration-200">
                                01 · Ấn tượng 3s
                            </button>
                            <button type="button" data-stage-dot="1" data-i18n="ch2.step2Pill" aria-pressed="false"
                                    class="rounded-full border border-[#DFE1E6] bg-white px-3.5 py-1.5 text-xs font-semibold text-[#44546F] transition-colors duration-200 hover:text-[#172B4D]">
                                02 · Thuyết phục
                            </button>
                            <button type="button" data-stage-dot="2" data-i18n="ch2.step3Pill" aria-pressed="false"
                                    class="rounded-full border border-[#DFE1E6] bg-white px-3.5 py-1.5 text-xs font-semibold text-[#44546F] transition-colors duration-200 hover:text-[#172B4D]">
                                03 · Chốt về Zalo
                            </button>
                        </div>

                        <!-- Multi-Scene Canvas Container -->
                        <div class="relative h-[430px] overflow-hidden rounded-[24px] border border-[#DFE1E6] bg-[#F4F8FE]">
                            <!-- Scene 0: Editorial Photography + Before vs After Mobile Comparison -->
                            <div class="absolute inset-0 flex flex-col justify-between p-5 will-change-transform" data-stage-panel="0">
                                <img src="https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?auto=format&fit=crop&w=1000&q=85"
                                     alt="Không gian dự án bất động sản hiển thị sắc nét ngay màn hình đầu Landing Page"
                                     loading="lazy"
                                     class="pointer-events-none absolute inset-0 h-full w-full object-cover">
                                <div class="pointer-events-none absolute inset-0 bg-gradient-to-t from-[#172B4D]/88 via-[#172B4D]/45 to-[#172B4D]/25" aria-hidden="true"></div>

                                <div class="relative z-10 flex items-center justify-between">
                                    <span data-i18n="ch2.s1.badge" class="rounded-full bg-white/95 px-3 py-1 text-[11px] font-bold text-[#0C66E4] shadow-xs">
                                        Trải nghiệm trên điện thoại
                                    </span>
                                    <span class="rounded-full bg-[#172B4D]/75 px-3 py-1 text-[11px] font-medium text-white backdrop-blur-xs">
                                        4G Mobile First
                                    </span>
                                </div>

                                <!-- Before vs After Contrast Cards -->
                                <div class="relative z-10 space-y-2.5">
                                    <div class="rounded-2xl border border-white/20 bg-white/15 px-4 py-2.5 text-white backdrop-blur-md">
                                        <span data-i18n="ch2.s1.oldLabel" class="text-[10px] font-bold uppercase tracking-wider text-rose-200">
                                            Trang cũ rối mắt
                                        </span>
                                        <p data-i18n="ch2.s1.oldText" class="mt-0.5 text-xs text-white/85 line-through">
                                            Tải chậm, chữ dày đặc -&gt; Thoát sau 3s
                                        </p>
                                    </div>

                                    <div class="rounded-2xl border border-white/60 bg-white/95 p-4 shadow-lg backdrop-blur-md">
                                        <span data-i18n="ch2.s1.newLabel" class="inline-block rounded-full bg-[#E9F2FF] px-2.5 py-0.5 text-[10px] font-bold text-[#0C66E4]">
                                            Landing Page chuẩn
                                        </span>
                                        <h4 data-i18n="ch2.s1.newText" class="mt-1.5 text-sm font-bold text-[#172B4D]">
                                            The Aurelia — Căn hộ hướng biển mở bán đợt 1
                                        </h4>
                                        <p data-i18n="ch2.s1.newSub" class="mt-1 text-xs leading-relaxed text-[#44546F]">
                                            Hình ảnh sắc nét, lời hứa rõ ràng ngay màn hình đầu tiên.
                                        </p>
                                    </div>
                                </div>
                            </div>

                            <!-- Scene 1: Tactile Reading Flow & Persuasion Anatomy -->
                            <div class="pointer-events-none absolute inset-0 flex flex-col justify-between bg-gradient-to-br from-[#F4F8FE] via-white to-[#EDF4FF] p-5 opacity-0 will-change-transform sm:p-6" data-stage-panel="1">
                                <div>
                                    <span data-i18n="ch2.s2.badge" class="inline-block rounded-full bg-[#E9F2FF] px-3 py-1 text-[11px] font-bold text-[#0C66E4]">
                                        Cấu trúc giữ nhịp đọc
                                    </span>
                                    <h4 data-i18n="ch2.s2.title" class="mt-3 text-lg font-bold leading-snug text-[#172B4D]">
                                        Điều gì khiến khách hàng sẵn sàng để lại số?
                                    </h4>
                                </div>

                                <div class="space-y-3">
                                    <div class="flex items-center justify-between gap-3 rounded-2xl border border-[#DFE1E6] bg-white px-4 py-3.5 text-xs font-semibold text-[#172B4D] shadow-xs">
                                        <span data-i18n="ch2.s2.step1">01 · Nói đúng vấn đề khách đang gặp</span>
                                        <span class="flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-[#E9F2FF] text-[10px] font-bold text-[#0C66E4]">&check;</span>
                                    </div>
                                    <div class="flex items-center justify-between gap-3 rounded-2xl border border-[#DFE1E6] bg-white px-4 py-3.5 text-xs font-semibold text-[#172B4D] shadow-xs">
                                        <span data-i18n="ch2.s2.step2">02 · Ảnh thực tế &amp; cam kết rõ bằng văn bản</span>
                                        <span class="flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-[#E9F2FF] text-[10px] font-bold text-[#0C66E4]">&check;</span>
                                    </div>
                                    <div class="flex items-center justify-between gap-3 rounded-2xl border border-[#0C66E4]/35 bg-[#E9F2FF]/65 px-4 py-3.5 text-xs font-semibold text-[#0C66E4] shadow-xs">
                                        <span data-i18n="ch2.s2.step3">03 · Nút bấm lớn ngay tầm ngón tay cái</span>
                                        <span class="flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-[#0C66E4] text-[10px] font-bold text-white">&check;</span>
                                    </div>
                                </div>

                                <div id="ch2-btn-highlight" data-i18n="ch2.s2.cta"
                                     class="rounded-full bg-[#0C66E4] py-3 text-center text-xs font-semibold text-white shadow-[0_10px_24px_rgba(12,102,228,0.25)]">
                                    Nhận bảng giá &amp; ưu đãi riêng
                                </div>
                            </div>

                            <!-- Scene 2: Deep Cobalt Conversion Stage + Live Zalo Notification -->
                            <div class="pointer-events-none absolute inset-0 flex flex-col justify-between bg-gradient-to-br from-[#0C66E4] via-[#0B5AD0] to-[#172B4D] p-5 text-white opacity-0 will-change-transform sm:p-6" data-stage-panel="2">
                                <div class="flex items-center justify-between">
                                    <span data-i18n="ch2.s3.badge" class="inline-block rounded-full bg-white/15 px-3 py-1 text-[11px] font-semibold text-white backdrop-blur-xs">
                                        Đồng bộ tức thì về Zalo
                                    </span>
                                    <span class="h-2.5 w-2.5 rounded-full bg-emerald-400 shadow-[0_0_12px_rgba(52,211,153,0.9)]"></span>
                                </div>

                                <div class="space-y-3">
                                    <div class="rounded-2xl border border-white/20 bg-white/12 px-4 py-3 text-xs font-medium text-emerald-200 backdrop-blur-xs">
                                        <span data-i18n="ch2.s3.submitted">Khách vừa hoàn tất biểu mẫu trên Landing Page &check;</span>
                                    </div>

                                    <!-- Live Zalo Notification Toast -->
                                    <div id="ch2-zalo-toast" class="rounded-2xl bg-white p-4 text-[#172B4D] shadow-[0_20px_44px_rgba(0,0,0,0.28)]">
                                        <div class="flex items-center justify-between">
                                            <span class="inline-flex items-center gap-2 text-xs font-bold text-[#0C66E4]">
                                                <span class="flex h-5 w-5 items-center justify-center rounded-md bg-[#0C66E4] text-[10px] font-extrabold text-white">Z</span>
                                                <span data-i18n="ch2.s3.app">Zalo Thông Báo</span>
                                            </span>
                                            <span data-i18n="ch2.s3.time" class="text-[11px] text-[#44546F]">Vừa xong</span>
                                        </div>
                                        <h4 data-i18n="ch2.s3.title" class="mt-3 text-sm font-bold text-[#172B4D]">
                                            +1 Khách mới quan tâm sản phẩm
                                        </h4>
                                        <p data-i18n="ch2.s3.desc" class="mt-1 text-xs leading-relaxed text-[#44546F]">
                                            Chị Thảo Vy · 0912 *** 678 · Bọc răng sứ · Nguồn: TikTok Ads
                                        </p>
                                    </div>
                                </div>

                                <div class="flex items-center justify-center gap-2 rounded-full border border-white/25 bg-white/15 py-2.5 text-xs font-semibold text-white backdrop-blur-xs">
                                    <span class="h-2 w-2 rounded-full bg-emerald-400"></span>
                                    <span data-i18n="ch2.s3.action">Gọi lại ngay khi khách còn nhớ</span>
                                </div>
                            </div>
                        </div>

                        <!-- Bottom Live Stage Caption Bar (Single clean slot so nothing overlaps content inside frame) -->
                        <div class="mt-4 flex min-h-[38px] items-center justify-center relative">
                            <div data-stage-float="0"
                                 class="inline-flex items-center gap-2 rounded-full border border-[#0C66E4]/20 bg-[#F4F8FE] px-4 py-1.5 text-xs font-semibold text-[#0C66E4]">
                                <span class="h-2 w-2 rounded-full bg-[#0C66E4]"></span>
                                <span data-i18n="ch2.s1.float">Mở mượt 4G · Giữ trọn 3 giây đầu</span>
                            </div>
                            <div data-stage-float="1"
                                 class="pointer-events-none absolute inline-flex items-center gap-2 rounded-full border border-[#0C66E4]/20 bg-[#F4F8FE] px-4 py-1.5 text-xs font-semibold text-[#0C66E4] opacity-0">
                                <span>&check;</span>
                                <span data-i18n="ch2.s2.float">Mạch đọc tự nhiên · Bấm mượt trên mobile</span>
                            </div>
                            <div data-stage-float="2"
                                 class="pointer-events-none absolute inline-flex items-center gap-2 rounded-full border border-emerald-500/25 bg-emerald-50 px-4 py-1.5 text-xs font-semibold text-emerald-700 opacity-0">
                                <span class="h-2 w-2 rounded-full bg-emerald-500"></span>
                                <span data-i18n="ch2.s3.float">Ting Zalo sau 1 giây · Không rơi rụng đơn</span>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Right Column: Vertical Scroll Progress Rail + 3 Interactive Tactile Story Cards -->
                <div class="relative lg:col-span-6 lg:pl-8">
                    <div class="pointer-events-none absolute bottom-10 left-0 top-10 hidden w-[2px] bg-[#DFE1E6] lg:block" aria-hidden="true">
                        <div id="ch2-progress-line" class="h-full w-full origin-top bg-[#0C66E4]"></div>
                    </div>

                    <div class="space-y-8">
                        <article data-stage-beat="0"
                                 class="cursor-pointer rounded-3xl border border-[#0C66E4] bg-white p-7 shadow-[0_14px_34px_rgba(12,102,228,0.10)] transition-colors duration-200 sm:p-8">
                            <div class="flex items-center justify-between gap-3">
                                <span data-i18n="ch2.b1.label" class="text-xs font-bold uppercase tracking-widest text-[#0C66E4]">
                                    CHẶNG 01 · ẤN TƯỢNG ĐẦU
                                </span>
                                <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">01</span>
                            </div>
                            <h3 data-i18n="ch2.b1.title" class="mt-3 text-xl font-bold tracking-[-0.02em] text-[#172B4D] sm:text-2xl">
                                Khách vừa bấm vào là thấy đúng điều họ tìm
                            </h3>
                            <p data-i18n="ch2.b1.desc" class="mt-3 text-sm leading-relaxed text-[#44546F] sm:text-base">
                                Hình ảnh mở ra sáng rõ trên 4G, tiêu đề nói thẳng vào lợi ích chính. Không menu thừa, không quảng cáo rối mắt kéo khách đi nơi khác.
                            </p>
                            <div data-i18n="ch2.b1.tag" class="mt-5 inline-flex items-center rounded-full bg-[#F4F8FE] px-3.5 py-1.5 text-xs font-semibold text-[#0C66E4]">
                                Thay vì trang chậm gây thoát -&gt; Mở gọn sáng ngay tức thì
                            </div>
                        </article>

                        <article data-stage-beat="1"
                                 class="cursor-pointer rounded-3xl border border-[#DFE1E6] bg-[#F7F8F9]/75 p-7 transition-colors duration-200 sm:p-8">
                            <div class="flex items-center justify-between gap-3">
                                <span data-i18n="ch2.b2.label" class="text-xs font-bold uppercase tracking-widest text-[#0C66E4]">
                                    CHẶNG 02 · DẪN DẮT TÂM LÝ
                                </span>
                                <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">02</span>
                            </div>
                            <h3 data-i18n="ch2.b2.title" class="mt-3 text-xl font-bold tracking-[-0.02em] text-[#172B4D] sm:text-2xl">
                                Cuộn tới đâu, bớt nghi ngờ tới đó
                            </h3>
                            <p data-i18n="ch2.b2.desc" class="mt-3 text-sm leading-relaxed text-[#44546F] sm:text-base">
                                Nội dung sắp theo đúng mạch suy nghĩ của người mua: giải quyết nỗi lo, đưa ảnh thật và phản hồi thật, rồi mới đặt nút đăng ký ngay tầm ngón tay cái.
                            </p>
                            <div data-i18n="ch2.b2.tag" class="mt-5 inline-flex items-center rounded-full bg-[#F4F8FE] px-3.5 py-1.5 text-xs font-semibold text-[#0C66E4]">
                                Chữ thoáng dễ đọc -&gt; Khách tự tin bấm đăng ký
                            </div>
                        </article>

                        <article data-stage-beat="2"
                                 class="cursor-pointer rounded-3xl border border-[#DFE1E6] bg-[#F7F8F9]/75 p-7 transition-colors duration-200 sm:p-8">
                            <div class="flex items-center justify-between gap-3">
                                <span data-i18n="ch2.b3.label" class="text-xs font-bold uppercase tracking-widest text-[#0C66E4]">
                                    CHẶNG 03 · KHÔNG SÓT KHÁCH
                                </span>
                                <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">03</span>
                            </div>
                            <h3 data-i18n="ch2.b3.title" class="mt-3 text-xl font-bold tracking-[-0.02em] text-[#172B4D] sm:text-2xl">
                                Khách vừa gửi số, Zalo báo về máy bạn ngay
                            </h3>
                            <p data-i18n="ch2.b3.desc" class="mt-3 text-sm leading-relaxed text-[#44546F] sm:text-base">
                                Không phải chờ mở file Excel hay đợi kiểm tra cuối ngày. Điện thoại của bạn nhận tin nhắn Zalo lập tức kèm đúng tên chiến dịch khách vừa bấm.
                            </p>
                            <div data-i18n="ch2.b3.tag" class="mt-5 inline-flex items-center rounded-full bg-[#F4F8FE] px-3.5 py-1.5 text-xs font-semibold text-[#0C66E4]">
                                Báo tin sau 1 giây -&gt; Gọi chốt đơn trước đối thủ
                            </div>
                        </article>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- Asymmetric Bento Showcase: Why Specialized Landing Page Wins (#F7F8F9) -->
    <section id="why-landing-page" class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-24 md:py-32">
        <div class="mx-auto max-w-6xl px-6">
            <div class="mb-14 max-w-3xl">
                <span data-i18n="bento.eyebrow" class="text-xs font-semibold uppercase tracking-widest text-[#0C66E4]">
                    VÌ SAO LANDING PAGE RIÊNG THẮNG THẾ
                </span>
                <h2 data-i18n="bento.title" class="mt-3 text-3xl font-bold leading-tight tracking-[-0.03em] text-[#172B4D] sm:text-4xl">
                    Một trang chuyên biệt làm tốt hơn cả một website cồng kềnh khi chạy Ads.
                </h2>
                <p data-i18n="bento.subtitle" class="mt-3 text-base leading-relaxed text-[#44546F]">
                    Mọi chi tiết trên Landing Page đều được tính toán để biến người xem quảng cáo thành cuộc gọi tư vấn.
                </p>
            </div>

            <!-- 12-Col Asymmetric Fruitful-Style Bento Grid -->
            <div class="grid gap-6 lg:grid-cols-12">
                <!-- Card 1 (7 Cols): Focus + Architectural Backdrop -->
                <article class="scroll-card flex flex-col justify-between rounded-[28px] border border-[#DFE1E6] bg-white p-8 lg:col-span-7">
                    <div>
                        <span data-i18n="bento.c1.tag" class="inline-block rounded-full bg-[#E9F2FF] px-3 py-1 text-xs font-semibold text-[#0C66E4]">
                            Tập trung 100% mục tiêu
                        </span>
                        <h3 data-i18n="bento.c1.title" class="mt-4 text-2xl font-bold leading-snug tracking-[-0.02em] text-[#172B4D]">
                            Một trang, một thông điệp, một hành động chốt đơn duy nhất.
                        </h3>
                        <p data-i18n="bento.c1.desc" class="mt-3 text-sm leading-relaxed text-[#44546F] sm:text-base">
                            Loại bỏ hàng tá thanh menu và tin tức dư thừa khiến khách phân tâm. Người xem chỉ đi theo một con đường thẳng tới form đăng ký hoặc nút gọi.
                        </p>
                    </div>
                    <div class="mt-7 flex flex-wrap gap-2.5">
                        <span data-i18n="bento.c1.chip1" class="rounded-full border border-[#DFE1E6] bg-[#F7F8F9] px-4 py-2 text-xs font-semibold text-[#172B4D]">
                            &check; Không menu gây xao nhãng
                        </span>
                        <span data-i18n="bento.c1.chip2" class="rounded-full border border-[#DFE1E6] bg-[#F7F8F9] px-4 py-2 text-xs font-semibold text-[#172B4D]">
                            &check; Tập trung đúng 1 sản phẩm chủ lực
                        </span>
                    </div>
                </article>

                <!-- Card 2 (5 Cols): High-Contrast Cobalt Notification Card -->
                <article class="scroll-card flex flex-col justify-between rounded-[28px] bg-gradient-to-br from-[#0C66E4] to-[#172B4D] p-8 text-white shadow-[0_20px_48px_rgba(12,102,228,0.18)] lg:col-span-5">
                    <div>
                        <span data-i18n="bento.c2.tag" class="inline-block rounded-full bg-white/15 px-3 py-1 text-xs font-semibold text-white">
                            Báo khách tự động
                        </span>
                        <h3 data-i18n="bento.c2.title" class="mt-4 text-2xl font-bold leading-snug tracking-[-0.02em] text-white">
                            Khách vừa gửi, bạn nhận tin Zalo liền tay.
                        </h3>
                        <p data-i18n="bento.c2.desc" class="mt-3 text-sm leading-relaxed text-blue-100">
                            Gọi lại trong 2 phút đầu giúp tăng mạnh tỷ lệ chốt đơn so với việc để qua ngày hôm sau.
                        </p>
                    </div>
                    <div class="mt-7 rounded-2xl border border-white/20 bg-white/12 p-4 backdrop-blur-xs">
                        <div class="flex items-center gap-2 text-xs font-bold text-emerald-300">
                            <span class="h-2 w-2 rounded-full bg-emerald-400"></span>
                            <span data-i18n="bento.c2.notifTitle">Khách mới từ Facebook Ads</span>
                        </div>
                        <p data-i18n="bento.c2.notifSub" class="mt-1 text-xs text-white/90">
                            Anh Minh Đức · 0908 *** 321 · Đã lưu về Google Sheets
                        </p>
                    </div>
                </article>

                <!-- Card 3 (5 Cols): Mobile Stat Highlight (#F4F8FE) -->
                <article class="scroll-card flex flex-col justify-between rounded-[28px] border border-[#0C66E4]/20 bg-[#F4F8FE] p-8 lg:col-span-5">
                    <div>
                        <span data-i18n="bento.c3.tag" class="inline-block rounded-full bg-white px-3 py-1 text-xs font-semibold text-[#0C66E4]">
                            Ưu tiên di động
                        </span>
                        <h3 data-i18n="bento.c3.title" class="mt-4 text-2xl font-bold leading-snug tracking-[-0.02em] text-[#172B4D]">
                            Thiết kế vừa vặn ngón tay cái trên 4G.
                        </h3>
                        <p data-i18n="bento.c3.desc" class="mt-3 text-sm leading-relaxed text-[#44546F]">
                            Hơn 85% khách bấm quảng cáo lướt bằng điện thoại. Chúng tôi căn từng cỡ chữ, ảnh và nút bấm trên màn hình dọc trước tiên.
                        </p>
                    </div>
                    <div class="mt-7 flex items-baseline gap-3 border-t border-[#0C66E4]/15 pt-5">
                        <span data-i18n="bento.c3.stat" class="font-editorial text-4xl font-semibold italic text-[#0C66E4]">85%+</span>
                        <span data-i18n="bento.c3.statLabel" class="text-xs font-semibold text-[#172B4D]">Khách chạy Ads xem qua điện thoại</span>
                    </div>
                </article>

                <!-- Card 4 (7 Cols): Attribution Chips -->
                <article class="scroll-card flex flex-col justify-between rounded-[28px] border border-[#DFE1E6] bg-white p-8 lg:col-span-7">
                    <div>
                        <span data-i18n="bento.c4.tag" class="inline-block rounded-full bg-[#E9F2FF] px-3 py-1 text-xs font-semibold text-[#0C66E4]">
                            Đo lường minh bạch
                        </span>
                        <h3 data-i18n="bento.c4.title" class="mt-4 text-2xl font-bold leading-snug tracking-[-0.02em] text-[#172B4D]">
                            Biết rõ khách hàng đến từ chiến dịch nào.
                        </h3>
                        <p data-i18n="bento.c4.desc" class="mt-3 text-sm leading-relaxed text-[#44546F] sm:text-base">
                            Tự động ghi nhận nguồn Facebook, Google hay TikTok và đổ gọn gàng về bảng tính của bạn. Quảng cáo nào ra đơn nhiều, bạn thấy ngay để tăng ngân sách.
                        </p>
                    </div>
                    <div class="mt-7 grid gap-3 sm:grid-cols-3">
                        <div data-i18n="bento.c4.src1" class="rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] px-3.5 py-2.5 text-center text-xs font-semibold text-[#172B4D]">
                            Facebook Ads · 18 khách
                        </div>
                        <div data-i18n="bento.c4.src2" class="rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] px-3.5 py-2.5 text-center text-xs font-semibold text-[#172B4D]">
                            Google Search · 11 khách
                        </div>
                        <div data-i18n="bento.c4.src3" class="rounded-xl border border-[#0C66E4]/25 bg-[#E9F2FF]/70 px-3.5 py-2.5 text-center text-xs font-semibold text-[#0C66E4]">
                            TikTok Ads · 14 khách
                        </div>
                    </div>
                </article>
            </div>
        </div>
    </section>

    <!-- Chapter 03: Curated Live Demos (#FFFFFF) -->
    <section id="chapter-3" class="border-t border-[#DFE1E6] bg-[#FFFFFF] py-24 md:py-32">
        <div class="mx-auto max-w-6xl px-6">
            <div class="mb-12 max-w-3xl">
                <span data-i18n="ch3.eyebrow" class="text-xs font-semibold uppercase tracking-widest text-[#0C66E4]">
                    03 · MẪU THỰC TẾ
                </span>
                <h2 data-i18n="ch3.title" class="mt-3 text-3xl font-bold tracking-[-0.03em] text-[#172B4D] sm:text-4xl">
                    Xem trước 3 mẫu Landing Page thực tế theo từng ngành.
                </h2>
                <p data-i18n="ch3.subtitle" class="mt-3 text-base leading-relaxed text-[#44546F]">
                    Bấm chuyển qua lại giữa các ngành hoặc đổi sang chế độ Điện thoại để tự kiểm chứng độ mượt.
                </p>
            </div>

            <!-- Interactive Live Demo Stage -->
            <div id="live-demo-stage" class="scroll-card">
                <div class="mb-4 flex flex-col items-stretch justify-between gap-3 rounded-2xl border border-[#DFE1E6] bg-white/85 p-2.5 backdrop-blur-xs lg:flex-row lg:items-center">
                    <div class="flex flex-wrap items-center gap-1.5" role="group" aria-label="Chọn mẫu ngành hàng">
                        <button type="button"
                                data-stage-demo
                                data-stage-url="${pageContext.request.contextPath}/demo/bat-dong-san"
                                data-i18n="stage.demo1"
                                aria-pressed="true"
                                class="rounded-xl bg-[#0C66E4] px-3.5 py-2 text-xs font-semibold text-white transition-colors duration-200">
                            Bất động sản (The Aurelia)
                        </button>
                        <button type="button"
                                data-stage-demo
                                data-stage-url="${pageContext.request.contextPath}/demo/tham-my"
                                data-i18n="stage.demo2"
                                aria-pressed="false"
                                class="rounded-xl px-3.5 py-2 text-xs font-medium text-[#44546F] transition-colors duration-200 hover:text-[#172B4D]">
                            Thẩm mỹ viện (Aura Clinic)
                        </button>
                        <button type="button"
                                data-stage-demo
                                data-stage-url="${pageContext.request.contextPath}/demo/su-kien"
                                data-i18n="stage.demo3"
                                aria-pressed="false"
                                class="rounded-xl px-3.5 py-2 text-xs font-medium text-[#44546F] transition-colors duration-200 hover:text-[#172B4D]">
                            Sự kiện (NextGen Summit)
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
                           href="${pageContext.request.contextPath}/demo/bat-dong-san"
                           target="_blank"
                           rel="noopener"
                           data-i18n="stage.fullscreen"
                           class="inline-flex items-center rounded-full border border-[#DFE1E6] bg-white px-4 py-1.5 text-xs font-semibold text-[#0C66E4] transition-colors duration-200 hover:border-[#0C66E4] hover:bg-[#E9F2FF]/60">
                            Mở toàn màn hình ↗
                        </a>
                    </div>
                </div>

                <div class="rounded-[24px] border border-[#DFE1E6] bg-[#F4F8FE]/85 p-4 backdrop-blur-xs md:p-8">
                    <div id="stage-frame"
                         data-scaled-host
                         data-base-width="1440"
                         data-base-height="900"
                         class="relative mx-auto aspect-[16/10] w-full max-w-5xl overflow-hidden rounded-[16px] border border-[#DFE1E6] bg-white shadow-sm transition-all duration-500 ease-out">

                        <div id="stage-skeleton"
                             class="absolute inset-0 z-20 flex flex-col items-center justify-center gap-3 bg-[#F4F8FE] transition-opacity duration-300">
                            <div class="h-8 w-8 animate-spin rounded-full border-2 border-[#0C66E4]/25 border-t-[#0C66E4]"></div>
                            <span data-i18n="stage.loading" class="text-xs font-medium text-[#44546F]">
                                Đang mở trang mẫu...
                            </span>
                        </div>

                        <iframe id="stage-iframe"
                                src="${pageContext.request.contextPath}/demo/bat-dong-san"
                                title="Khung xem trước trang Landing Page mẫu tương tác"
                                class="block border-0"
                                loading="eager"></iframe>
                    </div>
                </div>
            </div>

            <!-- 3 Static Demo Cards (SEO alt attributes + lazy loading, zero hover scale/tilt) -->
            <div class="mt-12 grid gap-6 md:grid-cols-3">
                <article class="scroll-card flex flex-col justify-between rounded-[20px] border border-[#DFE1E6] bg-white/85 p-5 backdrop-blur-[2px] transition-colors duration-200 hover:border-[#0C66E4]">
                    <div>
                        <div class="aspect-[16/10] w-full overflow-hidden rounded-xl border border-[#DFE1E6]">
                            <img src="https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?auto=format&fit=crop&w=1200&q=85"
                                 alt="Mẫu thiết kế Landing Page bất động sản hạng sang The Aurelia Residences"
                                 loading="lazy"
                                 class="h-full w-full object-cover">
                        </div>
                        <span data-i18n="work.item1.tag" class="mt-4 inline-block rounded-full bg-[#E9F2FF] px-3 py-1 text-xs font-semibold text-[#0C66E4]">
                            Bất động sản hạng sang
                        </span>
                        <h3 data-i18n="work.item1.title" class="mt-2.5 text-base font-bold text-[#172B4D]">
                            THE AURELIA RESIDENCES
                        </h3>
                    </div>
                    <a href="${pageContext.request.contextPath}/demo/bat-dong-san" target="_blank" rel="noopener"
                       data-i18n="work.previewCta"
                       class="mt-4 inline-flex items-center text-sm font-semibold text-[#0C66E4] transition-colors duration-200 hover:text-[#0055CC]">
                        Xem trang này ↗
                    </a>
                </article>

                <article class="scroll-card flex flex-col justify-between rounded-[20px] border border-[#DFE1E6] bg-white/85 p-5 backdrop-blur-[2px] transition-colors duration-200 hover:border-[#0C66E4]">
                    <div>
                        <div class="aspect-[16/10] w-full overflow-hidden rounded-xl border border-[#DFE1E6]">
                            <img src="https://images.unsplash.com/photo-1629909613654-28e377c37b09?auto=format&fit=crop&w=1200&q=85"
                                 alt="Mẫu thiết kế Landing Page thẩm mỹ viện và nha khoa Aura Clinic"
                                 loading="lazy"
                                 class="h-full w-full object-cover">
                        </div>
                        <span data-i18n="work.item2.tag" class="mt-4 inline-block rounded-full bg-[#E9F2FF] px-3 py-1 text-xs font-semibold text-[#0C66E4]">
                            Thẩm mỹ viện &amp; Nha khoa
                        </span>
                        <h3 data-i18n="work.item2.title" class="mt-2.5 text-base font-bold text-[#172B4D]">
                            AURA CLINIC
                        </h3>
                    </div>
                    <a href="${pageContext.request.contextPath}/demo/tham-my" target="_blank" rel="noopener"
                       data-i18n="work.previewCta"
                       class="mt-4 inline-flex items-center text-sm font-semibold text-[#0C66E4] transition-colors duration-200 hover:text-[#0055CC]">
                        Xem trang này ↗
                    </a>
                </article>

                <article class="scroll-card flex flex-col justify-between rounded-[20px] border border-[#DFE1E6] bg-white/85 p-5 backdrop-blur-[2px] transition-colors duration-200 hover:border-[#0C66E4]">
                    <div>
                        <div class="aspect-[16/10] w-full overflow-hidden rounded-xl border border-[#DFE1E6]">
                            <img src="https://images.unsplash.com/photo-1540575467063-178a50c2df87?auto=format&fit=crop&w=1200&q=85"
                                 alt="Mẫu thiết kế Landing Page hội nghị và sự kiện NextGen Summit 2026"
                                 loading="lazy"
                                 class="h-full w-full object-cover">
                        </div>
                        <span data-i18n="work.item3.tag" class="mt-4 inline-block rounded-full bg-[#E9F2FF] px-3 py-1 text-xs font-semibold text-[#0C66E4]">
                            Hội nghị &amp; Sự kiện lớn
                        </span>
                        <h3 data-i18n="work.item3.title" class="mt-2.5 text-base font-bold text-[#172B4D]">
                            NEXTGEN SUMMIT 2026
                        </h3>
                    </div>
                    <a href="${pageContext.request.contextPath}/demo/su-kien" target="_blank" rel="noopener"
                       data-i18n="work.previewCta"
                       class="mt-4 inline-flex items-center text-sm font-semibold text-[#0C66E4] transition-colors duration-200 hover:text-[#0055CC]">
                        Xem trang này ↗
                    </a>
                </article>
            </div>
        </div>
    </section>

    <!-- Chapter 04: Process + Turnkey Pricing (#F7F8F9) -->
    <section id="chapter-4" class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-24 md:py-32">
        <div class="mx-auto max-w-6xl px-6">
            <!-- 4-Step Process -->
            <div>
                <div class="mb-12 max-w-2xl">
                    <span data-i18n="ch4.eyebrow" class="text-xs font-semibold uppercase tracking-widest text-[#0C66E4]">
                        04 · QUY TRÌNH LÀM VIỆC
                    </span>
                    <h2 data-i18n="ch4.title" class="mt-3 text-3xl font-bold tracking-[-0.03em] text-[#172B4D] sm:text-4xl">
                        Từ lúc trao đổi tới lúc chạy quảng cáo chỉ qua 4 bước gọn.
                    </h2>
                </div>

                <div class="grid gap-6 md:grid-cols-2 lg:grid-cols-4">
                    <article class="scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-6">
                        <span class="font-editorial text-3xl font-medium italic text-[#0C66E4]">01</span>
                        <h3 data-i18n="process.s1.title" class="mt-4 text-base font-bold text-[#172B4D]">01. Hiểu rõ sản phẩm &amp; tệp khách</h3>
                        <p data-i18n="process.s1.desc" class="mt-2 text-sm leading-relaxed text-[#44546F]">
                            Cùng bạn chắt lọc điểm đắt giá nhất và những băn khoăn khách hay hỏi trước khi mua.
                        </p>
                    </article>

                    <article class="scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-6">
                        <span class="font-editorial text-3xl font-medium italic text-[#0C66E4]">02</span>
                        <h3 data-i18n="process.s2.title" class="mt-4 text-base font-bold text-[#172B4D]">02. Dựng bố cục &amp; lời chào hàng</h3>
                        <p data-i18n="process.s2.desc" class="mt-2 text-sm leading-relaxed text-[#44546F]">
                            Viết câu chữ tự nhiên, chia nhịp gọn gàng để khách lướt trên điện thoại không thấy ngán.
                        </p>
                    </article>

                    <article class="scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-6">
                        <span class="font-editorial text-3xl font-medium italic text-[#0C66E4]">03</span>
                        <h3 data-i18n="process.s3.title" class="mt-4 text-base font-bold text-[#172B4D]">03. Hoàn thiện hiệu ứng &amp; nối Zalo</h3>
                        <p data-i18n="process.s3.desc" class="mt-2 text-sm leading-relaxed text-[#44546F]">
                            Thêm chuyển động vừa mắt để dẫn hướng người đọc và gắn sẵn hệ thống báo khách về Zalo.
                        </p>
                    </article>

                    <article class="scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-6">
                        <span class="font-editorial text-3xl font-medium italic text-[#0C66E4]">04</span>
                        <h3 data-i18n="process.s4.title" class="mt-4 text-base font-bold text-[#172B4D]">04. Kiểm tra thực tế &amp; lên Ads</h3>
                        <p data-i18n="process.s4.desc" class="mt-2 text-sm leading-relaxed text-[#44546F]">
                            Kiểm tra tốc độ tải trên 4G, gắn mã theo dõi quảng cáo và hướng dẫn bạn vận hành từ A–Z.
                        </p>
                    </article>
                </div>
            </div>

            <!-- Turnkey Design Pricing (3 Packages) -->
            <div id="pricing" class="pt-28">
                <div class="mx-auto mb-14 max-w-2xl text-center">
                    <span data-i18n="pricing.eyebrow" class="text-xs font-semibold uppercase tracking-widest text-[#0C66E4]">
                        BẢNG GIÁ THIẾT KẾ LANDING PAGE
                    </span>
                    <h2 data-i18n="pricing.title" class="mt-3 text-3xl font-bold tracking-[-0.03em] text-[#172B4D] sm:text-4xl">
                        Chi phí minh bạch một lần, dùng lâu dài cho nhiều chiến dịch.
                    </h2>
                    <p data-i18n="pricing.subtitle" class="mt-3 text-base text-[#44546F]">
                        Chọn gói phù hợp — thông tin sẽ tự động điền xuống mục đăng ký bên dưới.
                    </p>
                </div>

                <div class="grid gap-6 lg:grid-cols-3">
                    <article class="scroll-card flex flex-col justify-between rounded-[24px] border border-[#DFE1E6] bg-white p-8">
                        <div>
                            <div class="flex items-center justify-between">
                                <h3 data-i18n="pricing.p1.name" class="text-lg font-bold text-[#172B4D]">Studio Start</h3>
                                <span data-i18n="pricing.p1.time" class="rounded-full border border-[#DFE1E6] bg-[#F7F8F9] px-3 py-1 text-xs font-medium text-[#44546F]">
                                    Xong trong 3 ngày
                                </span>
                            </div>
                            <div data-i18n="pricing.p1.price" class="mt-6 text-3xl font-extrabold tracking-[-0.03em] text-[#172B4D]">
                                3.900.000đ
                            </div>
                            <p data-i18n="pricing.p1.desc" class="mt-2 text-sm text-[#44546F]">
                                Hợp với sản phẩm mới ra mắt hoặc chiến dịch cần lên trang nhanh để thử thị trường.
                            </p>
                            <ul class="mt-6 space-y-3 text-sm text-[#172B4D]">
                                <li data-i18n="pricing.p1.f1">&check; Giao diện gọn sạch, hiển thị mượt trên mọi điện thoại</li>
                                <li data-i18n="pricing.p1.f2">&check; Form đăng ký kèm bộ lọc tin nhắn rác tự động</li>
                                <li data-i18n="pricing.p1.f3">&check; Tự ghi nhận khách đến từ nguồn quảng cáo nào</li>
                                <li data-i18n="pricing.p1.f4">&check; Lưu danh sách khách an toàn &amp; đổ về bảng tính</li>
                            </ul>
                        </div>
                        <button type="button"
                                data-select-plan="Studio Start (3.900.000đ)"
                                data-i18n="pricing.p1.btn"
                                class="mt-8 w-full rounded-full border border-[#DFE1E6] bg-white px-5 py-3 text-sm font-semibold text-[#172B4D] transition-colors duration-200 hover:border-[#0C66E4] hover:text-[#0C66E4]">
                            Chọn Studio Start
                        </button>
                    </article>

                    <!-- Recommended Package inside Dashed Frame -->
                    <article class="scroll-card canvas-dashed-frame relative flex flex-col justify-between rounded-[22px] bg-white p-8 shadow-[0_12px_32px_rgba(12,102,228,0.08)]">
                        <span data-i18n="canvas.recommendedPill"
                              class="absolute -top-3.5 left-6 rounded-full bg-[#0C66E4] px-3 py-1 text-[11px] font-semibold tracking-wide text-white shadow-xs">
                            ✦ Gói Được Chọn Nhiều Nhất
                        </span>
                        <div>
                            <div class="flex items-center justify-between gap-2">
                                <h3 data-i18n="pricing.p2.name" class="text-lg font-bold text-[#172B4D]">Studio Growth</h3>
                                <span data-i18n="pricing.p2.badge" class="rounded-full bg-[#E9F2FF] px-3 py-1 text-xs font-semibold text-[#0C66E4]">
                                    Phổ biến nhất
                                </span>
                            </div>
                            <div class="mt-6 flex items-baseline gap-2">
                                <span data-i18n="pricing.p2.price" class="text-3xl font-extrabold tracking-[-0.03em] text-[#0C66E4]">6.900.000đ</span>
                                <span data-i18n="pricing.p2.time" class="text-xs font-medium text-[#44546F]">Xong trong 5 ngày</span>
                            </div>
                            <p data-i18n="pricing.p2.desc" class="mt-2 text-sm text-[#44546F]">
                                Dành cho doanh nghiệp chạy quảng cáo thường xuyên, cần tối ưu tỷ lệ để lại số.
                            </p>
                            <ul class="mt-6 space-y-3 text-sm text-[#172B4D]">
                                <li data-i18n="pricing.p2.f1">&check; Kịch bản &amp; chuyển động thiết kế riêng theo ngành hàng</li>
                                <li data-i18n="pricing.p2.f2">&check; Báo khách đăng ký mới về Zalo ngay trong 1 giây</li>
                                <li data-i18n="pricing.p2.f3">&check; Tự đồng bộ khách mới về Google Sheets / CRM</li>
                                <li data-i18n="pricing.p2.f4">&check; Mở trang tức thì trên 4G &amp; tối ưu tìm kiếm Google</li>
                            </ul>
                        </div>
                        <button type="button"
                                data-select-plan="Studio Growth (6.900.000đ)"
                                data-i18n="pricing.p2.btn"
                                class="mt-8 w-full rounded-full bg-[#0C66E4] px-5 py-3 text-sm font-semibold text-white transition-colors duration-200 hover:bg-[#0055CC]">
                            Chọn Studio Growth
                        </button>
                    </article>

                    <article class="scroll-card flex flex-col justify-between rounded-[24px] border border-[#DFE1E6] bg-white p-8">
                        <div>
                            <div class="flex items-center justify-between">
                                <h3 data-i18n="pricing.p3.name" class="text-lg font-bold text-[#172B4D]">Studio Signature</h3>
                                <span data-i18n="pricing.p3.time" class="rounded-full border border-[#DFE1E6] bg-[#F7F8F9] px-3 py-1 text-xs font-medium text-[#44546F]">
                                    Xong trong 7 ngày
                                </span>
                            </div>
                            <div data-i18n="pricing.p3.price" class="mt-6 text-3xl font-extrabold tracking-[-0.03em] text-[#172B4D]">
                                11.900.000đ
                            </div>
                            <p data-i18n="pricing.p3.desc" class="mt-2 text-sm text-[#44546F]">
                                Thiết kế độc bản cho dự án bất động sản, thẩm mỹ viện, nha khoa hoặc sự kiện lớn.
                            </p>
                            <ul class="mt-6 space-y-3 text-sm text-[#172B4D]">
                                <li data-i18n="pricing.p3.f1">&check; Giao diện độc bản &amp; hỗ trợ song ngữ Anh – Việt</li>
                                <li data-i18n="pricing.p3.f2">&check; Quản lý tập trung nhiều Landing Page theo từng sản phẩm</li>
                                <li data-i18n="pricing.p3.f3">&check; Báo khách tức thì qua Zalo &amp; phần mềm bán hàng</li>
                                <li data-i18n="pricing.p3.f4">&check; Cài đặt hoàn chỉnh &amp; bảo hành kỹ thuật 12 tháng</li>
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

    <!-- Post-Launch Care & Maintenance Plans (#FFFFFF + .bg-stitch-dots) -->
    <section id="care-plans" class="relative overflow-hidden border-t border-[#DFE1E6] bg-[#FFFFFF] py-24 md:py-28">
        <div class="bg-stitch-dots pointer-events-none absolute inset-0" aria-hidden="true"></div>

        <div class="relative mx-auto max-w-6xl px-6">
            <div class="mx-auto mb-10 max-w-2xl text-center">
                <span data-i18n="care.eyebrow" class="text-xs font-semibold uppercase tracking-widest text-[#0C66E4]">
                    CHĂM SÓC &amp; VẬN HÀNH SAU BÀN GIAO
                </span>
                <h2 data-i18n="care.title" class="mt-3 text-3xl font-bold tracking-[-0.03em] text-[#172B4D] sm:text-4xl">
                    Hoặc để chúng tôi lo phần kỹ thuật &amp; cập nhật giúp bạn.
                </h2>
                <p data-i18n="care.freeNote"
                   class="mt-4 inline-flex items-center rounded-full bg-[#E9F2FF] px-4 py-1.5 text-xs font-semibold text-[#0C66E4]">
                    Tặng miễn phí 3 tháng đầu cho mọi dự án thiết kế mới
                </p>
            </div>

            <div class="mb-12 flex justify-center">
                <div id="care-billing-toggle"
                     class="inline-flex items-center rounded-full border border-[#DFE1E6] bg-white p-1 shadow-xs"
                     role="group"
                     aria-label="Chu kỳ thanh toán">
                    <button type="button"
                            data-care-cycle="monthly"
                            data-i18n="care.monthly"
                            aria-pressed="true"
                            class="rounded-full bg-[#F7F8F9] px-5 py-2 text-xs font-semibold text-[#0C66E4] transition-colors duration-200">
                        Theo Tháng
                    </button>
                    <button type="button"
                            data-care-cycle="yearly"
                            aria-pressed="false"
                            class="inline-flex items-center gap-2 rounded-full px-5 py-2 text-xs font-medium text-[#44546F] transition-colors duration-200">
                        <span data-i18n="care.yearly">Theo Năm</span>
                        <span data-i18n="care.saveBadge" class="rounded-full bg-[#E9F2FF] px-2 py-0.5 text-[10px] font-bold text-[#0C66E4]">
                            Tiết kiệm 20%
                        </span>
                    </button>
                </div>
            </div>

            <div class="grid gap-6 lg:grid-cols-3">
                <article class="scroll-card flex flex-col justify-between rounded-[24px] border border-[#DFE1E6] bg-white/90 p-8 backdrop-blur-xs">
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
                        <ul class="mt-6 space-y-3 text-sm text-[#172B4D]">
                            <li data-i18n="care.c1.f1">&check; Duy trì máy chủ ổn định &amp; bảo mật 24/7</li>
                            <li data-i18n="care.c1.f2">&check; Sao lưu dữ liệu khách hàng định kỳ hàng tuần</li>
                            <li data-i18n="care.c1.f3">&check; Theo dõi đường truyền báo khách Zalo liên tục</li>
                            <li data-i18n="care.c1.f4">&check; Hỗ trợ thay đổi chữ, ảnh, bảng giá 2 lần/tháng</li>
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

                <article class="scroll-card canvas-dashed-frame relative flex flex-col justify-between rounded-[22px] bg-white/95 p-8 shadow-[0_12px_32px_rgba(12,102,228,0.08)] backdrop-blur-xs">
                    <span data-i18n="canvas.recommendedPill"
                          class="absolute -top-3.5 left-6 rounded-full bg-[#0C66E4] px-3 py-1 text-[11px] font-semibold tracking-wide text-white shadow-xs">
                        ✦ Gói Được Chọn Nhiều Nhất
                    </span>
                    <div>
                        <div class="flex items-center justify-between gap-2">
                            <h3 data-i18n="care.c2.name" class="text-lg font-bold text-[#172B4D]">Gói Đồng Hành</h3>
                            <span data-i18n="care.c2.badge" class="rounded-full bg-[#E9F2FF] px-3 py-1 text-xs font-semibold text-[#0C66E4]">
                                Khuyên dùng
                            </span>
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
                        <ul class="mt-6 space-y-3 text-sm text-[#172B4D]">
                            <li data-i18n="care.c2.f1">&check; Có đủ mọi quyền lợi của Gói An Tâm</li>
                            <li data-i18n="care.c2.f2">&check; Đổi banner, chương trình khuyến mãi không giới hạn (xong trong 4 giờ)</li>
                            <li data-i18n="care.c2.f3">&check; Tặng 1 trang nhân bản theo chiến dịch mới mỗi tháng</li>
                            <li data-i18n="care.c2.f4">&check; Tổng hợp nguồn khách hàng hiệu quả cuối mỗi tháng</li>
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

                <article class="scroll-card flex flex-col justify-between rounded-[24px] border border-[#DFE1E6] bg-white/90 p-8 backdrop-blur-xs">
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
                        <ul class="mt-6 space-y-3 text-sm text-[#172B4D]">
                            <li data-i18n="care.c3.f1">&check; Phù hợp bên chạy ngân sách quảng cáo lớn quanh năm</li>
                            <li data-i18n="care.c3.f2">&check; Làm mới giao diện theo từng mùa (Tết, Flash Sale, Ra mắt)</li>
                            <li data-i18n="care.c3.f3">&check; Thử nghiệm tối ưu tiêu đề &amp; nút bấm để tăng tỷ lệ gửi số</li>
                            <li data-i18n="care.c3.f4">&check; Hỗ trợ ưu tiên trực tiếp 24/7 qua Zalo &amp; Điện thoại</li>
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

    <!-- Frequently Asked Questions — SEO FAQPage Accordion (#F7F8F9) -->
    <section id="faq" class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-24 md:py-28">
        <div class="mx-auto max-w-3xl px-6">
            <div class="mb-12 text-center">
                <span data-i18n="faq.eyebrow" class="text-xs font-semibold uppercase tracking-widest text-[#0C66E4]">
                    GIẢI ĐÁP NHANH
                </span>
                <h2 data-i18n="faq.title" class="mt-3 text-3xl font-bold tracking-[-0.03em] text-[#172B4D] sm:text-4xl">
                    Những câu hỏi khách hàng hay hỏi nhất trước khi bắt đầu.
                </h2>
            </div>

            <div class="space-y-3.5">
                <article data-faq-item class="rounded-2xl border border-[#0C66E4]/50 bg-[#F4F8FE]/45 transition-colors duration-200">
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="true"
                                class="flex w-full items-center justify-between gap-4 px-6 py-5 text-left text-base font-bold text-[#172B4D]">
                            <span data-i18n="faq.q1">Thiết kế Landing Page mất bao lâu thì xong?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#0C66E4] rotate-45 transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="px-6 pb-5 text-sm leading-relaxed text-[#44546F]">
                        <p data-i18n="faq.a1">Tùy gói bạn chọn, thời gian hoàn thiện thường từ 3 đến 7 ngày làm việc kể từ lúc hai bên thống nhất nội dung và hình ảnh sản phẩm. Các chiến dịch cần chạy gấp có thể trao đổi để ưu tiên tiến độ.</p>
                    </div>
                </article>

                <article data-faq-item class="rounded-2xl border border-[#DFE1E6] bg-white transition-colors duration-200">
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 px-6 py-5 text-left text-base font-bold text-[#172B4D]">
                            <span data-i18n="faq.q2">Tôi không rành kỹ thuật, sau này muốn sửa chữ hay đổi khuyến mãi có dễ không?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden px-6 pb-5 text-sm leading-relaxed text-[#44546F]">
                        <p data-i18n="faq.a2">Hoàn toàn dễ. Bạn được bàn giao hướng dẫn cụ thể để tự thay nội dung cơ bản, hoặc chỉ cần nhắn qua Zalo trong thời gian bảo hành / gói chăm sóc là đội ngũ của chúng tôi cập nhật giúp bạn ngay.</p>
                    </div>
                </article>

                <article data-faq-item class="rounded-2xl border border-[#DFE1E6] bg-white transition-colors duration-200">
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 px-6 py-5 text-left text-base font-bold text-[#172B4D]">
                            <span data-i18n="faq.q3">Tính năng báo khách về Zalo hoạt động như thế nào?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden px-6 pb-5 text-sm leading-relaxed text-[#44546F]">
                        <p data-i18n="faq.a3">Ngay khoảnh khắc khách bấm gửi form trên Landing Page, thông tin gồm tên, số điện thoại, ghi chú và tên chiến dịch quảng cáo sẽ tự động gửi về tin nhắn Zalo của bạn và đồng thời lưu vào bảng tính quản lý.</p>
                    </div>
                </article>

                <article data-faq-item class="rounded-2xl border border-[#DFE1E6] bg-white transition-colors duration-200">
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 px-6 py-5 text-left text-base font-bold text-[#172B4D]">
                            <span data-i18n="faq.q4">Tôi đã có website công ty rồi thì có cần làm thêm Landing Page không?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden px-6 pb-5 text-sm leading-relaxed text-[#44546F]">
                        <p data-i18n="faq.a4">Rất nên có nếu bạn đang chạy quảng cáo. Website công ty thường chứa nhiều mục giới thiệu nên dễ làm khách sao nhãng. Landing Page sinh ra chỉ để phục vụ đúng 1 sản phẩm hoặc 1 ưu đãi cụ thể nên tỷ lệ giữ chân và để lại số cao hơn hẳn.</p>
                    </div>
                </article>

                <article data-faq-item class="rounded-2xl border border-[#DFE1E6] bg-white transition-colors duration-200">
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 px-6 py-5 text-left text-base font-bold text-[#172B4D]">
                            <span data-i18n="faq.q5">Chi phí thiết kế đã bao gồm gắn mã đo quảng cáo chưa?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden px-6 pb-5 text-sm leading-relaxed text-[#44546F]">
                        <p data-i18n="faq.a5">Đã bao gồm. Trước khi bàn giao, chúng tôi hỗ trợ gắn sẵn các mã theo dõi chuyển đổi cho Facebook, Google hoặc TikTok để bạn đo được chính xác chi phí trên từng khách hàng thu về.</p>
                    </div>
                </article>
            </div>
        </div>
    </section>

    <!-- Project Kickoff Form (#FFFFFF) -->
    <section id="register-form" class="border-t border-[#DFE1E6] bg-[#FFFFFF] py-24 md:py-32">
        <div class="mx-auto max-w-6xl px-6">
            <div class="mx-auto max-w-2xl rounded-[24px] border border-[#DFE1E6] bg-[#F7F8F9]/60 p-8 shadow-xs sm:p-10">
                <div class="mb-8">
                    <span data-i18n="form.eyebrow" class="text-xs font-semibold uppercase tracking-widest text-[#0C66E4]">
                        NHẬN TƯ VẤN &amp; BÁO GIÁ
                    </span>
                    <h2 data-i18n="form.title" class="mt-2 text-2xl font-bold tracking-[-0.03em] text-[#172B4D] sm:text-3xl">
                        Cần làm Landing Page mới hoặc nâng cấp trang cũ?
                    </h2>
                    <p data-i18n="form.subtitle" class="mt-2 text-sm text-[#44546F]">
                        Để lại số điện thoại, mình sẽ nhắn hoặc gọi trao đổi trực tiếp phương án phù hợp nhất với ngành hàng của bạn.
                    </p>
                </div>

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
                               class="w-full rounded-xl border border-[#DFE1E6] bg-white px-4 py-3 text-sm text-[#172B4D] placeholder-[#44546F]/60 outline-none transition-colors duration-200 focus:border-[#0C66E4] focus:ring-4 focus:ring-[#0C66E4]/15">
                    </div>

                    <div>
                        <label for="phone" class="mb-2 block text-sm font-semibold text-[#172B4D]">
                            <span data-i18n="form.phoneLabel">Số điện thoại</span> <span class="text-rose-500">*</span>
                        </label>
                        <input type="tel" id="phone" name="phone" required
                               data-i18n-placeholder="form.phonePlaceholder"
                               placeholder="Ví dụ: 0912345678"
                               class="w-full rounded-xl border border-[#DFE1E6] bg-white px-4 py-3 text-sm text-[#172B4D] placeholder-[#44546F]/60 outline-none transition-colors duration-200 focus:border-[#0C66E4] focus:ring-4 focus:ring-[#0C66E4]/15">
                    </div>

                    <div>
                        <label for="note" class="mb-2 block text-sm font-semibold text-[#172B4D]">
                            <span data-i18n="form.noteLabel">Gói quan tâm / Nhu cầu của bạn</span>
                        </label>
                        <textarea id="note" name="note" rows="3"
                                  data-i18n-placeholder="form.notePlaceholder"
                                  placeholder="Ví dụ: Mình muốn làm Landing Page chạy Ads cho nha khoa..."
                                  class="w-full rounded-xl border border-[#DFE1E6] bg-white px-4 py-3 text-sm text-[#172B4D] placeholder-[#44546F]/60 outline-none transition-colors duration-200 focus:border-[#0C66E4] focus:ring-4 focus:ring-[#0C66E4]/15"></textarea>
                    </div>

                    <button type="submit" id="submit-btn"
                            class="flex w-full items-center justify-center rounded-full bg-[#0C66E4] px-6 py-3.5 text-sm font-semibold text-white transition-colors duration-200 hover:bg-[#0055CC] disabled:cursor-not-allowed disabled:opacity-60">
                        <span id="submit-btn-text" data-i18n="form.submit">Gửi yêu cầu tư vấn</span>
                    </button>

                    <div id="form-feedback" class="hidden rounded-xl border px-4 py-3 text-sm" role="status" aria-live="polite"></div>
                </form>
            </div>
        </div>
    </section>
</main>

<!-- SEO Minimalist Footer (#F7F8F9) -->
<footer class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-10">
    <div class="mx-auto flex max-w-6xl flex-col items-center justify-between gap-4 px-6 sm:flex-row">
        <a href="${pageContext.request.contextPath}/" class="inline-flex items-baseline text-[18px] tracking-[-0.035em] select-none group">
            <span class="font-bold text-[#0C66E4] transition-colors duration-200 group-hover:text-[#0055CC]">landing</span>
            <span class="font-normal text-[#172B4D]">studio.</span>
        </a>
        <div data-i18n="footer.contact" class="text-xs text-[#44546F]">
            Liên hệ trực tiếp: contact@landingstudio.vn &bull; Zalo/Hotline: 0968 293 081
        </div>
        <div data-i18n="footer.copy" class="text-xs text-[#44546F]">
            &copy; 2026 landingstudio. All rights reserved.
        </div>
    </div>
</footer>

<script src="${pageContext.request.contextPath}/assets/js/i18n.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/motion-core.js"></script>
</body>
</html>
