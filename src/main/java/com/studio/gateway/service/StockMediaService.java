package com.studio.gateway.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.studio.gateway.config.DBContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.Normalizer;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Provides royalty-free stock photography search across curated presets, Openverse (CC0 / Public Domain),
 * and optional Pexels / Unsplash / Pixabay APIs, plus MySQL bookmark persistence for landing page assets.
 */
public class StockMediaService {

    private static final Logger LOGGER = LoggerFactory.getLogger(StockMediaService.class);
    private static final Gson GSON = new Gson();
    private static final String PRESETS_RESOURCE = "stock-media-presets.json";
    private static final String MEDIA_PROPS_RESOURCE = "media.local.properties";
    private static final String DB_PROPS_RESOURCE = "db.local.properties";
    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Duration CACHE_TTL = Duration.ofMinutes(5);
    private static final int MAX_CACHE_ENTRIES = 100;

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private static final List<Map<String, Object>> PRESET_CATALOG = loadPresetCatalog();
    private static final Map<String, CacheEntry> SEARCH_CACHE = new ConcurrentHashMap<>();

    private static final Map<String, String> CATEGORY_DEFAULT_QUERIES = Map.of(
            "real-estate", "modern luxury house architecture",
            "beauty-spa", "facial spa skincare clinic",
            "event", "business conference keynote stage",
            "fb-food", "minimalist coffee shop restaurant",
            "education", "online learning workshop team",
            "tech-saas", "minimalist tech workspace laptop",
            "interior", "modern scandinavian living room interior",
            "ecommerce", "skincare cosmetics product studio"
    );

    private static final Map<String, String> VI_TO_EN_KEYWORDS;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("bat dong san", "luxury modern house architecture");
        m.put("nha dat", "modern house architecture");
        m.put("biet thu", "luxury villa swimming pool");
        m.put("can ho", "modern apartment building");
        m.put("chung cu", "modern residential apartment");
        m.put("tham my", "beauty spa skincare clinic");
        m.put("nha khoa", "modern dental clinic interior");
        m.put("cham soc da", "skincare facial spa");
        m.put("lam dep", "beauty salon skincare");
        m.put("su kien", "business conference event stage");
        m.put("hoi thao", "conference seminar speaker");
        m.put("ca phe", "specialty coffee shop cafe");
        m.put("nha hang", "modern restaurant interior dining");
        m.put("do an", "gourmet food restaurant table");
        m.put("noi that", "modern minimalist living room interior");
        m.put("phong khach", "minimalist living room sofa");
        m.put("phong ngu", "modern minimalist bedroom");
        m.put("khoa hoc", "online learning laptop workshop");
        m.put("giao duc", "education workshop classroom");
        m.put("dao tao", "team mentoring training session");
        m.put("cong nghe", "software startup team office");
        m.put("van phong", "minimalist desk laptop workspace");
        m.put("phan mem", "dashboard analytics technology laptop");
        m.put("my pham", "cosmetics skincare bottle studio");
        m.put("thoi trang", "minimalist fashion store apparel");
        m.put("san pham", "minimalist studio product photography");
        VI_TO_EN_KEYWORDS = Collections.unmodifiableMap(m);
    }

    /**
     * Quick developer helper to retrieve a curated royalty-free image URL by category and index.
     */
    public static String pickPresetUrl(String category, int index) {
        List<Map<String, Object>> matching = new ArrayList<>();
        for (Map<String, Object> item : PRESET_CATALOG) {
            if (category == null || category.isBlank()
                    || "all".equalsIgnoreCase(category)
                    || category.equalsIgnoreCase(asString(item.get("category")))) {
                matching.add(item);
            }
        }
        if (matching.isEmpty()) {
            matching.addAll(PRESET_CATALOG);
        }
        if (matching.isEmpty()) {
            return "";
        }
        int safeIdx = Math.floorMod(index, matching.size());
        return asString(matching.get(safeIdx).get("url"));
    }

    public Map<String, Object> getProvidersAndCategories() {
        boolean hasPexels = !resolveKey("PEXELS_API_KEY").isEmpty();
        boolean hasUnsplash = !resolveKey("UNSPLASH_ACCESS_KEY").isEmpty();
        boolean hasPixabay = !resolveKey("PIXABAY_API_KEY").isEmpty();

        List<Map<String, Object>> providers = List.of(
                providerInfo("auto", "Tự động (Ưu tiên kho tốt nhất)", true, false,
                        "Tự chọn kho curated khi chưa nhập từ khóa, hoặc kho API trực tuyến khi tìm kiếm."),
                providerInfo("curated", "Bộ chọn lọc landingstudio.", true, false,
                        "24 ảnh chuẩn ngành (Unsplash License) sẵn sàng dùng ngay không cần API key."),
                providerInfo("openverse", "Openverse (CC0 / Public Domain)", true, false,
                        "Kho ảnh miễn phí bản quyền CC0/Public Domain, chạy ngay không cần API key."),
                providerInfo("pexels", "Pexels Stock API", hasPexels, true,
                        hasPexels ? "Đã kích hoạt PEXELS_API_KEY." : "Cần gắn PEXELS_API_KEY trong media.local.properties."),
                providerInfo("unsplash", "Unsplash API", hasUnsplash, true,
                        hasUnsplash ? "Đã kích hoạt UNSPLASH_ACCESS_KEY." : "Cần gắn UNSPLASH_ACCESS_KEY trong media.local.properties."),
                providerInfo("pixabay", "Pixabay API", hasPixabay, true,
                        hasPixabay ? "Đã kích hoạt PIXABAY_API_KEY." : "Cần gắn PIXABAY_API_KEY trong media.local.properties.")
        );

        List<Map<String, String>> categories = List.of(
                Map.of("id", "all", "label", "Tất cả ngành"),
                Map.of("id", "real-estate", "label", "Bất động sản"),
                Map.of("id", "beauty-spa", "label", "Thẩm mỹ & Spa"),
                Map.of("id", "event", "label", "Sự kiện"),
                Map.of("id", "fb-food", "label", "F&B / Cà phê"),
                Map.of("id", "education", "label", "Giáo dục"),
                Map.of("id", "tech-saas", "label", "Công nghệ / SaaS"),
                Map.of("id", "interior", "label", "Nội thất"),
                Map.of("id", "ecommerce", "label", "Sản phẩm / Mỹ phẩm")
        );

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("ok", true);
        result.put("providers", providers);
        result.put("categories", categories);
        return result;
    }

    public Map<String, Object> search(
            String rawProvider,
            String rawQuery,
            String rawCategory,
            String rawOrientation,
            int page,
            int perPage
    ) throws IOException, InterruptedException {
        String provider = rawProvider == null || rawProvider.isBlank()
                ? "auto"
                : rawProvider.trim().toLowerCase(Locale.ROOT);
        String query = rawQuery == null ? "" : rawQuery.trim();
        String category = rawCategory == null || rawCategory.isBlank()
                ? "all"
                : rawCategory.trim().toLowerCase(Locale.ROOT);
        String orientation = normalizeOrientationFilter(rawOrientation);
        int safePage = Math.max(1, page);
        int safePerPage = Math.max(4, Math.min(perPage, 36));

        String effectiveProvider = provider;
        if ("auto".equals(effectiveProvider)) {
            if (query.isEmpty()) {
                effectiveProvider = "curated";
            } else if (!resolveKey("PEXELS_API_KEY").isEmpty()) {
                effectiveProvider = "pexels";
            } else if (!resolveKey("UNSPLASH_ACCESS_KEY").isEmpty()) {
                effectiveProvider = "unsplash";
            } else if (!resolveKey("PIXABAY_API_KEY").isEmpty()) {
                effectiveProvider = "pixabay";
            } else {
                effectiveProvider = "openverse";
            }
        }

        if ("curated".equals(effectiveProvider)) {
            return searchCurated(query, category, orientation, safePage, safePerPage);
        }

        String apiQuery = translateQueryForApi(query, category);
        String cacheKey = effectiveProvider + "|" + apiQuery + "|" + orientation + "|" + safePage + "|" + safePerPage;
        CacheEntry cached = SEARCH_CACHE.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            return cached.payload;
        }

        Map<String, Object> result = switch (effectiveProvider) {
            case "openverse" -> searchOpenverse(apiQuery, orientation, safePage, safePerPage);
            case "pexels" -> searchPexels(apiQuery, orientation, safePage, safePerPage);
            case "unsplash" -> searchUnsplash(apiQuery, orientation, safePage, safePerPage);
            case "pixabay" -> searchPixabay(apiQuery, orientation, safePage, safePerPage);
            default -> searchCurated(query, category, orientation, safePage, safePerPage);
        };

        if (SEARCH_CACHE.size() >= MAX_CACHE_ENTRIES) {
            SEARCH_CACHE.clear();
        }
        SEARCH_CACHE.put(cacheKey, new CacheEntry(result, Instant.now().plus(CACHE_TTL)));
        return result;
    }

    public List<Map<String, Object>> listBookmarks(String category, String query) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT id, title, category, image_url, thumb_url, source, license, author, orientation, created_at
                FROM media_bookmarks
                WHERE 1=1
                """);
        List<String> params = new ArrayList<>();
        if (category != null && !category.isBlank() && !"all".equalsIgnoreCase(category.trim())) {
            sql.append(" AND category = ?");
            params.add(category.trim().toLowerCase(Locale.ROOT));
        }
        if (query != null && !query.isBlank()) {
            String like = "%" + query.trim().toLowerCase(Locale.ROOT) + "%";
            sql.append(" AND (LOWER(title) LIKE ? OR LOWER(COALESCE(author,'')) LIKE ? OR LOWER(category) LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY id DESC");

        List<Map<String, Object>> items = new ArrayList<>();
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String title = rs.getString("title");
                    String url = rs.getString("image_url");
                    String thumb = rs.getString("thumb_url");
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("bookmarkId", rs.getInt("id"));
                    item.put("id", "bookmark-" + rs.getInt("id"));
                    item.put("title", title);
                    item.put("category", rs.getString("category"));
                    item.put("url", url);
                    item.put("thumbUrl", thumb != null && !thumb.isBlank() ? thumb : url);
                    item.put("source", rs.getString("source"));
                    item.put("license", rs.getString("license"));
                    item.put("author", rs.getString("author"));
                    item.put("orientation", rs.getString("orientation"));
                    item.put("htmlSnippet", buildHtmlSnippet(url, title));
                    item.put("bookmarked", true);
                    items.add(item);
                }
            }
        }
        return items;
    }

    public Set<String> getBookmarkedUrls() {
        Set<String> urls = new LinkedHashSet<>();
        try (Connection conn = DBContext.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT image_url FROM media_bookmarks")) {
            while (rs.next()) {
                String url = rs.getString(1);
                if (url != null) {
                    urls.add(url);
                }
            }
        } catch (SQLException ex) {
            LOGGER.warn("Could not read media_bookmarks URLs", ex);
        }
        return urls;
    }

    public Map<String, Object> saveBookmark(JsonObject payload) throws SQLException {
        String imageUrl = getJsonString(payload, "url");
        if (imageUrl == null) {
            imageUrl = getJsonString(payload, "imageUrl");
        }
        if (imageUrl == null || (!imageUrl.startsWith("http://") && !imageUrl.startsWith("https://"))) {
            throw new IllegalArgumentException("Đường dẫn ảnh (URL) không hợp lệ.");
        }

        String title = truncate(firstNonBlank(getJsonString(payload, "title"), "Ảnh Landing Page"), 200);
        String category = truncate(firstNonBlank(getJsonString(payload, "category"), "general").toLowerCase(Locale.ROOT), 50);
        String thumbUrl = truncate(firstNonBlank(getJsonString(payload, "thumbUrl"), imageUrl), 600);
        String source = truncate(firstNonBlank(getJsonString(payload, "source"), "curated"), 30);
        String license = truncate(firstNonBlank(getJsonString(payload, "license"), "Royalty-Free"), 120);
        String author = truncate(firstNonBlank(getJsonString(payload, "author"), "Community"), 120);
        String orientation = truncate(firstNonBlank(getJsonString(payload, "orientation"), "landscape"), 20);

        String upsertSql = """
                INSERT INTO media_bookmarks
                    (title, category, image_url, thumb_url, source, license, author, orientation)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    title = VALUES(title),
                    category = VALUES(category),
                    thumb_url = VALUES(thumb_url),
                    source = VALUES(source),
                    license = VALUES(license),
                    author = VALUES(author),
                    orientation = VALUES(orientation)
                """;

        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(upsertSql)) {
            ps.setString(1, title);
            ps.setString(2, category);
            ps.setString(3, truncate(imageUrl, 600));
            ps.setString(4, thumbUrl);
            ps.setString(5, source);
            ps.setString(6, license);
            ps.setString(7, author);
            ps.setString(8, orientation);
            ps.executeUpdate();
        }

        List<Map<String, Object>> matching = listBookmarks(null, null);
        for (Map<String, Object> row : matching) {
            if (imageUrl.equals(row.get("url"))) {
                return row;
            }
        }
        return Map.of("url", imageUrl, "title", title);
    }

    public boolean deleteBookmark(int bookmarkId) throws SQLException {
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM media_bookmarks WHERE id = ?")) {
            ps.setInt(1, bookmarkId);
            return ps.executeUpdate() > 0;
        }
    }

    private Map<String, Object> searchCurated(
            String query,
            String category,
            String orientation,
            int page,
            int perPage
    ) {
        String normalizedQuery = normalizeAscii(query);
        List<Map<String, Object>> matched = new ArrayList<>();

        for (Map<String, Object> rawItem : PRESET_CATALOG) {
            if (!"all".equals(category) && !category.equalsIgnoreCase(asString(rawItem.get("category")))) {
                continue;
            }
            if (!"all".equals(orientation) && !orientation.equalsIgnoreCase(asString(rawItem.get("orientation")))) {
                continue;
            }
            if (!normalizedQuery.isEmpty() && !matchesCuratedQuery(rawItem, normalizedQuery)) {
                continue;
            }

            Map<String, Object> item = new LinkedHashMap<>(rawItem);
            String url = asString(item.get("url"));
            item.put("htmlSnippet", buildHtmlSnippet(url, asString(item.get("title"))));
            matched.add(item);
        }

        int total = matched.size();
        int fromIdx = Math.min((page - 1) * perPage, total);
        int toIdx = Math.min(fromIdx + perPage, total);
        List<Map<String, Object>> pageItems = matched.subList(fromIdx, toIdx);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("ok", true);
        out.put("provider", "curated");
        out.put("providerLabel", "Bộ chọn lọc landingstudio.");
        out.put("query", query);
        out.put("page", page);
        out.put("perPage", perPage);
        out.put("total", total);
        out.put("items", pageItems);
        return out;
    }

    private Map<String, Object> searchOpenverse(String query, String orientation, int page, int perPage)
            throws IOException, InterruptedException {
        StringBuilder url = new StringBuilder("https://api.openverse.org/v1/images/?license=cc0,pdm")
                .append("&q=").append(urlEncode(query))
                .append("&page=").append(page)
                .append("&page_size=").append(perPage);
        if ("landscape".equals(orientation)) {
            url.append("&aspect_ratio=wide");
        } else if ("portrait".equals(orientation)) {
            url.append("&aspect_ratio=tall");
        } else if ("square".equals(orientation)) {
            url.append("&aspect_ratio=square");
        }

        HttpRequest request = HttpRequest.newBuilder(URI.create(url.toString()))
                .timeout(Duration.ofSeconds(12))
                .header("Accept", "application/json")
                .header("User-Agent", "landingstudio-media-hub/1.0")
                .GET()
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Openverse API trả về mã lỗi HTTP " + response.statusCode());
        }

        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        JsonArray results = json.has("results") && json.get("results").isJsonArray()
                ? json.getAsJsonArray("results")
                : new JsonArray();

        List<Map<String, Object>> items = new ArrayList<>();
        for (JsonElement el : results) {
            if (!el.isJsonObject()) continue;
            JsonObject obj = el.getAsJsonObject();
            String imageUrl = getJsonString(obj, "url");
            if (imageUrl == null) continue;

            String thumbUrl = firstNonBlank(getJsonString(obj, "thumbnail"), imageUrl);
            String title = firstNonBlank(getJsonString(obj, "title"), "Openverse CC0 Photo");
            int width = getJsonInt(obj, "width", 1200);
            int height = getJsonInt(obj, "height", 800);
            String license = firstNonBlank(getJsonString(obj, "license"), "cc0").toUpperCase(Locale.ROOT);
            String author = firstNonBlank(getJsonString(obj, "creator"), "Public Domain");
            String authorUrl = getJsonString(obj, "creator_url");

            items.add(buildMediaItem(
                    "ov-" + getJsonString(obj, "id"),
                    title,
                    imageUrl,
                    thumbUrl,
                    width,
                    height,
                    deriveOrientation(width, height),
                    author,
                    authorUrl,
                    "openverse",
                    "Openverse " + license + " (Miễn phí bản quyền)"
            ));
        }

        int total = getJsonInt(json, "result_count", items.size());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("ok", true);
        out.put("provider", "openverse");
        out.put("providerLabel", "Openverse (CC0 / Public Domain)");
        out.put("query", query);
        out.put("page", page);
        out.put("perPage", perPage);
        out.put("total", total);
        out.put("items", items);
        return out;
    }

    private Map<String, Object> searchPexels(String query, String orientation, int page, int perPage)
            throws IOException, InterruptedException {
        String apiKey = resolveKey("PEXELS_API_KEY");
        if (apiKey.isEmpty()) {
            throw new IllegalStateException("Chưa cấu hình PEXELS_API_KEY trong media.local.properties.");
        }

        StringBuilder url = new StringBuilder("https://api.pexels.com/v1/search")
                .append("?query=").append(urlEncode(query))
                .append("&page=").append(page)
                .append("&per_page=").append(perPage);
        if (!"all".equals(orientation)) {
            url.append("&orientation=").append(urlEncode(orientation));
        }

        HttpRequest request = HttpRequest.newBuilder(URI.create(url.toString()))
                .timeout(Duration.ofSeconds(12))
                .header("Accept", "application/json")
                .header("Authorization", apiKey)
                .GET()
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Pexels API trả về mã lỗi HTTP " + response.statusCode());
        }

        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        JsonArray photos = json.has("photos") && json.get("photos").isJsonArray()
                ? json.getAsJsonArray("photos")
                : new JsonArray();

        List<Map<String, Object>> items = new ArrayList<>();
        for (JsonElement el : photos) {
            if (!el.isJsonObject()) continue;
            JsonObject obj = el.getAsJsonObject();
            JsonObject src = obj.has("src") && obj.get("src").isJsonObject() ? obj.getAsJsonObject("src") : null;
            if (src == null) continue;

            String imageUrl = firstNonBlank(getJsonString(src, "large2x"), getJsonString(src, "original"));
            String thumbUrl = firstNonBlank(getJsonString(src, "medium"), imageUrl);
            if (imageUrl == null) continue;

            String title = firstNonBlank(getJsonString(obj, "alt"), "Pexels Photo #" + getJsonString(obj, "id"));
            int width = getJsonInt(obj, "width", 1600);
            int height = getJsonInt(obj, "height", 1067);
            String author = firstNonBlank(getJsonString(obj, "photographer"), "Pexels Photographer");
            String authorUrl = getJsonString(obj, "photographer_url");

            items.add(buildMediaItem(
                    "px-" + getJsonString(obj, "id"),
                    title,
                    imageUrl,
                    thumbUrl,
                    width,
                    height,
                    deriveOrientation(width, height),
                    author,
                    authorUrl,
                    "pexels",
                    "Pexels License (Miễn phí thương mại)"
            ));
        }

        int total = getJsonInt(json, "total_results", items.size());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("ok", true);
        out.put("provider", "pexels");
        out.put("providerLabel", "Pexels Stock API");
        out.put("query", query);
        out.put("page", page);
        out.put("perPage", perPage);
        out.put("total", total);
        out.put("items", items);
        return out;
    }

    private Map<String, Object> searchUnsplash(String query, String orientation, int page, int perPage)
            throws IOException, InterruptedException {
        String apiKey = resolveKey("UNSPLASH_ACCESS_KEY");
        if (apiKey.isEmpty()) {
            throw new IllegalStateException("Chưa cấu hình UNSPLASH_ACCESS_KEY trong media.local.properties.");
        }

        StringBuilder url = new StringBuilder("https://api.unsplash.com/search/photos")
                .append("?query=").append(urlEncode(query))
                .append("&page=").append(page)
                .append("&per_page=").append(perPage);
        if ("landscape".equals(orientation) || "portrait".equals(orientation) || "square".equals(orientation)) {
            url.append("&orientation=").append(orientation);
        } else if ("squarish".equals(orientation)) {
            url.append("&orientation=squarish");
        }

        HttpRequest request = HttpRequest.newBuilder(URI.create(url.toString()))
                .timeout(Duration.ofSeconds(12))
                .header("Accept", "application/json")
                .header("Accept-Version", "v1")
                .header("Authorization", "Client-ID " + apiKey)
                .GET()
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Unsplash API trả về mã lỗi HTTP " + response.statusCode());
        }

        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        JsonArray results = json.has("results") && json.get("results").isJsonArray()
                ? json.getAsJsonArray("results")
                : new JsonArray();

        List<Map<String, Object>> items = new ArrayList<>();
        for (JsonElement el : results) {
            if (!el.isJsonObject()) continue;
            JsonObject obj = el.getAsJsonObject();
            JsonObject urls = obj.has("urls") && obj.get("urls").isJsonObject() ? obj.getAsJsonObject("urls") : null;
            if (urls == null) continue;

            String imageUrl = firstNonBlank(getJsonString(urls, "regular"), getJsonString(urls, "full"));
            String thumbUrl = firstNonBlank(getJsonString(urls, "small"), imageUrl);
            if (imageUrl == null) continue;

            String title = firstNonBlank(getJsonString(obj, "alt_description"),
                    firstNonBlank(getJsonString(obj, "description"), "Unsplash Photo"));
            int width = getJsonInt(obj, "width", 1600);
            int height = getJsonInt(obj, "height", 1067);

            String author = "Unsplash Creator";
            String authorUrl = null;
            if (obj.has("user") && obj.get("user").isJsonObject()) {
                JsonObject user = obj.getAsJsonObject("user");
                author = firstNonBlank(getJsonString(user, "name"), author);
                if (user.has("links") && user.get("links").isJsonObject()) {
                    authorUrl = getJsonString(user.getAsJsonObject("links"), "html");
                }
            }

            items.add(buildMediaItem(
                    "un-" + getJsonString(obj, "id"),
                    title,
                    imageUrl,
                    thumbUrl,
                    width,
                    height,
                    deriveOrientation(width, height),
                    author,
                    authorUrl,
                    "unsplash",
                    "Unsplash License (Miễn phí thương mại)"
            ));
        }

        int total = getJsonInt(json, "total", items.size());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("ok", true);
        out.put("provider", "unsplash");
        out.put("providerLabel", "Unsplash API");
        out.put("query", query);
        out.put("page", page);
        out.put("perPage", perPage);
        out.put("total", total);
        out.put("items", items);
        return out;
    }

    private Map<String, Object> searchPixabay(String query, String orientation, int page, int perPage)
            throws IOException, InterruptedException {
        String apiKey = resolveKey("PIXABAY_API_KEY");
        if (apiKey.isEmpty()) {
            throw new IllegalStateException("Chưa cấu hình PIXABAY_API_KEY trong media.local.properties.");
        }

        StringBuilder url = new StringBuilder("https://pixabay.com/api/")
                .append("?key=").append(urlEncode(apiKey))
                .append("&q=").append(urlEncode(query))
                .append("&image_type=photo&safesearch=true")
                .append("&page=").append(page)
                .append("&per_page=").append(perPage);
        if ("landscape".equals(orientation)) {
            url.append("&orientation=horizontal");
        } else if ("portrait".equals(orientation)) {
            url.append("&orientation=vertical");
        }

        HttpRequest request = HttpRequest.newBuilder(URI.create(url.toString()))
                .timeout(Duration.ofSeconds(12))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Pixabay API trả về mã lỗi HTTP " + response.statusCode());
        }

        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        JsonArray hits = json.has("hits") && json.get("hits").isJsonArray()
                ? json.getAsJsonArray("hits")
                : new JsonArray();

        List<Map<String, Object>> items = new ArrayList<>();
        for (JsonElement el : hits) {
            if (!el.isJsonObject()) continue;
            JsonObject obj = el.getAsJsonObject();
            String imageUrl = firstNonBlank(getJsonString(obj, "largeImageURL"), getJsonString(obj, "webformatURL"));
            String thumbUrl = firstNonBlank(getJsonString(obj, "webformatURL"), imageUrl);
            if (imageUrl == null) continue;

            String title = firstNonBlank(getJsonString(obj, "tags"), "Pixabay Photo");
            int width = getJsonInt(obj, "imageWidth", 1280);
            int height = getJsonInt(obj, "imageHeight", 853);
            String author = firstNonBlank(getJsonString(obj, "user"), "Pixabay Creator");

            items.add(buildMediaItem(
                    "pb-" + getJsonString(obj, "id"),
                    title,
                    imageUrl,
                    thumbUrl,
                    width,
                    height,
                    deriveOrientation(width, height),
                    author,
                    getJsonString(obj, "pageURL"),
                    "pixabay",
                    "Pixabay Content License (Miễn phí thương mại)"
            ));
        }

        int total = getJsonInt(json, "totalHits", items.size());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("ok", true);
        out.put("provider", "pixabay");
        out.put("providerLabel", "Pixabay API");
        out.put("query", query);
        out.put("page", page);
        out.put("perPage", perPage);
        out.put("total", total);
        out.put("items", items);
        return out;
    }

    private static List<Map<String, Object>> loadPresetCatalog() {
        ClassLoader loader = StockMediaService.class.getClassLoader();
        try (InputStream stream = loader.getResourceAsStream(PRESETS_RESOURCE)) {
            if (stream == null) {
                LOGGER.warn("Could not find {} on classpath", PRESETS_RESOURCE);
                return List.of();
            }
            Type listType = new TypeToken<List<Map<String, Object>>>() { }.getType();
            List<Map<String, Object>> loaded = GSON.fromJson(
                    new InputStreamReader(stream, StandardCharsets.UTF_8), listType);
            return loaded != null ? Collections.unmodifiableList(loaded) : List.of();
        } catch (Exception ex) {
            LOGGER.error("Failed to parse {}", PRESETS_RESOURCE, ex);
            return List.of();
        }
    }

    private static String resolveKey(String key) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isBlank()) {
            return sysProp.trim();
        }
        String envVal = System.getenv(key);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        Properties mediaProps = loadClasspathProperties(MEDIA_PROPS_RESOURCE);
        String fromMedia = mediaProps.getProperty(key);
        if (fromMedia != null && !fromMedia.isBlank()) {
            return fromMedia.trim();
        }
        Properties dbProps = loadClasspathProperties(DB_PROPS_RESOURCE);
        String fromDb = dbProps.getProperty(key);
        return fromDb != null ? fromDb.trim() : "";
    }

    private static Properties loadClasspathProperties(String resourceName) {
        Properties props = new Properties();
        ClassLoader loader = StockMediaService.class.getClassLoader();
        try (InputStream stream = loader.getResourceAsStream(resourceName)) {
            if (stream != null) {
                props.load(stream);
            }
        } catch (IOException ex) {
            LOGGER.debug("Optional resource {} not readable", resourceName, ex);
        }
        return props;
    }

    private static String translateQueryForApi(String query, String category) {
        if (query == null || query.isBlank()) {
            return CATEGORY_DEFAULT_QUERIES.getOrDefault(category, "modern minimalist business");
        }
        String ascii = normalizeAscii(query);
        for (Map.Entry<String, String> entry : VI_TO_EN_KEYWORDS.entrySet()) {
            if (ascii.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return query.trim();
    }

    private static boolean matchesCuratedQuery(Map<String, Object> item, String normalizedQuery) {
        String title = normalizeAscii(asString(item.get("title")));
        if (title.contains(normalizedQuery)) {
            return true;
        }
        String category = normalizeAscii(asString(item.get("category")));
        if (category.contains(normalizedQuery)) {
            return true;
        }
        Object tagsObj = item.get("tags");
        if (tagsObj instanceof List<?> tags) {
            for (Object tag : tags) {
                if (normalizeAscii(asString(tag)).contains(normalizedQuery)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String normalizeAscii(String input) {
        if (input == null || input.isBlank()) {
            return "";
        }
        String replaced = input.replace('đ', 'd').replace('Đ', 'd').toLowerCase(Locale.ROOT).trim();
        String decomposed = Normalizer.normalize(replaced, Normalizer.Form.NFD);
        return COMBINING_MARKS.matcher(decomposed).replaceAll("");
    }

    private static String normalizeOrientationFilter(String raw) {
        if (raw == null || raw.isBlank()) {
            return "all";
        }
        String val = raw.trim().toLowerCase(Locale.ROOT);
        return switch (val) {
            case "landscape", "portrait", "square" -> val;
            default -> "all";
        };
    }

    private static String deriveOrientation(int width, int height) {
        if (width <= 0 || height <= 0) {
            return "landscape";
        }
        if (Math.abs(width - height) <= Math.min(width, height) * 0.1) {
            return "square";
        }
        return width > height ? "landscape" : "portrait";
    }

    private static Map<String, Object> buildMediaItem(
            String id,
            String title,
            String url,
            String thumbUrl,
            int width,
            int height,
            String orientation,
            String author,
            String authorUrl,
            String source,
            String license
    ) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", id);
        item.put("title", title);
        item.put("url", url);
        item.put("thumbUrl", thumbUrl);
        item.put("width", width);
        item.put("height", height);
        item.put("orientation", orientation);
        item.put("author", author);
        item.put("authorUrl", authorUrl);
        item.put("source", source);
        item.put("license", license);
        item.put("htmlSnippet", buildHtmlSnippet(url, title));
        return item;
    }

    private static String buildHtmlSnippet(String url, String title) {
        return "<img src=\"" + escapeHtmlAttr(url) + "\" alt=\"" + escapeHtmlAttr(title)
                + "\" loading=\"lazy\" decoding=\"async\">";
    }

    private static Map<String, Object> providerInfo(
            String id,
            String label,
            boolean configured,
            boolean requiresKey,
            String note
    ) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("id", id);
        info.put("label", label);
        info.put("configured", configured);
        info.put("requiresKey", requiresKey);
        info.put("note", note);
        return info;
    }

    private static String escapeHtmlAttr(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                .replace("\"", "&quot;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private static String urlEncode(String val) {
        return URLEncoder.encode(val == null ? "" : val, StandardCharsets.UTF_8);
    }

    private static String getJsonString(JsonObject obj, String key) {
        if (obj == null || !obj.has(key)) {
            return null;
        }
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) {
            return null;
        }
        String s = el.getAsString().trim();
        return s.isEmpty() ? null : s;
    }

    private static int getJsonInt(JsonObject obj, String key, int fallback) {
        if (obj == null || !obj.has(key)) {
            return fallback;
        }
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull()) {
            return fallback;
        }
        try {
            return el.getAsInt();
        } catch (RuntimeException ex) {
            return fallback;
        }
    }

    private static String firstNonBlank(String primary, String fallback) {
        if (primary != null && !primary.isBlank()) {
            return primary.trim();
        }
        return fallback;
    }

    private static String asString(Object obj) {
        return obj == null ? "" : obj.toString();
    }

    private static String truncate(String val, int max) {
        if (val == null) return null;
        return val.length() <= max ? val : val.substring(0, max);
    }

    private static final class CacheEntry {
        final Map<String, Object> payload;
        final Instant expiresAt;

        CacheEntry(Map<String, Object> payload, Instant expiresAt) {
            this.payload = payload;
            this.expiresAt = expiresAt;
        }

        boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }
    }
}
