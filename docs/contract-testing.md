# Lesson 17: consumer-driven contract testing with Pact

Code: `src/test/java/.../lesson17_contract_testing`. Contract file:
`src/test/resources/pacts/mobile-wallet-card-status-service.json`.

```bash
./mvnw test -Dtest='CardStatus*PactTest'
```

## The problem it solves

A mobile wallet (consumer) calls a card-status service (provider) owned by another team. The wallet's
tests mock the service; the service's tests check its own API. Both suites are green, and production
breaks the day the provider renames `lastFour` to `last4`, because nothing tested the agreement
between them. End-to-end tests would catch it, but they are slow, flaky and need every service deployed.

A contract test checks that agreement in each team's own build:

1. **Consumer side** (`CardStatusConsumerPactTest`): the wallet describes each request it makes and
   the parts of the response it uses. Pact runs a mock server that answers exactly that, and the real
   `CardStatusClient` is tested against it. When the tests pass, Pact writes the contract to
   `target/pacts`.
2. **The contract is shared.** Teams publish it to a Pact Broker (or PactFlow). In this lesson a copy
   is committed in `src/test/resources/pacts`.
3. **Provider side** (`CardStatusProviderPactTest`): the service's build replays every interaction
   against the real service. `@State` methods set up the data each interaction expects. If the
   provider breaks a promise, its own build fails before the change is released.

What the lesson shows:

- **Matchers** (`stringMatcher("status", "ACTIVE|BLOCKED|EXPIRED", ...)`): the contract fixes types and
  formats, not test data, so the provider passes with its own values (it returns `4242`, the example
  says `1111`).
- **Only what the consumer uses.** The provider also returns `network` and `issuedAt`; the contract
  does not mention them, so the provider may change them freely. This is the difference from a
  schema test of the whole response (lesson 8).
- **Provider states** (`card c-100 is active`, `no card c-404 exists`) instead of shared test data.
- **The negative case**: an unknown card is a 404 the client turns into "empty", not an error.

Try it: in `CardStatusService.addCard`, rename the `lastFour` key to `last4` and run the provider test.
It fails with "Actual map is missing the following keys: lastFour", which is exactly the production incident it prevents.
Then change the consumer's `@Pact` to expect a field the provider does not send: the consumer test
still passes (the mock answers what you asked for), and the provider test is the one that fails.

## How teams run it

- Consumer CI publishes the pact with the consumer's version and branch.
- Provider CI verifies the pacts of every consumer version in production (`@PactBroker`, consumer
  version selectors) and publishes the results.
- Before a deploy, `pact-broker can-i-deploy` asks whether this version is compatible with what is
  already in the target environment.
- A webhook re-runs the provider verification when a consumer publishes a changed contract.
- Pending pacts and WIP pacts let a consumer publish a new expectation without breaking the provider's
  build until the provider has implemented it.

Pact's JVM runners are JUnit 5 extensions. This repository's other lessons use TestNG; both engines
run on the JUnit Platform in the same `mvn verify`, which is a common setup in real projects too.

## Contract testing compared

| Approach | What it checks | Where it runs | Good for |
|---|---|---|---|
| Consumer-driven contract (Pact) | the parts of the API each consumer uses | both teams' builds | many internal services, independent deploys |
| Provider schema / OpenAPI validation | the provider's whole response shape | provider build | public APIs, one provider and unknown consumers |
| Bi-directional (PactFlow) | consumer pact against the provider's OpenAPI | broker | teams that already publish OpenAPI |
| WireMock / mocks (lesson 14) | the consumer's behaviour against an assumed API | consumer build | error paths, faults, delays |
| End-to-end | the real deployed chain | test environment | a few critical journeys only |

Mocks and contracts work together: a WireMock stub is an assumption about the provider, and a Pact
contract is that assumption written down and verified by the provider.

## Interview questions

**Beginner**

1. **What is a contract test?** A test that checks the agreement between a consumer and a provider:
   the requests the consumer sends and the responses it relies on, verified on both sides.
2. **What does "consumer-driven" mean?** The consumers write the contract from what they actually use.
   The provider then proves it meets every consumer's contract.
3. **What is a pact file?** The JSON contract Pact writes after the consumer tests pass: interactions,
   provider states and matching rules.
4. **What is a provider state?** A named precondition ("card c-100 is active") that the provider test
   sets up before replaying an interaction.
5. **Contract test or schema test?** A schema test checks the whole response shape of one provider; a
   contract test checks only what a given consumer needs, so providers can add or change other fields.

**Intermediate**

6. **Why use matchers instead of exact values?** So the contract fixes types and formats, not data. The
   provider passes with its real values; exact values would make every data change a broken contract.
7. **What happens if the consumer expects a field the provider never sends?** The consumer test passes
   (the mock answers what it was told), and the provider verification fails. That is the point.
8. **What is the Pact Broker for?** Storing contracts and verification results by version and branch,
   triggering provider builds, and answering `can-i-deploy` before a release.
9. **How do contract tests reduce end-to-end tests?** Each integration is checked in isolation in
   seconds, so end-to-end tests are needed only for a few critical journeys.
10. **How do you test messaging with Pact?** Message pacts: the consumer states the event shape it can
    handle, and the provider proves it produces it, with no broker running in the test.

**Advanced**

11. **Two consumers need different things from the same endpoint. How does Pact handle it?** Each has
    its own pact; the provider verifies both. A change that breaks only one shows exactly which
    consumer to talk to.
12. **How do you roll out a breaking change?** Add the new field alongside the old one, let consumers
    move and publish new pacts, check with `can-i-deploy` that no deployed consumer still needs the old
    field, then remove it.
13. **What are pending and WIP pacts?** A pending pact's failure does not fail the provider build until
    it has passed once; WIP pacts are new consumer expectations verified automatically. Both stop a
    consumer from breaking a provider's pipeline.
14. **When is Pact the wrong tool?** Public APIs with unknown consumers (use OpenAPI and schema
    validation), or a single team owning both sides with one deploy (an integration test is simpler).
15. **How would you introduce contract testing in a payments platform?** Start with one high-risk
    integration (for example authorisation to ledger), consumer tests first, a broker, provider
    verification in CI, then `can-i-deploy` as a release gate. Keep card data out of contracts: use
    test PANs and matchers.

## Common mistakes

- Putting every field of the response in the contract, so the provider can never change anything.
- Exact values everywhere instead of matchers.
- Provider states that depend on shared environment data instead of being set up by the test.
- Writing the pact by hand instead of generating it from consumer tests.
- Treating the consumer test as enough. Without provider verification nothing is proven.

## Official documentation

- [Pact documentation](https://docs.pact.io/)
- [Pact JVM JUnit 5 consumer](https://docs.pact.io/implementation_guides/jvm/consumer/junit5)
- [Pact JVM JUnit 5 provider](https://docs.pact.io/implementation_guides/jvm/provider/junit5)
- [Pact Broker and can-i-deploy](https://docs.pact.io/pact_broker/can_i_deploy)
