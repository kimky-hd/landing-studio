(function (global) {
    "use strict";

    var app = global.KinetaApp || {};

    app.STUDIO_CONFIG = {
        API_BASE_URL: "https://api.landingstudio.info.vn",
        LEADS_ENDPOINT: "",
        CLIENT_API_KEY: ""
    };

    app.JOURNEY_DATA = [
        {
            stepRange: "00 - 15 Phút",
            tag: "Giai đoạn 01 / Đánh giá chuyên sâu",
            duration: "15'",
            detail:
                "Trước khi bước lên máy tập, HLV sẽ quan sát trực tiếp biên độ vận động khớp vai, độ võng thắt lưng và kết hợp dữ liệu InBody để mọi bài tập tiếp theo đều đi đúng vào gốc rễ vấn đề của bạn.",
            img: "https://images.unsplash.com/photo-1540497077202-7c8a3999166f?auto=format&fit=crop&w=1200&q=85",
            alt: "Phân tích tư thế và chỉ số cơ thể tại KINETA",
            fallback: "https://placehold.co/1200x750/222B26/F4EFEA?text=KINETA+01+ASSESSMENT"
        },
        {
            stepRange: "15 - 50 Phút",
            tag: "Giai đoạn 02 / Chuyển động kiểm soát",
            duration: "35'",
            detail:
                "Thực hành chuỗi động tác trên máy Reformer gỗ nhập khẩu với hệ thống lò xo tùy chỉnh theo thể trạng. HLV đồng hành 1:1 điều chỉnh nhịp thở và góc khớp giúp giải phóng căng cứng vai gáy ngay trong buổi đầu.",
            img: "https://images.unsplash.com/photo-1518611012118-696072aa579a?auto=format&fit=crop&w=1200&q=85",
            alt: "Tập luyện 1 kèm 1 trên máy Reformer gỗ tại KINETA",
            fallback: "https://placehold.co/1200x750/222B26/F4EFEA?text=KINETA+02+REFORMER"
        },
        {
            stepRange: "50 - 60 Phút",
            tag: "Giai đoạn 03 / Thư giãn & Đề xuất lộ trình",
            duration: "10'",
            detail:
                "Kết thúc buổi tập bằng bài giãn cơ sâu kết hợp khăn lạnh tinh dầu tự nhiên. Bạn nhận lại hồ sơ phân tích tư thế cùng lộ trình tập luyện gợi ý phù hợp với lịch sinh hoạt cá nhân.",
            img: "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?auto=format&fit=crop&w=1200&q=85",
            alt: "Thư giãn cơ sâu và phục hồi sau buổi tập tại KINETA",
            fallback: "https://placehold.co/1200x750/222B26/F4EFEA?text=KINETA+03+RECOVERY"
        }
    ];

    global.KinetaApp = app;
})(window);
