package io.github.logeshlodi.restassured.lesson04_requestbodies;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Lesson 4, part 2: two more ways to build a body. New in 2026.
 *
 * <ul>
 *   <li><b>A {@code Map}.</b> Rest Assured serialises it with Jackson, so no JSON library code is
 *       needed. Good for quick, one-off bodies; a POJO (lesson 5) is better when the same shape
 *       is used in many tests.</li>
 *   <li><b>A text block</b> (Java 15+). The JSON reads exactly as it is sent, with no escaped
 *       quotes. Good for fixed bodies; for changing values prefer a Map, a POJO or a template.</li>
 * </ul>
 *
 * <p>When to use which, in short: a String or text block for fixed examples, a Map for small
 * dynamic bodies, a POJO for anything reused, a file or template for large bodies that testers
 * edit without touching code.
 */
public class MapAndTextBlockBodiesTest extends LocalApiTest {

    @Test(priority = 1)
    public void bodyFromAMap() {
        // LinkedHashMap keeps the keys in the order they were added, which makes logs easier to read.
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("firstname", "Linus");
        body.put("lastname", "Torvalds");
        body.put("skills", List.of("C", "Git"));
        body.put("address", Map.of("city", "Portland"));

        given()
            .contentType(ContentType.JSON)
            .body(body)
        .when()
            .post(baseUrl + "/friends")
        .then()
            .statusCode(201)
            .body("skills[1]", equalTo("Git"))
            .body("address.city", equalTo("Portland"));
    }

    @Test(priority = 2)
    public void bodyFromATextBlock() {
        String body = """
                {
                  "firstname": "Margaret",
                  "lastname": "Hamilton",
                  "age": 88
                }
                """;

        given()
            .contentType(ContentType.JSON)
            .body(body)
        .when()
            .post(baseUrl + "/friends")
        .then()
            .statusCode(201)
            .body("age", equalTo(88));
    }
}
