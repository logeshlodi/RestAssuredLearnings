package io.github.logeshlodi.restassured.lesson06_parsing;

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
import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Lesson 6: reading values out of a JSON response (deserialisation and parsing).
 *
 * <p>The same value is read three ways, so you can compare them:
 * <ol>
 *   <li>Rest Assured's {@code jsonPath()}, which uses GPath syntax ({@code data[5].employee_name}).</li>
 *   <li>org.json, walking the tree by hand ({@code getJSONArray("data").getJSONObject(5)}).</li>
 *   <li>A loop over every item.</li>
 * </ol>
 *
 * <p>Jayway JsonPath, the other common JSONPath library, is in {@link JaywayJsonPathTest}.
 *
 * <p>What changed in the 2026 update, and why (it was {@code DataParsing_UsingJSONPath_LocalHost.ResponseParsing_JSONPath}):
 * <ul>
 *   <li>The employee list came from dummy.restapiexample.com, which is offline. The local
 *       json-server copy serves the same shape at {@code /employees}, so the parsing code is
 *       unchanged.</li>
 *   <li>{@code getList("lotto.winners")} was declared as {@code List<String>}, but each winner
 *       is a JSON object, which Rest Assured returns as a {@code Map}. The type now says so, and
 *       {@code winners.winnerId} shows how to collect one field from every item.</li>
 *   <li>Each test asserts the value instead of only printing it.</li>
 * </ul>
 *
 * <p>Live version (2026-12-27): {@code io.github.logeshlodi.restassured.lesson10_live.JsonPathParsingLiveTest} makes the same calls against a
 * free public practice API, with {@code ./mvnw verify -Plive}.
 */
public class JsonPathParsingTest extends LocalApiTest {

    @Test(priority = 1)
    public void readOneValue() {
        Response response = given().contentType(ContentType.JSON).when().get(baseUrl + "/friends");

        String firstname = response.jsonPath().get("[0].firstname");
        System.out.println(firstname);

        assertEquals(firstname, "Raghubir");
    }

    @Test(priority = 2)
    public void readAList() {
        Response response = given().contentType(ContentType.JSON).when().get(baseUrl + "/lotto");

        List<Map<String, Object>> winners = response.jsonPath().getList("winners");
        List<Integer> winnerIds = response.jsonPath().getList("winners.winnerId", Integer.class);
        System.out.println(winners);
        System.out.println(winnerIds);

        assertEquals(winners.size(), 2);
        assertEquals(winnerIds, List.of(23, 54));
    }

    @Test(priority = 3)
    public void readAnArrayThreeWays() {
        Response response = given().contentType(ContentType.JSON).when().get(baseUrl + "/employees");

        // Method 1 - JSONPath
        String employeeNameByPath = response.jsonPath().getString("data[5].employee_name");
        System.out.println(employeeNameByPath);

        // Method 2 - org.json
        JSONObject responseJson = new JSONObject(response.asString());
        String employeeName = responseJson.getJSONArray("data").getJSONObject(5).getString("employee_name");
        System.out.println("Employee Name of the 6th employee is: " + employeeName);

        // Method 3 - Retrieve all employee names
        JSONArray employees = responseJson.getJSONArray("data");
        List<String> allNames = new ArrayList<>();
        for (int i = 0; i < employees.length(); i++) {
            String currentName = employees.getJSONObject(i).getString("employee_name");
            System.out.println(i + " " + currentName);
            allNames.add(currentName);
        }

        assertEquals(employeeNameByPath, "Brielle Williamson");
        assertEquals(employeeName, employeeNameByPath);
        assertEquals(allNames.size(), 6);
        assertEquals(allNames, response.jsonPath().getList("data.employee_name", String.class));
    }
}
