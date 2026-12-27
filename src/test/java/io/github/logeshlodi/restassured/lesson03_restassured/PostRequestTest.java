package io.github.logeshlodi.restassured.lesson03_restassured;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

import org.json.simple.JSONObject;
import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Lesson 3: a POST request with a body built by json-simple.
 *
 * <p>What changed in the 2026 update, and why (it was {@code RestAssuredLearnings.PostRequestExample}):
 * <ul>
 *   <li>The request now sends {@code Content-Type: application/json}. Before, the body went
 *       out as plain text: reqres.in accepted it anyway, but json-server and most real APIs
 *       ignore or reject such a body. This is one of the most common API-testing bugs.</li>
 *   <li>The empty {@code .header("", "")} is gone, and the test checks the body that comes back,
 *       not only the status code.</li>
 *   <li>It posts to the local json-server copy instead of reqres.in.</li>
 * </ul>
 *
 * <p>Live version (2026-12-27): {@code io.github.logeshlodi.restassured.lesson10_live.PostRequestLiveTest} makes the same calls against a
 * free public practice API, with {@code ./mvnw verify -Plive}.
 */
public class PostRequestTest extends LocalApiTest {

    @Test
    @SuppressWarnings("unchecked") // json-simple uses raw collection types
    public void postRequest() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("name", "Logesh");
        jsonObject.put("job", "QA Engineer");

        System.out.println(jsonObject.toJSONString());

        RestAssured.baseURI = baseUrl;

        RestAssured
            .given()
                .contentType(ContentType.JSON)
                .body(jsonObject.toJSONString())
            .when()
                .post("/users")
            .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", equalTo("Logesh"))
                .body("job", equalTo("QA Engineer"));
    }
}
