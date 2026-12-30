# learn-rest-assured

[![Build and test](https://github.com/logeshlodi/learn-rest-assured/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/logeshlodi/learn-rest-assured/actions/workflows/ci.yml)
[![Live public API](https://github.com/logeshlodi/learn-rest-assured/actions/workflows/live-api.yml/badge.svg)](https://github.com/logeshlodi/learn-rest-assured/actions/workflows/live-api.yml)
![Java 25](https://img.shields.io/badge/Java-25-blue)
![Rest Assured 7](https://img.shields.io/badge/Rest%20Assured-7.0.1-green)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

API testing in Java from the first HTTP call to reusable Rest Assured specs, in fourteen small
lessons. It started in 2021 as a course project and was modernized in 2026 without losing the
original learning order.

Every example is a TestNG test that runs offline against a small copy of
[json-server](https://github.com/typicode/json-server) started inside the test, so
`./mvnw verify` is green on any machine and in CI. Every lesson that was written against a public
API also has a live version that calls a free public practice API: `./mvnw verify -Plive`
(see [Live versions of the lessons](#live-versions-of-the-lessons)).

## Where this fits

| Repository | Level | Covers |
| --- | --- | --- |
| **learn-rest-assured** (this one) | Foundations | HTTP in plain Java, Unirest, Rest Assured requests and checks, request bodies, POJOs, JSONPath, JSON libraries, JSON Schema, specs and filters, forms, files, XML, OAuth 2, GraphQL, every common HTTP case, WireMock basics |
| [project-rest-assured-api-framework](https://github.com/logeshlodi/project-rest-assured-api-framework) | Framework and enterprise | Authentication, WireMock, Cucumber, design patterns at scale, a real Spring Boot service with Kafka and Pact, Allure, parallel runs, quality gates |

Topics already taught in RestAssuredFramework_Project are linked from here rather than repeated.

## Learning objectives

After the fourteen lessons you will be able to:

- Explain an HTTP request and response, and send one with nothing but the JDK.
- Use Rest Assured for every HTTP method and check status, headers, fields, collections and
  response time.
- Build a request body six ways and choose the right one.
- Turn Java objects into JSON and back, including records and generic lists.
- Read values with Rest Assured's GPath and with standard JSONPath, and know the difference.
- Compare json-simple, org.json, Jackson and Gson.
- Protect an API contract with JSON Schema.
- Remove repetition with request and response specifications, filters and data providers.
- Test what is not plain JSON: form logins and cookies, Basic auth, file upload and download, XML and SOAP, and timeouts.
- Get an OAuth 2 token two ways, add up nested JSON, and test a GraphQL API.
- Send HEAD and OPTIONS, path and repeated query parameters, read every page of a list, log in with an
  API key, a bearer token or Digest, follow or stop redirects, read a gzip answer, check every common
  status code and error body, and pass an id and a `Location` header from one request to the next.
- Mock an API with WireMock: stubs, verification, faults, delays and scenarios.
- Answer beginner to advanced interview questions on each of these.

## Quick start

Prerequisites: a JDK 25 and Git. Maven is not needed: the wrapper downloads it.

```bash
git clone https://github.com/logeshlodi/learn-rest-assured.git
cd learn-rest-assured
./mvnw verify            # Windows: mvnw.cmd verify
```

Expect `Tests run: 137, Failures: 0`. Reports are in `target/surefire-reports/`.

## The lessons, in learning order

| Lesson | Classes | What it teaches |
| --- | --- | --- |
| 1. Plain Java HTTP | `HttpUrlConnectionTest`, `JavaHttpClientTest` | GET, POST, PUT, DELETE with only the JDK: the old `HttpURLConnection`, then the modern `HttpClient` (sync and async) |
| 2. Unirest | `UnirestTest`, `classic.UnirestHttpRequestExample` | The same calls with a small HTTP library; the classic one is the original `main` program |
| 3. Rest Assured | `GetRequestTest`, `PostRequestTest`, `PutPatchDeleteTest`, `RequestSpecificationStyleTest`, `ResponseValidationTest` | BDD `given/when/then`, every verb, the non-BDD style, headers, Hamcrest matchers, response time, `extract()`, soft assertions |
| 4. Request bodies | `OrgJsonBodiesTest`, `MapAndTextBlockBodiesTest` | org.json objects and arrays, files, templates, a `Map`, a text block, and when to use which |
| 5. POJOs | `PojoSerializationTest`, `PojoDeserializationTest` | Java objects to JSON and back, records, `TypeRef` for lists, `@JsonProperty` |
| 6. Parsing responses | `JsonPathParsingTest`, `JaywayJsonPathTest` | Rest Assured's GPath and the standard JSONPath syntax (filters, deep scan) |
| 7. JSON files and libraries | `JsonSimpleWriteTest`, `JsonSimpleReadTest`, `JacksonAndGsonTest` | json-simple, Jackson and Gson side by side |
| 8. JSON Schema | `JsonSchemaValidationTest` | Checking the shape of a response, and catching a broken contract |
| 9. Reuse | `SpecsFiltersAndDataDrivenTest` | Request and response specifications, filters, path parameters, `@DataProvider` |
| 10. Live API | `PublicApiLiveTest`, and one `*LiveTest` per lesson class below | The same skills against live public APIs; skipped by default, run with `-Plive` |
| 11. Beyond JSON | `lesson11_beyond_json/BeyondJsonTest`, `PracticeServer` | Form login and cookies (`CookieFilter`), Basic auth, multipart upload, file download, XML with GPath and `XmlPath`, a SOAP call and its fault, connect and read timeouts |
| 12. OAuth 2 and GraphQL | `lesson12_oauth_graphql/OAuthNestedJsonGraphQlTest`, `ShopServer` | Client-credentials and authorization-code tokens, 401 or 403, a filter that renews a token, totals in nested JSON, create-read-delete per data row, GraphQL queries, mutations and errors |
| 13. HTTP in depth | `lesson13_http_in_depth/HttpInDepthTest`, `HttpPracticeServer` | HEAD, OPTIONS and 405; `pathParam`, repeated and encoded query parameters; following `next` links through every page; API key in a header or the query; bearer token; Digest; redirects followed, stopped and limited; gzip; one data row per common status code; `problem+json`; create-read-update-delete passing the id and `Location`; 409, 415 and 422; response time |
| 14. Mocking | `lesson14_mocking/WireMockBasicsTest` | WireMock stubs on method, query, header and JSON body; `verify`; a reset connection; a slow answer and a read timeout; a scenario that answers differently the second time |
| 15. Parallel tests | `lesson15_parallel/ParallelTestsTest` | A parallel `@DataProvider`; why a static `baseURI` and a shared total break tests that run together, and what to use instead |
| 16. API security | `lesson16_api_security/ApiSecurityTest`, `CardAccountServer` | OWASP API Top 10 checks (BOLA, broken authentication, data exposure, mass assignment, rate limits, headers and CORS, error leaks, input validation), each proven against a secure and a vulnerable build ([notes](docs/api-security-testing.md)) |
| 17. Contract testing | `lesson17_contract_testing/CardStatusConsumerPactTest`, `CardStatusProviderPactTest` | Pact consumer-driven contracts: matchers, provider states, a contract file, provider verification ([notes](docs/contract-testing.md)) |

Looking for one thing? [docs/topic-finder.md](docs/topic-finder.md) lists every topic and where it is.

Each lesson is a package, `lesson01_plainjava` to `lesson17_contract_testing`, under
`src/test/java/io/github/logeshlodi/restassured` (the base package `io.github.logeshlodi.restassured`), and
every class starts with a Javadoc that explains what it teaches and why. Follow
[docs/learning-roadmap.md](docs/learning-roadmap.md) for an exercise per lesson.

## Running tests

| Goal | Command |
| --- | --- |
| Everything offline | `./mvnw verify` |
| One class | `./mvnw test -Dtest=PutPatchDeleteTest` |
| One method | `./mvnw test -Dtest=PutPatchDeleteTest#patchRequest` |
| One lesson | `./mvnw test -Dtest='**/lesson05_pojo/**'` |
| Every live example (needs internet) | `./mvnw verify -Plive` |
| One live example | `./mvnw verify -Plive -Dtest=PutPatchDeleteLiveTest` |
| The classic Unirest program on a live API | VM option `-Dapi.base.url=https://jsonplaceholder.typicode.com` |
| Lessons 1 to 9 in order from an IDE | Right-click `suites/lessons.xml` > Run |
| Every live example from an IDE | Right-click `suites/live-lessons.xml` > Run |

### Run against a real json-server

The original course started json-server by hand. That still works, and CI checks it on every
change. You need Node.js.

```bash
cp src/test/resources/db.json target/db.json      # a copy, so the tracked file never changes
npx json-server@0.17.4 --host 127.0.0.1 --port 3000 target/db.json
./mvnw verify -Dapi.base.url=http://127.0.0.1:3000
```

The tests change the data, so start json-server on a fresh copy before each run. Use
`127.0.0.1`, not `localhost`: on current Node.js versions json-server can listen on the IPv6
address only, and Java then gets "Connection refused".

## Live versions of the lessons

The course called public demo APIs. In December 2026 two of them no longer worked for CI:
dummy.restapiexample.com redirects to a hosting company's "account suspended" page, and
reqres.in answers only as a shared demo with a low daily limit per address unless you register
for a key (keys never go in this repository). Each lesson that used them, plus the 2026 lessons
that check the same kind of data, has a live twin in `lesson10_live` on a free practice API that
needs no account or key. The local lessons stay the offline default; the live twins make the
same calls and teach the same point. GitHub Actions runs them all (`live-api.yml`) every Monday,
on pull requests that change tests, and on demand, and fails if any is skipped.

| Lesson class (offline) | Written for | Live twin (`-Plive`) | Live API now |
| --- | --- | --- | --- |
| `HttpUrlConnectionTest` | dummy.restapiexample.com | `HttpUrlConnectionLiveTest` | JSONPlaceholder `/users` |
| `JavaHttpClientTest` | the local copy (2026) | `JavaHttpClientLiveTest` | JSONPlaceholder `/users`, `/posts` |
| `UnirestTest` | dummy.restapiexample.com | `UnirestLiveTest` | JSONPlaceholder `/users` |
| `classic.UnirestHttpRequestExample` | dummy.restapiexample.com | `UnirestClassicLiveTest` | JSONPlaceholder `/users` |
| `GetRequestTest` | reqres.in, google.co.in | `GetRequestLiveTest` | JSONPlaceholder `/users` |
| `PostRequestTest` | reqres.in | `PostRequestLiveTest` | JSONPlaceholder `/users` |
| `PutPatchDeleteTest` | reqres.in | `PutPatchDeleteLiveTest` | JSONPlaceholder `/users/2` |
| `RequestSpecificationStyleTest` | dummy.restapiexample.com | `RequestSpecificationStyleLiveTest` | JSONPlaceholder `/users/4` |
| `ResponseValidationTest` | the local copy (2026) | `ResponseValidationLiveTest` | JSONPlaceholder, DummyJSON `/users`, Restful-Booker `/booking` |
| `JsonPathParsingTest` | dummy.restapiexample.com and the course json-server | `JsonPathParsingLiveTest` | JSONPlaceholder, DummyJSON `/users` |
| `JaywayJsonPathTest` | the local copy (2026) | `JaywayJsonPathLiveTest` | DummyJSON `/users`, JSONPlaceholder `/users` |
| `JsonSchemaValidationTest` | the local copy (2026) | `JsonSchemaValidationLiveTest` | JSONPlaceholder `/users` (own schemas) |
| `SpecsFiltersAndDataDrivenTest` | the local copy (2026) | `SpecsFiltersAndDataDrivenLiveTest` | JSONPlaceholder `/users/{id}` |
| `BeyondJsonTest` (lesson 11) | the local `PracticeServer` (2026) | `BeyondJsonLiveTest` | httpbin.org: form echo, `/cookies/set`, `/basic-auth`, multipart `/post`, `/image/png`, `/xml`, `/delay`. The SOAP examples stay offline: public SOAP demos turn away GitHub's runners |
| `OAuthNestedJsonGraphQlTest` (lesson 12) | the local `ShopServer` (2026) | `OAuthGraphQlLiveTest` | Duende IdentityServer demo (client credentials), DummyJSON `/carts`, Countries GraphQL. The authorization-code flow needs a person in a browser, so it stays offline |
| `HttpInDepthTest` (lesson 13) | the local `HttpPracticeServer` (2026) | `HttpInDepthLiveTest` | httpbin.org (query echo, bearer, Digest, redirects, gzip, status codes), JSONPlaceholder (HEAD, OPTIONS, `_page` headers), DummyJSON (`limit`/`skip` pages, `problem+json`), Restful-Booker (token and chained CRUD). No free public API checks an API key without an account, so the live version shows the key arriving through httpbin's echo |
| (lesson 10) | JSONPlaceholder | `PublicApiLiveTest` | JSONPlaceholder `/users`, `/posts` |

Lessons 4 and 5 were written for the course's own json-server (`/friends`), and lesson 7 makes
no HTTP calls; the "Against a real json-server 0.17.4" CI job runs lessons 1 to 9 against the
real json-server. What to expect from the live sites:

- **JSONPlaceholder** fakes writes: POST answers 201 with id 11, PUT and PATCH echo what you
  sent, DELETE answers 200, but nothing is stored. The live twins check that on purpose.
- **DummyJSON** wraps lists in an object (`{"users": [...], "total": 208}`), the shape the
  old employee list had (`{"data": [...]}`).
- **Restful-Booker** really stores a booking, so an id from POST can be read back. It wants a
  single `Accept: application/json` header and answers 200, not 201, to a create.

## Reports

Surefire writes one `.txt` summary and one `.xml` file per class to `target/surefire-reports/`;
CI publishes them as build artifacts. The XML is the JUnit format that Jenkins, Azure Pipelines
and GitHub all read. For HTML reports with every request and response attached, see the Allure
set-up in RestAssuredFramework_Project.

## Architecture

```mermaid
flowchart LR
    T["Lesson tests<br/>(TestNG)"] -->|extends| B["LocalApiTest<br/>base class"]
    B -->|starts per class| F["LocalJsonServer<br/>json-server copy, free port"]
    F -->|seeded from| D[("db.json")]
    T -.->|-Dapi.base.url| J["Real json-server 0.17.4"]
    L["lesson10_live *LiveTest<br/>(-Plive)"] -.-> P["JSONPlaceholder, DummyJSON,<br/>Restful-Booker"]
    S["Maven Surefire 3.7<br/>on the JUnit Platform"] --> T
    S --> L
```

## Folder structure

```text
src/test/java/io/github/logeshlodi/restassured/
  lesson01_plainjava/ ... lesson10_live/   one package per lesson; lesson10_live holds every live test
  lesson05_pojo/model/                     the POJOs and the test-data factory (Students)
  lesson02_unirest/classic/                the original Unirest main program (run by hand)
  support/                                 the local json-server copy, the base test class, the live API addresses
src/test/resources/
  db.json                                  the data every test starts with
  payloads/                                request bodies read from files
  data/                                    files for the JSON file lessons (person.json)
  schemas/                                 JSON Schemas for lesson 8
reference/                                 the original course's json-server start file (data-base.json)
docs/                                      roadmap, interview prep, setup, reports
suites/
  lessons.xml                              lessons 1 to 9 in order, for IDEs
  live-lessons.xml                         every live test, for IDEs
```

## Configuration

| Setting | Default | How to change |
| --- | --- | --- |
| API under test | A json-server copy on a free local port, fresh per class | `-Dapi.base.url=http://127.0.0.1:3000` |
| Test groups skipped | `live` | `-Plive` runs only `live` |
| Live API addresses | `support.LiveApis` | Edit the constants |
| Java release | 25 | `maven.compiler.release` in `pom.xml` |

No secrets are needed. Nothing in this repo reads credentials.

## Technology stack

| Tool | Version |
| --- | --- |
| Java (Temurin) | 25 LTS |
| Maven (through the wrapper) | 3.10.3 |
| Rest Assured, json-schema-validator | 7.0.1 |
| TestNG / Surefire / testng-engine | 7.13.0 / 3.7.0 / 1.1.0 |
| Unirest (Kong) | 4.14.0 |
| Jackson / Gson / org.json / json-simple | 2.23.1 / 2.15.0 / 20261213 / 1.1.1 |
| Jayway JsonPath | 3.0.0 |
| CI | GitHub Actions (Linux, Windows, real json-server, live public APIs weekly and on test changes), Dependabot |

The shared versions match project-rest-assured-api-framework.

## Documentation

| Read this | For |
| --- | --- |
| [docs/learning-roadmap.md](docs/learning-roadmap.md) | The lessons in order, with an exercise each, and what to learn next |
| [docs/interview-prep.md](docs/interview-prep.md) | Beginner to advanced questions per lesson, enterprise scenarios, common mistakes |
| [How to explain this repo](docs/interview-prep.md#how-to-explain-this-repo-in-an-interview) | A two-minute answer, design choices, one problem solved and follow-up questions |
| [docs/enterprise-notes.md](docs/enterprise-notes.md) | Why teams use each technique, when not to, and what it costs |
| [docs/setup-and-troubleshooting.md](docs/setup-and-troubleshooting.md) | Install, IDEs, Docker, CI and fixes for common errors |
| [docs/migration-notes.md](docs/migration-notes.md) | What changed in 2026: old to new class names, files and dependencies |
| [docs/validation-report.md](docs/validation-report.md) | Scores, test results, file-by-file review, risks, future work |
| [docs/laptop-files.md](docs/laptop-files.md) | More ways: the laptop versions of the examples and where they live now |
| [CHANGELOG.md](CHANGELOG.md) | Release history |

## Best practices this repo follows

- Every test asserts; printing is only a learning aid.
- Tests run offline with fresh data per class, so they never depend on each other or on a
  public site.
- JSON requests always send `Content-Type: application/json`.
- No global state in reusable code: lesson 9 replaces `RestAssured.baseURI` with specs.
- Test data is made up, and lives in one place (`db.json`, `Students`).
- Live checks run separately and never block a merge.

## Future enhancements

- An XML lesson with `xmlPath()`.
- Checkstyle and SpotBugs gates.
- Whole test classes in parallel (`parallel="classes"`), once no lesson sets `RestAssured.baseURI`.

See the [validation report](docs/validation-report.md#future-improvements) for the reasoning.

## Contributing and security

See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).

## Licence

[MIT](LICENSE). You can copy, change and reuse the examples, keeping the copyright notice.
