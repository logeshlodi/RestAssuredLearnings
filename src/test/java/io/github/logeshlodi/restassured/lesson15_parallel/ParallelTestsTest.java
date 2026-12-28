package io.github.logeshlodi.restassured.lesson15_parallel;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.github.tomakehurst.wiremock.WireMockServer;

import io.github.logeshlodi.restassured.support.LocalJsonServer;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Lesson 15: run API tests at the same time. New in December 2026.
 *
 * <p>An API test mostly waits for an answer, so running several at once saves a lot of time. It only
 * works when the tests share nothing that changes. Tests that pass alone and fail together nearly
 * always share one of two things:
 *
 * <ul>
 *   <li><b>A static setting</b>, such as {@code RestAssured.baseURI}. Use a request specification.</li>
 *   <li><b>Data on the server</b>, such as "there are 3 friends". Create your own record and check that one.</li>
 * </ul>
 *
 * <p>Real parallel bugs come and go. Here "the other test" runs at a fixed moment, so you see the
 * problem every time.
 */
public class ParallelTestsTest {

    private WireMockServer slowApi;
    private LocalJsonServer apiA;
    private LocalJsonServer apiB;

    // Many threads count at once, so a plain int would lose some of the counts.
    private final AtomicInteger running = new AtomicInteger();
    private final AtomicInteger mostAtOnce = new AtomicInteger();

    @BeforeClass
    public void startApis() {
        slowApi = new WireMockServer(options().dynamicPort().bindAddress("127.0.0.1"));
        slowApi.start();
        slowApi.stubFor(get(urlPathMatching("/orders/\\d")).willReturn(okJson("{\"status\": \"OPEN\"}").withFixedDelay(500)));
        apiA = LocalJsonServer.startWithDefaultData();
        apiB = LocalJsonServer.startWithDefaultData();
    }

    @AfterClass(alwaysRun = true)
    public void stopApis() {
        RestAssured.reset();
        slowApi.stop();
        apiA.close();
        apiB.close();
    }

    /** {@code parallel = true} is all it takes: TestNG runs the rows on several threads. */
    @DataProvider(parallel = true)
    public Object[][] orderIds() {
        return new Object[][] {{1}, {2}, {3}, {4}, {5}, {6}};
    }

    @Test(dataProvider = "orderIds")
    public void everyOrderIsOpen(int id) {
        mostAtOnce.accumulateAndGet(running.incrementAndGet(), Math::max);
        try {
            given().spec(spec(slowApi.baseUrl()))
                    .when().get("/orders/{id}", id)
                    .then().statusCode(200).body("status", equalTo("OPEN"));
        } finally {
            running.decrementAndGet();
        }
    }

    @Test(dependsOnMethods = "everyOrderIsOpen")
    public void theOrdersReallyRanTogether() {
        assertTrue(mostAtOnce.get() > 1, "most requests at the same time: " + mostAtOnce);
    }

    @Test
    public void aStaticBaseUriSendsYouToTheWrongApi() {
        String id = addFriend(apiA, "Asha");
        RestAssured.baseURI = apiA.baseUrl();

        meanwhile(() -> RestAssured.baseURI = apiB.baseUrl()); // another test does its own set-up

        given().when().get("/friends/{id}", id).then().statusCode(404); // we asked API B
    }

    @Test
    public void aSpecificationBelongsToOneTest() {
        String id = addFriend(apiA, "Asha");
        RequestSpecification mine = spec(apiA.baseUrl());

        meanwhile(() -> spec(apiB.baseUrl()));

        given().spec(mine).when().get("/friends/{id}", id).then().statusCode(200).body("firstname", equalTo("Asha"));
    }

    @Test
    public void checkYourOwnRecordNotTheTotal() {
        int before = countFriends();
        String id = addFriend(apiB, "Ravi");

        meanwhile(() -> addFriend(apiB, "Somebody else"));

        assertEquals(countFriends(), before + 2); // "before + 1" would have failed, and not because of a bug
        given().spec(spec(apiB.baseUrl())).when().get("/friends/{id}", id)
                .then().statusCode(200).body("firstname", equalTo("Ravi"));
    }

    private static RequestSpecification spec(String baseUrl) {
        return new RequestSpecBuilder().setBaseUri(baseUrl).setContentType(ContentType.JSON).build();
    }

    /** A random id, so two tests can never create the same friend. */
    private static String addFriend(LocalJsonServer api, String name) {
        String id = "friend-" + UUID.randomUUID();
        given().spec(spec(api.baseUrl())).body(Map.of("id", id, "firstname", name))
                .when().post("/friends").then().statusCode(201);
        return id;
    }

    private int countFriends() {
        return given().spec(spec(apiB.baseUrl())).when().get("/friends").jsonPath().getList("$").size();
    }

    /** Runs a step of "the other test" on another thread and waits until it is done. */
    private static void meanwhile(Runnable otherTest) {
        CompletableFuture.runAsync(otherTest).join();
    }
}
