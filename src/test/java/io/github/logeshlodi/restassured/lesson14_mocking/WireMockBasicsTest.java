package io.github.logeshlodi.restassured.lesson14_mocking;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.testng.Assert.expectThrows;

import java.time.Duration;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.http.Fault;
import com.github.tomakehurst.wiremock.stubbing.Scenario;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Lesson 14: mock an API with WireMock. New in December 2026.
 *
 * <p>Lessons 11 to 13 wrote a small server by hand. WireMock is the tool teams use instead: you
 * describe each answer ("stub") in a line or two, and afterwards ask WireMock which requests it got.
 * That lets a test try what a real API will not do on cue: a slow answer, a dropped connection, or a
 * different answer the second time.
 *
 * <ul>
 *   <li><b>Stubs</b>: match on method, path, query, header and JSON body; answer with any status,
 *       header and body.</li>
 *   <li><b>Verify</b>: count the requests that arrived and check what they carried.</li>
 *   <li><b>Faults and delays</b>: a reset connection and a slow answer, with a read timeout.</li>
 *   <li><b>Scenarios</b>: a stateful stub that answers "PENDING" first and "DONE" after.</li>
 * </ul>
 *
 * <p>The full mocking module (priorities, templates, recording, retries) is in
 * project-rest-assured-api-framework, module 7.
 */
public class WireMockBasicsTest {

    private WireMockServer wireMock;
    private RequestSpecification api;

    @BeforeClass
    public void start() {
        wireMock = new WireMockServer(options().dynamicPort().bindAddress("127.0.0.1"));
        wireMock.start();
        api = new RequestSpecBuilder().setBaseUri("http://127.0.0.1:" + wireMock.port()).build();
    }

    @BeforeMethod
    public void freshStubs() {
        wireMock.resetAll();
    }

    @AfterClass(alwaysRun = true)
    public void stop() {
        if (wireMock != null) {
            wireMock.stop();
        }
    }

    @Test
    public void aStubAnswersAMatchingGet() {
        wireMock.stubFor(get(urlPathEqualTo("/rates"))
                .withQueryParam("currency", equalTo("USD"))
                .willReturn(okJson("{\"currency\": \"USD\", \"toInr\": 83.10}")));

        given().spec(api).queryParam("currency", "USD")
            .when().get("/rates")
            .then().statusCode(200).body("toInr", is(83.10f));
    }

    @Test
    public void aRequestNoStubMatchesIs404() {
        given().spec(api).get("/nothing-here").then().statusCode(404);
    }

    @Test
    public void matchOnAHeaderAndAJsonBody() {
        wireMock.stubFor(post(urlPathEqualTo("/payments"))
                .withHeader("X-API-Key", equalTo("mock-key"))
                .withRequestBody(matchingJsonPath("$.amount"))
                .willReturn(aResponse().withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withHeader("Location", "/payments/p-1")
                        .withBody("{\"id\": \"p-1\", \"status\": \"ACCEPTED\"}")));

        given().spec(api).header("X-API-Key", "mock-key").contentType(ContentType.JSON).body("{\"amount\": 250, \"currency\": \"INR\"}")
            .when().post("/payments")
            .then().statusCode(201).header("Location", "/payments/p-1").body("status", is("ACCEPTED"));

        // Without the header no stub matches.
        given().spec(api).contentType(ContentType.JSON).body("{\"amount\": 250}").post("/payments").then().statusCode(404);
    }

    @Test
    public void verifyWhatTheServerReceived() {
        wireMock.stubFor(post(urlPathEqualTo("/audit")).willReturn(aResponse().withStatus(204)));

        given().spec(api).contentType(ContentType.JSON).body("{\"event\": \"login\", \"user\": \"meera\"}").post("/audit");
        given().spec(api).contentType(ContentType.JSON).body("{\"event\": \"logout\", \"user\": \"meera\"}").post("/audit");

        wireMock.verify(2, postRequestedFor(urlPathEqualTo("/audit")));
        wireMock.verify(1, postRequestedFor(urlPathEqualTo("/audit"))
                .withRequestBody(equalToJson("{\"event\": \"login\", \"user\": \"meera\"}")));
        wireMock.verify(0, getRequestedFor(urlPathEqualTo("/audit")));
    }

    @Test
    public void aServerErrorAndARegexPath() {
        wireMock.stubFor(get(urlPathMatching("/accounts/[0-9]+"))
                .willReturn(aResponse().withStatus(503).withHeader("Retry-After", "2")
                        .withHeader("Content-Type", "application/problem+json")
                        .withBody("{\"status\": 503, \"title\": \"Service Unavailable\"}")));

        given().spec(api).get("/accounts/12345")
            .then().statusCode(503).header("Retry-After", "2").body("title", is("Service Unavailable"));
    }

    @Test
    public void aDroppedConnectionFailsTheCall() {
        wireMock.stubFor(get(urlPathEqualTo("/flaky")).willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));

        expectThrows(Exception.class, () -> given().spec(api).get("/flaky"));
    }

    @Test
    public void aSlowAnswerHitsTheReadTimeout() {
        wireMock.stubFor(get(urlPathEqualTo("/slow")).willReturn(okJson("{}").withFixedDelay(2_000)));
        RestAssuredConfig shortTimeout = RestAssuredConfig.config().httpClient(HttpClientConfig.httpClientConfig()
                .connectTimeout(Duration.ofSeconds(1))
                .readTimeout(Duration.ofSeconds(1)));

        expectThrows(Exception.class, () -> given().spec(api).config(shortTimeout).get("/slow"));
    }

    @Test
    public void aScenarioAnswersDifferentlyTheSecondTime() {
        wireMock.stubFor(get(urlPathEqualTo("/jobs/7")).inScenario("job")
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(okJson("{\"status\": \"PENDING\"}"))
                .willSetStateTo("finished"));
        wireMock.stubFor(get(urlPathEqualTo("/jobs/7")).inScenario("job")
                .whenScenarioStateIs("finished")
                .willReturn(okJson("{\"status\": \"DONE\"}")));

        given().spec(api).get("/jobs/7").then().body("status", is("PENDING"));
        given().spec(api).get("/jobs/7").then().body("status", is("DONE"));
        given().spec(api).get("/jobs/7").then().body("status", is("DONE"));
    }
}
