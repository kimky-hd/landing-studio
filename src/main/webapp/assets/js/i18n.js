(() => {
    "use strict";

    const STORAGE_KEY = "landingstudio_lang";
    const DEFAULT_LANG = "vi";

    const DICTIONARY = {
        vi: {
            "nav.story": "Giải pháp",
            "nav.why": "Điểm khác biệt",
            "nav.demos": "Mẫu thực tế",
            "nav.pricing": "Bảng giá",
            "nav.care": "Chăm sóc",
            "nav.faq": "Hỏi đáp",
            "nav.cta": "Tư vấn làm trang",

            "hero.badge": "DỊCH VỤ THIẾT KẾ LANDING PAGE CHỐT ĐƠN",
            "hero.titlePrefix": "Thiết kế Landing Page ",
            "hero.titleItalic": "đủ cuốn",
            "hero.titleSuffix": " để khách xem xong là muốn để lại số.",
            "hero.subtitle": "Thay vì gửi khách chạy quảng cáo vào một trang web rối mắt, landingstudio. dựng sẵn cho bạn một Landing Page gọn đẹp, mở mượt trên điện thoại và báo khách mới về Zalo chỉ trong 1 giây.",
            "hero.ctaPrimary": "Tư vấn cho tôi",
            "hero.ctaSecondary": "Xem 3 mẫu thật",

            "canvas.flowPill": "✦ Cách một Landing Page kéo khách ở lại",
            "canvas.flow1Title": "Nổi bật trong 3 giây đầu",
            "canvas.flow1Desc": "Khách thấy ngay thứ họ cần, không bỏ đi",
            "canvas.flow2Title": "Kể chuyện mạch lạc",
            "canvas.flow2Desc": "Đọc mượt trên màn hình điện thoại",
            "canvas.flow3Title": "Ting Zalo ngay khi gửi",
            "canvas.flow3Desc": "Sale gọi chốt đơn khi khách còn nhớ",
            "cursor.heroLeft": "Bố cục · Sắp xếp điểm nhấn",
            "cursor.heroRight": "Zalo · Khách mới +1",

            "ch1.eyebrow": "01 · VÌ SAO QUẢNG CÁO CHƯA RA ĐƠN",
            "ch1.title": "Khách bấm vào quảng cáo, liếc qua 3 giây rồi lặng lẽ đóng lại.",
            "ch1.p1": "Tiền chạy Facebook, Google hay TikTok Ads vẫn trừ đều mỗi ngày. Nhưng khi khách bấm vào link, nhiều trang web tải chậm, chữ nhỏ li ti và nhồi nhét quá nhiều thứ chẳng liên quan.",
            "ch1.p2": "Người mua không có thời gian để tự mày mò. Chỉ cần thấy rối hoặc phải chờ vài giây trên 4G, họ thoát ra ngay và bạn mất trắng tiền cho lượt bấm đó.",

            "ch2.eyebrow": "02 · SỨ MỆNH CỦA LANDINGSTUDIO.",
            "ch2.title": "Chúng tôi không chỉ làm web cho đẹp. Chúng tôi thiết kế Landing Page để ra đơn.",
            "ch2.mission": "Mỗi trang được dựng ra với một nhiệm vụ duy nhất: giúp khách hàng hiểu nhanh giá trị sản phẩm, tin tưởng bạn và bấm gửi thông tin dễ dàng.",

            "ch2.step1Pill": "01 · Ấn tượng 3s",
            "ch2.step2Pill": "02 · Thuyết phục",
            "ch2.step3Pill": "03 · Chốt về Zalo",

            "ch2.b1.label": "CHẶNG 01 · ẤN TƯỢNG ĐẦU",
            "ch2.b1.title": "Khách vừa bấm vào là thấy đúng điều họ tìm",
            "ch2.b1.desc": "Hình ảnh mở ra sáng rõ trên 4G, tiêu đề nói thẳng vào lợi ích chính. Không menu thừa, không quảng cáo rối mắt kéo khách đi nơi khác.",
            "ch2.b1.tag": "Thay vì trang chậm gây thoát -> Mở gọn sáng ngay tức thì",

            "ch2.b2.label": "CHẶNG 02 · DẪN DẮT TÂM LÝ",
            "ch2.b2.title": "Cuộn tới đâu, bớt nghi ngờ tới đó",
            "ch2.b2.desc": "Nội dung sắp theo đúng mạch suy nghĩ của người mua: giải quyết nỗi lo, đưa ảnh thật và phản hồi thật, rồi mới đặt nút đăng ký ngay tầm ngón tay cái.",
            "ch2.b2.tag": "Chữ thoáng dễ đọc -> Khách tự tin bấm đăng ký",

            "ch2.b3.label": "CHẶNG 03 · KHÔNG SÓT KHÁCH",
            "ch2.b3.title": "Khách vừa gửi số, Zalo báo về máy bạn ngay",
            "ch2.b3.desc": "Không phải chờ mở file Excel hay đợi kiểm tra cuối ngày. Điện thoại của bạn nhận tin nhắn Zalo lập tức kèm đúng tên chiến dịch khách vừa bấm.",
            "ch2.b3.tag": "Báo tin sau 1 giây -> Gọi chốt đơn trước đối thủ",

            "ch2.s1.badge": "Trải nghiệm trên điện thoại",
            "ch2.s1.oldLabel": "Trang cũ rối mắt",
            "ch2.s1.oldText": "Tải chậm, chữ dày đặc -> Thoát sau 3s",
            "ch2.s1.newLabel": "Landing Page chuẩn",
            "ch2.s1.newText": "The Aurelia — Căn hộ hướng biển mở bán đợt 1",
            "ch2.s1.newSub": "Hình ảnh sắc nét, lời hứa rõ ràng ngay màn hình đầu tiên.",
            "ch2.s1.float": "Mở mượt 4G · Giữ trọn 3 giây đầu",

            "ch2.s2.badge": "Cấu trúc giữ nhịp đọc",
            "ch2.s2.title": "Điều gì khiến khách hàng sẵn sàng để lại số?",
            "ch2.s2.step1": "01 · Nói đúng vấn đề khách đang gặp",
            "ch2.s2.step2": "02 · Ảnh thực tế & cam kết rõ bằng văn bản",
            "ch2.s2.step3": "03 · Nút bấm lớn ngay tầm ngón tay cái",
            "ch2.s2.cta": "Nhận bảng giá & ưu đãi riêng",
            "ch2.s2.float": "Mạch đọc tự nhiên · Bấm mượt trên mobile",

            "ch2.s3.badge": "Đồng bộ tức thì về Zalo",
            "ch2.s3.submitted": "Khách vừa hoàn tất biểu mẫu trên Landing Page ✓",
            "ch2.s3.app": "Zalo Thông Báo",
            "ch2.s3.time": "Vừa xong",
            "ch2.s3.title": "+1 Khách mới quan tâm sản phẩm",
            "ch2.s3.desc": "Chị Thảo Vy · 0912 *** 678 · Bọc răng sứ · Nguồn: TikTok Ads",
            "ch2.s3.action": "Gọi lại ngay khi khách còn nhớ",
            "ch2.s3.float": "Ting Zalo sau 1 giây · Không rơi rụng đơn",

            "bento.eyebrow": "VÌ SAO LANDING PAGE RIÊNG THẮNG THẾ",
            "bento.title": "Một trang chuyên biệt làm tốt hơn cả một website cồng kềnh khi chạy Ads.",
            "bento.subtitle": "Mọi chi tiết trên Landing Page đều được tính toán để biến người xem quảng cáo thành cuộc gọi tư vấn.",
            "bento.c1.tag": "Tập trung 100% mục tiêu",
            "bento.c1.title": "Một trang, một thông điệp, một hành động chốt đơn duy nhất.",
            "bento.c1.desc": "Loại bỏ hàng tá thanh menu và tin tức dư thừa khiến khách phân tâm. Người xem chỉ đi theo một con đường thẳng tới form đăng ký hoặc nút gọi.",
            "bento.c1.chip1": "✓ Không menu gây xao nhãng",
            "bento.c1.chip2": "✓ Tập trung đúng 1 sản phẩm chủ lực",
            "bento.c2.tag": "Báo khách tự động",
            "bento.c2.title": "Khách vừa gửi, bạn nhận tin Zalo liền tay.",
            "bento.c2.desc": "Gọi lại trong 2 phút đầu giúp tăng mạnh tỷ lệ chốt đơn so với việc để qua ngày hôm sau.",
            "bento.c2.notifTitle": "Khách mới từ Facebook Ads",
            "bento.c2.notifSub": "Anh Minh Đức · 0908 *** 321 · Đã lưu về Google Sheets",
            "bento.c3.tag": "Ưu tiên di động",
            "bento.c3.title": "Thiết kế vừa vặn ngón tay cái trên 4G.",
            "bento.c3.desc": "Hơn 85% khách bấm quảng cáo lướt bằng điện thoại. Chúng tôi căn từng cỡ chữ, ảnh và nút bấm trên màn hình dọc trước tiên.",
            "bento.c3.stat": "85%+",
            "bento.c3.statLabel": "Khách chạy Ads xem qua điện thoại",
            "bento.c4.tag": "Đo lường minh bạch",
            "bento.c4.title": "Biết rõ khách hàng đến từ chiến dịch nào.",
            "bento.c4.desc": "Tự động ghi nhận nguồn Facebook, Google hay TikTok và đổ gọn gàng về bảng tính của bạn. Quảng cáo nào ra đơn nhiều, bạn thấy ngay để tăng ngân sách.",
            "bento.c4.src1": "Facebook Ads · 18 khách",
            "bento.c4.src2": "Google Search · 11 khách",
            "bento.c4.src3": "TikTok Ads · 14 khách",

            "ch3.eyebrow": "03 · MẪU THỰC TẾ",
            "ch3.title": "Xem trước 3 mẫu Landing Page thực tế theo từng ngành.",
            "ch3.subtitle": "Bấm chuyển qua lại giữa các ngành hoặc đổi sang chế độ Điện thoại để tự kiểm chứng độ mượt.",
            "stage.demo1": "Bất động sản (The Aurelia)",
            "stage.demo2": "Thẩm mỹ viện (Aura Clinic)",
            "stage.demo3": "Sự kiện (NextGen Summit)",
            "stage.desktop": "Máy tính",
            "stage.mobile": "Điện thoại",
            "stage.fullscreen": "Mở toàn màn hình ↗",
            "stage.loading": "Đang mở trang mẫu...",
            "work.previewCta": "Xem trang này ↗",
            "work.item1.tag": "Bất động sản hạng sang",
            "work.item1.title": "THE AURELIA RESIDENCES",
            "work.item2.tag": "Thẩm mỹ viện & Nha khoa",
            "work.item2.title": "AURA CLINIC",
            "work.item3.tag": "Hội nghị & Sự kiện lớn",
            "work.item3.title": "NEXTGEN SUMMIT 2026",

            "ch4.eyebrow": "04 · QUY TRÌNH LÀM VIỆC",
            "ch4.title": "Từ lúc trao đổi tới lúc chạy quảng cáo chỉ qua 4 bước gọn.",
            "process.s1.title": "01. Hiểu rõ sản phẩm & tệp khách",
            "process.s1.desc": "Cùng bạn chắt lọc điểm đắt giá nhất và những băn khoăn khách hay hỏi trước khi mua.",
            "process.s2.title": "02. Dựng bố cục & lời chào hàng",
            "process.s2.desc": "Viết câu chữ tự nhiên, chia nhịp gọn gàng để khách lướt trên điện thoại không thấy ngán.",
            "process.s3.title": "03. Hoàn thiện hiệu ứng & nối Zalo",
            "process.s3.desc": "Thêm chuyển động vừa mắt để dẫn hướng người đọc và gắn sẵn hệ thống báo khách về Zalo.",
            "process.s4.title": "04. Kiểm tra thực tế & lên Ads",
            "process.s4.desc": "Kiểm tra tốc độ tải trên 4G, gắn mã theo dõi quảng cáo và hướng dẫn bạn vận hành từ A–Z.",

            "pricing.eyebrow": "BẢNG GIÁ THIẾT KẾ LANDING PAGE",
            "pricing.title": "Chi phí minh bạch một lần, dùng lâu dài cho nhiều chiến dịch.",
            "pricing.subtitle": "Chọn gói phù hợp — thông tin sẽ tự động điền xuống mục đăng ký bên dưới.",
            "canvas.recommendedPill": "✦ Gói Được Chọn Nhiều Nhất",

            "pricing.p1.name": "Studio Start",
            "pricing.p1.time": "Xong trong 3 ngày",
            "pricing.p1.price": "3.900.000đ",
            "pricing.p1.desc": "Hợp với sản phẩm mới ra mắt hoặc chiến dịch cần lên trang nhanh để thử thị trường.",
            "pricing.p1.f1": "✓ Giao diện gọn sạch, hiển thị mượt trên mọi điện thoại",
            "pricing.p1.f2": "✓ Form đăng ký kèm bộ lọc tin nhắn rác tự động",
            "pricing.p1.f3": "✓ Tự ghi nhận khách đến từ nguồn quảng cáo nào",
            "pricing.p1.f4": "✓ Lưu danh sách khách an toàn & đổ về bảng tính",
            "pricing.p1.btn": "Chọn Studio Start",

            "pricing.p2.badge": "Phổ biến nhất",
            "pricing.p2.name": "Studio Growth",
            "pricing.p2.time": "Xong trong 5 ngày",
            "pricing.p2.price": "6.900.000đ",
            "pricing.p2.desc": "Dành cho doanh nghiệp chạy quảng cáo thường xuyên, cần tối ưu tỷ lệ để lại số.",
            "pricing.p2.f1": "✓ Kịch bản & chuyển động thiết kế riêng theo ngành hàng",
            "pricing.p2.f2": "✓ Báo khách đăng ký mới về Zalo ngay trong 1 giây",
            "pricing.p2.f3": "✓ Tự đồng bộ khách mới về Google Sheets / CRM",
            "pricing.p2.f4": "✓ Mở trang tức thì trên 4G & tối ưu tìm kiếm Google",
            "pricing.p2.btn": "Chọn Studio Growth",

            "pricing.p3.name": "Studio Signature",
            "pricing.p3.time": "Xong trong 7 ngày",
            "pricing.p3.price": "11.900.000đ",
            "pricing.p3.desc": "Thiết kế độc bản cho dự án bất động sản, thẩm mỹ viện, nha khoa hoặc sự kiện lớn.",
            "pricing.p3.f1": "✓ Giao diện độc bản & hỗ trợ song ngữ Anh – Việt",
            "pricing.p3.f2": "✓ Quản lý tập trung nhiều Landing Page theo từng sản phẩm",
            "pricing.p3.f3": "✓ Báo khách tức thì qua Zalo & phần mềm bán hàng",
            "pricing.p3.f4": "✓ Cài đặt hoàn chỉnh & bảo hành kỹ thuật 12 tháng",
            "pricing.p3.btn": "Chọn Studio Signature",

            "care.eyebrow": "CHĂM SÓC & VẬN HÀNH SAU BÀN GIAO",
            "care.title": "Hoặc để chúng tôi lo phần kỹ thuật & cập nhật giúp bạn.",
            "care.freeNote": "Tặng miễn phí 3 tháng đầu cho mọi dự án thiết kế mới",
            "care.monthly": "Theo Tháng",
            "care.yearly": "Theo Năm",
            "care.saveBadge": "Tiết kiệm 20%",
            "care.perMonth": "/tháng",
            "care.yearlyNote": "Thanh toán theo năm",
            "care.monthlyNote": "Đóng linh hoạt từng tháng",
            "care.btn": "Đăng ký gói này",

            "care.c1.name": "Gói An Tâm",
            "care.c1.f1": "✓ Duy trì máy chủ ổn định & bảo mật 24/7",
            "care.c1.f2": "✓ Sao lưu dữ liệu khách hàng định kỳ hàng tuần",
            "care.c1.f3": "✓ Theo dõi đường truyền báo khách Zalo liên tục",
            "care.c1.f4": "✓ Hỗ trợ thay đổi chữ, ảnh, bảng giá 2 lần/tháng",

            "care.c2.badge": "Khuyên dùng",
            "care.c2.name": "Gói Đồng Hành",
            "care.c2.f1": "✓ Có đủ mọi quyền lợi của Gói An Tâm",
            "care.c2.f2": "✓ Đổi banner, ưu đãi không giới hạn (xong trong 4 giờ)",
            "care.c2.f3": "✓ Tặng 1 trang nhân bản theo chiến dịch mới mỗi tháng",
            "care.c2.f4": "✓ Tổng hợp nguồn khách hàng hiệu quả cuối mỗi tháng",

            "care.c3.name": "Gói Tăng Trưởng",
            "care.c3.f1": "✓ Phù hợp bên chạy ngân sách quảng cáo lớn quanh năm",
            "care.c3.f2": "✓ Làm mới giao diện theo từng mùa (Tết, Flash Sale, Ra mắt)",
            "care.c3.f3": "✓ Thử nghiệm tối ưu tiêu đề & nút bấm để tăng tỷ lệ gửi số",
            "care.c3.f4": "✓ Hỗ trợ ưu tiên trực tiếp 24/7 qua Zalo & Điện thoại",

            "faq.eyebrow": "GIẢI ĐÁP NHANH",
            "faq.title": "Những câu hỏi khách hàng hay hỏi nhất trước khi bắt đầu.",
            "faq.q1": "Thiết kế Landing Page mất bao lâu thì xong?",
            "faq.a1": "Tùy gói bạn chọn, thời gian hoàn thiện thường từ 3 đến 7 ngày làm việc kể từ lúc hai bên thống nhất nội dung và hình ảnh sản phẩm. Các chiến dịch cần chạy gấp có thể trao đổi để ưu tiên tiến độ.",
            "faq.q2": "Tôi không rành kỹ thuật, sau này muốn sửa chữ hay đổi khuyến mãi có dễ không?",
            "faq.a2": "Hoàn toàn dễ. Bạn được bàn giao hướng dẫn cụ thể để tự thay nội dung cơ bản, hoặc chỉ cần nhắn qua Zalo trong thời gian bảo hành / gói chăm sóc là đội ngũ của chúng tôi cập nhật giúp bạn ngay.",
            "faq.q3": "Tính năng báo khách về Zalo hoạt động như thế nào?",
            "faq.a3": "Ngay khoảnh khắc khách bấm gửi form trên Landing Page, thông tin gồm tên, số điện thoại, ghi chú và tên chiến dịch quảng cáo sẽ tự động gửi về tin nhắn Zalo của bạn và đồng thời lưu vào bảng tính quản lý.",
            "faq.q4": "Tôi đã có website công ty rồi thì có cần làm thêm Landing Page không?",
            "faq.a4": "Rất nên có nếu bạn đang chạy quảng cáo. Website công ty thường chứa nhiều mục giới thiệu nên dễ làm khách sao nhãng. Landing Page sinh ra chỉ để phục vụ đúng 1 sản phẩm hoặc 1 ưu đãi cụ thể nên tỷ lệ giữ chân và để lại số cao hơn hẳn.",
            "faq.q5": "Chi phí thiết kế đã bao gồm gắn mã đo quảng cáo chưa?",
            "faq.a5": "Đã bao gồm. Trước khi bàn giao, chúng tôi hỗ trợ gắn sẵn các mã theo dõi chuyển đổi cho Facebook, Google hoặc TikTok để bạn đo được chính xác chi phí trên từng khách hàng thu về.",

            "form.eyebrow": "NHẬN TƯ VẤN & BÁO GIÁ",
            "form.title": "Cần làm Landing Page mới hoặc nâng cấp trang cũ?",
            "form.subtitle": "Để lại số điện thoại, mình sẽ nhắn hoặc gọi trao đổi trực tiếp phương án phù hợp nhất với ngành hàng của bạn.",
            "form.nameLabel": "Họ và tên",
            "form.namePlaceholder": "Ví dụ: Nguyễn Văn An",
            "form.phoneLabel": "Số điện thoại",
            "form.phonePlaceholder": "Ví dụ: 0912345678",
            "form.noteLabel": "Gói quan tâm / Nhu cầu của bạn",
            "form.notePlaceholder": "Ví dụ: Mình muốn làm Landing Page chạy Ads cho nha khoa...",
            "form.submit": "Gửi yêu cầu tư vấn",
            "form.submitting": "Đang gửi...",
            "form.success": "Đã nhận thông tin! Mình sẽ liên hệ lại với bạn ngay.",
            "form.errorGeneric": "Có lỗi nhỏ khi gửi thông tin, bạn kiểm tra lại số điện thoại nhé.",
            "form.errorNetwork": "Không kết nối được máy chủ, bạn vui lòng thử lại sau ít phút.",
            "form.planPrefix": "Mình quan tâm gói: ",

            "footer.contact": "Liên hệ trực tiếp: contact@landingstudio.vn • Zalo/Hotline: 0968 293 081",
            "footer.copy": "© 2026 landingstudio. All rights reserved."
        },
        en: {
            "nav.story": "Approach",
            "nav.why": "Why Landing Page",
            "nav.demos": "Live Demos",
            "nav.pricing": "Pricing",
            "nav.care": "Care Plans",
            "nav.faq": "FAQ",
            "nav.cta": "Start a project",

            "hero.badge": "HIGH-CONVERTING LANDING PAGE STUDIO",
            "hero.titlePrefix": "Landing Pages ",
            "hero.titleItalic": "built so clearly",
            "hero.titleSuffix": " that ad visitors naturally leave their number.",
            "hero.subtitle": "Stop sending paid ad clicks into cluttered websites. landingstudio. crafts focused Landing Pages that open fast on mobile and notify your Zalo the second a lead submits.",
            "hero.ctaPrimary": "Get a free consultation",
            "hero.ctaSecondary": "See 3 live demos",

            "canvas.flowPill": "✦ How a focused Landing Page wins leads",
            "canvas.flow1Title": "Hook within 3 seconds",
            "canvas.flow1Desc": "Visitors see your core offer right away",
            "canvas.flow2Title": "Story-driven flow",
            "canvas.flow2Desc": "Smooth reading on any phone screen",
            "canvas.flow3Title": "Instant Zalo alert",
            "canvas.flow3Desc": "Call prospects before competitors do",
            "cursor.heroLeft": "Layout · Shaping hierarchy",
            "cursor.heroRight": "Zalo · New lead +1",

            "ch1.eyebrow": "01 · WHY ADS UNDERPERFORM",
            "ch1.title": "Visitors tap your ad, glance for three seconds, and quietly leave.",
            "ch1.p1": "Your Facebook, Google, and TikTok budget keeps running every day. Yet when people click through, cramped layouts, slow mobile loading, and distracting menus push them away.",
            "ch1.p2": "Buyers rarely dig for answers. If a page feels messy or takes too long on 4G, they close the tab and you pay for a click that never converts.",

            "ch2.eyebrow": "02 · OUR MISSION AT LANDINGSTUDIO.",
            "ch2.title": "We don't just make pages look good. We build Landing Pages to convert.",
            "ch2.mission": "Every page is shaped around one clear goal: help visitors grasp your value fast, trust your brand, and submit an inquiry effortlessly.",

            "ch2.step1Pill": "01 · First 3s",
            "ch2.step2Pill": "02 · Persuasion",
            "ch2.step3Pill": "03 · Zalo Alert",

            "ch2.b1.label": "STAGE 01 · FIRST IMPRESSION",
            "ch2.b1.title": "Clarity the instant they land",
            "ch2.b1.desc": "Crisp photography opens cleanly on 4G with a headline focused on real benefits—no extra menus pulling attention away.",
            "ch2.b1.tag": "Replace bounce-heavy clutter -> Open bright and focused",

            "ch2.b2.label": "STAGE 02 · GUIDED TRUST",
            "ch2.b2.title": "Every scroll answers the next question",
            "ch2.b2.desc": "Sections follow a buyer's real thought process: address concerns, show authentic proof, and place the CTA right under their thumb.",
            "ch2.b2.tag": "Breathable reading pace -> Confident form submissions",

            "ch2.b3.label": "STAGE 03 · ZERO LOST LEADS",
            "ch2.b3.title": "Zalo pings the moment they submit",
            "ch2.b3.desc": "No waiting for end-of-day spreadsheet checks. Your phone alerts immediately via Zalo with the exact campaign name attached.",
            "ch2.b3.tag": "1-second alert -> Call while interest is high",

            "ch2.s1.badge": "Mobile ad experience",
            "ch2.s1.oldLabel": "Cluttered old page",
            "ch2.s1.oldText": "Slow load, dense walls of text -> Gone in 3s",
            "ch2.s1.newLabel": "Focused Landing Page",
            "ch2.s1.newText": "The Aurelia — Waterfront Residences Phase 1",
            "ch2.s1.newSub": "Sharp imagery and an unmistakable promise above the fold.",
            "ch2.s1.float": "Fast on 4G · Captures the first 3 seconds",

            "ch2.s2.badge": "Conversion narrative rhythm",
            "ch2.s2.title": "What convinces visitors to leave their number?",
            "ch2.s2.step1": "01 · Speak directly to their real problem",
            "ch2.s2.step2": "02 · Real results & written guarantees",
            "ch2.s2.step3": "03 · Thumb-friendly button right in reach",
            "ch2.s2.cta": "Request pricing & private offer",
            "ch2.s2.float": "Natural flow · Built for mobile thumbs",

            "ch2.s3.badge": "Instant Zalo sync",
            "ch2.s3.submitted": "Visitor completed inquiry on Landing Page ✓",
            "ch2.s3.app": "Zalo Alert",
            "ch2.s3.time": "Just now",
            "ch2.s3.title": "+1 New qualified prospect",
            "ch2.s3.desc": "Thao Vy · 0912 *** 678 · Porcelain Veneers · Source: TikTok Ads",
            "ch2.s3.action": "Follow up while your offer is fresh",
            "ch2.s3.float": "Zalo ping in 1s · Zero missed inquiries",

            "bento.eyebrow": "WHY DEDICATED LANDING PAGES WIN",
            "bento.title": "One dedicated page outperforms a bloated website on paid ads.",
            "bento.subtitle": "Every detail is intentionally arranged to turn paid clicks into real sales conversations.",
            "bento.c1.tag": "100% single-goal focus",
            "bento.c1.title": "One page, one promise, one clear path to inquire.",
            "bento.c1.desc": "Remove dozens of distracting navigation links and unrelated blog tabs. Visitors move cleanly along one straight line toward your consultation form.",
            "bento.c1.chip1": "✓ Zero distracting navigation",
            "bento.c1.chip2": "✓ Built around one flagship offer",
            "bento.c2.tag": "Instant lead routing",
            "bento.c2.title": "Leads hit your Zalo the moment they submit.",
            "bento.c2.desc": "Calling back within the first two minutes dramatically increases close rates compared to replying hours later.",
            "bento.c2.notifTitle": "New lead from Facebook Ads",
            "bento.c2.notifSub": "Minh Duc · 0908 *** 321 · Synced to Google Sheets",
            "bento.c3.tag": "Mobile-first craft",
            "bento.c3.title": "Sized for thumbs and fast 4G reading.",
            "bento.c3.desc": "Over 85% of paid ad clicks happen on mobile. We fine-tune font scale, image clarity, and button spacing on vertical screens first.",
            "bento.c3.stat": "85%+",
            "bento.c3.statLabel": "Ad traffic arrives on mobile phones",
            "bento.c4.tag": "Clear attribution",
            "bento.c4.title": "Know which campaign drives every single inquiry.",
            "bento.c4.desc": "Automatically capture whether prospects arrived from Facebook, Google, or TikTok and log everything neatly in your sheet so you scale winners.",
            "bento.c4.src1": "Facebook Ads · 18 leads",
            "bento.c4.src2": "Google Search · 11 leads",
            "bento.c4.src3": "TikTok Ads · 14 leads",

            "ch3.eyebrow": "03 · LIVE EXAMPLES",
            "ch3.title": "Preview 3 live Landing Pages built for real industries.",
            "ch3.subtitle": "Switch between projects or toggle Mobile view to experience how smooth each page feels.",
            "stage.demo1": "Real Estate (The Aurelia)",
            "stage.demo2": "Aesthetic Clinic (Aura Clinic)",
            "stage.demo3": "Events (NextGen Summit)",
            "stage.desktop": "Desktop",
            "stage.mobile": "Mobile",
            "stage.fullscreen": "Open Fullscreen ↗",
            "stage.loading": "Opening live demo...",
            "work.previewCta": "View this page ↗",
            "work.item1.tag": "Luxury Real Estate",
            "work.item1.title": "THE AURELIA RESIDENCES",
            "work.item2.tag": "Aesthetic & Dental Clinic",
            "work.item2.title": "AURA CLINIC",
            "work.item3.tag": "Conferences & Flagship Events",
            "work.item3.title": "NEXTGEN SUMMIT 2026",

            "ch4.eyebrow": "04 · HOW WE WORK",
            "ch4.title": "From first conversation to live ads in 4 clean steps.",
            "process.s1.title": "01. Understand offer & buyers",
            "process.s1.desc": "Pinpoint your strongest selling angle and the exact questions prospects ask before buying.",
            "process.s2.title": "02. Layout & crisp sales copy",
            "process.s2.desc": "Shape natural copy and easy-to-scan sections tailored for thumb scrolling on phones.",
            "process.s3.title": "03. Motion & Zalo alert setup",
            "process.s3.desc": "Add purposeful transitions that guide attention and wire instant Zalo lead delivery.",
            "process.s4.title": "04. Mobile QA & ad launch",
            "process.s4.desc": "Verify real 4G loading speed, install ad tracking pixels, and hand everything over cleanly.",

            "pricing.eyebrow": "LANDING PAGE DESIGN PACKAGES",
            "pricing.title": "Clear one-time pricing built to serve multiple campaigns.",
            "pricing.subtitle": "Pick a package below to pre-fill your consultation request automatically.",
            "canvas.recommendedPill": "✦ Most Popular Choice",

            "pricing.p1.name": "Studio Start",
            "pricing.p1.time": "3-day delivery",
            "pricing.p1.price": "3,900,000đ",
            "pricing.p1.desc": "Ideal for new product launches or fast campaign tests.",
            "pricing.p1.f1": "✓ Clean layout sharp across every phone size",
            "pricing.p1.f2": "✓ Lead capture form with automatic spam filtering",
            "pricing.p1.f3": "✓ Automatic ad campaign source tagging",
            "pricing.p1.f4": "✓ Secure inquiry storage synced to spreadsheets",
            "pricing.p1.btn": "Select Studio Start",

            "pricing.p2.badge": "Most Popular",
            "pricing.p2.name": "Studio Growth",
            "pricing.p2.time": "5-day delivery",
            "pricing.p2.price": "6,900,000đ",
            "pricing.p2.desc": "Made for businesses running ongoing paid ads that need higher conversion rates.",
            "pricing.p2.f1": "✓ Tailored industry narrative & visual pacing",
            "pricing.p2.f2": "✓ Instant Zalo alert within 1 second of submission",
            "pricing.p2.f3": "✓ Automatic lead sync to Google Sheets / CRM",
            "pricing.p2.f4": "✓ Fast 4G mobile loading & Google search readiness",
            "pricing.p2.btn": "Select Studio Growth",

            "pricing.p3.name": "Studio Signature",
            "pricing.p3.time": "7-day delivery",
            "pricing.p3.price": "11,900,000đ",
            "pricing.p3.desc": "Bespoke flagship design for real estate, clinics, dental centers, and major events.",
            "pricing.p3.f1": "✓ One-of-a-kind design & bilingual VI/EN support",
            "pricing.p3.f2": "✓ Manage multiple product Landing Pages in one place",
            "pricing.p3.f3": "✓ Instant alerts across Zalo & internal sales tools",
            "pricing.p3.f4": "✓ Full launch setup & 12-month technical warranty",
            "pricing.p3.btn": "Select Studio Signature",

            "care.eyebrow": "POST-LAUNCH CARE & UPDATES",
            "care.title": "Or let us handle updates and smooth operations for you.",
            "care.freeNote": "Includes 3 months free with every new design project",
            "care.monthly": "Monthly",
            "care.yearly": "Annual",
            "care.saveBadge": "Save 20%",
            "care.perMonth": "/mo",
            "care.yearlyNote": "Billed annually",
            "care.monthlyNote": "Flexible monthly billing",
            "care.btn": "Select this plan",

            "care.c1.name": "Care Basic",
            "care.c1.f1": "✓ Reliable hosting & 24/7 security upkeep",
            "care.c1.f2": "✓ Weekly automated customer data backups",
            "care.c1.f3": "✓ Continuous Zalo alert delivery monitoring",
            "care.c1.f4": "✓ Up to 2 text, photo, or pricing updates per month",

            "care.c2.badge": "Recommended",
            "care.c2.name": "Care Growth",
            "care.c2.f1": "✓ Includes all Care Basic benefits",
            "care.c2.f2": "✓ Unlimited banner & promo updates (within 4 hours)",
            "care.c2.f3": "✓ 1 complimentary cloned campaign page per month",
            "care.c2.f4": "✓ Monthly summary of top-converting ad channels",

            "care.c3.name": "Care Scale",
            "care.c3.f1": "✓ Built for high-budget advertisers year-round",
            "care.c3.f2": "✓ Seasonal visual refreshes (Tet, Flash Sale, Launch)",
            "care.c3.f3": "✓ Ongoing headline & CTA tests to raise inquiries",
            "care.c3.f4": "✓ Priority 24/7 support via Zalo & phone",

            "faq.eyebrow": "COMMON QUESTIONS",
            "faq.title": "What clients ask most before starting their Landing Page.",
            "faq.q1": "How long does it take to design and launch a Landing Page?",
            "faq.a1": "Depending on your chosen package, turnaround takes 3 to 7 business days once copy direction and product visuals are aligned. Rush campaigns can also be prioritized upon discussion.",
            "faq.q2": "I'm not technical—is it easy to edit text or promotions later?",
            "faq.a2": "Yes. You receive clear handover instructions for basic updates, or you can message us directly on Zalo under warranty or a care plan and we handle updates for you.",
            "faq.q3": "How does instant Zalo lead notification work?",
            "faq.a3": "The moment a visitor submits your form, their name, phone number, note, and ad campaign source are sent straight to your Zalo and saved cleanly to your spreadsheet.",
            "faq.q4": "I already have a company website—do I still need a Landing Page?",
            "faq.a4": "If you run paid ads, yes. A full company site has many menus and pages that distract visitors, whereas a dedicated Landing Page focuses on one offer and converts significantly better.",
            "faq.q5": "Does pricing include ad tracking setup?",
            "faq.a5": "Yes. Before handover, we configure conversion tracking for Facebook, Google, or TikTok so you know exactly how much each lead costs.",

            "form.eyebrow": "GET CONSULTATION & QUOTE",
            "form.title": "Need a new Landing Page or an upgrade for an old one?",
            "form.subtitle": "Leave your phone number below and we will message or call directly with the smartest plan for your business.",
            "form.nameLabel": "Full Name",
            "form.namePlaceholder": "e.g. Alex Nguyen",
            "form.phoneLabel": "Phone Number",
            "form.phonePlaceholder": "e.g. 0912345678",
            "form.noteLabel": "Interested Package / Your Needs",
            "form.notePlaceholder": "e.g. I need a Landing Page for my dental clinic ads...",
            "form.submit": "Send Request",
            "form.submitting": "Sending...",
            "form.success": "Received! We will reach out to you shortly.",
            "form.errorGeneric": "Something went wrong—please double check your phone number.",
            "form.errorNetwork": "Could not reach the server. Please try again shortly.",
            "form.planPrefix": "Interested in: ",

            "footer.contact": "Direct contact: contact@landingstudio.vn • Zalo/Hotline: 0968 293 081",
            "footer.copy": "© 2026 landingstudio. All rights reserved."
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
