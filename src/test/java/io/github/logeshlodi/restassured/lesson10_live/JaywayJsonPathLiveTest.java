package io.github.logeshlodi.restassured.lesson10_live;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertEquals;

import java.util.List;

import org.testng.annotations.Test;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;

import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 6, part 2 on live APIs: the standard JSONPath queries of
 * {@link io.github.logeshlodi.restassured.lesson06_parsing.JaywayJsonPathTest}, on DummyJSON's user list (in place of the
 * suspended dummy.restapiexample.com employee list, checked 2026-12-27) and JSONPlaceholder's
 * users (for the deep scan, since every user there has a nested {@code address.geo}).
 */
@Test(groups = "live")
public class JaywayJsonPathLiveTest {

    private static String sixUsers() {
        return given().queryParam("limit", 6).queryParam("select", "firstName,age")
                .when().get(LiveApis.DUMMYJSON + "/users").asString();
    }

    @Test(priority = 1)
    public void readOneValueWithStandardSyntax() {
        String sixth = JsonPath.read(sixUsers(), "$.users[5].firstName");

        assertEquals(sixth, "Olivia");
    }

    @Test(priority = 2)
    public void filterWithAPredicate() {
        DocumentContext document = JsonPath.parse(sixUsers());
        List<String> over40 = document.read("$.users[?(@.age > 40)].firstName");
        int count = document.read("$.users.length()");

        assertEquals(over40, List.of("Sophia", "James"));
        assertEquals(count, 6);
    }

    @Test(priority = 3)
    public void deepScanWithDoubleDot() {
        String json = given().when().get(LiveApis.JSONPLACEHOLDER + "/users").asString();

        // ".." searches at every depth: the latitude inside every user's address.geo.
        List<String> latitudes = JsonPath.read(json, "$..lat");

        assertEquals(latitudes.size(), 10);
        assertEquals(latitudes.get(0), "-37.3159");
    }
}
