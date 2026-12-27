package io.github.logeshlodi.restassured.lesson10_live;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 6 on live APIs: the three ways to read a response of
 * {@link io.github.logeshlodi.restassured.lesson06_parsing.JsonPathParsingTest}.
 *
 * <p>The original read the employee list of dummy.restapiexample.com
 * ({@code {"data": [{"employee_name": ...}]}}), which is suspended (checked 2026-12-27).
 * DummyJSON's {@code /users} has the same shape, a list inside an object, so the parsing code
 * only changes its field names: {@code users[5].firstName} instead of {@code data[5].employee_name}.
 * The first two examples (a top-level list, and a list of objects) use JSONPlaceholder and
 * DummyJSON in place of the course's local {@code /friends} and {@code /lotto}.
 */
@Test(groups = "live")
public class JsonPathParsingLiveTest {

    private static Response sixUsers() {
        return given().accept(ContentType.JSON)
                .queryParam("limit", 6)
                .queryParam("select", "firstName,age")
                .when().get(LiveApis.DUMMYJSON + "/users");
    }

    @Test(priority = 1)
    public void readOneValue() {
        Response response = given().accept(ContentType.JSON).when().get(LiveApis.JSONPLACEHOLDER + "/users");

        // The response is a list at the top level, so the path starts with an index.
        String name = response.jsonPath().get("[0].name");

        assertEquals(name, "Leanne Graham");
    }

    @Test(priority = 2)
    public void readAList() {
        Response response = sixUsers();

        List<Map<String, Object>> users = response.jsonPath().getList("users");
        List<Integer> ids = response.jsonPath().getList("users.id", Integer.class);

        assertEquals(users.size(), 6);
        assertEquals(ids, List.of(1, 2, 3, 4, 5, 6));
    }

    @Test(priority = 3)
    public void readAnArrayThreeWays() {
        Response response = sixUsers();

        // Method 1 - JSONPath
        String nameByPath = response.jsonPath().getString("users[5].firstName");

        // Method 2 - org.json
        JSONObject responseJson = new JSONObject(response.asString());
        String name = responseJson.getJSONArray("users").getJSONObject(5).getString("firstName");

        // Method 3 - Retrieve all names
        JSONArray users = responseJson.getJSONArray("users");
        List<String> allNames = new ArrayList<>();
        for (int i = 0; i < users.length(); i++) {
            allNames.add(users.getJSONObject(i).getString("firstName"));
        }

        assertEquals(nameByPath, "Olivia");
        assertEquals(name, nameByPath);
        assertEquals(allNames.size(), 6);
        assertEquals(allNames, response.jsonPath().getList("users.firstName", String.class));
    }
}
