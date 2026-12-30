package io.github.logeshlodi.restassured.lesson17_contract_testing;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;

/**
 * Lesson 17, consumer side: the wallet team writes down what it needs from the card-status service.
 *
 * <ol>
 *   <li>Each {@code @Pact} method describes one interaction: the provider state ("card c-100 is
 *       active"), the request, and the response the consumer relies on.</li>
 *   <li>Pact starts a mock server that answers exactly that. The test runs the real
 *       {@link CardStatusClient} against it, so a wrong path or a field the client reads but the
 *       contract does not promise fails here.</li>
 *   <li>After the tests pass, Pact writes the contract to {@code target/pacts}. Teams publish it to a
 *       Pact Broker; in this lesson a copy lives in {@code src/test/resources/pacts} for the provider
 *       test to verify.</li>
 * </ol>
 * Matchers ({@code stringType}, {@code stringMatcher}) say what kind of value is expected, not the
 * exact value, so the provider's real data passes verification.
 */
@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "card-status-service")
@DisplayName("Lesson 17: the wallet's contract with card-status-service (consumer)")
class CardStatusConsumerPactTest {

    @Pact(consumer = "mobile-wallet")
    V4Pact activeCard(PactDslWithProvider builder) {
        return builder
                .given("card c-100 is active")
                .uponReceiving("a status request for an active card")
                .path("/cards/c-100/status")
                .method("GET")
                .headers(Map.of("Accept", "application/json"))
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                        .stringValue("cardId", "c-100")
                        .stringMatcher("status", "ACTIVE|BLOCKED|EXPIRED", "ACTIVE")
                        .stringMatcher("lastFour", "\\d{4}", "1111"))
                .toPact(V4Pact.class);
    }

    @Pact(consumer = "mobile-wallet")
    V4Pact unknownCard(PactDslWithProvider builder) {
        return builder
                .given("no card c-404 exists")
                .uponReceiving("a status request for an unknown card")
                .path("/cards/c-404/status")
                .method("GET")
                .willRespondWith()
                .status(404)
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "activeCard")
    @DisplayName("an active card can pay")
    void activeCardCanPay(MockServer mockServer) {
        CardStatus status = new CardStatusClient(mockServer.getUrl()).status("c-100").orElseThrow();

        assertThat(status.canPay()).isTrue();
        assertThat(status.lastFour()).hasSize(4);
    }

    @Test
    @PactTestFor(pactMethod = "unknownCard")
    @DisplayName("an unknown card is empty, not an error")
    void unknownCardIsEmpty(MockServer mockServer) {
        assertThat(new CardStatusClient(mockServer.getUrl()).status("c-404")).isEmpty();
    }
}
