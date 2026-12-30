package io.github.logeshlodi.restassured.lesson17_contract_testing;

import static io.restassured.RestAssured.given;

import java.util.Optional;

import io.restassured.response.Response;

/**
 * The consumer's HTTP client for the card-status service. The Pact consumer test runs this real
 * class against Pact's mock server, so the contract describes what the code actually sends and reads.
 */
public final class CardStatusClient {

    private final String baseUri;

    public CardStatusClient(String baseUri) {
        this.baseUri = baseUri;
    }

    public Optional<CardStatus> status(String cardId) {
        Response response = given().baseUri(baseUri).accept("application/json")
                .get("/cards/{id}/status", cardId);
        if (response.statusCode() == 404) {
            return Optional.empty();
        }
        if (response.statusCode() != 200) {
            throw new IllegalStateException("card-status-service answered " + response.statusCode());
        }
        return Optional.of(new CardStatus(response.path("cardId"), response.path("status"), response.path("lastFour")));
    }
}
