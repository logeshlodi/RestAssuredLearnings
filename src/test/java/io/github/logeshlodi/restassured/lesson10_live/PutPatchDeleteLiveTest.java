package io.github.logeshlodi.restassured.lesson10_live;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import org.json.simple.JSONObject;
import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 3 on a live API: PUT, PATCH and DELETE from {@link io.github.logeshlodi.restassured.lesson03_restassured.PutPatchDeleteTest},
 * sent to JSONPlaceholder.
 *
 * <p>The original called reqres.in, which now limits requests without a personal key (checked
 * 2026-12-27). Two differences between the APIs are worth knowing:
 * <ul>
 *   <li>DELETE: reqres.in answers 204 No Content, JSONPlaceholder and json-server answer 200.
 *       Both are correct HTTP.</li>
 *   <li>JSONPlaceholder does not store changes, so after DELETE the user is still there. The local
 *       lesson proves the delete with a 404; here the same GET shows the fake.</li>
 * </ul>
 */
@Test(groups = "live")
public class PutPatchDeleteLiveTest {

    @Test(priority = 1)
    @SuppressWarnings("unchecked") // json-simple uses raw collection types
    public void putRequest() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("name", "Logesh");
        jsonObject.put("job", "Test Engineer");

        given()
            .baseUri(LiveApis.JSONPLACEHOLDER)
            .contentType(ContentType.JSON)
            .body(jsonObject.toJSONString())
        .when()
            .put("/users/2")
        .then()
            .statusCode(200)
            .body("id", equalTo(2))
            .body("name", equalTo("Logesh"))
            .body("job", equalTo("Test Engineer"));
    }

    @Test(priority = 2)
    @SuppressWarnings("unchecked") // json-simple uses raw collection types
    public void patchRequest() {
        String nameBefore = given().baseUri(LiveApis.JSONPLACEHOLDER)
            .get("/users/2").then().statusCode(200).extract().path("name");

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("job", "QA Engineer");

        given()
            .baseUri(LiveApis.JSONPLACEHOLDER)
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
        given().baseUri(LiveApis.JSONPLACEHOLDER).when().delete("/users/2").then().statusCode(200);

        // A real API would now answer 404; this practice API only pretended to delete.
        given().baseUri(LiveApis.JSONPLACEHOLDER).when().get("/users/2").then().statusCode(200);
    }
}
