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

            "hero.titleLine1": "Landing Page làm riêng.",
            "hero.titleLine2": "Gọn một trang, dễ ra đơn.",
            "hero.subtitle": "Một trang web tập trung vào đúng 1 sản phẩm, lọc sẵn số ảo và báo khách ngay về Zalo, Telegram.",
            "hero.ctaPrimary": "Nhận tư vấn miễn phí",
            "hero.ctaSecondary": "Landing Page là gì?",

            "hero.cursorCopy": "Biên tập",
            "hero.cursorDesign": "Thiết kế",
            "hero.cursorLayout": "Bố cục",
            "hero.cursorGrowth": "Chuyển đổi",

            "board.hint": "Quy trình dựng trang",
            "board.pause": "Tạm dừng",
            "board.play": "Phát tiếp",
            "board.replay": "Phát lại",
            "board.n1": "Đúng 1 mục tiêu",
            "board.n2": "Thiết kế làm riêng",
            "board.n3": "Khách về Zalo",

            "lp1.eyebrow": "01 - LANDING PAGE LÀ GÌ?",
            "lp1.title": "Một trang web đơn, dẫn khách đi thẳng tới đúng 1 mục tiêu.",
            "lp1.subtitle": "Trong quảng cáo trực tuyến, Landing Page (trang đích) bỏ hết menu rườm rà để tập trung toàn bộ nội dung vào 1 sản phẩm hoặc ưu đãi, giúp khách dễ bấm đăng ký hay đặt mua ngay.",
            "lp1.web.tag": "WEBSITE THÔNG THƯỜNG",
            "lp1.web.badge": "Nhiều lối rẽ",
            "lp1.web.m1": "Trang chủ",
            "lp1.web.m2": "Giới thiệu",
            "lp1.web.m3": "Tin tức",
            "lp1.web.m4": "Sản phẩm",
            "lp1.web.p1": "Đọc tin...",
            "lp1.web.p2": "Xem mục khác",
            "lp1.web.p3": "Thoát trang",
            "lp1.web.b1": "Có nhiều trang con, nhiều menu và nhiều dòng sản phẩm.",
            "lp1.web.b2": "Khách bấm qua lại nhiều mục nên dễ phân tâm khi chạy quảng cáo.",
            "lp1.web.b3": "Hợp làm cổng thông tin công ty và cửa hàng nhiều mẫu mã.",
            "lp1.lp.tag": "LANDING PAGE (TRANG ĐÍCH)",
            "lp1.lp.badge": "1 mục tiêu duy nhất",
            "lp1.lp.wireTop": "1 sản phẩm · 1 ưu đãi · 0 menu thừa",
            "lp1.lp.wireCta": "Đăng ký / Đặt mua ngay",
            "lp1.lp.b1": "Đúng 1 trang độc lập cho 1 dịch vụ hoặc 1 chiến dịch quảng cáo.",
            "lp1.lp.b2": "Không có đường dẫn thừa, mắt đọc đi thẳng xuống nút gọi hành động.",
            "lp1.lp.b3": "Dễ đo tỷ lệ ra số khi chạy Facebook, Google, TikTok Ads.",
            "lp1.takeaway": "Website và Landing Page bổ trợ cho nhau: dùng Website để trưng bày cả doanh nghiệp, dùng Landing Page khi cần chạy quảng cáo chốt khách nhanh.",

            "lp2.eyebrow": "02 - 3 LOẠI LANDING PAGE PHỔ BIẾN",
            "lp2.title": "Chọn đúng loại trang theo mục tiêu bán hàng của bạn.",
            "lp2.subtitle": "Mỗi ngành cần một kiểu trang đích khác nhau. Nắm nhanh 3 loại cơ bản dưới đây trước khi chọn gói thiết kế.",
            "lp2.lblGoal": "Mục tiêu",
            "lp2.lblTrait": "Đặc điểm",
            "lp2.lblFit": "Phù hợp",
            "lp2.t1.title": "Thu thập khách tiềm năng",
            "lp2.t1.wireOffer": "Ưu đãi / Tư vấn miễn phí",
            "lp2.t1.wireName": "Họ tên",
            "lp2.t1.wirePhone": "Số điện thoại",
            "lp2.t1.wireBtn": "Gửi đăng ký",
            "lp2.t1.goal": "Lấy họ tên, số điện thoại để đội tư vấn gọi chốt.",
            "lp2.t1.trait": "Có form ngắn gọn kèm báo giá, quà tặng hoặc buổi tư vấn miễn phí.",
            "lp2.t1.fit": "Nha khoa, thẩm mỹ, bất động sản, khóa học, Pilates.",
            "lp2.t1.cta": "Tư vấn làm loại này →",
            "lp2.t2.title": "Bán hàng trực tiếp",
            "lp2.t2.wireProduct": "1 sản phẩm chính · Ảnh thật",
            "lp2.t2.wirePrice": "Giá bán · Đánh giá",
            "lp2.t2.wireBtn": "Đặt mua ngay",
            "lp2.t2.goal": "Thuyết phục khách quyết định mua ngay trên trang.",
            "lp2.t2.trait": "Đủ lợi ích, hình ảnh thật, bảng giá, đánh giá khách cũ và nút đặt hàng.",
            "lp2.t2.fit": "Mỹ phẩm, thời trang, đồ gia dụng, sản phẩm bán lẻ chạy Ads.",
            "lp2.t2.cta": "Tư vấn làm loại này →",
            "lp2.t3.title": "Trung gian chuyển đổi",
            "lp2.t3.wireInfo": "Tóm tắt lợi ích · Không có form",
            "lp2.t3.wireBtn": "Tới giỏ hàng / Zalo →",
            "lp2.t3.goal": "Cung cấp thông tin đủ tin cậy rồi chuyển khách về trang mua chính.",
            "lp2.t3.trait": "Không có form đăng ký, chỉ dùng nút dẫn sang giỏ hàng, Zalo hoặc sàn TMĐT.",
            "lp2.t3.fit": "Cửa hàng nhiều mẫu mã, mở bán vé sự kiện, sàn thương mại điện tử.",
            "lp2.t3.cta": "Tư vấn làm loại này →",

            "ch2.eyebrow": "03 - KHÁC BIỆT TẠI LANDINGSTUDIO.",
            "ch2.title": "Đã hiểu Landing Page, vậy làm tại landingstudio. khác chỗ nào?",
            "ch2.p1": "Nhiều đơn vị chi hàng chục triệu chạy Facebook, Google, TikTok nhưng dùng trang mẫu kéo thả giống hệt đối thủ. Khách bấm vào thấy rối mắt nên thoát sớm, còn số điện thoại thật lại nằm chờ trong bảng tính tới cuối ngày.",
            "ch2.p2": "Chúng tôi giải quyết cả hai điểm nghẽn: thiết kế giao diện làm riêng theo từng ngành, tích hợp sẵn lọc số ảo và báo khách mới ngay về Zalo, Telegram cho đội bán hàng.",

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
            "ch2.u1.newNote": "Bố cục thoáng, ảnh sắc nét, tập trung đúng một hành động đăng ký.",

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

            "ch3.eyebrow": "04 - CHUẨN THẨM MỸ THAM KHẢO",
            "ch3.title": "Thước đo thẩm mỹ từ các trang web tuyển chọn trên A1.Gallery.",
            "ch3.subtitle": "Thay vì chạy theo kiểu dàn trang chớp nháy rối mắt, đây là chuẩn mực bố cục, khoảng trắng và kiểu chữ mà chúng tôi áp dụng khi thiết kế cho khách hàng.",
            "stage.desktop": "Máy tính",
            "stage.mobile": "Điện thoại",
            "stage.inlineOnly": "Chỉ xem trực tiếp trong khung",
            "stage.loading": "Đang tải trang tham khảo...",
            "a1.previewBtn": "Xem thử trong khung",
            "a1.activeLabel": "Đang xem trong khung",

            "ch4.eyebrow": "05 - QUY TRÌNH VÀ BẢNG GIÁ",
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
            "pricing.title": "Chi phí một lần, sở hữu lâu dài.",
            "pricing.subtitle": "Chọn gói phù hợp để điền nhanh xuống mục liên hệ bên dưới.",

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

            "care.eyebrow": "06 - CHĂM SÓC & VẬN HÀNH SAU BÀN GIAO",
            "care.title": "Bạn tập trung bán hàng, kỹ thuật để chúng tôi lo.",
            "care.freeNote": "Miễn phí tháng đầu Gói An Tâm, hoặc trừ thẳng 490.000đ khi chọn gói cao hơn.",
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

            "fb.eyebrow": "07 - KHÁCH HÀNG NHẮN GÌ",
            "fb.title": "Chuyện thật sau khi lên trang, trích lại từ tin nhắn của khách.",
            "fb.subtitle": "Không có câu khen hoa mỹ hay số liệu phóng đại, chỉ là vài dòng trao đổi đời thường sau khi các anh chị nhận trang và bắt đầu chạy quảng cáo.",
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

            "faq.eyebrow": "08 - HỎI ĐÁP",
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

            "faq.q6": "Landing Page thường dùng đường dẫn (tên miền) như thế nào?",
            "faq.a6": "Bạn có thể gắn trực tiếp lên tên miền chính (vd: thuonghieu.vn), tên miền phụ cho từng chiến dịch (vd: uudai.thuonghieu.vn), hoặc thư mục con trên website sẵn có (vd: thuonghieu.vn/uu-dai). Đội kỹ thuật sẽ cấu hình sẵn cho bạn.",

            "form.eyebrow": "09 - LIÊN HỆ",
            "form.title": "Chốt loại Landing Page phù hợp cho chiến dịch tiếp theo của bạn.",
            "form.subtitle": "Để lại số điện thoại, mình sẽ nhắn Zalo hoặc gọi trao đổi trực tiếp phương án thiết kế và báo giá chi tiết.",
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
            "nav.whatIsLp": "What is it?",
            "nav.lpTypes": "3 page types",
            "nav.story": "Why us",
            "nav.pricing": "Pricing",
            "nav.faq": "FAQ",
            "nav.cta": "Contact",

            "hero.titleLine1": "Custom Landing Pages.",
            "hero.titleLine2": "One page, real inquiries.",
            "hero.subtitle": "A focused page built for one offer, with built-in spam filtering and instant Zalo, Telegram lead alerts.",
            "hero.ctaPrimary": "Get a free consultation",
            "hero.ctaSecondary": "What is a Landing Page?",

            "hero.cursorCopy": "Copywriter",
            "hero.cursorDesign": "UI Designer",
            "hero.cursorLayout": "Art Director",
            "hero.cursorGrowth": "Conversion",

            "board.hint": "Page build flow",
            "board.pause": "Pause",
            "board.play": "Play",
            "board.replay": "Replay",
            "board.n1": "One clear goal",
            "board.n2": "Custom built",
            "board.n3": "Leads to Zalo",

            "lp1.eyebrow": "01 - WHAT IS A LANDING PAGE?",
            "lp1.title": "A single web page built to guide visitors toward one action.",
            "lp1.subtitle": "In online advertising, a landing page strips away distracting menus so visitors focus on one offer and easily sign up or buy right away.",
            "lp1.web.tag": "REGULAR WEBSITE",
            "lp1.web.badge": "Many exits",
            "lp1.web.m1": "Home",
            "lp1.web.m2": "About",
            "lp1.web.m3": "Blog",
            "lp1.web.m4": "Catalog",
            "lp1.web.p1": "Read blog...",
            "lp1.web.p2": "Browse more",
            "lp1.web.p3": "Leaves site",
            "lp1.web.b1": "Multiple subpages, menus, and product lines.",
            "lp1.web.b2": "Visitors click around and lose focus during paid campaigns.",
            "lp1.web.b3": "Best for company hubs and stores with large catalogs.",
            "lp1.lp.tag": "LANDING PAGE",
            "lp1.lp.badge": "One clear goal",
            "lp1.lp.wireTop": "1 offer · 1 focus · 0 extra menus",
            "lp1.lp.wireCta": "Sign up / Buy now",
            "lp1.lp.b1": "One standalone page dedicated to a single offer or ad campaign.",
            "lp1.lp.b2": "No extra links pulling attention away from the main button.",
            "lp1.lp.b3": "Simple to measure lead cost on Facebook, Google, and TikTok Ads.",
            "lp1.takeaway": "Websites and landing pages work side by side: use a website to present your whole business, and a landing page to convert ad traffic fast.",

            "lp2.eyebrow": "02 - 3 COMMON LANDING PAGE TYPES",
            "lp2.title": "Pick the page type that matches your sales goal.",
            "lp2.subtitle": "Different industries need different page structures. Here are the three core types before you choose a design package.",
            "lp2.lblGoal": "Goal",
            "lp2.lblTrait": "Structure",
            "lp2.lblFit": "Best for",
            "lp2.t1.title": "Lead Generation Page",
            "lp2.t1.wireOffer": "Free quote / consultation",
            "lp2.t1.wireName": "Full name",
            "lp2.t1.wirePhone": "Phone number",
            "lp2.t1.wireBtn": "Submit",
            "lp2.t1.goal": "Collect name and phone number so your sales team can call back.",
            "lp2.t1.trait": "Short form paired with a quote, gift, or free consultation.",
            "lp2.t1.fit": "Dental clinics, spas, real estate, courses, Pilates studios.",
            "lp2.t1.cta": "Ask about this type →",
            "lp2.t2.title": "Sales Page",
            "lp2.t2.wireProduct": "1 core product · Real photos",
            "lp2.t2.wirePrice": "Price · Reviews",
            "lp2.t2.wireBtn": "Order now",
            "lp2.t2.goal": "Convince visitors to buy directly on the page.",
            "lp2.t2.trait": "Clear benefits, real photos, pricing, buyer reviews, and order button.",
            "lp2.t2.fit": "Skincare, fashion, home goods, single-product ad campaigns.",
            "lp2.t2.cta": "Ask about this type →",
            "lp2.t3.title": "Click-Through Page",
            "lp2.t3.wireInfo": "Quick summary · No form",
            "lp2.t3.wireBtn": "Go to cart / Zalo →",
            "lp2.t3.goal": "Warm up visitors with key facts, then send them to the checkout page.",
            "lp2.t3.trait": "No signup form; uses buttons linking to cart, Zalo, or marketplaces.",
            "lp2.t3.fit": "Multi-SKU stores, event ticket launches, e-commerce funnels.",
            "lp2.t3.cta": "Ask about this type →",

            "ch2.eyebrow": "03 - WHY LANDINGSTUDIO.",
            "ch2.title": "Now that you know what a Landing Page is, how are we different?",
            "ch2.p1": "Many businesses spend heavily on Facebook, Google, and TikTok ads using recycled drag-and-drop templates. Visitors leave unimpressed, while real inquiries sit untouched in spreadsheets until evening.",
            "ch2.p2": "We fix both issues: custom layouts built for your industry, paired with automatic spam filtering and instant Zalo, Telegram lead alerts for your sales team.",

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

            "ch3.eyebrow": "04 - DESIGN BENCHMARKS",
            "ch3.title": "Visual craft benchmarked against standout sites on A1.Gallery.",
            "ch3.subtitle": "Instead of noisy flash-sale templates, these curated sites from A1.Gallery represent the restraint, typography, and clarity we bring to client pages.",
            "stage.desktop": "Desktop",
            "stage.mobile": "Mobile",
            "stage.inlineOnly": "In-page preview only",
            "stage.loading": "Loading reference...",
            "a1.previewBtn": "Preview in frame",
            "a1.activeLabel": "Currently in frame",

            "ch4.eyebrow": "05 - PROCESS AND PRICING",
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
            "pricing.title": "One-time fee, built to own long-term.",
            "pricing.subtitle": "Pick a package to prefill the inquiry form below.",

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

            "care.eyebrow": "06 - POST-LAUNCH CARE & OPERATIONS",
            "care.title": "You focus on closing sales, we handle the tech.",
            "care.freeNote": "First month free with Care Basic, or 490,000đ off higher tiers.",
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

            "fb.eyebrow": "07 - CLIENT NOTES",
            "fb.title": "Everyday notes from clients after going live.",
            "fb.subtitle": "No polished ad copy or exaggerated claims, just real messages sent in Zalo and Telegram chats once campaigns started running.",
            "fb.f1.meta": "Via Zalo · 10 days into ads",
            "fb.f1.quote": "“Just noticed today, since switching to the new page, we barely get junk phone numbers anymore. The receptionists love that Zalo pings the moment someone submits, so they call back right away instead of waiting for a sheet export at night.”",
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
            "fb.f4.quote": "“Hey, I need to swap in this month's promo and two new photos I just took, sending them here. Having the care plan really saves me a headache since I'm not tech-savvy and someone always updates it the same day.”",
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

            "faq.eyebrow": "08 - FAQ",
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

            "faq.q6": "What domain or URL formats can a Landing Page use?",
            "faq.a6": "You can publish it on your main domain (e.g. brand.vn), a campaign subdomain (e.g. offer.brand.vn), or a subfolder on your current site (e.g. brand.vn/offer). Our team handles the setup for you.",

            "form.eyebrow": "09 - CONTACT",
            "form.title": "Pick the right Landing Page type for your next campaign.",
            "form.subtitle": "Leave your phone number and we will message on Zalo or call directly with the best layout plan and quote.",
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
