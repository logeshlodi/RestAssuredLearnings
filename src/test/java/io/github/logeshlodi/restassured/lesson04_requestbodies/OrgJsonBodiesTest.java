package io.github.logeshlodi.restassured.lesson04_requestbodies;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Lesson 4: five ways to build a JSON request body with org.json, against json-server.
 *
 * <ol>
 *   <li>A simple object ({@link JSONObject}).</li>
 *   <li>An object inside an object.</li>
 *   <li>An array of objects ({@link JSONArray}).</li>
 *   <li>A ready-made file ({@code payloads/body.json}).</li>
 *   <li>A template file with {@code {{placeholders}}} filled in at run time.</li>
 * </ol>
 *
 * <p>More ways ({@code Map}, text block) are in {@link MapAndTextBlockBodiesTest}.
 *
 * <p>What changed in the 2026 update, and why (it was {@code RestAssuredLearnings_LocalHost.RestAssuredExamples}):
 * <ul>
 *   <li>Four of the six tests were switched off with {@code enabled = false}. All run now, and
 *       each checks the response instead of only printing it.</li>
 *   <li>The template test waited for three words typed on the keyboard
 *       ({@code Scanner(System.in)}), so a full run hung forever. The values now come from a
 *       {@code Map}, which is how test data reaches a template in a real suite.</li>
 *   <li>That test also replaced {@code {{firstName}}} while the file said {@code {{firstname}}},
 *       so the name was never filled in, and the second, keyboard-driven copy of the body was
 *       built but never sent. Both bugs are fixed.</li>
 *   <li>Files are read from the classpath, not from {@code ../RestAssuredLearnings/}, which only
 *       worked from one folder on one machine.</li>
 *   <li>The bodies no longer send a fixed {@code id}: json-server refuses a duplicate id, so a
 *       second run against a real json-server used to fail. The server assigns the id now.</li>
 *   <li>The people and addresses in the sample data are made up.</li>
 * </ul>
 */
public class OrgJsonBodiesTest extends LocalApiTest {

    @Test(priority = 1)
    public void simpleGetRequest() {
        Response response = given().contentType(ContentType.JSON).when().get(baseUrl + "/friends");

        System.out.println("Status Code is : " + response.getStatusCode());
        System.out.println(response.asPrettyString());

        assertEquals(response.getStatusCode(), 200);
        assertEquals(response.jsonPath().getString("[0].firstname"), "Raghubir");
    }

    @Test(priority = 2)
    public void simpleJson() {
        JSONObject basicInfo = new JSONObject();
        basicInfo.put("First Name", "Ada");
        basicInfo.put("Last Name", "Lovelace");
        basicInfo.put("Age", "36");

        given()
            .contentType(ContentType.JSON)
            .body(basicInfo.toString())
        .when()
            .post(baseUrl + "/friends")
        .then()
            .statusCode(201)
            // Keys with spaces need quotes in a GPath expression.
            .body("'First Name'", equalTo("Ada"));
    }

    @Test(priority = 3)
    public void nestedJson() {
        JSONObject addressInfo = new JSONObject();
        addressInfo.put("H.No", "221B");
        addressInfo.put("Street Name", "Baker Street");

        JSONObject basicInfo = new JSONObject();
        basicInfo.put("First Name", "Grace");
        basicInfo.put("Last Name", "Hopper");
        basicInfo.put("Age", "85");
        basicInfo.put("Address", addressInfo);

        given()
            .contentType(ContentType.JSON)
            .body(basicInfo.toString())
        .when()
            .post(baseUrl + "/friends")
        .then()
            .statusCode(201)
            .body("Address.'Street Name'", equalTo("Baker Street"));
    }

    @Test(priority = 4)
    public void nestedJsonArray() {
        JSONObject primaryAddress = new JSONObject();
        primaryAddress.put("H.No", "221B");
        primaryAddress.put("Street Name", "Baker Street");

        JSONObject secondaryAddress = new JSONObject();
        secondaryAddress.put("H.No", "742");
        secondaryAddress.put("Street Name", "Evergreen Terrace");

        JSONArray addresses = new JSONArray();
        addresses.put(0, primaryAddress);
        addresses.put(1, secondaryAddress);

        JSONObject basicInfo = new JSONObject();
        basicInfo.put("First Name", "Katherine");
        basicInfo.put("Last Name", "Johnson");
        basicInfo.put("Age", "101");
        basicInfo.put("Address", addresses);

        given()
            .contentType(ContentType.JSON)
            .body(basicInfo.toString())
        .when()
            .post(baseUrl + "/friends")
        .then()
            .statusCode(201)
            .body("Address", hasSize(2))
            .body("Address[1].'Street Name'", equalTo("Evergreen Terrace"));
    }

    @Test(priority = 5)
    public void bodyFromFile() throws IOException {
        JSONObject jsonObject = readJsonResource("/payloads/body.json");

        given()
            .contentType(ContentType.JSON)
            .body(jsonObject.toString())
        .when()
            .post(baseUrl + "/friends")
        .then()
            .statusCode(201)
            .body("friends[0].firstname", equalTo("Sachin"));
    }

    @Test(priority = 6)
    public void bodyFromTemplate() throws IOException {
        String template = readJsonResource("/payloads/friend-template.json").toString();

        // In a real suite these values come from a data file, a DataProvider or a test-data builder.
        String uniqueId = "LRN-" + UUID.randomUUID().toString().substring(0, 8);
        Map<String, String> values = Map.of(
                "id", uniqueId,
                "firstname", "Dhoni",
                "Designation", "Captain",
                "Experience", "10");

        String filledBody = template;
        for (Map.Entry<String, String> value : values.entrySet()) {
            // String.replace swaps plain text. replaceAll would read "{{" as regex syntax,
            // which is why the original needed Pattern.quote.
            filledBody = filledBody.replace("{{" + value.getKey() + "}}", value.getValue());
        }
        System.out.println("Body sent: " + filledBody);
        assertFalse(filledBody.contains("{{"), "Every placeholder should be filled: " + filledBody);

        given()
            .contentType(ContentType.JSON)
            .body(filledBody)
        .when()
            .post(baseUrl + "/friends")
        .then()
            .statusCode(201)
            .body("id", equalTo(uniqueId))
            .body("firstname", equalTo("Dhoni"))
            .body("Experience", equalTo("10"));
    }

    private static JSONObject readJsonResource(String path) throws IOException {
        try (InputStream file = OrgJsonBodiesTest.class.getResourceAsStream(path)) {
            if (file == null) {
                throw new IllegalStateException(path + " is missing from src/test/resources");
            }
            return new JSONObject(new JSONTokener(new String(file.readAllBytes(), StandardCharsets.UTF_8)));
        }
    }
}
