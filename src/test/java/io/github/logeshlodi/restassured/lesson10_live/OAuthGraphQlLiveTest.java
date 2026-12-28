package io.github.logeshlodi.restassured.lesson10_live;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;
import java.util.Map;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.github.logeshlodi.restassured.support.LiveApis;

/**
 * Lesson 12 on live APIs: the calls of {@link io.github.logeshlodi.restassured.lesson12_oauth_graphql.OAuthNestedJsonGraphQlTest}.
 *
 * <ul>
 *   <li><b>OAuth 2, client credentials</b> against the Duende IdentityServer demo, with the demo client
 *       it prints on its home page. The authorization-code flow needs a person to log in in a browser,
 *       so it stays offline.</li>
 *   <li><b>Nested JSON totals</b> on DummyJSON carts: the sum of each line equals the cart total.</li>
 *   <li><b>GraphQL</b> on the public Countries API: a query with variables, and an error that still
 *       answers 200.</li>
 * </ul>
 */
@Test(groups = "live")
public class OAuthGraphQlLiveTest {

    private static String clientCredentialsToken() {
        return given().baseUri(LiveApis.DUENDE_DEMO)
                .formParam("grant_type", "client_credentials")
                .formParam("client_id", LiveApis.DUENDE_CLIENT_ID)
                .formParam("client_secret", LiveApis.DUENDE_CLIENT_SECRET)
            .when()
                .post("/connect/token")
            .then()
                .statusCode(200)
                .body("token_type", equalTo("Bearer"), "expires_in", notNullValue())
                .extract().path("access_token");
    }

    // ---- OAuth 2 ----

    @Test
    public void clientCredentialsGiveATokenThatOpensTheApi() {
        given().baseUri(LiveApis.DUENDE_DEMO).auth().oauth2(clientCredentialsToken())
            .when().get("/api/test")
            .then().statusCode(200).body("find { it.type == 'client_id' }.value", equalTo(LiveApis.DUENDE_CLIENT_ID));
    }

    @Test
    public void noTokenIs401() {
        given().baseUri(LiveApis.DUENDE_DEMO).get("/api/test").then().statusCode(401);
    }

    @Test
    public void aWrongSecretGetsNoToken() {
        // RFC 6749 lets a server answer a bad client with 400 or 401; Duende says 400 invalid_client.
        given().baseUri(LiveApis.DUENDE_DEMO)
                .formParam("grant_type", "client_credentials")
                .formParam("client_id", LiveApis.DUENDE_CLIENT_ID)
                .formParam("client_secret", "wrong")
            .when().post("/connect/token")
            .then().statusCode(400).body("error", equalTo("invalid_client"));
    }

    // ---- nested JSON ----

    @DataProvider
    public Object[][] carts() {
        return new Object[][] {{1}, {2}, {3}};
    }

    @Test(dataProvider = "carts")
    public void theLinesOfACartAddUpToItsTotal(int cart) {
        JsonPath json = given().baseUri(LiveApis.DUMMYJSON).get("/carts/{id}", cart).then().statusCode(200).extract().jsonPath();

        List<Float> lineTotals = json.getList("products.total", Float.class);
        List<Integer> quantities = json.getList("products.quantity", Integer.class);
        double sum = lineTotals.stream().mapToDouble(Float::doubleValue).sum();
        assertThat(sum, closeTo(json.getDouble("total"), 0.05));
        assertThat(quantities.stream().mapToInt(Integer::intValue).sum(), equalTo(json.getInt("totalQuantity")));
    }

    // ---- GraphQL ----

    private static Response graphQl(String query, Map<String, Object> variables) {
        return given().baseUri(LiveApis.COUNTRIES_GRAPHQL).contentType(ContentType.JSON)
                .body(Map.of("query", query, "variables", variables))
                .post("/graphql");
    }

    @Test
    public void aGraphQlQueryWithVariables() {
        String query = """
                query Country($code: ID!) {
                  country(code: $code) { name capital currency languages { name } }
                }""";
        graphQl(query, Map.of("code", "IN")).then()
                .statusCode(200)
                .body("data.country.name", equalTo("India"))
                .body("data.country.capital", equalTo("New Delhi"))
                .body("data.country.languages.name", hasItem("Hindi"));
    }

    @Test
    public void anUnknownIdIsNullNotAnError() {
        graphQl("query($code: ID!) { country(code: $code) { name } }", Map.of("code", "XX")).then()
                .statusCode(200).body("data.country", nullValue());
    }

    @Test
    public void aGraphQlErrorStillAnswers200OrNamesTheField() {
        Response response = graphQl("{ country(code: \"IN\") { nosuchfield } }", Map.of());
        // Servers differ: some say 200, some 400. Either way the body has an "errors" list.
        assertThat(response.statusCode() == 200 || response.statusCode() == 400, equalTo(true));
        response.then().body("errors[0].message", notNullValue());
    }
}
