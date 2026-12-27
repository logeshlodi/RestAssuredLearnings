package io.github.logeshlodi.restassured.support;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * A tiny copy of <a href="https://github.com/typicode/json-server">json-server</a> 0.17 that
 * runs inside the test JVM.
 *
 * <p><b>Why it exists.</b> The original examples needed a json-server started by hand on port
 * 3000, and the rest called public demo sites, one of which (dummy.restapiexample.com) is now
 * offline. With this class every example runs offline, on any machine and in CI, with fresh
 * data for every test class.
 *
 * <p><b>What it copies from json-server</b>, so the same tests also pass against the real one:
 * <ul>
 *   <li>{@code GET /friends} lists a collection; {@code ?firstname=Raghubir} filters it.</li>
 *   <li>{@code GET /friends/1} returns one item, or 404 with {@code {}}.</li>
 *   <li>{@code POST} returns 201 and the stored item, adding a numeric id when none (or null) is sent.
 *       A duplicate id is refused with 500, as json-server does.</li>
 *   <li>{@code PUT} replaces, {@code PATCH} merges, {@code DELETE} removes; all return 200.</li>
 *   <li>A body is only read when the request says {@code Content-Type: application/json}.
 *       Without it the body is ignored, exactly like json-server, which is a classic bug.</li>
 *   <li>A key whose value is an object (such as {@code /lotto}) is a single resource.</li>
 * </ul>
 *
 * <p><b>Enterprise note.</b> Teams use a mocking tool such as WireMock for this. A hand-written
 * server is kept here because it shows what a mock server does underneath.
 * RestAssuredFramework_Project covers WireMock.
 */
public final class LocalJsonServer implements AutoCloseable {

    private final JSONObject database;
    private HttpServer server;

    private LocalJsonServer(JSONObject database) {
        this.database = database;
    }

    /** Starts a server seeded with a fresh copy of {@code src/test/resources/db.json}. */
    public static LocalJsonServer startWithDefaultData() {
        try (InputStream seed = LocalJsonServer.class.getResourceAsStream("/db.json")) {
            if (seed == null) {
                throw new IllegalStateException("db.json is missing from src/test/resources");
            }
            JSONObject database = new JSONObject(new String(seed.readAllBytes(), StandardCharsets.UTF_8));
            LocalJsonServer jsonServer = new LocalJsonServer(database);
            jsonServer.start();
            return jsonServer;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void start() throws IOException {
        // Port 0 lets the operating system pick a free port, so two runs never clash.
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", this::handle);
        server.start();
    }

    /** For example {@code http://127.0.0.1:53124}. */
    public String baseUrl() {
        InetSocketAddress address = server.getAddress();
        return "http://" + address.getHostString() + ":" + address.getPort();
    }

    @Override
    public void close() {
        if (server != null) {
            server.stop(0);
        }
    }

    private synchronized void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            URI uri = exchange.getRequestURI();
            String[] parts = uri.getPath().replaceAll("^/+|/+$", "").split("/");
            String resource = parts[0];
            String id = parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : null;

            if (resource.isEmpty() || !database.has(resource) || parts.length > 2) {
                send(exchange, 404, "{}");
                return;
            }
            Object value = database.get(resource);
            String method = exchange.getRequestMethod();

            if (value instanceof JSONArray items) {
                handleCollection(exchange, method, items, id, uri.getRawQuery());
            } else {
                handleSingular(exchange, method, resource, (JSONObject) value, id);
            }
        } catch (JSONException e) {
            send(exchange, 400, new JSONObject().put("error", e.getMessage()).toString());
        }
    }

    private void handleCollection(HttpExchange exchange, String method, JSONArray items, String id, String query)
            throws IOException {
        int index = id == null ? -1 : indexOf(items, id);
        switch (method) {
            case "GET" -> {
                if (id == null) {
                    send(exchange, 200, filter(items, query).toString(2));
                } else if (index < 0) {
                    send(exchange, 404, "{}");
                } else {
                    send(exchange, 200, items.getJSONObject(index).toString(2));
                }
            }
            case "POST" -> {
                if (id != null) {
                    send(exchange, 404, "{}");
                    return;
                }
                JSONObject item = readBody(exchange);
                if (item.isNull("id") || String.valueOf(item.get("id")).isEmpty()) {
                    // No id, or "id": null as a POJO sends it: the server picks the next number.
                    item.put("id", nextId(items));
                } else if (indexOf(items, String.valueOf(item.get("id"))) >= 0) {
                    send(exchange, 500, new JSONObject().put("error", "Insert failed, duplicate id").toString());
                    return;
                }
                items.put(item);
                send(exchange, 201, item.toString(2));
            }
            case "PUT", "PATCH" -> {
                if (index < 0) {
                    send(exchange, 404, "{}");
                    return;
                }
                JSONObject changes = readBody(exchange);
                JSONObject item = "PUT".equals(method) ? new JSONObject() : items.getJSONObject(index);
                for (String key : changes.keySet()) {
                    item.put(key, changes.get(key));
                }
                // The id in the URL always wins, so an update can never move an item.
                item.put("id", items.getJSONObject(index).get("id"));
                items.put(index, item);
                send(exchange, 200, item.toString(2));
            }
            case "DELETE" -> {
                if (index < 0) {
                    send(exchange, 404, "{}");
                    return;
                }
                items.remove(index);
                send(exchange, 200, "{}");
            }
            default -> send(exchange, 405, "{}");
        }
    }

    private void handleSingular(HttpExchange exchange, String method, String resource, JSONObject value, String id)
            throws IOException {
        if (id != null) {
            send(exchange, 404, "{}");
            return;
        }
        switch (method) {
            case "GET" -> send(exchange, 200, value.toString(2));
            case "PUT", "POST" -> {
                JSONObject replacement = readBody(exchange);
                database.put(resource, replacement);
                send(exchange, 200, replacement.toString(2));
            }
            case "PATCH" -> {
                JSONObject changes = readBody(exchange);
                for (String key : changes.keySet()) {
                    value.put(key, changes.get(key));
                }
                send(exchange, 200, value.toString(2));
            }
            default -> send(exchange, 405, "{}");
        }
    }

    /** json-server keeps items whose fields equal every query parameter, such as {@code ?firstname=Raghubir}. */
    private static JSONArray filter(JSONArray items, String rawQuery) {
        Map<String, String> wanted = new LinkedHashMap<>();
        if (rawQuery != null) {
            for (String pair : rawQuery.split("&")) {
                String[] keyValue = pair.split("=", 2);
                if (keyValue.length == 2) {
                    wanted.put(URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8),
                            URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8));
                }
            }
        }
        JSONArray result = new JSONArray();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            boolean matches = wanted.entrySet().stream()
                    .allMatch(entry -> item.has(entry.getKey())
                            && String.valueOf(item.get(entry.getKey())).equals(entry.getValue()));
            if (matches) {
                result.put(item);
            }
        }
        return result;
    }

    private static int indexOf(JSONArray items, String id) {
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            if (item.has("id") && String.valueOf(item.get("id")).equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private static long nextId(JSONArray items) {
        long highestId = 0;
        for (int i = 0; i < items.length(); i++) {
            Object id = items.getJSONObject(i).opt("id");
            if (id instanceof Number number) {
                highestId = Math.max(highestId, number.longValue());
            } else if (id instanceof String text && text.matches("\\d+")) {
                highestId = Math.max(highestId, Long.parseLong(text));
            }
        }
        return highestId + 1;
    }

    private static JSONObject readBody(HttpExchange exchange) throws IOException {
        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        if (contentType == null || !contentType.toLowerCase().startsWith("application/json") || body.isBlank()) {
            return new JSONObject();
        }
        return new JSONObject(body);
    }

    private static void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
