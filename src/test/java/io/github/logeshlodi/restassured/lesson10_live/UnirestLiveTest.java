package io.github.logeshlodi.restassured.lesson10_live;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import kong.unirest.core.HttpResponse;
import kong.unirest.core.JsonNode;
import kong.unirest.core.Unirest;
import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 2 on a live API: the four Unirest calls of {@link io.github.logeshlodi.restassured.lesson02_unirest.UnirestTest}, sent
 * to JSONPlaceholder instead of dummy.restapiexample.com (suspended, checked 2026-12-27).
 *
 * <p>One check differs from the local lesson, on purpose: after DELETE the local json-server copy
 * answers 404, but JSONPlaceholder still answers 200, because it only pretends to delete. Knowing
 * whether a test environment really stores data decides how you write chained tests.
 */
@Test(groups = "live")
public class UnirestLiveTest {

    private static final String USERS = LiveApis.JSONPLACEHOLDER + "/users";

    @Test(priority = 1)
    public void getReturnsAllUsers() {
        HttpResponse<JsonNode> response = Unirest.get(USERS).asJson();
        assertEquals(response.getStatus(), 200);
        assertEquals(response.getBody().getArray().length(), 10);
    }

    @Test(priority = 2)
    public void postCreatesAUser() {
        HttpResponse<JsonNode> response = Unirest.post(USERS)
                .header("Content-Type", "application/json")
                .body("{\"name\":\"Logesh\",\"job\":\"QA Engineer\"}")
                .asJson();
        assertEquals(response.getStatus(), 201);
        assertEquals(response.getBody().getObject().getString("name"), "Logesh");
    }

    @Test(priority = 3)
    public void putReplacesAUser() {
        HttpResponse<JsonNode> response = Unirest.put(USERS + "/6")
                .header("Content-Type", "application/json")
                .body("{\"name\":\"Logeshlodi\",\"job\":\"SDET\"}")
                .asJson();
        assertEquals(response.getStatus(), 200);
        assertEquals(response.getBody().getObject().getString("job"), "SDET");
    }

    @Test(priority = 4)
    public void deleteAnswers200ButNothingIsStored() {
        assertEquals(Unirest.delete(USERS + "/6").asJson().getStatus(), 200);
        HttpResponse<JsonNode> stillThere = Unirest.get(USERS + "/6").asJson();
        assertEquals(stillThere.getStatus(), 200, "JSONPlaceholder fakes the delete");
        assertTrue(stillThere.getBody().getObject().has("name"));
    }

    @AfterClass(alwaysRun = true)
    public void shutDownUnirest() {
        Unirest.shutDown();
    }
}
