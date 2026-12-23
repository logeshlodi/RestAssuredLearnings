package lesson02_unirest.classic;

import kong.unirest.core.HttpResponse;
import kong.unirest.core.JsonNode;
import kong.unirest.core.Unirest;
import support.LocalApiTest;
import support.LocalJsonServer;

/**
 * Lesson 2, second approach: the original Unirest example as a plain {@code main} program.
 *
 * <p>This is the laptop version of {@code UsingUnirestHTTPClient.UnirestHttpRequestExample}
 * (laptop-files branch), where the imports had already been moved from
 * {@code com.mashape.unirest} to Kong's Unirest 4 ({@code kong.unirest.core}). It keeps the
 * original shape: four methods that call the API and print the status and body, and a
 * {@code main} method that picks which ones to run. There are no assertions.
 *
 * <p>How it differs from {@link lesson02_unirest.UnirestTest}: that class is a TestNG test with
 * assertions and runs in {@code ./mvnw verify}. This one is a program you run by hand from the
 * IDE ("Run as Java Application"); its name does not end in {@code Test}, so Maven compiles it
 * but never runs it. Changes from the laptop copy:
 * <ul>
 *   <li>dummy.restapiexample.com is offline, so the calls go to the built-in json-server copy
 *       (started here), or to a real json-server with {@code -Dapi.base.url=http://127.0.0.1:3000}.</li>
 *   <li>POST and PUT send {@code Content-Type: application/json}; without it json-server ignores the body.</li>
 *   <li>No {@code throws UnirestException}: Unirest 4 errors are unchecked.</li>
 *   <li>{@code Unirest.shutDown()} in a {@code finally} block frees the shared client's threads.</li>
 * </ul>
 */
public class UnirestHttpRequestExample {

    private final String baseUrl;

    public UnirestHttpRequestExample(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public void getRequestMethod() {
        HttpResponse<JsonNode> jsonResponse = Unirest.get(baseUrl + "/users").asJson();
        print(jsonResponse);
    }

    public void postRequestMethod() {
        HttpResponse<JsonNode> jsonResponse = Unirest.post(baseUrl + "/users")
                .header("Content-Type", "application/json")
                .body("{\"name\":\"Logesh\",\"salary\":\"85000\",\"age\":\"23\"}")
                .asJson();
        print(jsonResponse);
    }

    public void putRequestMethod() {
        HttpResponse<JsonNode> jsonResponse = Unirest.put(baseUrl + "/users/6")
                .header("Content-Type", "application/json")
                .body("{\"name\":\"Logeshlodi\",\"salary\":\"85000\",\"age\":\"25\"}")
                .asJson();
        print(jsonResponse);
    }

    public void deleteRequestMethod() {
        HttpResponse<JsonNode> jsonResponse = Unirest.delete(baseUrl + "/users/6").asJson();
        print(jsonResponse);
    }

    private static void print(HttpResponse<JsonNode> jsonResponse) {
        System.out.println("Status Code : " + jsonResponse.getStatus());
        System.out.println("Status Message : " + jsonResponse.getStatusText());
        System.out.println("Response Body : " + jsonResponse.getBody());
    }

    public static void main(String[] args) {
        String external = System.getProperty(LocalApiTest.BASE_URL_PROPERTY, "").trim();
        LocalJsonServer server = external.isEmpty() ? LocalJsonServer.startWithDefaultData() : null;
        try {
            String baseUrl = server != null ? server.baseUrl() : external.replaceAll("/+$", "");
            UnirestHttpRequestExample connection = new UnirestHttpRequestExample(baseUrl);
            connection.getRequestMethod();
            connection.postRequestMethod();
            connection.putRequestMethod();
            connection.deleteRequestMethod();
        } finally {
            Unirest.shutDown();
            if (server != null) {
                server.close();
            }
        }
    }
}
