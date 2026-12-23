# RestAssuredLearnings

[![Build and test](https://github.com/logeshlodi/RestAssuredLearnings/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/logeshlodi/RestAssuredLearnings/actions/workflows/ci.yml)
[![Live public API](https://github.com/logeshlodi/RestAssuredLearnings/actions/workflows/live-api.yml/badge.svg)](https://github.com/logeshlodi/RestAssuredLearnings/actions/workflows/live-api.yml)
![Java 25](https://img.shields.io/badge/Java-25-blue)
![Rest Assured 7](https://img.shields.io/badge/Rest%20Assured-7.0.1-green)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

API testing in Java from the first HTTP call to reusable Rest Assured specs, in ten small
lessons. It started in 2021 as a course project and was modernized in 2026 without losing the
original learning order.

Every example is a TestNG test that runs offline against a small copy of
[json-server](https://github.com/typicode/json-server) started inside the test, so
`./mvnw verify` is green on any machine and in CI. One opt-in lesson calls a real public API.

## Where this fits

| Repository | Level | Covers |
| --- | --- | --- |
| **RestAssuredLearnings** (this one) | Foundations | HTTP in plain Java, Unirest, Rest Assured requests and checks, request bodies, POJOs, JSONPath, JSON libraries, JSON Schema, specs and filters |
| [RestAssuredFramework_Project](https://github.com/logeshlodi/RestAssuredFramework_Project) | Framework and enterprise | Authentication, WireMock, Cucumber, design patterns at scale, a real Spring Boot service with Kafka and Pact, Allure, parallel runs, quality gates |

Topics already taught in RestAssuredFramework_Project are linked from here rather than repeated.

## Learning objectives

After the ten lessons you will be able to:

- Explain an HTTP request and response, and send one with nothing but the JDK.
- Use Rest Assured for every HTTP method and check status, headers, fields, collections and
  response time.
- Build a request body six ways and choose the right one.
- Turn Java objects into JSON and back, including records and generic lists.
- Read values with Rest Assured's GPath and with standard JSONPath, and know the difference.
- Compare json-simple, org.json, Jackson and Gson.
- Protect an API contract with JSON Schema.
- Remove repetition with request and response specifications, filters and data providers.
- Answer beginner to advanced interview questions on each of these.

## Quick start

Prerequisites: a JDK 25 and Git. Maven is not needed: the wrapper downloads it.

```bash
git clone https://github.com/logeshlodi/RestAssuredLearnings.git
cd RestAssuredLearnings
./mvnw verify            # Windows: mvnw.cmd verify
```

Expect `Tests run: 58, Failures: 0`. Reports are in `target/surefire-reports/`.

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
| 10. Live API | `PublicApiLiveTest` | The same skills against JSONPlaceholder; skipped by default |

Each lesson is a package, `lesson01_plainjava` to `lesson10_live`, under `src/test/java`, and
every class starts with a Javadoc that explains what it teaches and why. Follow
[docs/LEARNING-ROADMAP.md](docs/LEARNING-ROADMAP.md) for an exercise per lesson.

## Running tests

| Goal | Command |
| --- | --- |
| Everything offline | `./mvnw verify` |
| One class | `./mvnw test -Dtest=PutPatchDeleteTest` |
| One method | `./mvnw test -Dtest=PutPatchDeleteTest#patchRequest` |
| One lesson | `./mvnw test -Dtest='lesson05_pojo/**'` |
| Lesson 10 (needs internet) | `./mvnw verify -Plive` |
| Lessons 1 to 9 in order from an IDE | Right-click `testng.xml` > Run |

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
    L["PublicApiLiveTest<br/>(-Plive)"] -.-> P["JSONPlaceholder"]
    S["Maven Surefire 3.7<br/>on the JUnit Platform"] --> T
    S --> L
```

## Folder structure

```text
src/test/java/
  lesson01_plainjava/ ... lesson10_live/   one package per lesson
  lesson05_pojo/model/                     the POJOs and the test-data factory (Students)
  lesson02_unirest/classic/                the original Unirest main program (run by hand)
  support/                                 the local json-server copy and the base test class
src/test/resources/
  db.json                                  the data every test starts with
  payloads/                                request bodies read from files
  data/                                    files for the JSON file lessons
  schemas/                                 JSON Schemas for lesson 8
Reference/                                 the original course's json-server start file
docs/                                      roadmap, interview prep, setup, reports
testng.xml                                 lessons 1 to 9 in order, for IDEs
```

## Configuration

| Setting | Default | How to change |
| --- | --- | --- |
| API under test | A json-server copy on a free local port, fresh per class | `-Dapi.base.url=http://127.0.0.1:3000` |
| Test groups skipped | `live` | `-Plive` runs only `live` |
| Java release | 25 | `maven.compiler.release` in `pom.xml` |

No secrets are needed. Nothing in this repo reads credentials.

## Technology stack

| Tool | Version |
| --- | --- |
| Java (Temurin) | 25 LTS |
| Maven (through the wrapper) | 3.10.3 |
| Rest Assured, json-schema-validator | 7.0.1 |
| TestNG / Surefire / testng-engine | 7.12.0 / 3.7.0 / 1.1.0 |
| Unirest (Kong) | 4.13.3 |
| Jackson / Gson / org.json / json-simple | 2.23.1 / 2.15.0 / 20261213 / 1.1.1 |
| Jayway JsonPath | 3.0.0 |
| CI | GitHub Actions (Linux, Windows, real json-server, weekly live), Dependabot |

The shared versions match RestAssuredFramework_Project.

## Documentation

| Read this | For |
| --- | --- |
| [docs/LEARNING-ROADMAP.md](docs/LEARNING-ROADMAP.md) | The lessons in order, with an exercise each, and what to learn next |
| [docs/INTERVIEW-PREP.md](docs/INTERVIEW-PREP.md) | Beginner to advanced questions per lesson, enterprise scenarios, common mistakes |
| [docs/ENTERPRISE-NOTES.md](docs/ENTERPRISE-NOTES.md) | Why teams use each technique, when not to, and what it costs |
| [docs/SETUP-AND-TROUBLESHOOTING.md](docs/SETUP-AND-TROUBLESHOOTING.md) | Install, IDEs, Docker, CI and fixes for common errors |
| [docs/MIGRATION.md](docs/MIGRATION.md) | What changed in 2026: old to new class names, files and dependencies |
| [docs/VALIDATION-REPORT.md](docs/VALIDATION-REPORT.md) | Scores, test results, file-by-file review, risks, future work |
| [docs/LAPTOP-EXAMPLES.md](docs/LAPTOP-EXAMPLES.md) | More ways: the laptop versions of the examples and where they live now |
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
- A parallel-run example.

See the [validation report](docs/VALIDATION-REPORT.md#future-improvements) for the reasoning.

## Contributing and security

See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).

## Licence

[MIT](LICENSE). You can copy, change and reuse the examples, keeping the copyright notice.
