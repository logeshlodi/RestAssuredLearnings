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
 * {@code main} method that runs them. Each method also checks the status code and throws
 * {@link IllegalStateException} on a wrong one, so the program stops with an error instead of
 * printing a failure and carrying on.
 *
 * <p>How it differs from {@link lesson02_unirest.UnirestTest}: that class is a TestNG test with
 * assertions and runs in {@code ./mvnw verify}. This one is a program you run by hand from the
 * IDE ("Run as Java Application"). {@link UnirestHttpRequestExampleTest} runs its {@code main}
 * in {@code ./mvnw verify}, so CI proves it works, against the built-in json-server copy and, in
 * the "real json-server" CI job, against json-server 0.17.4. Changes from the laptop copy:
 * <ul>
 *   <li>dummy.restapiexample.com is offline, so the calls go to the built-in json-server copy
 *       (started here), or to a real json-server with {@code -Dapi.base.url=http://127.0.0.1:3000}.</li>
 *   <li>POST and PUT send {@code Content-Type: application/json}; without it json-server ignores the body.</li>
 *   <li>No {@code throws UnirestException}: Unirest 4 errors are unchecked.</li>
 *   <li>{@code Unirest.shutDown()} in a {@code finally} block frees the shared client's threads.</li>
 *   <li>Each call checks its status code (200, 201, 200, 200).</li>
 *   <li>PUT and DELETE go to the user that POST just created (user 6 until a POST has run), so
 *       the program can run more than once against the same server.</li>
 * </ul>
 */
public class UnirestHttpRequestExample {

    private final String baseUrl;

    /** The user PUT and DELETE work on: 6, as in the laptop version, until POST creates one. */
    private String userId = "6";

    public UnirestHttpRequestExample(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public void getRequestMethod() {
        HttpResponse<JsonNode> jsonResponse = Unirest.get(baseUrl + "/users").asJson();
        print(jsonResponse);
        expectStatus("GET /users", jsonResponse, 200);
    }

    public void postRequestMethod() {
        HttpResponse<JsonNode> jsonResponse = Unirest.post(baseUrl + "/users")
                .header("Content-Type", "application/json")
                .body("{\"name\":\"Logesh\",\"salary\":\"85000\",\"age\":\"23\"}")
                .asJson();
        print(jsonResponse);
        expectStatus("POST /users", jsonResponse, 201);
        userId = String.valueOf(jsonResponse.getBody().getObject().get("id"));
    }

    public void putRequestMethod() {
        HttpResponse<JsonNode> jsonResponse = Unirest.put(baseUrl + "/users/" + userId)
                .header("Content-Type", "application/json")
                .body("{\"name\":\"Logeshlodi\",\"salary\":\"85000\",\"age\":\"25\"}")
                .asJson();
        print(jsonResponse);
        expectStatus("PUT /users/" + userId, jsonResponse, 200);
    }

    public void deleteRequestMethod() {
        HttpResponse<JsonNode> jsonResponse = Unirest.delete(baseUrl + "/users/" + userId).asJson();
        print(jsonResponse);
        expectStatus("DELETE /users/" + userId, jsonResponse, 200);
    }

    private static void expectStatus(String call, HttpResponse<JsonNode> jsonResponse, int expected) {
        if (jsonResponse.getStatus() != expected) {
            throw new IllegalStateException(call + ": expected status " + expected + " but got "
                    + jsonResponse.getStatus() + " " + jsonResponse.getStatusText());
        }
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
