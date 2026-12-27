package io.github.logeshlodi.restassured.lesson08_schema;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.not;

import org.testng.annotations.Test;

import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Lesson 8: checking the shape of a response with JSON Schema. New in 2026.
 *
 * <p>A field-by-field check ({@code body("name", equalTo(..))}) tests values. A schema tests
 * the <i>contract</i>: which fields must exist, their types, and their limits. One schema check
 * catches a renamed field, a number that became a string, or a missing required field, in any
 * item of a list.
 *
 * <p>The schemas are in {@code src/test/resources/schemas/}. Rest Assured 7's
 * {@code json-schema-validator} module uses the networknt validator, which reads the
 * {@code $schema} line and supports drafts 4, 6, 7, 2019-09 and 2020-12 (draft 7 here).
 * Contract testing across teams (Pact, OpenAPI) goes further: see RestAssuredFramework_Project.
 *
 * <p>Live version (2026-12-27): {@code io.github.logeshlodi.restassured.lesson10_live.JsonSchemaValidationLiveTest} makes the same calls against a
 * free public practice API, with {@code ./mvnw verify -Plive}.
 */
public class JsonSchemaValidationTest extends LocalApiTest {

    @Test(priority = 1)
    public void oneUserMatchesItsSchema() {
        given()
        .when()
            .get(baseUrl + "/users/1")
        .then()
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath("schemas/user.json"));
    }

    @Test(priority = 2)
    public void everyUserInTheListMatches() {
        given()
        .when()
            .get(baseUrl + "/users")
        .then()
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath("schemas/users.json"));
    }

    @Test(priority = 3)
    public void theSchemaCatchesABrokenContract() {
        // The same user, but with id as text and no name: exactly the kind of change that
        // breaks clients. The schema rejects it, so this is what a failing check would catch.
        String brokenUser = """
                {"id": "one", "job": "Mathematician"}
                """;

        assertThat(brokenUser, not(matchesJsonSchemaInClasspath("schemas/user.json")));
    }
}
