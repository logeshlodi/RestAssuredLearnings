package io.github.logeshlodi.restassured.lesson16_api_security;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * A small card-account API on a free local port, in two builds:
 * {@link Mode#SECURE} does what the OWASP API Security Top 10 asks; {@link Mode#VULNERABLE} has one
 * classic mistake per check. The tests run every check against both, which proves the checks would
 * catch the bug and not only pass on good code.
 *
 * <pre>
 *   GET   /api/accounts/{id}   the owner's account (BOLA: someone else's must be refused)
 *   PATCH /api/accounts/{id}   change the nickname (mass assignment: role and limit must be ignored)
 *   POST  /api/payments        create a payment (rate limited, input validated)
 * </pre>
 * Users: alice owns acc-1, bob owns acc-2.
 */
final class CardAccountServer implements AutoCloseable {

    enum Mode { SECURE, VULNERABLE }

    static final int RATE_LIMIT_PER_MINUTE = 5;

    /** Public test card numbers (they pass the Luhn check and belong to no one). */
    static final String TEST_VISA = "4" + "1".repeat(15);
    static final String TEST_MASTERCARD = "55" + "0".repeat(13) + "4";

    private static final ObjectMapper JSON = new ObjectMapper();

    private final HttpServer server;
    private final Mode mode;
    private final Map<String, Map<String, Object>> accounts = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> paymentsPerUser = new ConcurrentHashMap<>();

    CardAccountServer(Mode mode) throws IOException {
        this.mode = mode;
        accounts.put("acc-1", account("acc-1", "alice", TEST_VISA, "Travel card"));
        accounts.put("acc-2", account("acc-2", "bob", TEST_MASTERCARD, "Salary card"));
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.createContext("/", this::handle);
        server.start();
    }

    String baseUri() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    private static Map<String, Object> account(String id, String owner, String pan, String nickname) {
        Map<String, Object> account = new LinkedHashMap<>();
        account.put("id", id);
        account.put("owner", owner);
        account.put("pan", pan);
        account.put("nickname", nickname);
        account.put("role", "customer");
        account.put("dailyLimit", 50_000);
        return account;
    }

    private boolean secure() {
        return mode == Mode.SECURE;
    }

    private void handle(HttpExchange ex) throws IOException {
        try {
            String method = ex.getRequestMethod();
            String path = ex.getRequestURI().getPath();
            String user = Tokens.verify(bearer(ex), Instant.now());
            if (user == null && (secure() || ex.getRequestHeaders().getFirst("Authorization") == null)) {
                ex.getResponseHeaders().add("WWW-Authenticate", "Bearer");
                send(ex, 401, Map.of("error", "authentication required"));
                return;
            }
            if (user == null) {
                // The vulnerable build accepts any token it cannot verify, as long as one is sent.
                user = "alice";
            }
            if (path.matches("/api/accounts/[\\w-]+") && "GET".equals(method)) {
                getAccount(ex, user, path.substring(path.lastIndexOf('/') + 1));
            } else if (path.matches("/api/accounts/[\\w-]+") && "PATCH".equals(method)) {
                patchAccount(ex, user, path.substring(path.lastIndexOf('/') + 1));
            } else if ("/api/payments".equals(path) && "POST".equals(method)) {
                createPayment(ex, user);
            } else {
                send(ex, 404, Map.of("error", "not found"));
            }
        } catch (Exception e) {
            if (secure()) {
                send(ex, 400, Map.of("error", "bad request"));
            } else {
                // The vulnerable build leaks internals: exception class, message and stack frames.
                StringBuilder trace = new StringBuilder(e.toString());
                for (StackTraceElement frame : e.getStackTrace()) {
                    trace.append("\n\tat ").append(frame);
                }
                send(ex, 500, Map.of("error", trace.toString()));
            }
        }
    }

    private void getAccount(HttpExchange ex, String user, String id) throws IOException {
        Map<String, Object> account = accounts.get(id);
        if (account == null || (secure() && !user.equals(account.get("owner")))) {
            // 404 rather than 403 for someone else's account, so ids cannot be probed.
            send(ex, 404, Map.of("error", "account not found"));
            return;
        }
        Map<String, Object> view = new LinkedHashMap<>(account);
        if (secure()) {
            String pan = (String) view.get("pan");
            view.put("pan", pan.substring(0, 6) + "******" + pan.substring(pan.length() - 4));
        }
        send(ex, 200, view);
    }

    @SuppressWarnings("unchecked")
    private void patchAccount(HttpExchange ex, String user, String id) throws IOException {
        Map<String, Object> account = accounts.get(id);
        if (account == null || !user.equals(account.get("owner"))) {
            send(ex, 404, Map.of("error", "account not found"));
            return;
        }
        Map<String, Object> changes = JSON.readValue(ex.getRequestBody(), Map.class);
        if (secure()) {
            // An allow-list of what a customer may change.
            Object nickname = changes.get("nickname");
            if (!(nickname instanceof String text) || text.isBlank() || text.length() > 40) {
                send(ex, 422, Map.of("error", "nickname must be 1 to 40 characters"));
                return;
            }
            account.put("nickname", text);
        } else {
            account.putAll(changes);
        }
        Map<String, Object> view = new LinkedHashMap<>(account);
        view.remove("pan");
        send(ex, 200, view);
    }

    @SuppressWarnings("unchecked")
    private void createPayment(HttpExchange ex, String user) throws IOException {
        int count = paymentsPerUser.computeIfAbsent(user, u -> new AtomicInteger()).incrementAndGet();
        if (secure() && count > RATE_LIMIT_PER_MINUTE) {
            ex.getResponseHeaders().add("Retry-After", "60");
            send(ex, 429, Map.of("error", "too many requests"));
            return;
        }
        Map<String, Object> body = JSON.readValue(ex.getRequestBody(), Map.class);
        Object amount = body.get("amountMinor");
        Object reference = body.get("reference");
        boolean validAmount = amount instanceof Integer n && n > 0 && n <= 1_00_000_00;
        boolean validReference = reference instanceof String r && r.matches("[A-Za-z0-9-]{1,35}");
        if (secure() && (!validAmount || !validReference)) {
            send(ex, 422, Map.of("error", "amountMinor must be 1 to 10000000 and reference 1 to 35 letters, digits or dashes"));
            return;
        }
        // The vulnerable build does arithmetic on whatever arrived.
        long minor = ((Number) amount).longValue();
        send(ex, 201, Map.of("id", "pay-" + count, "amountMinor", minor, "reference", String.valueOf(reference)));
    }

    private static String bearer(HttpExchange ex) {
        String header = ex.getRequestHeaders().getFirst("Authorization");
        return header != null && header.startsWith("Bearer ") ? header.substring(7) : null;
    }

    private void send(HttpExchange ex, int status, Object body) throws IOException {
        byte[] bytes = JSON.writeValueAsBytes(body);
        var headers = ex.getResponseHeaders();
        headers.set("Content-Type", "application/json");
        if (secure()) {
            headers.set("X-Content-Type-Options", "nosniff");
            headers.set("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
            headers.set("Cache-Control", "no-store");
            headers.set("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'");
        } else {
            headers.set("Server", "CardApi/1.4.2 (Jetty 9.4.18)");
            headers.set("Access-Control-Allow-Origin", "*");
            headers.set("Access-Control-Allow-Credentials", "true");
        }
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
