(() => {
    "use strict";

    const STORAGE_KEY = "landingstudio_lang";
    const DEFAULT_LANG = "vi";

    const DICTIONARY = {
        vi: {
            "nav.story": "Sứ mệnh",
            "nav.demos": "Tham khảo",
            "nav.pricing": "Bảng giá",
            "nav.feedback": "Phản hồi",
            "nav.faq": "Hỏi đáp",
            "nav.cta": "Liên hệ",

            "hero.titleLine1": "Thiết kế có chủ đích.",
            "hero.titleLine2": "Chuyển đổi có chiều sâu.",
            "hero.subtitle": "Mỗi thương hiệu xứng đáng một khung hình độc bản.",
            "hero.ctaPrimary": "Nhận tư vấn miễn phí",
            "hero.ctaSecondary": "Xem hành trình",

            "board.hint": "Kéo khung để sắp xếp",
            "board.reset": "Căn lại",
            "board.n1": "Bản sắc riêng",
            "board.n2": "Chế tác độc bản",
            "board.n3": "Khách hàng thật",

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
            "stage.desktop": "Máy tính",
            "stage.mobile": "Điện thoại",
            "stage.inlineOnly": "Chỉ xem trực tiếp trong khung",
            "stage.loading": "Đang tải trang tham khảo...",
            "a1.previewBtn": "Xem thử trong khung",
            "a1.activeLabel": "Đang xem trong khung",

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
            "pricing.subtitle": "Giá làm một lần, phân tách rõ quyền theo dõi dữ liệu để bạn chọn đúng nhu cầu.",

            "pricing.p1.name": "Studio Start",
            "pricing.p1.time": "3 ngày",
            "pricing.p1.price": "3.900.000đ",
            "pricing.p1.desc": "Phù hợp sản phẩm mới ra mắt, cần trang gọn đẹp để chạy thử quảng cáo.",
            "pricing.p1.f1": "- Giao diện thiết kế riêng, hiển thị mượt trên điện thoại",
            "pricing.p1.f2": "- Chặn số điện thoại ảo và đơn rác tự động",
            "pricing.p1.f3": "- Ghi nhận đúng nguồn khách từ Facebook, Google, TikTok",
            "pricing.p1.f4": "- Lưu danh sách khách đăng ký an toàn trên hệ thống",
            "pricing.p1.btn": "Chọn Studio Start",

            "pricing.p2.badge": "Phổ biến nhất",
            "pricing.p2.name": "Studio Growth",
            "pricing.p2.time": "5 ngày",
            "pricing.p2.price": "6.900.000đ",
            "pricing.p2.desc": "Dành cho bên chạy quảng cáo đều đặn, cần Sale gọi chốt ngay khi khách gửi số.",
            "pricing.p2.f1": "- Thiết kế riêng theo ngành, dẫn dắt khách tới nút đăng ký",
            "pricing.p2.f2": "- Khách vừa điền số là báo tin ngay về Zalo, Telegram nhóm Sale",
            "pricing.p2.f3": "- Gửi báo cáo tổng hợp lượt xem và số đơn theo ngày hoặc tuần",
            "pricing.p2.f4": "- Chuẩn hóa nội dung và từ khóa giúp Google dễ tìm thấy",
            "pricing.p2.btn": "Chọn Studio Growth",

            "pricing.p3.name": "Studio Signature",
            "pricing.p3.time": "7 ngày",
            "pricing.p3.price": "11.900.000đ",
            "pricing.p3.desc": "Cho dự án ngân sách lớn, cần tự theo dõi traffic và kiểm soát đội Sale trực tuyến.",
            "pricing.p3.f1": "- Thiết kế độc bản toàn trang theo nhận diện thương hiệu cao cấp",
            "pricing.p3.f2": "- Cấp tài khoản đăng nhập Web quản lý Traffic và Leads trực tiếp",
            "pricing.p3.f3": "- Lọc khách theo ngày, nguồn Ads, thiết bị và xuất file Excel, PDF",
            "pricing.p3.f4": "- Đồng bộ báo đơn đa kênh kèm hỗ trợ kỹ thuật ổn định 12 tháng",
            "pricing.p3.btn": "Chọn Studio Signature",

            "care.eyebrow": "04 - CHĂM SÓC & BẢO TRÌ",
            "care.title": "Giữ trang luôn mượt, đổi ưu đãi nhanh khi chiến dịch thay đổi.",
            "care.freeNote": "Tặng 3 tháng vận hành cơ bản cho mọi trang thiết kế mới.",
            "care.monthly": "Theo Tháng",
            "care.yearly": "Theo Năm -20%",
            "care.perMonth": "/tháng",
            "care.yearlyNote": "Thanh toán theo năm",
            "care.monthlyNote": "Đóng linh hoạt từng tháng",
            "care.btn": "Đăng ký gói này",

            "care.c1.name": "Gói An Tâm",
            "care.c1.f1": "- Giữ trang chạy nhanh, không gián đoạn khi chạy Ads",
            "care.c1.f2": "- Kiểm tra luồng lọc số ảo và báo đơn Zalo, Telegram",
            "care.c1.f3": "- Sao lưu danh sách khách hàng định kỳ hàng tuần",
            "care.c1.f4": "- Sửa chữ, thay ảnh hoặc bảng giá 2 lần mỗi tháng",

            "care.c2.badge": "Khuyên dùng",
            "care.c2.name": "Gói Đồng Hành",
            "care.c2.f1": "- Bao gồm đầy đủ quyền lợi của Gói An Tâm",
            "care.c2.f2": "- Đổi banner, ưu đãi trong ngày không giới hạn",
            "care.c2.f3": "- Tặng 1 trang nhân bản mỗi tháng để test chiến dịch",
            "care.c2.f4": "- Tổng kết rõ kênh quảng cáo nào ra nhiều khách thật nhất",

            "care.c3.name": "Gói Tăng Trưởng",
            "care.c3.f1": "- Bao gồm đầy đủ quyền lợi của Gói Đồng Hành",
            "care.c3.f2": "- Làm mới giao diện và ảnh theo từng mùa chiến dịch",
            "care.c3.f3": "- Thử nghiệm tiêu đề và nút đăng ký để tăng tỷ lệ chốt",
            "care.c3.f4": "- Ưu tiên xử lý gấp yêu cầu qua Zalo và Telegram riêng",

            "fb.eyebrow": "05 - KHÁCH HÀNG NHẮN GÌ",
            "fb.title": "Chuyện thật sau khi lên trang, trích lại từ tin nhắn của khách.",
            "fb.subtitle": "Không có câu khen hoa mỹ hay số liệu phóng đại — chỉ là vài dòng trao đổi đời thường sau khi các anh chị nhận trang và bắt đầu chạy quảng cáo.",
            "fb.f1.meta": "Qua Zalo · sau 10 ngày chạy Ads",
            "fb.f1.quote": "“Hôm nay bên anh mới để ý, từ bữa đổi sang trang mới khách để lại số ít bị mấy số linh tinh hẳn. Mấy bạn lễ tân thích nhất cái vụ khách vừa điền là Zalo nổ liền, gọi lại luôn nên đỡ bị khách quên như hồi trước cứ cuối ngày mới xuất file.”",
            "fb.f1.name": "Anh Hưng",
            "fb.f1.role": "Phòng khám Nha khoa (Cầu Giấy)",
            "fb.f2.meta": "Gửi sau buổi nghiệm thu",
            "fb.f2.quote": "“Thật ra lúc đầu chị hơi ngại làm riêng vì sợ lâu với đắt hơn mấy bên kéo thả, mà chốt lại làm xong nhìn trên điện thoại ưng thật em ạ. Nhìn nó nhẹ nhàng đúng kiểu phòng tập của chị, không bị sến hay chữ nhảy loạn lên. Mấy chị khách vào đặt lịch thử khen trang dễ nhìn.”",
            "fb.f2.name": "Chị Trang",
            "fb.f2.role": "Tiệm Pilates (Tây Hồ)",
            "fb.f3.meta": "Nhóm Telegram · cuối tháng đầu",
            "fb.f3.quote": "“Cái ghi nguồn chiến dịch ok phết ông ạ. Trước chạy 3 nhóm quảng cáo lẫn lộn chẳng biết khách gọi từ bài nào, giờ cứ ting tin nhắn Telegram là hiện luôn tên chiến dịch, tối về tắt mấy nhóm đốt tiền dễ hơn nhiều.”",
            "fb.f3.name": "Minh Khôi",
            "fb.f3.role": "Chạy Ads BĐS khu Đông",
            "fb.f4.meta": "Nhắn Zalo · tuần thứ 3",
            "fb.f4.quote": "“Em ơi nay chị muốn đổi lại chương trình ưu đãi tháng mới với thêm 2 tấm ảnh mới chụp, gửi qua đây em sửa giúp chị nhé. Công nhận có gói chăm sóc đỡ đau đầu hẳn, chị không rành máy tính nên cứ nhắn là có người xử lý liền trong buổi.”",
            "fb.f4.name": "Chị Duyên",
            "fb.f4.role": "Spa chăm sóc da (Quận 3)",
            "fb.f5.meta": "Sau đợt mở bán vé",
            "fb.f5.quote": "“Hôm trước mở bán vé sợ đông người bấm vào điện thoại load chậm, may mà chạy mượt từ đầu tới cuối. Form gọn nên tỷ lệ người điền hết cao hơn đợt trước mình tự kéo trang. Đợt sau làm khóa mới anh lại nhờ làm thêm 1 trang nữa nhé.”",
            "fb.f5.name": "Anh Đức",
            "fb.f5.role": "Workshop tài chính cá nhân",
            "fb.f6.meta": "Qua Zalo · sau 1 tháng",
            "fb.f6.quote": "“Điểm chị đánh giá cao nhất là lúc góp ý sửa chữ sửa màu em làm kỹ, không bị khó chịu khi chị đổi đi đổi lại mấy chỗ tiêu đề. Giao diện nhìn đàng hoàng nên phụ huynh với học viên đi làm vào xem cũng tin tưởng hơn.”",
            "fb.f6.name": "Chị Lan Anh",
            "fb.f6.role": "Trung tâm IELTS người đi làm",
            "fb.footnote": "Trích lại từ tin nhắn Zalo và nhóm trao đổi dự án (đã xin phép khách hàng ẩn thông tin cá nhân).",

            "faq.eyebrow": "06 - HỎI ĐÁP",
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

            "form.eyebrow": "07 - LIÊN HỆ",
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
            "nav.feedback": "Feedback",
            "nav.faq": "FAQ",
            "nav.cta": "Contact",

            "hero.titleLine1": "Designed with intention.",
            "hero.titleLine2": "Built for conversion.",
            "hero.subtitle": "Every brand deserves an unborrowed frame.",
            "hero.ctaPrimary": "Get a free consultation",
            "hero.ctaSecondary": "View journey",

            "board.hint": "Drag any frame to rearrange",
            "board.reset": "Align",
            "board.n1": "Distinct identity",
            "board.n2": "Bespoke craft",
            "board.n3": "Real leads",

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
            "ch3.subtitle": "Instead of noisy flash-sale templates, these curated sites from A1.Gallery represent the restraint, typography, and clarity we bring to client pages.",
            "stage.desktop": "Desktop",
            "stage.mobile": "Mobile",
            "stage.inlineOnly": "In-page preview only",
            "stage.loading": "Loading reference...",
            "a1.previewBtn": "Preview in frame",
            "a1.activeLabel": "Currently in frame",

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
            "pricing.subtitle": "One-time build fee, structured by how you track traffic and manage leads.",

            "pricing.p1.name": "Studio Start",
            "pricing.p1.time": "3 days",
            "pricing.p1.price": "3,900,000đ",
            "pricing.p1.desc": "Ideal for new launches needing a clean page to test paid campaigns.",
            "pricing.p1.f1": "- Custom mobile-first layout without generic templates",
            "pricing.p1.f2": "- Automatic Vietnamese phone validation and spam filtering",
            "pricing.p1.f3": "- Tracks visitor sources from Facebook, Google, and TikTok",
            "pricing.p1.f4": "- Stores verified inquiries safely inside the system",
            "pricing.p1.btn": "Select Studio Start",

            "pricing.p2.badge": "Most Popular",
            "pricing.p2.name": "Studio Growth",
            "pricing.p2.time": "5 days",
            "pricing.p2.price": "6,900,000đ",
            "pricing.p2.desc": "Built for ongoing advertisers whose sales team calls leads right away.",
            "pricing.p2.f1": "- Tailored industry design guiding visitors straight to inquiry",
            "pricing.p2.f2": "- Instant lead alerts pushed directly to Zalo and Telegram",
            "pricing.p2.f3": "- Daily or weekly traffic and inquiry summary reports",
            "pricing.p2.f4": "- Clean SEO structure to support organic search discovery",
            "pricing.p2.btn": "Select Studio Growth",

            "pricing.p3.name": "Studio Signature",
            "pricing.p3.time": "7 days",
            "pricing.p3.price": "11,900,000đ",
            "pricing.p3.desc": "For larger ad budgets requiring direct portal access and team tracking.",
            "pricing.p3.f1": "- Flagship custom design built to elevate brand trust",
            "pricing.p3.f2": "- Dedicated Client Portal login for live Traffic & Leads",
            "pricing.p3.f3": "- Filter leads by date, device, or campaign and export Excel/PDF",
            "pricing.p3.f4": "- Multi-channel alerts plus 12 months of technical support",
            "pricing.p3.btn": "Select Studio Signature",

            "care.eyebrow": "04 - CARE & MAINTENANCE",
            "care.title": "Keep pages fast and swap promos quickly as campaigns evolve.",
            "care.freeNote": "Includes 3 months of basic upkeep free with every new build.",
            "care.monthly": "Monthly",
            "care.yearly": "Annual -20%",
            "care.perMonth": "/mo",
            "care.yearlyNote": "Billed annually",
            "care.monthlyNote": "Flexible monthly billing",
            "care.btn": "Select this plan",

            "care.c1.name": "Care Basic",
            "care.c1.f1": "- Keeps your page fast and online through busy ad runs",
            "care.c1.f2": "- Ongoing checks on spam filters and Zalo/Telegram alerts",
            "care.c1.f3": "- Weekly automated backups of your inquiry list",
            "care.c1.f4": "- Up to 2 copy, photo, or pricing edits each month",

            "care.c2.badge": "Recommended",
            "care.c2.name": "Care Growth",
            "care.c2.f1": "- Includes everything in Care Basic",
            "care.c2.f2": "- Unlimited same-day banner and promo updates",
            "care.c2.f3": "- 1 cloned page variant monthly to split-test campaigns",
            "care.c2.f4": "- Clear monthly breakdown of top-converting ad channels",

            "care.c3.name": "Care Scale",
            "care.c3.f1": "- Includes everything in Care Growth",
            "care.c3.f2": "- Seasonal visual refreshes tailored to major launches",
            "care.c3.f3": "- Headline and CTA tests designed to lift form completion",
            "care.c3.f4": "- Priority direct support via dedicated Zalo and Telegram",

            "fb.eyebrow": "05 - CLIENT NOTES",
            "fb.title": "Everyday notes from clients after going live.",
            "fb.subtitle": "No polished ad copy or exaggerated claims — just real messages sent in Zalo and Telegram chats once campaigns started running.",
            "fb.f1.meta": "Via Zalo · 10 days into ads",
            "fb.f1.quote": "“Just noticed today — since switching to the new page, we barely get junk phone numbers anymore. The receptionists love that Zalo pings the moment someone submits, so they call back right away instead of waiting for a sheet export at night.”",
            "fb.f1.name": "Hung",
            "fb.f1.role": "Dental Clinic (Cau Giay)",
            "fb.f2.meta": "Sent after handover",
            "fb.f2.quote": "“Honestly I hesitated at first because custom design sounded pricier than drag-and-drop tools, but seeing it on my phone made it worth it. It feels calm and fits my studio without flashy gimmicks or broken text. Several trial clients said the page was super easy to read.”",
            "fb.f2.name": "Trang",
            "fb.f2.role": "Pilates Studio (Tay Ho)",
            "fb.f3.meta": "Telegram group · end of month 1",
            "fb.f3.quote": "“The ad-source tagging is super handy. Before this I ran three ad sets and couldn't tell which one brought actual calls; now every Telegram alert shows the exact campaign name, so cutting wasted spend at night is way easier.”",
            "fb.f3.name": "Minh Khoi",
            "fb.f3.role": "Real Estate Ad Buyer",
            "fb.f4.meta": "Zalo chat · week 3",
            "fb.f4.quote": "“Hey, I need to swap in this month's promo and two new photos I just took — sending them here. Having the care plan really saves me a headache since I'm not tech-savvy and someone always updates it the same day.”",
            "fb.f4.name": "Duyen",
            "fb.f4.role": "Skincare Spa (District 3)",
            "fb.f5.meta": "After ticket launch",
            "fb.f5.quote": "“I worried the page would lag on phones when ticket sales opened and traffic spiked, but it stayed smooth the whole time. The short form also got more people to finish booking than my old builder page. I'll ping you again for the next cohort.”",
            "fb.f5.name": "Duc",
            "fb.f5.role": "Personal Finance Workshop",
            "fb.f6.meta": "Via Zalo · after 1 month",
            "fb.f6.quote": "“What I appreciated most was how patient you were during copy and color revisions when I kept tweaking headlines. The finished page looks put-together, so working professionals and parents feel confident leaving their number.”",
            "fb.f6.name": "Lan Anh",
            "fb.f6.role": "IELTS Center for Professionals",
            "fb.footnote": "Shared from real Zalo and project group chats (personal details omitted with client permission).",

            "faq.eyebrow": "06 - FAQ",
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

            "form.eyebrow": "07 - CONTACT",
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
