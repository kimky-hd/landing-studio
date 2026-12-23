<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.google.gson.Gson" %>
<%@ page import="com.studio.gateway.service.PricingPackageService" %>
<%@ page import="java.util.Collections" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%
    PricingPackageService pkgService = new PricingPackageService();
    Map<String, List<Map<String, Object>>> groupedPackages = pkgService.listActivePackagesGroupedSafe();
    List<Map<String, Object>> designPackages = groupedPackages.get("design");
    if (designPackages == null) {
        designPackages = Collections.emptyList();
    }
    List<Map<String, Object>> carePackages = groupedPackages.get("care");
    if (carePackages == null) {
        carePackages = Collections.emptyList();
    }
    String packagesJson = new Gson().toJson(groupedPackages);
%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, viewport-fit=cover">
    <title>landingstudio. - Thiết Kế Landing Page Làm Riêng, Lọc Số Ảo &amp; Báo Zalo Telegram</title>
    <meta name="description" content="Hiểu rõ Landing Page là gì, 3 loại trang phổ biến và dịch vụ thiết kế Landing Page làm riêng theo từng ngành. Tích hợp sẵn lọc số ảo và báo khách mới ngay về Zalo, Telegram.">
    <meta name="keywords" content="landing page là gì, 3 loại landing page, thiết kế landing page làm riêng, landing page chạy quảng cáo, lọc số điện thoại ảo, báo lead zalo telegram">
    <meta name="robots" content="index, follow">
    <link rel="canonical" href="${pageContext.request.scheme}://${pageContext.request.serverName}${pageContext.request.contextPath}/">

    <!-- Open Graph -->
    <meta property="og:type" content="website">
    <meta property="og:locale" content="vi_VN">
    <meta property="og:title" content="landingstudio. - Thiết Kế Landing Page Làm Riêng, Lọc Số Ảo &amp; Báo Zalo Telegram">
    <meta property="og:description" content="Hiểu rõ Landing Page là gì, 3 loại trang phổ biến và dịch vụ thiết kế Landing Page làm riêng theo từng ngành. Tích hợp sẵn lọc số ảo và báo khách mới ngay về Zalo, Telegram.">
    <meta property="og:url" content="${pageContext.request.scheme}://${pageContext.request.serverName}${pageContext.request.contextPath}/">

    <!-- Twitter Card -->
    <meta name="twitter:card" content="summary_large_image">
    <meta name="twitter:title" content="landingstudio. - Thiết Kế Landing Page Làm Riêng &amp; Báo Khách Zalo Telegram">
    <meta name="twitter:description" content="Giao diện làm riêng theo từng ngành, lọc sẵn số ảo và tự động báo khách về Zalo, Telegram.">

    <link rel="icon" type="image/svg+xml" href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 64 64'%3E%3Crect width='64' height='64' rx='16' fill='%23FFFFFF' stroke='%23DFE1E6' stroke-width='2'/%3E%3Ctext x='50%25' y='54%25' dominant-baseline='middle' text-anchor='middle' font-family='Plus Jakarta Sans,Inter,sans-serif' font-size='28' letter-spacing='-1'%3E%3Ctspan font-weight='700' fill='%230C66E4'%3El%3C/tspan%3E%3Ctspan font-weight='400' fill='%23172B4D'%3Es.%3C/tspan%3E%3C/text%3E%3C/svg%3E">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=JetBrains+Mono:wght@400;500&family=Newsreader:ital,opsz,wght@1,6..72,400;1,6..72,500;1,6..72,600&family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/landing.css?v=20261223">
    <script src="${pageContext.request.contextPath}/assets/js/ls-tracker.js?v=20261207" data-api-key="sk_live_3bbf22e8c9cee5645bc466c5" defer></script>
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
                        editorial: ["'Newsreader'", "serif"],
                        mono: ["'JetBrains Mono'", "monospace"]
                    }
                }
            }
        };
    </script>

    <!-- Structured Data: ProfessionalService + FAQPage -->
    <script type="application/ld+json">
    {
      "@context": "https://schema.org",
      "@graph": [
        {
          "@type": "ProfessionalService",
          "name": "landingstudio.",
          "description": "Dịch vụ thiết kế Landing Page làm riêng theo từng ngành, không dùng mẫu kéo thả rập khuôn. Tích hợp lọc số điện thoại ảo, ghi nguồn quảng cáo và báo khách mới ngay về Zalo, Telegram.",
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
                  "name": "Studio Signature - Thiết kế Landing Page làm riêng"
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
            },
            {
              "@type": "Question",
              "name": "Landing Page thường dùng đường dẫn (tên miền) như thế nào?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Bạn có thể gắn trực tiếp lên tên miền chính (vd: thuonghieu.vn), tên miền phụ cho từng chiến dịch (vd: uudai.thuonghieu.vn), hoặc thư mục con trên website sẵn có (vd: thuonghieu.vn/uu-dai). Đội kỹ thuật sẽ cấu hình sẵn cho bạn."
              }
            }
          ]
        }
      ]
    }
    </script>
</head>
<body class="overflow-x-clip bg-[#FFFFFF] font-sans text-[#172B4D] antialiased selection:bg-[#E9F2FF] selection:text-[#0C66E4]">

<!-- Minimalist Navbar -->
<header class="sticky top-0 z-50 border-b border-[#DFE1E6] bg-white/92 backdrop-blur-xl">
    <div class="mx-auto flex max-w-6xl items-center justify-between gap-3 px-4 py-3 sm:px-6 sm:py-3.5">
        <a href="${pageContext.request.contextPath}/" class="inline-flex shrink-0 items-baseline text-[19px] sm:text-[20px] tracking-[-0.035em] select-none group">
            <span class="font-bold text-[#0C66E4] transition-colors duration-200 group-hover:text-[#0055CC]">landing</span>
            <span class="font-normal text-[#172B4D]">studio.</span>
        </a>

        <nav class="hidden items-center gap-5 lg:gap-7 text-sm font-medium text-[#44546F] md:flex" aria-label="Điều hướng chính">
            <button type="button" onclick="lenis.scrollTo('#what-is-lp')" data-i18n="nav.whatIsLp" class="whitespace-nowrap transition-colors duration-200 hover:text-[#0C66E4]">
                Landing Page là gì?
            </button>
            <button type="button" onclick="lenis.scrollTo('#lp-types')" data-i18n="nav.lpTypes" class="whitespace-nowrap transition-colors duration-200 hover:text-[#0C66E4]">
                3 loại trang
            </button>
            <button type="button" onclick="lenis.scrollTo('#chapter-2')" data-i18n="nav.story" class="whitespace-nowrap transition-colors duration-200 hover:text-[#0C66E4]">
                Khác biệt
            </button>
            <button type="button" onclick="lenis.scrollTo('#pricing')" data-i18n="nav.pricing" class="whitespace-nowrap transition-colors duration-200 hover:text-[#0C66E4]">
                Bảng giá
            </button>
            <button type="button" onclick="lenis.scrollTo('#faq')" data-i18n="nav.faq" class="whitespace-nowrap transition-colors duration-200 hover:text-[#0C66E4]">
                Hỏi đáp
            </button>
        </nav>

        <div class="flex items-center gap-2 sm:gap-3">
            <div class="inline-flex items-center rounded-full border border-[#DFE1E6] bg-[#F7F8F9] p-0.5 sm:p-1" role="group" aria-label="Chuyển đổi ngôn ngữ">
                <button type="button" data-lang-btn="vi"
                        class="rounded-full bg-white px-2 sm:px-2.5 py-1 text-[11px] sm:text-xs font-semibold text-[#0C66E4] shadow-xs transition-colors duration-200">
                    VI
                </button>
                <button type="button" data-lang-btn="en"
                        class="rounded-full px-2 sm:px-2.5 py-1 text-[11px] sm:text-xs font-medium text-[#44546F] transition-colors duration-200">
                    EN
                </button>
            </div>

            <button type="button"
                    onclick="lenis.scrollTo('#register-form')"
                    data-i18n="nav.cta"
                    class="rounded-full bg-[#0C66E4] px-3.5 py-1.5 text-xs font-medium text-white transition-colors duration-200 hover:bg-[#0055CC] sm:px-5 sm:py-2 sm:text-sm">
                Liên hệ
            </button>

            <button type="button"
                    id="mobile-nav-btn"
                    aria-expanded="false"
                    aria-controls="mobile-nav-drawer"
                    aria-label="Mở menu điều hướng"
                    class="inline-flex h-9 w-9 items-center justify-center rounded-lg border border-[#DFE1E6] bg-[#F7F8F9] text-[#172B4D] transition-colors duration-200 hover:border-[#0C66E4] md:hidden">
                <svg id="mobile-nav-icon-open" class="h-4 w-4" viewBox="0 0 20 20" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
                    <path d="M3 5.5h14M3 10h14M3 14.5h14" stroke-linecap="round"/>
                </svg>
                <svg id="mobile-nav-icon-close" class="hidden h-4 w-4" viewBox="0 0 20 20" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
                    <path d="M5 5l10 10M15 5L5 15" stroke-linecap="round"/>
                </svg>
            </button>
        </div>
    </div>

    <!-- Mobile Navigation Drawer -->
    <div id="mobile-nav-drawer" class="hidden border-t border-[#DFE1E6] bg-white px-4 pb-5 pt-2 shadow-lg md:hidden">
        <nav aria-label="Điều hướng di động" class="divide-y divide-[#DFE1E6]">
            <button type="button" data-mobile-nav-target="#what-is-lp" data-i18n="nav.whatIsLp"
                    class="flex min-h-[46px] w-full items-center justify-between text-left text-sm font-medium text-[#172B4D]">
                Landing Page là gì?
            </button>
            <button type="button" data-mobile-nav-target="#lp-types" data-i18n="nav.lpTypes"
                    class="flex min-h-[46px] w-full items-center justify-between text-left text-sm font-medium text-[#172B4D]">
                3 loại trang
            </button>
            <button type="button" data-mobile-nav-target="#chapter-2" data-i18n="nav.story"
                    class="flex min-h-[46px] w-full items-center justify-between text-left text-sm font-medium text-[#172B4D]">
                Khác biệt
            </button>
            <button type="button" data-mobile-nav-target="#pricing" data-i18n="nav.pricing"
                    class="flex min-h-[46px] w-full items-center justify-between text-left text-sm font-medium text-[#172B4D]">
                Bảng giá
            </button>
            <button type="button" data-mobile-nav-target="#faq" data-i18n="nav.faq"
                    class="flex min-h-[46px] w-full items-center justify-between text-left text-sm font-medium text-[#172B4D]">
                Hỏi đáp
            </button>
        </nav>
        <button type="button"
                data-mobile-nav-target="#register-form"
                data-i18n="hero.ctaPrimary"
                class="mt-3 flex min-h-[46px] w-full items-center justify-center rounded-full bg-[#0C66E4] px-5 py-2.5 text-sm font-semibold text-white transition-colors duration-200 hover:bg-[#0055CC]">
            Nhận tư vấn miễn phí
        </button>
    </div>
</header>

<main>
    <!-- Hero Section (#FFFFFF + .bg-stitch-dots + Full-Hero Collaborative Timelapse) -->
    <section id="hero-section" class="relative flex min-h-[calc(100svh-61px)] flex-col justify-center overflow-hidden bg-[#FFFFFF] py-10 sm:py-14 md:py-16">
        <div class="bg-stitch-dots pointer-events-none absolute inset-0" aria-hidden="true"></div>

        <!-- Full-Hero Collaborative Studio Cursors Stage (4 Corners Entry) -->
        <div id="hero-cursor-stage" class="pointer-events-none absolute inset-0 z-40 overflow-hidden" aria-hidden="true">
            <!-- Cursor 1: Copywriter (Top-Left) -->
            <div id="hero-cursor-copy" class="studio-cursor studio-cursor-copy">
                <svg width="16" height="16" viewBox="0 0 18 18" fill="none" class="shrink-0 drop-shadow-sm">
                    <path d="M2.5 2L14.8 8.2L9.3 9.9L7.1 15.5L2.5 2Z" fill="#0C66E4" stroke="#FFFFFF" stroke-width="1.4" stroke-linejoin="round"/>
                </svg>
                <span data-i18n="hero.cursorCopy" class="studio-cursor-pill bg-[#0C66E4] text-white">Biên tập</span>
            </div>
            <!-- Cursor 2: UI Designer (Top-Right) -->
            <div id="hero-cursor-design" class="studio-cursor studio-cursor-design">
                <svg width="16" height="16" viewBox="0 0 18 18" fill="none" class="shrink-0 drop-shadow-sm">
                    <path d="M2.5 2L14.8 8.2L9.3 9.9L7.1 15.5L2.5 2Z" fill="#172B4D" stroke="#FFFFFF" stroke-width="1.4" stroke-linejoin="round"/>
                </svg>
                <span data-i18n="hero.cursorDesign" class="studio-cursor-pill bg-[#172B4D] text-white">Thiết kế</span>
            </div>
            <!-- Cursor 3: Art Director (Bottom-Left) -->
            <div id="hero-cursor-layout" class="studio-cursor studio-cursor-layout">
                <svg width="16" height="16" viewBox="0 0 18 18" fill="none" class="shrink-0 drop-shadow-sm">
                    <path d="M2.5 2L14.8 8.2L9.3 9.9L7.1 15.5L2.5 2Z" fill="#059669" stroke="#FFFFFF" stroke-width="1.4" stroke-linejoin="round"/>
                </svg>
                <span data-i18n="hero.cursorLayout" class="studio-cursor-pill bg-[#059669] text-white">Bố cục</span>
            </div>
            <!-- Cursor 4: Conversion Specialist (Bottom-Right) -->
            <div id="hero-cursor-growth" class="studio-cursor studio-cursor-growth">
                <svg width="16" height="16" viewBox="0 0 18 18" fill="none" class="shrink-0 drop-shadow-sm">
                    <path d="M2.5 2L14.8 8.2L9.3 9.9L7.1 15.5L2.5 2Z" fill="#7C3AED" stroke="#FFFFFF" stroke-width="1.4" stroke-linejoin="round"/>
                </svg>
                <span data-i18n="hero.cursorGrowth" class="studio-cursor-pill bg-[#7C3AED] text-white">Chuyển đổi</span>
            </div>
        </div>

        <div class="relative mx-auto w-full max-w-5xl px-4 sm:px-6">
            <div class="mx-auto max-w-4xl text-center">
                <div>
                    <div id="hero-headline-frame" class="headline-frame">
                        <span class="handle handle-tl" aria-hidden="true"></span>
                        <span class="handle handle-tr" aria-hidden="true"></span>
                        <span class="handle handle-bl" aria-hidden="true"></span>
                        <span class="handle handle-br" aria-hidden="true"></span>
                        <h1 id="hero-title-wrap" class="hero-type-wrap relative text-[32px] font-bold leading-[1.12] tracking-[-0.035em] text-[#172B4D] sm:text-5xl sm:leading-[1.08] md:text-[58px]">
                            <span class="hero-type-ghost block">
                                <span class="sm:whitespace-nowrap" data-i18n="hero.titleLine1">Landing Page làm riêng.</span><br class="hidden sm:block"> <span class="sm:whitespace-nowrap" data-i18n="hero.titleLine2">Gọn một trang, dễ ra đơn.</span>
                            </span>
                            <span id="hero-title-live" class="hero-type-live pointer-events-none absolute inset-0 block" aria-hidden="true"></span>
                        </h1>
                    </div>
                </div>

                <div id="hero-subtitle-frame" class="subtitle-frame mx-auto mt-4 max-w-xl sm:mt-5">
                    <span class="handle handle-tl" aria-hidden="true"></span>
                    <span class="handle handle-tr" aria-hidden="true"></span>
                    <span class="handle handle-bl" aria-hidden="true"></span>
                    <span class="handle handle-br" aria-hidden="true"></span>
                    <p id="hero-subtitle-wrap" class="hero-type-wrap relative text-[15px] leading-relaxed text-[#44546F] sm:text-base">
                        <span class="hero-type-ghost block" data-i18n="hero.subtitle">Một trang web tập trung vào đúng 1 sản phẩm, lọc sẵn số ảo và báo khách ngay về Zalo, Telegram.</span>
                        <span id="hero-subtitle-live" class="hero-type-live pointer-events-none absolute inset-0 block" aria-hidden="true"></span>
                    </p>
                </div>

                <div id="hero-cta-group" class="mt-7 flex flex-col items-stretch justify-center gap-3 sm:flex-row sm:items-center sm:gap-3.5">
                    <div id="hero-cta-primary-wrap" class="cta-drag-wrap w-full sm:w-auto">
                        <span class="handle handle-tl" aria-hidden="true"></span>
                        <span class="handle handle-tr" aria-hidden="true"></span>
                        <span class="handle handle-bl" aria-hidden="true"></span>
                        <span class="handle handle-br" aria-hidden="true"></span>
                        <button type="button"
                                onclick="lenis.scrollTo('#register-form')"
                                data-i18n="hero.ctaPrimary"
                                class="min-h-[46px] w-full rounded-full bg-[#172B4D] px-6 py-3 text-[13.5px] font-medium text-white transition-colors duration-200 hover:bg-[#0C66E4] sm:w-auto">
                            Nhận tư vấn miễn phí
                        </button>
                    </div>
                    <div id="hero-cta-secondary-wrap" class="cta-drag-wrap w-full sm:w-auto">
                        <span class="handle handle-tl" aria-hidden="true"></span>
                        <span class="handle handle-tr" aria-hidden="true"></span>
                        <span class="handle handle-bl" aria-hidden="true"></span>
                        <span class="handle handle-br" aria-hidden="true"></span>
                        <button type="button"
                                onclick="lenis.scrollTo('#what-is-lp')"
                                data-i18n="hero.ctaSecondary"
                                class="min-h-[46px] w-full rounded-full border border-[#DFE1E6] bg-white px-6 py-3 text-[13.5px] font-medium text-[#172B4D] transition-colors duration-200 hover:border-[#172B4D] sm:w-auto">
                            Landing Page là gì?
                        </button>
                    </div>
                </div>
            </div>

            <!-- Automated Studio Timelapse Blueprint Artboard -->
            <div class="mx-auto mt-10 max-w-4xl sm:mt-12">
                <div id="hero-artboard"
                     class="relative h-[328px] w-full overflow-hidden rounded-2xl border border-dashed border-[#CBD5E1] bg-white/75 backdrop-blur-[2px] sm:h-[250px]">

                    <div class="pointer-events-none absolute left-4 right-4 top-3.5 z-20 flex items-center justify-between">
                        <span class="inline-flex items-center gap-2 font-mono text-[10.5px] uppercase tracking-[0.14em] text-[#64748B]">
                            <span id="hero-film-dot" class="film-live-dot" aria-hidden="true"></span>
                            <span data-i18n="board.hint">Quy trình dựng trang</span>
                        </span>
                        <div class="pointer-events-auto flex items-center gap-3">
                            <button id="hero-film-toggle"
                                    type="button"
                                    data-i18n="board.pause"
                                    class="font-mono text-[10.5px] text-[#64748B] transition-colors hover:text-[#0C66E4]">
                                Tạm dừng
                            </button>
                            <button id="hero-film-replay"
                                    type="button"
                                    data-i18n="board.replay"
                                    class="font-mono text-[10.5px] text-[#64748B] transition-colors hover:text-[#0C66E4]">
                                Phát lại
                            </button>
                        </div>
                    </div>

                    <!-- Smart Alignment Guides -->
                    <div id="guide-h" class="snap-guide snap-guide-h" aria-hidden="true"></div>
                    <div id="guide-v" class="snap-guide snap-guide-v" aria-hidden="true"></div>

                    <!-- Dynamic SVG Connectors -->
                    <svg id="board-wires" class="pointer-events-none absolute inset-0 z-10 h-full w-full" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
                        <defs>
                            <marker id="arrow-tool" viewBox="0 0 10 10" refX="7" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
                                <path d="M 1 2 L 8 5 L 1 8" fill="none" stroke="#0C66E4" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" />
                            </marker>
                        </defs>
                        <path id="wire-1-2" fill="none" stroke="#94A3B8" stroke-width="1.25" class="flow-dash" marker-end="url(#arrow-tool)" />
                        <path id="wire-2-3" fill="none" stroke="#0C66E4" stroke-width="1.25" class="flow-dash" marker-end="url(#arrow-tool)" />
                    </svg>

                    <!-- Node 01 -->
                    <div id="node-1" class="studio-node z-20 w-[138px] rounded-xl border border-[#DFE1E6] bg-white p-3.5 shadow-sm sm:w-[196px] sm:p-4" data-node="1">
                        <span class="handle handle-tl" aria-hidden="true"></span>
                        <span class="handle handle-tr" aria-hidden="true"></span>
                        <span class="handle handle-bl" aria-hidden="true"></span>
                        <span class="handle handle-br" aria-hidden="true"></span>
                        <span class="mb-1 block font-mono text-[10px] text-[#64748B]">01</span>
                        <p class="text-[13px] font-semibold leading-snug text-[#172B4D] sm:text-[14px]" data-i18n="board.n1">Đúng 1 mục tiêu</p>
                        <div class="mt-2.5 flex gap-1.5" aria-hidden="true">
                            <span class="h-1 w-8 rounded-full bg-slate-200"></span>
                            <span class="h-1 w-4 rounded-full bg-slate-100"></span>
                        </div>
                    </div>

                    <!-- Node 02 (Active Selected Frame + Live Typing Copy) -->
                    <div id="node-2" class="studio-node is-selected z-20 w-[146px] rounded-xl border border-dashed border-[#0C66E4] bg-blue-50/45 p-3.5 sm:w-[206px] sm:p-4" data-node="2">
                        <span class="handle handle-tl" aria-hidden="true"></span>
                        <span class="handle handle-tr" aria-hidden="true"></span>
                        <span class="handle handle-bl" aria-hidden="true"></span>
                        <span class="handle handle-br" aria-hidden="true"></span>
                        <span class="mb-1 block font-mono text-[10px] text-[#0C66E4]">02</span>
                        <p id="node-2-title-wrap" class="hero-type-wrap relative text-[13px] font-semibold leading-snug text-[#172B4D] sm:text-[14px]">
                            <span class="hero-type-ghost block" data-i18n="board.n2">Thiết kế làm riêng</span>
                            <span id="node-2-live" class="hero-type-live pointer-events-none absolute inset-0 block" aria-hidden="true"></span>
                        </p>
                        <div class="mt-2.5 flex gap-1.5" aria-hidden="true">
                            <span class="h-1 w-10 rounded-full bg-[#0C66E4]/35"></span>
                            <span class="h-1 w-5 rounded-full bg-[#0C66E4]/15"></span>
                        </div>
                    </div>

                    <!-- Node 03 -->
                    <div id="node-3" class="studio-node z-20 w-[138px] rounded-xl border border-[#DFE1E6] bg-white p-3.5 shadow-sm sm:w-[196px] sm:p-4" data-node="3">
                        <span class="handle handle-tl" aria-hidden="true"></span>
                        <span class="handle handle-tr" aria-hidden="true"></span>
                        <span class="handle handle-bl" aria-hidden="true"></span>
                        <span class="handle handle-br" aria-hidden="true"></span>
                        <span class="mb-1 block font-mono text-[10px] text-[#64748B]">03</span>
                        <p class="text-[13px] font-semibold leading-snug text-[#172B4D] sm:text-[14px]" data-i18n="board.n3">Khách về Zalo</p>
                        <div class="mt-2.5 flex items-center gap-1.5" aria-hidden="true">
                            <span class="h-1.5 w-1.5 rounded-full bg-[#0C66E4]"></span>
                            <span class="h-1 w-9 rounded-full bg-slate-200"></span>
                        </div>
                    </div>

                    <!-- Video Progress Bar -->
                    <div id="hero-film-progress-track" class="pointer-events-none absolute bottom-0 left-0 right-0 z-20 h-[2px] bg-[#E2E8F0]/70" aria-hidden="true">
                        <div id="hero-film-progress" class="h-full w-full origin-left scale-x-0 bg-[#0C66E4]/80"></div>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- Section 01: What is a Landing Page? (#F7F8F9) -->
    <section id="what-is-lp" class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-16 sm:py-24 md:py-28">
        <div class="mx-auto max-w-6xl px-4 sm:px-6">
            <div class="mb-10 sm:mb-12 max-w-3xl">
                <p data-i18n="lp1.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                    01 - LANDING PAGE LÀ GÌ?
                </p>
                <h2 data-i18n="lp1.title" class="mt-3 text-2xl font-bold leading-[1.18] tracking-[-0.03em] text-[#172B4D] sm:text-3xl md:text-4xl">
                    Một trang web đơn, dẫn khách đi thẳng tới đúng 1 mục tiêu.
                </h2>
                <p data-i18n="lp1.subtitle" class="mt-3 text-[15px] leading-relaxed text-[#44546F] sm:text-base">
                    Trong quảng cáo trực tuyến, Landing Page (trang đích) bỏ hết menu rườm rà để tập trung toàn bộ nội dung vào 1 sản phẩm hoặc ưu đãi, giúp khách dễ bấm đăng ký hay đặt mua ngay.
                </p>
            </div>

            <div class="grid gap-6 lg:grid-cols-2">
                <!-- Left Card: Regular Website -->
                <article class="scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-6 sm:p-8">
                    <div class="flex flex-wrap items-center justify-between gap-2">
                        <span data-i18n="lp1.web.tag" class="text-[11px] font-semibold uppercase tracking-[0.14em] text-[#44546F]">
                            WEBSITE THÔNG THƯỜNG
                        </span>
                        <span data-i18n="lp1.web.badge" class="rounded-full bg-[#F7F8F9] border border-[#DFE1E6] px-2.5 py-0.5 text-[11px] font-medium text-[#44546F]">
                            Nhiều lối rẽ
                        </span>
                    </div>

                    <!-- Diverging Wireframe Schematic -->
                    <div class="mt-5 rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] p-4">
                        <div class="flex flex-wrap items-center justify-center gap-1.5 pb-2 border-b border-[#DFE1E6]/80">
                            <span data-i18n="lp1.web.m1" class="rounded border border-[#DFE1E6] bg-white px-2 py-0.5 text-[10px] font-medium text-[#44546F]">Trang chủ</span>
                            <span data-i18n="lp1.web.m2" class="rounded border border-[#DFE1E6] bg-white px-2 py-0.5 text-[10px] font-medium text-[#44546F]">Giới thiệu</span>
                            <span data-i18n="lp1.web.m3" class="rounded border border-[#DFE1E6] bg-white px-2 py-0.5 text-[10px] font-medium text-[#44546F]">Tin tức</span>
                            <span data-i18n="lp1.web.m4" class="rounded border border-[#DFE1E6] bg-white px-2 py-0.5 text-[10px] font-medium text-[#44546F]">Sản phẩm</span>
                        </div>
                        <svg class="mx-auto my-2 h-7 w-full max-w-[260px]" viewBox="0 0 260 28" fill="none" aria-hidden="true">
                            <path d="M130 2 L44 24" stroke="#94A3B8" stroke-width="1.3" stroke-dasharray="3 3"/>
                            <path d="M130 2 L130 24" stroke="#94A3B8" stroke-width="1.3" stroke-dasharray="3 3"/>
                            <path d="M130 2 L216 24" stroke="#94A3B8" stroke-width="1.3" stroke-dasharray="3 3"/>
                            <path d="M40 19 L44 25 L50 22" stroke="#94A3B8" stroke-width="1.3" stroke-linecap="round" stroke-linejoin="round"/>
                            <path d="M126 20 L130 25 L134 20" stroke="#94A3B8" stroke-width="1.3" stroke-linecap="round" stroke-linejoin="round"/>
                            <path d="M210 22 L216 25 L220 19" stroke="#94A3B8" stroke-width="1.3" stroke-linecap="round" stroke-linejoin="round"/>
                        </svg>
                        <div class="grid grid-cols-3 gap-2 text-center">
                            <span data-i18n="lp1.web.p1" class="rounded-lg border border-dashed border-[#CBD5E1] bg-white px-2 py-2 text-[11px] text-[#44546F]">Đọc tin...</span>
                            <span data-i18n="lp1.web.p2" class="rounded-lg border border-dashed border-[#CBD5E1] bg-white px-2 py-2 text-[11px] text-[#44546F]">Xem mục khác</span>
                            <span data-i18n="lp1.web.p3" class="rounded-lg border border-dashed border-[#CBD5E1] bg-white px-2 py-2 text-[11px] text-[#44546F]">Thoát trang</span>
                        </div>
                    </div>

                    <ul class="mt-5 space-y-2.5 text-sm leading-relaxed text-[#44546F]">
                        <li class="flex items-start gap-2.5">
                            <span class="mt-[8px] h-1.5 w-1.5 shrink-0 rounded-full bg-[#94A3B8]" aria-hidden="true"></span>
                            <span data-i18n="lp1.web.b1">Có nhiều trang con, nhiều menu và nhiều dòng sản phẩm.</span>
                        </li>
                        <li class="flex items-start gap-2.5">
                            <span class="mt-[8px] h-1.5 w-1.5 shrink-0 rounded-full bg-[#94A3B8]" aria-hidden="true"></span>
                            <span data-i18n="lp1.web.b2">Khách bấm qua lại nhiều mục nên dễ phân tâm khi chạy quảng cáo.</span>
                        </li>
                        <li class="flex items-start gap-2.5">
                            <span class="mt-[8px] h-1.5 w-1.5 shrink-0 rounded-full bg-[#94A3B8]" aria-hidden="true"></span>
                            <span data-i18n="lp1.web.b3">Hợp làm cổng thông tin công ty và cửa hàng nhiều mẫu mã.</span>
                        </li>
                    </ul>
                </article>

                <!-- Right Card: Landing Page -->
                <article class="scroll-card rounded-2xl border border-[#0C66E4]/35 bg-white p-6 sm:p-8 shadow-[0_12px_32px_rgba(12,102,228,0.05)]">
                    <div class="flex flex-wrap items-center justify-between gap-2">
                        <span data-i18n="lp1.lp.tag" class="text-[11px] font-semibold uppercase tracking-[0.14em] text-[#0C66E4]">
                            LANDING PAGE (TRANG ĐÍCH)
                        </span>
                        <span data-i18n="lp1.lp.badge" class="rounded-full bg-[#E9F2FF] px-2.5 py-0.5 text-[11px] font-semibold text-[#0C66E4]">
                            1 mục tiêu duy nhất
                        </span>
                    </div>

                    <!-- Focused Wireframe Schematic -->
                    <div class="mt-5 flex flex-col items-center justify-center rounded-xl border border-[#0C66E4]/25 bg-[#F4F8FE]/55 p-4">
                        <div class="w-full max-w-[280px] rounded-lg border border-[#0C66E4]/20 bg-white px-3 py-2 text-center">
                            <span data-i18n="lp1.lp.wireTop" class="text-[11px] font-medium text-[#172B4D]">1 sản phẩm · 1 ưu đãi · 0 menu thừa</span>
                        </div>
                        <svg class="my-1.5 h-7 w-6" viewBox="0 0 24 28" fill="none" aria-hidden="true">
                            <line class="dashed-arrow-line" x1="12" y1="2" x2="12" y2="21" stroke="#0C66E4" stroke-width="1.6"/>
                            <path d="M8 17.5L12 22.5L16 17.5" stroke="#0C66E4" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/>
                        </svg>
                        <div class="w-full max-w-[220px] rounded-full bg-[#0C66E4] px-4 py-2 text-center">
                            <span data-i18n="lp1.lp.wireCta" class="text-xs font-semibold text-white">Đăng ký / Đặt mua ngay</span>
                        </div>
                    </div>

                    <ul class="mt-5 space-y-2.5 text-sm leading-relaxed text-[#172B4D]">
                        <li class="flex items-start gap-2.5">
                            <span class="mt-[8px] h-1.5 w-1.5 shrink-0 rounded-full bg-[#0C66E4]" aria-hidden="true"></span>
                            <span data-i18n="lp1.lp.b1">Đúng 1 trang độc lập cho 1 dịch vụ hoặc 1 chiến dịch quảng cáo.</span>
                        </li>
                        <li class="flex items-start gap-2.5">
                            <span class="mt-[8px] h-1.5 w-1.5 shrink-0 rounded-full bg-[#0C66E4]" aria-hidden="true"></span>
                            <span data-i18n="lp1.lp.b2">Không có đường dẫn thừa, mắt đọc đi thẳng xuống nút gọi hành động.</span>
                        </li>
                        <li class="flex items-start gap-2.5">
                            <span class="mt-[8px] h-1.5 w-1.5 shrink-0 rounded-full bg-[#0C66E4]" aria-hidden="true"></span>
                            <span data-i18n="lp1.lp.b3">Dễ đo tỷ lệ ra số khi chạy Facebook, Google, TikTok Ads.</span>
                        </li>
                    </ul>
                </article>
            </div>

            <div class="mt-6 rounded-xl border border-[#DFE1E6] bg-white px-5 py-4 text-sm leading-relaxed text-[#44546F]">
                <p data-i18n="lp1.takeaway">
                    Website và Landing Page bổ trợ cho nhau: dùng Website để trưng bày cả doanh nghiệp, dùng Landing Page khi cần chạy quảng cáo chốt khách nhanh.
                </p>
            </div>
        </div>
    </section>

    <!-- Section 02: 3 Common Types of Landing Pages (#FFFFFF) -->
    <section id="lp-types" class="border-t border-[#DFE1E6] bg-[#FFFFFF] py-16 sm:py-24 md:py-28">
        <div class="mx-auto max-w-6xl px-4 sm:px-6">
            <div class="mb-10 sm:mb-12 max-w-3xl">
                <p data-i18n="lp2.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                    02 - 3 LOẠI LANDING PAGE PHỔ BIẾN
                </p>
                <h2 data-i18n="lp2.title" class="mt-3 text-2xl font-bold leading-[1.18] tracking-[-0.03em] text-[#172B4D] sm:text-3xl md:text-4xl">
                    Chọn đúng loại trang theo mục tiêu bán hàng của bạn.
                </h2>
                <p data-i18n="lp2.subtitle" class="mt-3 text-[15px] leading-relaxed text-[#44546F] sm:text-base">
                    Mỗi ngành cần một kiểu trang đích khác nhau. Nắm nhanh 3 loại cơ bản dưới đây trước khi chọn gói thiết kế.
                </p>
            </div>

            <div class="grid gap-6 lg:grid-cols-3">
                <!-- Type 01: Lead Generation -->
                <article class="scroll-card flex flex-col justify-between rounded-2xl border border-[#DFE1E6] bg-white p-6 sm:p-7">
                    <div>
                        <div class="flex items-baseline justify-between gap-2">
                            <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">01</span>
                            <span class="font-mono text-[10.5px] uppercase tracking-[0.08em] text-[#44546F]">Lead Generation</span>
                        </div>
                        <h3 data-i18n="lp2.t1.title" class="mt-2 text-xl font-bold tracking-[-0.02em] text-[#172B4D]">
                            Thu thập khách tiềm năng
                        </h3>

                        <!-- Wireframe: Short Form -->
                        <div class="mt-4 rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] p-3.5 space-y-2">
                            <p data-i18n="lp2.t1.wireOffer" class="text-[11px] font-semibold text-[#0C66E4]">Ưu đãi / Tư vấn miễn phí</p>
                            <div class="grid grid-cols-2 gap-1.5">
                                <span data-i18n="lp2.t1.wireName" class="rounded-md border border-[#DFE1E6] bg-white px-2.5 py-1.5 text-[10.5px] text-[#64748B]">Họ tên</span>
                                <span data-i18n="lp2.t1.wirePhone" class="rounded-md border border-[#DFE1E6] bg-white px-2.5 py-1.5 text-[10.5px] text-[#64748B]">Số điện thoại</span>
                            </div>
                            <div data-i18n="lp2.t1.wireBtn" class="rounded-full bg-[#0C66E4] py-1.5 text-center text-[11px] font-semibold text-white">Gửi đăng ký</div>
                        </div>

                        <dl class="mt-5 space-y-2.5 border-t border-[#DFE1E6] pt-4 text-sm leading-relaxed">
                            <div class="grid grid-cols-[72px_1fr] gap-2">
                                <dt data-i18n="lp2.lblGoal" class="text-xs font-semibold uppercase tracking-wide text-[#44546F] pt-0.5">Mục tiêu</dt>
                                <dd data-i18n="lp2.t1.goal" class="text-[#172B4D]">Lấy họ tên, số điện thoại để đội tư vấn gọi chốt.</dd>
                            </div>
                            <div class="grid grid-cols-[72px_1fr] gap-2">
                                <dt data-i18n="lp2.lblTrait" class="text-xs font-semibold uppercase tracking-wide text-[#44546F] pt-0.5">Đặc điểm</dt>
                                <dd data-i18n="lp2.t1.trait" class="text-[#44546F]">Có form ngắn gọn kèm báo giá, quà tặng hoặc buổi tư vấn miễn phí.</dd>
                            </div>
                            <div class="grid grid-cols-[72px_1fr] gap-2">
                                <dt data-i18n="lp2.lblFit" class="text-xs font-semibold uppercase tracking-wide text-[#44546F] pt-0.5">Phù hợp</dt>
                                <dd data-i18n="lp2.t1.fit" class="text-[#44546F]">Nha khoa, thẩm mỹ, bất động sản, khóa học, Pilates.</dd>
                            </div>
                        </dl>
                    </div>

                    <div class="mt-6 border-t border-[#DFE1E6] pt-4">
                        <button type="button"
                                data-select-plan="Landing Page thu thập khách tiềm năng (Lead Generation)"
                                data-i18n="lp2.t1.cta"
                                class="text-xs font-semibold text-[#0C66E4] transition-colors duration-200 hover:text-[#0055CC]">
                            Tư vấn làm loại này →
                        </button>
                    </div>
                </article>

                <!-- Type 02: Sales Page -->
                <article class="scroll-card flex flex-col justify-between rounded-2xl border border-[#DFE1E6] bg-white p-6 sm:p-7">
                    <div>
                        <div class="flex items-baseline justify-between gap-2">
                            <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">02</span>
                            <span class="font-mono text-[10.5px] uppercase tracking-[0.08em] text-[#44546F]">Sales Page</span>
                        </div>
                        <h3 data-i18n="lp2.t2.title" class="mt-2 text-xl font-bold tracking-[-0.02em] text-[#172B4D]">
                            Bán hàng trực tiếp
                        </h3>

                        <!-- Wireframe: Direct Product Buy -->
                        <div class="mt-4 rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] p-3.5 space-y-2">
                            <div class="rounded-md border border-[#DFE1E6] bg-white px-2.5 py-2 text-[11px] font-medium text-[#172B4D]" data-i18n="lp2.t2.wireProduct">
                                1 sản phẩm chính · Ảnh thật
                            </div>
                            <div class="flex items-center justify-between px-0.5 text-[10.5px] text-[#44546F]">
                                <span data-i18n="lp2.t2.wirePrice">Giá bán · Đánh giá</span>
                                <span class="font-mono text-[#0C66E4]">5/5</span>
                            </div>
                            <div data-i18n="lp2.t2.wireBtn" class="rounded-full bg-[#172B4D] py-1.5 text-center text-[11px] font-semibold text-white">Đặt mua ngay</div>
                        </div>

                        <dl class="mt-5 space-y-2.5 border-t border-[#DFE1E6] pt-4 text-sm leading-relaxed">
                            <div class="grid grid-cols-[72px_1fr] gap-2">
                                <dt data-i18n="lp2.lblGoal" class="text-xs font-semibold uppercase tracking-wide text-[#44546F] pt-0.5">Mục tiêu</dt>
                                <dd data-i18n="lp2.t2.goal" class="text-[#172B4D]">Thuyết phục khách quyết định mua ngay trên trang.</dd>
                            </div>
                            <div class="grid grid-cols-[72px_1fr] gap-2">
                                <dt data-i18n="lp2.lblTrait" class="text-xs font-semibold uppercase tracking-wide text-[#44546F] pt-0.5">Đặc điểm</dt>
                                <dd data-i18n="lp2.t2.trait" class="text-[#44546F]">Đủ lợi ích, hình ảnh thật, bảng giá, đánh giá khách cũ và nút đặt hàng.</dd>
                            </div>
                            <div class="grid grid-cols-[72px_1fr] gap-2">
                                <dt data-i18n="lp2.lblFit" class="text-xs font-semibold uppercase tracking-wide text-[#44546F] pt-0.5">Phù hợp</dt>
                                <dd data-i18n="lp2.t2.fit" class="text-[#44546F]">Mỹ phẩm, thời trang, đồ gia dụng, sản phẩm bán lẻ chạy Ads.</dd>
                            </div>
                        </dl>
                    </div>

                    <div class="mt-6 border-t border-[#DFE1E6] pt-4">
                        <button type="button"
                                data-select-plan="Landing Page bán hàng trực tiếp (Sales Page)"
                                data-i18n="lp2.t2.cta"
                                class="text-xs font-semibold text-[#0C66E4] transition-colors duration-200 hover:text-[#0055CC]">
                            Tư vấn làm loại này →
                        </button>
                    </div>
                </article>

                <!-- Type 03: Click-Through Page -->
                <article class="scroll-card flex flex-col justify-between rounded-2xl border border-[#DFE1E6] bg-white p-6 sm:p-7">
                    <div>
                        <div class="flex items-baseline justify-between gap-2">
                            <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">03</span>
                            <span class="font-mono text-[10.5px] uppercase tracking-[0.08em] text-[#44546F]">Click-Through</span>
                        </div>
                        <h3 data-i18n="lp2.t3.title" class="mt-2 text-xl font-bold tracking-[-0.02em] text-[#172B4D]">
                            Trung gian chuyển đổi
                        </h3>

                        <!-- Wireframe: No Form, Link Out -->
                        <div class="mt-4 rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] p-3.5 space-y-2.5">
                            <div class="rounded-md border border-dashed border-[#CBD5E1] bg-white px-2.5 py-2.5 text-center text-[11px] text-[#44546F]" data-i18n="lp2.t3.wireInfo">
                                Tóm tắt lợi ích · Không có form
                            </div>
                            <div class="flex justify-center" aria-hidden="true">
                                <span class="h-3 w-px bg-[#0C66E4]/60"></span>
                            </div>
                            <div data-i18n="lp2.t3.wireBtn" class="rounded-full border border-[#0C66E4] bg-white py-1.5 text-center text-[11px] font-semibold text-[#0C66E4]">Tới giỏ hàng / Zalo →</div>
                        </div>

                        <dl class="mt-5 space-y-2.5 border-t border-[#DFE1E6] pt-4 text-sm leading-relaxed">
                            <div class="grid grid-cols-[72px_1fr] gap-2">
                                <dt data-i18n="lp2.lblGoal" class="text-xs font-semibold uppercase tracking-wide text-[#44546F] pt-0.5">Mục tiêu</dt>
                                <dd data-i18n="lp2.t3.goal" class="text-[#172B4D]">Cung cấp thông tin đủ tin cậy rồi chuyển khách về trang mua chính.</dd>
                            </div>
                            <div class="grid grid-cols-[72px_1fr] gap-2">
                                <dt data-i18n="lp2.lblTrait" class="text-xs font-semibold uppercase tracking-wide text-[#44546F] pt-0.5">Đặc điểm</dt>
                                <dd data-i18n="lp2.t3.trait" class="text-[#44546F]">Không có form đăng ký, chỉ dùng nút dẫn sang giỏ hàng, Zalo hoặc sàn TMĐT.</dd>
                            </div>
                            <div class="grid grid-cols-[72px_1fr] gap-2">
                                <dt data-i18n="lp2.lblFit" class="text-xs font-semibold uppercase tracking-wide text-[#44546F] pt-0.5">Phù hợp</dt>
                                <dd data-i18n="lp2.t3.fit" class="text-[#44546F]">Cửa hàng nhiều mẫu mã, mở bán vé sự kiện, sàn thương mại điện tử.</dd>
                            </div>
                        </dl>
                    </div>

                    <div class="mt-6 border-t border-[#DFE1E6] pt-4">
                        <button type="button"
                                data-select-plan="Landing Page trung gian chuyển đổi (Click-Through)"
                                data-i18n="lp2.t3.cta"
                                class="text-xs font-semibold text-[#0C66E4] transition-colors duration-200 hover:text-[#0055CC]">
                            Tư vấn làm loại này →
                        </button>
                    </div>
                </article>
            </div>
        </div>
    </section>

    <!-- Section 03: Why landingstudio. + Zero-Clip 3-Tab USP Showcase (#F7F8F9) -->
    <section id="chapter-2" class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-16 sm:py-24 md:py-32">
        <div class="mx-auto max-w-6xl px-4 sm:px-6">
            <!-- Asymmetric Editorial Manifesto -->
            <div class="mb-10 sm:mb-14 grid items-start gap-6 lg:grid-cols-12 lg:gap-12">
                <div class="lg:col-span-5">
                    <p data-i18n="ch2.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                        03 - KHÁC BIỆT TẠI LANDINGSTUDIO.
                    </p>
                    <h2 data-i18n="ch2.title" class="mt-3 text-2xl font-bold leading-[1.18] tracking-[-0.03em] text-[#172B4D] sm:text-3xl md:text-4xl">
                        Đã hiểu Landing Page, vậy làm tại landingstudio. khác chỗ nào?
                    </h2>
                </div>
                <div class="space-y-4 text-[15px] leading-relaxed text-[#44546F] sm:text-base lg:col-span-7 lg:pt-6">
                    <p data-i18n="ch2.p1">
                        Nhiều đơn vị chi hàng chục triệu chạy Facebook, Google, TikTok nhưng dùng trang mẫu kéo thả giống hệt đối thủ. Khách bấm vào thấy rối mắt nên thoát sớm, còn số điện thoại thật lại nằm chờ trong bảng tính tới cuối ngày.
                    </p>
                    <p data-i18n="ch2.p2" class="font-medium text-[#172B4D]">
                        Chúng tôi giải quyết cả hai điểm nghẽn: thiết kế giao diện làm riêng theo từng ngành, tích hợp sẵn lọc số ảo và báo khách mới ngay về Zalo, Telegram cho đội bán hàng.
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
                            class="border-l-[3px] border-[#0C66E4] bg-[#F4F8FE]/55 px-4 py-3.5 text-left transition-colors duration-200 sm:px-6 sm:py-5 md:border-b-2 md:border-l-0">
                        <span class="font-editorial text-xl font-medium italic text-[#0C66E4]">01</span>
                        <span data-i18n="ch2.tab1.title" class="mt-1 block text-sm font-bold text-[#172B4D]">Thiết kế riêng theo thương hiệu</span>
                        <span data-i18n="ch2.tab1.sub" class="mt-0.5 block text-xs text-[#44546F]">Tạm biệt giao diện kéo thả rập khuôn</span>
                    </button>

                    <button type="button"
                            data-usp-tab="1"
                            role="tab"
                            aria-selected="false"
                            class="border-l-[3px] border-transparent bg-white px-4 py-3.5 text-left transition-colors duration-200 hover:bg-[#F7F8F9] sm:px-6 sm:py-5 md:border-b-2 md:border-l-0">
                        <span class="font-editorial text-xl font-medium italic text-[#44546F]">02</span>
                        <span data-i18n="ch2.tab2.title" class="mt-1 block text-sm font-bold text-[#172B4D]">Lọc số ảo và đo nguồn quảng cáo</span>
                        <span data-i18n="ch2.tab2.sub" class="mt-0.5 block text-xs text-[#44546F]">Chỉ nhận số thật, rõ khách từ kênh nào</span>
                    </button>

                    <button type="button"
                            data-usp-tab="2"
                            role="tab"
                            aria-selected="false"
                            class="border-l-[3px] border-transparent bg-white px-4 py-3.5 text-left transition-colors duration-200 hover:bg-[#F7F8F9] sm:px-6 sm:py-5 md:border-b-2 md:border-l-0">
                        <span class="font-editorial text-xl font-medium italic text-[#44546F]">03</span>
                        <span data-i18n="ch2.tab3.title" class="mt-1 block text-sm font-bold text-[#172B4D]">Báo đơn tức thì về Zalo và Telegram</span>
                        <span data-i18n="ch2.tab3.sub" class="mt-0.5 block text-xs text-[#44546F]">Đội Sale nhận tin ngay khi khách bấm gửi</span>
                    </button>
                </div>

                <!-- Panel 0: Custom Brand Design -->
                <div data-usp-panel="0" class="grid items-center gap-6 p-5 sm:gap-8 sm:p-8 lg:grid-cols-12 lg:p-10">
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
                                        Bố cục thoáng, ảnh sắc nét, tập trung đúng một hành động đăng ký.
                                    </p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Panel 1: Spam Filter & Ad Source Tracking -->
                <div data-usp-panel="1" class="hidden grid items-center gap-6 p-5 sm:gap-8 sm:p-8 lg:grid-cols-12 lg:p-10">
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
                <div data-usp-panel="2" class="hidden grid items-center gap-6 p-5 sm:gap-8 sm:p-8 lg:grid-cols-12 lg:p-10">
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
    <%
        String[][] a1Cards = {
            {"Fruitful", "Tài chính - Kể chuyện tối giản", "https://img.a1.gallery/websites/fruitful/derived/thumb-v2-desktop-full-att389giejl0mDjZi.webp"},
            {"Duyu Care", "Sức khỏe - Typography thanh lịch", "https://img.a1.gallery/websites/duyu-care/derived/thumb-v2-desktop-full-attIrxts7XQ7JnhLz.webp"},
            {"Impasto", "Ẩm thực - Chữ lớn và nhiếp ảnh", "https://img.a1.gallery/websites/impasto/derived/thumb-v2-desktop-full-att12u7zvFEck74J8.webp"},
            {"Markee", "Sáng tạo - Tương phản sắc nét", "https://img.a1.gallery/websites/markee/derived/thumb-v2-desktop-full-atte3jZ71dBEQWc4X.webp"},
            {"Eessoo", "Thương hiệu - Khoảng trắng thoáng", "https://img.a1.gallery/websites/eessoo/derived/thumb-v2-desktop-full-attSuAZEKF45ueAsr.webp"},
            {"Creative Giants", "Nghệ thuật & Sự kiện - Nhịp chuyển động", "https://img.a1.gallery/websites/creative-giants/derived/thumb-v2-desktop-full-att39m96SXcR5kaBX.webp"},
            {"Alleyway Designs", "Thiết kế - Lưới bố cục tinh tế", "https://img.a1.gallery/websites/alleyway-designs/derived/thumb-v2-desktop-full-attsUy2GkHvGY8EFR.webp"},
            {"Harvey", "Doanh nghiệp & AI - Chuẩn mực uy tín", "https://img.a1.gallery/websites/harvey/derived/thumb-v2-desktop-full-att85tOv6iH5if28R.webp"},
            {"Enerblock", "Năng lượng - Trình bày hiện đại", "https://img.a1.gallery/websites/enerblock/derived/thumb-v2-desktop-full-att18w7PqKDGq0Zrr.webp"},
            {"Leandra Isler", "Thương hiệu cá nhân - Tạp chí tinh tế", "https://img.a1.gallery/websites/leandra-isler/derived/thumb-v2-desktop-full-attnArUKLSKmhueEK.webp"},
            {"Design Theory", "Kiến trúc & Nội thất - Nhịp cuộn chậm", "https://img.a1.gallery/websites/design-theory/derived/thumb-v2-desktop-full-att0OZjod3OcEPTMk.webp"},
            {"Vast", "Công nghệ cao - Hình ảnh chiều sâu", "https://img.a1.gallery/websites/vast/derived/thumb-v2-desktop-full-attEqen6rJ9wVICw8.webp"}
        };
    %>
    <section id="chapter-3" class="overflow-x-clip border-t border-[#DFE1E6] bg-[#FFFFFF] py-16 sm:py-24 md:py-32">
        <div class="mx-auto max-w-6xl px-4 sm:px-6">
            <div class="mb-8 sm:mb-12 max-w-3xl">
                <p data-i18n="ch3.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                    04 - CHUẨN THẨM MỸ THAM KHẢO
                </p>
                <h2 data-i18n="ch3.title" class="mt-3 text-2xl font-bold leading-tight tracking-[-0.03em] text-[#172B4D] sm:text-3xl md:text-4xl">
                    Thước đo thẩm mỹ từ các trang web tuyển chọn trên A1.Gallery.
                </h2>
                <p data-i18n="ch3.subtitle" class="mt-3 text-[15px] leading-relaxed text-[#44546F] sm:text-base">
                    Thay vì chạy theo kiểu dàn trang chớp nháy rối mắt, đây là chuẩn mực bố cục, khoảng trắng và kiểu chữ mà chúng tôi áp dụng khi thiết kế cho khách hàng.
                </p>
            </div>

            <!-- Interactive Live Reference Stage -->
            <div id="live-demo-stage" class="scroll-card canvas-dashed-frame rounded-2xl bg-white p-3.5 sm:p-6">
                <div class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
                    <div class="flex flex-wrap items-center gap-2 rounded-lg border border-[#0C66E4]/25 bg-[#F4F8FE] px-3 py-1.5">
                        <span id="stage-active-count" class="text-[11px] font-bold tabular-nums text-[#0C66E4]">01 / 12</span>
                        <span class="text-[#DFE1E6]" aria-hidden="true">|</span>
                        <span id="stage-active-title" class="text-xs font-bold text-[#172B4D]">Fruitful</span>
                        <span id="stage-active-tag" class="hidden text-xs text-[#44546F] sm:inline">Tài chính - Kể chuyện tối giản</span>
                    </div>

                    <div class="flex items-center justify-between gap-3 sm:justify-end">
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

                        <span data-i18n="stage.inlineOnly"
                              class="hidden text-[11px] font-medium text-[#44546F] sm:inline">
                            Chỉ xem trực tiếp trong khung
                        </span>
                    </div>
                </div>

                <!-- 12 Direct Site Selection Pills (Swipe Rail on Mobile, Wrapped on Desktop) -->
                <div id="stage-pill-rail"
                     class="no-scrollbar -mx-1 mt-3 mb-3.5 flex flex-nowrap items-center gap-1.5 overflow-x-auto border-b border-[#DFE1E6] px-1 pb-3.5 md:mx-0 md:mb-4 md:flex-wrap md:overflow-visible md:px-0 md:pb-4"
                     role="group"
                     aria-label="Chọn mẫu trang tham khảo từ A1.Gallery">
                    <% for (int i = 0; i < a1Cards.length; i++) {
                        boolean isActive = (i == 0);
                    %>
                    <button type="button"
                            data-stage-btn-idx="<%= i %>"
                            aria-pressed="<%= isActive ? "true" : "false" %>"
                            class="shrink-0 whitespace-nowrap cursor-pointer rounded-lg border px-3 py-1.5 text-xs transition-colors duration-200 <%= isActive ? "border-[#0C66E4] bg-[#0C66E4] font-semibold text-white" : "border-[#DFE1E6] bg-[#F7F8F9] font-medium text-[#44546F] hover:border-[#0C66E4] hover:text-[#172B4D]" %>">
                        <%= a1Cards[i][0] %>
                    </button>
                    <% } %>
                </div>

                <div class="rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] p-2.5 sm:p-3 md:p-5">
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
                                sandbox="allow-scripts allow-same-origin allow-forms"
                                referrerpolicy="no-referrer-when-downgrade"
                                class="block border-0"
                                loading="eager"></iframe>
                    </div>
                </div>
            </div>
        </div>

        <!-- 12 A1.Gallery Editorial Cards — Full-Bleed Horizontal Seamless Marquee (SSR, In-Page Preview Only) -->
        <div class="mt-9 w-full sm:mt-12">
            <div class="a1-marquee-viewport py-1">
                <div id="a1-marquee-track" class="a1-marquee-track">
                    <% for (int g = 0; g < 2; g++) {
                        boolean isClone = (g == 1);
                    %>
                    <div class="a1-marquee-group"<%= isClone ? " aria-hidden=\"true\"" : "" %>>
                        <% for (int i = 0; i < a1Cards.length; i++) {
                            boolean isActive = (i == 0);
                        %>
                        <article data-a1-card-idx="<%= i %>"
                                 class="flex w-[205px] shrink-0 flex-col justify-between rounded-xl border <%= isActive ? "border-[#0C66E4] shadow-sm" : "border-[#DFE1E6]" %> bg-white p-3 transition-colors duration-200 hover:border-[#0C66E4] sm:w-[245px] sm:p-3.5 md:w-[255px]">
                            <div>
                                <button type="button"
                                        data-load-stage-idx="<%= i %>"
                                        aria-label="<%= a1Cards[i][0] %>"
                                        <%= isClone ? "tabindex=\"-1\"" : "" %>
                                        class="block aspect-[4/5] w-full overflow-hidden rounded-lg border border-[#DFE1E6] bg-[#F7F8F9] text-left cursor-pointer">
                                    <img src="<%= a1Cards[i][2] %>"
                                         alt="<%= a1Cards[i][0] %> - A1.Gallery"
                                         loading="lazy"
                                         class="h-full w-full object-cover object-top">
                                </button>
                                <h3 class="mt-3 text-sm font-bold text-[#172B4D] sm:mt-3.5"><%= a1Cards[i][0] %></h3>
                                <p data-a1-card-tag="<%= i %>" class="mt-0.5 text-xs text-[#44546F]"><%= a1Cards[i][1] %></p>
                            </div>
                            <div class="mt-3 border-t border-[#DFE1E6] pt-2.5">
                                <button type="button"
                                        data-load-stage-idx="<%= i %>"
                                        data-a1-card-action="<%= i %>"
                                        <%= isClone ? "tabindex=\"-1\"" : "" %>
                                        class="w-full cursor-pointer text-left text-xs font-semibold <%= isActive ? "text-[#107E3E]" : "text-[#0C66E4]" %> transition-colors duration-200 hover:text-[#0055CC]">
                                    <%= isActive ? "Đang xem trong khung" : "Xem thử trong khung" %>
                                </button>
                            </div>
                        </article>
                        <% } %>
                    </div>
                    <% } %>
                </div>
            </div>
        </div>
    </section>

    <!-- Section 03: Open Process + Turnkey Pricing (#F7F8F9) -->
    <section id="chapter-4" class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-16 sm:py-24 md:py-32">
        <div class="mx-auto max-w-6xl px-4 sm:px-6">
            <div class="mb-10 sm:mb-12 max-w-2xl">
                <p data-i18n="ch4.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                    05 - QUY TRÌNH VÀ BẢNG GIÁ
                </p>
                <h2 data-i18n="ch4.title" class="mt-3 text-2xl font-bold tracking-[-0.03em] text-[#172B4D] sm:text-3xl md:text-4xl">
                    Làm gọn qua 4 bước, chi phí rõ ràng ngay từ đầu.
                </h2>
            </div>

            <!-- Open 4-Step Editorial Hairline Strip -->
            <div class="grid gap-6 border-t border-[#DFE1E6] pt-8 sm:gap-8 sm:pt-10 md:grid-cols-2 lg:grid-cols-4">
                <article class="scroll-card">
                    <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">01</span>
                    <h3 data-i18n="process.s1.title" class="mt-2.5 sm:mt-3 text-base font-bold text-[#172B4D]">01 - Chốt thông điệp bán hàng</h3>
                    <p data-i18n="process.s1.desc" class="mt-2 text-sm leading-relaxed text-[#44546F]">
                        Tìm ra điểm đắt giá nhất của sản phẩm và lời hứa khiến khách muốn liên hệ ngay.
                    </p>
                </article>

                <article class="scroll-card">
                    <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">02</span>
                    <h3 data-i18n="process.s2.title" class="mt-2.5 sm:mt-3 text-base font-bold text-[#172B4D]">02 - Thiết kế giao diện riêng</h3>
                    <p data-i18n="process.s2.desc" class="mt-2 text-sm leading-relaxed text-[#44546F]">
                        Dựng bố cục, phông chữ và hình ảnh mang bản sắc riêng của thương hiệu bạn.
                    </p>
                </article>

                <article class="scroll-card">
                    <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">03</span>
                    <h3 data-i18n="process.s3.title" class="mt-2.5 sm:mt-3 text-base font-bold text-[#172B4D]">03 - Nối Zalo, Telegram và lọc số ảo</h3>
                    <p data-i18n="process.s3.desc" class="mt-2 text-sm leading-relaxed text-[#44546F]">
                        Tích hợp kiểm tra số điện thoại Việt Nam, chặn đơn rác và báo khách về đội Sale.
                    </p>
                </article>

                <article class="scroll-card">
                    <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">04</span>
                    <h3 data-i18n="process.s4.title" class="mt-2.5 sm:mt-3 text-base font-bold text-[#172B4D]">04 - Nghiệm thu và chạy quảng cáo</h3>
                    <p data-i18n="process.s4.desc" class="mt-2 text-sm leading-relaxed text-[#44546F]">
                        Gắn sẵn mã theo dõi chiến dịch, kiểm tra thực tế trên điện thoại và bàn giao từ A - Z.
                    </p>
                </article>
            </div>

            <!-- Turnkey Design Pricing -->
            <div id="pricing" class="pt-16 sm:pt-20 md:pt-24">
                <div class="mb-8 sm:mb-12 max-w-2xl">
                    <p data-i18n="pricing.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                        BẢNG GIÁ THIẾT KẾ TRỌN GÓI
                    </p>
                    <h2 data-i18n="pricing.title" class="mt-3 text-2xl font-bold tracking-[-0.03em] text-[#172B4D] sm:text-3xl">
                        Chi phí một lần, sở hữu lâu dài.
                    </h2>
                    <p data-i18n="pricing.subtitle" class="mt-2 text-sm text-[#44546F]">
                        Chọn gói phù hợp để điền nhanh xuống mục liên hệ bên dưới.
                    </p>
                </div>

                <div id="pricing-cards-grid" class="grid gap-5 sm:gap-6 lg:grid-cols-3">
                    <%
                        for (int idx = 0; idx < designPackages.size(); idx++) {
                            Map<String, Object> pkg = designPackages.get(idx);
                            long pkgId = ((Number) pkg.get("id")).longValue();
                            String nameVi = PricingPackageService.escapeHtml(pkg.get("nameVi"));
                            String badgeVi = PricingPackageService.escapeHtml(pkg.get("badgeVi"));
                            String timeVi = PricingPackageService.escapeHtml(pkg.get("deliveryTimeVi"));
                            String descVi = PricingPackageService.escapeHtml(pkg.get("descriptionVi"));
                            long priceVnd = ((Number) pkg.get("priceVnd")).longValue();
                            String formattedPrice = PricingPackageService.formatVnd(priceVnd, true);
                            boolean isFeatured = Boolean.TRUE.equals(pkg.get("isFeatured"));
                            @SuppressWarnings("unchecked")
                            List<String> featsVi = (List<String>) pkg.get("featuresVi");
                            if (featsVi == null) {
                                featsVi = Collections.emptyList();
                            }
                            String selectPlanVal = nameVi + " (" + formattedPrice + ")";
                    %>
                    <article data-pkg-card-id="<%= pkgId %>"
                             class="scroll-card <%= isFeatured ? "relative shadow-[0_12px_32px_rgba(12,102,228,0.06)]" : "border border-[#DFE1E6]" %> flex flex-col justify-between rounded-2xl bg-white p-6 sm:p-8">
                        <% if (isFeatured) { %>
                        <svg class="pointer-events-none absolute inset-0 h-full w-full" preserveAspectRatio="none" aria-hidden="true">
                            <rect class="dashed-marquee-rect" x="1" y="1" width="99%" height="99%" rx="16" fill="none" stroke="#0C66E4" stroke-width="1.6"/>
                        </svg>
                        <% } %>
                        <div>
                            <div class="flex items-baseline justify-between gap-2">
                                <h3 data-pkg-field="name" class="text-lg font-bold text-[#172B4D]"><%= nameVi %></h3>
                                <% if (!badgeVi.isEmpty()) { %>
                                <span data-pkg-field="badge" class="text-xs font-semibold text-[#0C66E4]"><%= badgeVi %></span>
                                <% } else if (!timeVi.isEmpty()) { %>
                                <span data-pkg-field="time" class="text-xs font-medium text-[#44546F]"><%= timeVi %></span>
                                <% } %>
                            </div>
                            <div class="mt-4 sm:mt-5 flex items-baseline gap-2.5">
                                <span data-pkg-field="price" class="text-3xl font-extrabold tracking-[-0.03em] tabular-nums <%= isFeatured ? "text-[#0C66E4]" : "text-[#172B4D]" %>"><%= formattedPrice %></span>
                                <% if (!badgeVi.isEmpty() && !timeVi.isEmpty()) { %>
                                <span data-pkg-field="time" class="text-xs font-medium text-[#44546F]"><%= timeVi %></span>
                                <% } %>
                            </div>
                            <% if (!descVi.isEmpty()) { %>
                            <p data-pkg-field="desc" class="mt-2 text-sm text-[#44546F]"><%= descVi %></p>
                            <% } %>
                            <ul data-pkg-field="features" class="mt-5 sm:mt-6 space-y-2.5 sm:space-y-3 border-t border-[#DFE1E6] pt-5 text-sm text-[#172B4D]">
                                <% for (int f = 0; f < featsVi.size(); f++) { %>
                                <li class="flex items-start gap-2.5"><span class="mt-[7px] h-1.5 w-1.5 shrink-0 rounded-full bg-[#0C66E4]/75" aria-hidden="true"></span><span><%= PricingPackageService.escapeHtml(featsVi.get(f)) %></span></li>
                                <% } %>
                            </ul>
                        </div>
                        <button type="button"
                                data-pkg-field="btn"
                                data-select-plan="<%= selectPlanVal %>"
                                class="mt-7 sm:mt-8 min-h-[48px] w-full rounded-full <%= isFeatured ? "bg-[#0C66E4] text-white hover:bg-[#0055CC]" : "border border-[#DFE1E6] bg-white text-[#172B4D] hover:border-[#0C66E4] hover:text-[#0C66E4]" %> px-5 py-3 text-sm font-semibold transition-colors duration-200">
                            Chọn <%= nameVi %>
                        </button>
                    </article>
                    <% } %>
                </div>
            </div>
        </div>
    </section>

    <!-- Section 04: Care Plans (#FFFFFF + .bg-stitch-dots) -->
    <section id="care-plans" class="relative overflow-hidden border-t border-[#DFE1E6] bg-[#FFFFFF] py-16 sm:py-24 md:py-28">
        <div class="bg-stitch-dots pointer-events-none absolute inset-0" aria-hidden="true"></div>

        <div class="relative mx-auto max-w-6xl px-4 sm:px-6">
            <div class="mx-auto mb-8 sm:mb-10 max-w-2xl text-center">
                <p data-i18n="care.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                    06 - CHĂM SÓC &amp; VẬN HÀNH SAU BÀN GIAO
                </p>
                <h2 data-i18n="care.title" class="mt-3 text-2xl font-bold tracking-[-0.03em] text-[#172B4D] sm:text-3xl md:text-4xl">
                    Bạn tập trung bán hàng, kỹ thuật để chúng tôi lo.
                </h2>
                <p data-i18n="care.freeNote" class="mt-3 text-sm font-medium text-[#0C66E4]">
                    Miễn phí tháng đầu Gói An Tâm, hoặc trừ thẳng 490.000đ khi chọn gói cao hơn.
                </p>
            </div>

            <div class="mb-9 sm:mb-12 flex justify-center">
                <div id="care-billing-toggle"
                     class="inline-flex items-center rounded-full border border-[#DFE1E6] bg-[#F7F8F9] p-1"
                     role="group"
                     aria-label="Chu kỳ thanh toán">
                    <button type="button"
                            data-care-cycle="monthly"
                            data-i18n="care.monthly"
                            aria-pressed="true"
                            class="rounded-full bg-white px-4 py-2 text-xs font-semibold text-[#0C66E4] transition-colors duration-200 sm:px-5">
                        Theo Tháng
                    </button>
                    <button type="button"
                            data-care-cycle="yearly"
                            data-i18n="care.yearly"
                            aria-pressed="false"
                            class="rounded-full px-4 py-2 text-xs font-medium text-[#44546F] transition-colors duration-200 sm:px-5">
                        Theo Năm -20%
                    </button>
                </div>
            </div>

            <div id="care-cards-grid" class="grid gap-5 sm:gap-6 lg:grid-cols-3">
                <%
                    for (int idx = 0; idx < carePackages.size(); idx++) {
                        Map<String, Object> pkg = carePackages.get(idx);
                        long pkgId = ((Number) pkg.get("id")).longValue();
                        String nameVi = PricingPackageService.escapeHtml(pkg.get("nameVi"));
                        String nameEn = PricingPackageService.escapeHtml(pkg.get("nameEn"));
                        String badgeVi = PricingPackageService.escapeHtml(pkg.get("badgeVi"));
                        String timeVi = PricingPackageService.escapeHtml(pkg.get("deliveryTimeVi"));
                        String descVi = PricingPackageService.escapeHtml(pkg.get("descriptionVi"));
                        long monthlyVnd = ((Number) pkg.get("priceVnd")).longValue();
                        Object yearlyObj = pkg.get("yearlyPriceVnd");
                        long yearlyVnd = (yearlyObj instanceof Number) ? ((Number) yearlyObj).longValue() : monthlyVnd;
                        String monthlyFormatted = PricingPackageService.formatVnd(monthlyVnd, true);
                        String yearlyFormatted = PricingPackageService.formatVnd(yearlyVnd, true);
                        boolean isFeatured = Boolean.TRUE.equals(pkg.get("isFeatured"));
                        @SuppressWarnings("unchecked")
                        List<String> featsVi = (List<String>) pkg.get("featuresVi");
                        if (featsVi == null) {
                            featsVi = Collections.emptyList();
                        }
                %>
                <article data-pkg-card-id="<%= pkgId %>"
                         class="scroll-card <%= isFeatured ? "relative bg-white shadow-[0_12px_32px_rgba(12,102,228,0.06)]" : "border border-[#DFE1E6] bg-white/95" %> flex flex-col justify-between rounded-2xl p-6 sm:p-8">
                    <% if (isFeatured) { %>
                    <svg class="pointer-events-none absolute inset-0 h-full w-full" preserveAspectRatio="none" aria-hidden="true">
                        <rect class="dashed-marquee-rect" x="1" y="1" width="99%" height="99%" rx="16" fill="none" stroke="#0C66E4" stroke-width="1.6"/>
                    </svg>
                    <% } %>
                    <div>
                        <div class="flex items-baseline justify-between gap-2">
                            <h3 data-pkg-field="name" class="text-lg font-bold text-[#172B4D]"><%= nameVi %></h3>
                            <% if (!badgeVi.isEmpty()) { %>
                            <span data-pkg-field="badge" class="text-xs font-semibold text-[#0C66E4]"><%= badgeVi %></span>
                            <% } %>
                        </div>
                        <div class="mt-4 sm:mt-5 flex items-baseline gap-1">
                            <span class="care-price-value text-3xl font-extrabold tracking-[-0.03em] tabular-nums <%= isFeatured ? "text-[#0C66E4]" : "text-[#172B4D]" %>"
                                  data-monthly="<%= monthlyVnd %>"
                                  data-yearly="<%= yearlyVnd %>"
                                  data-current-price="<%= monthlyVnd %>"><%= monthlyFormatted %></span>
                            <span data-i18n="care.perMonth" class="text-sm font-medium text-[#44546F]">/tháng</span>
                        </div>
                        <p data-care-cycle-note data-i18n="care.monthlyNote" class="mt-1 text-xs text-[#44546F]">
                            Đóng linh hoạt từng tháng
                        </p>
                        <% if (!timeVi.isEmpty()) { %>
                        <p data-pkg-field="time" class="mt-2.5 inline-flex items-center rounded-md bg-[#E9F2FF] px-2.5 py-1 text-xs font-medium text-[#0C66E4]"><%= timeVi %></p>
                        <% } %>
                        <% if (!descVi.isEmpty()) { %>
                        <p data-pkg-field="desc" class="mt-2.5 text-sm text-[#44546F]"><%= descVi %></p>
                        <% } %>
                        <ul data-pkg-field="features" class="mt-5 sm:mt-6 space-y-2.5 sm:space-y-3 border-t border-[#DFE1E6] pt-5 text-sm text-[#172B4D]">
                            <% for (int f = 0; f < featsVi.size(); f++) { %>
                            <li class="flex items-start gap-2.5"><span class="mt-[7px] h-1.5 w-1.5 shrink-0 rounded-full bg-[#0C66E4]/75" aria-hidden="true"></span><span><%= PricingPackageService.escapeHtml(featsVi.get(f)) %></span></li>
                            <% } %>
                        </ul>
                    </div>
                    <button type="button"
                            data-care-plan
                            data-pkg-field="btn"
                            data-care-name-vi="<%= nameVi %>"
                            data-care-name-en="<%= nameEn %>"
                            data-price-monthly-label="<%= monthlyFormatted %>/tháng"
                            data-price-yearly-label="<%= yearlyFormatted %>/tháng"
                            data-select-plan="<%= nameVi %>"
                            class="mt-7 sm:mt-8 min-h-[48px] w-full rounded-full <%= isFeatured ? "bg-[#0C66E4] text-white hover:bg-[#0055CC]" : "border border-[#DFE1E6] bg-white text-[#172B4D] hover:border-[#0C66E4] hover:text-[#0C66E4]" %> px-5 py-3 text-sm font-semibold transition-colors duration-200">
                        Chọn <%= nameVi %>
                    </button>
                </article>
                <% } %>
            </div>
        </div>
    </section>

    <!-- Section 05: Candid Client Feedback (#F7F8F9) -->
    <section id="client-feedback" class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-16 sm:py-24 md:py-28">
        <div class="mx-auto max-w-6xl px-4 sm:px-6">
            <div class="mb-9 sm:mb-12 max-w-3xl">
                <p data-i18n="fb.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                    07 - KHÁCH HÀNG NHẮN GÌ
                </p>
                <h2 data-i18n="fb.title" class="mt-3 text-2xl font-bold leading-tight tracking-[-0.03em] text-[#172B4D] sm:text-3xl md:text-4xl">
                    Chuyện thật sau khi lên trang, trích lại từ tin nhắn của khách.
                </h2>
                <p data-i18n="fb.subtitle" class="mt-3 text-[15px] leading-relaxed text-[#44546F] sm:text-base">
                    Không có câu khen hoa mỹ hay số liệu phóng đại, chỉ là vài dòng trao đổi đời thường sau khi các anh chị nhận trang và bắt đầu chạy quảng cáo.
                </p>
            </div>

            <div class="columns-1 gap-4 space-y-4 sm:gap-5 sm:space-y-5 md:columns-2 lg:columns-3">
                <article class="break-inside-avoid scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-5 sm:p-6">
                    <div class="flex flex-wrap items-center justify-between gap-2">
                        <span data-i18n="fb.f1.meta" class="rounded-full border border-[#DFE1E6] bg-[#F7F8F9] px-2.5 py-1 text-[11px] font-medium text-[#44546F]">
                            Qua Zalo · sau 10 ngày chạy Ads
                        </span>
                        <span class="text-[11px] font-semibold text-[#0C66E4]">Studio Growth</span>
                    </div>
                    <p data-i18n="fb.f1.quote" class="mt-4 text-sm leading-relaxed text-[#172B4D]">
                        “Hôm nay bên anh mới để ý, từ bữa đổi sang trang mới khách để lại số ít bị mấy số linh tinh hẳn. Mấy bạn lễ tân thích nhất cái vụ khách vừa điền là Zalo nổ liền, gọi lại luôn nên đỡ bị khách quên như hồi trước cứ cuối ngày mới xuất file.”
                    </p>
                    <div class="mt-5 flex items-center gap-3 border-t border-[#DFE1E6] pt-4">
                        <span class="inline-flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-[#E9F2FF] text-xs font-bold text-[#0C66E4]">H</span>
                        <div>
                            <p data-i18n="fb.f1.name" class="text-sm font-bold text-[#172B4D]">Anh Hưng</p>
                            <p data-i18n="fb.f1.role" class="text-xs text-[#44546F]">Phòng khám Nha khoa (Cầu Giấy)</p>
                        </div>
                    </div>
                </article>

                <article class="break-inside-avoid scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-5 sm:p-6">
                    <div class="flex flex-wrap items-center justify-between gap-2">
                        <span data-i18n="fb.f2.meta" class="rounded-full border border-[#DFE1E6] bg-[#F7F8F9] px-2.5 py-1 text-[11px] font-medium text-[#44546F]">
                            Gửi sau buổi nghiệm thu
                        </span>
                        <span class="text-[11px] font-semibold text-[#0C66E4]">Studio Start</span>
                    </div>
                    <p data-i18n="fb.f2.quote" class="mt-4 text-sm leading-relaxed text-[#172B4D]">
                        “Thật ra lúc đầu chị hơi ngại làm riêng vì sợ lâu với đắt hơn mấy bên kéo thả, mà chốt lại làm xong nhìn trên điện thoại ưng thật em ạ. Nhìn nó nhẹ nhàng đúng kiểu phòng tập của chị, không bị sến hay chữ nhảy loạn lên. Mấy chị khách vào đặt lịch thử khen trang dễ nhìn.”
                    </p>
                    <div class="mt-5 flex items-center gap-3 border-t border-[#DFE1E6] pt-4">
                        <span class="inline-flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-[#F7F8F9] border border-[#DFE1E6] text-xs font-bold text-[#172B4D]">T</span>
                        <div>
                            <p data-i18n="fb.f2.name" class="text-sm font-bold text-[#172B4D]">Chị Trang</p>
                            <p data-i18n="fb.f2.role" class="text-xs text-[#44546F]">Tiệm Pilates (Tây Hồ)</p>
                        </div>
                    </div>
                </article>

                <article class="break-inside-avoid scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-5 sm:p-6">
                    <div class="flex flex-wrap items-center justify-between gap-2">
                        <span data-i18n="fb.f3.meta" class="rounded-full border border-[#DFE1E6] bg-[#F7F8F9] px-2.5 py-1 text-[11px] font-medium text-[#44546F]">
                            Nhóm Telegram · cuối tháng đầu
                        </span>
                        <span class="text-[11px] font-semibold text-[#0C66E4]">Studio Growth</span>
                    </div>
                    <p data-i18n="fb.f3.quote" class="mt-4 text-sm leading-relaxed text-[#172B4D]">
                        “Cái ghi nguồn chiến dịch ok phết ông ạ. Trước chạy 3 nhóm quảng cáo lẫn lộn chẳng biết khách gọi từ bài nào, giờ cứ ting tin nhắn Telegram là hiện luôn tên chiến dịch, tối về tắt mấy nhóm đốt tiền dễ hơn nhiều.”
                    </p>
                    <div class="mt-5 flex items-center gap-3 border-t border-[#DFE1E6] pt-4">
                        <span class="inline-flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-[#E9F2FF] text-xs font-bold text-[#0C66E4]">K</span>
                        <div>
                            <p data-i18n="fb.f3.name" class="text-sm font-bold text-[#172B4D]">Minh Khôi</p>
                            <p data-i18n="fb.f3.role" class="text-xs text-[#44546F]">Chạy Ads BĐS khu Đông</p>
                        </div>
                    </div>
                </article>

                <article class="break-inside-avoid scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-5 sm:p-6">
                    <div class="flex flex-wrap items-center justify-between gap-2">
                        <span data-i18n="fb.f4.meta" class="rounded-full border border-[#DFE1E6] bg-[#F7F8F9] px-2.5 py-1 text-[11px] font-medium text-[#44546F]">
                            Nhắn Zalo · tuần thứ 3
                        </span>
                        <span class="text-[11px] font-semibold text-[#0C66E4]">Gói Đồng Hành</span>
                    </div>
                    <p data-i18n="fb.f4.quote" class="mt-4 text-sm leading-relaxed text-[#172B4D]">
                        “Em ơi nay chị muốn đổi lại chương trình ưu đãi tháng mới với thêm 2 tấm ảnh mới chụp, gửi qua đây em sửa giúp chị nhé. Công nhận có gói chăm sóc đỡ đau đầu hẳn, chị không rành máy tính nên cứ nhắn là có người xử lý liền trong buổi.”
                    </p>
                    <div class="mt-5 flex items-center gap-3 border-t border-[#DFE1E6] pt-4">
                        <span class="inline-flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-[#F7F8F9] border border-[#DFE1E6] text-xs font-bold text-[#172B4D]">D</span>
                        <div>
                            <p data-i18n="fb.f4.name" class="text-sm font-bold text-[#172B4D]">Chị Duyên</p>
                            <p data-i18n="fb.f4.role" class="text-xs text-[#44546F]">Spa chăm sóc da (Quận 3)</p>
                        </div>
                    </div>
                </article>

                <article class="break-inside-avoid scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-5 sm:p-6">
                    <div class="flex flex-wrap items-center justify-between gap-2">
                        <span data-i18n="fb.f5.meta" class="rounded-full border border-[#DFE1E6] bg-[#F7F8F9] px-2.5 py-1 text-[11px] font-medium text-[#44546F]">
                            Sau đợt mở bán vé
                        </span>
                        <span class="text-[11px] font-semibold text-[#0C66E4]">Studio Start</span>
                    </div>
                    <p data-i18n="fb.f5.quote" class="mt-4 text-sm leading-relaxed text-[#172B4D]">
                        “Hôm trước mở bán vé sợ đông người bấm vào điện thoại load chậm, may mà chạy mượt từ đầu tới cuối. Form gọn nên tỷ lệ người điền hết cao hơn đợt trước mình tự kéo trang. Đợt sau làm khóa mới anh lại nhờ làm thêm 1 trang nữa nhé.”
                    </p>
                    <div class="mt-5 flex items-center gap-3 border-t border-[#DFE1E6] pt-4">
                        <span class="inline-flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-[#E9F2FF] text-xs font-bold text-[#0C66E4]">Đ</span>
                        <div>
                            <p data-i18n="fb.f5.name" class="text-sm font-bold text-[#172B4D]">Anh Đức</p>
                            <p data-i18n="fb.f5.role" class="text-xs text-[#44546F]">Workshop tài chính cá nhân</p>
                        </div>
                    </div>
                </article>

                <article class="break-inside-avoid scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-5 sm:p-6">
                    <div class="flex flex-wrap items-center justify-between gap-2">
                        <span data-i18n="fb.f6.meta" class="rounded-full border border-[#DFE1E6] bg-[#F7F8F9] px-2.5 py-1 text-[11px] font-medium text-[#44546F]">
                            Qua Zalo · sau 1 tháng
                        </span>
                        <span class="text-[11px] font-semibold text-[#0C66E4]">Studio Signature</span>
                    </div>
                    <p data-i18n="fb.f6.quote" class="mt-4 text-sm leading-relaxed text-[#172B4D]">
                        “Điểm chị đánh giá cao nhất là lúc góp ý sửa chữ sửa màu em làm kỹ, không bị khó chịu khi chị đổi đi đổi lại mấy chỗ tiêu đề. Giao diện nhìn đàng hoàng nên phụ huynh với học viên đi làm vào xem cũng tin tưởng hơn.”
                    </p>
                    <div class="mt-5 flex items-center gap-3 border-t border-[#DFE1E6] pt-4">
                        <span class="inline-flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-[#F7F8F9] border border-[#DFE1E6] text-xs font-bold text-[#172B4D]">L</span>
                        <div>
                            <p data-i18n="fb.f6.name" class="text-sm font-bold text-[#172B4D]">Chị Lan Anh</p>
                            <p data-i18n="fb.f6.role" class="text-xs text-[#44546F]">Trung tâm IELTS người đi làm</p>
                        </div>
                    </div>
                </article>
            </div>

            <p data-i18n="fb.footnote" class="mt-6 sm:mt-8 text-xs text-[#44546F]">
                Trích lại từ tin nhắn Zalo và nhóm trao đổi dự án (đã xin phép khách hàng ẩn thông tin cá nhân).
            </p>
        </div>
    </section>

    <!-- Section 06: Clean Hairline FAQ (#FFFFFF) -->
    <section id="faq" class="border-t border-[#DFE1E6] bg-[#FFFFFF] py-16 sm:py-24 md:py-28">
        <div class="mx-auto max-w-3xl px-4 sm:px-6">
            <div class="mb-8 sm:mb-10">
                <p data-i18n="faq.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                    08 - HỎI ĐÁP
                </p>
                <h2 data-i18n="faq.title" class="mt-3 text-2xl font-bold tracking-[-0.03em] text-[#172B4D] sm:text-3xl md:text-4xl">
                    Câu hỏi thường gặp khi thiết kế Landing Page.
                </h2>
            </div>

            <div class="divide-y divide-[#DFE1E6] border-b border-t border-[#DFE1E6]">
                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="true"
                                class="flex w-full items-center justify-between gap-4 py-4 sm:py-5 text-left text-[15px] sm:text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q1">Thiết kế Landing Page tại landingstudio. khác gì với tự làm bằng công cụ kéo thả?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#0C66E4] rotate-45 transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="pb-5 pr-2 sm:pr-8 text-sm leading-relaxed text-[#44546F]">
                        <p data-i18n="faq.a1">Giao diện được thiết kế riêng theo đúng nhận diện thương hiệu của bạn nên không bị trùng lặp. Ngoài ra trang được tích hợp sẵn bộ lọc số điện thoại ảo và hệ thống báo khách về Zalo, Telegram mà bạn không cần trả thêm tiền thuê nhiều ứng dụng rời rạc.</p>
                    </div>
                </article>

                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 py-4 sm:py-5 text-left text-[15px] sm:text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q2">Tính năng lọc số ảo và báo khách về Zalo, Telegram hoạt động ra sao?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden pb-5 pr-2 sm:pr-8 text-sm leading-relaxed text-[#44546F]">
                        <p data-i18n="faq.a2">Khi khách bấm gửi, hệ thống kiểm tra đúng đầu số di động Việt Nam và chặn các lượt spam tự động. Đơn hợp lệ sẽ được lưu lại kèm tên chiến dịch quảng cáo và gửi tin nhắn ngay tới Zalo của bạn hoặc nhóm Telegram cho đội Sale gọi chốt.</p>
                    </div>
                </article>

                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 py-4 sm:py-5 text-left text-[15px] sm:text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q3">Thời gian hoàn thành một Landing Page là bao lâu?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden pb-5 pr-2 sm:pr-8 text-sm leading-relaxed text-[#44546F]">
                        <p data-i18n="faq.a3">Tùy theo gói bạn chọn, thời gian thiết kế và kết nối hệ thống từ 3 đến 7 ngày làm việc kể từ lúc hai bên chốt thông điệp và hình ảnh sản phẩm.</p>
                    </div>
                </article>

                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 py-4 sm:py-5 text-left text-[15px] sm:text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q4">Sau này tôi muốn thay chữ hay cập nhật khuyến mãi thì làm thế nào?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden pb-5 pr-2 sm:pr-8 text-sm leading-relaxed text-[#44546F]">
                        <p data-i18n="faq.a4">Bạn sẽ nhận hướng dẫn đầy đủ để tự thay đổi nội dung cơ bản, hoặc chỉ cần nhắn qua Zalo trong thời gian bảo hành hay gói chăm sóc để đội ngũ hỗ trợ cập nhật giúp bạn.</p>
                    </div>
                </article>

                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 py-4 sm:py-5 text-left text-[15px] sm:text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q5">Chi phí thiết kế trọn gói đã bao gồm gắn mã đo lường quảng cáo chưa?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden pb-5 pr-2 sm:pr-8 text-sm leading-relaxed text-[#44546F]">
                        <p data-i18n="faq.a5">Đã bao gồm đầy đủ. Chúng tôi hỗ trợ gắn mã theo dõi chuyển đổi cho Facebook, Google, TikTok và tối ưu các thẻ tiêu đề chuẩn SEO trước khi bàn giao.</p>
                    </div>
                </article>

                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 py-4 sm:py-5 text-left text-[15px] sm:text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q6">Landing Page thường dùng đường dẫn (tên miền) như thế nào?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden pb-5 pr-2 sm:pr-8 text-sm leading-relaxed text-[#44546F]">
                        <p data-i18n="faq.a6">Bạn có thể gắn trực tiếp lên tên miền chính (vd: thuonghieu.vn), tên miền phụ cho từng chiến dịch (vd: uudai.thuonghieu.vn), hoặc thư mục con trên website sẵn có (vd: thuonghieu.vn/uu-dai). Đội kỹ thuật sẽ cấu hình sẵn cho bạn.</p>
                    </div>
                </article>
            </div>
        </div>
    </section>

    <!-- Section 07: Contact Split & Dashed Blueprint Form (#F7F8F9) -->
    <section id="register-form" class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-16 sm:py-24 md:py-32">
        <div class="mx-auto grid max-w-6xl items-start gap-8 px-4 sm:gap-12 sm:px-6 lg:grid-cols-12">
            <div class="lg:col-span-5">
                <p data-i18n="form.eyebrow" class="text-[11px] font-semibold uppercase tracking-[0.18em] text-[#0C66E4]">
                    09 - LIÊN HỆ
                </p>
                <h2 data-i18n="form.title" class="mt-3 text-2xl font-bold leading-tight tracking-[-0.03em] text-[#172B4D] sm:text-3xl md:text-4xl">
                    Chốt loại Landing Page phù hợp cho chiến dịch tiếp theo của bạn.
                </h2>
                <p data-i18n="form.subtitle" class="mt-3 sm:mt-4 text-[15px] sm:text-base leading-relaxed text-[#44546F]">
                    Để lại số điện thoại, mình sẽ nhắn Zalo hoặc gọi trao đổi trực tiếp phương án thiết kế và báo giá chi tiết.
                </p>
            </div>

            <div class="lg:col-span-7">
                <div class="canvas-dashed-frame rounded-2xl bg-white p-5 sm:p-8 md:p-10">
                    <form id="lead-capture-form"
                          data-endpoint="${pageContext.request.contextPath}/api/v1/leads"
                          data-client-key="sk_live_3bbf22e8c9cee5645bc466c5"
                          data-theme="light"
                          class="space-y-4 sm:space-y-5"
                          novalidate>
                        <div class="hidden" aria-hidden="true">
                            <label for="website_url">Website URL</label>
                            <input type="text" id="website_url" name="website_url" tabindex="-1" autocomplete="off">
                        </div>

                        <div>
                            <label for="fullName" class="mb-2 block text-sm font-semibold text-[#172B4D]">
                                <span data-i18n="form.nameLabel">Họ và tên</span> <span class="text-rose-500">*</span>
                            </label>
                            <input type="text" id="fullName" name="fullName" required autocomplete="name"
                                   data-i18n-placeholder="form.namePlaceholder"
                                   placeholder="Ví dụ: Nguyễn Văn An"
                                   class="min-h-[48px] w-full rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] px-4 py-3 text-base text-[#172B4D] placeholder-[#44546F]/60 outline-none transition-colors duration-200 focus:border-[#0C66E4] focus:bg-white focus:ring-4 focus:ring-[#0C66E4]/15 sm:text-sm">
                        </div>

                        <div>
                            <label for="phone" class="mb-2 block text-sm font-semibold text-[#172B4D]">
                                <span data-i18n="form.phoneLabel">Số điện thoại</span> <span class="text-rose-500">*</span>
                            </label>
                            <input type="tel" id="phone" name="phone" required inputmode="tel" autocomplete="tel"
                                   data-i18n-placeholder="form.phonePlaceholder"
                                   placeholder="Ví dụ: 0912345678"
                                   class="min-h-[48px] w-full rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] px-4 py-3 text-base tabular-nums text-[#172B4D] placeholder-[#44546F]/60 outline-none transition-colors duration-200 focus:border-[#0C66E4] focus:bg-white focus:ring-4 focus:ring-[#0C66E4]/15 sm:text-sm">
                        </div>

                        <div>
                            <label for="note" class="mb-2 block text-sm font-semibold text-[#172B4D]">
                                <span data-i18n="form.noteLabel">Gói quan tâm hoặc nhu cầu của bạn</span>
                            </label>
                            <textarea id="note" name="note" rows="3"
                                      data-i18n-placeholder="form.notePlaceholder"
                                      placeholder="Ví dụ: Mình muốn thiết kế Landing Page chạy Ads cho nha khoa..."
                                      class="w-full rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] px-4 py-3 text-base text-[#172B4D] placeholder-[#44546F]/60 outline-none transition-colors duration-200 focus:border-[#0C66E4] focus:bg-white focus:ring-4 focus:ring-[#0C66E4]/15 sm:text-sm"></textarea>
                        </div>

                        <button type="submit" id="submit-btn"
                                class="flex min-h-[50px] w-full items-center justify-center rounded-full bg-[#0C66E4] px-6 py-3.5 text-sm font-semibold text-white transition-colors duration-200 hover:bg-[#0055CC] disabled:cursor-not-allowed disabled:opacity-60">
                            <span id="submit-btn-text" data-i18n="form.submit">Gửi yêu cầu tư vấn</span>
                        </button>

                        <div id="form-feedback" class="hidden rounded-xl border px-4 py-3 text-sm" role="status" aria-live="polite"></div>
                    </form>
                </div>
            </div>
        </div>
    </section>
</main>

<!-- Minimalist Footer (#FFFFFF) -->
<footer class="border-t border-[#DFE1E6] bg-[#FFFFFF] px-4 pt-8 pb-[max(2rem,env(safe-area-inset-bottom))] sm:px-6 sm:py-10">
    <div class="mx-auto flex max-w-6xl flex-col items-center justify-between gap-3 text-center sm:flex-row sm:gap-4 sm:text-left">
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

<script>
    window.__LS_PACKAGES__ = <%= packagesJson %>;
</script>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261223"></script>
<script src="${pageContext.request.contextPath}/assets/js/motion-core.js?v=20261223"></script>
</body>
</html>
