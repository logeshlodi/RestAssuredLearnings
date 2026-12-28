package io.github.logeshlodi.restassured.lesson11_beyond_json;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * A small practice API for lesson 11, built on the JDK's own HTTP server, with the kinds of endpoint
 * that are not plain JSON: a form login that sets a cookie, Basic authentication, a multipart upload,
 * a file download, an XML response and a SOAP service. All data is made up.
 */
final class PracticeServer implements AutoCloseable {

    static final String USER = "asha";
    static final String PASSWORD = "practice-only";

    private static final Pattern SOAP_FROM = Pattern.compile("<cur:From>([A-Z]{3})</cur:From>");
    private static final Pattern SOAP_TO = Pattern.compile("<cur:To>([A-Z]{3})</cur:To>");
    private static final Map<String, String> RATES_TO_INR = Map.of("USD", "83.10", "EUR", "90.25", "GBP", "105.40");

    private final Map<String, String> sessions = new ConcurrentHashMap<>();
    private final HttpServer server;

    PracticeServer() throws IOException {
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
        String route = exchange.getRequestMethod() + " " + exchange.getRequestURI().getPath();
        try (exchange) {
            switch (route) {
                case "POST /login" -> login(exchange);
                case "GET /account" -> account(exchange);
                case "GET /basic/statement" -> basicStatement(exchange);
                case "POST /documents" -> upload(exchange);
                case "GET /downloads/statement.csv" -> send(exchange, 200, "text/csv",
                        "date,description,amount\n2026-12-01,Coffee,-3.50\n2026-12-02,Salary,2500.00\n",
                        Map.of("Content-Disposition", "attachment; filename=\"statement.csv\""));
                case "GET /orders.xml" -> send(exchange, 200, "application/xml", ordersXml(), Map.of());
                case "POST /soap/currency" -> soap(exchange);
                case "GET /slow" -> slow(exchange);
                default -> send(exchange, 404, "application/json", "{\"error\":\"not found\"}", Map.of());
            }
        }
    }

    private void login(HttpExchange exchange) throws IOException {
        String type = exchange.getRequestHeaders().getFirst("Content-Type");
        if (type == null || !type.startsWith("application/x-www-form-urlencoded")) {
            send(exchange, 415, "application/json", "{\"error\":\"send a form\"}", Map.of());
            return;
        }
        Map<String, String> form = parseForm(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        if (!USER.equals(form.get("username")) || !PASSWORD.equals(form.get("password"))) {
            send(exchange, 401, "application/json", "{\"error\":\"wrong username or password\"}", Map.of());
            return;
        }
        String session = UUID.randomUUID().toString();
        sessions.put(session, USER);
        send(exchange, 200, "application/json", "{\"user\":\"" + USER + "\"}",
                Map.of("Set-Cookie", "SESSION=" + session + "; Path=/; HttpOnly"));
    }

    private void account(HttpExchange exchange) throws IOException {
        String cookies = exchange.getRequestHeaders().getFirst("Cookie");
        String user = null;
        if (cookies != null) {
            for (String cookie : cookies.split(";\\s*")) {
                if (cookie.startsWith("SESSION=")) {
                    user = sessions.get(cookie.substring("SESSION=".length()));
                }
            }
        }
        if (user == null) {
            send(exchange, 401, "application/json", "{\"error\":\"log in first\"}", Map.of());
            return;
        }
        send(exchange, 200, "application/json", "{\"user\":\"" + user + "\",\"cards\":2}", Map.of());
    }

    private void basicStatement(HttpExchange exchange) throws IOException {
        String expected = "Basic " + Base64.getEncoder().encodeToString((USER + ":" + PASSWORD).getBytes(StandardCharsets.UTF_8));
        if (!expected.equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
            send(exchange, 401, "application/json", "{\"error\":\"unauthorized\"}",
                    Map.of("WWW-Authenticate", "Basic realm=\"practice\""));
            return;
        }
        send(exchange, 200, "application/json", "{\"balance\":\"2496.50\",\"currency\":\"INR\"}", Map.of());
    }

    /** Reads only the headers of each part: enough to show what the client sent, without a full parser. */
    private void upload(HttpExchange exchange) throws IOException {
        String type = exchange.getRequestHeaders().getFirst("Content-Type");
        if (type == null || !type.startsWith("multipart/form-data")) {
            send(exchange, 415, "application/json", "{\"error\":\"send multipart/form-data\"}", Map.of());
            return;
        }
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.ISO_8859_1);
        Matcher file = Pattern.compile("name=\"file\"; filename=\"([^\"]+)\"").matcher(body);
        Matcher note = Pattern.compile("name=\"note\"\\r\\n(?:[^\\r\\n]+\\r\\n)*\\r\\n([^\\r\\n]*)").matcher(body);
        if (!file.find()) {
            send(exchange, 400, "application/json", "{\"error\":\"no file part\"}", Map.of());
            return;
        }
        String noteText = note.find() ? note.group(1) : "";
        send(exchange, 201, "application/json",
                "{\"filename\":\"" + file.group(1) + "\",\"note\":\"" + noteText + "\",\"bytes\":" + body.length() + "}", Map.of());
    }

    private void soap(HttpExchange exchange) throws IOException {
        String envelope = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Matcher from = SOAP_FROM.matcher(envelope);
        Matcher to = SOAP_TO.matcher(envelope);
        String soapType = "text/xml; charset=utf-8";
        if (!from.find() || !to.find() || !"INR".equals(to.group(1)) || !RATES_TO_INR.containsKey(from.group(1))) {
            send(exchange, 500, soapType, """
                    <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
                      <soap:Body><soap:Fault><faultcode>soap:Client</faultcode>
                      <faultstring>Unknown currency pair</faultstring></soap:Fault></soap:Body>
                    </soap:Envelope>""", Map.of());
            return;
        }
        send(exchange, 200, soapType, """
                <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"
                               xmlns:cur="http://practice.example.test/currency">
                  <soap:Body>
                    <cur:RateResponse><cur:Rate>%s</cur:Rate></cur:RateResponse>
                  </soap:Body>
                </soap:Envelope>""".formatted(RATES_TO_INR.get(from.group(1))), Map.of());
    }

    /** Answers after two seconds, for the timeout example. */
    private void slow(HttpExchange exchange) throws IOException {
        try {
            Thread.sleep(2_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        send(exchange, 200, "application/json", "{\"slow\":true}", Map.of());
    }

    private static String ordersXml() {
        return """
                <orders customer="Asha Rao">
                  <order id="1001" status="SHIPPED"><item>Keyboard</item><amount currency="INR">1499.00</amount></order>
                  <order id="1002" status="PENDING"><item>Mouse</item><amount currency="INR">599.00</amount></order>
                  <order id="1003" status="SHIPPED"><item>Monitor</item><amount currency="INR">12999.00</amount></order>
                </orders>""";
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> form = new LinkedHashMap<>();
        for (String pair : body.split("&")) {
            int equals = pair.indexOf('=');
            if (equals > 0) {
                form.put(URLDecoder.decode(pair.substring(0, equals), StandardCharsets.UTF_8),
                        URLDecoder.decode(pair.substring(equals + 1), StandardCharsets.UTF_8));
            }
        }
        return form;
    }

    private static void send(HttpExchange exchange, int status, String type, String body, Map<String, String> headers)
            throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", type);
        headers.forEach((name, value) -> exchange.getResponseHeaders().set(name, value));
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
