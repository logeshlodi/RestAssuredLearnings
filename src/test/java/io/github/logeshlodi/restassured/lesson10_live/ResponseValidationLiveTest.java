package io.github.logeshlodi.restassured.lesson10_live;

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
import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 3, part 2 on live APIs: the checks of {@link io.github.logeshlodi.restassured.lesson03_restassured.ResponseValidationTest}.
 *
 * <ul>
 *   <li>The collection checks used the {@code {"status", "data": [...]}} list of
 *       dummy.restapiexample.com, which is suspended (checked 2026-12-27). DummyJSON's
 *       {@code /users} is the same kind of wrapped list: {@code {"users": [...], "total": ...}}.</li>
 *   <li>The extract-and-reuse example needs an API that really stores what you create, so it
 *       uses Restful-Booker. JSONPlaceholder would give back an id that does not exist.</li>
 *   <li>The time limit is 10 seconds instead of 5, because the call crosses the internet.</li>
 * </ul>
 */
@Test(groups = "live")
public class ResponseValidationLiveTest {

    @Test(priority = 1)
    public void statusHeadersAndContentType() {
        given()
            .accept(ContentType.JSON)
        .when()
            .get(LiveApis.JSONPLACEHOLDER + "/users/1")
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
            .queryParam("limit", 6)
            .queryParam("select", "firstName,lastName,age")
        .when()
            .get(LiveApis.DUMMYJSON + "/users")
        .then()
            .statusCode(200)
            .body("limit", equalTo(6))
            .body("users.firstName", hasItems("Emily", "Olivia"))
            .body("users.age", everyItem(greaterThan(0)))
            .body("users[0]", hasKey("age"))
            // GPath can filter and count: how many of the six are over 40?
            .body("users.findAll { it.age > 40 }.size()", equalTo(2));
    }

    @Test(priority = 3)
    public void responseTime() {
        given()
        .when()
            .get(LiveApis.JSONPLACEHOLDER + "/users")
        .then()
            .time(lessThan(10L), TimeUnit.SECONDS);
    }

    @Test(priority = 4)
    public void extractValuesForTheNextStep() {
        // Restful-Booker answers 200 (not 201) to a create, and wraps the new id as "bookingid".
        // It is strict about Accept: Rest Assured's accept(ContentType.JSON) sends four JSON
        // types in one header, and Restful-Booker answers that with 418 I'm a teapot. One plain
        // "application/json" works.
        int id = given()
            .baseUri(LiveApis.RESTFUL_BOOKER)
            .contentType(ContentType.JSON)
            .header("Accept", "application/json")
            .body("""
                    {"firstname": "Chained", "lastname": "Example", "totalprice": 100, "depositpaid": true,
                     "bookingdates": {"checkin": "2027-01-01", "checkout": "2027-01-02"}}
                    """)
        .when()
            .post("/booking")
        .then()
            .statusCode(200)
            .body("bookingid", notNullValue())
            .extract().path("bookingid");

        given().baseUri(LiveApis.RESTFUL_BOOKER).header("Accept", "application/json")
        .when().get("/booking/" + id)
        .then().statusCode(200).body("firstname", equalTo("Chained"));
    }

    @Test(priority = 5)
    public void softAssertionsCollectEveryFailure() {
        Response response = given().accept(ContentType.JSON).when().get(LiveApis.JSONPLACEHOLDER + "/users/1");

        SoftAssert softly = new SoftAssert();
        softly.assertEquals(response.statusCode(), 200, "status");
        softly.assertEquals(response.jsonPath().getString("name"), "Leanne Graham", "name");
        softly.assertEquals(response.jsonPath().getString("username"), "Bret", "username");
        softly.assertTrue(response.time() < 10_000, "response time");
        softly.assertAll();
    }
}
