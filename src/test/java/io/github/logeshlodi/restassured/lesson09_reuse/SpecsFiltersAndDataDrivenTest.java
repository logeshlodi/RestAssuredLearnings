package io.github.logeshlodi.restassured.lesson09_reuse;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;
import static org.testng.Assert.assertTrue;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.Filter;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Lesson 9: stop repeating yourself. Specifications, filters and data-driven tests. New in 2026.
 *
 * <ul>
 *   <li><b>{@link RequestSpecBuilder}</b>: base URI, headers and content type set once and reused
 *       by every request. Unlike the global {@code RestAssured.baseURI} used in lesson 3, a spec
 *       is a plain object, so tests running in parallel cannot overwrite each other's settings.</li>
 *   <li><b>{@link ResponseSpecBuilder}</b>: the checks every response must pass, in one place.</li>
 *   <li><b>{@link Filter}</b>: code that runs around every request, for logging, adding an auth
 *       header, or counting calls. It is the Chain of Responsibility pattern: each filter does
 *       its part and calls {@code ctx.next(..)}.</li>
 *   <li><b>{@link DataProvider}</b>: one test method, many rows of data (data-driven testing).</li>
 * </ul>
 *
 * <p>The full framework version of these ideas (config files, environments, auth, reporting) is in
 * RestAssuredFramework_Project.
 *
 * <p>Live version (2026-12-27): {@code io.github.logeshlodi.restassured.lesson10_live.SpecsFiltersAndDataDrivenLiveTest} makes the same calls against a
 * free public practice API, with {@code ./mvnw verify -Plive}.
 */
public class SpecsFiltersAndDataDrivenTest extends LocalApiTest {

    private final AtomicInteger requestsSent = new AtomicInteger();
    private RequestSpecification api;
    private ResponseSpecification okJson;

    @BeforeClass
    public void buildSpecs() {
        // A filter that tags every request and counts it: the same shape as an auth or
        // correlation-id filter in a real framework.
        Filter tagAndCount = (request, response, ctx) -> {
            requestsSent.incrementAndGet();
            request.header("X-Request-Source", "RestAssuredLearnings");
            return ctx.next(request, response);
        };

        api = new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setAccept(ContentType.JSON)
                .setContentType(ContentType.JSON)
                .addFilter(tagAndCount)
                .log(LogDetail.URI)
                .build();

        okJson = new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(5L), TimeUnit.SECONDS)
                .build();
    }

    @DataProvider(name = "users")
    public Object[][] users() {
        return new Object[][] {
            {1, "Ada Lovelace"},
            {3, "Alan Turing"},
            {7, "Barbara Liskov"},
        };
    }

    @Test(dataProvider = "users")
    public void eachUserHasTheExpectedName(int id, String expectedName) {
        given().spec(api)
        .when()
            .get("/users/{id}", id) // a path parameter, filled in safely and URL-encoded
        .then()
            .spec(okJson)
            .body("name", equalTo(expectedName));
    }

    @Test(dependsOnMethods = "eachUserHasTheExpectedName")
    public void theFilterRanForEveryRequest() {
        // Three rows of data, three requests, all through the filter.
        assertTrue(requestsSent.get() >= 3, "requests counted: " + requestsSent.get());
    }
}
