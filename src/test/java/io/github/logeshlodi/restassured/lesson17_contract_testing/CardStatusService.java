package io.github.logeshlodi.restassured.lesson17_contract_testing;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * The provider: the card-status service another team owns, on a free local port. It returns more
 * fields than the wallet uses (network, issuedAt); the contract only pins the ones the wallet reads,
 * so the provider stays free to add fields.
 */
public final class CardStatusService implements AutoCloseable {

    private static final ObjectMapper JSON = new ObjectMapper();

    private final HttpServer server;
    private final Map<String, Map<String, Object>> cards = new ConcurrentHashMap<>();

    public CardStatusService() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/cards/", this::handle);
        server.start();
    }

    public int port() {
        return server.getAddress().getPort();
    }

    /** Test data set by the provider states of the contract. */
    public void addCard(String cardId, String status, String lastFour) {
        Map<String, Object> card = new LinkedHashMap<>();
        card.put("cardId", cardId);
        card.put("status", status);
        card.put("lastFour", lastFour);
        card.put("network", "VISA");
        card.put("issuedAt", "2026-01-15");
        cards.put(cardId, card);
    }

    public void clear() {
        cards.clear();
    }

    private void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String[] parts = path.split("/");
        if (!"GET".equals(ex.getRequestMethod()) || parts.length != 4 || !"status".equals(parts[3])) {
            send(ex, 404, Map.of("error", "not found"));
            return;
        }
        Map<String, Object> card = cards.get(parts[2]);
        if (card == null) {
            send(ex, 404, Map.of("error", "card not found"));
        } else {
            send(ex, 200, card);
        }
    }

    private static void send(HttpExchange ex, int status, Object body) throws IOException {
        byte[] bytes = JSON.writeValueAsBytes(body);
        ex.getResponseHeaders().set("Content-Type", "application/json");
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
