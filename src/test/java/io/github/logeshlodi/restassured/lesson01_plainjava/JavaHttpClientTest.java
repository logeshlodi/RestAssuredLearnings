package io.github.logeshlodi.restassured.lesson01_plainjava;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

import org.testng.annotations.Test;

import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Lesson 1, part 2: the JDK's modern HTTP client, {@link HttpClient} (Java 11+). New in 2026.
 *
 * <p>Compare it with {@link HttpUrlConnectionTest}. The modern client is immutable and
 * thread-safe (build one, share it), has timeouts as {@link Duration}s, supports HTTP/2, and
 * can send requests asynchronously. Rest Assured 7 and Unirest 4 are both built on top of it.
 *
 * <p>Enterprise note: for test code a library such as Rest Assured is still the better choice,
 * because it adds assertions, logging and JSON handling. Knowing the plain client helps when you
 * write a small tool, a health check, or code with no extra dependencies allowed.
 *
 * <p>Live version (2026-12-27): {@code io.github.logeshlodi.restassured.lesson10_live.JavaHttpClientLiveTest} makes the same calls against a
 * free public practice API, with {@code ./mvnw verify -Plive}.
 */
public class JavaHttpClientTest extends LocalApiTest {

    /** One client for the whole class: creating one per request wastes threads and connections. */
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Test(priority = 1)
    public void getWithTheModernClient() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/users/1"))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println(response.statusCode() + " " + response.body());
        assertEquals(response.statusCode(), 200);
        assertTrue(response.body().contains("Ada Lovelace"), response.body());
        assertTrue(response.headers().firstValue("Content-Type").orElse("").startsWith("application/json"));
    }

    @Test(priority = 2)
    public void postWithTheModernClient() throws IOException, InterruptedException {
        // A text block (Java 15+) keeps JSON readable without escaping every quote.
        String json = """
                {"name": "Logesh", "job": "QA Engineer"}
                """;
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/users"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(response.statusCode(), 201);
        assertTrue(response.body().contains("QA Engineer"), response.body());
    }

    @Test(priority = 3)
    public void sendAsynchronously() {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/posts/1")).build();

        // sendAsync returns at once; the response arrives later in a CompletableFuture.
        // Several requests can be in flight at the same time this way.
        CompletableFuture<Integer> status = client
                .sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::statusCode);

        assertEquals(status.join(), Integer.valueOf(200));
    }
}
