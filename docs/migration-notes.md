# Migration notes (2026 modernization)

What changed for anyone with an older clone, an IDE project or notes that use the old names.

## December 27, 2026: shared naming convention

| Before | After |
| --- | --- |
| Packages `lesson01_plainjava` ... `lesson10_live`, `support` at the root of `src/test/java` | The same packages under `io.github.logeshlodi.restassured` (`src/test/java/io/github/logeshlodi/restassured/...`) |
| Maven `RestAssuredLearnings:RestAssuredLearnings` | `io.github.logeshlodi:learn-rest-assured`: re-import `pom.xml` in the IDE |
| `testng.xml`, `testng-live.xml` | `suites/lessons.xml`, `suites/live-lessons.xml` |
| `Reference/data_Base.json` | `reference/data-base.json` |
| `src/test/resources/data/logesh.json` | `src/test/resources/data/person.json` |
| `Students.logesh()`, `logeshWithAddress()`, `logeshWithTwoAddresses()` | `Students.sampleStudent()`, `studentWithAddress()`, `studentWithTwoAddresses()` |
| `docs/MIGRATION.md`, `docs/LAPTOP-EXAMPLES.md` and the other upper-case docs | `docs/migration-notes.md`, `docs/laptop-files.md`, lowercase kebab-case |
| `-Dtest='lesson05_pojo/**'` | `-Dtest='**/lesson05_pojo/**'` |

The tables below describe the 2026 modernization; class names in them are relative to the base package.

## Before you pull

The project moved from `RestAssuredLearnings/RestAssuredLearnings/` to the repository root.
Delete the old IDE project and import `pom.xml` again. Eclipse's `.classpath`, `.project` and
`.settings/` are no longer in Git; Eclipse regenerates them.

## Build changes

| Before | After | What to do |
| --- | --- | --- |
| Java 1.8 | Java 25 | Install JDK 25 |
| System Maven | Maven wrapper 3.10.3 | Use `./mvnw` (Windows `mvnw.cmd`) |
| Code in `src/main/java` | `src/test/java` | Nothing, if you run through Maven or the IDE |
| `testng.xml` run by Surefire | Surefire 3.7 picks up `*Test` classes | Use `-Dtest=...`; `testng.xml` (now `suites/lessons.xml`) is for IDEs |
| json-simple jar from `D:\Automation Dependency\...` | From Maven Central | Nothing |
| A json-server started by hand on port 3000 | Built-in copy, started by each test class | Nothing; for the real one use `-Dapi.base.url=http://127.0.0.1:3000` |

## Breaking dependency changes

| Library | Before | After | Code change |
| --- | --- | --- | --- |
| Rest Assured | 5.4.0 | 7.0.1 | `json-path` is now the `json-path-gpath` artifact; imports unchanged |
| Unirest | `com.mashape.unirest:unirest-java` 1.4.9 | `com.konghq:unirest-java-core` 4.13.3 + `unirest-modules-jackson` | Imports change to `kong.unirest.core.*`; `UnirestException` is gone |
| TestNG | 7.10.1 | 7.12.0 (+ `testng-engine` 1.1.0) | None |

Removed because nothing used them: `rest-assured-all`, `spring-mock-mvc`,
`spring-web-test-client`, `scala-support`, `kotlin-extensions`, `xml-path`, Apache POI.
`json-schema-validator` and Jayway JsonPath were also unused; they came back in lessons 8 and 6.

## Class renames

| Old (2021 to 2024) | New |
| --- | --- |
| `UsingJavaNet.HttpUrlConnectionExample` | `lesson01_plainjava.HttpUrlConnectionTest` |
| `UsingUnirestHTTPClient.UnirestHttpRequestExample` | `lesson02_unirest.UnirestTest`; the `main` program is kept as `lesson02_unirest.classic.UnirestHttpRequestExample` |
| `RestAssuredLearnings.GetRequestExample` | `lesson03_restassured.GetRequestTest` |
| `RestAssuredLearnings.PostRequestExample` | `lesson03_restassured.PostRequestTest` |
| `RestAssuredLearnings.PutRequestExample` | `lesson03_restassured.PutPatchDeleteTest` |
| `RestAssuredLearnings.updateRequest` | `lesson03_restassured.RequestSpecificationStyleTest` |
| `RestAssuredLearnings_LocalHost.RestAssuredExamples` | `lesson04_requestbodies.OrgJsonBodiesTest` |
| `RestAssuredLearnings_LocalHost.POJO_SimpleJSON` | `lesson05_pojo.model.SimpleStudent` |
| `RestAssuredLearnings_LocalHost.POJO_ComplexJSON` | `lesson05_pojo.model.StudentWithAddress` |
| `RestAssuredLearnings_LocalHost.POJO_ComplexJSON_Array` | `lesson05_pojo.model.StudentWithAddresses` |
| `POJO_ComplexAddress`, `POJO_ComplexAddress_Array` | `lesson05_pojo.model.Address` (one class) |
| The three POJO `main` methods | `lesson05_pojo.PojoSerializationTest` |
| `DataParsing_UsingJSONPath_LocalHost.ResponseParsing_JSONPath` | `lesson06_parsing.JsonPathParsingTest` |
| `jsonOperations.JsonWriteExamples` | `lesson07_jsonfiles.JsonSimpleWriteTest` |
| `jsonOperations.JsonReadExamples` | `lesson07_jsonfiles.JsonSimpleReadTest` |

Method names moved to lowerCamelCase (`SampleGetRequest` is `sampleGetRequest`,
`ExistingJson_Varaiable` is `bodyFromTemplate`).

## Files

| Old | New |
| --- | --- |
| `body.json` | `src/test/resources/payloads/body.json` |
| `JsonVaraiableFile.json` | `src/test/resources/payloads/friend-template.json` (now with `{{Experience}}`) |
| `logesh.json` | `src/test/resources/data/person.json` (read from the classpath; written copies go to `target/`) |
| `Reference/data.json` | `src/test/resources/db.json` (made-up people, plus `users` and `employees`) |
| `data.json`, `Reference/data_BK.json` | Removed: a duplicate, and an invalid backup with personal-looking data |
| `Comment to start Json-Server.txt` | The README section "Run against a real json-server" |
| `Reference/API Testing.pdf` | Removed: a third-party book (still in old commits) |
| `test-output/` | Removed: generated reports |

## Behaviour changes in the examples

- Every test asserts; none is disabled. A test that used to pass by printing can now fail.
- JSON requests send `Content-Type: application/json`.
- No request sends a fixed `id`; the server assigns it.
- DELETE expects 200 (json-server), not 204 (reqres.in).
