# Enterprise perspective

For each significant technique in this repo: why teams use it, when not to, and what it costs.
Read it after the lesson it belongs to.

## Plain Java HTTP clients (lesson 1)

- **Why enterprises use it:** zero dependencies, so it suits health checks, small tools,
  build scripts and code where every library needs a security review.
- **When not to:** for a test suite. Assertions, logging and JSON handling all have to be
  written by hand.
- **Advantages:** always available, fully controllable, no version conflicts.
- **Disadvantages:** verbose; `HttpURLConnection` in particular is easy to misuse (streams,
  error bodies, timeouts).
- **Scalability:** `HttpClient` pools connections and supports HTTP/2 and async calls; reuse one
  instance.
- **Maintainability:** low, because the boilerplate repeats.
- **Performance:** good when the client is reused; poor when a client is created per request.
- **Security:** set timeouts, keep TLS verification on, never log `Authorization` headers.

## Rest Assured (lessons 3 to 9)

- **Why enterprises use it:** the Java standard for API tests. Readable `given/when/then`,
  built-in assertions, specs, filters, schema checks and object mapping.
- **When not to:** load testing (use k6, Gatling or JMeter), or teams whose stack is not on the JVM.
- **Advantages:** fast to write, readable in reviews, a large community, integrates with TestNG,
  JUnit and Cucumber.
- **Disadvantages:** static global config invites shared state; Groovy-based GPath errors can be
  hard to read.
- **Scalability:** scales to thousands of tests when specs replace globals and data is isolated.
- **Maintainability:** high with request and response specs and POJOs; low with copy-pasted calls.
- **Performance:** the HTTP time dominates; reuse specs and parse responses once.
- **Security:** log `ifValidationFails()` only, and blacklist sensitive headers in logs
  (`LogConfig.blacklistHeader`).

## POJOs and object mapping (lesson 5)

- **Why enterprises use it:** compile-time names and types, one model shared by many tests, and
  whole-object comparisons with records.
- **When not to:** a quick exploratory check, or an API whose shape changes daily.
- **Advantages:** refactor-safe, readable, reusable.
- **Disadvantages:** one class per shape; models can drift from the API without a schema check.
- **Maintainability:** high with a test-data factory (Object Mother) and inheritance for shared fields.
- **Security:** don't put real personal data in factories; generate or invent it.

## Local fixture instead of public demo sites (all lessons)

- **Why enterprises use it:** tests become deterministic, offline and parallel-safe, and a third
  party's outage never blocks a merge.
- **When not to:** as the only test. Something must also check the real service, which is why
  this repo keeps a real json-server job and a live job.
- **Advantages:** fresh data per class, no rate limits, runs anywhere.
- **Disadvantages:** the fake can drift from the real service. CI's real json-server job guards
  against that here; teams use contract tests for the same purpose.
- **Scalability:** each class gets its own server on a free port, so classes can run in parallel.
- **Note:** real teams use WireMock or a service virtualisation tool rather than a hand-written
  server; RestAssuredFramework_Project shows WireMock.

## JSON Schema (lesson 8)

- **Why enterprises use it:** one assertion protects the contract of an endpoint, including every
  item in a list.
- **When not to:** as a replacement for value checks; a schema can't say the name is right.
- **Disadvantages:** schemas need maintaining alongside the API; strict schemas break on harmless
  additions.
- **Performance:** validation is fast; cache schema files rather than reading them per test.

## Specs, filters and data-driven tests (lesson 9)

- **Why enterprises use it:** one place for base URL, headers, auth and common checks; filters
  add logging, correlation ids and reporting to every call.
- **When not to:** a three-test project, where a spec adds indirection without saving much.
- **Scalability:** specs are plain objects, so they are safe in parallel runs, unlike
  `RestAssured.baseURI`.
- **Security:** a filter is the right place to add tokens read from environment variables, and
  to mask them in logs.

## Live API checks (lesson 10)

- **Why enterprises use it:** early warning when a partner API or sandbox changes.
- **When not to:** as a merge gate.
- **Disadvantages:** flaky by nature (network, rate limits, data changes).
- **Practice:** schedule it, publish the result, alert on failure, and keep it small.
