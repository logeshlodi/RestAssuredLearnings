package io.github.logeshlodi.restassured.lesson10_live;

import static io.github.logeshlodi.restassured.lesson02_unirest.classic.UnirestHttpRequestExampleTest.captureOutput;
import static io.github.logeshlodi.restassured.lesson02_unirest.classic.UnirestHttpRequestExampleTest.statusCodesIn;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import kong.unirest.core.Unirest;
import io.github.logeshlodi.restassured.lesson02_unirest.classic.UnirestHttpRequestExample;
import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 2, second approach on a live API: the classic {@link UnirestHttpRequestExample} program,
 * run against JSONPlaceholder. It is what you get from the IDE with the VM option
 * {@code -Dapi.base.url=https://jsonplaceholder.typicode.com}.
 *
 * <p>The program was written for dummy.restapiexample.com, which is suspended (checked
 * 2026-12-27). JSONPlaceholder does not store the user that POST creates, so the program puts
 * and deletes user 6 instead, as the laptop version did.
 */
@Test(groups = "live")
public class UnirestClassicLiveTest {

    @Test
    public void theFourCallsAnswerOnALiveApi() {
        String output = captureOutput(() -> UnirestHttpRequestExample.run(LiveApis.JSONPLACEHOLDER));

        assertEquals(statusCodesIn(output), "200,201,200,200", "status codes printed by the program");
        assertTrue(output.contains("\"name\":\"Logeshlodi\""), "PUT response should hold the new name:\n" + output);
    }

    @AfterClass(alwaysRun = true)
    public void shutDownUnirest() {
        Unirest.shutDown();
    }
}
