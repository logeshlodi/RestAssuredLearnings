# RestAssuredLearnings

[![Build and test](https://github.com/logeshlodi/RestAssuredLearnings/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/logeshlodi/RestAssuredLearnings/actions/workflows/ci.yml)
[![Live public API](https://github.com/logeshlodi/RestAssuredLearnings/actions/workflows/live-api.yml/badge.svg)](https://github.com/logeshlodi/RestAssuredLearnings/actions/workflows/live-api.yml)
![Java 25](https://img.shields.io/badge/Java-25-blue)
![Rest Assured 7](https://img.shields.io/badge/Rest%20Assured-7.0.1-green)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

The first steps of API testing in Java, in the order they were learned: plain Java HTTP, then
Unirest, then Rest Assured, with three JSON libraries along the way.

Every example is a TestNG test that runs offline against a small copy of
[json-server](https://github.com/typicode/json-server) started inside the test, so
`./mvnw verify` is green on any machine and in CI.

When you are done here, the next step is
[RestAssuredFramework_Project](https://github.com/logeshlodi/RestAssuredFramework_Project):
a full framework with authentication, mocking, BDD, contracts, reporting and a real service.

## Quick start

You need a JDK 25. Maven is not needed: the wrapper (`mvnw`) downloads it.

```bash
git clone https://github.com/logeshlodi/RestAssuredLearnings.git
cd RestAssuredLearnings
./mvnw verify            # Windows: mvnw.cmd verify
```

Reports land in `target/surefire-reports/`.

## The lessons, in learning order

| Lesson | Classes | What it teaches |
| --- | --- | --- |
| 1. Plain Java HTTP | `HttpUrlConnectionTest`, `JavaHttpClientTest` | GET, POST, PUT, DELETE with only the JDK: the old `HttpURLConnection`, then the modern `HttpClient` (sync and async) |
| 2. Unirest | `UnirestTest` | The same calls with a small HTTP library |
| 3. Rest Assured | `GetRequestTest`, `PostRequestTest`, `PutPatchDeleteTest`, `RequestSpecificationStyleTest`, `ResponseValidationTest` | BDD `given/when/then`, every verb, the non-BDD style, headers, Hamcrest matchers, response time, `extract()`, soft assertions |
| 4. Request bodies | `OrgJsonBodiesTest`, `MapAndTextBlockBodiesTest` | org.json objects and arrays, files, templates, a `Map`, a text block, and when to use which |
| 5. POJOs | `PojoSerializationTest`, `PojoDeserializationTest` | Java objects to JSON and back, records, `TypeRef` for lists, `@JsonProperty` |
| 6. Parsing responses | `JsonPathParsingTest`, `JaywayJsonPathTest` | Rest Assured's GPath and the standard JSONPath syntax (filters, deep scan) |
| 7. JSON files and libraries | `JsonSimpleWriteTest`, `JsonSimpleReadTest`, `JacksonAndGsonTest` | json-simple, Jackson and Gson side by side |
| 8. JSON Schema | `JsonSchemaValidationTest` | Checking the shape of a response, and catching a broken contract |
| 9. Reuse | `SpecsFiltersAndDataDrivenTest` | Request and response specifications, filters, path parameters, `@DataProvider` |
| 10. Live API | `PublicApiLiveTest` | The same skills against JSONPlaceholder; skipped by default |

Each lesson is a package, `lesson01_plainjava` to `lesson10_live`, under `src/test/java`.
`testng.xml` lists lessons 1 to 9 in order: right-click it in IntelliJ or Eclipse to run them.

Run one class, or the live lesson:

```bash
./mvnw test -Dtest=PutPatchDeleteTest
./mvnw verify -Plive          # lesson 10, needs internet
```

Classes were renamed in 2026 to follow Java naming. The old names are in each class's Javadoc,
for example `PutPatchDeleteTest` was `RestAssuredLearnings.PutRequestExample`.

## Run against a real json-server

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

## Folder structure

```text
src/test/java/
  lesson01_plainjava/ ... lesson10_live/   one package per lesson
  lesson05_pojo/model/                     the POJOs and the test-data factory (Students)
  support/                                 the local json-server copy and the base test class
src/test/resources/
  db.json                                  the data every test starts with
  payloads/                                request bodies read from files
  data/                                    files for the JSON file lessons
  schemas/                                 JSON Schemas for lesson 8
Reference/                                 the original course's json-server start file
testng.xml                                 lessons 1 to 9 in order, for IDEs
```

## Versions

| Tool | Version |
| --- | --- |
| Java (Temurin) | 25 LTS |
| Maven (through the wrapper) | 3.10.3 |
| Rest Assured | 7.0.1 |
| TestNG / Surefire | 7.12.0 / 3.7.0 |
| Unirest (Kong) | 4.13.3 |
| org.json / json-simple / Jackson / Gson | 20261213 / 1.1.1 / 2.23.1 / 2.15.0 |
| Jayway JsonPath | 3.0.0 |

These match RestAssuredFramework_Project.

## Licence

[MIT](LICENSE). You can copy, change and reuse the examples, keeping the copyright notice.
