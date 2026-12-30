# Interview preparation

One section per lesson, from beginner to advanced. Each answer is short on purpose: say it in
your own words, then point to the example in this repo that shows it.

Framework-level topics (authentication, mocking with WireMock, Cucumber, CI design, reporting,
contract testing with Pact, a real Spring Boot service) are covered in
[RestAssuredFramework_Project's interview prep](https://github.com/logeshlodi/project-rest-assured-api-framework/blob/main/docs/interview-prep.md).
This page stays with the foundations.

- [How to explain this repo in an interview](#how-to-explain-this-repo-in-an-interview)
- [Lesson 1: plain Java HTTP](#lesson-1-plain-java-http)
- [Lesson 2: Unirest](#lesson-2-unirest)
- [Lesson 3: Rest Assured requests and checks](#lesson-3-rest-assured-requests-and-checks)
- [Lesson 4: request bodies](#lesson-4-request-bodies)
- [Lesson 5: POJOs](#lesson-5-pojos)
- [Lesson 6: parsing responses](#lesson-6-parsing-responses)
- [Lesson 7: JSON libraries](#lesson-7-json-libraries)
- [Lesson 8: JSON Schema](#lesson-8-json-schema)
- [Lesson 9: specs, filters and data-driven tests](#lesson-9-specs-filters-and-data-driven-tests)
- [Lesson 10: live public APIs](#lesson-10-live-public-apis)
- [Lesson 11: beyond JSON](#lesson-11-beyond-json)
- [Real enterprise scenarios](#real-enterprise-scenarios)
- [Common mistakes across all lessons](#common-mistakes-across-all-lessons)

---

## How to explain this repo in an interview

**Two-minute answer**

"This is my API testing learning repository. It started in 2021 as a course project, and I modernized it in
December 2026 without losing the original learning order. It runs on Java 25 with the Maven wrapper, Rest
Assured 7.0.1, TestNG 7.13.0 on Surefire 3.7.0 through the JUnit Platform, Jackson 2.23.1, Gson 2.15.0, Jayway
JsonPath 3.0.0 and WireMock 3.13.3. It is laid out as one package per lesson, `lesson01_plainjava` to
`lesson15_parallel`, from a plain JDK HTTP call up to specs, filters, OAuth 2, GraphQL and mocking. Every
example runs offline against a small json-server copy started inside the test, so `./mvnw verify` is green on
any machine. GitHub Actions runs it on Linux and Windows, runs it again against a real json-server 0.17.4, and
a separate `live-api.yml` workflow runs the live twins on public practice APIs and fails if any is skipped. It
shows that I build API tests that are repeatable first, and still prove them against real servers."

**Design choices and why**

- **`support/LocalApiTest` as a base class** (Template Method). Each test class gets its own
  `LocalJsonServer` with fresh data from `db.json` on a free port. Classes never see each other's changes; the
  cost is a copy that could drift from real json-server, which the real-json-server CI job guards.
- **`-Dapi.base.url` switches the target.** The same tests run against the built-in copy or a real server,
  with no code change.
- **Live twins in `lesson10_live`, behind the `live` profile.** The offline build never depends on a public
  site. The trade-off is a second set of classes to keep in step.
- **Specs instead of globals** in `lesson09_reuse/SpecsFiltersAndDataDrivenTest`. Request and response
  specifications replace `RestAssured.baseURI`, which `lesson15_parallel` shows breaking parallel tests.
- **Local practice servers** (`PracticeServer`, `ShopServer`, `HttpPracticeServer`) for forms, OAuth 2, GraphQL
  and HTTP edge cases, so lessons 11 to 13 run offline too.

**One problem I solved**

- **Situation:** on the baseline, five examples called an offline demo site (dummy.restapiexample.com
  redirected to a hosting page). One test also waited for keyboard input, so a full run never ended.
- **Task:** make every example a test that asserts and runs anywhere, without losing the course order.
- **Action:** I added the in-process json-server copy behind `LocalApiTest`, removed the keyboard wait in what
  is now `OrgJsonBodiesTest`, and moved the public-API calls to live twins on JSONPlaceholder, DummyJSON and
  Restful-Booker, which need no key.
- **Result:** the validation report records 58 tests, 0 failures on Ubuntu, on Windows and against a real
  json-server 0.17.4, and on 2026-12-27 42 live tests passed with none skipped.

**Follow-up questions to expect**

- *Why not keep reqres.in?* It now answers as a shared demo with a low daily limit unless you register a key,
  and keys never go in this repo. [README, validation report]
- *How do you run one lesson?* `./mvnw test -Dtest='**/lesson05_pojo/**'`, or one class with
  `-Dtest=PutPatchDeleteTest`. [README]
- *How do you catch a broken contract?* JSON Schema validation with Rest Assured's json-schema-validator.
  [`lesson08_schema/JsonSchemaValidationTest`, `src/test/resources/schemas/`]
- *What does JSONPlaceholder do with a POST?* It answers 201 but stores nothing, and the live twins check
  exactly that. [`lesson10_live`]
- *Why do tests pass alone and fail together?* A static setting or shared data. [`lesson15_parallel/ParallelTestsTest`]

**If they ask what you would improve**

- Checkstyle and SpotBugs gates, as in project-rest-assured-api-framework.
- Whole test classes in parallel (`parallel="classes"`), once no lesson sets `RestAssured.baseURI`.
- Allure reporting, or a link to the one that already exists in the framework project.

---

## Lesson 1: plain Java HTTP

Code: `lesson01_plainjava/HttpUrlConnectionTest`, `JavaHttpClientTest`

**Beginner**

1. **What are the parts of an HTTP request and response?** A request has a method, a URL,
   headers and an optional body. A response has a status code, headers and an optional body.
2. **What do the status code classes mean?** 1xx informational, 2xx success, 3xx redirect,
   4xx the client's mistake, 5xx the server's failure.
3. **Why does a POST with `HttpURLConnection` need `setDoOutput(true)`?** It tells the
   connection you will write a request body; without it `getOutputStream()` throws.

**Intermediate**

4. **Why read `getErrorStream()` for a 4xx or 5xx?** `getInputStream()` throws an
   `IOException` for those codes; the error body is on the error stream.
5. **`HttpURLConnection` or `java.net.http.HttpClient`?** `HttpClient` (Java 11+): immutable,
   thread-safe, `Duration` timeouts, HTTP/2, async with `CompletableFuture`. `HttpURLConnection`
   is the 1997 API, kept for old code.
6. **Why build one `HttpClient` and share it?** It owns a connection pool and threads.
   One per request wastes both and loses keep-alive.

**Advanced**

7. **What is the difference between a connect timeout and a request timeout?** Connect limits
   opening the TCP/TLS connection (`HttpClient.Builder.connectTimeout`); request limits the
   whole exchange until the response headers arrive (`HttpRequest.Builder.timeout`).
8. **Does `HttpClient` follow redirects?** Not by default: the policy is `Redirect.NEVER`.
   Set `followRedirects(Redirect.NORMAL)` to follow them, except HTTPS to HTTP.
9. **When does async help in a test suite?** When one test must fire many independent calls,
   such as a warm-up or a fan-out check. For ordinary tests, sync is simpler and enough.

- **Enterprise scenario:** a deployment pipeline needs a 20-line health check with no extra
  dependencies. Plain `HttpClient` with a timeout and a status assertion is the right tool.
- **Common mistakes:** no timeouts (a hung server hangs CI), unclosed streams, the platform
  default charset instead of UTF-8, `new URL(String)` (deprecated since Java 20).
- **Trade-off:** plain Java has no assertions, logging or JSON support, so test code grows fast.
- **References:** [HttpClient](https://docs.oracle.com/en/java/javase/25/docs/api/java.net.http/java/net/http/HttpClient.html),
  [RFC 9110 HTTP Semantics](https://www.rfc-editor.org/rfc/rfc9110).

## Lesson 2: Unirest

Code: `lesson02_unirest/UnirestTest`

1. **What is Unirest?** A small fluent HTTP client: `Unirest.get(url).asJson()`.
2. **Why did this repo move from `com.mashape.unirest` to `com.konghq`?** The old artifact had
   its last release in 2016 and pulled in old Apache HttpClient code. Kong's Unirest 4 is the
   maintained successor, built on the JDK `HttpClient`.
3. **Why does Unirest 4 need `unirest-modules-jackson`?** Its core has no JSON parser;
   the module plugs Jackson (or Gson) in.
4. **What is the risk of the static `Unirest` object?** It is one shared, global client and
   config. Tests that change its config affect each other; `Unirest.spawnInstance()` gives an
   isolated client.
5. **Unirest or Rest Assured for testing?** Rest Assured: it adds assertions, specs, logging and
   GPath. Unirest suits application code that only needs to call an API.

- **References:** [Unirest-Java docs](https://kong.github.io/unirest-java/).

## Lesson 3: Rest Assured requests and checks

Code: `lesson03_restassured/*`

**Beginner**

1. **What do `given()`, `when()` and `then()` hold?** `given` the request set-up (headers,
   params, body), `when` the call (`get`, `post`), `then` the checks.
2. **What is `baseURI`?** The common start of every URL, so tests only write the path.
3. **How do you check a status code and a field?**
   `.then().statusCode(200).body("name", equalTo("Ada Lovelace"))`.

**Intermediate**

4. **PUT or PATCH?** PUT replaces the whole resource (fields you leave out are gone), PATCH
   changes only what you send. `PutPatchDeleteTest` shows both.
5. **What does idempotent mean?** Sending the same request twice leaves the same state as
   once. GET, PUT and DELETE are idempotent; POST is not; PATCH may or may not be.
6. **DELETE returns 200 here and 204 on reqres.in. Which is right?** Both. 200 may carry a
   body, 204 must not. Assert what the API's contract documents.
7. **Why log `ifValidationFails()` instead of `all()`?** Logs stay short when tests pass, and
   tokens or personal data are printed less often.
8. **How do you pass a value from one call to the next?** `extract().path("id")` or
   `extract().as(MyClass.class)`, then use it in the next request
   (`ResponseValidationTest.extractValuesForTheNextStep`).
9. **Hard or soft assertions?** Hard stops at the first failure, which suits dependent checks.
   TestNG's `SoftAssert` collects every failure, which suits many independent fields on one
   response. Always end with `assertAll()`.

**Advanced**

10. **Why is `RestAssured.baseURI = ...` risky?** It is a static, global setting. In parallel
    runs one test overwrites another's value. Use a `RequestSpecification` per test or class
    (lesson 9).
11. **What changed in Rest Assured 7?** It uses the JDK HTTP client by default (Apache HttpClient is optional), needs Java 17 or newer,
    and `jsonPath()` lives in the `json-path-gpath` artifact.
12. **The original POST had no `Content-Type`. Why did it pass on reqres.in and fail on
    json-server?** reqres.in accepted the body anyway; json-server, like most frameworks,
    only parses JSON when the header says `application/json` and stored an empty object.
    A test that passes against a lenient server can hide a real client bug.
13. **Is `.time(lessThan(5L), SECONDS)` a performance test?** No. It catches a hung or very slow
    call. Load and latency targets belong in a tool such as k6, Gatling or JMeter.

- **Enterprise scenario:** a team's suite is green locally and red in CI. Cause: tests set
  `RestAssured.baseURI` and CI runs classes in parallel. Fix: request specs, no global state.
- **References:** [Rest Assured usage guide](https://github.com/rest-assured/rest-assured/wiki/Usage),
  [Hamcrest](https://hamcrest.org/JavaHamcrest/).

## Lesson 4: request bodies

Code: `lesson04_requestbodies/*`

1. **Name the ways to build a JSON body.** A string or text block, a `Map`, an org.json
   `JSONObject`, a POJO, a file, a template with placeholders.
2. **Which one when?** Text block for fixed examples, `Map` for small dynamic bodies, POJO for
   anything reused, file or template for large bodies that non-developers edit.
3. **How do you read a key with a space in GPath?** Quote it: `body("'First Name'", ...)`.
4. **Why did the template use `Pattern.quote`, and what replaced it?** `replaceAll` treats its
   first argument as a regex, and `{` is special. `String.replace` swaps plain text, so no
   quoting is needed.
5. **Why not send a fixed `id`?** json-server, like most APIs, refuses a duplicate id, so the
   second run fails. Let the server assign ids and read them back.
6. **Why not read a test file from `../RestAssuredLearnings/body.json`?** It only works from
   one folder on one machine. Read from the classpath (`getResourceAsStream("/payloads/...")`).

- **Trade-off:** files and templates keep data out of code but hide what a test sends; a POJO
  is type-safe but needs a class per shape.

## Lesson 5: POJOs

Code: `lesson05_pojo/*`, `lesson05_pojo/model/*`

**Beginner**

1. **What are serialisation and deserialisation?** Java object to JSON, and JSON back to a
   Java object.
2. **How does Jackson name the JSON keys?** After the getters: `getFirstName()` becomes
   `firstName`, unless `@JsonProperty` says otherwise.

**Intermediate**

3. **Why does Jackson need a no-argument constructor?** It creates the object first and then
   calls the setters. Records are the exception: Jackson calls their canonical constructor.
4. **What does `@JsonIgnoreProperties(ignoreUnknown = true)` do, and when should you avoid it?**
   It skips fields the class doesn't know, so a backwards-compatible API change doesn't break
   tests. Leave it off when a test should notice new fields, for example a data-leak check.
5. **How do you map an awkward API name such as `h_No`?** `@JsonProperty("h_No")` on a field
   with a good Java name (`houseNumber`), as in `Address`.
6. **How do you read a JSON array into `List<User>`?** `extract().as(new TypeRef<List<User>>() {})`.
   Java erases generics at run time, so `List<User>.class` can't exist; `TypeRef` keeps the type.

**Advanced**

7. **Why are records a good fit for response models?** Immutable, `equals` for free (one
   `assertEquals` compares a whole object), no boilerplate.
8. **Object Mother or Builder for test data?** Object Mother (`Students`) gives named,
   ready-made objects ("a student with an address"). A Builder suits many optional fields and
   one-off variations. Large suites often combine them: the mother returns a pre-filled builder.
9. **Why did `StudentWithAddress` change to extend `SimpleStudent`?** The six shared fields were
   copied three times. Inheritance removes the copies (DRY); the JSON is unchanged.
10. **Lombok?** It removes getters and setters with annotations. Teams like the brevity; the
    cost is an annotation processor and IDE plugin. Records cover many cases without it.

- **References:** [Jackson annotations](https://github.com/FasterXML/jackson-annotations/wiki/Jackson-Annotations),
  [Rest Assured object mapping](https://github.com/rest-assured/rest-assured/wiki/Usage#object-mapping).

## Lesson 6: parsing responses

Code: `lesson06_parsing/*`

1. **Why are there two "JsonPath" libraries?** Rest Assured's `JsonPath` uses Groovy GPath
   (`data[5].employee_name`, `findAll { it.age > 60 }`). Jayway JsonPath uses the standard
   JSONPath syntax (`$.data[5].employee_name`, `$..winnerId`, `[?(@.age > 60)]`), close to
   RFC 9535 and used by Postman, Karate and many online evaluators.
2. **What does `..` do in JSONPath?** A deep scan: it finds a key at any depth.
3. **How do you count items that match a condition in GPath?**
   `data.findAll { it.employee_age > 60 }.size()`.
4. **`getList("winners")` returned maps, not strings. Why?** Each item is a JSON object, which
   Rest Assured returns as a `Map`. Declare the type you really get, or read one field
   (`winners.winnerId`).
5. **Performance tip?** Parse once and run many queries: `JsonPath.parse(json)` or keep the
   `JsonPath` object, instead of re-parsing the body for every value.

- **References:** [RFC 9535 JSONPath](https://www.rfc-editor.org/rfc/rfc9535),
  [Jayway JsonPath](https://github.com/json-path/JsonPath),
  [Groovy GPath](https://groovy-lang.org/processing-xml.html#_gpath).

## Lesson 7: JSON libraries

Code: `lesson07_jsonfiles/*`

1. **json-simple, org.json, Jackson or Gson?** Jackson for anything serious (fast, complete,
   Spring's and Rest Assured's default). Gson is small and simple but in maintenance mode.
   org.json is fine for quick tree work. json-simple is only worth knowing for old code.
2. **Why does json-simple return `Long` for `27`?** It reads every whole number as `Long`.
   Casting to `Integer` throws `ClassCastException`.
3. **Why does json-simple give "unchecked" warnings?** Its `JSONObject` and `JSONArray` extend
   raw `HashMap` and `ArrayList`.
4. **What is Jackson's tree model?** `ObjectMapper.readTree()` returns a `JsonNode` you walk
   without a class, like org.json's `JSONObject`.
5. **Is `ObjectMapper` thread-safe?** Yes once configured; create one and reuse it.

- **References:** [Jackson databind](https://github.com/FasterXML/jackson-databind), [Gson](https://github.com/google/gson).

## Lesson 8: JSON Schema

Code: `lesson08_schema/JsonSchemaValidationTest`, `src/test/resources/schemas/`

1. **What does a schema check that a field check doesn't?** The contract: which fields must be
   there, their types and limits, for every item of a list, in one assertion.
2. **What does `additionalProperties: false` change?** Unknown fields fail validation. Strict
   catches leaks of extra data; open (`true`) tolerates backwards-compatible additions. Pick on
   purpose.
3. **Which drafts does Rest Assured 7 support?** Its module uses the networknt validator, which
   supports drafts 4, 6, 7, 2019-09 and 2020-12 and picks one from `$schema`.
4. **Schema test or contract test?** A schema test checks one provider's response shape.
   Consumer-driven contracts (Pact) check that what each consumer needs is still provided;
   see RestAssuredFramework_Project.
5. **Why keep a negative schema test?** It proves the schema actually rejects a broken
   response. A schema that accepts anything passes every test.

- **References:** [JSON Schema](https://json-schema.org/learn/getting-started-step-by-step),
  [networknt validator](https://github.com/networknt/json-schema-validator).

## Lesson 9: specs, filters and data-driven tests

Code: `lesson09_reuse/SpecsFiltersAndDataDrivenTest`

1. **What are `RequestSpecBuilder` and `ResponseSpecBuilder` for?** Shared request set-up and
   shared response checks, defined once and applied with `.spec(...)`.
2. **What is a filter?** Code that runs around every request and response: logging, adding an
   auth or correlation-id header, timing, attaching to a report. Filters form a chain
   (Chain of Responsibility); each calls `ctx.next(...)`.
3. **How do you run one test with many data rows in TestNG?** A `@DataProvider` returning
   `Object[][]`; each row becomes a separate test result.
4. **Can a DataProvider run in parallel?** Yes, `@DataProvider(parallel = true)`, as long as the
   test shares no mutable state. The counter in the lesson uses `AtomicInteger` for that reason.
5. **Path parameter or string concatenation?** `get("/users/{id}", id)` URL-encodes the value
   and reads better in logs; concatenation can break on spaces or special characters.

## Lesson 10: live public APIs

Code: `lesson10_live/PublicApiLiveTest`, the `*LiveTest` twin of each lesson class, `.github/workflows/live-api.yml`

1. **Why keep live tests out of the default build?** A public site you don't control can be
   down, slow, rate-limited or changed. That should never block a pull request.
2. **Why JSONPlaceholder?** Free, no key, stable for years. It fakes writes (POST returns 201
   with an id, nothing is stored), so tests can't interfere with each other.
3. **What happened to the course's original sites?** dummy.restapiexample.com redirects to a
   hosting company's "account suspended" page (checked December 2026). reqres.in still
   answers, but only as a shared demo with a low daily limit per address and an invitation to
   register for a key, so CI runners that share addresses would fail. Their lessons moved to
   JSONPlaceholder and DummyJSON, which need no key. The weekly workflow prints the status of each.
4. **How do enterprises handle third-party APIs in tests?** Mock them in the main suite
   (WireMock, a local fixture like `LocalJsonServer`), call the real sandbox in a separate,
   scheduled job, and alert on failures instead of blocking merges.
5. **A live test deletes a user and then reads it: 200. Bug?** Not here: JSONPlaceholder fakes
   writes. Before chaining create, read and delete against a sandbox, check whether it really
   stores data (Restful-Booker does, so `ResponseValidationLiveTest` uses it for the chain).
6. **Rest Assured's `accept(ContentType.JSON)` gets 418 from Restful-Booker. Why?** It sends four
   JSON media types in one `Accept` header, and that API only accepts one. Send
   `header("Accept", "application/json")`.

---

## Lesson 11: beyond JSON

Code: `lesson11_beyond_json/BeyondJsonTest`, `PracticeServer`

1. **How do you test a form login?** `contentType(ContentType.URLENC)` and `formParam(..)`; check the status
   and the `Set-Cookie` header, then send the cookie on the next call.
2. **`cookie(..)` by hand or a `CookieFilter`?** By hand when the test is about the cookie; a filter when a
   flow of calls should behave like a browser session.
3. **Preemptive or challenged Basic auth?** Preemptive sends the header on the first request. The challenged
   form waits for a 401 with `WWW-Authenticate`, which costs a round trip and fails on servers that never ask.
4. **How do you upload and download files?** `multiPart("file", file, mimeType)` (or bytes with a file name),
   plus plain fields as more parts; downloads with `asByteArray()` and a check of `Content-Disposition`.
5. **How do you test SOAP with Rest Assured?** POST the XML envelope with `text/xml` and a `SOAPAction` header,
   then read the body with GPath: the namespace prefixes drop out of the path. A SOAP fault is HTTP 500 with a
   `faultstring`. SoapUI and ReadyAPI are the usual GUI tools for the same job.
6. **Why set timeouts?** Without them a hanging server hangs the build. Rest Assured 7 sets them on
   `HttpClientConfig` (`connectTimeout`, `readTimeout`) for the JDK and Apache 5 clients alike.

---

## Lesson 15: parallel tests

Code: `lesson15_parallel/ParallelTestsTest`

1. **Tests pass alone and fail together. Where do you look first?** At what they share: static settings such as
   `RestAssured.baseURI`, and records on the server.
2. **How do you make test data safe for parallel runs?** Each test creates its own record with a unique id and checks
   only that one, never a total or "the first in the list".
3. **How many threads?** More is not always faster. The API under test has limits too, and a test that fails because
   the API is overloaded tells you nothing about the feature.

## Real enterprise scenarios

Practise explaining each in two minutes: the problem, how you found it, the fix, what you
would do to prevent it.

1. **A test passes against staging but the real client fails.** The test never sent
   `Content-Type: application/json`, and staging was lenient. Lesson 3, question 12.
2. **The suite hangs in CI for six hours.** A test waited for keyboard input (`Scanner(System.in)`),
   or a call had no timeout. Fix: no interactive input in tests; timeouts everywhere.
3. **Tests pass alone and fail together.** Shared state: a global `baseURI`, a fixed id, or one
   test deleting data another reads. Fix: per-class data (as `LocalApiTest` does), unique ids,
   no globals.
4. **A demo API used by 300 tests goes offline.** Every test was coupled to it. Fix: a local
   fixture or mock for the main suite, and a small live smoke job.
5. **A response field changes from number to string and nobody notices for a week.** No schema
   checks. Fix: JSON Schema on key endpoints (lesson 8), contract tests between teams.
6. **A library has a security alert but nobody uses it.** Unused dependencies still ship risk.
   Fix: remove them (this repo dropped nine), and let Dependabot group the rest.

## Common mistakes across all lessons

- Asserting only the status code.
- Printing instead of asserting.
- Disabling a failing test (`enabled = false`) and forgetting it.
- Hard-coded absolute paths or machine-specific jars.
- Real names, addresses or credentials in test data.
- Swapping actual and expected in TestNG's `assertEquals(actual, expected)`.
