package io.github.logeshlodi.restassured.lesson12_oauth_graphql;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * A small practice API for lesson 12: an OAuth 2 token service, a book shop behind it, and a tiny GraphQL
 * endpoint. It knows only the few GraphQL queries the lesson sends; a real server parses any query.
 */
final class ShopServer implements AutoCloseable {

    static final String CLIENT_ID = "lesson-client";
    static final String CLIENT_SECRET = "practice-only";

    private record Token(String scope, Instant expires) {
    }

    private static final ObjectMapper JSON = new ObjectMapper();
    private final Map<String, Token> tokens = new ConcurrentHashMap<>();
    private final Map<String, String> codes = new ConcurrentHashMap<>();
    private final Map<String, String> books = new ConcurrentHashMap<>();
    private final HttpServer server;

    ShopServer() throws IOException {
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

    /** Makes every token too old, so a test can see what happens without waiting. */
    void expireTokens() {
        tokens.replaceAll((value, token) -> new Token(token.scope(), Instant.EPOCH));
    }

    private void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        try (exchange) {
            if (path.equals("/oauth/authorize")) {
                authorize(exchange);
            } else if (path.equals("/oauth/token")) {
                token(exchange);
            } else if (path.equals("/graphql")) {
                graphql(exchange);
            } else if (path.equals("/courses") && allowed(exchange, "read")) {
                send(exchange, 200, COURSES);
            } else if (path.equals("/books") && method.equals("POST") && allowed(exchange, "write")) {
                addBook(exchange);
            } else if (path.startsWith("/books/") && allowed(exchange, method.equals("DELETE") ? "write" : "read")) {
                oneBook(exchange, method, path.substring("/books/".length()));
            } else if (exchange.getResponseCode() == -1) {
                send(exchange, 404, "{\"error\":\"not found\"}");
            }
        }
    }

    /** Step 1 of the authorization-code flow. A real server shows a login page first; here the user has agreed. */
    private void authorize(HttpExchange exchange) throws IOException {
        Map<String, String> query = parse(exchange.getRequestURI().getRawQuery());
        String code = UUID.randomUUID().toString();
        codes.put(code, query.getOrDefault("scope", "read"));
        exchange.getResponseHeaders().set("Location", query.get("redirect_uri") + "?code=" + code
                + "&state=" + URLEncoder.encode(query.getOrDefault("state", ""), StandardCharsets.UTF_8));
        exchange.sendResponseHeaders(302, -1);
    }

    private void token(HttpExchange exchange) throws IOException {
        Map<String, String> form = parse(text(exchange));
        if (!CLIENT_ID.equals(form.get("client_id")) || !CLIENT_SECRET.equals(form.get("client_secret"))) {
            send(exchange, 401, "{\"error\":\"invalid_client\"}");
            return;
        }
        String scope = switch (form.getOrDefault("grant_type", "")) {
            case "client_credentials" -> form.getOrDefault("scope", "read");
            // remove: a code works once only.
            case "authorization_code" -> codes.remove(form.getOrDefault("code", ""));
            default -> null;
        };
        if (scope == null) {
            send(exchange, 400, "{\"error\":\"invalid_grant\"}");
            return;
        }
        String value = UUID.randomUUID().toString();
        tokens.put(value, new Token(scope, Instant.now().plus(Duration.ofMinutes(5))));
        send(exchange, 200, "{\"access_token\":\"" + value + "\",\"token_type\":\"Bearer\",\"expires_in\":300,\"scope\":\""
                + scope + "\"}");
    }

    /** 401: we do not know you. 403: we know you, but your token may not do this. */
    private boolean allowed(HttpExchange exchange, String scope) throws IOException {
        String header = exchange.getRequestHeaders().getFirst("Authorization");
        Token token = header != null && header.startsWith("Bearer ") ? tokens.get(header.substring(7)) : null;
        if (token == null || token.expires().isBefore(Instant.now())) {
            send(exchange, 401, "{\"error\":\"invalid_token\"}");
            return false;
        }
        if (!token.scope().contains(scope)) {
            send(exchange, 403, "{\"error\":\"insufficient_scope\"}");
            return false;
        }
        return true;
    }

    private void addBook(HttpExchange exchange) throws IOException {
        String body = text(exchange);
        JsonNode book = JSON.readTree(body);
        String id = book.path("isbn").asText() + book.path("aisle").asText();
        if (books.putIfAbsent(id, body) != null) {
            send(exchange, 409, "{\"error\":\"book exists\"}");
            return;
        }
        send(exchange, 201, "{\"id\":\"" + id + "\"}");
    }

    private void oneBook(HttpExchange exchange, String method, String id) throws IOException {
        String book = method.equals("DELETE") ? books.remove(id) : books.get(id);
        if (book == null) {
            send(exchange, 404, "{\"error\":\"no such book\"}");
        } else {
            send(exchange, 200, book);
        }
    }

    private void graphql(HttpExchange exchange) throws IOException {
        JsonNode request = JSON.readTree(text(exchange));
        String query = request.path("query").asText();
        String name = request.path("variables").path("name").asText();
        if (query.contains("addAuthor")) {
            send(exchange, 200, "{\"data\":{\"addAuthor\":{\"id\":3,\"name\":" + JSON.writeValueAsString(name) + "}}}");
        } else if (query.contains("author(") && name.equals("Asha Rao")) {
            // Only the fields that were asked for come back.
            String email = query.contains("email") ? ",\"email\":\"asha@example.test\"" : "";
            send(exchange, 200, "{\"data\":{\"author\":{\"name\":\"Asha Rao\"" + email
                    + ",\"books\":[{\"title\":\"Testing APIs\",\"pages\":210},{\"title\":\"Clean Waits\",\"pages\":95}]}}}");
        } else if (query.contains("author(")) {
            send(exchange, 200, "{\"data\":{\"author\":null}}");
        } else {
            send(exchange, 200, "{\"errors\":[{\"message\":\"Cannot query this field\"}]}");
        }
    }

    private static String text(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private static Map<String, String> parse(String pairs) {
        Map<String, String> values = new LinkedHashMap<>();
        for (String pair : pairs == null ? new String[0] : pairs.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                values.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8), URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
            }
        }
        return values;
    }

    private static void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }

    private static final String COURSES = """
            {
              "school": "Practice Academy",
              "total": 1160,
              "tracks": {
                "web": [ {"title": "Selenium", "price": 50, "sold": 6}, {"title": "Cypress", "price": 40, "sold": 4} ],
                "api": [ {"title": "Rest Assured", "price": 45, "sold": 10}, {"title": "SoapUI", "price": 25, "sold": 10} ]
              }
            }""";
}
