package io.github.logeshlodi.restassured.lesson12_oauth_graphql;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.testng.Assert.assertEquals;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.Filter;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Lesson 12: OAuth 2, sums in nested JSON, and GraphQL. New in December 2026.
 *
 * <ul>
 *   <li><b>OAuth 2, client credentials</b>: program to program. Swap an id and a secret for a token.</li>
 *   <li><b>OAuth 2, authorization code</b>: "Log in with ...". The user agrees in the browser, the app gets a
 *       code, and swaps the code for a token.</li>
 *   <li><b>401 or 403</b>: no valid token, or a valid token without the right scope.</li>
 *   <li><b>Nested JSON</b>: do the sums with GPath and compare them with the total the API reports.</li>
 *   <li><b>GraphQL</b>: always a POST of {@code query} and {@code variables}; an error still answers 200.</li>
 * </ul>
 *
 * <p>Everything runs offline against {@link ShopServer}. The topics follow the Udemy course "Rest API Testing
 * (Automation) from Scratch - Rest Assured Java"; the code and the practice API are written fresh here.
 */
public class OAuthNestedJsonGraphQlTest {

    private ShopServer server;
    private RequestSpecification api;

    @BeforeClass
    public void start() throws IOException {
        server = new ShopServer();
        api = new RequestSpecBuilder().setBaseUri(server.baseUrl()).build();
    }

    @AfterClass(alwaysRun = true)
    public void stop() {
        if (server != null) {
            server.close();
        }
    }

    // ---- OAuth 2 ----

    /** Client credentials: one form POST gives a token. In a real project the secret comes from the environment. */
    private String tokenFor(String scope) {
        return given().spec(api).contentType(ContentType.URLENC)
                .formParams("grant_type", "client_credentials", "scope", scope,
                        "client_id", ShopServer.CLIENT_ID, "client_secret", ShopServer.CLIENT_SECRET)
            .when().post("/oauth/token")
            .then().statusCode(200).body("token_type", equalTo("Bearer"))
                .extract().path("access_token");
    }

    @Test
    public void clientCredentialsGiveATokenThatOpensTheApi() {
        given().spec(api).auth().oauth2(tokenFor("read"))
            .when().get("/courses")
            .then().statusCode(200).body("school", equalTo("Practice Academy"));
    }

    @Test
    public void authorizationCodeIsSwappedForATokenOnce() {
        // Step 1: the browser goes to the login page and is sent back with a code. Do not follow the redirect: read it.
        String location = given().spec(api).redirects().follow(false)
                .queryParams("response_type", "code", "client_id", ShopServer.CLIENT_ID, "scope", "read",
                        "redirect_uri", "https://app.example.test/callback", "state", "abc123")
            .when().get("/oauth/authorize")
            .then().statusCode(302).extract().header("Location");

        // state comes back unchanged; an app checks it, so nobody can slip in a code of their own.
        assertEquals(queryParam(location, "state"), "abc123");

        // Step 2: swap the code for a token.
        String code = queryParam(location, "code");
        String token = swap(code).then().statusCode(200).extract().path("access_token");
        given().spec(api).auth().oauth2(token).get("/courses").then().statusCode(200);

        // The same code does not work twice.
        swap(code).then().statusCode(400).body("error", equalTo("invalid_grant"));
    }

    private Response swap(String code) {
        return given().spec(api).contentType(ContentType.URLENC)
                .formParams("grant_type", "authorization_code", "code", code,
                        "client_id", ShopServer.CLIENT_ID, "client_secret", ShopServer.CLIENT_SECRET)
                .post("/oauth/token");
    }

    private static String queryParam(String url, String name) {
        for (String pair : url.substring(url.indexOf('?') + 1).split("&")) {
            if (pair.startsWith(name + "=")) {
                return pair.substring(name.length() + 1);
            }
        }
        throw new AssertionError(name + " is not in " + url);
    }

    @Test
    public void noTokenIs401AndTheWrongScopeIs403() {
        given().spec(api).get("/courses").then().statusCode(401).body("error", equalTo("invalid_token"));

        given().spec(api).auth().oauth2(tokenFor("read")).contentType(ContentType.JSON)
                .body(Map.of("isbn", "x", "aisle", "1"))
                .post("/books").then().statusCode(403).body("error", equalTo("insufficient_scope"));
    }

    @Test
    public void aFilterGetsANewTokenWhenTheOldOneIsTooOld() {
        String[] current = {tokenFor("read")};
        server.expireTokens();

        // A filter sees every request and answer. On a 401 it gets a new token and tries once more.
        Filter refresh = (request, response, context) -> {
            request.replaceHeader("Authorization", "Bearer " + current[0]);
            Response first = context.next(request, response);
            if (first.statusCode() != 401) {
                return first;
            }
            current[0] = tokenFor("read");
            return given().spec(api).auth().oauth2(current[0]).request(request.getMethod(), request.getURI());
        };

        given().spec(api).filter(refresh).get("/courses").then().statusCode(200);
    }

    // ---- sums in nested JSON ----

    @Test
    public void theTotalMatchesTheCourses() {
        JsonPath json = given().spec(api).auth().oauth2(tokenFor("read")).get("/courses").jsonPath();

        // tracks is an object with a list per track: put the lists together, then add up price x sold.
        int sum = json.getInt("tracks.collect { it.value }.flatten().sum { it.price * it.sold }");
        assertEquals(sum, json.getInt("total"));

        List<String> popular = json.getList("tracks.collect { it.value }.flatten().findAll { it.sold > 5 }.title");
        assertEquals(popular, List.of("Selenium", "Rest Assured", "SoapUI"));
        assertEquals(json.getInt("tracks.api.find { it.title == 'SoapUI' }.price"), 25);
        assertEquals(json.getInt("tracks.web.size()"), 2);
    }

    // ---- a book per row: create, read, delete ----

    @DataProvider
    public Object[][] books() {
        return new Object[][] {{"Testing APIs", "tapi", "101"}, {"Clean Waits", "cwait", "202"}};
    }

    @Test(dataProvider = "books")
    public void eachBookIsAddedReadAndRemoved(String title, String isbn, String aisle) {
        RequestSpecification shop = given().spec(api).auth().oauth2(tokenFor("read write"));

        String id = given().spec(shop).contentType(ContentType.JSON)
                .body(Map.of("name", title, "isbn", isbn, "aisle", aisle))
                .post("/books").then().statusCode(201).extract().path("id");

        given().spec(shop).get("/books/{id}", id).then().statusCode(200).body("name", equalTo(title));
        // Clean up, so the test can run again and leaves nothing behind.
        given().spec(shop).delete("/books/{id}", id).then().statusCode(200);
        given().spec(shop).get("/books/{id}", id).then().statusCode(404);
    }

    // ---- GraphQL ----

    private Response graphQl(String query, Map<String, Object> variables) {
        return given().spec(api).contentType(ContentType.JSON)
                .body(Map.of("query", query, "variables", variables))
                .post("/graphql");
    }

    @Test
    public void aQueryReturnsOnlyTheFieldsYouAskFor() {
        String query = """
                query Author($name: String!) {
                  author(name: $name) { name books { title pages } }
                }""";

        graphQl(query, Map.of("name", "Asha Rao")).then().statusCode(200)
                .body("errors", nullValue())
                .body("data.author.books", hasSize(2))
                .body("data.author.books.find { it.pages > 200 }.title", equalTo("Testing APIs"))
                .body("data.author.email", nullValue()); // not asked for, so not sent
    }

    @Test
    public void aMutationChangesData() {
        graphQl("mutation Add($name: String!) { addAuthor(name: $name) { id name } }", Map.of("name", "Ben Okri"))
                .then().statusCode(200)
                .body("data.addAuthor.id", notNullValue(), "data.addAuthor.name", equalTo("Ben Okri"));
    }

    @Test
    public void aGraphQlErrorStillAnswers200() {
        // So a status check alone proves nothing: always look at "errors" too.
        graphQl("{ nonsense }", Map.of()).then().statusCode(200)
                .body("errors[0].message", equalTo("Cannot query this field"));
    }
}
