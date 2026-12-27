package io.github.logeshlodi.restassured.lesson06_parsing;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertEquals;

import java.util.List;

import org.testng.annotations.Test;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;

import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Lesson 6, part 2: Jayway JsonPath, the other "JSONPath". New in 2026.
 *
 * <p>Two different libraries are both called JsonPath, which confuses many people in interviews:
 * <ul>
 *   <li><b>Rest Assured's JsonPath</b> ({@code response.jsonPath()}, lesson 6 part 1) uses
 *       Groovy's GPath syntax: {@code data[5].employee_name}, {@code findAll { it.age > 60 }}.</li>
 *   <li><b>Jayway JsonPath</b> ({@code com.jayway.jsonpath}) uses the standard JSONPath syntax
 *       from RFC 9535: {@code $.data[5].employee_name}, {@code $..winnerId},
 *       {@code $.data[?(@.employee_age > 60)]}. Tools such as Postman, Karate and many
 *       online evaluators use this syntax.</li>
 * </ul>
 *
 * <p>The original pom listed Jayway JsonPath without using it; this class gives it a purpose.
 *
 * <p>Live version (2026-12-27): {@code io.github.logeshlodi.restassured.lesson10_live.JaywayJsonPathLiveTest} makes the same calls against a
 * free public practice API, with {@code ./mvnw verify -Plive}.
 */
public class JaywayJsonPathTest extends LocalApiTest {

    @Test(priority = 1)
    public void readOneValueWithStandardSyntax() {
        String json = given().when().get(baseUrl + "/employees").asString();

        String sixth = JsonPath.read(json, "$.data[5].employee_name");

        assertEquals(sixth, "Brielle Williamson");
    }

    @Test(priority = 2)
    public void filterWithAPredicate() {
        String json = given().when().get(baseUrl + "/employees").asString();

        // Parse once, then run several queries on the same document.
        DocumentContext document = JsonPath.parse(json);
        List<String> over60 = document.read("$.data[?(@.employee_age > 60)].employee_name");
        int count = document.read("$.data.length()");

        assertEquals(over60, List.of("Tiger Nixon", "Garrett Winters", "Ashton Cox", "Brielle Williamson"));
        assertEquals(count, 6);
    }

    @Test(priority = 3)
    public void deepScanWithDoubleDot() {
        String json = given().when().get(baseUrl + "/lotto").asString();

        // ".." searches at every depth: every winnerId wherever it is.
        List<Integer> winnerIds = JsonPath.read(json, "$..winnerId");

        assertEquals(winnerIds, List.of(23, 54));
    }
}
