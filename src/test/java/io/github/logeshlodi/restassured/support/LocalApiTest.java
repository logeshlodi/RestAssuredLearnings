package io.github.logeshlodi.restassured.support;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import io.restassured.RestAssured;

/**
 * Base class for every example that calls an API.
 *
 * <p>Each test class gets its own {@link LocalJsonServer} with fresh data, so classes never
 * see each other's changes. To run the same tests against a real json-server instead, start
 * one (see the README) and pass its address:
 *
 * <pre>./mvnw verify -Dapi.base.url=http://127.0.0.1:3000</pre>
 *
 * <p>Design note: this is the Template Method idea in its simplest form. The base class owns
 * the set-up and tear-down steps, and each example class only adds its tests.
 */
public abstract class LocalApiTest {

    /** System property that points the examples at a real server. */
    public static final String BASE_URL_PROPERTY = "api.base.url";

    private LocalJsonServer server;

    /** Where the API is running, for example {@code http://127.0.0.1:53124}. */
    protected String baseUrl;

    @BeforeClass(alwaysRun = true)
    public void startApi() {
        String external = System.getProperty(BASE_URL_PROPERTY, "").trim();
        if (external.isEmpty()) {
            server = LocalJsonServer.startWithDefaultData();
            baseUrl = server.baseUrl();
        } else {
            baseUrl = external.replaceAll("/+$", "");
        }
    }

    @AfterClass(alwaysRun = true)
    public void stopApi() {
        // Some examples set the global RestAssured.baseURI; reset it so the next class starts clean.
        RestAssured.reset();
        if (server != null) {
            server.close();
        }
    }
}
