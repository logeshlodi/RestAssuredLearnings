package io.github.logeshlodi.restassured.lesson10_live;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.not;

import org.testng.annotations.Test;

import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 8 on a live API: the JSON Schema checks of {@link io.github.logeshlodi.restassured.lesson08_schema.JsonSchemaValidationTest},
 * on JSONPlaceholder's users.
 *
 * <p>A live API's users have more fields than the local copy's, including nested objects, so they
 * get their own schemas: {@code schemas/jsonplaceholder-user.json} (with {@code address.geo}
 * required inside {@code address}) and {@code schemas/jsonplaceholder-users.json}. This is the
 * everyday use of a schema: noticing when a third-party API you depend on changes shape.
 */
@Test(groups = "live")
public class JsonSchemaValidationLiveTest {

    @Test(priority = 1)
    public void oneUserMatchesItsSchema() {
        given()
        .when()
            .get(LiveApis.JSONPLACEHOLDER + "/users/1")
        .then()
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath("schemas/jsonplaceholder-user.json"));
    }

    @Test(priority = 2)
    public void everyUserInTheListMatches() {
        given()
        .when()
            .get(LiveApis.JSONPLACEHOLDER + "/users")
        .then()
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath("schemas/jsonplaceholder-users.json"));
    }

    @Test(priority = 3)
    public void theSchemaCatchesABrokenContract() {
        // The live user 1 with one change: address.geo is gone. The nested "required" catches it.
        String withoutGeo = given().when().get(LiveApis.JSONPLACEHOLDER + "/users/1").asString()
                .replaceFirst("\"geo\"\\s*:\\s*\\{[^}]*\\}", "\"location\": null");

        assertThat(withoutGeo, not(matchesJsonSchemaInClasspath("schemas/jsonplaceholder-user.json")));
    }
}
