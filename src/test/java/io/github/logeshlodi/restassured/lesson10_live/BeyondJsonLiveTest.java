package io.github.logeshlodi.restassured.lesson10_live;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.startsWith;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import java.io.File;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.Arrays;

import org.testng.annotations.Test;

import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.cookie.CookieFilter;
import io.restassured.http.ContentType;
import io.restassured.path.xml.XmlPath;
import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 11 on live APIs: the calls of {@link io.github.logeshlodi.restassured.lesson11_beyond_json.BeyondJsonTest}
 * against httpbin.org, which echoes forms, cookies and files and serves a PNG and an XML sample.
 *
 * <ul>
 *   <li>httpbin's Basic login is part of the address ({@code /basic-auth/user/passwd}), so any demo
 *       name and password work; nothing is secret.</li>
 *   <li>httpbin sets a cookie with a 302 redirect, so the hand-carried cookie is read with redirects off.</li>
 *   <li>The SOAP examples stay offline: public SOAP demos (W3Schools, dneonline.com, dataaccess.com)
 *       turn away GitHub's runners or Rest Assured 7's JDK client, as found in
 *       project-rest-assured-api-framework and checked again on 2026-12-28.</li>
 * </ul>
 */
@Test(groups = "live")
public class BeyondJsonLiveTest {

    // ---- forms and cookies ----

    @Test
    public void aFormPostArrivesAsFormFields() {
        given().baseUri(LiveApis.HTTPBIN)
            .contentType(ContentType.URLENC.withCharset("UTF-8"))
            .formParam("username", "asha")
            .formParam("plan", "gold card")
        .when()
            .post("/post")
        .then()
            .statusCode(200)
            .body("form.username", equalTo("asha"), "form.plan", equalTo("gold card"))
            .body("headers.Content-Type", startsWith("application/x-www-form-urlencoded"));
    }

    @Test
    public void aCookieTheServerSetsCanBeCarriedByHand() {
        String flavour = given().baseUri(LiveApis.HTTPBIN).redirects().follow(false)
                .queryParam("flavour", "oat")
                .get("/cookies/set")
                .then().statusCode(302).extract().cookie("flavour");
        assertEquals(flavour, "oat");

        given().baseUri(LiveApis.HTTPBIN).cookie("flavour", flavour)
            .when().get("/cookies")
            .then().statusCode(200).body("cookies.flavour", equalTo("oat"));
    }

    @Test
    public void aCookieFilterCarriesTheCookieForYou() {
        CookieFilter cookies = new CookieFilter();

        given().baseUri(LiveApis.HTTPBIN).filter(cookies).redirects().follow(false)
                .queryParam("session", "s-42").get("/cookies/set").then().statusCode(302);

        given().baseUri(LiveApis.HTTPBIN).filter(cookies)
            .when().get("/cookies")
            .then().statusCode(200).body("cookies.session", equalTo("s-42"));
    }

    // ---- Basic authentication ----

    @Test
    public void preemptiveBasicAuthSendsTheHeaderOnTheFirstRequest() {
        given().baseUri(LiveApis.HTTPBIN).auth().preemptive().basic(LiveApis.HTTPBIN_USER, LiveApis.HTTPBIN_PASSWORD)
            .when().get("/basic-auth/{user}/{password}", LiveApis.HTTPBIN_USER, LiveApis.HTTPBIN_PASSWORD)
            .then().statusCode(200).body("authenticated", equalTo(true));
    }

    @Test
    public void withoutCredentialsTheServerAsksForThem() {
        given().baseUri(LiveApis.HTTPBIN)
            .when().get("/basic-auth/{user}/{password}", LiveApis.HTTPBIN_USER, LiveApis.HTTPBIN_PASSWORD)
            .then().statusCode(401).header("WWW-Authenticate", containsString("Basic"));
    }

    @Test
    public void aWrongPasswordIsRefused() {
        given().baseUri(LiveApis.HTTPBIN).auth().preemptive().basic(LiveApis.HTTPBIN_USER, "wrong")
            .when().get("/basic-auth/{user}/{password}", LiveApis.HTTPBIN_USER, LiveApis.HTTPBIN_PASSWORD)
            .then().statusCode(401);
    }

    // ---- files ----

    @Test
    public void uploadsAFileWithAFormField() throws URISyntaxException {
        File file = new File(getClass().getClassLoader().getResource("lesson11/statement-request.txt").toURI());

        given().baseUri(LiveApis.HTTPBIN)
            .multiPart("file", file, "text/plain")
            .multiPart("note", "December statement")
        .when()
            .post("/post")
        .then()
            .statusCode(200)
            .body("files.file", containsString("practice upload"))
            .body("form.note", equalTo("December statement"))
            .body("headers.Content-Type", startsWith("multipart/form-data"));
    }

    @Test
    public void downloadsAnImageAndChecksItsSignature() {
        byte[] png = given().baseUri(LiveApis.HTTPBIN).accept("image/png")
                .get("/image/png")
                .then().statusCode(200).contentType("image/png")
                .extract().asByteArray();

        byte[] signature = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
        assertTrue(png.length > 1_000, "a real picture, " + png.length + " bytes");
        assertEquals(Arrays.copyOf(png, 8), signature, "PNG files start with this signature");
    }

    // ---- XML ----

    @Test
    public void readsXmlWithGPath() {
        given().baseUri(LiveApis.HTTPBIN)
            .when().get("/xml")
            .then()
                .statusCode(200)
                .contentType(ContentType.XML)
                .body("slideshow.@title", equalTo("Sample Slide Show"),
                      "slideshow.slide.size()", equalTo(2),
                      "slideshow.slide.title", hasItems("Wake up to WonderWidgets!", "Overview"),
                      "slideshow.slide.find { it.@type == 'all' }.title", equalTo("Wake up to WonderWidgets!"));
    }

    @Test
    public void xmlPathWorksOnAnyXmlString() {
        XmlPath slides = new XmlPath(given().baseUri(LiveApis.HTTPBIN).get("/xml").asString());

        assertEquals(slides.getString("slideshow.@author"), "Yours Truly");
        assertEquals(slides.getList("slideshow.slide.item").size() > 0, true);
    }

    // ---- config: timeouts ----

    @Test
    public void aReadTimeoutFailsASlowCallInsteadOfWaiting() {
        RestAssuredConfig impatient = RestAssuredConfig.config().httpClient(HttpClientConfig.httpClientConfig()
                .connectTimeout(Duration.ofSeconds(5))
                .readTimeout(Duration.ofSeconds(1)));

        long start = System.nanoTime();
        expectThrows(Exception.class, () -> given().baseUri(LiveApis.HTTPBIN).config(impatient).get("/delay/5"));
        long millis = (System.nanoTime() - start) / 1_000_000;
        assertTrue(millis < 4_500, "gave up after " + millis + " ms");
    }
}
