package io.github.logeshlodi.restassured.lesson03_restassured;

import static org.hamcrest.Matchers.equalTo;

import org.json.simple.JSONObject;
import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Lesson 3: PUT, PATCH and DELETE.
 *
 * <ul>
 *   <li><b>PUT</b> replaces the whole resource: fields you leave out are gone.</li>
 *   <li><b>PATCH</b> changes only the fields you send.</li>
 *   <li><b>DELETE</b> removes it. json-server answers 200; many APIs (reqres.in included)
 *       answer 204 No Content. Both are correct HTTP.</li>
 * </ul>
 *
 * <p>What changed in the 2026 update (it was {@code RestAssuredLearnings.PutRequestExample}): the requests send {@code Content-Type: application/json},
 * the empty {@code .header("", "")} is gone, {@code .body()} now comes before {@code .when()}
 * where it belongs, the tests check the returned body, and they call the local json-server copy
 * instead of reqres.in.
 *
 * <p>Live version (2026-12-27): {@code io.github.logeshlodi.restassured.lesson10_live.PutPatchDeleteLiveTest} makes the same calls against a
 * free public practice API, with {@code ./mvnw verify -Plive}.
 */
public class PutPatchDeleteTest extends LocalApiTest {

    @Test(priority = 1)
    @SuppressWarnings("unchecked") // json-simple uses raw collection types
    public void putRequest() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("name", "Logesh");
        jsonObject.put("job", "Test Engineer");

        RestAssured.baseURI = baseUrl;

        RestAssured
            .given()
                .contentType(ContentType.JSON)
                .body(jsonObject.toJSONString())
            .when()
                .put("/users/2")
            .then()
                .statusCode(200)
                .body("name", equalTo("Logesh"))
                .body("job", equalTo("Test Engineer"));
    }

    @Test(priority = 2)
    @SuppressWarnings("unchecked") // json-simple uses raw collection types
    public void patchRequest() {
        RestAssured.baseURI = baseUrl;
        // Read the name first, so this test does not depend on what putRequest stored
        // and can run on its own (-Dtest=PutPatchDeleteTest#patchRequest).
        String nameBefore = RestAssured.get("/users/2").then().statusCode(200).extract().path("name");

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("job", "QA Engineer");

        RestAssured
            .given()
                .contentType(ContentType.JSON)
                .body(jsonObject.toJSONString())
            .when()
                .patch("/users/2")
            .then()
                .statusCode(200)
                // PATCH changed only the job; the name is untouched.
                .body("name", equalTo(nameBefore))
                .body("job", equalTo("QA Engineer"));
    }

    @Test(priority = 3)
    public void deleteRequest() {
        RestAssured.baseURI = baseUrl;

        RestAssured
            .given()
            .when()
                .delete("/users/2")
            .then()
                .statusCode(200);

        // Proof that it is really gone.
        RestAssured.get("/users/2").then().statusCode(404);
    }
}
