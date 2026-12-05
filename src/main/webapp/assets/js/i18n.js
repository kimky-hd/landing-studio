(() => {
    "use strict";

    const STORAGE_KEY = "landingstudio_lang";
    const DEFAULT_LANG = "vi";

    const DICTIONARY = {
        vi: {
            "nav.story": "Sứ mệnh",
            "nav.demos": "Tham khảo",
            "nav.pricing": "Bảng giá",
            "nav.faq": "Hỏi đáp",
            "nav.cta": "Liên hệ",

            "hero.eyebrow": "DỊCH VỤ THIẾT KẾ LANDING PAGE THEO YÊU CẦU",
            "hero.titlePrefix": "Thiết kế Landing Page ",
            "hero.titleItalic": "độc bản",
            "hero.titleSuffix": ", biến lượt xem quảng cáo thành đơn hàng thật.",
            "hero.subtitle": "Không dùng mẫu kéo thả rập khuôn. landingstudio. thiết kế giao diện riêng theo thương hiệu của bạn, lọc sẵn số điện thoại ảo, ghi nhận nguồn quảng cáo và báo khách mới ngay về Zalo, Telegram.",
            "hero.ctaPrimary": "Nhận tư vấn miễn phí",
            "hero.ctaSecondary": "Xem chuẩn thẩm mỹ",

            "canvas.label": "00 - Hệ thống thu khách khép kín",
            "canvas.flow1Title": "Thiết kế riêng theo ngành",
            "canvas.flow1Desc": "Không đụng hàng mẫu kéo thả",
            "canvas.flow2Title": "Lọc số ảo và ghi nguồn Ads",
            "canvas.flow2Desc": "Chỉ nhận số điện thoại thật",
            "canvas.flow3Title": "Báo ngay Zalo và Telegram",
            "canvas.flow3Desc": "Đội Sale gọi chốt kịp lúc",
            "cursor.heroLeft": "Thiết kế - Độc bản",
            "cursor.heroRight": "Zalo - Đơn mới +1",

            "ch2.eyebrow": "01 - SỨ MỆNH CỦA LANDINGSTUDIO.",
            "ch2.title": "Khách hàng đánh giá uy tín doanh nghiệp ngay từ trang đích họ bấm vào.",
            "ch2.p1": "Nhiều doanh nghiệp chi hàng chục triệu chạy Facebook, Google, TikTok nhưng lại dùng các trang mẫu kéo thả làm sẵn na ná nhau. Khách vào xem thấy thiếu chỉn chu nên đóng ngay, còn khách đã gửi số lại nằm chờ trong bảng tính tới cuối ngày.",
            "ch2.p2": "landingstudio. giải quyết trọn vẹn cả hai nút thắt: thiết kế giao diện riêng xứng tầm thương hiệu, đồng thời kết nối thẳng vào hệ thống lọc đơn ảo và báo tin tức thì về Zalo, Telegram cho đội bán hàng.",

            "ch2.tab1.title": "Thiết kế riêng theo thương hiệu",
            "ch2.tab1.sub": "Tạm biệt giao diện kéo thả rập khuôn",
            "ch2.tab2.title": "Lọc số ảo và đo nguồn quảng cáo",
            "ch2.tab2.sub": "Chỉ nhận số thật, rõ khách từ kênh nào",
            "ch2.tab3.title": "Báo đơn tức thì về Zalo và Telegram",
            "ch2.tab3.sub": "Đội Sale nhận tin ngay khi khách bấm gửi",

            "ch2.u1.title": "Tạo cảm giác thương hiệu lớn ngay lần đầu khách ghé thăm.",
            "ch2.u1.desc": "Mỗi ngành hàng như bất động sản, nha khoa, thẩm mỹ hay sự kiện đều có cách kể chuyện khác nhau. Chúng tôi thiết kế bố cục, màu sắc và kiểu chữ riêng thay vì nhồi chữ vào khung có sẵn.",
            "ch2.u1.b1": "- Giao diện thiết kế riêng, không trùng lặp với đối thủ chạy cùng ngành",
            "ch2.u1.b2": "- Hiển thị sắc nét, dễ đọc và dễ bấm trên cả điện thoại lẫn máy tính",
            "ch2.u1.b3": "- Cấu trúc tiêu đề và nội dung chuẩn SEO giúp tìm kiếm Google dễ nhận diện",
            "ch2.u1.oldTag": "Trang mẫu kéo thả phổ thông",
            "ch2.u1.oldNote": "Bố cục giống hàng trăm bên khác, chớp nháy rối mắt, khó tạo lòng tin.",
            "ch2.u1.newTag": "Thiết kế riêng tại landingstudio.",
            "ch2.u1.newTitle": "The Aurelia - Biệt thự hướng biển",
            "ch2.u1.newNote": "Khoảng trắng tinh tế, ảnh sắc nét, tập trung đúng một hành động đăng ký.",

            "ch2.u2.title": "Đội Sale chỉ gọi cho khách thật, chủ doanh nghiệp biết rõ kênh nào ra đơn.",
            "ch2.u2.desc": "Hệ thống tự động kiểm tra định dạng số điện thoại Việt Nam, chặn các lượt gửi tự động từ bot spam và gắn kèm đúng tên chiến dịch khách vừa bấm.",
            "ch2.u2.b1": "- Kiểm tra chuẩn đầu số di động Việt Nam (03, 05, 07, 08, 09) trước khi lưu",
            "ch2.u2.b2": "- Chặn bot phá form ngầm, giữ danh sách khách hàng luôn sạch sẽ",
            "ch2.u2.b3": "- Ghi tự động nguồn Facebook, Google hay TikTok Ads cho từng số điện thoại",
            "ch2.u2.vHeader": "Kiểm tra tự động trước khi đẩy về Sale",
            "ch2.u2.r1Status": "Số hợp lệ",
            "ch2.u2.r1Src": "Nguồn: Facebook Ads",
            "ch2.u2.r2Status": "Đã chặn số ảo",
            "ch2.u2.r2Src": "Không làm phiền Sale",
            "ch2.u2.r3Status": "Số hợp lệ",
            "ch2.u2.r3Src": "Nguồn: Google Search",

            "ch2.u3.title": "Khách vừa điền xong, Zalo và Telegram nhóm Sale ting tin nhắn ngay.",
            "ch2.u3.desc": "Gọi lại trong 2 phút đầu luôn dễ chốt hơn rất nhiều so với để qua hôm sau. Thông tin khách được đẩy song song về điện thoại và lưu an toàn trên hệ thống riêng.",
            "ch2.u3.b1": "- Báo đồng thời qua Zalo và nhóm Telegram của đội kinh doanh",
            "ch2.u3.b2": "- Hiện đủ họ tên, số điện thoại, gói quan tâm và tên chiến dịch Ads",
            "ch2.u3.b3": "- Lưu trữ trên máy chủ riêng, không sợ mất dữ liệu hay bị khóa tài khoản",
            "ch2.u3.formLabel": "Form trên Landing Page",
            "ch2.u3.formSub": "Chị Thảo Vy vừa bấm gửi số điện thoại",
            "ch2.u3.zaloTitle": "Zalo Chủ Doanh Nghiệp",
            "ch2.u3.zaloBody": "Chị Thảo Vy - 0912 *** 678 - Quan tâm: Bọc răng sứ",
            "ch2.u3.teleTitle": "Telegram Nhóm Sale",
            "ch2.u3.teleBody": "Đơn mới từ TikTok Ads - Đã lưu bảng tính",

            "ch3.eyebrow": "02 - CHUẨN THẨM MỸ THAM KHẢO",
            "ch3.title": "Thước đo thẩm mỹ từ các trang web tuyển chọn trên A1.Gallery.",
            "ch3.subtitle": "Thay vì chạy theo kiểu dàn trang chớp nháy rối mắt, đây là chuẩn mực bố cục, khoảng trắng và kiểu chữ mà chúng tôi áp dụng khi thiết kế cho khách hàng.",
            "stage.a1_1": "Fruitful",
            "stage.a1_2": "Duyu Care",
            "stage.a1_3": "Impasto",
            "stage.a1_4": "Markee",
            "stage.desktop": "Máy tính",
            "stage.mobile": "Điện thoại",
            "stage.fullscreen": "Mở trang gốc ↗",
            "stage.loading": "Đang tải trang tham khảo...",
            "a1.previewBtn": "Xem thử",
            "a1.c1.tag": "Tài chính - Kể chuyện tối giản",
            "a1.c1.title": "Fruitful",
            "a1.c2.tag": "Sức khỏe - Typography thanh lịch",
            "a1.c2.title": "Duyu Care",
            "a1.c3.tag": "Ẩm thực - Chữ lớn và nhiếp ảnh",
            "a1.c3.title": "Impasto",
            "a1.c4.tag": "Sáng tạo - Tương phản sắc nét",
            "a1.c4.title": "Markee",

            "ch4.eyebrow": "03 - QUY TRÌNH VÀ BẢNG GIÁ",
            "ch4.title": "Làm gọn qua 4 bước, chi phí rõ ràng ngay từ đầu.",
            "process.s1.title": "01 - Chốt thông điệp bán hàng",
            "process.s1.desc": "Tìm ra điểm đắt giá nhất của sản phẩm và lời hứa khiến khách muốn liên hệ ngay.",
            "process.s2.title": "02 - Thiết kế giao diện riêng",
            "process.s2.desc": "Dựng bố cục, phông chữ và hình ảnh mang bản sắc riêng của thương hiệu bạn.",
            "process.s3.title": "03 - Nối Zalo, Telegram và lọc số ảo",
            "process.s3.desc": "Tích hợp kiểm tra số điện thoại Việt Nam, chặn đơn rác và báo khách về đội Sale.",
            "process.s4.title": "04 - Nghiệm thu và chạy quảng cáo",
            "process.s4.desc": "Gắn sẵn mã theo dõi chiến dịch, kiểm tra thực tế trên điện thoại và bàn giao từ A - Z.",

            "pricing.eyebrow": "BẢNG GIÁ THIẾT KẾ TRỌN GÓI",
            "pricing.title": "Chi phí một lần, sử dụng lâu dài.",
            "pricing.subtitle": "Chọn gói phù hợp để tự động điền xuống mục liên hệ bên dưới.",

            "pricing.p1.name": "Studio Start",
            "pricing.p1.time": "3 ngày",
            "pricing.p1.price": "3.900.000đ",
            "pricing.p1.desc": "Hợp với sản phẩm mới ra mắt hoặc chiến dịch cần lên trang nhanh.",
            "pricing.p1.f1": "- Giao diện thiết kế gọn gàng, không dùng mẫu kéo thả",
            "pricing.p1.f2": "- Form đăng ký có kiểm tra số điện thoại và chặn spam",
            "pricing.p1.f3": "- Tự động ghi nhận nguồn chiến dịch quảng cáo",
            "pricing.p1.f4": "- Lưu danh sách khách hàng an toàn về hệ thống",
            "pricing.p1.btn": "Chọn Studio Start",

            "pricing.p2.badge": "Phổ biến nhất",
            "pricing.p2.name": "Studio Growth",
            "pricing.p2.time": "5 ngày",
            "pricing.p2.price": "6.900.000đ",
            "pricing.p2.desc": "Dành cho doanh nghiệp chạy quảng cáo thường xuyên, cần tối ưu chốt đơn.",
            "pricing.p2.f1": "- Thiết kế riêng theo ngành với hiệu ứng cuộn trang tinh tế",
            "pricing.p2.f2": "- Báo khách đăng ký mới về ngay Zalo và nhóm Telegram",
            "pricing.p2.f3": "- Lọc số điện thoại ảo và ghi rõ nguồn Facebook, Google, TikTok",
            "pricing.p2.f4": "- Cấu trúc tiêu đề chuẩn SEO hỗ trợ tìm kiếm Google",
            "pricing.p2.btn": "Chọn Studio Growth",

            "pricing.p3.name": "Studio Signature",
            "pricing.p3.time": "7 ngày",
            "pricing.p3.price": "11.900.000đ",
            "pricing.p3.desc": "Thiết kế độc bản cho dự án bất động sản, thẩm mỹ viện hoặc sự kiện lớn.",
            "pricing.p3.f1": "- Giao diện độc bản toàn diện, hỗ trợ song ngữ Anh - Việt",
            "pricing.p3.f2": "- Quản lý tập trung nhiều Landing Page cho từng sản phẩm",
            "pricing.p3.f3": "- Báo khách đa kênh Zalo, Telegram và phần mềm bán hàng",
            "pricing.p3.f4": "- Cài đặt hoàn chỉnh và bảo hành kỹ thuật 12 tháng",
            "pricing.p3.btn": "Chọn Studio Signature",

            "care.eyebrow": "04 - CHĂM SÓC SAU BÀN GIAO",
            "care.title": "Hoặc để chúng tôi lo vận hành và cập nhật giúp bạn.",
            "care.freeNote": "Tặng miễn phí 3 tháng đầu cho mọi dự án thiết kế mới.",
            "care.monthly": "Theo Tháng",
            "care.yearly": "Theo Năm -20%",
            "care.perMonth": "/tháng",
            "care.yearlyNote": "Thanh toán theo năm",
            "care.monthlyNote": "Đóng linh hoạt từng tháng",
            "care.btn": "Đăng ký gói này",

            "care.c1.name": "Gói An Tâm",
            "care.c1.f1": "- Duy trì máy chủ ổn định và bảo mật 24/7",
            "care.c1.f2": "- Sao lưu dữ liệu khách hàng định kỳ hàng tuần",
            "care.c1.f3": "- Theo dõi luồng báo khách Zalo và Telegram liên tục",
            "care.c1.f4": "- Hỗ trợ sửa chữ, ảnh, bảng giá 2 lần mỗi tháng",

            "care.c2.badge": "Khuyên dùng",
            "care.c2.name": "Gói Đồng Hành",
            "care.c2.f1": "- Bao gồm toàn bộ quyền lợi của Gói An Tâm",
            "care.c2.f2": "- Đổi banner, ưu đãi không giới hạn trong 4 giờ",
            "care.c2.f3": "- Tặng 1 trang nhân bản theo chiến dịch mới mỗi tháng",
            "care.c2.f4": "- Tổng hợp nguồn khách hàng hiệu quả cuối mỗi tháng",

            "care.c3.name": "Gói Tăng Trưởng",
            "care.c3.f1": "- Phù hợp bên chạy ngân sách quảng cáo lớn quanh năm",
            "care.c3.f2": "- Làm mới giao diện theo từng mùa chiến dịch",
            "care.c3.f3": "- Thử nghiệm tiêu đề và nút đăng ký để tăng tỷ lệ chốt đơn",
            "care.c3.f4": "- Hỗ trợ ưu tiên trực tiếp 24/7 qua Zalo và Telegram",

            "faq.eyebrow": "05 - HỎI ĐÁP",
            "faq.title": "Câu hỏi thường gặp khi thiết kế Landing Page.",
            "faq.q1": "Thiết kế Landing Page tại landingstudio. khác gì với tự làm bằng công cụ kéo thả?",
            "faq.a1": "Giao diện được thiết kế riêng theo đúng nhận diện thương hiệu của bạn nên không bị trùng lặp. Ngoài ra trang được tích hợp sẵn bộ lọc số điện thoại ảo và hệ thống báo khách về Zalo, Telegram mà bạn không cần trả thêm tiền thuê nhiều ứng dụng rời rạc.",
            "faq.q2": "Tính năng lọc số ảo và báo khách về Zalo, Telegram hoạt động ra sao?",
            "faq.a2": "Khi khách bấm gửi, hệ thống kiểm tra đúng đầu số di động Việt Nam và chặn các lượt spam tự động. Đơn hợp lệ sẽ được lưu lại kèm tên chiến dịch quảng cáo và gửi tin nhắn ngay tới Zalo của bạn hoặc nhóm Telegram cho đội Sale gọi chốt.",
            "faq.q3": "Thời gian hoàn thành một Landing Page là bao lâu?",
            "faq.a3": "Tùy theo gói bạn chọn, thời gian thiết kế và kết nối hệ thống từ 3 đến 7 ngày làm việc kể từ lúc hai bên chốt thông điệp và hình ảnh sản phẩm.",
            "faq.q4": "Sau này tôi muốn thay chữ hay cập nhật khuyến mãi thì làm thế nào?",
            "faq.a4": "Bạn sẽ nhận hướng dẫn đầy đủ để tự thay đổi nội dung cơ bản, hoặc chỉ cần nhắn qua Zalo trong thời gian bảo hành hay gói chăm sóc để đội ngũ hỗ trợ cập nhật giúp bạn.",
            "faq.q5": "Chi phí thiết kế trọn gói đã bao gồm gắn mã đo lường quảng cáo chưa?",
            "faq.a5": "Đã bao gồm đầy đủ. Chúng tôi hỗ trợ gắn mã theo dõi chuyển đổi cho Facebook, Google, TikTok và tối ưu các thẻ tiêu đề chuẩn SEO trước khi bàn giao.",

            "form.eyebrow": "06 - LIÊN HỆ",
            "form.title": "Sẵn sàng cho một Landing Page xứng tầm thương hiệu của bạn?",
            "form.subtitle": "Để lại số điện thoại, mình sẽ nhắn Zalo hoặc gọi trao đổi trực tiếp phương án thiết kế và báo khách phù hợp nhất cho bạn.",
            "form.nameLabel": "Họ và tên",
            "form.namePlaceholder": "Ví dụ: Nguyễn Văn An",
            "form.phoneLabel": "Số điện thoại",
            "form.phonePlaceholder": "Ví dụ: 0912345678",
            "form.noteLabel": "Gói quan tâm hoặc nhu cầu của bạn",
            "form.notePlaceholder": "Ví dụ: Mình muốn thiết kế Landing Page chạy Ads cho nha khoa...",
            "form.submit": "Gửi yêu cầu tư vấn",
            "form.submitting": "Đang gửi...",
            "form.success": "Đã nhận thông tin! Mình sẽ liên hệ lại với bạn ngay.",
            "form.errorGeneric": "Có lỗi nhỏ khi gửi thông tin, bạn kiểm tra lại số điện thoại nhé.",
            "form.errorNetwork": "Không kết nối được máy chủ, bạn vui lòng thử lại sau ít phút.",
            "form.planPrefix": "Mình quan tâm gói: ",

            "footer.contact": "contact@landingstudio.vn - Zalo/Hotline: 0968 293 081",
            "footer.copy": "© 2026 landingstudio."
        },
        en: {
            "nav.story": "Mission",
            "nav.demos": "References",
            "nav.pricing": "Pricing",
            "nav.faq": "FAQ",
            "nav.cta": "Contact",

            "hero.eyebrow": "BESPOKE LANDING PAGE STUDIO",
            "hero.titlePrefix": "Bespoke Landing Pages ",
            "hero.titleItalic": "built to convert",
            "hero.titleSuffix": " paid traffic into real sales inquiries.",
            "hero.subtitle": "No cookie-cutter templates. landingstudio. crafts custom pages tailored to your brand, filters fake phone numbers, tracks ad sources, and sends new leads straight to your Zalo and Telegram.",
            "hero.ctaPrimary": "Get a free consultation",
            "hero.ctaSecondary": "View references",

            "canvas.label": "00 - End-to-end lead system",
            "canvas.flow1Title": "Custom brand design",
            "canvas.flow1Desc": "Never recycled templates",
            "canvas.flow2Title": "Spam filter and ad tracking",
            "canvas.flow2Desc": "Verified phones and UTM source",
            "canvas.flow3Title": "Instant Zalo and Telegram alert",
            "canvas.flow3Desc": "Sales calls while interest is hot",
            "cursor.heroLeft": "Design - Custom",
            "cursor.heroRight": "Zalo - New lead +1",

            "ch2.eyebrow": "01 - OUR MISSION",
            "ch2.title": "Buyers judge your brand credibility the second they land on your page.",
            "ch2.p1": "Many businesses spend heavily on Facebook, Google, and TikTok ads only to send prospects to generic drag-and-drop pages. Visitors leave unimpressed, while real inquiries sit untouched in spreadsheets until evening.",
            "ch2.p2": "landingstudio. solves both bottlenecks: we craft original pages worthy of your brand and connect them directly to spam-filtered, real-time Zalo and Telegram lead alerts.",

            "ch2.tab1.title": "Custom brand-first design",
            "ch2.tab1.sub": "Beyond generic template builders",
            "ch2.tab2.title": "Spam filter and campaign tracking",
            "ch2.tab2.sub": "Valid phone check with source tagging",
            "ch2.tab3.title": "Instant Zalo and Telegram alerts",
            "ch2.tab3.sub": "Your sales team reacts immediately",

            "ch2.u1.title": "Look like a category leader from the very first click.",
            "ch2.u1.desc": "Real estate, clinics, education, and flagship events each persuade differently. We build tailored layouts and typography instead of forcing your offer into a recycled template.",
            "ch2.u1.b1": "- Original visual direction distinct from competing advertisers",
            "ch2.u1.b2": "- Crisp, comfortable reading across phones and desktop screens",
            "ch2.u1.b3": "- Clean SEO heading structure ready for Google indexing",
            "ch2.u1.oldTag": "Generic template builder",
            "ch2.u1.oldNote": "Same layout as hundreds of competitors, noisy banners, weak trust.",
            "ch2.u1.newTag": "Custom craft by landingstudio.",
            "ch2.u1.newTitle": "The Aurelia - Oceanfront Villas",
            "ch2.u1.newNote": "Intentional whitespace, crisp visuals, one clear path to inquire.",

            "ch2.u2.title": "Sales calls real prospects, and you see which ads actually pay off.",
            "ch2.u2.desc": "Our lead gateway validates Vietnamese phone formats automatically, silently blocks spam bots, and tags every inquiry with its exact campaign source.",
            "ch2.u2.b1": "- Validates real Vietnamese mobile prefixes before saving",
            "ch2.u2.b2": "- Silent honeypot protection keeps your lead sheet clean",
            "ch2.u2.b3": "- Automatically logs Facebook, Google, or TikTok campaign source",
            "ch2.u2.vHeader": "Automated lead verification before dispatch",
            "ch2.u2.r1Status": "Valid",
            "ch2.u2.r1Src": "Source: Facebook Ads",
            "ch2.u2.r2Status": "Spam blocked",
            "ch2.u2.r2Src": "Filtered automatically",
            "ch2.u2.r3Status": "Valid",
            "ch2.u2.r3Src": "Source: Google Search",

            "ch2.u3.title": "The moment they submit, your Zalo and Telegram group ping at once.",
            "ch2.u3.desc": "Calling back within two minutes dramatically outperforms replying hours later. Leads route straight to your phones while saving safely to your database.",
            "ch2.u3.b1": "- Simultaneous alerts to Zalo and your Telegram sales group",
            "ch2.u3.b2": "- Includes name, phone, requested package, and ad source",
            "ch2.u3.b3": "- Stored safely on dedicated infrastructure you control",
            "ch2.u3.formLabel": "Landing Page Form",
            "ch2.u3.formSub": "Thao Vy just submitted her inquiry",
            "ch2.u3.zaloTitle": "Owner Zalo Alert",
            "ch2.u3.zaloBody": "Thao Vy - 0912 *** 678 - Inquiry: Porcelain Veneers",
            "ch2.u3.teleTitle": "Sales Telegram Group",
            "ch2.u3.teleBody": "New TikTok Ads lead - Synced to sheet",

            "ch3.eyebrow": "02 - DESIGN BENCHMARKS",
            "ch3.title": "Visual craft benchmarked against standout sites on A1.Gallery.",
            "ch3.subtitle": "Instead of noisy flash-sale templates, these four sites from A1.Gallery represent the restraint, typography, and clarity we bring to client pages.",
            "stage.a1_1": "Fruitful",
            "stage.a1_2": "Duyu Care",
            "stage.a1_3": "Impasto",
            "stage.a1_4": "Markee",
            "stage.desktop": "Desktop",
            "stage.mobile": "Mobile",
            "stage.fullscreen": "Visit site ↗",
            "stage.loading": "Loading reference...",
            "a1.previewBtn": "Preview",
            "a1.c1.tag": "Finance - Minimal Scrollytelling",
            "a1.c1.title": "Fruitful",
            "a1.c2.tag": "Health - Editorial Typography",
            "a1.c2.title": "Duyu Care",
            "a1.c3.tag": "Food - Bold Type and Photo",
            "a1.c3.title": "Impasto",
            "a1.c4.tag": "Creative - High Contrast",
            "a1.c4.title": "Markee",

            "ch4.eyebrow": "03 - PROCESS AND PRICING",
            "ch4.title": "Four simple steps, transparent one-time pricing.",
            "process.s1.title": "01 - Clarify sales offer",
            "process.s1.desc": "Pinpoint your strongest product value and the promise that makes visitors inquire.",
            "process.s2.title": "02 - Design bespoke layout",
            "process.s2.desc": "Craft custom hierarchy, typography, and imagery unique to your brand.",
            "process.s3.title": "03 - Connect alerts and filter",
            "process.s3.desc": "Enable Vietnamese phone validation, spam blocking, and Zalo plus Telegram alerts.",
            "process.s4.title": "04 - QA and ad launch",
            "process.s4.desc": "Attach ad tracking codes, verify mobile display, and hand over cleanly.",

            "pricing.eyebrow": "LANDING PAGE DESIGN PACKAGES",
            "pricing.title": "One-time pricing, built to last.",
            "pricing.subtitle": "Pick a package below to pre-fill your contact request automatically.",

            "pricing.p1.name": "Studio Start",
            "pricing.p1.time": "3 days",
            "pricing.p1.price": "3,900,000đ",
            "pricing.p1.desc": "Ideal for new product launches or fast campaign tests.",
            "pricing.p1.f1": "- Custom clean design without drag-and-drop templates",
            "pricing.p1.f2": "- Lead form with phone validation and spam filtering",
            "pricing.p1.f3": "- Automatic ad campaign source tagging",
            "pricing.p1.f4": "- Safe inquiry storage synced to your system",
            "pricing.p1.btn": "Select Studio Start",

            "pricing.p2.badge": "Most Popular",
            "pricing.p2.name": "Studio Growth",
            "pricing.p2.time": "5 days",
            "pricing.p2.price": "6,900,000đ",
            "pricing.p2.desc": "Built for businesses running ongoing paid ads needing higher inquiries.",
            "pricing.p2.f1": "- Custom industry design with refined scroll pacing",
            "pricing.p2.f2": "- Instant lead alerts sent to both Zalo and Telegram",
            "pricing.p2.f3": "- Spam phone filter plus Facebook, Google, TikTok tagging",
            "pricing.p2.f4": "- SEO-friendly heading hierarchy ready for Google Search",
            "pricing.p2.btn": "Select Studio Growth",

            "pricing.p3.name": "Studio Signature",
            "pricing.p3.time": "7 days",
            "pricing.p3.price": "11,900,000đ",
            "pricing.p3.desc": "Bespoke design for real estate, clinics, dental centers, and major events.",
            "pricing.p3.f1": "- Flagship original design with bilingual VI - EN support",
            "pricing.p3.f2": "- Centralized management for multiple product pages",
            "pricing.p3.f3": "- Multi-channel alerts across Zalo, Telegram, and CRM",
            "pricing.p3.f4": "- Complete setup and 12-month technical warranty",
            "pricing.p3.btn": "Select Studio Signature",

            "care.eyebrow": "04 - POST-LAUNCH CARE",
            "care.title": "Or let us handle updates and uptime for you.",
            "care.freeNote": "Includes 3 months free with every new design project.",
            "care.monthly": "Monthly",
            "care.yearly": "Annual -20%",
            "care.perMonth": "/mo",
            "care.yearlyNote": "Billed annually",
            "care.monthlyNote": "Flexible monthly billing",
            "care.btn": "Select this plan",

            "care.c1.name": "Care Basic",
            "care.c1.f1": "- Reliable hosting and 24/7 security upkeep",
            "care.c1.f2": "- Weekly automated customer backups",
            "care.c1.f3": "- Continuous Zalo and Telegram alert monitoring",
            "care.c1.f4": "- Up to 2 text, photo, or price edits per month",

            "care.c2.badge": "Recommended",
            "care.c2.name": "Care Growth",
            "care.c2.f1": "- Includes all Care Basic benefits",
            "care.c2.f2": "- Unlimited banner and promo edits within 4 hours",
            "care.c2.f3": "- 1 complimentary cloned campaign page per month",
            "care.c2.f4": "- Monthly summary of top ad channels",

            "care.c3.name": "Care Scale",
            "care.c3.f1": "- Built for high-budget advertisers year-round",
            "care.c3.f2": "- Seasonal visual refreshes per campaign",
            "care.c3.f3": "- Headline and CTA tests to lift conversions",
            "care.c3.f4": "- Priority 24/7 direct Zalo and Telegram support",

            "faq.eyebrow": "05 - FAQ",
            "faq.title": "Frequently asked questions about Landing Page design.",
            "faq.q1": "How is landingstudio. different from using a drag-and-drop builder?",
            "faq.a1": "Every page is custom designed to match your brand instead of reusing a crowded template. It also includes built-in Vietnamese phone validation, spam filtering, and instant Zalo plus Telegram lead routing without extra monthly tool fees.",
            "faq.q2": "How do spam filtering and Zalo or Telegram alerts work?",
            "faq.a2": "When a visitor submits, our gateway verifies real Vietnamese phone formats and blocks automated bots silently. Qualified inquiries save with their exact ad campaign source and alert your Zalo and Telegram sales group immediately.",
            "faq.q3": "How long does it take to launch a Landing Page?",
            "faq.a3": "Depending on the package, full design and alert integration take 3 to 7 business days once we align on your offer and visuals.",
            "faq.q4": "Can I easily update text or promotions after launch?",
            "faq.a4": "Yes. You receive clear documentation for basic updates, or you can message us on Zalo during your warranty or care plan and we handle edits for you.",
            "faq.q5": "Does package pricing include ad tracking setup?",
            "faq.a5": "Yes. Before handover, we wire conversion tracking for Facebook, Google, and TikTok along with clean SEO headings.",

            "form.eyebrow": "06 - CONTACT",
            "form.title": "Ready for a Landing Page worthy of your brand?",
            "form.subtitle": "Leave your phone number and we will message on Zalo or call directly with the cleanest design and lead alert plan for you.",
            "form.nameLabel": "Full Name",
            "form.namePlaceholder": "e.g. Alex Nguyen",
            "form.phoneLabel": "Phone Number",
            "form.phonePlaceholder": "e.g. 0912345678",
            "form.noteLabel": "Interested Package or Needs",
            "form.notePlaceholder": "e.g. I need a custom Landing Page for dental clinic ads...",
            "form.submit": "Send Request",
            "form.submitting": "Sending...",
            "form.success": "Received! We will reach out to you shortly.",
            "form.errorGeneric": "Something went wrong. Please double check your phone number.",
            "form.errorNetwork": "Could not reach the server. Please try again shortly.",
            "form.planPrefix": "Interested in: ",

            "footer.contact": "contact@landingstudio.vn - Zalo/Hotline: 0968 293 081",
            "footer.copy": "© 2026 landingstudio."
        }
    };

    let currentLang = DEFAULT_LANG;

    const getStoredLang = () => {
        try {
            const saved = localStorage.getItem(STORAGE_KEY);
            return saved === "en" || saved === "vi" ? saved : DEFAULT_LANG;
        } catch (e) {
            return DEFAULT_LANG;
        }
    };

    const translate = (key) => {
        const table = DICTIONARY[currentLang] || DICTIONARY[DEFAULT_LANG];
        return table[key] !== undefined ? table[key] : (DICTIONARY[DEFAULT_LANG][key] || key);
    };

    const updateToggleButtons = (lang) => {
        document.querySelectorAll("[data-lang-btn]").forEach((btn) => {
            const isActive = btn.getAttribute("data-lang-btn") === lang;
            btn.setAttribute("aria-pressed", isActive ? "true" : "false");
            btn.classList.toggle("bg-white", isActive);
            btn.classList.toggle("text-[#0C66E4]", isActive);
            btn.classList.toggle("font-semibold", isActive);
            btn.classList.toggle("shadow-xs", isActive);
            btn.classList.toggle("text-[#44546F]", !isActive);
            btn.classList.toggle("font-medium", !isActive);
        });
    };

    const applyTranslations = (lang, skipDomIfVi) => {
        currentLang = lang === "en" ? "en" : "vi";
        document.documentElement.setAttribute("lang", currentLang);

        try {
            localStorage.setItem(STORAGE_KEY, currentLang);
        } catch (e) {
            // Ignore storage restrictions
        }

        if (!(skipDomIfVi && currentLang === "vi")) {
            document.querySelectorAll("[data-i18n]").forEach((el) => {
                const key = el.getAttribute("data-i18n");
                if (key) {
                    el.textContent = translate(key);
                }
            });

            document.querySelectorAll("[data-i18n-placeholder]").forEach((el) => {
                const key = el.getAttribute("data-i18n-placeholder");
                if (key) {
                    el.setAttribute("placeholder", translate(key));
                }
            });
        }

        updateToggleButtons(currentLang);
        document.dispatchEvent(new CustomEvent("landingstudio:langchange", { detail: { lang: currentLang } }));
    };

    const initI18n = () => {
        const initialLang = getStoredLang();
        applyTranslations(initialLang, true);

        document.querySelectorAll("[data-lang-btn]").forEach((btn) => {
            btn.addEventListener("click", () => {
                const targetLang = btn.getAttribute("data-lang-btn");
                if (targetLang && targetLang !== currentLang) {
                    applyTranslations(targetLang, false);
                }
            });
        });
    };

    window.landingStudioI18n = {
        setLanguage: (lang) => applyTranslations(lang, false),
        getLanguage: () => currentLang,
        t: translate
    };

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initI18n);
    } else {
        initI18n();
    }
})();
