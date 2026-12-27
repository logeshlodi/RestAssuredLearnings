package io.github.logeshlodi.restassured.lesson10_live;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 10: the same skills against a real public API, JSONPlaceholder. New in 2026.
 *
 * <p>These tests call the internet, so they are in the {@code live} group and the normal build
 * skips them. Run them with:
 *
 * <pre>./mvnw verify -Plive</pre>
 *
 * <p>GitHub Actions also runs them every Monday ({@code .github/workflows/live-api.yml}), which
 * tells you when a public site changes or goes away.
 *
 * <p>Why JSONPlaceholder: it is free, needs no key, and has been stable for years. It accepts
 * POST, PUT and DELETE and answers as if it saved them, but nothing is stored, so tests can never
 * break each other. The original examples used dummy.restapiexample.com, which is now offline
 * (it redirects to a hosting company's "account suspended" page), and reqres.in, which still
 * answers but only as a shared demo with a low daily limit unless you register for a key.
 *
 * <p>The other classes in this package run lessons 1, 2, 3, 6, 8 and 9 against live APIs in the
 * same way, one class per lesson class ({@code HttpUrlConnectionLiveTest} for
 * {@code HttpUrlConnectionTest}, and so on). The sites are listed in {@link LiveApis}.
 *
 * <p>Enterprise note: never make a pull request wait on a public site you do not control. Keep
 * live checks separate, as here, and let the offline suite gate merges.
 */
@Test(groups = "live")
public class PublicApiLiveTest {

    private static final String JSONPLACEHOLDER = LiveApis.JSONPLACEHOLDER;

    public void getOneUser() {
        given()
            .baseUri(JSONPLACEHOLDER)
            .accept(ContentType.JSON)
        .when()
            .get("/users/1")
        .then()
            .statusCode(200)
            .body("id", equalTo(1))
            .body("address.city", notNullValue());
    }

    public void filterWithAQueryParameter() {
        given()
            .baseUri(JSONPLACEHOLDER)
            .queryParam("userId", 1)
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .body("$", hasSize(10))
            .body("userId", everyItem(equalTo(1)));
    }

    public void createAPost() {
        given()
            .baseUri(JSONPLACEHOLDER)
            .contentType(ContentType.JSON)
            .body("""
                    {"title": "Learning Rest Assured", "body": "Lesson 10", "userId": 1}
                    """)
        .when()
            .post("/posts")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("title", equalTo("Learning Rest Assured"));
    }

    public void deleteAPost() {
        given().baseUri(JSONPLACEHOLDER).when().delete("/posts/1").then().statusCode(200);
    }
}
