package io.github.logeshlodi.restassured.lesson13_http_in_depth;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPOutputStream;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * A small practice API for lesson 13, built on the JDK's own HTTP server. It has one endpoint for
 * each HTTP case that lessons 3 to 12 did not show yet: HEAD and OPTIONS, path and query
 * parameters, pages, an API key, a bearer token, Digest authentication, redirects, a gzip answer,
 * every common status code, and an order resource whose id and {@code Location} header a test
 * passes from one request to the next. All data is made up.
 */
final class HttpPracticeServer implements AutoCloseable {

    static final String API_KEY = "practice-key-123";
    static final String BEARER_TOKEN = "practice-token";
    static final String DIGEST_USER = "ravi";
    static final String DIGEST_PASSWORD = "digest-only";
    static final String DIGEST_REALM = "practice";
    static final int PRODUCT_COUNT = 23;

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Pattern PRODUCT = Pattern.compile("/products/(\\d+)");
    private static final Pattern ORDER = Pattern.compile("/orders/(ord-\\d+)");
    private static final Pattern HOP = Pattern.compile("/hops/(\\d+)");
    private static final Pattern STATUS = Pattern.compile("/status/(\\d{3})");
    private static final Pattern DIGEST_PART = Pattern.compile("(\\w+)=(?:\"([^\"]*)\"|([^,\\s]+))");
    private static final Map<Integer, String> REASONS = Map.ofEntries(
            Map.entry(200, "OK"), Map.entry(201, "Created"), Map.entry(202, "Accepted"), Map.entry(204, "No Content"),
            Map.entry(400, "Bad Request"), Map.entry(401, "Unauthorized"), Map.entry(403, "Forbidden"),
            Map.entry(404, "Not Found"), Map.entry(405, "Method Not Allowed"), Map.entry(409, "Conflict"),
            Map.entry(415, "Unsupported Media Type"), Map.entry(422, "Unprocessable Content"),
            Map.entry(429, "Too Many Requests"), Map.entry(500, "Internal Server Error"),
            Map.entry(502, "Bad Gateway"), Map.entry(503, "Service Unavailable"));

    private final List<Map<String, Object>> products = new ArrayList<>();
    private final Map<String, Map<String, Object>> orders = new ConcurrentHashMap<>();
    private final Set<String> nonces = ConcurrentHashMap.newKeySet();
    private final AtomicInteger nextOrder = new AtomicInteger(1);
    private final HttpServer server;

    HttpPracticeServer() throws IOException {
        String[] categories = {"books", "games", "music"};
        for (int id = 1; id <= PRODUCT_COUNT; id++) {
            Map<String, Object> product = new LinkedHashMap<>();
            product.put("id", id);
            product.put("name", "Product " + id);
            product.put("category", categories[id % 3]);
            product.put("price", 100 + id * 10);
            product.put("tags", id % 2 == 0 ? List.of("new", "sale") : List.of("new"));
            products.add(product);
        }
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", this::handle);
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
    }

    String baseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
    }

    private void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        try (exchange) {
            Matcher product = PRODUCT.matcher(path);
            Matcher order = ORDER.matcher(path);
            Matcher hop = HOP.matcher(path);
            Matcher status = STATUS.matcher(path);
            if (path.equals("/products") && method.equals("OPTIONS")) {
                exchange.getResponseHeaders().set("Allow", "GET, HEAD, OPTIONS");
                exchange.sendResponseHeaders(204, -1);
            } else if (path.equals("/products") && (method.equals("GET") || method.equals("HEAD"))) {
                page(exchange);
            } else if (product.matches() && (method.equals("GET") || method.equals("HEAD"))) {
                product(exchange, Integer.parseInt(product.group(1)));
            } else if (path.equals("/products") || product.matches()) {
                exchange.getResponseHeaders().set("Allow", "GET, HEAD, OPTIONS");
                problem(exchange, 405, "Use GET, HEAD or OPTIONS");
            } else if (path.equals("/search") && method.equals("GET")) {
                search(exchange);
            } else if (path.equals("/reports/daily") && method.equals("GET")) {
                apiKeyReport(exchange);
            } else if (path.equals("/me") && method.equals("GET")) {
                bearerProfile(exchange);
            } else if (path.equals("/digest/profile") && method.equals("GET")) {
                digestProfile(exchange);
            } else if (path.equals("/old-products") && method.equals("GET")) {
                exchange.getResponseHeaders().set("Location", "/products?page=1&size=5");
                exchange.sendResponseHeaders(301, -1);
            } else if (hop.matches() && method.equals("GET")) {
                hops(exchange, Integer.parseInt(hop.group(1)));
            } else if (path.equals("/compressed") && method.equals("GET")) {
                compressed(exchange);
            } else if (status.matches()) {
                statusCode(exchange, Integer.parseInt(status.group(1)));
            } else if (path.equals("/orders") && method.equals("POST")) {
                createOrder(exchange);
            } else if (order.matches()) {
                order(exchange, method, order.group(1));
            } else {
                problem(exchange, 404, "No route for " + method + " " + path);
            }
        }
    }

    // ---- HEAD, path and query parameters, pages ----

    private void product(HttpExchange exchange, int id) throws IOException {
        if (id < 1 || id > PRODUCT_COUNT) {
            problem(exchange, 404, "No product " + id);
            return;
        }
        sendJson(exchange, 200, products.get(id - 1));
    }

    /** {@code ?page=1&size=5}: one page of products and a link to the next page, until there is none. */
    private void page(HttpExchange exchange) throws IOException {
        Map<String, List<String>> query = query(exchange);
        int page = intParam(query, "page", 1);
        int size = intParam(query, "size", 10);
        if (page < 1 || size < 1 || size > 20) {
            problem(exchange, 400, "page must be 1 or more and size 1 to 20");
            return;
        }
        int from = Math.min((page - 1) * size, PRODUCT_COUNT);
        int to = Math.min(from + size, PRODUCT_COUNT);
        int totalPages = (PRODUCT_COUNT + size - 1) / size;
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("page", page);
        body.put("size", size);
        body.put("total", PRODUCT_COUNT);
        body.put("totalPages", totalPages);
        body.put("next", page < totalPages ? "/products?page=" + (page + 1) + "&size=" + size : null);
        body.put("items", products.subList(from, to));
        exchange.getResponseHeaders().set("X-Total-Count", String.valueOf(PRODUCT_COUNT));
        sendJson(exchange, 200, body);
    }

    /** {@code ?category=books&tag=sale&tag=new&maxPrice=200}: every filter is optional; a repeated tag must all match. */
    private void search(HttpExchange exchange) throws IOException {
        Map<String, List<String>> query = query(exchange);
        String category = query.getOrDefault("category", List.of("")).get(0);
        List<String> tags = query.getOrDefault("tag", List.of());
        int maxPrice = intParam(query, "maxPrice", Integer.MAX_VALUE);
        String name = query.getOrDefault("name", List.of("")).get(0);
        List<Map<String, Object>> found = products.stream()
                .filter(p -> category.isEmpty() || category.equals(p.get("category")))
                .filter(p -> ((List<?>) p.get("tags")).containsAll(tags))
                .filter(p -> (int) p.get("price") <= maxPrice)
                .filter(p -> name.isEmpty() || name.equals(p.get("name")))
                .toList();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("filters", Map.of("category", category, "tags", tags, "name", name));
        body.put("count", found.size());
        body.put("items", found);
        sendJson(exchange, 200, body);
    }

    // ---- API key, bearer token, Digest ----

    /** The key may come in the {@code X-API-Key} header or the {@code api_key} query parameter. */
    private void apiKeyReport(HttpExchange exchange) throws IOException {
        String key = exchange.getRequestHeaders().getFirst("X-API-Key");
        if (key == null) {
            key = query(exchange).getOrDefault("api_key", List.of()).stream().findFirst().orElse(null);
        }
        if (key == null) {
            problem(exchange, 401, "API key missing");
        } else if (!API_KEY.equals(key)) {
            problem(exchange, 403, "API key not valid");
        } else {
            sendJson(exchange, 200, Map.of("report", "daily", "orders", 42));
        }
    }

    private void bearerProfile(HttpExchange exchange) throws IOException {
        String header = exchange.getRequestHeaders().getFirst("Authorization");
        if (header == null || !header.equals("Bearer " + BEARER_TOKEN)) {
            exchange.getResponseHeaders().set("WWW-Authenticate", "Bearer realm=\"practice\"");
            problem(exchange, 401, header == null ? "token missing" : "token not valid");
            return;
        }
        sendJson(exchange, 200, Map.of("user", "meera", "scope", "orders:read"));
    }

    /**
     * Digest authentication (RFC 7616, MD5, qop=auth). The first request gets a 401 with a fresh
     * nonce; the client answers with a hash of the user, password, nonce, method and path, so the
     * password itself never crosses the wire.
     */
    private void digestProfile(HttpExchange exchange) throws IOException {
        String header = exchange.getRequestHeaders().getFirst("Authorization");
        if (header != null && header.startsWith("Digest ") && digestMatches(header.substring(7), exchange.getRequestMethod())) {
            sendJson(exchange, 200, Map.of("user", DIGEST_USER, "auth", "digest"));
            return;
        }
        String nonce = UUID.randomUUID().toString().replace("-", "");
        nonces.add(nonce);
        exchange.getResponseHeaders().set("WWW-Authenticate",
                "Digest realm=\"" + DIGEST_REALM + "\", qop=\"auth\", algorithm=MD5, nonce=\"" + nonce + "\", opaque=\"lesson13\"");
        problem(exchange, 401, "Digest credentials needed");
    }

    private boolean digestMatches(String header, String method) {
        Map<String, String> parts = new LinkedHashMap<>();
        Matcher part = DIGEST_PART.matcher(header);
        while (part.find()) {
            parts.put(part.group(1), part.group(2) != null ? part.group(2) : part.group(3));
        }
        if (!DIGEST_USER.equals(parts.get("username")) || !nonces.contains(parts.get("nonce"))) {
            return false;
        }
        String ha1 = md5(DIGEST_USER + ":" + DIGEST_REALM + ":" + DIGEST_PASSWORD);
        String ha2 = md5(method + ":" + parts.get("uri"));
        String expected = parts.containsKey("qop")
                ? md5(ha1 + ":" + parts.get("nonce") + ":" + parts.get("nc") + ":" + parts.get("cnonce") + ":" + parts.get("qop") + ":" + ha2)
                : md5(ha1 + ":" + parts.get("nonce") + ":" + ha2);
        return expected.equals(parts.get("response"));
    }

    // ---- redirects and compression ----

    /** {@code /hops/3} redirects to {@code /hops/2}, then 1, then 0, which answers. */
    private void hops(HttpExchange exchange, int left) throws IOException {
        if (left == 0) {
            sendJson(exchange, 200, Map.of("arrived", true));
            return;
        }
        exchange.getResponseHeaders().set("Location", "/hops/" + (left - 1));
        exchange.sendResponseHeaders(302, -1);
    }

    /** Gzip-compressed JSON when the client says it accepts gzip (Rest Assured always does). */
    private void compressed(HttpExchange exchange) throws IOException {
        byte[] json = JSON.writeValueAsBytes(Map.of("compressed", true, "items", products));
        String accepts = exchange.getRequestHeaders().getFirst("Accept-Encoding");
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Vary", "Accept-Encoding");
        byte[] body = json;
        if (accepts != null && accepts.contains("gzip")) {
            ByteArrayOutputStream zipped = new ByteArrayOutputStream();
            try (GZIPOutputStream gzip = new GZIPOutputStream(zipped)) {
                gzip.write(json);
            }
            body = zipped.toByteArray();
            exchange.getResponseHeaders().set("Content-Encoding", "gzip");
            exchange.getResponseHeaders().set("X-Uncompressed-Length", String.valueOf(json.length));
        }
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }

    // ---- status codes ----

    private void statusCode(HttpExchange exchange, int code) throws IOException {
        if (!REASONS.containsKey(code)) {
            problem(exchange, 400, "Pick one of " + REASONS.keySet());
        } else if (code == 204) {
            exchange.sendResponseHeaders(204, -1);
        } else if (code < 300) {
            sendJson(exchange, code, Map.of("status", code));
        } else {
            if (code == 429 || code == 503) {
                exchange.getResponseHeaders().set("Retry-After", "1");
            }
            problem(exchange, code, REASONS.get(code));
        }
    }

    // ---- orders: create, read, update and delete, linked by id and Location ----

    @SuppressWarnings("unchecked")
    private void createOrder(HttpExchange exchange) throws IOException {
        String type = exchange.getRequestHeaders().getFirst("Content-Type");
        if (type == null || !type.startsWith("application/json")) {
            problem(exchange, 415, "Send JSON");
            return;
        }
        Map<String, Object> request;
        try {
            request = JSON.readValue(exchange.getRequestBody(), Map.class);
        } catch (IOException e) {
            problem(exchange, 400, "Body is not valid JSON");
            return;
        }
        List<Map<String, String>> errors = new ArrayList<>();
        Object productId = request.get("productId");
        Object quantity = request.get("quantity");
        if (!(productId instanceof Integer pid) || pid < 1 || pid > PRODUCT_COUNT) {
            errors.add(Map.of("field", "productId", "message", "must be a product id from 1 to " + PRODUCT_COUNT));
        }
        if (!(quantity instanceof Integer qty) || qty < 1) {
            errors.add(Map.of("field", "quantity", "message", "must be at least 1"));
        }
        if (!errors.isEmpty()) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("status", 422);
            body.put("title", "Validation failed");
            body.put("errors", errors);
            sendJson(exchange, 422, body, "application/problem+json");
            return;
        }
        String id = "ord-" + nextOrder.getAndIncrement();
        int price = (int) products.get((Integer) productId - 1).get("price");
        Map<String, Object> created = new LinkedHashMap<>();
        created.put("id", id);
        created.put("productId", productId);
        created.put("quantity", quantity);
        created.put("total", price * (Integer) quantity);
        created.put("status", "NEW");
        orders.put(id, created);
        exchange.getResponseHeaders().set("Location", "/orders/" + id);
        sendJson(exchange, 201, created);
    }

    @SuppressWarnings("unchecked")
    private void order(HttpExchange exchange, String method, String id) throws IOException {
        Map<String, Object> existing = orders.get(id);
        if (existing == null) {
            problem(exchange, 404, "No order " + id);
            return;
        }
        switch (method) {
            case "GET" -> sendJson(exchange, 200, existing);
            case "PATCH" -> {
                Map<String, Object> change = JSON.readValue(exchange.getRequestBody(), Map.class);
                if ("PAID".equals(existing.get("status")) && "PAID".equals(change.get("status"))) {
                    problem(exchange, 409, "Order " + id + " is already paid");
                    return;
                }
                existing.putAll(change);
                sendJson(exchange, 200, existing);
            }
            case "DELETE" -> {
                orders.remove(id);
                exchange.sendResponseHeaders(204, -1);
            }
            default -> {
                exchange.getResponseHeaders().set("Allow", "GET, PATCH, DELETE");
                problem(exchange, 405, "Use GET, PATCH or DELETE");
            }
        }
    }

    // ---- helpers ----

    private static Map<String, List<String>> query(HttpExchange exchange) {
        Map<String, List<String>> query = new LinkedHashMap<>();
        String raw = exchange.getRequestURI().getRawQuery();
        if (raw == null) {
            return query;
        }
        for (String pair : raw.split("&")) {
            int equals = pair.indexOf('=');
            if (equals > 0) {
                query.computeIfAbsent(URLDecoder.decode(pair.substring(0, equals), StandardCharsets.UTF_8), k -> new ArrayList<>())
                        .add(URLDecoder.decode(pair.substring(equals + 1), StandardCharsets.UTF_8));
            }
        }
        return query;
    }

    private static int intParam(Map<String, List<String>> query, String name, int fallback) {
        List<String> values = query.get(name);
        if (values == null || values.isEmpty()) {
            return fallback;
        }
        try {
            return Integer.parseInt(values.get(0));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String md5(String text) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("MD5").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void problem(HttpExchange exchange, int status, String detail) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status);
        body.put("title", REASONS.getOrDefault(status, "Error"));
        body.put("detail", detail);
        sendJson(exchange, status, body, "application/problem+json");
    }

    private static void sendJson(HttpExchange exchange, int status, Object body) throws IOException {
        sendJson(exchange, status, body, "application/json");
    }

    /** For HEAD the headers are the same as for GET, but no body is sent. */
    private static void sendJson(HttpExchange exchange, int status, Object body, String type) throws IOException {
        byte[] bytes = JSON.writeValueAsBytes(body);
        exchange.getResponseHeaders().set("Content-Type", type);
        if (exchange.getRequestMethod().equals("HEAD")) {
            exchange.getResponseHeaders().set("X-Body-Length", String.valueOf(bytes.length));
            exchange.sendResponseHeaders(status, -1);
            return;
        }
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
