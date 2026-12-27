package io.github.logeshlodi.restassured.lesson10_live;

import static io.github.logeshlodi.restassured.lesson01_plainjava.HttpUrlConnectionTest.openUrl;
import static io.github.logeshlodi.restassured.lesson01_plainjava.HttpUrlConnectionTest.readResult;
import static io.github.logeshlodi.restassured.lesson01_plainjava.HttpUrlConnectionTest.writeJson;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.io.IOException;
import java.net.HttpURLConnection;

import org.testng.annotations.Test;

import io.github.logeshlodi.restassured.lesson01_plainjava.HttpUrlConnectionTest.Result;
import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 1 on a live API: the four {@code HttpURLConnection} calls of
 * {@link io.github.logeshlodi.restassured.lesson01_plainjava.HttpUrlConnectionTest}, sent to JSONPlaceholder.
 *
 * <p>Why JSONPlaceholder (2026-12-27): the original example called dummy.restapiexample.com,
 * whose address now redirects to an "account suspended" page. JSONPlaceholder has the same kind
 * of {@code /users} resource and accepts GET, POST, PUT and DELETE with no key.
 *
 * <p>The difference you will notice: JSONPlaceholder answers every write as if it worked, but
 * stores nothing. POST always returns id 11, the next free id.
 */
@Test(groups = "live")
public class HttpUrlConnectionLiveTest {

    private static final String USERS = LiveApis.JSONPLACEHOLDER + "/users";

    @Test(priority = 1)
    public void getReturnsAllUsers() throws IOException {
        HttpURLConnection connection = openUrl(USERS, "GET");
        connection.connect();
        Result result = readResult(connection);

        System.out.println("Status Code is : " + result.statusCode());
        System.out.println("Response Message is : " + result.message());
        assertEquals(result.statusCode(), 200);
        assertTrue(result.body().contains("Leanne Graham"), result.body());
    }

    @Test(priority = 2)
    public void postCreatesAUser() throws IOException {
        HttpURLConnection connection = openUrl(USERS, "POST");
        writeJson(connection, "{\"name\":\"Logesh\",\"job\":\"QA Engineer\"}");
        Result result = readResult(connection);

        assertEquals(result.statusCode(), 201);
        assertTrue(result.body().contains("Logesh"), result.body());
        assertTrue(result.body().contains("\"id\": 11"), result.body());
    }

    @Test(priority = 3)
    public void putReplacesAUser() throws IOException {
        HttpURLConnection connection = openUrl(USERS + "/5", "PUT");
        writeJson(connection, "{\"name\":\"Logeshlodi\",\"job\":\"SDET\"}");
        Result result = readResult(connection);

        assertEquals(result.statusCode(), 200);
        assertTrue(result.body().contains("Logeshlodi"), result.body());
    }

    @Test(priority = 4)
    public void deleteRemovesAUser() throws IOException {
        Result result = readResult(openUrl(USERS + "/5", "DELETE"));
        assertEquals(result.statusCode(), 200);
    }
}
