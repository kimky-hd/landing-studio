<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.studio.gateway.service.AuthService" %>
<%
    String ctx = request.getContextPath();
    if (AuthService.isUserSessionValid(session)) {
        String role = String.valueOf(session.getAttribute("authRole"));
        String dest = "ADMIN".equalsIgnoreCase(role) ? "/admin/dashboard" : "/admin/client-portal";
        response.sendRedirect(ctx + dest);
        return;
    }
    String errorParam = request.getParameter("error");
    String loggedOutParam = request.getParameter("loggedOut");
%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>landingstudio. — Đăng nhập Cổng Quản Trị</title>
    <link rel="icon" type="image/svg+xml" href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 64 64'%3E%3Crect width='64' height='64' rx='16' fill='%23FFFFFF' stroke='%23DFE1E6' stroke-width='2'/%3E%3Ctext x='50%25' y='54%25' dominant-baseline='middle' text-anchor='middle' font-family='Plus Jakarta Sans,Inter,sans-serif' font-size='28' letter-spacing='-1'%3E%3Ctspan font-weight='700' fill='%230C66E4'%3El%3C/tspan%3E%3Ctspan font-weight='400' fill='%23172B4D'%3Es.%3C/tspan%3E%3C/text%3E%3C/svg%3E">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&family=Plus+Jakarta+Sans:wght@400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/admin.generated.css?v=20261225-tw4">
    <style>
        body {
            font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
            background-color: #F5F6F7;
            background-image: radial-gradient(#D5DADD 1px, transparent 1px);
            background-size: 22px 22px;
            color: #172B4D;
        }
        .brand-wordmark {
            font-family: 'Plus Jakarta Sans', 'Inter', sans-serif;
        }
    </style>
</head>
<body class="min-h-screen flex items-center justify-center px-4 py-10 antialiased">
    <div class="w-full max-w-[430px]">
        <div class="bg-white border border-[#DFE1E6] rounded-xl p-8 shadow-[0_2px_10px_rgba(23,43,77,0.04)]">
            <div class="flex items-center justify-between mb-6 pb-5 border-b border-[#EBECF0]">
                <a href="<%= ctx %>/" class="brand-wordmark inline-flex items-center gap-2.5 select-none group">
                    <span class="w-9 h-9 rounded-lg bg-white border border-[#DFE1E6] shadow-[0_1px_2px_rgba(23,43,77,0.06)] inline-flex items-center justify-center text-[15px] tracking-[-0.04em] leading-none shrink-0 group-hover:border-[#0C66E4]/40 transition-colors">
                        <span class="font-bold text-[#0C66E4]">l</span><span class="font-normal text-[#172B4D]">s.</span>
                    </span>
                    <span class="inline-flex items-baseline text-[21px] tracking-[-0.035em] leading-none">
                        <span class="font-bold text-[#0C66E4] group-hover:text-[#0055CC] transition-colors">landing</span><span class="font-normal text-[#172B4D]">studio.</span>
                    </span>
                </a>
                <span class="inline-flex items-center px-2.5 py-1 rounded text-[11px] font-medium tracking-wide uppercase bg-[#F5F6F7] text-[#5E6C84] border border-[#DFE1E6]">
                    Admin &amp; Client Portal
                </span>
            </div>

            <!-- Alert Banner (Dynamic + Server-rendered) -->
            <div id="authAlertBox" class="<%= ("invalid".equals(errorParam) || "server".equals(errorParam) || "1".equals(loggedOutParam)) ? "" : "hidden " %>mb-5 px-3.5 py-2.5 rounded-lg border text-[13px] <%= "1".equals(loggedOutParam) ? "border-[#C5E2CE] bg-[#EBF5EE] text-[#107E3E]" : "border-[#F5C2C7] bg-[#FDECEE] text-[#B00020]" %>" role="alert">
                <% if ("invalid".equals(errorParam)) { %>
                    Tên đăng nhập hoặc mật khẩu không chính xác, hoặc tài khoản đang bị khóa.
                <% } else if ("server".equals(errorParam)) { %>
                    Không thể kết nối cơ sở dữ liệu. Vui lòng kiểm tra cấu hình MySQL.
                <% } else if ("1".equals(loggedOutParam)) { %>
                    Bạn đã đăng xuất an toàn khỏi hệ thống.
                <% } %>
            </div>

            <!-- VIEW 1: LOGIN FORM -->
            <div id="loginPanel">
                <div class="mb-5">
                    <h1 class="text-[18px] font-semibold text-[#172B4D] tracking-tight">Đăng nhập hệ thống</h1>
                    <p class="text-[13px] text-[#5E6C84] mt-1">Theo dõi hiệu suất Landing Page, lưu lượng truy cập và danh sách Leads.</p>
                </div>

                <form id="loginForm" method="post" action="<%= ctx %>/admin/login" class="space-y-4">
                    <div>
                        <label for="username" class="block text-[12px] font-medium text-[#44546F] mb-1.5">
                            Tên đăng nhập hoặc Email
                        </label>
                        <input
                            id="username"
                            name="username"
                            type="text"
                            required
                            autocomplete="username"
                            autofocus
                            placeholder="Nhập tên đăng nhập hoặc email"
                            class="w-full h-10 px-3 rounded-lg border border-[#DFE1E6] bg-white text-[14px] text-[#172B4D] placeholder-[#8993A4] focus:outline-none focus:border-[#0C66E4] focus:ring-2 focus:ring-[#0C66E4]/15 transition-colors"
                        >
                    </div>

                    <div>
                        <div class="flex items-center justify-between mb-1.5">
                            <label for="password" class="block text-[12px] font-medium text-[#44546F]">
                                Mật khẩu
                            </label>
                            <button
                                type="button"
                                id="openForgotBtn"
                                class="text-[12px] font-medium text-[#0C66E4] hover:underline"
                            >
                                Quên mật khẩu?
                            </button>
                        </div>
                        <div class="relative">
                            <input
                                id="password"
                                name="password"
                                type="password"
                                required
                                autocomplete="current-password"
                                placeholder="Nhập mật khẩu"
                                class="w-full h-10 px-3 pr-16 rounded-lg border border-[#DFE1E6] bg-white text-[14px] text-[#172B4D] placeholder-[#8993A4] focus:outline-none focus:border-[#0C66E4] focus:ring-2 focus:ring-[#0C66E4]/15 transition-colors"
                            >
                            <button
                                type="button"
                                id="togglePasswordBtn"
                                class="absolute right-2.5 top-1/2 -translate-y-1/2 text-[12px] font-medium text-[#5E6C84] hover:text-[#172B4D] px-1.5 py-1"
                            >
                                Hiện
                            </button>
                        </div>
                    </div>

                    <button
                        type="submit"
                        id="loginSubmitBtn"
                        class="w-full h-10 mt-2 rounded-lg bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[14px] font-medium transition-colors cursor-pointer disabled:opacity-60"
                    >
                        Đăng nhập hệ thống
                    </button>
                </form>
            </div>

            <!-- VIEW 2: 2-STEP FORGOT PASSWORD (OTP) -->
            <div id="forgotPanel" class="hidden space-y-4">
                <div class="mb-2">
                    <h2 class="text-[18px] font-semibold text-[#172B4D] tracking-tight">Khôi phục mật khẩu bằng OTP</h2>
                    <p class="text-[13px] text-[#5E6C84] mt-1">Mã OTP 6 chữ số có hiệu lực 10 phút và sẽ được gửi trực tiếp về email của tài khoản.</p>
                </div>

                <!-- Step 1: Request OTP -->
                <form id="forgotStep1Form" class="space-y-4">
                    <div>
                        <label for="forgotUsername" class="block text-[12px] font-medium text-[#44546F] mb-1.5">
                            Tên đăng nhập hoặc Email tài khoản
                        </label>
                        <input
                            id="forgotUsername"
                            type="text"
                            required
                            placeholder="Nhập username hoặc email của bạn"
                            class="w-full h-10 px-3 rounded-lg border border-[#DFE1E6] bg-white text-[14px] text-[#172B4D] placeholder-[#8993A4] focus:outline-none focus:border-[#0C66E4] focus:ring-2 focus:ring-[#0C66E4]/15"
                        >
                    </div>
                    <button
                        type="submit"
                        id="sendOtpBtn"
                        class="w-full h-10 rounded-lg bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[14px] font-medium transition-colors"
                    >
                        Gửi mã OTP xác nhận
                    </button>
                </form>

                <!-- Step 2: Verify OTP & Set New Password -->
                <form id="forgotStep2Form" class="hidden space-y-3.5">
                    <div>
                        <label for="resetOtpCode" class="block text-[12px] font-medium text-[#44546F] mb-1">
                            Mã OTP (6 chữ số)
                        </label>
                        <input
                            id="resetOtpCode"
                            type="text"
                            inputmode="numeric"
                            maxlength="6"
                            required
                            placeholder="Nhập 6 chữ số OTP"
                            class="w-full h-10 px-3 rounded-lg border border-[#DFE1E6] bg-white text-[15px] font-mono tracking-widest text-[#172B4D] focus:outline-none focus:border-[#0C66E4]"
                        >
                    </div>

                    <div>
                        <label for="resetNewPassword" class="block text-[12px] font-medium text-[#44546F] mb-1">
                            Mật khẩu mới (tối thiểu 8 ký tự gồm chữ &amp; số)
                        </label>
                        <input
                            id="resetNewPassword"
                            type="password"
                            required
                            minlength="8"
                            placeholder="Nhập mật khẩu mới"
                            class="w-full h-10 px-3 rounded-lg border border-[#DFE1E6] bg-white text-[14px] text-[#172B4D] focus:outline-none focus:border-[#0C66E4]"
                        >
                    </div>

                    <div>
                        <label for="resetConfirmPassword" class="block text-[12px] font-medium text-[#44546F] mb-1">
                            Xác nhận mật khẩu mới
                        </label>
                        <input
                            id="resetConfirmPassword"
                            type="password"
                            required
                            minlength="8"
                            placeholder="Nhập lại mật khẩu mới"
                            class="w-full h-10 px-3 rounded-lg border border-[#DFE1E6] bg-white text-[14px] text-[#172B4D] focus:outline-none focus:border-[#0C66E4]"
                        >
                    </div>

                    <button
                        type="submit"
                        id="confirmResetBtn"
                        class="w-full h-10 rounded-lg bg-[#0C66E4] hover:bg-[#0055CC] text-white text-[14px] font-medium transition-colors"
                    >
                        Xác nhận đặt lại mật khẩu
                    </button>
                </form>

                <div class="pt-1 text-center">
                    <button type="button" id="backToLoginBtn" class="text-[12px] font-medium text-[#0C66E4] hover:underline">
                        ← Quay lại màn hình đăng nhập
                    </button>
                </div>
            </div>

            <div class="mt-6 pt-4 border-t border-[#EBECF0] flex items-center justify-between text-[12px] text-[#5E6C84]">
                <span>SAP Fiori Morning Horizon</span>
                <a href="<%= ctx %>/" class="text-[#0C66E4] hover:underline">Về trang chủ</a>
            </div>
        </div>
    </div>

    <script>
        (function () {
            var CTX = "<%= ctx %>";
            var alertBox = document.getElementById("authAlertBox");
            var loginPanel = document.getElementById("loginPanel");
            var forgotPanel = document.getElementById("forgotPanel");
            var step1Form = document.getElementById("forgotStep1Form");
            var step2Form = document.getElementById("forgotStep2Form");
            var recoveryUsername = "";

            function showAlert(msg, isSuccess) {
                alertBox.textContent = msg;
                alertBox.className = "mb-5 px-3.5 py-2.5 rounded-lg border text-[13px] " +
                    (isSuccess
                        ? "border-[#C5E2CE] bg-[#EBF5EE] text-[#107E3E]"
                        : "border-[#F5C2C7] bg-[#FDECEE] text-[#B00020]");
                alertBox.classList.remove("hidden");
            }

            function hideAlert() {
                alertBox.classList.add("hidden");
            }

            var toggleBtn = document.getElementById("togglePasswordBtn");
            var pwdInput = document.getElementById("password");
            if (toggleBtn && pwdInput) {
                toggleBtn.addEventListener("click", function () {
                    var isPwd = pwdInput.type === "password";
                    pwdInput.type = isPwd ? "text" : "password";
                    toggleBtn.textContent = isPwd ? "Ẩn" : "Hiện";
                });
            }

            document.getElementById("loginForm").addEventListener("submit", function (e) {
                e.preventDefault();
                hideAlert();
                var submitBtn = document.getElementById("loginSubmitBtn");
                submitBtn.disabled = true;
                submitBtn.textContent = "Đang xác thực...";

                fetch(CTX + "/api/auth/login", {
                    method: "POST",
                    credentials: "same-origin",
                    headers: { "Content-Type": "application/json", "Accept": "application/json" },
                    body: JSON.stringify({
                        username: document.getElementById("username").value.trim(),
                        password: document.getElementById("password").value
                    })
                }).then(function (res) {
                    return res.json().then(function (data) {
                        return { ok: res.ok, data: data };
                    });
                }).then(function (result) {
                    if (result.ok && result.data && result.data.success) {
                        window.location.href = result.data.redirectUrl || (CTX + "/admin/dashboard");
                        return;
                    }
                    showAlert((result.data && (result.data.message || result.data.error)) || "Đăng nhập thất bại.", false);
                }).catch(function () {
                    showAlert("Không thể kết nối máy chủ. Vui lòng thử lại.", false);
                }).finally(function () {
                    submitBtn.disabled = false;
                    submitBtn.textContent = "Đăng nhập hệ thống";
                });
            });

            document.getElementById("openForgotBtn").addEventListener("click", function () {
                hideAlert();
                loginPanel.classList.add("hidden");
                forgotPanel.classList.remove("hidden");
                step1Form.classList.remove("hidden");
                step2Form.classList.add("hidden");
                var currentUser = document.getElementById("username").value.trim();
                if (currentUser) {
                    document.getElementById("forgotUsername").value = currentUser;
                }
            });

            document.getElementById("backToLoginBtn").addEventListener("click", function () {
                hideAlert();
                forgotPanel.classList.add("hidden");
                loginPanel.classList.remove("hidden");
            });

            step1Form.addEventListener("submit", function (e) {
                e.preventDefault();
                hideAlert();
                recoveryUsername = document.getElementById("forgotUsername").value.trim();
                var btn = document.getElementById("sendOtpBtn");
                btn.disabled = true;
                btn.textContent = "Đang gửi OTP...";

                fetch(CTX + "/api/auth/forgot-password", {
                    method: "POST",
                    headers: { "Content-Type": "application/json", "Accept": "application/json" },
                    body: JSON.stringify({ username: recoveryUsername })
                }).then(function (res) {
                    return res.json().then(function (data) { return { ok: res.ok, data: data }; });
                }).then(function (result) {
                    if (result.ok && result.data && result.data.success) {
                        showAlert(result.data.message || "Nếu tài khoản tồn tại, mã OTP xác nhận đã được gửi.", true);
                        step1Form.classList.add("hidden");
                        step2Form.classList.remove("hidden");
                    } else {
                        showAlert((result.data && result.data.message) || "Không thể gửi yêu cầu OTP.", false);
                    }
                }).catch(function () {
                    showAlert("Lỗi kết nối máy chủ.", false);
                }).finally(function () {
                    btn.disabled = false;
                    btn.textContent = "Gửi mã OTP xác nhận";
                });
            });

            step2Form.addEventListener("submit", function (e) {
                e.preventDefault();
                hideAlert();
                var newPwd = document.getElementById("resetNewPassword").value;
                var confirmPwd = document.getElementById("resetConfirmPassword").value;
                if (newPwd !== confirmPwd) {
                    showAlert("Mật khẩu xác nhận không khớp.", false);
                    return;
                }
                var btn = document.getElementById("confirmResetBtn");
                btn.disabled = true;
                btn.textContent = "Đang đặt lại...";

                fetch(CTX + "/api/auth/reset-password", {
                    method: "POST",
                    headers: { "Content-Type": "application/json", "Accept": "application/json" },
                    body: JSON.stringify({
                        username: recoveryUsername,
                        otpCode: document.getElementById("resetOtpCode").value.trim(),
                        newPassword: newPwd
                    })
                }).then(function (res) {
                    return res.json().then(function (data) { return { ok: res.ok, data: data }; });
                }).then(function (result) {
                    if (result.ok && result.data && result.data.success) {
                        forgotPanel.classList.add("hidden");
                        loginPanel.classList.remove("hidden");
                        document.getElementById("username").value = recoveryUsername;
                        document.getElementById("password").value = "";
                        showAlert(result.data.message || "Đặt lại mật khẩu thành công. Vui lòng đăng nhập lại.", true);
                    } else {
                        showAlert((result.data && result.data.message) || "Mã OTP không hợp lệ hoặc đã hết hạn.", false);
                    }
                }).catch(function () {
                    showAlert("Lỗi kết nối máy chủ.", false);
                }).finally(function () {
                    btn.disabled = false;
                    btn.textContent = "Xác nhận đặt lại mật khẩu";
                });
            });
        })();
    </script>
</body>
</html>
