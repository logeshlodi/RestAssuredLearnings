package io.github.logeshlodi.restassured.lesson10_live;

import org.json.simple.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 3 on a live API: the non-BDD style of
 * {@link io.github.logeshlodi.restassured.lesson03_restassured.RequestSpecificationStyleTest}, sent to JSONPlaceholder.
 *
 * <p>The original updated an employee at {@code dummy.restapiexample.com/api/v1/update/{id}}.
 * That site is suspended (checked 2026-12-27), so the update goes to JSONPlaceholder's
 * {@code PUT /users/4}, which echoes the body back like the old site did.
 */
@Test(groups = "live")
public class RequestSpecificationStyleLiveTest {

    @Test
    @SuppressWarnings("unchecked") // json-simple uses raw collection types
    public void updateRestAssured() {
        int employeeId = 4;

        RequestSpecification request = RestAssured.given()
                .baseUri(LiveApis.JSONPLACEHOLDER)
                .contentType(ContentType.JSON);

        JSONObject requestParams = new JSONObject();
        requestParams.put("name", "Zion");
        requestParams.put("age", 23);
        requestParams.put("salary", 12000);

        request.body(requestParams.toJSONString());
        Response response = request.put("/users/" + employeeId);

        System.out.println(response.asString());
        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getString("name"), "Zion");
        Assert.assertEquals(response.jsonPath().getInt("salary"), 12000);
        Assert.assertEquals(response.jsonPath().getInt("id"), employeeId);
    }
}
