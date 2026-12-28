# Learning roadmap

Ten lessons, about two weeks at an hour a day. Each lesson: read the class Javadoc, run the
class, change one thing and watch a test fail, then do the exercise. Interview questions for
each lesson are in [interview-prep.md](interview-prep.md).

Run one class while you study it:

```bash
./mvnw test -Dtest=GetRequestTest
```

## Stage 1: what an API call really is

### Lesson 1. Plain Java HTTP (`lesson01_plainjava`)

- **Read:** `HttpUrlConnectionTest`, then `JavaHttpClientTest`.
- **Learn:** method, URL, headers, body, status; why `getErrorStream()` exists; timeouts;
  sync versus async.
- **Exercise:** add a test that GETs `/users/999` and asserts 404. Which stream holds the body?

### Lesson 2. Unirest (`lesson02_unirest`)

- **Read:** `UnirestTest`, side by side with `HttpUrlConnectionTest`.
- **Learn:** what a client library saves you; checked versus unchecked exceptions; the risk of
  a static, shared client.
- **Exercise:** rewrite `getReturnsAllUsers` with `Unirest.spawnInstance()` so it uses its own client.
- **More ways:** run `classic.UnirestHttpRequestExample`, the original `main` program, and compare
  it with the test: what does a test give you that printing does not? ([laptop-files.md](laptop-files.md))

## Stage 2: Rest Assured

### Lesson 3. Requests and checks (`lesson03_restassured`)

- **Read:** `GetRequestTest`, `PostRequestTest`, `PutPatchDeleteTest`,
  `RequestSpecificationStyleTest`, then `ResponseValidationTest`.
- **Learn:** `given/when/then`; every verb; PUT versus PATCH; headers and content type;
  Hamcrest collection matchers; GPath `findAll`; `extract()`; soft assertions.
- **Exercise:** remove `.contentType(ContentType.JSON)` from `PostRequestTest` and explain the
  failure. Then put it back.

### Lesson 4. Request bodies (`lesson04_requestbodies`)

- **Read:** `OrgJsonBodiesTest`, `MapAndTextBlockBodiesTest`.
- **Learn:** six ways to build a body and when to use each; reading files from the classpath;
  templates.
- **Exercise:** add a `{{city}}` placeholder to `payloads/friend-template.json` and fill it in.

### Lesson 5. POJOs (`lesson05_pojo`)

- **Read:** the classes in `model/`, then `PojoSerializationTest` and `PojoDeserializationTest`.
- **Learn:** serialisation both ways; `@JsonProperty`; `@JsonIgnoreProperties`; records;
  `TypeRef`; inheritance instead of copied fields; the Object Mother pattern.
- **Exercise:** add a `Course` record and read `/friends/1` into it with only the `courseName`.

### Lesson 6. Parsing responses (`lesson06_parsing`)

- **Read:** `JsonPathParsingTest`, `JaywayJsonPathTest`.
- **Learn:** GPath versus standard JSONPath; filters; deep scan; parse once, query many times.
- **Exercise:** find the highest `employee_salary` in `/employees` with GPath (`max()`) and
  with Jayway (`$.data[*].employee_salary` plus Java's `stream().max`).

## Stage 3: beyond the request

### Lesson 7. JSON files and libraries (`lesson07_jsonfiles`)

- **Read:** `JsonSimpleWriteTest`, `JsonSimpleReadTest`, `JacksonAndGsonTest`.
- **Learn:** four JSON libraries and when each fits; tree model versus object mapping.
- **Exercise:** write the same person with Gson and compare the output with Jackson's.

### Lesson 8. JSON Schema (`lesson08_schema`)

- **Read:** `JsonSchemaValidationTest` and `src/test/resources/schemas/`.
- **Learn:** contracts versus values; required fields; types; strict versus open schemas.
- **Exercise:** set `"additionalProperties": false` in `user.json`, run the test, and decide
  whether strict is right for this API.

### Lesson 9. Specs, filters and data-driven tests (`lesson09_reuse`)

- **Read:** `SpecsFiltersAndDataDrivenTest`.
- **Learn:** request and response specifications; filters; path parameters; `@DataProvider`.
- **Exercise:** write a filter that prints how long each request took.

### Lesson 10. A live public API (`lesson10_live`)

- **Read:** `PublicApiLiveTest`, then the live twin of each earlier lesson (`HttpUrlConnectionLiveTest`,
  `UnirestLiveTest`, `PutPatchDeleteLiveTest` and the rest, listed in the README section
  "Live versions of the lessons"), and `.github/workflows/live-api.yml`.
- **Run:** `./mvnw verify -Plive` (needs internet), or `suites/live-lessons.xml` from the IDE.
- **Learn:** why live checks are separate from the main suite; how a practice API that fakes its
  writes (JSONPlaceholder) differs from one that stores them (Restful-Booker, json-server); what
  to do when a demo site you depend on disappears (dummy.restapiexample.com) or adds a limit (reqres.in).
- **Exercise:** add a test for JSONPlaceholder's `/comments?postId=1`; then compare
  `PutPatchDeleteTest` with `PutPatchDeleteLiveTest` and explain each difference.

### Lesson 11. Beyond JSON (`lesson11_beyond_json`)

- **Read:** `BeyondJsonTest` from top to bottom, then `PracticeServer` to see what each endpoint expects.
- **Run:** `./mvnw test -Dtest=BeyondJsonTest` (offline; the practice API starts on a free local port).
- **Learn:** `formParam` with `ContentType.URLENC`; reading a cookie with `extract().cookie(..)` and
  sending it back, or letting a `CookieFilter` do it; `auth().preemptive().basic(..)`; `multiPart` with a file
  and with bytes; `asByteArray()` for downloads; GPath on XML (`@attribute`, `findAll`, `max`) and `XmlPath`;
  a SOAP envelope from a template, and a SOAP fault; `HttpClientConfig.connectTimeout/readTimeout`.
- **Exercise:** add a `GBP` rate check to the SOAP test, and a test that uploads two files in one request.

### Lesson 12. OAuth 2, nested JSON and GraphQL (`lesson12_oauth_graphql`)

- **Read:** `OAuthNestedJsonGraphQlTest` from top to bottom, then `ShopServer` to see how a token is checked.
- **Run:** `./mvnw test -Dtest=OAuthNestedJsonGraphQlTest` (offline).
- **Learn:** the two OAuth 2 flows you meet most; why a wrong scope is 403 and a missing token is 401; a filter
  that renews an expired token; `collect`, `flatten` and `sum` in GPath; why a GraphQL error still answers 200.
- **Exercise:** change one price in `ShopServer` and read how the totals test fails; then add a test that a
  wrong client secret gives `invalid_client`.

### Lesson 13. HTTP in depth (`lesson13_http_in_depth`)

- **Read:** `HttpInDepthTest` from top to bottom, then `HttpPracticeServer` to see what each endpoint checks.
- **Run:** `./mvnw test -Dtest=HttpInDepthTest` (offline); the live twin is `./mvnw verify -Plive -Dtest=HttpInDepthLiveTest`.
- **Learn:** `head()` and `options()`; `pathParam`, `pathParams`, a repeated `queryParam`, `queryParams(Map)`;
  a loop that follows `next` links; where an API key, a bearer token and Digest credentials go, and why a
  missing one is 401 and a wrong key 403; `redirects().follow(false)` and `redirects().max(n)`; gzip;
  a `@DataProvider` over status codes; passing an id and a `Location` header along; 409, 415 and 422.
- **Exercise:** add `?sort=price` to `/search` in `HttpPracticeServer` and a test that the prices come back in order.

### Lesson 14. Mocking with WireMock (`lesson14_mocking`)

- **Read:** `WireMockBasicsTest`.
- **Run:** `./mvnw test -Dtest=WireMockBasicsTest` (offline).
- **Learn:** `stubFor` with query, header and JSON-body matching; `verify` with a count; `Fault` and
  `withFixedDelay`; scenarios with states.
- **Exercise:** stub a `429` with `Retry-After: 1` the first time and `200` the second time, and write a
  test that retries once.

### Lesson 15. Parallel tests (`lesson15_parallel`)

- **Read:** `ParallelTestsTest`.
- **Run:** `./mvnw test -Dtest=ParallelTestsTest` (offline).
- **Learn:** `@DataProvider(parallel = true)`; why tests that pass alone can fail together; a specification
  instead of `RestAssured.baseURI`; your own record instead of a total.
- **Exercise:** find the lessons that set `RestAssured.baseURI`. Say what would go wrong if their classes ran in
  parallel, then change one of them to a specification.

## What next

This repo is the foundation. The framework level is in
[project-rest-assured-api-framework](https://github.com/logeshlodi/project-rest-assured-api-framework),
following its own [roadmap](https://github.com/logeshlodi/project-rest-assured-api-framework/blob/main/docs/learning-roadmap.md):

| Topic | Where |
| --- | --- |
| Authentication in a framework (Basic, Bearer, OAuth 2.0) | RestAssuredFramework_Project, module 5 |
| Mocking with WireMock in depth (priorities, templates, recording), retries and resilience | module 7 |
| BDD with Cucumber | module 9 |
| Framework design patterns at scale | module 10 |
| A real Spring Boot service, Kafka, Testcontainers, Pact | module 12 |
| Allure reports, parallel runs, quality gates | module 13 |
