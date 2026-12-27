package io.github.logeshlodi.restassured.lesson03_restassured;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.notNullValue;

import java.util.concurrent.TimeUnit;

import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Lesson 3, part 2: checking more than the status code. New in 2026.
 *
 * <p>The earlier lesson 3 tests check a status and a field or two. Real API tests also check
 * headers, content type, many fields at once, and how long the call took.
 *
 * <p><b>Hard and soft assertions.</b> Rest Assured's {@code then()} chain stops at the first
 * failing check of a request, which is usually what you want. TestNG's {@link SoftAssert}
 * collects every failure and reports them together at {@code assertAll()}, which helps when
 * one response has many independent fields to check.
 *
 * <p>Live version (2026-12-27): {@code io.github.logeshlodi.restassured.lesson10_live.ResponseValidationLiveTest} makes the same calls against a
 * free public practice API, with {@code ./mvnw verify -Plive}.
 */
public class ResponseValidationTest extends LocalApiTest {

    @Test(priority = 1)
    public void statusHeadersAndContentType() {
        given()
            .accept(ContentType.JSON)
        .when()
            .get(baseUrl + "/users/1")
        .then()
            .statusCode(200)
            .statusLine(containsString("200"))
            .contentType(ContentType.JSON)
            .header("Content-Type", containsString("charset=utf-8"));
    }

    @Test(priority = 2)
    public void hamcrestMatchersOnACollection() {
        given()
            .accept(ContentType.JSON)
        .when()
            .get(baseUrl + "/employees")
        .then()
            .statusCode(200)
            .body("status", equalTo("success"))
            .body("data.employee_name", hasItems("Tiger Nixon", "Airi Satou"))
            .body("data.employee_salary", everyItem(greaterThan(0)))
            .body("data[0]", hasKey("employee_age"))
            // GPath can filter and count: how many employees are over 60?
            .body("data.findAll { it.employee_age > 60 }.size()", equalTo(4));
    }

    @Test(priority = 3)
    public void responseTime() {
        // A loose upper limit catches a hung or very slow service. It is not a performance
        // test: use a load-testing tool such as k6, Gatling or JMeter for that.
        given()
        .when()
            .get(baseUrl + "/users")
        .then()
            .time(lessThan(5L), TimeUnit.SECONDS);
    }

    @Test(priority = 4)
    public void extractValuesForTheNextStep() {
        // extract() pulls a value out, for example an id to use in the next request.
        int id = given()
            .contentType(ContentType.JSON)
            .body("{\"name\": \"Chained\", \"job\": \"Example\"}")
        .when()
            .post(baseUrl + "/users")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .extract().path("id");

        given().when().get(baseUrl + "/users/" + id).then().statusCode(200).body("name", equalTo("Chained"));
    }

    @Test(priority = 5)
    public void softAssertionsCollectEveryFailure() {
        Response response = given().accept(ContentType.JSON).when().get(baseUrl + "/users/1");

        SoftAssert softly = new SoftAssert();
        softly.assertEquals(response.statusCode(), 200, "status");
        softly.assertEquals(response.jsonPath().getString("name"), "Ada Lovelace", "name");
        softly.assertEquals(response.jsonPath().getString("job"), "Mathematician", "job");
        softly.assertTrue(response.time() < 5_000, "response time");
        // Nothing is reported until here; then every failed check is listed at once.
        softly.assertAll();
    }
}
