package io.github.logeshlodi.restassured.lesson10_live;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.testng.annotations.Test;

import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 1, part 2 on a live API: the JDK's {@link HttpClient} examples of
 * {@link io.github.logeshlodi.restassured.lesson01_plainjava.JavaHttpClientTest}, sent to JSONPlaceholder.
 *
 * <p>Over the internet the asynchronous example shows why {@code sendAsync} exists: three
 * requests are in flight at once, so the wait is about one round trip instead of three.
 */
@Test(groups = "live")
public class JavaHttpClientLiveTest {

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Test(priority = 1)
    public void getWithTheModernClient() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(LiveApis.JSONPLACEHOLDER + "/users/1"))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(response.statusCode(), 200);
        assertTrue(response.body().contains("Leanne Graham"), response.body());
        assertTrue(response.headers().firstValue("Content-Type").orElse("").startsWith("application/json"));
    }

    @Test(priority = 2)
    public void postWithTheModernClient() throws IOException, InterruptedException {
        String json = """
                {"name": "Logesh", "job": "QA Engineer"}
                """;
        HttpRequest request = HttpRequest.newBuilder(URI.create(LiveApis.JSONPLACEHOLDER + "/users"))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(20))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(response.statusCode(), 201);
        assertTrue(response.body().contains("QA Engineer"), response.body());
    }

    @Test(priority = 3)
    public void sendSeveralAsynchronously() {
        List<CompletableFuture<Integer>> inFlight = List.of(1, 2, 3).stream()
                .map(id -> HttpRequest.newBuilder(URI.create(LiveApis.JSONPLACEHOLDER + "/posts/" + id))
                        .timeout(Duration.ofSeconds(20)).build())
                .map(request -> client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                        .thenApply(HttpResponse::statusCode))
                .toList();

        // join() waits for each answer; all three were sent before the first join.
        assertEquals(inFlight.stream().map(CompletableFuture::join).toList(), List.of(200, 200, 200));
    }
}
