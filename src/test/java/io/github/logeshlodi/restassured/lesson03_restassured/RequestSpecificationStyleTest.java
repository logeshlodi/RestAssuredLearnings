package io.github.logeshlodi.restassured.lesson03_restassured;

import org.json.simple.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Lesson 3: the non-BDD style, with a {@link RequestSpecification} built step by step.
 *
 * <p>Both styles send the same request. The BDD style ({@code given().when().then()}) reads
 * like a sentence; this style is handy when a request is built up in several places.
 *
 * <p>What changed in the 2026 update, and why (it was {@code RestAssuredLearnings.updateRequest}):
 * dummy.restapiexample.com is offline, so the update goes to the local json-server copy
 * ({@code PUT /users/4}); the request sends {@code Content-Type: application/json}; the body that
 * comes back is checked too; and the class is named in Java's {@code UpperCamelCase}.
 *
 * <p>Live version (2026-12-27): {@code io.github.logeshlodi.restassured.lesson10_live.RequestSpecificationStyleLiveTest} makes the same calls against a
 * free public practice API, with {@code ./mvnw verify -Plive}.
 */
public class RequestSpecificationStyleTest extends LocalApiTest {

    @Test
    @SuppressWarnings("unchecked") // json-simple uses raw collection types
    public void updateRestAssured() {
        int employeeId = 4;

        RestAssured.baseURI = baseUrl;
        RequestSpecification request = RestAssured.given().contentType(ContentType.JSON);

        JSONObject requestParams = new JSONObject();
        requestParams.put("name", "Zion");
        requestParams.put("age", 23);
        requestParams.put("salary", 12000);

        request.body(requestParams.toJSONString());
        Response response = request.put("/users/" + employeeId);

        int statusCode = response.getStatusCode();
        System.out.println(response.asString());
        Assert.assertEquals(statusCode, 200);
        Assert.assertEquals(response.jsonPath().getString("name"), "Zion");
        Assert.assertEquals(response.jsonPath().getInt("salary"), 12000);
    }
}
