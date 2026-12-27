package io.github.logeshlodi.restassured.lesson10_live;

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
import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 9 on a live API: the specifications, filter and data provider of
 * {@link io.github.logeshlodi.restassured.lesson09_reuse.SpecsFiltersAndDataDrivenTest}, pointed at JSONPlaceholder.
 *
 * <p>Only the base URI in the request spec and the rows of data change. That is the point of a
 * spec: moving a suite to another environment is one line. The response-time limit is 10 seconds
 * because the calls cross the internet.
 */
@Test(groups = "live")
public class SpecsFiltersAndDataDrivenLiveTest {

    private final AtomicInteger requestsSent = new AtomicInteger();
    private RequestSpecification api;
    private ResponseSpecification okJson;

    @BeforeClass(alwaysRun = true)
    public void buildSpecs() {
        Filter tagAndCount = (request, response, ctx) -> {
            requestsSent.incrementAndGet();
            request.header("X-Request-Source", "RestAssuredLearnings");
            return ctx.next(request, response);
        };

        api = new RequestSpecBuilder()
                .setBaseUri(LiveApis.JSONPLACEHOLDER)
                .setAccept(ContentType.JSON)
                .setContentType(ContentType.JSON)
                .addFilter(tagAndCount)
                .log(LogDetail.URI)
                .build();

        okJson = new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(10L), TimeUnit.SECONDS)
                .build();
    }

    @DataProvider(name = "users")
    public Object[][] users() {
        return new Object[][] {
            {1, "Leanne Graham"},
            {3, "Clementine Bauch"},
            {7, "Kurtis Weissnat"},
        };
    }

    @Test(dataProvider = "users")
    public void eachUserHasTheExpectedName(int id, String expectedName) {
        given().spec(api)
        .when()
            .get("/users/{id}", id)
        .then()
            .spec(okJson)
            .body("name", equalTo(expectedName));
    }

    @Test(dependsOnMethods = "eachUserHasTheExpectedName")
    public void theFilterRanForEveryRequest() {
        assertTrue(requestsSent.get() >= 3, "requests counted: " + requestsSent.get());
    }
}
