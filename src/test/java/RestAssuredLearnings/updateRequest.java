package RestAssuredLearnings;

import org.json.simple.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import support.LocalApiTest;

/**
 * Step 3: the non-BDD style, with a {@link RequestSpecification} built step by step.
 *
 * <p>Both styles send the same request. The BDD style ({@code given().when().then()}) reads
 * like a sentence; this style is handy when a request is built up in several places.
 *
 * <p>What changed in the 2026 update, and why: dummy.restapiexample.com is offline, so the
 * update goes to the local json-server copy ({@code PUT /users/4}); the request sends
 * {@code Content-Type: application/json}; and the body that comes back is checked too. The
 * class name keeps its original lower-case spelling for now; the rename to Java's
 * {@code UpperCamelCase} convention comes with the learning-modules change.
 */
public class updateRequest extends LocalApiTest {

    @Test
    @SuppressWarnings("unchecked") // json-simple uses raw collection types
    public void updateRestAssured() {
        int empid = 4;

        RestAssured.baseURI = baseUrl;
        RequestSpecification request = RestAssured.given().contentType(ContentType.JSON);

        JSONObject requestParams = new JSONObject();
        requestParams.put("name", "Zion");
        requestParams.put("age", 23);
        requestParams.put("salary", 12000);

        request.body(requestParams.toJSONString());
        Response response = request.put("/users/" + empid);

        int statusCode = response.getStatusCode();
        System.out.println(response.asString());
        Assert.assertEquals(statusCode, 200);
        Assert.assertEquals(response.jsonPath().getString("name"), "Zion");
        Assert.assertEquals(response.jsonPath().getInt("salary"), 12000);
    }
}
