package io.github.logeshlodi.restassured.lesson10_live;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

import org.json.simple.JSONObject;
import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 3 on a live API: the json-simple POST of {@link io.github.logeshlodi.restassured.lesson03_restassured.PostRequestTest},
 * sent to JSONPlaceholder.
 *
 * <p>The original posted to reqres.in, which is now a shared demo with a low daily limit unless
 * you register for a key (checked 2026-12-27). JSONPlaceholder answers the same
 * {@code POST /users} with 201, the body you sent and a new id, and needs no key.
 */
@Test(groups = "live")
public class PostRequestLiveTest {

    @Test
    @SuppressWarnings("unchecked") // json-simple uses raw collection types
    public void postRequest() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("name", "Logesh");
        jsonObject.put("job", "QA Engineer");

        RestAssured
            .given()
                .baseUri(LiveApis.JSONPLACEHOLDER)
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
