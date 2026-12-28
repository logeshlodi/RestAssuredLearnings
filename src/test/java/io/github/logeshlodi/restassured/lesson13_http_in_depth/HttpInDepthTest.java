package io.github.logeshlodi.restassured.lesson13_http_in_depth;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.DecoderConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Lesson 13: the HTTP cases the earlier lessons had not shown yet. New in December 2026.
 *
 * <ul>
 *   <li><b>HEAD and OPTIONS</b>: the headers of a GET without its body, and the methods a resource allows.</li>
 *   <li><b>Path and query parameters</b>: {@code pathParam}, {@code pathParams}, a repeated query parameter,
 *       {@code queryParams(Map)}, and the URL encoding Rest Assured does for you.</li>
 *   <li><b>Pages</b>: follow {@code next} links until there are none and collect every item.</li>
 *   <li><b>API key, bearer token and Digest</b>: the three logins lessons 11 and 12 did not use, and the 401 or
 *       403 each one gives when it is missing or wrong.</li>
 *   <li><b>Redirects</b>: followed by default, stopped with {@code redirects().follow(false)} to read
 *       {@code Location}, and limited with {@code redirects().max(n)}.</li>
 *   <li><b>Compression</b>: a gzip answer is unpacked for you.</li>
 *   <li><b>Status codes and error bodies</b>: one data row per common code, and a {@code problem+json} body.</li>
 *   <li><b>Chaining</b>: create an order, then pass its id and its {@code Location} header to the next requests.</li>
 *   <li><b>Response time</b> and <b>logging only when a check fails</b>.</li>
 * </ul>
 *
 * <p>Every endpoint comes from {@link HttpPracticeServer}, started for this class on a free local port.
 * The live twin, {@code lesson10_live.HttpInDepthLiveTest}, makes the same calls to httpbin.org,
 * DummyJSON, JSONPlaceholder and Restful-Booker.
 */
public class HttpInDepthTest {

    private HttpPracticeServer server;
    private RequestSpecification api;

    @BeforeClass
    public void start() throws IOException {
        server = new HttpPracticeServer();
        api = new RequestSpecBuilder().setBaseUri(server.baseUrl()).build();
    }

    @AfterClass(alwaysRun = true)
    public void stop() {
        if (server != null) {
            server.close();
        }
    }

    // ---- HEAD and OPTIONS ----

    @Test
    public void headGivesTheHeadersOfAGetWithoutTheBody() {
        Response head = given().spec(api).head("/products/3");

        assertEquals(head.statusCode(), 200);
        assertEquals(head.contentType(), "application/json");
        assertTrue(head.asString().isEmpty(), "HEAD never has a body");
        // The server says how long the GET body would be, so a client can decide whether to fetch it.
        assertTrue(Integer.parseInt(head.header("X-Body-Length")) > 0);
    }

    @Test
    public void optionsListsTheMethodsAResourceAllows() {
        given().spec(api)
            .when().options("/products")
            .then().statusCode(204).header("Allow", equalTo("GET, HEAD, OPTIONS"));
    }

    @Test
    public void aMethodTheResourceDoesNotAllowIs405() {
        given().spec(api)
            .when().delete("/products/3")
            .then().statusCode(405).header("Allow", containsString("GET"));
    }

    // ---- path and query parameters ----

    @Test
    public void pathParametersThreeWays() {
        given().spec(api).pathParam("id", 7).get("/products/{id}").then().statusCode(200).body("name", equalTo("Product 7"));
        given().spec(api).get("/products/{id}", 8).then().statusCode(200).body("id", equalTo(8));
        given().spec(api).pathParams(Map.of("id", 9)).get("/products/{id}").then().statusCode(200).body("price", equalTo(190));
    }

    @Test
    public void anUnknownIdIs404WithAProblemBody() {
        given().spec(api)
            .when().get("/products/{id}", 999)
            .then()
                .statusCode(404)
                .contentType("application/problem+json")
                .body("title", equalTo("Not Found"), "detail", equalTo("No product 999"));
    }

    @Test
    public void aRepeatedQueryParameterSendsEveryValue() {
        // ?category=books&tag=sale&tag=new : books whose tags include both "sale" and "new".
        given().spec(api)
            .queryParam("category", "books")
            .queryParam("tag", "sale", "new")
        .when()
            .get("/search")
        .then()
            .statusCode(200)
            .body("filters.tags", contains("sale", "new"))
            .body("count", equalTo(3))
            .body("items.id", contains(6, 12, 18));
    }

    @Test
    public void queryParametersFromAMap() {
        given().spec(api)
            .queryParams(Map.of("maxPrice", 150, "category", ""))
        .when()
            .get("/search")
        .then()
            .statusCode(200)
            .body("count", equalTo(5))
            .body("items.price", everyItem(lessThanOrEqualTo(150)));
    }

    @Test
    public void spacesInAQueryValueAreEncodedForYou() {
        // Rest Assured sends name=Product%205; the server decodes it back to "Product 5".
        given().spec(api)
            .queryParam("name", "Product 5")
        .when()
            .get("/search")
        .then()
            .statusCode(200)
            .body("filters.name", equalTo("Product 5"))
            .body("items[0].id", equalTo(5));
    }

    // ---- pages ----

    @Test
    public void followNextLinksToReadEveryPage() {
        List<Integer> ids = new ArrayList<>();
        String next = "/products?page=1&size=5";
        int pages = 0;
        while (next != null) {
            JsonPath page = given().spec(api).get(next).then().statusCode(200).extract().jsonPath();
            ids.addAll(page.getList("items.id", Integer.class));
            next = page.getString("next");
            pages++;
        }
        assertEquals(pages, 5);
        assertEquals(ids, IntStream.rangeClosed(1, HttpPracticeServer.PRODUCT_COUNT).boxed().toList());
    }

    @Test
    public void theLastPageIsShortAndHasNoNextLink() {
        given().spec(api)
            .queryParam("page", 5).queryParam("size", 5)
        .when()
            .get("/products")
        .then()
            .statusCode(200)
            .header("X-Total-Count", "23")
            .body("items", hasSize(3), "next", nullValue(), "totalPages", equalTo(5));
    }

    @Test
    public void aPageSizeOutOfRangeIs400() {
        given().spec(api).queryParam("size", 50).get("/products").then().statusCode(400);
    }

    // ---- API key ----

    @Test
    public void anApiKeyInAHeader() {
        given().spec(api).header("X-API-Key", HttpPracticeServer.API_KEY)
            .when().get("/reports/daily")
            .then().statusCode(200).body("orders", equalTo(42));
    }

    @Test
    public void anApiKeyInTheQuery() {
        given().spec(api).queryParam("api_key", HttpPracticeServer.API_KEY)
            .when().get("/reports/daily")
            .then().statusCode(200).body("report", equalTo("daily"));
    }

    @Test
    public void noApiKeyIs401AndAWrongOneIs403() {
        given().spec(api).get("/reports/daily").then().statusCode(401).body("detail", equalTo("API key missing"));
        given().spec(api).header("X-API-Key", "wrong").get("/reports/daily").then().statusCode(403);
    }

    // ---- bearer token ----

    @Test
    public void aBearerTokenWithOauth2() {
        // auth().oauth2(token) only adds "Authorization: Bearer <token>"; getting the token is lesson 12.
        given().spec(api).auth().oauth2(HttpPracticeServer.BEARER_TOKEN)
            .when().get("/me")
            .then().statusCode(200).body("user", equalTo("meera"));
    }

    @Test
    public void aBearerTokenAsAPlainHeader() {
        given().spec(api).header("Authorization", "Bearer " + HttpPracticeServer.BEARER_TOKEN)
            .when().get("/me")
            .then().statusCode(200).body("scope", equalTo("orders:read"));
    }

    @Test
    public void aMissingOrWrongTokenIs401WithAChallenge() {
        given().spec(api).get("/me").then().statusCode(401).header("WWW-Authenticate", startsWith("Bearer"));
        given().spec(api).auth().oauth2("expired").get("/me").then().statusCode(401).body("detail", equalTo("token not valid"));
    }

    // ---- Digest ----

    @Test
    public void digestAuthAnswersTheServersChallenge() {
        // Rest Assured sends the request, gets the 401 with a nonce, and repeats it with the hash.
        given().spec(api).auth().digest(HttpPracticeServer.DIGEST_USER, HttpPracticeServer.DIGEST_PASSWORD)
            .when().get("/digest/profile")
            .then().statusCode(200).body("auth", equalTo("digest"));
    }

    @Test
    public void withoutCredentialsTheDigestChallengeHasANonce() {
        given().spec(api)
            .when().get("/digest/profile")
            .then()
                .statusCode(401)
                .header("WWW-Authenticate", startsWith("Digest"))
                .header("WWW-Authenticate", containsString("nonce="));
    }

    @Test
    public void aWrongDigestPasswordIsStill401() {
        given().spec(api).auth().digest(HttpPracticeServer.DIGEST_USER, "wrong")
            .when().get("/digest/profile")
            .then().statusCode(401);
    }

    // ---- redirects ----

    @Test
    public void redirectsAreFollowedByDefault() {
        given().spec(api)
            .when().get("/old-products")
            .then().statusCode(200).body("page", equalTo(1), "size", equalTo(5));
    }

    @Test
    public void stopARedirectToReadWhereItPoints() {
        given().spec(api).redirects().follow(false)
            .when().get("/old-products")
            .then().statusCode(301).header("Location", "/products?page=1&size=5");
    }

    @Test
    public void severalRedirectsInARow() {
        given().spec(api).get("/hops/3").then().statusCode(200).body("arrived", equalTo(true));
    }

    @Test
    public void tooManyRedirectsFail() {
        // Five hops but at most two allowed: the HTTP client gives up instead of looping for ever.
        Exception failure = expectThrows(Exception.class,
                () -> given().spec(api).redirects().max(2).get("/hops/5"));
        boolean aboutRedirects = false;
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            aboutRedirects |= String.valueOf(cause.getMessage()).toLowerCase().contains("redirect");
        }
        assertTrue(aboutRedirects, "expected a redirect limit error, got " + failure);
    }

    // ---- compression ----

    @Test
    public void aGzipAnswerIsUnpackedForYou() {
        given().spec(api).header("Accept-Encoding", "gzip")
            .when().get("/compressed")
            .then()
                .statusCode(200)
                .header("X-Uncompressed-Length", notNullValue())
                .body("compressed", equalTo(true), "items", hasSize(HttpPracticeServer.PRODUCT_COUNT));
    }

    @Test
    public void askingForNoCompressionGetsPlainJson() {
        // With no content decoders Rest Assured stops offering gzip, so the server sends plain JSON.
        given().spec(api)
            .config(RestAssuredConfig.config().decoderConfig(DecoderConfig.decoderConfig().noContentDecoders()))
            .header("Accept-Encoding", "identity")
            .when().get("/compressed")
            .then().statusCode(200).header("X-Uncompressed-Length", nullValue()).body("compressed", equalTo(true));
    }

    // ---- status codes ----

    @DataProvider
    public Object[][] statusCodes() {
        return new Object[][] {
            {200, "OK"}, {201, "Created"}, {202, "Accepted"}, {204, "No Content"},
            {400, "Bad Request"}, {401, "Unauthorized"}, {403, "Forbidden"}, {404, "Not Found"},
            {409, "Conflict"}, {422, "Unprocessable Content"}, {429, "Too Many Requests"},
            {500, "Internal Server Error"}, {503, "Service Unavailable"},
        };
    }

    @Test(dataProvider = "statusCodes")
    public void everyCommonStatusCode(int code, String title) {
        Response response = given().spec(api).get("/status/{code}", code);

        assertEquals(response.statusCode(), code);
        if (code == 204) {
            assertTrue(response.asString().isEmpty(), "204 has no body");
        } else if (code >= 400) {
            response.then().contentType("application/problem+json").body("status", equalTo(code), "title", equalTo(title));
        } else {
            response.then().body("status", equalTo(code));
        }
    }

    @Test
    public void tooManyRequestsSaysWhenToTryAgain() {
        given().spec(api).get("/status/429").then().statusCode(429).header("Retry-After", "1");
    }

    // ---- chaining: one request's answer feeds the next ----

    @Test
    public void createReadUpdateDeleteAnOrderPassingTheIdAlong() {
        Response created = given().spec(api)
                .contentType(ContentType.JSON)
                .body(Map.of("productId", 4, "quantity", 3))
            .when()
                .post("/orders")
            .then()
                .statusCode(201)
                .header("Location", startsWith("/orders/ord-"))
                .body("status", equalTo("NEW"), "total", equalTo(420))
                .extract().response();
        String id = created.path("id");
        String location = created.header("Location");

        // The Location header is the address of the new resource: read it back from there.
        given().spec(api).get(location).then().statusCode(200).body("id", equalTo(id));

        given().spec(api).contentType(ContentType.JSON).body(Map.of("status", "PAID"))
            .when().patch("/orders/{id}", id)
            .then().statusCode(200).body("status", equalTo("PAID"));

        // Paying twice is a conflict with the order's current state.
        given().spec(api).contentType(ContentType.JSON).body(Map.of("status", "PAID"))
            .when().patch("/orders/{id}", id)
            .then().statusCode(409);

        given().spec(api).delete("/orders/{id}", id).then().statusCode(204);
        given().spec(api).get("/orders/{id}", id).then().statusCode(404);
    }

    @Test
    public void aBodyThatBreaksTheRulesIs422WithOneErrorPerField() {
        given().spec(api)
            .contentType(ContentType.JSON)
            .body(Map.of("productId", 99, "quantity", 0))
        .when()
            .post("/orders")
        .then()
            .log().ifValidationFails()
            .statusCode(422)
            .body("errors.field", contains("productId", "quantity"))
            .body("errors.message", hasItem("must be at least 1"));
    }

    @Test
    public void theWrongContentTypeIs415AndBrokenJsonIs400() {
        given().spec(api).contentType(ContentType.TEXT).body("productId=4").post("/orders").then().statusCode(415);
        given().spec(api).contentType(ContentType.JSON).body("{\"productId\": 4,").post("/orders").then().statusCode(400);
    }

    // ---- response time ----

    @Test
    public void responseTimeIsPartOfTheContract() {
        Response response = given().spec(api).get("/products");

        response.then().time(lessThan(2L), TimeUnit.SECONDS);
        assertTrue(response.timeIn(TimeUnit.MILLISECONDS) < 2_000);
    }
}
