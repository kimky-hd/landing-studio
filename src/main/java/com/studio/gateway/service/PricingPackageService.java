package com.studio.gateway.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.studio.gateway.config.AdminSchemaInitializer;
import com.studio.gateway.config.DBContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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

/**
 * Manages CRUD operations for Landing Page design packages (DESIGN)
 * and care/maintenance plans (CARE) stored in MySQL service_packages.
 */
public class PricingPackageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PricingPackageService.class);
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final long ACTIVE_CACHE_TTL_MS = 5L * 60L * 1000L;
    private static final Object CACHE_LOCK = new Object();
    private static volatile CachedGroupedPackages activePackagesCache;

    private static final class CachedGroupedPackages {
        final Map<String, List<Map<String, Object>>> data;
        final long expiresAtMs;

        CachedGroupedPackages(Map<String, List<Map<String, Object>>> data, long expiresAtMs) {
            this.data = data;
            this.expiresAtMs = expiresAtMs;
        }
    }

    public static void invalidateActivePackagesCache() {
        activePackagesCache = null;
    }

    public List<Map<String, Object>> listPackages(String typeFilter, String statusFilter, String keyword)
            throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT id, package_type, name_vi, name_en, badge_vi, badge_en,
                       delivery_time_vi, delivery_time_en, description_vi, description_en,
                       price_vnd, yearly_price_vnd, features_vi, features_en,
                       is_featured, is_active, sort_order, updated_at
                FROM service_packages
                WHERE 1=1
                """);
        List<Object> params = new ArrayList<>();

        if (typeFilter != null && !typeFilter.isBlank() && !"ALL".equalsIgnoreCase(typeFilter.trim())) {
            String normalizedType = typeFilter.trim().toUpperCase(Locale.ROOT);
            if ("DESIGN".equals(normalizedType) || "CARE".equals(normalizedType)) {
                sql.append(" AND package_type = ?");
                params.add(normalizedType);
            }
        }

        if (statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter.trim())) {
            String st = statusFilter.trim().toUpperCase(Locale.ROOT);
            if ("ACTIVE".equals(st) || "TRUE".equals(st)) {
                sql.append(" AND is_active = TRUE");
            } else if ("HIDDEN".equals(st) || "FALSE".equals(st)) {
                sql.append(" AND is_active = FALSE");
            }
        }

        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
            sql.append("""
                     AND (
                        LOWER(COALESCE(name_vi, '')) LIKE ?
                        OR LOWER(COALESCE(name_en, '')) LIKE ?
                        OR LOWER(COALESCE(description_vi, '')) LIKE ?
                        OR LOWER(COALESCE(features_vi, '')) LIKE ?
                     )
                    """);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }

        sql.append(" ORDER BY package_type ASC, sort_order ASC, id ASC");

        List<Map<String, Object>> items = new ArrayList<>();
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
        }
        return items;
    }

    public Map<String, List<Map<String, Object>>> listActivePackagesGrouped() throws SQLException {
        long now = System.currentTimeMillis();
        CachedGroupedPackages cached = activePackagesCache;
        if (cached != null && now < cached.expiresAtMs) {
            return cached.data;
        }

        synchronized (CACHE_LOCK) {
            now = System.currentTimeMillis();
            cached = activePackagesCache;
            if (cached != null && now < cached.expiresAtMs) {
                return cached.data;
            }

            List<Map<String, Object>> allActive = listPackages("ALL", "ACTIVE", null);
            List<Map<String, Object>> design = new ArrayList<>();
            List<Map<String, Object>> care = new ArrayList<>();

            for (Map<String, Object> item : allActive) {
                if ("CARE".equals(item.get("packageType"))) {
                    care.add(item);
                } else {
                    design.add(item);
                }
            }

            Map<String, List<Map<String, Object>>> grouped = new LinkedHashMap<>();
            grouped.put("design", Collections.unmodifiableList(design));
            grouped.put("care", Collections.unmodifiableList(care));
            Map<String, List<Map<String, Object>>> immutableGrouped = Collections.unmodifiableMap(grouped);
            activePackagesCache = new CachedGroupedPackages(immutableGrouped, now + ACTIVE_CACHE_TTL_MS);
            return immutableGrouped;
        }
    }

    /**
     * Safe variant for homepage JSP rendering: ensures schema/seed initialized and gracefully falls back if DB errors occur.
     */
    public Map<String, List<Map<String, Object>>> listActivePackagesGroupedSafe() {
        CachedGroupedPackages cached = activePackagesCache;
        if (cached != null && System.currentTimeMillis() < cached.expiresAtMs) {
            return cached.data;
        }
        try {
            AdminSchemaInitializer.initializeSchema();
            return listActivePackagesGrouped();
        } catch (SQLException ex) {
            LOGGER.warn("Could not load service_packages for homepage rendering", ex);
            Map<String, List<Map<String, Object>>> fallback = new LinkedHashMap<>();
            fallback.put("design", List.of());
            fallback.put("care", List.of());
            return fallback;
        }
    }

    public Map<String, Object> getPackageById(long id) throws SQLException {
        String sql = """
                SELECT id, package_type, name_vi, name_en, badge_vi, badge_en,
                       delivery_time_vi, delivery_time_en, description_vi, description_en,
                       price_vnd, yearly_price_vnd, features_vi, features_en,
                       is_featured, is_active, sort_order, updated_at
                FROM service_packages
                WHERE id = ?
                LIMIT 1
                """;
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public Map<String, Object> createPackage(JsonObject payload) throws SQLException {
        PackageInput input = parseAndValidateInput(payload, null);

        String insertSql = """
                INSERT INTO service_packages (
                    package_type, name_vi, name_en, badge_vi, badge_en,
                    delivery_time_vi, delivery_time_en, description_vi, description_en,
                    price_vnd, yearly_price_vnd, features_vi, features_en,
                    is_featured, is_active, sort_order
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            bindInput(ps, input);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    invalidateActivePackagesCache();
                    return getPackageById(id);
                }
            }
        }
        throw new SQLException("Không lấy được ID sau khi tạo gói dịch vụ.");
    }

    public Map<String, Object> updatePackage(long id, JsonObject payload) throws SQLException {
        Map<String, Object> existing = getPackageById(id);
        if (existing == null) {
            return null;
        }
        PackageInput input = parseAndValidateInput(payload, existing);

        String updateSql = """
                UPDATE service_packages SET
                    package_type = ?,
                    name_vi = ?,
                    name_en = ?,
                    badge_vi = ?,
                    badge_en = ?,
                    delivery_time_vi = ?,
                    delivery_time_en = ?,
                    description_vi = ?,
                    description_en = ?,
                    price_vnd = ?,
                    yearly_price_vnd = ?,
                    features_vi = ?,
                    features_en = ?,
                    is_featured = ?,
                    is_active = ?,
                    sort_order = ?
                WHERE id = ?
                """;

        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(updateSql)) {
            bindInput(ps, input);
            ps.setLong(17, id);
            ps.executeUpdate();
        }
        invalidateActivePackagesCache();
        return getPackageById(id);
    }

    public Map<String, Object> togglePackageStatus(long id) throws SQLException {
        Map<String, Object> existing = getPackageById(id);
        if (existing == null) {
            return null;
        }
        boolean nextActive = !Boolean.TRUE.equals(existing.get("isActive"));
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE service_packages SET is_active = ? WHERE id = ?")) {
            ps.setBoolean(1, nextActive);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
        invalidateActivePackagesCache();
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("id", id);
        res.put("nameVi", existing.get("nameVi"));
        res.put("isActive", nextActive);
        return res;
    }

    public boolean deletePackage(long id) throws SQLException {
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM service_packages WHERE id = ?")) {
            ps.setLong(1, id);
            boolean deleted = ps.executeUpdate() > 0;
            if (deleted) {
                invalidateActivePackagesCache();
            }
            return deleted;
        }
    }

    public static String formatVnd(long amount, boolean vi) {
        String digits = String.format(Locale.US, "%,d", amount);
        return (vi ? digits.replace(',', '.') : digits) + "đ";
    }

    public static String escapeHtml(Object val) {
        if (val == null) {
            return "";
        }
        return val.toString()
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static final class PackageInput {
        String packageType;
        String nameVi;
        String nameEn;
        String badgeVi;
        String badgeEn;
        String deliveryTimeVi;
        String deliveryTimeEn;
        String descriptionVi;
        String descriptionEn;
        long priceVnd;
        Long yearlyPriceVnd;
        String featuresVi;
        String featuresEn;
        boolean isFeatured;
        boolean isActive;
        int sortOrder;
    }

    private static PackageInput parseAndValidateInput(JsonObject payload, Map<String, Object> existing) {
        if (payload == null) {
            throw new IllegalArgumentException("Dữ liệu gói dịch vụ không được trống.");
        }

        PackageInput input = new PackageInput();

        String rawType = payload.has("packageType")
                ? getString(payload, "packageType")
                : (existing != null ? asString(existing.get("packageType")) : null);
        if (rawType == null || (!"DESIGN".equalsIgnoreCase(rawType) && !"CARE".equalsIgnoreCase(rawType))) {
            throw new IllegalArgumentException("Phân loại gói phải là DESIGN (Thiết kế) hoặc CARE (Bảo trì).");
        }
        input.packageType = rawType.trim().toUpperCase(Locale.ROOT);

        input.nameVi = payload.has("nameVi")
                ? getString(payload, "nameVi")
                : (existing != null ? asString(existing.get("nameVi")) : null);
        if (input.nameVi == null || input.nameVi.isBlank()) {
            throw new IllegalArgumentException("Tên gói dịch vụ (Tiếng Việt) không được để trống.");
        }

        input.nameEn = payload.has("nameEn")
                ? getString(payload, "nameEn")
                : (existing != null ? asString(existing.get("nameEn")) : null);
        if (input.nameEn == null || input.nameEn.isBlank()) {
            input.nameEn = input.nameVi;
        }

        input.badgeVi = payload.has("badgeVi")
                ? getString(payload, "badgeVi")
                : (existing != null ? asString(existing.get("badgeVi")) : null);
        input.badgeEn = payload.has("badgeEn")
                ? getString(payload, "badgeEn")
                : (existing != null ? asString(existing.get("badgeEn")) : null);

        input.deliveryTimeVi = payload.has("deliveryTimeVi")
                ? getString(payload, "deliveryTimeVi")
                : (existing != null ? asString(existing.get("deliveryTimeVi")) : null);
        input.deliveryTimeEn = payload.has("deliveryTimeEn")
                ? getString(payload, "deliveryTimeEn")
                : (existing != null ? asString(existing.get("deliveryTimeEn")) : null);

        input.descriptionVi = payload.has("descriptionVi")
                ? getString(payload, "descriptionVi")
                : (existing != null ? asString(existing.get("descriptionVi")) : null);
        input.descriptionEn = payload.has("descriptionEn")
                ? getString(payload, "descriptionEn")
                : (existing != null ? asString(existing.get("descriptionEn")) : null);

        Long parsedPrice = payload.has("priceVnd")
                ? getLong(payload, "priceVnd")
                : (existing != null && existing.get("priceVnd") instanceof Number n ? n.longValue() : null);
        if (parsedPrice == null || parsedPrice < 0) {
            throw new IllegalArgumentException("Giá gói (VNĐ) phải là số >= 0.");
        }
        input.priceVnd = parsedPrice;

        if ("CARE".equals(input.packageType)) {
            Long yearly = payload.has("yearlyPriceVnd")
                    ? getLong(payload, "yearlyPriceVnd")
                    : (existing != null && existing.get("yearlyPriceVnd") instanceof Number n ? n.longValue() : null);
            if (yearly == null && payload.has("yearlyPriceVnd")) {
                yearly = null;
            }
            if (yearly == null) {
                yearly = Math.round(input.priceVnd * 0.8 / 1000.0) * 1000L;
            }
            if (yearly < 0) {
                throw new IllegalArgumentException("Giá thanh toán theo năm không hợp lệ.");
            }
            input.yearlyPriceVnd = yearly;
        } else {
            input.yearlyPriceVnd = null;
        }

        String rawFeatVi = extractFeaturesText(payload, "featuresVi", "featuresViText",
                existing != null ? asString(existing.get("featuresViText")) : null);
        if (rawFeatVi == null || rawFeatVi.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập ít nhất 1 quyền lợi nổi bật cho gói.");
        }
        input.featuresVi = rawFeatVi;

        String rawFeatEn = extractFeaturesText(payload, "featuresEn", "featuresEnText",
                existing != null ? asString(existing.get("featuresEnText")) : null);
        input.featuresEn = (rawFeatEn == null || rawFeatEn.isBlank()) ? rawFeatVi : rawFeatEn;

        input.isFeatured = payload.has("isFeatured")
                ? getBoolean(payload, "isFeatured")
                : (existing != null && Boolean.TRUE.equals(existing.get("isFeatured")));

        input.isActive = payload.has("isActive")
                ? getBoolean(payload, "isActive")
                : (existing == null || Boolean.TRUE.equals(existing.get("isActive")));

        Integer orderVal = payload.has("sortOrder")
                ? getInt(payload, "sortOrder")
                : (existing != null && existing.get("sortOrder") instanceof Number n ? n.intValue() : 0);
        input.sortOrder = orderVal != null ? orderVal : 0;

        return input;
    }

    private static void bindInput(PreparedStatement ps, PackageInput input) throws SQLException {
        ps.setString(1, input.packageType);
        ps.setString(2, input.nameVi);
        setNullableString(ps, 3, input.nameEn);
        setNullableString(ps, 4, input.badgeVi);
        setNullableString(ps, 5, input.badgeEn);
        setNullableString(ps, 6, input.deliveryTimeVi);
        setNullableString(ps, 7, input.deliveryTimeEn);
        setNullableString(ps, 8, input.descriptionVi);
        setNullableString(ps, 9, input.descriptionEn);
        ps.setLong(10, input.priceVnd);
        if (input.yearlyPriceVnd != null) {
            ps.setLong(11, input.yearlyPriceVnd);
        } else {
            ps.setNull(11, Types.BIGINT);
        }
        ps.setString(12, input.featuresVi);
        setNullableString(ps, 13, input.featuresEn);
        ps.setBoolean(14, input.isFeatured);
        ps.setBoolean(15, input.isActive);
        ps.setInt(16, input.sortOrder);
    }

    private static Map<String, Object> mapRow(ResultSet rs) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", rs.getLong("id"));
        row.put("packageType", rs.getString("package_type"));
        row.put("nameVi", rs.getString("name_vi"));
        row.put("nameEn", rs.getString("name_en"));
        row.put("badgeVi", rs.getString("badge_vi"));
        row.put("badgeEn", rs.getString("badge_en"));
        row.put("deliveryTimeVi", rs.getString("delivery_time_vi"));
        row.put("deliveryTimeEn", rs.getString("delivery_time_en"));
        row.put("descriptionVi", rs.getString("description_vi"));
        row.put("descriptionEn", rs.getString("description_en"));
        row.put("priceVnd", rs.getLong("price_vnd"));
        long yearly = rs.getLong("yearly_price_vnd");
        row.put("yearlyPriceVnd", rs.wasNull() ? null : yearly);

        String fViText = rs.getString("features_vi");
        String fEnText = rs.getString("features_en");
        row.put("featuresVi", splitFeatureLines(fViText));
        row.put("featuresEn", splitFeatureLines(fEnText != null && !fEnText.isBlank() ? fEnText : fViText));
        row.put("featuresViText", fViText != null ? fViText : "");
        row.put("featuresEnText", fEnText != null ? fEnText : "");
        row.put("isFeatured", rs.getBoolean("is_featured"));
        row.put("isActive", rs.getBoolean("is_active"));
        row.put("sortOrder", rs.getInt("sort_order"));
        Timestamp updated = rs.getTimestamp("updated_at");
        row.put("updatedAt", updated != null ? TS_FMT.format(updated.toLocalDateTime()) : null);
        return row;
    }

    private static List<String> splitFeatureLines(String raw) {
        List<String> lines = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return lines;
        }
        for (String line : raw.split("\\r?\\n")) {
            String trimmed = normalizeBulletLine(line);
            if (!trimmed.isEmpty()) {
                lines.add(trimmed);
            }
        }
        return lines;
    }

    private static String extractFeaturesText(
            JsonObject payload,
            String primaryKey,
            String textAliasKey,
            String fallback
    ) {
        JsonElement el = payload.has(primaryKey) ? payload.get(primaryKey)
                : (payload.has(textAliasKey) ? payload.get(textAliasKey) : null);
        if (el == null) {
            return fallback;
        }
        if (el.isJsonNull()) {
            return null;
        }
        List<String> normalized = new ArrayList<>();
        if (el.isJsonArray()) {
            JsonArray arr = el.getAsJsonArray();
            for (JsonElement item : arr) {
                if (item != null && item.isJsonPrimitive()) {
                    String line = normalizeBulletLine(item.getAsString());
                    if (!line.isEmpty()) {
                        normalized.add(line);
                    }
                }
            }
        } else if (el.isJsonPrimitive()) {
            for (String rawLine : el.getAsString().split("\\r?\\n")) {
                String line = normalizeBulletLine(rawLine);
                if (!line.isEmpty()) {
                    normalized.add(line);
                }
            }
        }
        return String.join("\n", normalized);
    }

    private static String normalizeBulletLine(String line) {
        if (line == null) {
            return "";
        }
        String trimmed = line.trim();
        if (trimmed.startsWith("- ")) {
            trimmed = trimmed.substring(2).trim();
        } else if (trimmed.startsWith("• ")) {
            trimmed = trimmed.substring(2).trim();
        }
        return trimmed;
    }

    private static void bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    private static void setNullableString(PreparedStatement ps, int idx, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            ps.setNull(idx, Types.VARCHAR);
        } else {
            ps.setString(idx, value.trim());
        }
    }

    private static String getString(JsonObject obj, String key) {
        if (!obj.has(key)) return null;
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) return null;
        String v = el.getAsString().trim();
        return v.isEmpty() ? null : v;
    }

    private static Long getLong(JsonObject obj, String key) {
        if (!obj.has(key)) return null;
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull()) return null;
        try {
            String raw = el.getAsString().replaceAll("[^0-9-]", "");
            return raw.isEmpty() ? null : Long.parseLong(raw);
        } catch (RuntimeException ex) {
            return null;
        }
    }

    private static Integer getInt(JsonObject obj, String key) {
        if (!obj.has(key)) return null;
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull()) return null;
        try {
            return el.getAsInt();
        } catch (RuntimeException ex) {
            return null;
        }
    }

    private static boolean getBoolean(JsonObject obj, String key) {
        if (!obj.has(key)) return false;
        JsonElement el = obj.get(key);
        return el != null && !el.isJsonNull() && el.isJsonPrimitive() && el.getAsBoolean();
    }

    private static String asString(Object val) {
        return val == null ? null : val.toString();
    }
}
