package io.github.logeshlodi.restassured.lesson17_contract_testing;

import java.io.IOException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;

/**
 * Lesson 17, provider side: the card-status team replays every interaction from the consumers'
 * contracts against the real service.
 *
 * <ul>
 *   <li>{@code @Provider} names the service; Pact loads every contract for it, here from
 *       {@code src/test/resources/pacts} (in a team: {@code @PactBroker}).</li>
 *   <li>{@code @State} methods put the service into the state an interaction expects, so the contract
 *       never depends on whatever data happens to be there.</li>
 *   <li>One test runs per interaction ({@code @TestTemplate}). If the provider renames
 *       {@code lastFour} or changes the path, this test fails in the provider's build, before the
 *       change reaches the wallet.</li>
 * </ul>
 */
@Provider("card-status-service")
@PactFolder("src/test/resources/pacts")
@DisplayName("Lesson 17: card-status-service honours its consumers' contracts (provider)")
class CardStatusProviderPactTest {

    static CardStatusService service;

    @BeforeAll
    static void start() throws IOException {
        service = new CardStatusService();
    }

    @AfterAll
    static void stop() {
        service.close();
    }

    @BeforeEach
    void target(PactVerificationContext context) {
        context.setTarget(new HttpTestTarget("127.0.0.1", service.port()));
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void verifyInteraction(PactVerificationContext context) {
        context.verifyInteraction();
    }

    @State("card c-100 is active")
    void activeCard() {
        service.clear();
        service.addCard("c-100", "ACTIVE", "4242");
    }

    @State("no card c-404 exists")
    void noCard() {
        service.clear();
    }
}
