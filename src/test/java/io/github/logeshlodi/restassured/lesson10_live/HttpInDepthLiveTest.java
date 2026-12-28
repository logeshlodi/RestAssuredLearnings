package io.github.logeshlodi.restassured.lesson10_live;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 13 on live APIs: the calls of {@link io.github.logeshlodi.restassured.lesson13_http_in_depth.HttpInDepthTest}.
 *
 * <ul>
 *   <li><b>httpbin.org</b> has an endpoint for most of them: query echo, bearer and Digest logins,
 *       redirects, gzip and any status code.</li>
 *   <li><b>API keys</b>: no free public API checks a key without an account, so the live version
 *       shows, through httpbin's echo, that the key arrives in the header or the query exactly as
 *       sent. The 401 and 403 rules are in the offline lesson.</li>
 *   <li><b>Pages</b>: DummyJSON pages with {@code limit} and {@code skip}; JSONPlaceholder adds
 *       {@code X-Total-Count} and a {@code Link} header to {@code _page} and {@code _limit}.</li>
 *   <li><b>Chaining</b>: Restful-Booker, because it really stores a booking, so the id from the
 *       create can be read, changed with a token and deleted.</li>
 * </ul>
 */
@Test(groups = "live")
public class HttpInDepthLiveTest {

    // ---- HEAD and OPTIONS ----

    @Test
    public void headGivesTheHeadersOfAGetWithoutTheBody() {
        given().baseUri(LiveApis.JSONPLACEHOLDER)
            .when().head("/posts/1")
            .then().statusCode(200).header("Content-Type", containsString("application/json")).body(emptyString());
    }

    @Test
    public void optionsListsTheMethodsAResourceAllows() {
        // A public API answers OPTIONS as a CORS preflight, so the methods are in Access-Control-Allow-Methods.
        given().baseUri(LiveApis.JSONPLACEHOLDER)
            .when().options("/posts")
            .then().statusCode(204).header("Access-Control-Allow-Methods", containsString("PATCH"));
    }

    @Test
    public void aMethodTheResourceDoesNotAllowIs405() {
        given().baseUri(LiveApis.HTTPBIN)
            .when().delete("/get")
            .then().statusCode(405).header("Allow", containsString("GET"));
    }

    // ---- path and query parameters ----

    @Test
    public void pathParametersThreeWays() {
        given().baseUri(LiveApis.JSONPLACEHOLDER).pathParam("id", 7).get("/posts/{id}").then().statusCode(200).body("id", equalTo(7));
        given().baseUri(LiveApis.JSONPLACEHOLDER).get("/posts/{id}", 8).then().statusCode(200).body("id", equalTo(8));
        given().baseUri(LiveApis.JSONPLACEHOLDER).pathParams(Map.of("id", 9)).get("/posts/{id}").then().statusCode(200).body("userId", equalTo(1));
    }

    @Test
    public void anUnknownIdIs404() {
        given().baseUri(LiveApis.JSONPLACEHOLDER).get("/posts/{id}", 999).then().statusCode(404);
    }

    @Test
    public void aRepeatedQueryParameterSendsEveryValue() {
        given().baseUri(LiveApis.HTTPBIN)
            .queryParam("category", "books")
            .queryParam("tag", "sale", "new")
        .when()
            .get("/get")
        .then()
            .statusCode(200)
            .body("args.category", equalTo("books"))
            .body("args.tag", contains("sale", "new"));
    }

    @Test
    public void queryParametersFromAMapAndEncodedSpaces() {
        given().baseUri(LiveApis.HTTPBIN)
            .queryParams(Map.of("maxPrice", 150, "name", "Product 5"))
        .when()
            .get("/get")
        .then()
            .statusCode(200)
            .body("args.maxPrice", equalTo("150"))
            .body("args.name", equalTo("Product 5"));
    }

    // ---- pages ----

    @Test
    public void followPagesWithLimitAndSkipUntilEveryItemIsRead() {
        HashSet<Integer> ids = new HashSet<>();
        int skip = 0;
        int total;
        int pages = 0;
        do {
            JsonPath page = given().baseUri(LiveApis.DUMMYJSON)
                    .queryParam("limit", 50).queryParam("skip", skip).queryParam("select", "id")
                    .get("/users").then().statusCode(200).extract().jsonPath();
            total = page.getInt("total");
            List<Integer> onThisPage = page.getList("users.id", Integer.class);
            ids.addAll(onThisPage);
            skip += onThisPage.size();
            pages++;
        } while (skip < total && pages < 20);

        assertEquals(ids.size(), total, "every user exactly once");
        assertTrue(pages > 1, "more than one page");
    }

    @Test
    public void pageHeadersTellTheTotalAndTheNextPage() {
        given().baseUri(LiveApis.JSONPLACEHOLDER)
            .queryParam("_page", 2).queryParam("_limit", 5)
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .header("X-Total-Count", "100")
            .header("Link", containsString("rel=\"next\""))
            .body("id", contains(6, 7, 8, 9, 10));
    }

    // ---- API key (echoed) ----

    @Test
    public void anApiKeyInAHeaderArrivesAsSent() {
        given().baseUri(LiveApis.HTTPBIN).header("X-API-Key", "practice-key-123")
            .when().get("/headers")
            .then().statusCode(200).body("headers.X-Api-Key", equalTo("practice-key-123"));
    }

    @Test
    public void anApiKeyInTheQueryArrivesAsSent() {
        given().baseUri(LiveApis.HTTPBIN).queryParam("api_key", "practice-key-123")
            .when().get("/get")
            .then().statusCode(200).body("args.api_key", equalTo("practice-key-123"));
    }

    // ---- bearer token ----

    @Test
    public void aBearerTokenWithOauth2() {
        given().baseUri(LiveApis.HTTPBIN).auth().oauth2("practice-token")
            .when().get("/bearer")
            .then().statusCode(200).body("authenticated", equalTo(true), "token", equalTo("practice-token"));
    }

    @Test
    public void aMissingTokenIs401WithAChallenge() {
        given().baseUri(LiveApis.HTTPBIN)
            .when().get("/bearer")
            .then().statusCode(401).header("WWW-Authenticate", startsWith("Bearer"));
    }

    // ---- Digest ----

    @Test
    public void digestAuthAnswersTheServersChallenge() {
        given().baseUri(LiveApis.HTTPBIN).auth().digest(LiveApis.HTTPBIN_USER, LiveApis.HTTPBIN_PASSWORD)
            .when().get("/digest-auth/auth/{user}/{password}", LiveApis.HTTPBIN_USER, LiveApis.HTTPBIN_PASSWORD)
            .then().statusCode(200).body("authenticated", equalTo(true), "user", equalTo(LiveApis.HTTPBIN_USER));
    }

    @Test
    public void withoutCredentialsTheDigestChallengeHasANonce() {
        given().baseUri(LiveApis.HTTPBIN)
            .when().get("/digest-auth/auth/{user}/{password}", LiveApis.HTTPBIN_USER, LiveApis.HTTPBIN_PASSWORD)
            .then().statusCode(401).header("WWW-Authenticate", startsWith("Digest")).header("WWW-Authenticate", containsString("nonce="));
    }

    // ---- redirects ----

    @Test
    public void redirectsAreFollowedByDefault() {
        // /redirect/3 sends three 302s in a row and ends at /get.
        given().baseUri(LiveApis.HTTPBIN)
            .when().get("/redirect/3")
            .then().statusCode(200).body("url", equalTo(LiveApis.HTTPBIN + "/get"));
    }

    @Test
    public void stopARedirectToReadWhereItPoints() {
        given().baseUri(LiveApis.HTTPBIN).redirects().follow(false)
            .queryParam("url", "/get").queryParam("status_code", 301)
        .when()
            .get("/redirect-to")
        .then()
            .statusCode(301).header("Location", "/get");
    }

    @Test
    public void tooManyRedirectsFail() {
        Exception failure = expectThrows(Exception.class,
                () -> given().baseUri(LiveApis.HTTPBIN).redirects().max(2).get("/redirect/5"));
        boolean aboutRedirects = false;
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            aboutRedirects |= String.valueOf(cause.getMessage()).toLowerCase().contains("redirect");
        }
        assertTrue(aboutRedirects, "expected a redirect limit error, got " + failure);
    }

    // ---- compression ----

    @Test
    public void aGzipAnswerIsUnpackedForYou() {
        given().baseUri(LiveApis.HTTPBIN)
            .when().get("/gzip")
            .then().statusCode(200).body("gzipped", equalTo(true), "headers.Accept-Encoding", containsString("gzip"));
    }

    // ---- status codes ----

    @DataProvider
    public Object[][] statusCodes() {
        return new Object[][] {{200}, {201}, {202}, {204}, {400}, {401}, {403}, {404}, {409}, {418}, {422}, {429}, {500}, {503}};
    }

    @Test(dataProvider = "statusCodes")
    public void everyCommonStatusCode(int code) {
        given().baseUri(LiveApis.HTTPBIN).get("/status/{code}", code).then().statusCode(code);
    }

    @Test
    public void anErrorWithAProblemBody() {
        given().baseUri(LiveApis.DUMMYJSON)
            .when().get("/http/404")
            .then().statusCode(404).contentType(containsString("problem+json")).body("status", equalTo(404));
    }

    // ---- chaining with a token ----

    @Test
    public void createReadUpdateDeleteABookingPassingTheIdAndTokenAlong() {
        String token = given().baseUri(LiveApis.RESTFUL_BOOKER).contentType(ContentType.JSON).header("Accept", "application/json")
                .body(Map.of("username", LiveApis.RESTFUL_BOOKER_USER, "password", LiveApis.RESTFUL_BOOKER_PASSWORD))
                .post("/auth").then().statusCode(200).body("token", notNullValue()).extract().path("token");

        int id = given().baseUri(LiveApis.RESTFUL_BOOKER).contentType(ContentType.JSON).header("Accept", "application/json")
                .body("""
                        {"firstname": "Lesson", "lastname": "Thirteen", "totalprice": 140, "depositpaid": true,
                         "bookingdates": {"checkin": "2027-02-01", "checkout": "2027-02-03"}}
                        """)
                .post("/booking").then().statusCode(200).extract().path("bookingid");

        given().baseUri(LiveApis.RESTFUL_BOOKER).header("Accept", "application/json")
            .when().get("/booking/{id}", id)
            .then().statusCode(200).body("lastname", equalTo("Thirteen"));

        // Restful-Booker takes the token in a cookie named "token".
        given().baseUri(LiveApis.RESTFUL_BOOKER).contentType(ContentType.JSON).header("Accept", "application/json")
                .cookie("token", token).body(Map.of("totalprice", 150))
            .when().patch("/booking/{id}", id)
            .then().statusCode(200).body("totalprice", equalTo(150));

        // Without the token the change is refused.
        given().baseUri(LiveApis.RESTFUL_BOOKER).contentType(ContentType.JSON).header("Accept", "application/json")
                .body(Map.of("totalprice", 1))
            .when().patch("/booking/{id}", id)
            .then().statusCode(403);

        // Restful-Booker answers 201 to a delete.
        given().baseUri(LiveApis.RESTFUL_BOOKER).cookie("token", token).delete("/booking/{id}", id).then().statusCode(201);
        given().baseUri(LiveApis.RESTFUL_BOOKER).header("Accept", "application/json").get("/booking/{id}", id).then().statusCode(404);
    }

    // ---- response time ----

    @Test
    public void responseTimeIsPartOfTheContract() {
        // Over the internet the limit is generous; the offline lesson uses 2 seconds.
        given().baseUri(LiveApis.HTTPBIN)
            .when().get("/get")
            .then().statusCode(200).time(lessThan(10L), TimeUnit.SECONDS).body("headers", notNullValue());
    }

    @Test
    public void aNestedResourcePath() {
        // /posts/{id}/comments: the comments that belong to one post.
        given().baseUri(LiveApis.JSONPLACEHOLDER)
            .when().get("/posts/{id}/comments", 1)
            .then().statusCode(200).body("$", hasSize(5)).body("postId", contains(1, 1, 1, 1, 1));
    }
}
