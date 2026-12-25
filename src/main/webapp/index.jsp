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
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/tailwind.generated.css?v=20261225-cro">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/landing.css?v=20261225-cro">
    <script src="${pageContext.request.contextPath}/assets/js/ls-tracker.js?v=20261223-pagetypes" data-api-key="sk_live_3bbf22e8c9cee5645bc466c5" defer></script>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/lenis@1.1.18/dist/lenis.css">
    <script src="https://cdn.jsdelivr.net/npm/lenis@1.1.18/dist/lenis.min.js" defer></script>
    <script src="https://cdn.jsdelivr.net/npm/gsap@3.12.7/dist/gsap.min.js" defer></script>
    <script src="https://cdn.jsdelivr.net/npm/gsap@3.12.7/dist/ScrollTrigger.min.js" defer></script>

    <!-- Structured Data: ProfessionalService + FAQPage -->
    <script type="application/ld+json">
    {
      "@context": "https://schema.org",
      "@graph": [
        {
          "@type": "ProfessionalService",
          "name": "landingstudio.",
          "description": "Dịch vụ thiết kế Landing Page làm riêng theo từng ngành, không dùng mẫu kéo thả rập khuôn. Tích hợp lọc số điện thoại ảo, ghi nguồn quảng cáo và báo khách mới ngay về Zalo, Telegram.",
          "url": "https://landingstudio.info.vn/",
          "areaServed": "VN",
          "telephone": "+84968293081",
          "email": "contact@landingstudio.info.vn",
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
              "name": "Thiết kế tại landingstudio. khác gì công cụ kéo thả?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Thiết kế riêng theo thương hiệu, tích hợp sẵn lọc số ảo, báo Zalo/Telegram và trang quản trị khách hàng."
              }
            },
            {
              "@type": "Question",
              "name": "Lọc số ảo và báo Zalo, Telegram hoạt động ra sao?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Tự kiểm tra đầu số Việt Nam, chặn bot ngầm và đẩy đơn hợp lệ kèm nguồn Ads về Zalo/Telegram ngay."
              }
            },
            {
              "@type": "Question",
              "name": "Thời gian làm một Landing Page mất bao lâu?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Từ 3 đến 7 ngày làm việc sau khi chốt nội dung và hình ảnh."
              }
            },
            {
              "@type": "Question",
              "name": "Sau này muốn đổi chữ hay ưu đãi thì làm thế nào?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Bạn nhận hướng dẫn tự sửa cơ bản, hoặc nhắn Zalo để đội ngũ cập nhật trong thời gian bảo hành."
              }
            },
            {
              "@type": "Question",
              "name": "Chi phí trọn gói đã gồm gắn mã quảng cáo chưa?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Rồi. Gồm gắn mã Facebook, Google, TikTok và cấu trúc chuẩn SEO."
              }
            },
            {
              "@type": "Question",
              "name": "Landing Page dùng tên miền như thế nào?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Gắn được trên tên miền chính, tên miền phụ (uudai.tenmien.vn) hoặc thư mục con (tenmien.vn/uu-dai)."
              }
            },
            {
              "@type": "Question",
              "name": "Không mua gói chăm sóc thì trang có bị tắt không?",
              "acceptedAnswer": {
                "@type": "Answer",
                "text": "Không. Bạn sở hữu lâu dài và trang vẫn chạy bình thường."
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
    <div class="mx-auto flex max-w-6xl items-center justify-between gap-3 px-5 py-3 sm:px-6 sm:py-3.5">
        <a href="${pageContext.request.contextPath}/" class="inline-flex shrink-0 items-baseline text-[19px] sm:text-[20px] tracking-[-0.035em] select-none group">
            <span class="font-bold text-[#0C66E4] transition-colors duration-200 group-hover:text-[#0055CC]">landing</span>
            <span class="font-normal text-[#172B4D]">studio.</span>
        </a>

        <nav class="hidden items-center gap-5 lg:gap-7 text-sm font-medium text-[#44546F] md:flex" aria-label="Điều hướng chính">
            <button type="button" onclick="window.lsScrollTo('#what-is-lp')" data-i18n="nav.whatIsLp" class="whitespace-nowrap transition-colors duration-200 hover:text-[#0C66E4]">
                Landing Page là gì?
            </button>
            <button type="button" onclick="window.lsScrollTo('#lp-types')" data-i18n="nav.lpTypes" class="whitespace-nowrap transition-colors duration-200 hover:text-[#0C66E4]">
                3 loại trang
            </button>
            <button type="button" onclick="window.lsScrollTo('#chapter-2')" data-i18n="nav.story" class="whitespace-nowrap transition-colors duration-200 hover:text-[#0C66E4]">
                Khác biệt
            </button>
            <button type="button" onclick="window.lsScrollTo('#pricing')" data-i18n="nav.pricing" class="whitespace-nowrap transition-colors duration-200 hover:text-[#0C66E4]">
                Bảng giá
            </button>
            <button type="button" onclick="window.lsScrollTo('#faq')" data-i18n="nav.faq" class="whitespace-nowrap transition-colors duration-200 hover:text-[#0C66E4]">
                Hỏi đáp
            </button>
        </nav>

        <div class="flex items-center gap-2 sm:gap-3">
            <div class="inline-flex items-center rounded-full border border-[#DFE1E6] bg-[#F7F8F9] p-0.5 sm:p-1" role="group" aria-label="Chuyển đổi ngôn ngữ">
                <button type="button" data-lang-btn="vi"
                        class="min-h-[34px] rounded-full bg-white px-2.5 py-1 text-[11px] sm:min-h-0 sm:px-2.5 sm:text-xs font-semibold text-[#0C66E4] shadow-xs transition-colors duration-200">
                    VI
                </button>
                <button type="button" data-lang-btn="en"
                        class="min-h-[34px] rounded-full px-2.5 py-1 text-[11px] sm:min-h-0 sm:px-2.5 sm:text-xs font-medium text-[#44546F] transition-colors duration-200">
                    EN
                </button>
            </div>

            <button type="button"
                    onclick="window.lsScrollTo('#register-form')"
                    data-i18n="nav.cta"
                    class="hidden md:inline-flex items-center justify-center rounded-full bg-[#0C66E4] px-5 py-2 text-sm font-medium text-white transition-colors duration-200 hover:bg-[#0055CC]">
                Liên hệ
            </button>

            <button type="button"
                    id="mobile-nav-btn"
                    aria-expanded="false"
                    aria-controls="mobile-nav-drawer"
                    aria-label="Mở menu điều hướng"
                    class="inline-flex h-11 w-11 items-center justify-center rounded-lg border border-[#DFE1E6] bg-[#F7F8F9] text-[#172B4D] transition-colors duration-200 hover:border-[#0C66E4] md:hidden">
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
    <div id="mobile-nav-drawer" class="hidden max-h-[calc(100svh-64px)] overflow-y-auto border-t border-[#DFE1E6] bg-white px-4 pb-5 pt-2 shadow-lg md:hidden">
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
                class="mt-3 flex min-h-[48px] w-full items-center justify-center rounded-full bg-[#0C66E4] px-5 py-2.5 text-sm font-semibold text-white transition-colors duration-200 hover:bg-[#0055CC]">
            Nhận tư vấn miễn phí
        </button>
    </div>
</header>

<main>
    <!-- Hero Section (#FFFFFF + .bg-stitch-dots + Full-Hero Collaborative Timelapse) -->
    <section id="hero-section" class="relative flex min-h-[calc(100svh-61px)] flex-col justify-center overflow-hidden bg-[#FFFFFF] py-10 sm:py-14 md:py-16">
        <div class="bg-stitch-dots pointer-events-none absolute inset-0" aria-hidden="true"></div>

        <!-- Full-Hero Collaborative Studio Cursors Stage (4 Corners Entry, Desktop Only) -->
        <div id="hero-cursor-stage" class="pointer-events-none absolute inset-0 z-40 hidden overflow-hidden sm:block" aria-hidden="true">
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

        <div class="relative mx-auto w-full max-w-5xl px-5 sm:px-6">
            <div class="mx-auto max-w-4xl text-center">
                <div>
                    <div id="hero-headline-frame" class="headline-frame">
                        <span class="handle handle-tl" aria-hidden="true"></span>
                        <span class="handle handle-tr" aria-hidden="true"></span>
                        <span class="handle handle-bl" aria-hidden="true"></span>
                        <span class="handle handle-br" aria-hidden="true"></span>
                        <h1 id="hero-title-wrap" class="hero-type-wrap relative mx-auto max-w-[310px] text-[26px] font-bold leading-[1.18] tracking-[-0.03em] text-[#172B4D] sm:max-w-none sm:text-5xl sm:leading-[1.08] sm:tracking-[-0.035em] md:text-[58px]">
                            <span class="hero-type-ghost block">
                                <span class="sm:whitespace-nowrap" data-i18n="hero.titleLine1">Dịch vụ thiết kế Landing Page</span><br class="hidden sm:block"> <span class="sm:whitespace-nowrap" data-i18n="hero.titleLine2">chuyển đổi cao</span>
                            </span>
                            <span id="hero-title-live" class="hero-type-live pointer-events-none absolute inset-0 block" aria-hidden="true"></span>
                        </h1>
                    </div>
                </div>

                <div id="hero-subtitle-frame" class="subtitle-frame mx-auto mt-3 max-w-[290px] sm:mt-5 sm:max-w-xl">
                    <span class="handle handle-tl" aria-hidden="true"></span>
                    <span class="handle handle-tr" aria-hidden="true"></span>
                    <span class="handle handle-bl" aria-hidden="true"></span>
                    <span class="handle handle-br" aria-hidden="true"></span>
                    <p id="hero-subtitle-wrap" class="hero-type-wrap relative text-[14px] leading-relaxed text-[#44546F] sm:text-base">
                        <span class="hero-type-ghost block" data-i18n="hero.subtitle">Tập trung sản phẩm, Tối ưu chuyển đổi.</span>
                        <span id="hero-subtitle-live" class="hero-type-live pointer-events-none absolute inset-0 block" aria-hidden="true"></span>
                    </p>
                </div>

                <div id="hero-cta-group" class="mx-auto mt-6 flex max-w-[280px] flex-col items-stretch justify-center gap-2.5 sm:mt-7 sm:max-w-none sm:flex-row sm:items-center sm:gap-3.5">
                    <div id="hero-cta-primary-wrap" class="cta-drag-wrap w-full sm:w-auto">
                        <span class="handle handle-tl" aria-hidden="true"></span>
                        <span class="handle handle-tr" aria-hidden="true"></span>
                        <span class="handle handle-bl" aria-hidden="true"></span>
                        <span class="handle handle-br" aria-hidden="true"></span>
                        <button type="button"
                                onclick="window.lsScrollTo('#lead-capture-form')"
                                data-i18n="hero.ctaPrimary"
                                class="min-h-[44px] w-full rounded-full bg-[#172B4D] px-5 py-2.5 text-[13px] font-medium text-white transition-colors duration-200 hover:bg-[#0C66E4] sm:min-h-[46px] sm:w-auto sm:px-6 sm:py-3 sm:text-[13.5px]">
                            Nhận tư vấn miễn phí
                        </button>
                    </div>
                    <div id="hero-cta-secondary-wrap" class="cta-drag-wrap w-full sm:w-auto">
                        <span class="handle handle-tl" aria-hidden="true"></span>
                        <span class="handle handle-tr" aria-hidden="true"></span>
                        <span class="handle handle-bl" aria-hidden="true"></span>
                        <span class="handle handle-br" aria-hidden="true"></span>
                        <button type="button"
                                onclick="window.lsScrollTo('#what-is-lp')"
                                data-i18n="hero.ctaSecondary"
                                class="min-h-[42px] w-full rounded-full border border-[#DFE1E6] bg-white px-5 py-2 text-[13px] font-medium text-[#172B4D] transition-colors duration-200 hover:border-[#172B4D] sm:min-h-[46px] sm:w-auto sm:px-6 sm:py-3 sm:text-[13.5px]">
                            Landing Page là gì?
                        </button>
                    </div>
                </div>
            </div>

            <!-- Automated Studio Timelapse Blueprint Artboard -->
            <div class="mx-auto mt-8 max-w-4xl sm:mt-12">
                <div id="hero-artboard"
                     class="relative flex flex-col gap-2.5 p-3 w-full overflow-hidden rounded-2xl border border-dashed border-[#CBD5E1] bg-white/75 backdrop-blur-[2px] sm:block sm:h-[250px] sm:p-0">

                    <!-- Smart Alignment Guides -->
                    <div id="guide-h" class="snap-guide snap-guide-h" aria-hidden="true"></div>
                    <div id="guide-v" class="snap-guide snap-guide-v" aria-hidden="true"></div>

                    <!-- Dynamic SVG Connectors -->
                    <svg id="board-wires" class="pointer-events-none absolute inset-0 z-10 hidden h-full w-full sm:block" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
                        <defs>
                            <marker id="arrow-tool" viewBox="0 0 10 10" refX="7" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
                                <path d="M 1 2 L 8 5 L 1 8" fill="none" stroke="#0C66E4" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" />
                            </marker>
                        </defs>
                        <path id="wire-1-2" fill="none" stroke="#94A3B8" stroke-width="1.25" class="flow-dash" marker-end="url(#arrow-tool)" />
                        <path id="wire-2-3" fill="none" stroke="#0C66E4" stroke-width="1.25" class="flow-dash" marker-end="url(#arrow-tool)" />
                    </svg>

                    <!-- Node 01 -->
                    <div id="node-1" class="studio-node z-20 flex w-full items-center gap-2.5 rounded-xl border border-[#DFE1E6] bg-white px-3.5 py-2.5 shadow-sm sm:block sm:w-[196px] sm:p-4" data-node="1">
                        <span class="handle handle-tl" aria-hidden="true"></span>
                        <span class="handle handle-tr" aria-hidden="true"></span>
                        <span class="handle handle-bl" aria-hidden="true"></span>
                        <span class="handle handle-br" aria-hidden="true"></span>
                        <span class="shrink-0 font-mono text-[10px] text-[#64748B] sm:mb-1 sm:block">01</span>
                        <p class="text-[13px] font-semibold leading-snug text-[#172B4D] sm:text-[14px]" data-i18n="board.n1">Đúng 1 mục tiêu</p>
                        <div class="mt-2.5 hidden gap-1.5 sm:flex" aria-hidden="true">
                            <span class="h-1 w-8 rounded-full bg-slate-200"></span>
                            <span class="h-1 w-4 rounded-full bg-slate-100"></span>
                        </div>
                    </div>

                    <!-- Node 02 (Active Selected Frame + Live Typing Copy) -->
                    <div id="node-2" class="studio-node is-selected z-20 flex w-full items-center gap-2.5 rounded-xl border border-dashed border-[#0C66E4] bg-blue-50/45 px-3.5 py-2.5 sm:block sm:w-[206px] sm:p-4" data-node="2">
                        <span class="handle handle-tl" aria-hidden="true"></span>
                        <span class="handle handle-tr" aria-hidden="true"></span>
                        <span class="handle handle-bl" aria-hidden="true"></span>
                        <span class="handle handle-br" aria-hidden="true"></span>
                        <span class="shrink-0 font-mono text-[10px] text-[#0C66E4] sm:mb-1 sm:block">02</span>
                        <p id="node-2-title-wrap" class="hero-type-wrap relative text-[13px] font-semibold leading-snug text-[#172B4D] sm:text-[14px]">
                            <span class="hero-type-ghost block" data-i18n="board.n2">Thiết kế làm riêng</span>
                            <span id="node-2-live" class="hero-type-live pointer-events-none absolute inset-0 block" aria-hidden="true"></span>
                        </p>
                        <div class="mt-2.5 hidden gap-1.5 sm:flex" aria-hidden="true">
                            <span class="h-1 w-10 rounded-full bg-[#0C66E4]/35"></span>
                            <span class="h-1 w-5 rounded-full bg-[#0C66E4]/15"></span>
                        </div>
                    </div>

                    <!-- Node 03 -->
                    <div id="node-3" class="studio-node z-20 flex w-full items-center gap-2.5 rounded-xl border border-[#DFE1E6] bg-white px-3.5 py-2.5 shadow-sm sm:block sm:w-[196px] sm:p-4" data-node="3">
                        <span class="handle handle-tl" aria-hidden="true"></span>
                        <span class="handle handle-tr" aria-hidden="true"></span>
                        <span class="handle handle-bl" aria-hidden="true"></span>
                        <span class="handle handle-br" aria-hidden="true"></span>
                        <span class="shrink-0 font-mono text-[10px] text-[#64748B] sm:mb-1 sm:block">03</span>
                        <p class="text-[13px] font-semibold leading-snug text-[#172B4D] sm:text-[14px]" data-i18n="board.n3">Khách về Zalo</p>
                        <div class="mt-2.5 hidden items-center gap-1.5 sm:flex" aria-hidden="true">
                            <span class="h-1.5 w-1.5 rounded-full bg-[#0C66E4]"></span>
                            <span class="h-1 w-9 rounded-full bg-slate-200"></span>
                        </div>
                    </div>

                    <!-- Video Progress Bar -->
                    <div id="hero-film-progress-track" class="pointer-events-none absolute bottom-0 left-0 right-0 z-20 hidden h-[2px] bg-[#E2E8F0]/70 sm:block" aria-hidden="true">
                        <div id="hero-film-progress" class="h-full w-full origin-left scale-x-0 bg-[#0C66E4]/80"></div>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- Section 01: What is a Landing Page? (#F7F8F9) -->
    <section id="what-is-lp" class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-14 sm:py-24 md:py-28">
        <div class="mx-auto max-w-6xl px-5 sm:px-6">
            <div class="mb-8 sm:mb-12 max-w-3xl">
                <p data-i18n="lp1.eyebrow" class="text-[10.5px] font-semibold uppercase tracking-[0.16em] text-[#0C66E4] sm:text-[11px] sm:tracking-[0.18em]">
                    01 - LANDING PAGE LÀ GÌ?
                </p>
                <h2 data-i18n="lp1.title" class="mt-2.5 text-[21px] font-bold leading-[1.24] tracking-[-0.025em] text-[#172B4D] sm:mt-3 sm:text-3xl sm:leading-[1.18] sm:tracking-[-0.03em] md:text-4xl">
                    Website là siêu thị nhiều gian. Landing Page là quầy riêng chốt đúng 1 món.
                </h2>
            </div>

            <div class="grid gap-5 sm:gap-6 lg:grid-cols-2">
                <!-- Left Card: Regular Website -->
                <article class="scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-5 sm:p-8">
                    <div class="flex flex-wrap items-center justify-between gap-2">
                        <span data-i18n="lp1.web.tag" class="text-[10.5px] font-semibold uppercase tracking-[0.14em] text-[#44546F] sm:text-[11px]">
                            WEBSITE THÔNG THƯỜNG
                        </span>
                    </div>

                    <!-- Diverging Wireframe Schematic -->
                    <div class="mt-4 rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] p-3 sm:mt-5 sm:p-4">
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
                            <span data-i18n="lp1.web.p1" class="rounded-lg border border-dashed border-[#CBD5E1] bg-white px-2 py-2 text-[11px] text-[#44546F]">Đọc tin rồi quên</span>
                            <span data-i18n="lp1.web.p2" class="rounded-lg border border-dashed border-[#CBD5E1] bg-white px-2 py-2 text-[11px] text-[#44546F]">Lướt mục khác</span>
                            <span data-i18n="lp1.web.p3" class="rounded-lg border border-dashed border-[#CBD5E1] bg-white px-2 py-2 text-[11px] text-[#44546F]">Thoát trang</span>
                        </div>
                    </div>

                    <p data-i18n="lp1.web.summary" class="mt-4 text-[13.5px] leading-relaxed text-[#44546F] sm:mt-5 sm:text-sm">
                        Nhiều mục dễ phân tâm, khách xem xong rồi thoát.
                    </p>
                </article>

                <!-- Right Card: Landing Page -->
                <article class="scroll-card rounded-2xl border border-[#0C66E4]/35 bg-white p-5 sm:p-8 shadow-[0_12px_32px_rgba(12,102,228,0.05)]">
                    <div class="flex flex-wrap items-center justify-between gap-2">
                        <span data-i18n="lp1.lp.tag" class="text-[10.5px] font-semibold uppercase tracking-[0.14em] text-[#0C66E4] sm:text-[11px]">
                            LANDING PAGE (TRANG ĐÍCH)
                        </span>
                    </div>

                    <!-- Focused Wireframe Schematic -->
                    <div class="mt-4 flex flex-col items-center justify-center rounded-xl border border-[#0C66E4]/25 bg-[#F4F8FE]/55 p-3 sm:mt-5 sm:p-4">
                        <div class="w-full max-w-[280px] rounded-lg border border-[#0C66E4]/20 bg-white px-3 py-2 text-center">
                            <span data-i18n="lp1.lp.wireTop" class="text-[11px] font-medium text-[#172B4D]">Xem đúng 1 món · 0 menu thừa</span>
                        </div>
                        <svg class="my-1.5 h-7 w-6" viewBox="0 0 24 28" fill="none" aria-hidden="true">
                            <line class="dashed-arrow-line" x1="12" y1="2" x2="12" y2="21" stroke="#0C66E4" stroke-width="1.6"/>
                            <path d="M8 17.5L12 22.5L16 17.5" stroke="#0C66E4" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/>
                        </svg>
                        <div class="w-full max-w-[220px] rounded-full bg-[#0C66E4] px-4 py-2 text-center">
                            <span data-i18n="lp1.lp.wireCta" class="text-xs font-semibold text-white">Bấm đăng ký / mua ngay</span>
                        </div>
                    </div>

                    <p data-i18n="lp1.lp.summary" class="mt-4 text-[13.5px] leading-relaxed text-[#172B4D] sm:mt-5 sm:text-sm">
                        Tập trung 1 sản phẩm, dẫn thẳng tới chốt đơn.
                    </p>
                </article>
            </div>
        </div>
    </section>

    <!-- Section 02: 3 Common Types of Landing Pages (#FFFFFF) -->
    <section id="lp-types" class="overflow-x-clip border-t border-[#DFE1E6] bg-[#FFFFFF] py-14 sm:py-24 md:py-28">
        <div class="mx-auto max-w-6xl px-5 sm:px-6">
            <div class="mb-7 sm:mb-12 max-w-3xl">
                <p data-i18n="lp2.eyebrow" class="text-[10.5px] font-semibold uppercase tracking-[0.16em] text-[#0C66E4] sm:text-[11px] sm:tracking-[0.18em]">
                    02 - 3 LOẠI LANDING PAGE PHỔ BIẾN
                </p>
                <h2 data-i18n="lp2.title" class="mt-2.5 text-[21px] font-bold leading-[1.24] tracking-[-0.025em] text-[#172B4D] sm:mt-3 sm:text-3xl sm:leading-[1.18] sm:tracking-[-0.03em] md:text-4xl">
                    Chọn đúng loại theo cách bạn bán hàng.
                </h2>
                <p data-i18n="lp2.swipeHint" class="mt-2 text-xs font-medium text-[#0C66E4] lg:hidden">
                    Vuốt ngang xem 3 loại →
                </p>
            </div>

            <div data-mobile-carousel class="flex gap-3.5 overflow-x-auto snap-x snap-mandatory -mx-5 px-5 pb-2 no-scrollbar lg:mx-0 lg:grid lg:grid-cols-3 lg:gap-6 lg:overflow-visible lg:px-0 lg:pb-0">
                <!-- Type 01: Lead Generation -->
                <article class="w-[82vw] max-w-[300px] shrink-0 snap-center scroll-card flex flex-col justify-between rounded-2xl border border-[#0C66E4]/35 bg-white p-5 sm:p-7 shadow-[0_12px_32px_rgba(12,102,228,0.05)] lg:w-auto lg:max-w-none">
                    <div>
                        <div class="flex items-baseline justify-between gap-2">
                            <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">01</span>
                            <span class="font-mono text-[10.5px] uppercase tracking-[0.08em] text-[#44546F]">Lead Generation</span>
                        </div>
                        <h3 data-i18n="lp2.t1.title" class="mt-2 text-[17px] font-bold leading-[1.3] tracking-[-0.02em] text-[#172B4D] sm:text-xl">
                            Thu thập khách tiềm năng
                        </h3>

                        <!-- Wireframe: Short Form -->
                        <div class="mt-3.5 rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] p-3 space-y-2 sm:mt-4 sm:p-3.5">
                            <p data-i18n="lp2.t1.wireOffer" class="text-[11px] font-semibold text-[#0C66E4]">Ưu đãi / Tư vấn miễn phí</p>
                            <div class="grid grid-cols-2 gap-1.5">
                                <span data-i18n="lp2.t1.wireName" class="rounded-md border border-[#DFE1E6] bg-white px-2.5 py-1.5 text-[10.5px] text-[#64748B]">Họ tên</span>
                                <span data-i18n="lp2.t1.wirePhone" class="rounded-md border border-[#DFE1E6] bg-white px-2.5 py-1.5 text-[10.5px] text-[#64748B]">Số điện thoại</span>
                            </div>
                            <div data-i18n="lp2.t1.wireBtn" class="rounded-full bg-[#0C66E4] py-1.5 text-center text-[11px] font-semibold text-white">Gửi đăng ký</div>
                        </div>

                        <dl class="mt-4 space-y-2 border-t border-[#DFE1E6] pt-3.5 text-[13px] leading-relaxed sm:mt-5 sm:space-y-2.5 sm:pt-4 sm:text-sm">
                            <div class="grid grid-cols-[72px_1fr] gap-2">
                                <dt data-i18n="lp2.lblGoal" class="text-xs font-semibold uppercase tracking-wide text-[#44546F] pt-0.5">Mục tiêu</dt>
                                <dd data-i18n="lp2.t1.goal" class="text-[#172B4D]">Lấy SĐT để đội Sale gọi chốt.</dd>
                            </div>
                            <div class="grid grid-cols-[72px_1fr] gap-2">
                                <dt data-i18n="lp2.lblFit" class="text-xs font-semibold uppercase tracking-wide text-[#44546F] pt-0.5">Phù hợp</dt>
                                <dd data-i18n="lp2.t1.fit" class="text-[#44546F]">Nha khoa, spa, bất động sản, khóa học, Pilates.</dd>
                            </div>
                        </dl>
                    </div>

                    <div class="mt-5 border-t border-[#DFE1E6] pt-2">
                        <button type="button"
                                data-select-plan="Landing Page thu thập khách tiềm năng (Lead Generation)"
                                data-i18n="lp2.t1.cta"
                                class="inline-flex min-h-[44px] w-full items-center justify-between text-[13px] font-semibold text-[#0C66E4] transition-colors duration-200 hover:text-[#0055CC]">
                            Tư vấn làm loại này →
                        </button>
                    </div>
                </article>

                <!-- Type 02: Sales Page -->
                <article class="w-[82vw] max-w-[300px] shrink-0 snap-center scroll-card flex flex-col justify-between rounded-2xl border border-[#DFE1E6] bg-white p-5 sm:p-7 lg:w-auto lg:max-w-none">
                    <div>
                        <div class="flex items-baseline justify-between gap-2">
                            <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">02</span>
                            <span class="font-mono text-[10.5px] uppercase tracking-[0.08em] text-[#44546F]">Sales Page</span>
                        </div>
                        <h3 data-i18n="lp2.t2.title" class="mt-2 text-[17px] font-bold leading-[1.3] tracking-[-0.02em] text-[#172B4D] sm:text-xl">
                            Bán hàng trực tiếp
                        </h3>

                        <!-- Wireframe: Direct Product Buy -->
                        <div class="mt-3.5 rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] p-3 space-y-2 sm:mt-4 sm:p-3.5">
                            <div class="rounded-md border border-[#DFE1E6] bg-white px-2.5 py-2 text-[11px] font-medium text-[#172B4D]" data-i18n="lp2.t2.wireProduct">
                                1 sản phẩm chính · Ảnh thật
                            </div>
                            <div class="flex items-center justify-between px-0.5 text-[10.5px] text-[#44546F]">
                                <span data-i18n="lp2.t2.wirePrice">Giá bán · Đánh giá</span>
                                <span class="font-mono text-[#0C66E4]">5/5</span>
                            </div>
                            <div data-i18n="lp2.t2.wireBtn" class="rounded-full bg-[#172B4D] py-1.5 text-center text-[11px] font-semibold text-white">Đặt mua ngay</div>
                        </div>

                        <dl class="mt-4 space-y-2 border-t border-[#DFE1E6] pt-3.5 text-[13px] leading-relaxed sm:mt-5 sm:space-y-2.5 sm:pt-4 sm:text-sm">
                            <div class="grid grid-cols-[72px_1fr] gap-2">
                                <dt data-i18n="lp2.lblGoal" class="text-xs font-semibold uppercase tracking-wide text-[#44546F] pt-0.5">Mục tiêu</dt>
                                <dd data-i18n="lp2.t2.goal" class="text-[#172B4D]">Khách đặt mua ngay trên trang.</dd>
                            </div>
                            <div class="grid grid-cols-[72px_1fr] gap-2">
                                <dt data-i18n="lp2.lblFit" class="text-xs font-semibold uppercase tracking-wide text-[#44546F] pt-0.5">Phù hợp</dt>
                                <dd data-i18n="lp2.t2.fit" class="text-[#44546F]">Thời trang, mỹ phẩm, gia dụng chạy Ads.</dd>
                            </div>
                        </dl>
                    </div>

                    <div class="mt-5 border-t border-[#DFE1E6] pt-2">
                        <button type="button"
                                data-select-plan="Landing Page bán hàng trực tiếp (Sales Page)"
                                data-i18n="lp2.t2.cta"
                                class="inline-flex min-h-[44px] w-full items-center justify-between text-[13px] font-semibold text-[#0C66E4] transition-colors duration-200 hover:text-[#0055CC]">
                            Tư vấn làm loại này →
                        </button>
                    </div>
                </article>

                <!-- Type 03: Click-Through Page -->
                <article class="w-[82vw] max-w-[300px] shrink-0 snap-center scroll-card flex flex-col justify-between rounded-2xl border border-[#DFE1E6] bg-white p-5 sm:p-7 lg:w-auto lg:max-w-none">
                    <div>
                        <div class="flex items-baseline justify-between gap-2">
                            <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">03</span>
                            <span class="font-mono text-[10.5px] uppercase tracking-[0.08em] text-[#44546F]">Click-Through</span>
                        </div>
                        <h3 data-i18n="lp2.t3.title" class="mt-2 text-[17px] font-bold leading-[1.3] tracking-[-0.02em] text-[#172B4D] sm:text-xl">
                            Trung gian chuyển đổi
                        </h3>

                        <!-- Wireframe: No Form, Link Out -->
                        <div class="mt-3.5 rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] p-3 space-y-2 sm:mt-4 sm:p-3.5 sm:space-y-2.5">
                            <div class="rounded-md border border-dashed border-[#CBD5E1] bg-white px-2.5 py-2.5 text-center text-[11px] text-[#44546F]" data-i18n="lp2.t3.wireInfo">
                                Tóm tắt lợi ích · Không có form
                            </div>
                            <div class="flex justify-center" aria-hidden="true">
                                <span class="h-3 w-px bg-[#0C66E4]/60"></span>
                            </div>
                            <div data-i18n="lp2.t3.wireBtn" class="rounded-full border border-[#0C66E4] bg-white py-1.5 text-center text-[11px] font-semibold text-[#0C66E4]">Tới giỏ hàng / Zalo →</div>
                        </div>

                        <dl class="mt-4 space-y-2 border-t border-[#DFE1E6] pt-3.5 text-[13px] leading-relaxed sm:mt-5 sm:space-y-2.5 sm:pt-4 sm:text-sm">
                            <div class="grid grid-cols-[72px_1fr] gap-2">
                                <dt data-i18n="lp2.lblGoal" class="text-xs font-semibold uppercase tracking-wide text-[#44546F] pt-0.5">Mục tiêu</dt>
                                <dd data-i18n="lp2.t3.goal" class="text-[#172B4D]">Dẫn khách sang giỏ hàng, Zalo hoặc sàn TMĐT.</dd>
                            </div>
                            <div class="grid grid-cols-[72px_1fr] gap-2">
                                <dt data-i18n="lp2.lblFit" class="text-xs font-semibold uppercase tracking-wide text-[#44546F] pt-0.5">Phù hợp</dt>
                                <dd data-i18n="lp2.t3.fit" class="text-[#44546F]">Shop nhiều mẫu, vé sự kiện, Shopee, TikTok Shop.</dd>
                            </div>
                        </dl>
                    </div>

                    <div class="mt-5 border-t border-[#DFE1E6] pt-2">
                        <button type="button"
                                data-select-plan="Landing Page trung gian chuyển đổi (Click-Through)"
                                data-i18n="lp2.t3.cta"
                                class="inline-flex min-h-[44px] w-full items-center justify-between text-[13px] font-semibold text-[#0C66E4] transition-colors duration-200 hover:text-[#0055CC]">
                            Tư vấn làm loại này →
                        </button>
                    </div>
                </article>
            </div>
            <div class="carousel-dots mt-3 lg:hidden" data-carousel-dots aria-hidden="true"></div>
        </div>
    </section>

    <!-- Section 03: Real Product Proof -->
    <section id="chapter-2" class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-14 sm:py-24 md:py-28">
        <div class="mx-auto max-w-6xl px-5 sm:px-6">
            <div class="mb-9 sm:mb-12 max-w-3xl">
                <p data-i18n="ch2.eyebrow" class="text-[10.5px] font-semibold uppercase tracking-[0.16em] text-[#0C66E4] sm:text-[11px] sm:tracking-[0.18em]">
                    03 - KHÁC BIỆT
                </p>
                <h2 data-i18n="ch2.title" class="mt-2.5 text-[21px] font-bold leading-[1.24] tracking-[-0.025em] text-[#172B4D] sm:mt-3 sm:text-3xl sm:leading-[1.18] sm:tracking-[-0.03em] md:text-4xl">
                    Làm thật: giao diện riêng và trang quản trị thật cho khách hàng.
                </h2>
            </div>

            <div class="scroll-card space-y-10 md:space-y-0 md:overflow-hidden md:rounded-2xl md:border md:border-[#DFE1E6] md:bg-white md:divide-y md:divide-[#DFE1E6]">
                <!-- 01: Clean Side-by-Side Architecture Comparison (Replaces boxed demo thumbnails) -->
                <div class="grid items-center gap-5 p-0 md:gap-8 md:p-8 lg:grid-cols-12 lg:p-10">
                    <div class="min-w-0 lg:col-span-4">
                        <span class="mb-1.5 block font-editorial text-lg font-medium italic text-[#0C66E4] sm:mb-2 sm:text-xl">01</span>
                        <h3 data-i18n="ch2.u1.title" class="text-[18px] font-bold leading-[1.32] tracking-[-0.02em] text-[#172B4D] sm:text-2xl sm:leading-snug">
                            Thiết kế riêng theo thương hiệu, không dùng mẫu kéo thả.
                        </h3>
                        <ul class="mt-3.5 space-y-1.5 border-t border-[#DFE1E6] pt-3.5 text-[13.5px] text-[#172B4D] sm:mt-4 sm:space-y-2 sm:pt-4 sm:text-sm">
                            <li data-i18n="ch2.u1.b1">- Bố cục và hình ảnh riêng từng ngành</li>
                            <li data-i18n="ch2.u1.b2">- Chuẩn điện thoại, tốc độ mượt, tối ưu SEO</li>
                        </ul>
                    </div>

                    <div class="min-w-0 lg:col-span-8">
                        <div class="overflow-hidden rounded-xl border border-[#DFE1E6] bg-white shadow-sm">
                            <div class="flex items-center justify-between gap-2 border-b border-[#EBECF0] bg-[#F7F8F9] px-3.5 py-2 text-[11px] font-medium text-[#44546F]">
                                <span data-i18n="ch2.u1.winLabel" class="truncate">So sánh thực tế · Mẫu kéo thả vs Code riêng</span>
                                <span data-i18n="ch2.u1.winBadge" class="shrink-0 whitespace-nowrap font-mono text-[10px] text-[#0C66E4]">CODE RIÊNG</span>
                            </div>

                            <div class="grid sm:grid-cols-2 divide-y sm:divide-y-0 sm:divide-x divide-[#DFE1E6]">
                                <!-- Left: Generic Drag-and-Drop Builder -->
                                <div class="bg-[#F7F8F9]/65 p-4 sm:p-6">
                                    <div class="flex items-center justify-between gap-2 pb-3 border-b border-[#DFE1E6]">
                                        <span data-i18n="ch2.u1.oldTitle" class="whitespace-nowrap text-xs font-semibold uppercase tracking-[0.1em] text-[#44546F]">Mẫu kéo thả</span>
                                        <span data-i18n="ch2.u1.oldTag" class="shrink-0 whitespace-nowrap rounded-full border border-[#DFE1E6] bg-white px-2.5 py-0.5 text-[10.5px] font-medium text-[#64748B]">Thuê theo tháng</span>
                                    </div>
                                    <dl class="divide-y divide-[#DFE1E6] text-[12.5px] sm:text-[13px]">
                                        <div class="flex items-baseline justify-between gap-3 py-3">
                                            <dt data-i18n="ch2.u1.k1" class="text-[#5E6C84] shrink-0">Giao diện</dt>
                                            <dd data-i18n="ch2.u1.old1" class="text-right font-medium text-[#44546F]">Trùng khung đại trà</dd>
                                        </div>
                                        <div class="flex items-baseline justify-between gap-3 py-3">
                                            <dt data-i18n="ch2.u1.k2" class="text-[#5E6C84] shrink-0">Hiển thị mobile</dt>
                                            <dd data-i18n="ch2.u1.old2" class="text-right font-medium text-[#44546F]">Dễ vỡ khung, rối mắt</dd>
                                        </div>
                                        <div class="flex items-baseline justify-between gap-3 py-3">
                                            <dt data-i18n="ch2.u1.k3" class="text-[#5E6C84] shrink-0">Chống số ảo</dt>
                                            <dd data-i18n="ch2.u1.old3" class="text-right font-medium text-[#44546F]">Không có sẵn</dd>
                                        </div>
                                        <div class="flex items-baseline justify-between gap-3 pt-3">
                                            <dt data-i18n="ch2.u1.k4" class="text-[#5E6C84] shrink-0">Sở hữu</dt>
                                            <dd data-i18n="ch2.u1.old4" class="text-right font-medium text-[#44546F]">Khóa vào nền tảng thuê</dd>
                                        </div>
                                    </dl>
                                </div>

                                <!-- Right: landingstudio. Custom Build -->
                                <div class="bg-white p-4 sm:p-6">
                                    <div class="flex items-center justify-between gap-2 pb-3 border-b border-[#DFE1E6]">
                                        <span data-i18n="ch2.u1.newTitle" class="whitespace-nowrap text-[14px] font-bold tracking-[-0.02em] text-[#0C66E4]">landingstudio.</span>
                                        <span data-i18n="ch2.u1.newTag" class="shrink-0 whitespace-nowrap rounded-full border border-[#BFD7F7] bg-[#EBF3FF] px-2.5 py-0.5 text-[10.5px] font-semibold text-[#0C66E4]">Sở hữu 1 lần</span>
                                    </div>
                                    <dl class="divide-y divide-[#EBECF0] text-[12.5px] sm:text-[13px]">
                                        <div class="flex items-baseline justify-between gap-3 py-3">
                                            <dt data-i18n="ch2.u1.k1" class="text-[#5E6C84] shrink-0">Giao diện</dt>
                                            <dd data-i18n="ch2.u1.new1" class="text-right font-semibold text-[#172B4D]">Dựng riêng theo ngành</dd>
                                        </div>
                                        <div class="flex items-baseline justify-between gap-3 py-3">
                                            <dt data-i18n="ch2.u1.k2" class="text-[#5E6C84] shrink-0">Hiển thị mobile</dt>
                                            <dd data-i18n="ch2.u1.new2" class="text-right font-semibold text-[#0C66E4]">Chuẩn 1 tay, mượt mà</dd>
                                        </div>
                                        <div class="flex items-baseline justify-between gap-3 py-3">
                                            <dt data-i18n="ch2.u1.k3" class="text-[#5E6C84] shrink-0">Chống số ảo</dt>
                                            <dd data-i18n="ch2.u1.new3" class="text-right font-semibold text-[#047857]">Lọc tự động + báo Zalo</dd>
                                        </div>
                                        <div class="flex items-baseline justify-between gap-3 pt-3">
                                            <dt data-i18n="ch2.u1.k4" class="text-[#5E6C84] shrink-0">Sở hữu</dt>
                                            <dd data-i18n="ch2.u1.new4" class="text-right font-semibold text-[#172B4D]">Trọn gói + Client Portal</dd>
                                        </div>
                                    </dl>
                                </div>
                            </div>
                        </div>

                        <div class="mt-3.5 flex flex-col gap-2 rounded-xl border border-[#DFE1E6] bg-white p-3.5 sm:flex-row sm:items-center sm:justify-between">
                            <span data-i18n="ch2.demoBarLabel" class="text-xs font-medium text-[#44546F]">Mẫu thiết kế :</span>
                            <div class="flex flex-wrap gap-2">
                                <a href="https://kineta.landingstudio.info.vn/"
                                   target="_blank"
                                   rel="noopener noreferrer"
                                   data-i18n="ch2.demo1"
                                   class="inline-flex min-h-[38px] items-center justify-center rounded-full border border-[#BFD7F7] bg-[#EBF3FF] px-3.5 py-1.5 text-xs font-semibold text-[#0C66E4] transition-colors duration-200 hover:bg-[#0C66E4] hover:text-white">
                                    Pilates
                                </a>
                                <a href="https://tohien.landingstudio.info.vn/"
                                   target="_blank"
                                   rel="noopener noreferrer"
                                   data-i18n="ch2.demo2"
                                   class="inline-flex min-h-[38px] items-center justify-center rounded-full border border-[#DFE1E6] bg-[#F7F8F9] px-3.5 py-1.5 text-xs font-semibold text-[#172B4D] transition-colors duration-200 hover:border-[#0C66E4] hover:text-[#0C66E4]">
                                    Tơ Hiên
                                </a>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- 02: Real Client Portal Overview Screenshot -->
                <div class="grid items-center gap-5 border-t border-[#DFE1E6] p-0 pt-8 md:gap-8 md:border-t-0 md:p-8 lg:grid-cols-12 lg:p-10">
                    <div class="min-w-0 lg:col-span-4">
                        <span class="mb-1.5 block font-editorial text-lg font-medium italic text-[#0C66E4] sm:mb-2 sm:text-xl">02</span>
                        <h3 data-i18n="ch2.u2.title" class="text-[18px] font-bold leading-[1.32] tracking-[-0.02em] text-[#172B4D] sm:text-2xl sm:leading-snug">
                            Trang quản trị riêng: xem lượt truy cập, nguồn Ads và phễu chuyển đổi.
                        </h3>
                        <ul class="mt-3.5 space-y-1.5 border-t border-[#DFE1E6] pt-3.5 text-[13.5px] text-[#172B4D] sm:mt-4 sm:space-y-2 sm:pt-4 sm:text-sm">
                            <li data-i18n="ch2.u2.b1">- Đo realtime Facebook, Google, TikTok</li>
                            <li data-i18n="ch2.u2.b2">- Tối ưu riêng theo trang Lead, Sales, Click-Through</li>
                        </ul>
                    </div>

                    <div class="min-w-0 lg:col-span-8">
                        <div class="overflow-hidden rounded-xl border border-[#DFE1E6] bg-white shadow-sm">
                            <div class="flex items-center justify-between gap-2 border-b border-[#EBECF0] bg-[#F7F8F9] px-3.5 py-2 text-[11px] font-medium text-[#44546F]">
                                <span data-i18n="ch2.u2.shotLabel" class="truncate">Client Portal · Thống kê &amp; Traffic (Ảnh chụp thật)</span>
                                <span class="flex shrink-0 items-center gap-2 whitespace-nowrap">
                                    <span data-i18n="ch2.tapZoom" class="text-[10.5px] font-medium text-[#0C66E4] sm:hidden">Chạm để phóng to</span>
                                    <span class="hidden font-mono text-[10px] text-[#0C66E4] sm:inline">LIVE</span>
                                </span>
                            </div>
                            <button type="button"
                                    data-lightbox-src="${pageContext.request.contextPath}/assets/images/showcase/client-portal-overview.png?v=20261223"
                                    data-lightbox-alt="Ảnh chụp màn hình thật trang thống kê Client Portal cho khách hàng"
                                    class="block w-full cursor-zoom-in text-left focus:outline-none focus-visible:ring-2 focus-visible:ring-[#0C66E4]"
                                    aria-label="Phóng to ảnh chụp Client Portal thống kê">
                                <picture>
                                    <source srcset="${pageContext.request.contextPath}/assets/images/showcase/client-portal-overview.webp?v=20261225" type="image/webp">
                                    <img src="${pageContext.request.contextPath}/assets/images/showcase/client-portal-overview.png?v=20261223"
                                         alt="Ảnh chụp màn hình thật trang thống kê Client Portal cho khách hàng"
                                         width="2160"
                                         height="1470"
                                         loading="lazy"
                                         decoding="async"
                                         class="block w-full h-auto">
                                </picture>
                            </button>
                        </div>
                    </div>
                </div>

                <!-- 03: Real Client Portal Leads Screenshot -->
                <div class="grid items-center gap-5 border-t border-[#DFE1E6] p-0 pt-8 md:gap-8 md:border-t-0 md:p-8 lg:grid-cols-12 lg:p-10">
                    <div class="min-w-0 lg:col-span-4">
                        <span class="mb-1.5 block font-editorial text-lg font-medium italic text-[#0C66E4] sm:mb-2 sm:text-xl">03</span>
                        <h3 data-i18n="ch2.u3.title" class="text-[18px] font-bold leading-[1.32] tracking-[-0.02em] text-[#172B4D] sm:text-2xl sm:leading-snug">
                            Lọc sẵn số ảo, báo Zalo ngay và quản lý đơn tập trung.
                        </h3>
                        <ul class="mt-3.5 space-y-1.5 border-t border-[#DFE1E6] pt-3.5 text-[13.5px] text-[#172B4D] sm:mt-4 sm:space-y-2 sm:pt-4 sm:text-sm">
                            <li data-i18n="ch2.u3.b1">- Chặn spam, đẩy đơn về Zalo &amp; Telegram ngay</li>
                            <li data-i18n="ch2.u3.b2">- Xem lịch sử đọc trang, xuất Excel/PDF</li>
                        </ul>
                    </div>

                    <div class="min-w-0 lg:col-span-8">
                        <div class="overflow-hidden rounded-xl border border-[#DFE1E6] bg-white shadow-sm">
                            <div class="flex items-center justify-between gap-2 border-b border-[#EBECF0] bg-[#F7F8F9] px-3.5 py-2 text-[11px] font-medium text-[#44546F]">
                                <span data-i18n="ch2.u3.shotLabel" class="truncate">Client Portal · Danh sách Leads (Ảnh chụp thật)</span>
                                <span class="flex shrink-0 items-center gap-2 whitespace-nowrap">
                                    <span data-i18n="ch2.tapZoom" class="text-[10.5px] font-medium text-[#0C66E4] sm:hidden">Chạm để phóng to</span>
                                    <span class="hidden font-mono text-[10px] text-emerald-700 sm:inline">SĐT ĐÃ LỌC</span>
                                </span>
                            </div>
                            <button type="button"
                                    data-lightbox-src="${pageContext.request.contextPath}/assets/images/showcase/client-portal-leads.png?v=20261223"
                                    data-lightbox-alt="Ảnh chụp màn hình thật danh sách khách hàng và đơn hàng trên Client Portal"
                                    class="block w-full cursor-zoom-in text-left focus:outline-none focus-visible:ring-2 focus-visible:ring-[#0C66E4]"
                                    aria-label="Phóng to ảnh chụp Client Portal danh sách Leads">
                                <picture>
                                    <source srcset="${pageContext.request.contextPath}/assets/images/showcase/client-portal-leads.webp?v=20261225" type="image/webp">
                                    <img src="${pageContext.request.contextPath}/assets/images/showcase/client-portal-leads.png?v=20261223"
                                         alt="Ảnh chụp màn hình thật danh sách khách hàng và đơn hàng trên Client Portal"
                                         width="2160"
                                         height="1290"
                                         loading="lazy"
                                         decoding="async"
                                         class="block w-full h-auto">
                                </picture>
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- Section 04: Open Process + Turnkey Pricing (#FFFFFF) -->
    <section id="chapter-4" class="overflow-x-clip border-t border-[#DFE1E6] bg-[#FFFFFF] py-14 sm:py-24 md:py-32">
        <div class="mx-auto max-w-6xl px-5 sm:px-6">
            <div class="mb-8 sm:mb-12 max-w-2xl">
                <p data-i18n="ch4.eyebrow" class="text-[10.5px] font-semibold uppercase tracking-[0.16em] text-[#0C66E4] sm:text-[11px] sm:tracking-[0.18em]">
                    04 - QUY TRÌNH VÀ BẢNG GIÁ
                </p>
                <h2 data-i18n="ch4.title" class="mt-2.5 text-[21px] font-bold leading-[1.24] tracking-[-0.025em] text-[#172B4D] sm:mt-3 sm:text-3xl sm:tracking-[-0.03em] md:text-4xl">
                    4 bước làm gọn, giá trọn gói một lần.
                </h2>
            </div>

            <!-- Open 4-Step Editorial Hairline Strip -->
            <div class="grid grid-cols-2 gap-x-4 gap-y-6 border-t border-[#DFE1E6] pt-8 sm:gap-8 sm:pt-10 lg:grid-cols-4">
                <article class="scroll-card">
                    <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">01</span>
                    <h3 data-i18n="process.s1.title" class="mt-2.5 sm:mt-3 text-base font-bold text-[#172B4D]">Chốt thông điệp</h3>
                    <p data-i18n="process.s1.desc" class="mt-2 text-sm leading-relaxed text-[#44546F]">
                        Chọn điểm mạnh nhất và ưu đãi dễ chốt khách.
                    </p>
                </article>

                <article class="scroll-card">
                    <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">02</span>
                    <h3 data-i18n="process.s2.title" class="mt-2.5 sm:mt-3 text-base font-bold text-[#172B4D]">Thiết kế giao diện riêng</h3>
                    <p data-i18n="process.s2.desc" class="mt-2 text-sm leading-relaxed text-[#44546F]">
                        Dựng bố cục, màu sắc và ảnh riêng thương hiệu.
                    </p>
                </article>

                <article class="scroll-card">
                    <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">03</span>
                    <h3 data-i18n="process.s3.title" class="mt-2.5 sm:mt-3 text-base font-bold text-[#172B4D]">Nối Zalo, lọc số ảo</h3>
                    <p data-i18n="process.s3.desc" class="mt-2 text-sm leading-relaxed text-[#44546F]">
                        Gắn kiểm tra SĐT, chặn spam và báo nhóm Sale.
                    </p>
                </article>

                <article class="scroll-card">
                    <span class="font-editorial text-2xl font-medium italic text-[#0C66E4]">04</span>
                    <h3 data-i18n="process.s4.title" class="mt-2.5 sm:mt-3 text-base font-bold text-[#172B4D]">Nghiệm thu &amp; bàn giao</h3>
                    <p data-i18n="process.s4.desc" class="mt-2 text-sm leading-relaxed text-[#44546F]">
                        Gắn mã Ads, test kỹ trên điện thoại rồi chạy.
                    </p>
                </article>
            </div>

            <!-- Turnkey Design Pricing -->
            <div id="pricing" class="pt-12 sm:pt-20 md:pt-24">
                <div class="mb-6 sm:mb-12 max-w-2xl">
                    <h2 data-i18n="pricing.title" class="text-[21px] font-bold leading-[1.24] tracking-[-0.025em] text-[#172B4D] sm:text-3xl sm:tracking-[-0.03em]">
                        Chi phí một lần, sở hữu lâu dài.
                    </h2>
                    <p data-i18n="pricing.swipeHint" class="mt-2 text-xs font-medium text-[#0C66E4] lg:hidden">
                        Vuốt ngang so sánh gói →
                    </p>
                </div>

                <div id="pricing-cards-grid" data-mobile-carousel class="flex gap-3.5 overflow-x-auto snap-x snap-mandatory -mx-5 px-5 pb-2 no-scrollbar lg:mx-0 lg:grid lg:grid-cols-3 lg:gap-6 lg:overflow-visible lg:px-0 lg:pb-0">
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
                             <%= isFeatured ? "data-featured=\"true\"" : "" %>
                             class="w-[82vw] max-w-[304px] shrink-0 snap-center scroll-card <%= isFeatured ? "relative shadow-[0_12px_32px_rgba(12,102,228,0.06)]" : "border border-[#DFE1E6]" %> flex flex-col justify-between rounded-2xl bg-white p-5 sm:p-8 lg:w-auto lg:max-w-none">
                        <% if (isFeatured) { %>
                        <svg class="pointer-events-none absolute inset-0 h-full w-full" preserveAspectRatio="none" aria-hidden="true">
                            <rect class="dashed-marquee-rect" x="1" y="1" width="99%" height="99%" rx="16" fill="none" stroke="#0C66E4" stroke-width="1.6"/>
                        </svg>
                        <% } %>
                        <div>
                            <div class="flex items-baseline justify-between gap-2">
                                <h3 data-pkg-field="name" class="text-[17px] font-bold text-[#172B4D] sm:text-lg"><%= nameVi %></h3>
                                <% if (!badgeVi.isEmpty()) { %>
                                <span data-pkg-field="badge" class="text-xs font-semibold text-[#0C66E4]"><%= badgeVi %></span>
                                <% } else if (!timeVi.isEmpty()) { %>
                                <span data-pkg-field="time" class="text-xs font-medium text-[#44546F]"><%= timeVi %></span>
                                <% } %>
                            </div>
                            <div class="mt-3.5 sm:mt-5 flex items-baseline gap-2.5">
                                <span data-pkg-field="price" class="text-[26px] font-extrabold tracking-[-0.03em] tabular-nums sm:text-3xl <%= isFeatured ? "text-[#0C66E4]" : "text-[#172B4D]" %>"><%= formattedPrice %></span>
                                <% if (!badgeVi.isEmpty() && !timeVi.isEmpty()) { %>
                                <span data-pkg-field="time" class="text-xs font-medium text-[#44546F]"><%= timeVi %></span>
                                <% } %>
                            </div>
                            <% if (!descVi.isEmpty()) { %>
                            <p data-pkg-field="desc" class="mt-2 text-[13px] text-[#44546F] sm:text-sm"><%= descVi %></p>
                            <% } %>
                            <ul data-pkg-field="features" class="mt-4 sm:mt-6 space-y-2 sm:space-y-3 border-t border-[#DFE1E6] pt-4 sm:pt-5 text-[13px] text-[#172B4D] sm:text-sm">
                                <% for (int f = 0; f < featsVi.size(); f++) { %>
                                <li class="flex items-start gap-2.5"><span class="mt-[7px] h-1.5 w-1.5 shrink-0 rounded-full bg-[#0C66E4]/75" aria-hidden="true"></span><span><%= PricingPackageService.escapeHtml(featsVi.get(f)) %></span></li>
                                <% } %>
                            </ul>
                        </div>
                        <button type="button"
                                data-pkg-field="btn"
                                data-select-plan="<%= selectPlanVal %>"
                                class="mt-5 sm:mt-8 min-h-[44px] sm:min-h-[48px] w-full rounded-full <%= isFeatured ? "bg-[#0C66E4] text-white hover:bg-[#0055CC]" : "border border-[#DFE1E6] bg-white text-[#172B4D] hover:border-[#0C66E4] hover:text-[#0C66E4]" %> px-5 py-2.5 sm:py-3 text-[13px] sm:text-sm font-semibold transition-colors duration-200">
                            Chọn <%= nameVi %>
                        </button>
                    </article>
                    <% } %>
                </div>
                <div class="carousel-dots mt-3 lg:hidden" data-carousel-dots aria-hidden="true"></div>

                <!-- Pricing Transparency Bar -->
                <div class="mt-6 grid gap-3.5 rounded-2xl border border-[#DFE1E6] bg-white p-4 sm:mt-8 sm:grid-cols-3 sm:gap-6 sm:p-6">
                    <div>
                        <p data-i18n="pricing.g1.title" class="text-sm font-bold text-[#172B4D]">Thanh toán 2 đợt (50% / 50%)</p>
                        <p data-i18n="pricing.g1.desc" class="mt-1 text-xs leading-relaxed text-[#44546F]">Cọc 50% khi làm, 50% sau khi test xong trên điện thoại.</p>
                    </div>
                    <div class="border-t border-[#DFE1E6] pt-4 sm:border-l sm:border-t-0 sm:pl-6 sm:pt-0">
                        <p data-i18n="pricing.g2.title" class="text-sm font-bold text-[#172B4D]">Sửa tối đa 3 vòng</p>
                        <p data-i18n="pricing.g2.desc" class="mt-1 text-xs leading-relaxed text-[#44546F]">Chỉnh bố cục, ảnh và câu chữ trước khi bàn giao.</p>
                    </div>
                    <div class="border-t border-[#DFE1E6] pt-4 sm:border-l sm:border-t-0 sm:pl-6 sm:pt-0">
                        <p data-i18n="pricing.g3.title" class="text-sm font-bold text-[#172B4D]">Không bắt buộc phí hàng tháng</p>
                        <p data-i18n="pricing.g3.desc" class="mt-1 text-xs leading-relaxed text-[#44546F]">Sở hữu lâu dài; gói chăm sóc bên dưới tùy chọn.</p>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- Section 04: Care Plans (#FFFFFF + .bg-stitch-dots) -->
    <section id="care-plans" class="relative overflow-hidden border-t border-[#DFE1E6] bg-[#FFFFFF] py-14 sm:py-24 md:py-28">
        <div class="bg-stitch-dots pointer-events-none absolute inset-0" aria-hidden="true"></div>

        <div class="relative mx-auto max-w-6xl px-5 sm:px-6">
            <div class="mx-auto mb-7 sm:mb-10 max-w-2xl text-center">
                <p data-i18n="care.eyebrow" class="text-[10.5px] font-semibold uppercase tracking-[0.16em] text-[#0C66E4] sm:text-[11px] sm:tracking-[0.18em]">
                    05 - CHĂM SÓC &amp; VẬN HÀNH SAU BÀN GIAO
                </p>
                <h2 data-i18n="care.title" class="mt-2.5 text-[21px] font-bold leading-[1.24] tracking-[-0.025em] text-[#172B4D] sm:mt-3 sm:text-3xl sm:tracking-[-0.03em] md:text-4xl">
                    Bạn tập trung bán hàng, kỹ thuật để chúng tôi lo.
                </h2>
                <p data-i18n="care.freeNote" class="mt-2.5 text-[13px] font-medium text-[#0C66E4] sm:mt-3 sm:text-sm">
                    Miễn phí tháng đầu Gói An Tâm (hoặc trừ 490.000đ cho gói cao hơn).
                </p>
            </div>

            <div class="mb-6 sm:mb-12 flex flex-col items-center gap-2.5">
                <div id="care-billing-toggle"
                     class="inline-flex items-center rounded-full border border-[#DFE1E6] bg-[#F7F8F9] p-1"
                     role="group"
                     aria-label="Chu kỳ thanh toán">
                    <button type="button"
                            data-care-cycle="monthly"
                            data-i18n="care.monthly"
                            aria-pressed="true"
                            class="min-h-[42px] rounded-full bg-white px-4 py-2 text-xs font-semibold text-[#0C66E4] transition-colors duration-200 sm:px-5">
                        Theo Tháng
                    </button>
                    <button type="button"
                            data-care-cycle="yearly"
                            data-i18n="care.yearly"
                            aria-pressed="false"
                            class="min-h-[42px] rounded-full px-4 py-2 text-xs font-medium text-[#44546F] transition-colors duration-200 sm:px-5">
                        Theo Năm -20%
                    </button>
                </div>
                <p data-i18n="pricing.swipeHint" class="text-xs font-medium text-[#0C66E4] lg:hidden">
                    Vuốt ngang so sánh gói →
                </p>
            </div>

            <div id="care-cards-grid" data-mobile-carousel class="flex gap-3.5 overflow-x-auto snap-x snap-mandatory -mx-5 px-5 pb-2 no-scrollbar lg:mx-0 lg:grid lg:grid-cols-3 lg:gap-6 lg:overflow-visible lg:px-0 lg:pb-0">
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
                         <%= isFeatured ? "data-featured=\"true\"" : "" %>
                         class="w-[82vw] max-w-[304px] shrink-0 snap-center scroll-card <%= isFeatured ? "relative bg-white shadow-[0_12px_32px_rgba(12,102,228,0.06)]" : "border border-[#DFE1E6] bg-white/95" %> flex flex-col justify-between rounded-2xl p-5 sm:p-8 lg:w-auto lg:max-w-none">
                    <% if (isFeatured) { %>
                    <svg class="pointer-events-none absolute inset-0 h-full w-full" preserveAspectRatio="none" aria-hidden="true">
                        <rect class="dashed-marquee-rect" x="1" y="1" width="99%" height="99%" rx="16" fill="none" stroke="#0C66E4" stroke-width="1.6"/>
                    </svg>
                    <% } %>
                    <div>
                        <div class="flex items-baseline justify-between gap-2">
                            <h3 data-pkg-field="name" class="text-[17px] font-bold text-[#172B4D] sm:text-lg"><%= nameVi %></h3>
                            <% if (!badgeVi.isEmpty()) { %>
                            <span data-pkg-field="badge" class="text-xs font-semibold text-[#0C66E4]"><%= badgeVi %></span>
                            <% } %>
                        </div>
                        <div class="mt-3.5 sm:mt-5 flex items-baseline gap-1">
                            <span class="care-price-value text-[26px] font-extrabold tracking-[-0.03em] tabular-nums sm:text-3xl <%= isFeatured ? "text-[#0C66E4]" : "text-[#172B4D]" %>"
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
                        <p data-pkg-field="desc" class="mt-2.5 text-[13px] text-[#44546F] sm:text-sm"><%= descVi %></p>
                        <% } %>
                        <ul data-pkg-field="features" class="mt-4 sm:mt-6 space-y-2 sm:space-y-3 border-t border-[#DFE1E6] pt-4 sm:pt-5 text-[13px] text-[#172B4D] sm:text-sm">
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
                            class="mt-5 sm:mt-8 min-h-[44px] sm:min-h-[48px] w-full rounded-full <%= isFeatured ? "bg-[#0C66E4] text-white hover:bg-[#0055CC]" : "border border-[#DFE1E6] bg-white text-[#172B4D] hover:border-[#0C66E4] hover:text-[#0C66E4]" %> px-5 py-2.5 sm:py-3 text-[13px] sm:text-sm font-semibold transition-colors duration-200">
                        Chọn <%= nameVi %>
                    </button>
                </article>
                <% } %>
            </div>
            <div class="carousel-dots mt-3 lg:hidden" data-carousel-dots aria-hidden="true"></div>
        </div>
    </section>

    <!-- Section 05: Candid Client Feedback (#F7F8F9) -->
    <section id="client-feedback" class="overflow-x-clip border-t border-[#DFE1E6] bg-[#F7F8F9] py-14 sm:py-24 md:py-28">
        <div class="mx-auto max-w-6xl px-5 sm:px-6">
            <div class="mb-6 sm:mb-12 max-w-3xl">
                <p data-i18n="fb.eyebrow" class="text-[10.5px] font-semibold uppercase tracking-[0.16em] text-[#0C66E4] sm:text-[11px] sm:tracking-[0.18em]">
                    06 - PHẢN HỒI KHÁCH HÀNG
                </p>
                <h2 data-i18n="fb.title" class="mt-2.5 text-[21px] font-bold leading-[1.24] tracking-[-0.025em] text-[#172B4D] sm:mt-3 sm:text-3xl sm:leading-tight sm:tracking-[-0.03em] md:text-4xl">
                    Khách hàng nói gì sau khi lên trang.
                </h2>
                <p data-i18n="fb.swipeHint" class="mt-2 text-xs font-medium text-[#0C66E4] md:hidden">
                    Vuốt ngang để xem thêm →
                </p>
            </div>

            <div data-mobile-carousel class="flex gap-3.5 overflow-x-auto snap-x snap-mandatory -mx-5 px-5 pb-2 no-scrollbar md:mx-0 md:block md:columns-2 md:gap-5 md:space-y-5 md:overflow-visible md:px-0 md:pb-0 lg:columns-3">
                <article class="w-[82vw] max-w-[304px] shrink-0 snap-center break-inside-avoid scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-4 sm:p-6 md:w-auto md:max-w-none">
                    <div class="flex items-center justify-end">
                        <span class="text-[11px] font-semibold text-[#0C66E4]">Studio Growth</span>
                    </div>
                    <p data-i18n="fb.f1.quote" class="mt-3 text-[13.5px] leading-relaxed text-[#172B4D] sm:mt-4 sm:text-sm">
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

                <article class="w-[82vw] max-w-[304px] shrink-0 snap-center break-inside-avoid scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-4 sm:p-6 md:w-auto md:max-w-none">
                    <div class="flex items-center justify-end">
                        <span class="text-[11px] font-semibold text-[#0C66E4]">Studio Start</span>
                    </div>
                    <p data-i18n="fb.f2.quote" class="mt-3 text-[13.5px] leading-relaxed text-[#172B4D] sm:mt-4 sm:text-sm">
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

                <article class="w-[82vw] max-w-[304px] shrink-0 snap-center break-inside-avoid scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-4 sm:p-6 md:w-auto md:max-w-none">
                    <div class="flex items-center justify-end">
                        <span class="text-[11px] font-semibold text-[#0C66E4]">Studio Growth</span>
                    </div>
                    <p data-i18n="fb.f3.quote" class="mt-3 text-[13.5px] leading-relaxed text-[#172B4D] sm:mt-4 sm:text-sm">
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

                <article class="w-[82vw] max-w-[304px] shrink-0 snap-center break-inside-avoid scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-4 sm:p-6 md:w-auto md:max-w-none">
                    <div class="flex items-center justify-end">
                        <span class="text-[11px] font-semibold text-[#0C66E4]">Gói Đồng Hành</span>
                    </div>
                    <p data-i18n="fb.f4.quote" class="mt-3 text-[13.5px] leading-relaxed text-[#172B4D] sm:mt-4 sm:text-sm">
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

                <article class="w-[82vw] max-w-[304px] shrink-0 snap-center break-inside-avoid scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-4 sm:p-6 md:w-auto md:max-w-none">
                    <div class="flex items-center justify-end">
                        <span class="text-[11px] font-semibold text-[#0C66E4]">Studio Start</span>
                    </div>
                    <p data-i18n="fb.f5.quote" class="mt-3 text-[13.5px] leading-relaxed text-[#172B4D] sm:mt-4 sm:text-sm">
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

                <article class="w-[82vw] max-w-[304px] shrink-0 snap-center break-inside-avoid scroll-card rounded-2xl border border-[#DFE1E6] bg-white p-4 sm:p-6 md:w-auto md:max-w-none">
                    <div class="flex items-center justify-end">
                        <span class="text-[11px] font-semibold text-[#0C66E4]">Studio Signature</span>
                    </div>
                    <p data-i18n="fb.f6.quote" class="mt-3 text-[13.5px] leading-relaxed text-[#172B4D] sm:mt-4 sm:text-sm">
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
            <div class="carousel-dots mt-3 md:hidden" data-carousel-dots aria-hidden="true"></div>
        </div>
    </section>


    <!-- Section 06: Clean Hairline FAQ (#FFFFFF) -->
    <section id="faq" class="border-t border-[#DFE1E6] bg-[#FFFFFF] py-14 sm:py-24 md:py-28">
        <div class="mx-auto max-w-3xl px-5 sm:px-6">
            <div class="mb-7 sm:mb-10">
                <p data-i18n="faq.eyebrow" class="text-[10.5px] font-semibold uppercase tracking-[0.16em] text-[#0C66E4] sm:text-[11px] sm:tracking-[0.18em]">
                    07 - HỎI ĐÁP
                </p>
                <h2 data-i18n="faq.title" class="mt-2.5 text-[21px] font-bold leading-[1.24] tracking-[-0.025em] text-[#172B4D] sm:mt-3 sm:text-3xl sm:tracking-[-0.03em] md:text-4xl">
                    Câu hỏi thường gặp khi thiết kế Landing Page.
                </h2>
            </div>

            <div class="divide-y divide-[#DFE1E6] border-b border-t border-[#DFE1E6]">
                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="true"
                                class="flex w-full items-center justify-between gap-4 py-3.5 sm:py-5 text-left text-[14.5px] sm:text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q1">Thiết kế tại landingstudio. khác gì công cụ kéo thả?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#0C66E4] rotate-45 transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="pb-4 pr-2 sm:pb-5 sm:pr-8 text-[13.5px] leading-relaxed text-[#44546F] sm:text-sm">
                        <p data-i18n="faq.a1">Thiết kế riêng theo thương hiệu, tích hợp sẵn lọc số ảo, báo Zalo/Telegram và trang quản trị khách hàng.</p>
                    </div>
                </article>

                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 py-3.5 sm:py-5 text-left text-[14.5px] sm:text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q2">Lọc số ảo và báo Zalo, Telegram hoạt động ra sao?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden pb-4 pr-2 sm:pb-5 sm:pr-8 text-[13.5px] leading-relaxed text-[#44546F] sm:text-sm">
                        <p data-i18n="faq.a2">Tự kiểm tra đầu số Việt Nam, chặn bot ngầm và đẩy đơn hợp lệ kèm nguồn Ads về Zalo/Telegram ngay.</p>
                    </div>
                </article>

                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 py-3.5 sm:py-5 text-left text-[14.5px] sm:text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q3">Thời gian làm một Landing Page mất bao lâu?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden pb-4 pr-2 sm:pb-5 sm:pr-8 text-[13.5px] leading-relaxed text-[#44546F] sm:text-sm">
                        <p data-i18n="faq.a3">Từ 3 đến 7 ngày làm việc sau khi chốt nội dung và hình ảnh.</p>
                    </div>
                </article>

                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 py-3.5 sm:py-5 text-left text-[14.5px] sm:text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q4">Sau này muốn đổi chữ hay ưu đãi thì làm thế nào?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden pb-4 pr-2 sm:pb-5 sm:pr-8 text-[13.5px] leading-relaxed text-[#44546F] sm:text-sm">
                        <p data-i18n="faq.a4">Bạn nhận hướng dẫn tự sửa cơ bản, hoặc nhắn Zalo để đội ngũ cập nhật trong thời gian bảo hành.</p>
                    </div>
                </article>

                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 py-3.5 sm:py-5 text-left text-[14.5px] sm:text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q5">Chi phí trọn gói đã gồm gắn mã quảng cáo chưa?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden pb-4 pr-2 sm:pb-5 sm:pr-8 text-[13.5px] leading-relaxed text-[#44546F] sm:text-sm">
                        <p data-i18n="faq.a5">Rồi. Gồm gắn mã Facebook, Google, TikTok và cấu trúc chuẩn SEO.</p>
                    </div>
                </article>

                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 py-3.5 sm:py-5 text-left text-[14.5px] sm:text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q6">Landing Page dùng tên miền như thế nào?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden pb-4 pr-2 sm:pb-5 sm:pr-8 text-[13.5px] leading-relaxed text-[#44546F] sm:text-sm">
                        <p data-i18n="faq.a6">Gắn được trên tên miền chính, tên miền phụ (uudai.tenmien.vn) hoặc thư mục con (tenmien.vn/uu-dai).</p>
                    </div>
                </article>

                <article data-faq-item>
                    <h3>
                        <button type="button" data-faq-btn aria-expanded="false"
                                class="flex w-full items-center justify-between gap-4 py-3.5 sm:py-5 text-left text-[14.5px] sm:text-base font-semibold text-[#172B4D]">
                            <span data-i18n="faq.q7">Không mua gói chăm sóc thì trang có bị tắt không?</span>
                            <span data-faq-icon class="shrink-0 text-xl font-normal text-[#44546F] transition-transform duration-200">+</span>
                        </button>
                    </h3>
                    <div data-faq-body class="hidden pb-4 pr-2 sm:pb-5 sm:pr-8 text-[13.5px] leading-relaxed text-[#44546F] sm:text-sm">
                        <p data-i18n="faq.a7">Không. Bạn sở hữu lâu dài và trang vẫn chạy bình thường.</p>
                    </div>
                </article>
            </div>
        </div>
    </section>

    <!-- Section 07: Contact Split & Dashed Blueprint Form (#F7F8F9) -->
    <section id="register-form" class="border-t border-[#DFE1E6] bg-[#F7F8F9] py-14 sm:py-24 md:py-32">
        <div class="mx-auto grid max-w-6xl items-start gap-7 px-5 sm:gap-12 sm:px-6 lg:grid-cols-12">
            <div class="lg:col-span-5">
                <p data-i18n="form.eyebrow" class="text-[10.5px] font-semibold uppercase tracking-[0.16em] text-[#0C66E4] sm:text-[11px] sm:tracking-[0.18em]">
                    08 - LIÊN HỆ
                </p>
                <h2 data-i18n="form.title" class="mt-2.5 text-[21px] font-bold leading-[1.24] tracking-[-0.025em] text-[#172B4D] sm:mt-3 sm:text-3xl sm:leading-tight sm:tracking-[-0.03em] md:text-4xl">
                    Nhận phương án &amp; báo giá cho trang của bạn.
                </h2>
                <p data-i18n="form.subtitle" class="mt-2.5 text-[14px] leading-relaxed text-[#44546F] sm:mt-4 sm:text-base">
                    Để lại SĐT hoặc nhắn Zalo, phản hồi trong 15 phút.
                </p>

                <div class="mt-5 md:mt-6 md:rounded-2xl md:border md:border-[#DFE1E6] md:bg-white md:p-5">
                    <div class="flex flex-col gap-2.5 sm:flex-row lg:flex-col">
                        <a href="https://zalo.me/0968293081"
                           target="_blank"
                           rel="noopener noreferrer"
                           data-i18n="form.zaloBtn"
                           class="inline-flex min-h-[46px] flex-1 items-center justify-center whitespace-nowrap rounded-full bg-[#0C66E4] px-4 py-2.5 text-[13px] font-semibold text-white transition-colors duration-200 hover:bg-[#0055CC] sm:px-5 sm:text-sm">
                            Nhắn Zalo ngay: 0968 293 081
                        </a>
                        <a href="tel:0968293081"
                           data-i18n="form.callBtn"
                           class="inline-flex min-h-[46px] flex-1 items-center justify-center whitespace-nowrap rounded-full border border-[#DFE1E6] bg-white px-4 py-2.5 text-[13px] font-semibold text-[#172B4D] transition-colors duration-200 hover:border-[#0C66E4] hover:text-[#0C66E4] sm:px-5 sm:text-sm">
                            Gọi trực tiếp: 0968 293 081
                        </a>
                    </div>
                </div>
            </div>

            <div class="lg:col-span-7">
                <div class="canvas-dashed-frame rounded-2xl bg-white p-4 sm:p-8 md:p-10">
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
                            <p id="fullName-error" class="mt-1.5 hidden text-xs font-medium text-rose-600" role="alert"></p>
                        </div>

                        <div>
                            <label for="phone" class="mb-2 block text-sm font-semibold text-[#172B4D]">
                                <span data-i18n="form.phoneLabel">Số điện thoại</span> <span class="text-rose-500">*</span>
                            </label>
                            <input type="tel" id="phone" name="phone" required inputmode="tel" autocomplete="tel"
                                   data-i18n-placeholder="form.phonePlaceholder"
                                   placeholder="Ví dụ: 0912345678"
                                   class="min-h-[48px] w-full rounded-xl border border-[#DFE1E6] bg-[#F7F8F9] px-4 py-3 text-base tabular-nums text-[#172B4D] placeholder-[#44546F]/60 outline-none transition-colors duration-200 focus:border-[#0C66E4] focus:bg-white focus:ring-4 focus:ring-[#0C66E4]/15 sm:text-sm">
                            <p id="phone-error" class="mt-1.5 hidden text-xs font-medium text-rose-600" role="alert"></p>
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

                        <div id="form-feedback" class="hidden rounded-xl border px-4 py-3 text-sm" role="status" aria-live="polite"></div>

                        <button type="submit" id="submit-btn"
                                class="flex min-h-[50px] w-full items-center justify-center rounded-full bg-[#0C66E4] px-6 py-3.5 text-sm font-semibold text-white transition-colors duration-200 hover:bg-[#0055CC] disabled:cursor-not-allowed disabled:opacity-60">
                            <span id="submit-btn-text" data-i18n="form.submit">Gửi yêu cầu tư vấn</span>
                        </button>

                        <p data-i18n="form.promise" class="text-center text-xs text-[#44546F]">
                            Nhắn lại qua Zalo trong 15 phút giờ hành chính · Không spam gọi làm phiền.
                        </p>
                    </form>
                </div>
            </div>
        </div>
    </section>
</main>

<!-- Floating Quick Zalo Pill (Desktop) -->
<a id="floating-zalo-btn"
   href="https://zalo.me/0968293081"
   target="_blank"
   rel="noopener noreferrer"
   class="floating-zalo-btn fixed bottom-[max(1rem,env(safe-area-inset-bottom))] right-4 z-40 hidden min-h-[44px] items-center gap-2 rounded-full bg-[#0C66E4] px-4 py-2.5 text-xs font-semibold text-white transition-colors duration-200 hover:bg-[#0055CC] md:inline-flex">
    <svg class="h-4 w-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
        <path d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z" stroke-linecap="round" stroke-linejoin="round"/>
    </svg>
    <span data-i18n="float.zalo">Nhắn Zalo</span>
</a>

<!-- Sticky Mobile Bottom Action Bar -->
<div id="mobile-sticky-bar"
     class="fixed inset-x-0 bottom-0 z-40 translate-y-full opacity-0 pointer-events-none border-t border-[#DFE1E6] bg-white/95 px-3 pt-2.5 pb-[max(0.625rem,env(safe-area-inset-bottom))] backdrop-blur-md transition-all duration-200 md:hidden">
    <div class="mx-auto flex max-w-md items-center gap-2.5">
        <a href="https://zalo.me/0968293081"
           target="_blank"
           rel="noopener noreferrer"
           data-i18n="mob.zalo"
           class="inline-flex min-h-[46px] flex-1 items-center justify-center rounded-full border border-[#DFE1E6] bg-white px-4 text-[13px] font-semibold text-[#172B4D] active:bg-[#F7F8F9]">
            Nhắn Zalo
        </a>
        <button type="button"
                onclick="window.lsScrollTo('#lead-capture-form')"
                data-i18n="mob.quote"
                class="inline-flex min-h-[46px] flex-[1.35] items-center justify-center rounded-full bg-[#0C66E4] px-4 text-[13px] font-semibold text-white active:bg-[#0055CC]">
            Nhận báo giá
        </button>
    </div>
</div>

<!-- Image Lightbox Modal -->
<div id="image-lightbox-modal"
     class="fixed inset-0 z-[70] hidden items-center justify-center bg-[#172B4D]/85 p-3 backdrop-blur-xs sm:p-6"
     role="dialog"
     aria-modal="true"
     aria-label="Xem ảnh phóng to">
    <button type="button"
            id="lightbox-close-btn"
            aria-label="Đóng ảnh phóng to"
            class="absolute right-4 top-[max(1rem,env(safe-area-inset-top))] inline-flex h-11 w-11 items-center justify-center rounded-full bg-white text-xl font-semibold text-[#172B4D] shadow-md">
        ×
    </button>
    <div class="max-h-[88svh] w-full max-w-5xl overflow-auto rounded-xl bg-white p-1.5 shadow-2xl">
        <img id="lightbox-img" src="" alt="" class="block h-auto w-full rounded-lg">
    </div>
</div>

<!-- Minimalist Footer (#FFFFFF) -->
<footer class="border-t border-[#DFE1E6] bg-[#FFFFFF] px-5 pt-8 pb-[calc(5.25rem+env(safe-area-inset-bottom))] sm:px-6 md:py-10">
    <div class="mx-auto flex max-w-6xl flex-col items-center justify-between gap-3 text-center sm:flex-row sm:gap-4 sm:text-left">
        <a href="${pageContext.request.contextPath}/" class="inline-flex items-baseline text-[18px] tracking-[-0.035em] select-none group">
            <span class="font-bold text-[#0C66E4] transition-colors duration-200 group-hover:text-[#0055CC]">landing</span>
            <span class="font-normal text-[#172B4D]">studio.</span>
        </a>
        <div data-i18n="footer.contact" class="text-xs text-[#44546F]">
            contact@landingstudio.info.vn - Zalo/Hotline: 0968 293 081
        </div>
        <div data-i18n="footer.copy" class="text-xs text-[#44546F]">
            &copy; 2026 landingstudio.
        </div>
    </div>
</footer>

<script>
    window.__LS_PACKAGES__ = <%= packagesJson %>;
</script>
<script src="${pageContext.request.contextPath}/assets/js/i18n.js?v=20261225-cro" defer></script>
<script src="${pageContext.request.contextPath}/assets/js/motion-core.js?v=20261225-cro" defer></script>
</body>
</html>
