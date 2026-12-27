package io.github.logeshlodi.restassured.lesson10_live;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 3 on a live API: the GET examples of {@link io.github.logeshlodi.restassured.lesson03_restassured.GetRequestTest}, sent
 * to JSONPlaceholder.
 *
 * <p>What changed from the original example, and why (checked 2026-12-27): it called
 * {@code https://reqres.in/api/users/3}. reqres.in still answers, but only as a shared demo with
 * a low daily limit per address and an invitation to get a personal key; CI machines share
 * addresses, so the run would fail on busy days, and keys never go in this repository.
 * JSONPlaceholder has the same {@code /users/3} and needs no key. The first example read
 * google.co.in, which is a web page, not an API (it now redirects to google.com); it reads an
 * API list instead.
 */
@Test(groups = "live")
public class GetRequestLiveTest {

    @Test(priority = 1)
    public void sampleGetRequest() {
        Response response = RestAssured.get(LiveApis.JSONPLACEHOLDER + "/users");

        System.out.println("Status Code is : " + response.statusCode());
        System.out.println("Status Line is : " + response.statusLine());

        assertEquals(response.statusCode(), 200);
        assertTrue(response.statusLine().contains("200"), response.statusLine());
    }

    @Test(priority = 2)
    public void getRequest() {
        Response response = RestAssured.get(LiveApis.JSONPLACEHOLDER + "/users/3");

        assertEquals(response.jsonPath().getString("name"), "Clementine Bauch");
    }

    @Test(priority = 3)
    public void bddGetRequest() {
        RestAssured.baseURI = LiveApis.JSONPLACEHOLDER;

        RestAssured
            .given()
                .queryParam("username", "Samantha")   // becomes ?username=Samantha
                .accept(ContentType.JSON)
            .when()
                .get("/users")
            .then()
                .log().ifValidationFails()
                .statusCode(200)
                .body("$", hasSize(1))
                .body("[0].name", equalTo("Clementine Bauch"));
    }

    @AfterClass(alwaysRun = true)
    public void resetRestAssured() {
        // bddGetRequest set the global RestAssured.baseURI; the next class starts clean.
        RestAssured.reset();
    }
}
