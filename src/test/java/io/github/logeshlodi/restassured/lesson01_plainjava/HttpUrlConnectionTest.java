package io.github.logeshlodi.restassured.lesson01_plainjava;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import org.testng.annotations.Test;

import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Lesson 1: calling an API with nothing but the JDK ({@code java.net.HttpURLConnection}).
 *
 * <p>This is how Java did HTTP before any library. It is verbose on purpose: seeing every step
 * (open, set method, write body, read status, read body) explains what Rest Assured does for you.
 *
 * <p>Lesson 1 continues in {@link JavaHttpClientTest} with the JDK's modern client.
 *
 * <p>What changed in the 2026 update, and why (it was {@code UsingJavaNet.HttpUrlConnectionExample}):
 * <ul>
 *   <li>The examples call the local json-server copy instead of dummy.restapiexample.com,
 *       which is offline. json-server uses REST-style URLs ({@code PUT /users/2}) instead of
 *       {@code /update/2}.</li>
 *   <li>{@code new URL(String)} is deprecated since Java 20; {@code URI.create(..).toURL()}
 *       replaces it.</li>
 *   <li>Streams are closed with try-with-resources, text is read as UTF-8, and
 *       {@code StringBuilder} replaces the older, synchronised {@code StringBuffer}.</li>
 *   <li>Each method returns the status and body, and the tests assert on them instead of
 *       only printing, so a broken example fails the build.</li>
 * </ul>
 *
 * <p>The same four calls against a live public API (JSONPlaceholder, in place of the suspended
 * dummy.restapiexample.com) are in {@code io.github.logeshlodi.restassured.lesson10_live.HttpUrlConnectionLiveTest}:
 * {@code ./mvnw verify -Plive}.
 */
public class HttpUrlConnectionTest extends LocalApiTest {

    /** Status code and body of one call. A record is a short immutable data class (Java 16+). */
    public record Result(int statusCode, String message, String body) {
    }

    public Result getRequestMethod() throws IOException {
        HttpURLConnection connection = open("/users", "GET");
        connection.connect();
        return readResult(connection);
    }

    public Result postRequestMethod() throws IOException {
        HttpURLConnection connection = open("/users", "POST");
        writeJson(connection, "{\"name\":\"Logesh\",\"job\":\"QA Engineer\"}");
        return readResult(connection);
    }

    public Result putRequestMethod() throws IOException {
        HttpURLConnection connection = open("/users/5", "PUT");
        writeJson(connection, "{\"name\":\"Logeshlodi\",\"job\":\"SDET\"}");
        return readResult(connection);
    }

    public Result deleteRequestMethod() throws IOException {
        HttpURLConnection connection = open("/users/5", "DELETE");
        return readResult(connection);
    }

    @Test(priority = 1)
    public void getReturnsAllUsers() throws IOException {
        Result result = getRequestMethod();
        System.out.println("Status Code is : " + result.statusCode());
        System.out.println("Response Message is : " + result.message());
        System.out.println(result.body());

        assertEquals(result.statusCode(), 200);
        assertTrue(result.body().contains("Ada Lovelace"), result.body());
    }

    @Test(priority = 2)
    public void postCreatesAUser() throws IOException {
        Result result = postRequestMethod();
        assertEquals(result.statusCode(), 201);
        assertTrue(result.body().contains("Logesh"), result.body());
    }

    @Test(priority = 3)
    public void putReplacesAUser() throws IOException {
        Result result = putRequestMethod();
        assertEquals(result.statusCode(), 200);
        assertTrue(result.body().contains("Logeshlodi"), result.body());
    }

    @Test(priority = 4)
    public void deleteRemovesAUser() throws IOException {
        Result result = deleteRequestMethod();
        assertEquals(result.statusCode(), 200);
    }

    private HttpURLConnection open(String path, String method) throws IOException {
        return openUrl(baseUrl + path, method);
    }

    /**
     * Opens a connection to a full address. Public and static so the live version of this lesson
     * ({@code io.github.logeshlodi.restassured.lesson10_live.HttpUrlConnectionLiveTest}) makes its calls the same way.
     */
    public static HttpURLConnection openUrl(String url, String method) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
        connection.setRequestMethod(method);
        // Without timeouts a hung server blocks the test run forever.
        connection.setConnectTimeout(5_000);
        connection.setReadTimeout(10_000);
        return connection;
    }

    public static void writeJson(HttpURLConnection connection, String jsonBody) throws IOException {
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setDoOutput(true);
        try (OutputStream outputStream = connection.getOutputStream()) {
            outputStream.write(jsonBody.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static Result readResult(HttpURLConnection connection) throws IOException {
        int statusCode = connection.getResponseCode();
        String message = connection.getResponseMessage();
        // For 4xx and 5xx answers the body is on the error stream, not the input stream.
        InputStream stream = statusCode >= 400 ? connection.getErrorStream() : connection.getInputStream();
        StringBuilder body = new StringBuilder();
        if (stream != null) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    body.append(line).append('\n');
                }
            }
        }
        connection.disconnect();
        return new Result(statusCode, message, body.toString());
    }
}
