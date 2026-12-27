package io.github.logeshlodi.restassured.lesson03_restassured;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.response.ResponseBody;
import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Lesson 3: GET requests with Rest Assured, from the shortest form to the BDD form.
 *
 * <p>What changed in the 2026 update, and why (it was {@code RestAssuredLearnings.GetRequestExample}):
 * <ul>
 *   <li>The calls go to the local json-server copy. reqres.in still answers, but a public
 *       site you do not control can change its data or rate-limit CI, and google.co.in is not
 *       an API, so neither makes a stable learning test.</li>
 *   <li>The tests were disabled or only printed. They now assert, so a broken example fails.</li>
 *   <li>{@code .param("", "")} and {@code .header("", "")} sent an empty parameter and header.
 *       They are replaced by a real query parameter and a real {@code Accept} header.</li>
 * </ul>
 *
 * <p>Live version (2026-12-27): {@code io.github.logeshlodi.restassured.lesson10_live.GetRequestLiveTest} makes the same calls against a
 * free public practice API, with {@code ./mvnw verify -Plive}.
 */
public class GetRequestTest extends LocalApiTest {

    @Test(priority = 1)
    public void sampleGetRequest() {
        Response response = RestAssured.get(baseUrl + "/friends");

        int statusCode = response.statusCode();
        String statusLine = response.statusLine();

        System.out.println("Status Code is : " + statusCode);
        System.out.println("Status Line is : " + statusLine);

        assertEquals(statusCode, 200);
        assertTrue(statusLine.contains("200"), statusLine);
    }

    @Test(priority = 2)
    public void getRequest() {
        Response response = RestAssured.get(baseUrl + "/users/3");

        ResponseBody<?> responseBody = response.body();
        System.out.println(responseBody.asPrettyString());

        assertEquals(response.jsonPath().getString("name"), "Alan Turing");
    }

    @Test(priority = 3)
    public void bddGetRequest() {
        // URI stands for Uniform Resource Identifier.
        // RestAssured.baseURI is global: every later request uses it. That is handy in a small
        // example but unsafe when tests run in parallel; LocalApiTest resets it after the class.
        RestAssured.baseURI = baseUrl;

        RestAssured
            .given()
                .queryParam("lastname", "Singh")   // becomes ?lastname=Singh
                .accept(ContentType.JSON)          // the Accept header
            .when()
                .get("/friends")
            .then()
                .log().ifValidationFails()
                .statusCode(200)
                .body("$", hasSize(1))
                .body("[0].firstname", equalTo("Raghubir"));
    }
}
