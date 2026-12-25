(() => {
    "use strict";

    const STORAGE_KEY = "landingstudio_lang";
    const DEFAULT_LANG = "vi";

    const DICTIONARY = {
        vi: {
            "nav.whatIsLp": "Landing Page là gì?",
            "nav.lpTypes": "3 loại trang",
            "nav.story": "Khác biệt",
            "nav.pricing": "Bảng giá",
            "nav.faq": "Hỏi đáp",
            "nav.cta": "Liên hệ",

            "hero.titleLine1": "Dịch vụ thiết kế Landing Page",
            "hero.titleLine2": "chuyển đổi cao",
            "hero.subtitle": "Tập trung đúng 1 sản phẩm, tự lọc số ảo và báo khách về Zalo.",
            "hero.trustStrip": "Bàn giao 3–7 ngày · Lọc số ảo + Báo Zalo · Từ 3,9tr",
            "hero.ctaPrimary": "Nhận tư vấn miễn phí",
            "hero.ctaSecondary": "Landing Page là gì?",

            "hero.cursorCopy": "Biên tập",
            "hero.cursorDesign": "Thiết kế",
            "hero.cursorLayout": "Bố cục",
            "hero.cursorGrowth": "Chuyển đổi",

            "board.n1": "Đúng 1 mục tiêu",
            "board.n2": "Thiết kế làm riêng",
            "board.n3": "Khách về Zalo",

            "lp1.eyebrow": "01 - LANDING PAGE LÀ GÌ?",
            "lp1.title": "Website là siêu thị nhiều gian. Landing Page là quầy riêng chốt đúng 1 món.",
            "lp1.web.tag": "WEBSITE THÔNG THƯỜNG",
            "lp1.web.m1": "Trang chủ",
            "lp1.web.m2": "Giới thiệu",
            "lp1.web.m3": "Tin tức",
            "lp1.web.m4": "Sản phẩm",
            "lp1.web.p1": "Đọc tin rồi quên",
            "lp1.web.p2": "Lướt mục khác",
            "lp1.web.p3": "Thoát trang",
            "lp1.web.summary": "Nhiều mục dễ phân tâm, khách xem xong rồi thoát.",
            "lp1.lp.tag": "LANDING PAGE (TRANG ĐÍCH)",
            "lp1.lp.wireTop": "Xem đúng 1 món · 0 menu thừa",
            "lp1.lp.wireCta": "Bấm đăng ký / mua ngay",
            "lp1.lp.summary": "Tập trung 1 sản phẩm, dẫn thẳng tới chốt đơn.",

            "lp2.eyebrow": "02 - 3 LOẠI LANDING PAGE PHỔ BIẾN",
            "lp2.title": "Chọn đúng loại theo cách bạn bán hàng.",
            "lp2.swipeHint": "Vuốt ngang xem 3 loại →",
            "lp2.lblGoal": "Mục tiêu",
            "lp2.lblFit": "Phù hợp",
            "lp2.t1.title": "Thu thập khách tiềm năng",
            "lp2.t1.wireOffer": "Ưu đãi / Tư vấn miễn phí",
            "lp2.t1.wireName": "Họ tên",
            "lp2.t1.wirePhone": "Số điện thoại",
            "lp2.t1.wireBtn": "Gửi đăng ký",
            "lp2.t1.goal": "Lấy SĐT để đội Sale gọi chốt.",
            "lp2.t1.fit": "Nha khoa, spa, bất động sản, khóa học, Pilates.",
            "lp2.t1.cta": "Tư vấn làm loại này →",
            "lp2.t2.title": "Bán hàng trực tiếp",
            "lp2.t2.wireProduct": "1 sản phẩm chính · Ảnh thật",
            "lp2.t2.wirePrice": "Giá bán · Đánh giá",
            "lp2.t2.wireBtn": "Đặt mua ngay",
            "lp2.t2.goal": "Khách đặt mua ngay trên trang.",
            "lp2.t2.fit": "Thời trang, mỹ phẩm, gia dụng chạy Ads.",
            "lp2.t2.cta": "Tư vấn làm loại này →",
            "lp2.t3.title": "Trung gian chuyển đổi",
            "lp2.t3.wireInfo": "Tóm tắt lợi ích · Không có form",
            "lp2.t3.wireBtn": "Tới giỏ hàng / Zalo →",
            "lp2.t3.goal": "Dẫn khách sang giỏ hàng, Zalo hoặc sàn TMĐT.",
            "lp2.t3.fit": "Shop nhiều mẫu, vé sự kiện, Shopee, TikTok Shop.",
            "lp2.t3.cta": "Tư vấn làm loại này →",

            "ch2.eyebrow": "03 - KHÁC BIỆT",
            "ch2.title": "Làm thật: giao diện riêng và trang quản trị thật cho khách hàng.",

            "ch2.u1.title": "Thiết kế riêng theo thương hiệu, không dùng mẫu kéo thả.",
            "ch2.u1.b1": "- Bố cục và hình ảnh riêng từng ngành",
            "ch2.u1.b2": "- Chuẩn điện thoại, tốc độ mượt, tối ưu SEO",
            "ch2.u1.winLabel": "So sánh thực tế · Mẫu kéo thả vs Code riêng",
            "ch2.u1.winBadge": "CODE RIÊNG",
            "ch2.u1.oldTitle": "Mẫu kéo thả",
            "ch2.u1.oldTag": "Thuê theo tháng",
            "ch2.u1.newTitle": "landingstudio.",
            "ch2.u1.newTag": "Sở hữu 1 lần",
            "ch2.u1.k1": "Giao diện",
            "ch2.u1.k2": "Hiển thị mobile",
            "ch2.u1.k3": "Chống số ảo",
            "ch2.u1.k4": "Sở hữu",
            "ch2.u1.old1": "Trùng khung đại trà",
            "ch2.u1.old2": "Dễ vỡ khung, rối mắt",
            "ch2.u1.old3": "Không có sẵn",
            "ch2.u1.old4": "Khóa vào nền tảng thuê",
            "ch2.u1.new1": "Dựng riêng theo ngành",
            "ch2.u1.new2": "Chuẩn 1 tay, mượt mà",
            "ch2.u1.new3": "Lọc tự động + báo Zalo",
            "ch2.u1.new4": "Trọn gói + Client Portal",
            "ch2.demoBarLabel": "Xem thử trang làm thật trên điện thoại:",
            "ch2.demo1": "Pilates",
            "ch2.demo2": "Tơ Hiên",

            "ch2.u2.title": "Trang quản trị riêng: xem lượt truy cập, nguồn Ads và phễu chuyển đổi.",
            "ch2.u2.b1": "- Đo realtime Facebook, Google, TikTok",
            "ch2.u2.b2": "- Tối ưu riêng theo trang Lead, Sales, Click-Through",
            "ch2.u2.shotLabel": "Client Portal · Thống kê & Traffic (Ảnh chụp thật)",
            "ch2.tapZoom": "Chạm để phóng to",

            "ch2.u3.title": "Lọc sẵn số ảo, báo Zalo ngay và quản lý đơn tập trung.",
            "ch2.u3.b1": "- Chặn spam, đẩy đơn về Zalo & Telegram ngay",
            "ch2.u3.b2": "- Xem lịch sử đọc trang, xuất Excel/PDF",
            "ch2.u3.shotLabel": "Client Portal · Danh sách Leads (Ảnh chụp thật)",

            "ch4.eyebrow": "04 - QUY TRÌNH VÀ BẢNG GIÁ",
            "ch4.title": "4 bước làm gọn, giá trọn gói một lần.",
            "process.s1.title": "Chốt thông điệp",
            "process.s1.desc": "Chọn điểm mạnh nhất và ưu đãi dễ chốt khách.",
            "process.s2.title": "Thiết kế giao diện riêng",
            "process.s2.desc": "Dựng bố cục, màu sắc và ảnh riêng thương hiệu.",
            "process.s3.title": "Nối Zalo, lọc số ảo",
            "process.s3.desc": "Gắn kiểm tra SĐT, chặn spam và báo nhóm Sale.",
            "process.s4.title": "Nghiệm thu & bàn giao",
            "process.s4.desc": "Gắn mã Ads, test kỹ trên điện thoại rồi chạy.",

            "pricing.title": "Chi phí một lần, sở hữu lâu dài.",
            "pricing.swipeHint": "Vuốt ngang so sánh gói →",
            "pricing.g1.title": "Thanh toán 2 đợt (50% / 50%)",
            "pricing.g1.desc": "Cọc 50% khi làm, 50% sau khi test xong trên điện thoại.",
            "pricing.g2.title": "Sửa tối đa 3 vòng",
            "pricing.g2.desc": "Chỉnh bố cục, ảnh và câu chữ trước khi bàn giao.",
            "pricing.g3.title": "Không bắt buộc phí hàng tháng",
            "pricing.g3.desc": "Sở hữu lâu dài; gói chăm sóc bên dưới tùy chọn.",

            "pricing.p1.name": "Studio Start",
            "pricing.p1.time": "3 ngày",
            "pricing.p1.price": "3.900.000đ",
            "pricing.p1.desc": "Ra mắt sản phẩm mới hoặc chạy thử chiến dịch nhanh.",
            "pricing.p1.f1": "Thiết kế riêng gọn gàng, không dùng mẫu có sẵn",
            "pricing.p1.f2": "Form đăng ký tự lọc số ảo, chặn spam",
            "pricing.p1.f3": "Ghi nhận rõ khách đến từ kênh quảng cáo nào",
            "pricing.p1.f4": "Lưu danh sách khách đăng ký trên hệ thống (không gửi báo cáo)",
            "pricing.p1.btn": "Chọn Studio Start",

            "pricing.p2.badge": "Phổ biến nhất",
            "pricing.p2.name": "Studio Growth",
            "pricing.p2.time": "5 ngày",
            "pricing.p2.price": "6.900.000đ",
            "pricing.p2.desc": "Doanh nghiệp chạy quảng cáo đều, cần ra đơn liên tục.",
            "pricing.p2.f1": "Thiết kế riêng theo ngành, hiệu ứng cuộn mượt mà",
            "pricing.p2.f2": "Báo khách đăng ký mới ngay về Zalo / Telegram",
            "pricing.p2.f3": "Lọc số ảo, phân loại khách từ Facebook, Google, TikTok",
            "pricing.p2.f4": "Tự động gửi báo cáo khách hàng theo ngày hoặc tuần",
            "pricing.p2.btn": "Chọn Studio Growth",

            "pricing.p3.name": "Studio Signature",
            "pricing.p3.time": "7 ngày",
            "pricing.p3.price": "11.900.000đ",
            "pricing.p3.desc": "Dự án bất động sản, thẩm mỹ, sự kiện hoặc thương hiệu lớn.",
            "pricing.p3.f1": "Thiết kế làm riêng theo thương hiệu, hỗ trợ song ngữ Việt - Anh",
            "pricing.p3.f2": "Cấp quyền truy cập Landing Studio CRM (xem lượt truy cập, lọc khách & tự xuất Excel/PDF)",
            "pricing.p3.f3": "Quản lý tập trung nhiều trang cho từng sản phẩm",
            "pricing.p3.f4": "Báo khách đa kênh Zalo, Telegram và phần mềm bán hàng",
            "pricing.p3.btn": "Chọn Studio Signature",

            "care.eyebrow": "05 - CHĂM SÓC & VẬN HÀNH SAU BÀN GIAO",
            "care.title": "Bạn tập trung bán hàng, kỹ thuật để chúng tôi lo.",
            "care.freeNote": "Miễn phí tháng đầu Gói An Tâm (hoặc trừ 490.000đ cho gói cao hơn).",
            "care.monthly": "Theo Tháng",
            "care.yearly": "Theo Năm -20%",
            "care.perMonth": "/tháng",
            "care.yearlyNote": "Thanh toán theo năm",
            "care.monthlyNote": "Đóng linh hoạt từng tháng",
            "care.btn": "Chọn gói này",

            "care.c1.name": "Gói An Tâm",
            "care.c1.f1": "Duy trì máy chủ ổn định, bảo mật 24/7",
            "care.c1.f2": "Sao lưu dữ liệu khách hàng định kỳ hàng tuần",
            "care.c1.f3": "Đảm bảo form đăng ký và kênh nhận khách luôn thông suốt",
            "care.c1.f4": "Sửa chữ, hình ảnh, bảng giá 2 lần/tháng",

            "care.c2.badge": "Khuyên dùng",
            "care.c2.name": "Gói Đồng Hành",
            "care.c2.f1": "Toàn bộ quyền lợi của Gói An Tâm",
            "care.c2.f2": "Đổi banner, ưu đãi tối đa 8 lần/tháng (trong 4 giờ làm việc)",
            "care.c2.f3": "Tặng 1 trang nhân bản theo chiến dịch mới mỗi tháng",
            "care.c2.f4": "Tư vấn chỉnh sửa câu chữ để tăng tỷ lệ khách để lại số",

            "care.c3.name": "Gói Tăng Trưởng",
            "care.c3.f1": "Toàn bộ quyền lợi của Gói Đồng Hành",
            "care.c3.f2": "Làm mới giao diện theo từng mùa lễ, chiến dịch lớn",
            "care.c3.f3": "Thử nghiệm 2 phiên bản tiêu đề & nút bấm để chọn bản ra đơn tốt nhất",
            "care.c3.f4": "Hỗ trợ kỹ thuật ưu tiên trực tiếp 24/7",

            "fb.eyebrow": "06 - PHẢN HỒI KHÁCH HÀNG",
            "fb.title": "Khách hàng nói gì sau khi lên trang.",
            "fb.swipeHint": "Vuốt ngang để xem thêm →",
            "fb.f1.quote": "“Hôm nay bên anh mới để ý, từ bữa đổi sang trang mới khách để lại số ít bị mấy số linh tinh hẳn. Mấy bạn lễ tân thích nhất cái vụ khách vừa điền là Zalo nổ liền, gọi lại luôn nên đỡ bị khách quên như hồi trước cứ cuối ngày mới xuất file.”",
            "fb.f1.name": "Anh Hưng",
            "fb.f1.role": "Phòng khám Nha khoa (Cầu Giấy)",
            "fb.f2.quote": "“Thật ra lúc đầu chị hơi ngại làm riêng vì sợ lâu với đắt hơn mấy bên kéo thả, mà chốt lại làm xong nhìn trên điện thoại ưng thật em ạ. Nhìn nó nhẹ nhàng đúng kiểu phòng tập của chị, không bị sến hay chữ nhảy loạn lên. Mấy chị khách vào đặt lịch thử khen trang dễ nhìn.”",
            "fb.f2.name": "Chị Trang",
            "fb.f2.role": "Tiệm Pilates (Tây Hồ)",
            "fb.f3.quote": "“Cái ghi nguồn chiến dịch ok phết ông ạ. Trước chạy 3 nhóm quảng cáo lẫn lộn chẳng biết khách gọi từ bài nào, giờ cứ ting tin nhắn Telegram là hiện luôn tên chiến dịch, tối về tắt mấy nhóm đốt tiền dễ hơn nhiều.”",
            "fb.f3.name": "Minh Khôi",
            "fb.f3.role": "Chạy Ads BĐS khu Đông",
            "fb.f4.quote": "“Em ơi nay chị muốn đổi lại chương trình ưu đãi tháng mới với thêm 2 tấm ảnh mới chụp, gửi qua đây em sửa giúp chị nhé. Công nhận có gói chăm sóc đỡ đau đầu hẳn, chị không rành máy tính nên cứ nhắn là có người xử lý liền trong buổi.”",
            "fb.f4.name": "Chị Duyên",
            "fb.f4.role": "Spa chăm sóc da (Quận 3)",
            "fb.f5.quote": "“Hôm trước mở bán vé sợ đông người bấm vào điện thoại load chậm, may mà chạy mượt từ đầu tới cuối. Form gọn nên tỷ lệ người điền hết cao hơn đợt trước mình tự kéo trang. Đợt sau làm khóa mới anh lại nhờ làm thêm 1 trang nữa nhé.”",
            "fb.f5.name": "Anh Đức",
            "fb.f5.role": "Workshop tài chính cá nhân",
            "fb.f6.quote": "“Điểm chị đánh giá cao nhất là lúc góp ý sửa chữ sửa màu em làm kỹ, không bị khó chịu khi chị đổi đi đổi lại mấy chỗ tiêu đề. Giao diện nhìn đàng hoàng nên phụ huynh với học viên đi làm vào xem cũng tin tưởng hơn.”",
            "fb.f6.name": "Chị Lan Anh",
            "fb.f6.role": "Trung tâm IELTS người đi làm",

            "faq.eyebrow": "07 - HỎI ĐÁP",
            "faq.title": "Câu hỏi thường gặp khi thiết kế Landing Page.",
            "faq.q1": "Thiết kế tại landingstudio. khác gì công cụ kéo thả?",
            "faq.a1": "Thiết kế riêng theo thương hiệu, tích hợp sẵn lọc số ảo, báo Zalo/Telegram và trang quản trị khách hàng.",
            "faq.q2": "Lọc số ảo và báo Zalo, Telegram hoạt động ra sao?",
            "faq.a2": "Tự kiểm tra đầu số Việt Nam, chặn bot ngầm và đẩy đơn hợp lệ kèm nguồn Ads về Zalo/Telegram ngay.",
            "faq.q3": "Thời gian làm một Landing Page mất bao lâu?",
            "faq.a3": "Từ 3 đến 7 ngày làm việc sau khi chốt nội dung và hình ảnh.",
            "faq.q4": "Sau này muốn đổi chữ hay ưu đãi thì làm thế nào?",
            "faq.a4": "Bạn nhận hướng dẫn tự sửa cơ bản, hoặc nhắn Zalo để đội ngũ cập nhật trong thời gian bảo hành.",
            "faq.q5": "Chi phí trọn gói đã gồm gắn mã quảng cáo chưa?",
            "faq.a5": "Rồi. Gồm gắn mã Facebook, Google, TikTok và cấu trúc chuẩn SEO.",

            "faq.q6": "Landing Page dùng tên miền như thế nào?",
            "faq.a6": "Gắn được trên tên miền chính, tên miền phụ (uudai.tenmien.vn) hoặc thư mục con (tenmien.vn/uu-dai).",
            "faq.q7": "Không mua gói chăm sóc thì trang có bị tắt không?",
            "faq.a7": "Không. Bạn sở hữu lâu dài và trang vẫn chạy bình thường.",

            "form.eyebrow": "08 - LIÊN HỆ",
            "form.title": "Nhận phương án & báo giá cho trang của bạn.",
            "form.subtitle": "Để lại SĐT hoặc nhắn Zalo, phản hồi trong 15 phút.",
            "form.zaloBtn": "Nhắn Zalo ngay: 0968 293 081",
            "form.callBtn": "Gọi trực tiếp: 0968 293 081",
            "form.promise": "Nhắn lại qua Zalo trong 15 phút giờ hành chính · Không spam gọi làm phiền.",
            "float.zalo": "Nhắn Zalo",
            "mob.zalo": "Nhắn Zalo",
            "mob.quote": "Nhận báo giá",
            "form.nameLabel": "Họ và tên",
            "form.namePlaceholder": "Ví dụ: Nguyễn Văn An",
            "form.phoneLabel": "Số điện thoại",
            "form.phonePlaceholder": "Ví dụ: 0912345678",
            "form.noteLabel": "Gói quan tâm hoặc nhu cầu của bạn",
            "form.notePlaceholder": "Ví dụ: Mình muốn thiết kế Landing Page chạy Ads cho nha khoa...",
            "form.submit": "Gửi yêu cầu tư vấn",
            "form.submitting": "Đang gửi...",
            "form.success": "Đã nhận thông tin! Mình sẽ liên hệ lại với bạn ngay.",
            "form.errName": "Vui lòng nhập họ và tên (tối thiểu 2 ký tự).",
            "form.errPhone": "Số điện thoại chưa đúng định dạng Việt Nam (10 số, bắt đầu bằng 03, 05, 07, 08, 09).",
            "form.errorGeneric": "Có lỗi nhỏ khi gửi thông tin, bạn kiểm tra lại số điện thoại nhé.",
            "form.errorNetwork": "Không kết nối được máy chủ, bạn vui lòng thử lại sau ít phút.",
            "form.planPrefix": "Mình quan tâm gói: ",

            "footer.contact": "contact@landingstudio.info.vn - Zalo/Hotline: 0968 293 081",
            "footer.copy": "© 2026 landingstudio."
        },
        en: {
            "nav.whatIsLp": "What is it?",
            "nav.lpTypes": "3 page types",
            "nav.story": "Why us",
            "nav.pricing": "Pricing",
            "nav.faq": "FAQ",
            "nav.cta": "Contact",

            "hero.titleLine1": "High-conversion landing page",
            "hero.titleLine2": "design service",
            "hero.subtitle": "One focused offer, built-in spam filter, and instant Zalo lead alerts.",
            "hero.trustStrip": "3–7 day launch · Spam filter + Zalo alerts · From 3.9M VND",
            "hero.ctaPrimary": "Get a free consultation",
            "hero.ctaSecondary": "What is a Landing Page?",

            "hero.cursorCopy": "Copywriter",
            "hero.cursorDesign": "UI Designer",
            "hero.cursorLayout": "Art Director",
            "hero.cursorGrowth": "Conversion",

            "board.n1": "One clear goal",
            "board.n2": "Custom built",
            "board.n3": "Leads to Zalo",

            "lp1.eyebrow": "01 - WHAT IS A LANDING PAGE?",
            "lp1.title": "A website is a full store. A landing page is one counter closing one sale.",
            "lp1.web.tag": "REGULAR WEBSITE",
            "lp1.web.m1": "Home",
            "lp1.web.m2": "About",
            "lp1.web.m3": "Blog",
            "lp1.web.m4": "Catalog",
            "lp1.web.p1": "Reads blog",
            "lp1.web.p2": "Browses more",
            "lp1.web.p3": "Leaves site",
            "lp1.web.summary": "Too many tabs distract visitors until they leave.",
            "lp1.lp.tag": "LANDING PAGE",
            "lp1.lp.wireTop": "1 main offer · 0 extra menus",
            "lp1.lp.wireCta": "Sign up / Buy now",
            "lp1.lp.summary": "One offer, straight path to sign up or buy.",

            "lp2.eyebrow": "02 - 3 COMMON LANDING PAGE TYPES",
            "lp2.title": "Pick the right type for how you sell.",
            "lp2.swipeHint": "Swipe to see all 3 types →",
            "lp2.lblGoal": "Goal",
            "lp2.lblFit": "Best for",
            "lp2.t1.title": "Lead Generation Page",
            "lp2.t1.wireOffer": "Free quote / consultation",
            "lp2.t1.wireName": "Full name",
            "lp2.t1.wirePhone": "Phone number",
            "lp2.t1.wireBtn": "Submit",
            "lp2.t1.goal": "Collect phone numbers for sales callbacks.",
            "lp2.t1.fit": "Dental, spas, real estate, courses, Pilates.",
            "lp2.t1.cta": "Ask about this type →",
            "lp2.t2.title": "Sales Page",
            "lp2.t2.wireProduct": "1 core product · Real photos",
            "lp2.t2.wirePrice": "Price · Reviews",
            "lp2.t2.wireBtn": "Order now",
            "lp2.t2.goal": "Close direct orders right on the page.",
            "lp2.t2.fit": "Fashion, skincare, home goods ads.",
            "lp2.t2.cta": "Ask about this type →",
            "lp2.t3.title": "Click-Through Page",
            "lp2.t3.wireInfo": "Quick summary · No form",
            "lp2.t3.wireBtn": "Go to cart / Zalo →",
            "lp2.t3.goal": "Send visitors to cart, Zalo, or marketplaces.",
            "lp2.t3.fit": "Multi-SKU shops, events, Shopee, TikTok Shop.",
            "lp2.t3.cta": "Ask about this type →",

            "ch2.eyebrow": "03 - WHY US",
            "ch2.title": "Real work: custom pages and a live client dashboard.",

            "ch2.u1.title": "Custom built for your brand, never drag-and-drop templates.",
            "ch2.u1.b1": "- Tailored layout and visuals per industry",
            "ch2.u1.b2": "- Fast on phones, clean SEO structure",
            "ch2.u1.winLabel": "Side-by-side · Drag-and-drop vs Custom build",
            "ch2.u1.winBadge": "CUSTOM BUILD",
            "ch2.u1.oldTitle": "Template builders",
            "ch2.u1.oldTag": "Monthly rent",
            "ch2.u1.newTitle": "landingstudio.",
            "ch2.u1.newTag": "One-time ownership",
            "ch2.u1.k1": "Design",
            "ch2.u1.k2": "Mobile UX",
            "ch2.u1.k3": "Spam filter",
            "ch2.u1.k4": "Ownership",
            "ch2.u1.old1": "Recycled layouts",
            "ch2.u1.old2": "Cluttered, awkward",
            "ch2.u1.old3": "Not built in",
            "ch2.u1.old4": "Locked to subscription",
            "ch2.u1.new1": "Built for your industry",
            "ch2.u1.new2": "Thumb-friendly, crisp",
            "ch2.u1.new3": "Auto filter + Zalo alerts",
            "ch2.u1.new4": "Turnkey + Client Portal",
            "ch2.demoBarLabel": "Try live client demos on your phone:",
            "ch2.demo1": "Pilates",
            "ch2.demo2": "Tơ Hiên",

            "ch2.u2.title": "Client Portal: track visits, ad sources, and funnels.",
            "ch2.u2.b1": "- Live tracking for Facebook, Google, TikTok",
            "ch2.u2.b2": "- Tailored KPIs for Lead, Sales, Click-Through",
            "ch2.u2.shotLabel": "Client Portal · Traffic & Analytics (Live screenshot)",
            "ch2.tapZoom": "Tap to zoom",

            "ch2.u3.title": "Spam filtering, instant Zalo alerts, and order management.",
            "ch2.u3.b1": "- Blocks spam, alerts Zalo & Telegram at once",
            "ch2.u3.b2": "- Full visitor journey, Excel/PDF exports",
            "ch2.u3.shotLabel": "Client Portal · Verified Leads (Live screenshot)",

            "ch4.eyebrow": "04 - PROCESS AND PRICING",
            "ch4.title": "4 simple steps, one-time turnkey pricing.",
            "process.s1.title": "Lock the offer",
            "process.s1.desc": "Pick your clearest benefit and conversion hook.",
            "process.s2.title": "Custom design",
            "process.s2.desc": "Build layout, colors, and imagery for your brand.",
            "process.s3.title": "Wire Zalo & filter",
            "process.s3.desc": "Add phone validation, spam guard, and alerts.",
            "process.s4.title": "QA & launch",
            "process.s4.desc": "Attach ad pixels, test mobile, and hand over.",

            "pricing.title": "One-time fee, built to own long-term.",
            "pricing.swipeHint": "Swipe to compare plans →",
            "pricing.g1.title": "Two-stage payment (50% / 50%)",
            "pricing.g1.desc": "50% deposit to start, 50% after mobile QA.",
            "pricing.g2.title": "Up to 3 revision rounds",
            "pricing.g2.desc": "Adjust layout, photos, and copy before launch.",
            "pricing.g3.title": "No required monthly fee",
            "pricing.g3.desc": "Own it outright; care plans below are optional.",

            "pricing.p1.name": "Studio Start",
            "pricing.p1.time": "3 days",
            "pricing.p1.price": "3,900,000đ",
            "pricing.p1.desc": "Launch a new offer or test a paid campaign quickly.",
            "pricing.p1.f1": "Clean custom design built from scratch, never recycled templates",
            "pricing.p1.f2": "Lead form with automatic fake-number filtering and spam blocking",
            "pricing.p1.f3": "Tracks which ad channel every visitor came from",
            "pricing.p1.f4": "Stores verified inquiries in the system (no scheduled reports)",
            "pricing.p1.btn": "Select Studio Start",

            "pricing.p2.badge": "Most Popular",
            "pricing.p2.name": "Studio Growth",
            "pricing.p2.time": "5 days",
            "pricing.p2.price": "6,900,000đ",
            "pricing.p2.desc": "Businesses running steady ads that need consistent inquiries.",
            "pricing.p2.f1": "Industry-tailored layout with smooth scroll interactions",
            "pricing.p2.f2": "Instant new-lead alerts pushed straight to Zalo / Telegram",
            "pricing.p2.f3": "Spam filtering and source tagging for Facebook, Google, TikTok",
            "pricing.p2.f4": "Automated daily or weekly lead summary reports",
            "pricing.p2.btn": "Select Studio Growth",

            "pricing.p3.name": "Studio Signature",
            "pricing.p3.time": "7 days",
            "pricing.p3.price": "11,900,000đ",
            "pricing.p3.desc": "Real estate, aesthetic clinics, events, or established brands.",
            "pricing.p3.f1": "Flagship bespoke design with full Vietnamese and English support",
            "pricing.p3.f2": "Direct Landing Studio CRM access (live traffic, lead filters & Excel/PDF export)",
            "pricing.p3.f3": "Centralized management for multiple product landing pages",
            "pricing.p3.f4": "Multi-channel alerts to Zalo, Telegram, and your sales CRM",
            "pricing.p3.btn": "Select Studio Signature",

            "care.eyebrow": "05 - POST-LAUNCH CARE & OPERATIONS",
            "care.title": "You focus on closing sales, we handle the tech.",
            "care.freeNote": "First month free on Care Basic (or 490,000đ off higher tiers).",
            "care.monthly": "Monthly",
            "care.yearly": "Annual -20%",
            "care.perMonth": "/mo",
            "care.yearlyNote": "Billed annually",
            "care.monthlyNote": "Flexible monthly billing",
            "care.btn": "Select this plan",

            "care.c1.name": "Care Basic",
            "care.c1.f1": "Stable server uptime and 24/7 security monitoring",
            "care.c1.f2": "Automated weekly backups of your lead database",
            "care.c1.f3": "Ongoing checks so forms and lead alerts never drop",
            "care.c1.f4": "Up to 2 copy, photo, or pricing edits per month",

            "care.c2.badge": "Recommended",
            "care.c2.name": "Care Growth",
            "care.c2.f1": "Everything included in Care Basic",
            "care.c2.f2": "Up to 8 banner or promo updates per month (within 4 business hours)",
            "care.c2.f3": "1 cloned campaign landing page included each month",
            "care.c2.f4": "Copywriting adjustments to improve lead conversion rates",

            "care.c3.name": "Care Scale",
            "care.c3.f1": "Everything included in Care Growth",
            "care.c3.f2": "Seasonal layout refreshes for holidays and flagship launches",
            "care.c3.f3": "A/B test 2 headline and CTA variants to pick the top converter",
            "care.c3.f4": "Direct 24/7 priority technical support",

            "fb.eyebrow": "06 - CLIENT FEEDBACK",
            "fb.title": "What clients say after going live.",
            "fb.swipeHint": "Swipe sideways for more →",
            "fb.f1.quote": "“Just noticed today, since switching to the new page, we barely get junk phone numbers anymore. The receptionists love that Zalo pings the moment someone submits, so they call back right away instead of waiting for a sheet export at night.”",
            "fb.f1.name": "Hung",
            "fb.f1.role": "Dental Clinic (Cau Giay)",
            "fb.f2.quote": "“Honestly I hesitated at first because custom design sounded pricier than drag-and-drop tools, but seeing it on my phone made it worth it. It feels calm and fits my studio without flashy gimmicks or broken text. Several trial clients said the page was super easy to read.”",
            "fb.f2.name": "Trang",
            "fb.f2.role": "Pilates Studio (Tay Ho)",
            "fb.f3.quote": "“The ad-source tagging is super handy. Before this I ran three ad sets and couldn't tell which one brought actual calls; now every Telegram alert shows the exact campaign name, so cutting wasted spend at night is way easier.”",
            "fb.f3.name": "Minh Khoi",
            "fb.f3.role": "Real Estate Ad Buyer",
            "fb.f4.quote": "“Hey, I need to swap in this month's promo and two new photos I just took, sending them here. Having the care plan really saves me a headache since I'm not tech-savvy and someone always updates it the same day.”",
            "fb.f4.name": "Duyen",
            "fb.f4.role": "Skincare Spa (District 3)",
            "fb.f5.quote": "“I worried the page would lag on phones when ticket sales opened and traffic spiked, but it stayed smooth the whole time. The short form also got more people to finish booking than my old builder page. I'll ping you again for the next cohort.”",
            "fb.f5.name": "Duc",
            "fb.f5.role": "Personal Finance Workshop",
            "fb.f6.quote": "“What I appreciated most was how patient you were during copy and color revisions when I kept tweaking headlines. The finished page looks put-together, so working professionals and parents feel confident leaving their number.”",
            "fb.f6.name": "Lan Anh",
            "fb.f6.role": "IELTS Center for Professionals",

            "faq.eyebrow": "07 - FAQ",
            "faq.title": "Frequently asked questions about Landing Page design.",
            "faq.q1": "How is landingstudio. different from drag-and-drop builders?",
            "faq.a1": "Custom design for your brand, plus built-in spam filter, Zalo/Telegram alerts, and a live client dashboard.",
            "faq.q2": "How do spam filtering and Zalo/Telegram alerts work?",
            "faq.a2": "Validates Vietnamese phone formats, blocks bots silently, and routes verified leads with ad source right away.",
            "faq.q3": "How long does it take to launch?",
            "faq.a3": "3 to 7 business days after copy and photos are locked.",
            "faq.q4": "How can I update text or offers later?",
            "faq.a4": "You get a basic edit guide, or message us on Zalo during warranty.",
            "faq.q5": "Does pricing include ad tracking setup?",
            "faq.a5": "Yes. Facebook, Google, TikTok pixels and clean SEO tags are included.",

            "faq.q6": "What domain formats can I use?",
            "faq.a6": "Main domain, campaign subdomain (offer.brand.vn), or subfolder (brand.vn/offer).",
            "faq.q7": "If I skip the care plan, does my page go offline?",
            "faq.a7": "No. You own the page and it stays live on your domain.",

            "form.eyebrow": "08 - CONTACT",
            "form.title": "Get a layout plan & quote for your page.",
            "form.subtitle": "Leave your number or message Zalo, reply within 15 minutes.",
            "form.zaloBtn": "Chat on Zalo: 0968 293 081",
            "form.callBtn": "Call directly: 0968 293 081",
            "form.promise": "Zalo reply within 15 minutes during business hours · No spam calls.",
            "float.zalo": "Zalo Chat",
            "mob.zalo": "Zalo Chat",
            "mob.quote": "Get a quote",
            "form.nameLabel": "Full Name",
            "form.namePlaceholder": "e.g. Alex Nguyen",
            "form.phoneLabel": "Phone Number",
            "form.phonePlaceholder": "e.g. 0912345678",
            "form.noteLabel": "Interested Package or Needs",
            "form.notePlaceholder": "e.g. I need a custom Landing Page for dental clinic ads...",
            "form.submit": "Send Request",
            "form.submitting": "Sending...",
            "form.success": "Received! We will reach out to you shortly.",
            "form.errName": "Please enter your name (at least 2 characters).",
            "form.errPhone": "Please enter a valid 10-digit Vietnamese phone number.",
            "form.errorGeneric": "Something went wrong. Please double check your phone number.",
            "form.errorNetwork": "Could not reach the server. Please try again shortly.",
            "form.planPrefix": "Interested in: ",

            "footer.contact": "contact@landingstudio.info.vn - Zalo/Hotline: 0968 293 081",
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
