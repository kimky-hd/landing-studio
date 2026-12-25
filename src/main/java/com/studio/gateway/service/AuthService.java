package com.studio.gateway.service;

import com.studio.gateway.config.DBContext;
import jakarta.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Handles BCrypt authentication, RBAC user provisioning, password changes,
 * 2-step OTP password recovery, and active session invalidation.
 */
public class AuthService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthService.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final DateTimeFormatter TS_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int MAX_OTP_ATTEMPTS = 5;

    private static final AtomicLong SESSION_CLOCK = new AtomicLong(1L);
    private static final ConcurrentHashMap<Long, Long> USER_MIN_VALID_VERSION = new ConcurrentHashMap<>();

    public static final class AuthUser {
        private final long id;
        private final String username;
        private final String fullName;
        private final String role;
        private final boolean active;
        private final List<Integer> allowedPageIds;

        public AuthUser(long id, String username, String fullName, String role, boolean active, List<Integer> allowedPageIds) {
            this.id = id;
            this.username = username;
            this.fullName = fullName;
            this.role = role;
            this.active = active;
            this.allowedPageIds = allowedPageIds == null ? List.of() : List.copyOf(allowedPageIds);
        }

        public long getId() {
            return id;
        }

        public String getUsername() {
            return username;
        }

        public String getFullName() {
            return fullName;
        }

        public String getRole() {
            return role;
        }

        public boolean isActive() {
            return active;
        }

        public List<Integer> getAllowedPageIds() {
            return allowedPageIds;
        }
    }

    /**
     * Generates a monotonically increasing session version token for a newly created session.
     */
    public static long nextSessionTokenVersion() {
        return SESSION_CLOCK.incrementAndGet();
    }

    /**
     * Marks all previously issued sessions for a user as invalid (effective immediately on next request).
     */
    public static void invalidateUserSessions(long userId) {
        USER_MIN_VALID_VERSION.put(userId, SESSION_CLOCK.incrementAndGet());
    }

    /**
     * Verifies session authenticity, checks session revocation version, and refreshes live active state + page scopes.
     */
    public static boolean isUserSessionValid(HttpSession session) {
        if (session == null) {
            return false;
        }
        Object userIdObj = session.getAttribute("authUserId");
        if (!(userIdObj instanceof Number userIdNum)) {
            return false;
        }
        long userId = userIdNum.longValue();
        Object verObj = session.getAttribute("sessionTokenVersion");
        long tokenVersion = (verObj instanceof Number v) ? v.longValue() : 0L;
        Long minValid = USER_MIN_VALID_VERSION.get(userId);
        if (minValid != null && tokenVersion <= minValid) {
            return false;
        }

        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT username, full_name, role, is_active FROM users WHERE id = ? LIMIT 1")) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !rs.getBoolean("is_active")) {
                    return false;
                }
                String role = rs.getString("role");
                session.setAttribute("authUsername", rs.getString("username"));
                session.setAttribute("authFullName", rs.getString("full_name"));
                session.setAttribute("authRole", role);
                if ("CLIENT".equals(role)) {
                    session.setAttribute("allowedPageIds", fetchAllowedPageIds(conn, userId));
                } else {
                    session.setAttribute("allowedPageIds", List.<Integer>of());
                }
                return true;
            }
        } catch (SQLException ex) {
            LOGGER.error("Failed to verify session state for user {}", userId, ex);
            return false;
        }
    }

    /**
     * Enforces password policy: at least 8 chars containing at least 1 letter and 1 digit.
     */
    public static void validatePasswordStrength(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 8 ký tự.");
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (Character.isLetter(ch)) {
                hasLetter = true;
            } else if (Character.isDigit(ch)) {
                hasDigit = true;
            }
        }
        if (!hasLetter || !hasDigit) {
            throw new IllegalArgumentException("Mật khẩu mới phải chứa ít nhất 1 chữ cái và 1 chữ số.");
        }
    }

    public AuthUser authenticate(String username, String rawPassword) throws SQLException {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            return null;
        }
        String cleanUsername = username.trim();
        String sql = "SELECT id, username, full_name, password_hash, role, is_active FROM users WHERE username = ? LIMIT 1";

        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cleanUsername);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                boolean isActive = rs.getBoolean("is_active");
                String hash = rs.getString("password_hash");
                if (!isActive || hash == null || hash.isBlank() || !BCrypt.checkpw(rawPassword, hash)) {
                    return null;
                }

                long userId = rs.getLong("id");
                String dbUsername = rs.getString("username");
                String fullName = rs.getString("full_name");
                String role = rs.getString("role");

                try (PreparedStatement upd = conn.prepareStatement(
                        "UPDATE users SET last_login_at = CURRENT_TIMESTAMP WHERE id = ?")) {
                    upd.setLong(1, userId);
                    upd.executeUpdate();
                }

                List<Integer> allowedPageIds = "CLIENT".equals(role)
                        ? fetchAllowedPageIds(conn, userId)
                        : List.of();
                return new AuthUser(userId, dbUsername, fullName, role, true, allowedPageIds);
            }
        }
    }

    public void changePassword(long userId, String currentPassword, String newPassword, String confirmPassword)
            throws SQLException {
        if (currentPassword == null || currentPassword.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu hiện tại.");
        }
        validatePasswordStrength(newPassword);
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }
        if (newPassword.equals(currentPassword)) {
            throw new IllegalArgumentException("Mật khẩu mới phải khác mật khẩu hiện tại.");
        }

        try (Connection conn = DBContext.getConnection()) {
            String currentHash = null;
            String username = null;
            String fullName = null;
            String email = null;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT username, full_name, email, password_hash, is_active FROM users WHERE id = ? LIMIT 1")) {
                ps.setLong(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !rs.getBoolean("is_active")) {
                        throw new IllegalArgumentException("Tài khoản không tồn tại hoặc đang bị khóa.");
                    }
                    username = rs.getString("username");
                    fullName = rs.getString("full_name");
                    email = rs.getString("email");
                    currentHash = rs.getString("password_hash");
                }
            }

            if (currentHash == null || !BCrypt.checkpw(currentPassword, currentHash)) {
                throw new IllegalArgumentException("Mật khẩu hiện tại không chính xác.");
            }

            String newHash = BCrypt.hashpw(newPassword, BCrypt.gensalt(12));
            try (PreparedStatement upd = conn.prepareStatement("UPDATE users SET password_hash = ? WHERE id = ?")) {
                upd.setString(1, newHash);
                upd.setLong(2, userId);
                upd.executeUpdate();
            }

            String targetEmail = resolveUserEmail(email, username);
            if (targetEmail != null) {
                EmailService.EmailMessage msg = EmailService.buildPasswordChangedNoticeEmail(
                        targetEmail, fullName, username, "Đổi mật khẩu trong trang quản trị");
                NotificationOutboxService.enqueueEmail(
                        conn,
                        NotificationOutboxService.EVENT_AUTH_PASSWORD_CHANGED,
                        msg.toEmail(),
                        msg.subject(),
                        msg.htmlBody(),
                        5,
                        null,
                        null
                );
                NotificationOutboxService.getInstance().triggerNow();
            }
        }
    }

    /**
     * Generates a 6-digit OTP valid for 10 minutes, invalidating prior unused OTPs,
     * and dispatches it directly to the user's configured email via Resend.
     */
    public boolean requestPasswordResetOtp(String identifier) throws SQLException {
        if (identifier == null || identifier.isBlank()) {
            return false;
        }
        String cleanIdentifier = identifier.trim();

        try (Connection conn = DBContext.getConnection()) {
            Long userId = null;
            String actualUsername = null;
            String fullName = null;
            String dbEmail = null;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT id, username, full_name, email, is_active FROM users WHERE LOWER(username) = LOWER(?) OR LOWER(email) = LOWER(?) LIMIT 1")) {
                ps.setString(1, cleanIdentifier);
                ps.setString(2, cleanIdentifier);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getBoolean("is_active")) {
                        userId = rs.getLong("id");
                        actualUsername = rs.getString("username");
                        fullName = rs.getString("full_name");
                        dbEmail = rs.getString("email");
                    }
                }
            }

            if (userId == null) {
                return false;
            }

            String targetEmail = resolveUserEmail(dbEmail, actualUsername);
            if (targetEmail == null) {
                throw new IllegalArgumentException(
                        "Tài khoản này chưa được cấu hình email nhận mã OTP. Vui lòng liên hệ Quản trị viên để cập nhật email.");
            }

            String otpCode = String.format(Locale.US, "%06d", SECURE_RANDOM.nextInt(1_000_000));
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement invalidatePs = conn.prepareStatement(
                        "UPDATE password_reset_tokens SET is_used = TRUE WHERE user_id = ? AND is_used = FALSE")) {
                    invalidatePs.setLong(1, userId);
                    invalidatePs.executeUpdate();
                }

                try (PreparedStatement insertPs = conn.prepareStatement("""
                        INSERT INTO password_reset_tokens (user_id, otp_code, expires_at, is_used, attempt_count)
                        VALUES (?, ?, TIMESTAMPADD(MINUTE, 10, NOW()), FALSE, 0)
                        """)) {
                    insertPs.setLong(1, userId);
                    insertPs.setString(2, otpCode);
                    insertPs.executeUpdate();
                }

                EmailService.EmailMessage otpMsg = EmailService.buildPasswordResetOtpEmail(
                        targetEmail, fullName, actualUsername, otpCode);
                NotificationOutboxService.enqueueEmail(
                        conn,
                        NotificationOutboxService.EVENT_AUTH_OTP,
                        otpMsg.toEmail(),
                        otpMsg.subject(),
                        otpMsg.htmlBody(),
                        3,
                        10,
                        null
                );
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }

            NotificationOutboxService.getInstance().triggerNow();
            LOGGER.info("Enqueued password reset OTP for '{}' to email '{}'.", actualUsername, targetEmail);
            return true;
        }
    }

    public void resetPasswordWithOtp(String identifier, String otpCode, String newPassword) throws SQLException {
        if (identifier == null || identifier.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập tên đăng nhập hoặc email.");
        }
        if (otpCode == null || otpCode.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập mã OTP 6 chữ số.");
        }
        validatePasswordStrength(newPassword);

        String cleanIdentifier = identifier.trim();
        String cleanOtp = otpCode.trim();

        try (Connection conn = DBContext.getConnection()) {
            Long userId = null;
            String actualUsername = null;
            String fullName = null;
            String dbEmail = null;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT id, username, full_name, email, is_active FROM users WHERE LOWER(username) = LOWER(?) OR LOWER(email) = LOWER(?) LIMIT 1")) {
                ps.setString(1, cleanIdentifier);
                ps.setString(2, cleanIdentifier);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getBoolean("is_active")) {
                        userId = rs.getLong("id");
                        actualUsername = rs.getString("username");
                        fullName = rs.getString("full_name");
                        dbEmail = rs.getString("email");
                    }
                }
            }
            if (userId == null) {
                throw new IllegalArgumentException("Không thể đặt lại mật khẩu cho tài khoản này.");
            }

            Long tokenId = null;
            String dbOtp = null;
            int attemptCount = 0;
            boolean expired = true;

            String tokenSql = """
                    SELECT id, otp_code, attempt_count, (expires_at <= NOW()) AS is_expired
                    FROM password_reset_tokens
                    WHERE user_id = ? AND is_used = FALSE
                    ORDER BY id DESC
                    LIMIT 1
                    """;
            try (PreparedStatement ps = conn.prepareStatement(tokenSql)) {
                ps.setLong(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        tokenId = rs.getLong("id");
                        dbOtp = rs.getString("otp_code");
                        attemptCount = rs.getInt("attempt_count");
                        expired = rs.getBoolean("is_expired");
                    }
                }
            }

            if (tokenId == null) {
                throw new IllegalArgumentException("Mã OTP không tồn tại hoặc đã được sử dụng. Vui lòng yêu cầu mã mới.");
            }

            if (attemptCount >= MAX_OTP_ATTEMPTS) {
                markTokenUsed(conn, tokenId);
                throw new IllegalArgumentException("Mã OTP đã bị khóa do nhập sai quá 5 lần. Vui lòng yêu cầu mã mới.");
            }

            if (expired) {
                markTokenUsed(conn, tokenId);
                throw new IllegalArgumentException("Mã OTP đã hết hạn (sau 10 phút). Vui lòng yêu cầu mã mới.");
            }

            if (!cleanOtp.equals(dbOtp)) {
                int nextAttempts = attemptCount + 1;
                try (PreparedStatement upd = conn.prepareStatement(
                        "UPDATE password_reset_tokens SET attempt_count = ?, is_used = ? WHERE id = ?")) {
                    upd.setInt(1, nextAttempts);
                    upd.setBoolean(2, nextAttempts >= MAX_OTP_ATTEMPTS);
                    upd.setLong(3, tokenId);
                    upd.executeUpdate();
                }
                if (nextAttempts >= MAX_OTP_ATTEMPTS) {
                    throw new IllegalArgumentException("Mã OTP không chính xác. Đã vượt quá 5 lần thử, mã OTP hiện tại đã bị khóa.");
                }
                throw new IllegalArgumentException("Mã OTP không chính xác. Bạn còn " + (MAX_OTP_ATTEMPTS - nextAttempts) + " lần thử.");
            }

            String newHash = BCrypt.hashpw(newPassword, BCrypt.gensalt(12));
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement updUser = conn.prepareStatement(
                        "UPDATE users SET password_hash = ? WHERE id = ?")) {
                    updUser.setString(1, newHash);
                    updUser.setLong(2, userId);
                    updUser.executeUpdate();
                }

                try (PreparedStatement updTok = conn.prepareStatement(
                        "UPDATE password_reset_tokens SET is_used = TRUE WHERE user_id = ? AND is_used = FALSE")) {
                    updTok.setLong(1, userId);
                    updTok.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }

            invalidateUserSessions(userId);
            String targetEmail = resolveUserEmail(dbEmail, actualUsername);
            if (targetEmail != null) {
                EmailService.EmailMessage msg = EmailService.buildPasswordChangedNoticeEmail(
                        targetEmail, fullName, actualUsername, "Đặt lại mật khẩu bằng mã OTP");
                NotificationOutboxService.enqueueEmail(
                        conn,
                        NotificationOutboxService.EVENT_AUTH_PASSWORD_CHANGED,
                        msg.toEmail(),
                        msg.subject(),
                        msg.htmlBody(),
                        5,
                        null,
                        null
                );
                NotificationOutboxService.getInstance().triggerNow();
            }
        }
    }

    /**
     * Assigns or creates a CLIENT user inside an ongoing page-creation SQL transaction.
     */
    public Map<String, Object> assignOrCreateClientUser(
            Connection conn,
            int landingPageId,
            String clientFullName,
            String clientUsername,
            String clientPassword
    ) throws SQLException {
        return assignOrCreateClientUser(conn, landingPageId, clientFullName, clientUsername, null, clientPassword);
    }

    /**
     * Assigns or creates a CLIENT user with an optional dedicated email address for OTP delivery.
     */
    public Map<String, Object> assignOrCreateClientUser(
            Connection conn,
            int landingPageId,
            String clientFullName,
            String clientUsername,
            String clientEmail,
            String clientPassword
    ) throws SQLException {
        if (clientUsername == null || clientUsername.isBlank()) {
            return null;
        }
        String cleanUsername = clientUsername.trim();
        String effectiveEmail = null;
        if (clientEmail != null && !clientEmail.isBlank()) {
            String trimmedEmail = clientEmail.trim();
            if (!EmailService.isValidEmail(trimmedEmail)) {
                throw new IllegalArgumentException("Email tài khoản không hợp lệ.");
            }
            effectiveEmail = trimmedEmail;
        } else if (EmailService.isValidEmail(cleanUsername)) {
            effectiveEmail = cleanUsername;
        }

        Long existingUserId = null;
        String existingFullName = null;
        String existingRole = null;

        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id, full_name, role FROM users WHERE username = ? LIMIT 1")) {
            ps.setString(1, cleanUsername);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    existingUserId = rs.getLong("id");
                    existingFullName = rs.getString("full_name");
                    existingRole = rs.getString("role");
                }
            }
        }

        boolean reusedExisting = false;
        long targetUserId;
        String effectiveFullName;

        if (existingUserId != null) {
            if ("ADMIN".equalsIgnoreCase(existingRole)) {
                throw new IllegalArgumentException("Tên đăng nhập '" + cleanUsername + "' thuộc tài khoản Quản trị viên, không thể gán làm tài khoản khách hàng.");
            }
            targetUserId = existingUserId;
            effectiveFullName = existingFullName;
            reusedExisting = true;
            if (effectiveEmail != null) {
                try (PreparedStatement updEmail = conn.prepareStatement(
                        "UPDATE users SET email = ? WHERE id = ? AND (email IS NULL OR TRIM(email) = '')")) {
                    updEmail.setString(1, effectiveEmail);
                    updEmail.setLong(2, targetUserId);
                    updEmail.executeUpdate();
                }
            }
        } else {
            effectiveFullName = (clientFullName != null && !clientFullName.isBlank())
                    ? clientFullName.trim()
                    : cleanUsername;
            validatePasswordStrength(clientPassword);
            String passwordHash = BCrypt.hashpw(clientPassword, BCrypt.gensalt(12));
            String insertUserSql = """
                    INSERT INTO users (username, full_name, email, password_hash, role, is_active)
                    VALUES (?, ?, ?, ?, 'CLIENT', TRUE)
                    """;
            try (PreparedStatement ins = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                ins.setString(1, cleanUsername);
                ins.setString(2, effectiveFullName);
                if (effectiveEmail != null) {
                    ins.setString(3, effectiveEmail);
                } else {
                    ins.setNull(3, Types.VARCHAR);
                }
                ins.setString(4, passwordHash);
                ins.executeUpdate();
                try (ResultSet keys = ins.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Không lấy được user id sau khi tạo tài khoản khách hàng.");
                    }
                    targetUserId = keys.getLong(1);
                }
            }
        }

        try (PreparedStatement linkPs = conn.prepareStatement(
                "INSERT IGNORE INTO user_landing_pages (user_id, landing_page_id) VALUES (?, ?)")) {
            linkPs.setLong(1, targetUserId);
            linkPs.setInt(2, landingPageId);
            linkPs.executeUpdate();
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("userId", targetUserId);
        summary.put("username", cleanUsername);
        summary.put("fullName", effectiveFullName);
        summary.put("email", effectiveEmail);
        summary.put("role", "CLIENT");
        summary.put("reusedExisting", reusedExisting);
        return summary;
    }

    public List<Map<String, Object>> listUsers(String keyword, String roleFilter, String activeFilter)
            throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT id, username, full_name, email, role, is_active, last_login_at, created_at
                FROM users
                WHERE 1=1
                """);
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
            sql.append(" AND (LOWER(username) LIKE ? OR LOWER(full_name) LIKE ? OR LOWER(COALESCE(email, '')) LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (roleFilter != null && !roleFilter.isBlank() && !"ALL".equalsIgnoreCase(roleFilter.trim())) {
            String normalizedRole = roleFilter.trim().toUpperCase(Locale.ROOT);
            if ("ADMIN".equals(normalizedRole) || "CLIENT".equals(normalizedRole)) {
                sql.append(" AND role = ?");
                params.add(normalizedRole);
            }
        }
        if (activeFilter != null && !activeFilter.isBlank() && !"ALL".equalsIgnoreCase(activeFilter.trim())) {
            if ("ACTIVE".equalsIgnoreCase(activeFilter.trim()) || "TRUE".equalsIgnoreCase(activeFilter.trim())) {
                sql.append(" AND is_active = TRUE");
            } else if ("LOCKED".equalsIgnoreCase(activeFilter.trim()) || "FALSE".equalsIgnoreCase(activeFilter.trim())) {
                sql.append(" AND is_active = FALSE");
            }
        }

        sql.append(" ORDER BY role ASC, id DESC");

        List<Map<String, Object>> users = new ArrayList<>();
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            Map<Long, List<Map<String, Object>>> pagesByUser = loadUserPagesMap(conn);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long uid = rs.getLong("id");
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("userId", uid);
                    row.put("username", rs.getString("username"));
                    row.put("fullName", rs.getString("full_name"));
                    row.put("email", rs.getString("email"));
                    row.put("role", rs.getString("role"));
                    row.put("isActive", rs.getBoolean("is_active"));
                    Timestamp lastLogin = rs.getTimestamp("last_login_at");
                    row.put("lastLoginAt", lastLogin != null ? TS_FORMATTER.format(lastLogin.toLocalDateTime()) : null);
                    Timestamp created = rs.getTimestamp("created_at");
                    row.put("createdAt", created != null ? TS_FORMATTER.format(created.toLocalDateTime()) : null);
                    row.put("assignedPages", pagesByUser.getOrDefault(uid, List.of()));
                    users.add(row);
                }
            }
        }
        return users;
    }

    public Map<String, Object> adminResetPassword(long targetUserId, String newPassword) throws SQLException {
        validatePasswordStrength(newPassword);
        String newHash = BCrypt.hashpw(newPassword, BCrypt.gensalt(12));

        try (Connection conn = DBContext.getConnection()) {
            String username;
            try (PreparedStatement checkPs = conn.prepareStatement(
                    "SELECT username FROM users WHERE id = ? LIMIT 1")) {
                checkPs.setLong(1, targetUserId);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    username = rs.getString("username");
                }
            }

            try (PreparedStatement upd = conn.prepareStatement("UPDATE users SET password_hash = ? WHERE id = ?")) {
                upd.setString(1, newHash);
                upd.setLong(2, targetUserId);
                upd.executeUpdate();
            }

            invalidateUserSessions(targetUserId);
            Map<String, Object> res = new LinkedHashMap<>();
            res.put("userId", targetUserId);
            res.put("username", username);
            return res;
        }
    }

    public Map<String, Object> toggleUserStatus(long targetUserId, long actingAdminId) throws SQLException {
        if (targetUserId == actingAdminId) {
            throw new IllegalArgumentException("Không thể tự khóa tài khoản Quản trị viên đang đăng nhập.");
        }
        try (Connection conn = DBContext.getConnection()) {
            String username;
            boolean currentActive;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT username, is_active FROM users WHERE id = ? LIMIT 1")) {
                ps.setLong(1, targetUserId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    username = rs.getString("username");
                    currentActive = rs.getBoolean("is_active");
                }
            }
            boolean nextActive = !currentActive;
            try (PreparedStatement upd = conn.prepareStatement("UPDATE users SET is_active = ? WHERE id = ?")) {
                upd.setBoolean(1, nextActive);
                upd.setLong(2, targetUserId);
                upd.executeUpdate();
            }
            if (!nextActive) {
                invalidateUserSessions(targetUserId);
            }
            Map<String, Object> res = new LinkedHashMap<>();
            res.put("userId", targetUserId);
            res.put("username", username);
            res.put("isActive", nextActive);
            return res;
        }
    }

    public static List<Integer> fetchAllowedPageIds(Connection conn, long userId) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT landing_page_id FROM user_landing_pages WHERE user_id = ? ORDER BY landing_page_id ASC")) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
        }
        return Collections.unmodifiableList(ids);
    }

    private static Map<Long, List<Map<String, Object>>> loadUserPagesMap(Connection conn) throws SQLException {
        Map<Long, List<Map<String, Object>>> result = new LinkedHashMap<>();
        String sql = """
                SELECT ulp.user_id, c.client_id, c.client_name, c.domain_url
                FROM user_landing_pages ulp
                INNER JOIN clients c ON c.client_id = ulp.landing_page_id
                ORDER BY c.client_id ASC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                long uid = rs.getLong("user_id");
                Map<String, Object> page = new LinkedHashMap<>();
                page.put("clientId", rs.getInt("client_id"));
                page.put("clientName", rs.getString("client_name"));
                page.put("domainUrl", rs.getString("domain_url"));
                result.computeIfAbsent(uid, k -> new ArrayList<>()).add(page);
            }
        }
        return result;
    }

    private static void markTokenUsed(Connection conn, long tokenId) throws SQLException {
        try (PreparedStatement upd = conn.prepareStatement(
                "UPDATE password_reset_tokens SET is_used = TRUE WHERE id = ?")) {
            upd.setLong(1, tokenId);
            upd.executeUpdate();
        }
    }

    public Map<String, Object> updateUserEmail(long targetUserId, String rawEmail) throws SQLException {
        String cleanEmail = (rawEmail == null || rawEmail.isBlank()) ? null : rawEmail.trim();
        if (cleanEmail != null && !EmailService.isValidEmail(cleanEmail)) {
            throw new IllegalArgumentException("Địa chỉ email không hợp lệ.");
        }

        try (Connection conn = DBContext.getConnection()) {
            String username;
            try (PreparedStatement checkPs = conn.prepareStatement(
                    "SELECT username FROM users WHERE id = ? LIMIT 1")) {
                checkPs.setLong(1, targetUserId);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    username = rs.getString("username");
                }
            }

            try (PreparedStatement upd = conn.prepareStatement("UPDATE users SET email = ? WHERE id = ?")) {
                if (cleanEmail != null) {
                    upd.setString(1, cleanEmail);
                } else {
                    upd.setNull(1, Types.VARCHAR);
                }
                upd.setLong(2, targetUserId);
                upd.executeUpdate();
            }

            Map<String, Object> res = new LinkedHashMap<>();
            res.put("userId", targetUserId);
            res.put("username", username);
            res.put("email", cleanEmail);
            return res;
        }
    }

    private static String resolveUserEmail(String dbEmail, String username) {
        if (EmailService.isValidEmail(dbEmail)) {
            return dbEmail.trim();
        }
        if (EmailService.isValidEmail(username)) {
            return username.trim();
        }
        return null;
    }
}
