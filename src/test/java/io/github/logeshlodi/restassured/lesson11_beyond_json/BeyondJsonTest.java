package io.github.logeshlodi.restassured.lesson11_beyond_json;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.notNullValue;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.cookie.CookieFilter;
import io.restassured.http.ContentType;
import io.restassured.path.xml.XmlPath;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Lesson 11: the requests that are not plain JSON. New in December 2026.
 *
 * <ul>
 *   <li><b>Forms and cookies</b>: log in with {@code formParam}, then carry the session cookie by hand
 *       or with a {@link CookieFilter}.</li>
 *   <li><b>Basic authentication</b>: {@code auth().preemptive().basic(..)}. Token and OAuth flows are in
 *       project-rest-assured-api-framework.</li>
 *   <li><b>Files</b>: {@code multiPart} uploads and downloads read as bytes.</li>
 *   <li><b>XML</b>: GPath on XML, attributes with {@code @}, and {@link XmlPath} on its own.</li>
 *   <li><b>SOAP</b>: a SOAP call is an HTTP POST of an XML envelope; Rest Assured needs nothing special.</li>
 *   <li><b>Config</b>: {@link RestAssuredConfig} with connect and read timeouts, so a slow server fails a
 *       test quickly instead of hanging the build.</li>
 * </ul>
 *
 * <p>Every endpoint comes from {@link PracticeServer}, started for this class on a free local port.
 * The topics follow the bookmarked amuthansakthivel/RestAssuredPractice and SoapUIFramework
 * repositories; the code and the practice API are written fresh here.
 */
public class BeyondJsonTest {

    private PracticeServer server;
    private RequestSpecification api;

    @BeforeClass
    public void start() throws IOException {
        server = new PracticeServer();
        api = new RequestSpecBuilder().setBaseUri(server.baseUrl()).setConfig(withTimeouts(Duration.ofSeconds(5))).build();
    }

    @AfterClass(alwaysRun = true)
    public void stop() {
        if (server != null) {
            server.close();
        }
    }

    // ---- forms and cookies ----

    @Test
    public void formLoginSetsASessionCookieThatOpensTheAccount() {
        String session = given().spec(api)
                .contentType(ContentType.URLENC)
                .formParam("username", PracticeServer.USER)
                .formParam("password", PracticeServer.PASSWORD)
            .when()
                .post("/login")
            .then()
                .statusCode(200)
                .cookie("SESSION", notNullValue())
                .extract().cookie("SESSION");

        given().spec(api).cookie("SESSION", session)
            .when().get("/account")
            .then().statusCode(200).body("user", equalTo("asha"), "cards", equalTo(2));
    }

    @Test
    public void aCookieFilterCarriesTheSessionForYou() {
        // Like a browser: cookies the server sets are sent back on the next requests through the same filter.
        CookieFilter cookies = new CookieFilter();

        given().spec(api).filter(cookies).contentType(ContentType.URLENC)
                .formParams("username", PracticeServer.USER, "password", PracticeServer.PASSWORD)
                .post("/login").then().statusCode(200);

        given().spec(api).filter(cookies).get("/account").then().statusCode(200);
    }

    @Test
    public void theAccountNeedsALogin() {
        given().spec(api).get("/account").then().statusCode(401).body("error", equalTo("log in first"));
    }

    @Test
    public void aWrongPasswordIsRefused() {
        given().spec(api).contentType(ContentType.URLENC)
                .formParam("username", PracticeServer.USER).formParam("password", "wrong")
                .post("/login")
                .then().statusCode(401).header("Set-Cookie", (String) null);
    }

    // ---- Basic authentication ----

    @Test
    public void preemptiveBasicAuthSendsTheHeaderOnTheFirstRequest() {
        given().spec(api).auth().preemptive().basic(PracticeServer.USER, PracticeServer.PASSWORD)
            .when().get("/basic/statement")
            .then().statusCode(200).body("currency", equalTo("INR"));
    }

    @Test
    public void withoutCredentialsTheServerAsksForThem() {
        given().spec(api).get("/basic/statement")
                .then().statusCode(401).header("WWW-Authenticate", containsString("Basic"));
    }

    // ---- files ----

    @Test
    public void uploadsAFileWithAFormField() {
        File file = resource("lesson11/statement-request.txt");

        given().spec(api)
                .multiPart("file", file, "text/plain")
                .multiPart("note", "December statement")
            .when()
                .post("/documents")
            .then()
                .statusCode(201)
                .body("filename", equalTo("statement-request.txt"),
                      "note", equalTo("December statement"),
                      "bytes", greaterThan((int) file.length()));
    }

    @Test
    public void uploadsBytesMadeInTheTest() {
        byte[] csv = "card,amount\n4111,10.00\n".getBytes(StandardCharsets.UTF_8);

        given().spec(api).multiPart("file", "made-in-test.csv", csv, "text/csv")
                .post("/documents")
                .then().statusCode(201).body("filename", equalTo("made-in-test.csv"));
    }

    @Test
    public void downloadsAFileAndChecksItsContent() throws IOException {
        Response response = given().spec(api).get("/downloads/statement.csv");

        response.then().statusCode(200)
                .contentType(containsString("text/csv"))
                .header("Content-Disposition", containsString("statement.csv"));
        byte[] bytes = response.asByteArray();
        Path saved = Files.createTempFile("statement", ".csv");
        Files.write(saved, bytes);
        List<String> lines = Files.readAllLines(saved);
        assertEquals(lines.get(0), "date,description,amount");
        assertEquals(lines.size(), 3);
        Files.delete(saved);
    }

    // ---- XML ----

    @Test
    public void readsXmlWithGPath() {
        given().spec(api).accept(ContentType.XML)
            .when().get("/orders.xml")
            .then()
                .statusCode(200)
                .contentType(ContentType.XML)
                .body("orders.@customer", equalTo("Asha Rao"),
                      "orders.order.size()", equalTo(3),
                      "orders.order[0].@id", equalTo("1001"),
                      "orders.order.findAll { it.@status == 'SHIPPED' }.item", hasItems("Keyboard", "Monitor"),
                      "orders.order.find { it.item == 'Mouse' }.amount.@currency", equalTo("INR"));
    }

    @Test
    public void xmlPathWorksOnAnyXmlString() {
        String xml = given().spec(api).get("/orders.xml").asString();
        XmlPath orders = new XmlPath(xml);

        List<Float> amounts = orders.getList("orders.order.amount", Float.class);
        float total = amounts.stream().reduce(0f, Float::sum);
        assertEquals(total, 15097.00f, 0.001f);
        assertEquals(orders.getString("orders.order.max { it.amount.toFloat() }.item"), "Monitor");
    }

    // ---- SOAP ----

    @Test
    public void callsASoapServiceWithAnEnvelopeTemplate() {
        String envelope = read("lesson11/currency-request.xml").replace("${from}", "USD");

        String rate = given().spec(api)
                .contentType("text/xml; charset=utf-8")
                .header("SOAPAction", "urn:GetRate")
                .body(envelope)
            .when()
                .post("/soap/currency")
            .then()
                .statusCode(200)
                // GPath ignores the soap: and cur: prefixes, so the path reads as plain element names
                .body("Envelope.Body.RateResponse.Rate", equalTo("83.10"))
                .extract().xmlPath().getString("Envelope.Body.RateResponse.Rate");
        assertTrue(Float.parseFloat(rate) > 0);
    }

    @Test
    public void aSoapFaultComesBackAsAnHttp500WithAFaultString() {
        String envelope = read("lesson11/currency-request.xml").replace("${from}", "XYZ");

        given().spec(api).contentType("text/xml; charset=utf-8").body(envelope)
            .when().post("/soap/currency")
            .then().statusCode(500).body("Envelope.Body.Fault.faultstring", equalTo("Unknown currency pair"));
    }

    // ---- config: timeouts ----

    @Test
    public void aReadTimeoutFailsASlowCallInsteadOfWaiting() {
        RequestSpecification impatient = new RequestSpecBuilder()
                .setBaseUri(server.baseUrl()).setConfig(withTimeouts(Duration.ofMillis(500))).build();

        long start = System.nanoTime();
        Throwable error = expectThrows(Exception.class, () -> given().spec(impatient).get("/slow"));
        long millis = (System.nanoTime() - start) / 1_000_000;

        assertTrue(millis < 1_900, "gave up after " + millis + " ms");
        assertTrue(String.valueOf(rootCause(error).getMessage()).toLowerCase().contains("timed out")
                || rootCause(error) instanceof java.net.http.HttpTimeoutException,
                "unexpected error: " + rootCause(error));
    }

    @Test
    public void theSameCallPassesWithAnHonestTimeout() {
        given().spec(api).get("/slow").then().statusCode(200).body("slow", equalTo(true));
    }

    /** Rest Assured 7 uses the JDK HTTP client by default; these two timeouts apply to it and to Apache 5. */
    private static RestAssuredConfig withTimeouts(Duration read) {
        return RestAssuredConfig.config().httpClient(HttpClientConfig.httpClientConfig()
                .connectTimeout(Duration.ofSeconds(2))
                .readTimeout(read));
    }

    private static Throwable rootCause(Throwable error) {
        Throwable cause = error;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause;
    }

    private static File resource(String name) {
        try {
            return new File(BeyondJsonTest.class.getClassLoader().getResource(name).toURI());
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String read(String name) {
        try {
            return Files.readString(resource(name).toPath());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
