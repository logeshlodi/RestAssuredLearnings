package io.github.logeshlodi.restassured.lesson02_unirest;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import kong.unirest.core.HttpResponse;
import kong.unirest.core.JsonNode;
import kong.unirest.core.Unirest;
import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Lesson 2: the same four calls with Unirest, a small HTTP client library.
 *
 * <p>Compare this class with {@code io.github.logeshlodi.restassured.lesson01_plainjava.HttpUrlConnectionTest}: one fluent line replaces the
 * open/write/read boilerplate. Rest Assured (lesson 3) goes further and adds assertions.
 *
 * <p>What changed in the 2026 update, and why (it was {@code UsingUnirestHTTPClient.UnirestHttpRequestExample}):
 * <ul>
 *   <li>{@code com.mashape.unirest} 1.4.9 had its last release in 2016 and pulls in old
 *       Apache HttpClient code. Its successor is Kong's Unirest 4 ({@code kong.unirest.core}),
 *       built on the JDK's own HTTP client. The API is almost the same.</li>
 *   <li>{@code UnirestException} no longer exists: errors are unchecked, so no
 *       {@code throws} clause is needed.</li>
 *   <li>The JSON body is sent with {@code Content-Type: application/json}. Without it
 *       json-server, like many real APIs, ignores the body.</li>
 *   <li>The calls go to the local json-server copy, because dummy.restapiexample.com is offline.</li>
 * </ul>
 *
 * <p>Live version (2026-12-27): {@code io.github.logeshlodi.restassured.lesson10_live.UnirestLiveTest} makes the same calls against a
 * free public practice API, with {@code ./mvnw verify -Plive}.
 */
public class UnirestTest extends LocalApiTest {

    public HttpResponse<JsonNode> getRequestMethod() {
        HttpResponse<JsonNode> jsonResponse = Unirest.get(baseUrl + "/users").asJson();
        print(jsonResponse);
        return jsonResponse;
    }

    public HttpResponse<JsonNode> postRequestMethod() {
        HttpResponse<JsonNode> jsonResponse = Unirest.post(baseUrl + "/users")
                .header("Content-Type", "application/json")
                .body("{\"name\":\"Logesh\",\"job\":\"QA Engineer\"}")
                .asJson();
        print(jsonResponse);
        return jsonResponse;
    }

    public HttpResponse<JsonNode> putRequestMethod() {
        HttpResponse<JsonNode> jsonResponse = Unirest.put(baseUrl + "/users/6")
                .header("Content-Type", "application/json")
                .body("{\"name\":\"Logeshlodi\",\"job\":\"SDET\"}")
                .asJson();
        print(jsonResponse);
        return jsonResponse;
    }

    public HttpResponse<JsonNode> deleteRequestMethod() {
        HttpResponse<JsonNode> jsonResponse = Unirest.delete(baseUrl + "/users/6").asJson();
        print(jsonResponse);
        return jsonResponse;
    }

    @Test(priority = 1)
    public void getReturnsAllUsers() {
        HttpResponse<JsonNode> response = getRequestMethod();
        assertEquals(response.getStatus(), 200);
        assertTrue(response.getBody().getArray().length() > 0);
    }

    @Test(priority = 2)
    public void postCreatesAUser() {
        HttpResponse<JsonNode> response = postRequestMethod();
        assertEquals(response.getStatus(), 201);
        assertEquals(response.getBody().getObject().getString("name"), "Logesh");
    }

    @Test(priority = 3)
    public void putReplacesAUser() {
        HttpResponse<JsonNode> response = putRequestMethod();
        assertEquals(response.getStatus(), 200);
        assertEquals(response.getBody().getObject().getString("job"), "SDET");
    }

    @Test(priority = 4)
    public void deleteRemovesAUser() {
        assertEquals(deleteRequestMethod().getStatus(), 200);
        // The user is gone, so a second GET answers 404.
        assertEquals(Unirest.get(baseUrl + "/users/6").asJson().getStatus(), 404);
    }

    @AfterClass(alwaysRun = true)
    public void shutDownUnirest() {
        // Unirest keeps one shared client; resetting it frees its threads and connections.
        Unirest.shutDown();
    }

    private static void print(HttpResponse<JsonNode> jsonResponse) {
        System.out.println("Status Code : " + jsonResponse.getStatus());
        System.out.println("Status Message : " + jsonResponse.getStatusText());
        System.out.println("Response Body : " + jsonResponse.getBody());
    }
}
