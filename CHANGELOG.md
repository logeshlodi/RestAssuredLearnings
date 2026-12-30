# Changelog

All notable changes to this learning project. Dates are YYYY-MM-DD.
Details and the reasons behind each change are in [docs/validation-report.md](docs/validation-report.md)
and [docs/migration-notes.md](docs/migration-notes.md).

## [Unreleased]

### Interview notes (December 29, 2026)
- `docs/interview-prep.md`: new first section, "How to explain this repo in an interview" (two-minute answer,
  design choices, one problem solved, follow-up questions, what I would improve), in the contents list and
  linked from the README's Documentation table.
- README: the technology stack table now shows TestNG 7.13.0 and Unirest 4.14.0, the versions in
  `pom.xml`, and names the sibling repo by its new name, project-rest-assured-api-framework.

### Added
- Lesson 15, `lesson15_parallel`: data rows that run at the same time, and the two usual reasons why tests pass alone
  and fail together (a static setting, shared data), each with its fix. Offline.
- Lesson 13, `lesson13_http_in_depth`: every HTTP case the earlier lessons had not shown yet (HEAD, OPTIONS and 405,
  path and repeated query parameters, pages, API key, bearer token, Digest, redirects, gzip, every common status
  code, `problem+json`, chaining by id and `Location`, 409, 415 and 422, response time), 44 tests offline against a
  new `HttpPracticeServer`.
- Lesson 14, `lesson14_mocking`: WireMock stubs, verification, a reset connection, a slow answer with a read
  timeout, and a scenario. `org.wiremock:wiremock-standalone` 3.13.3 added (test scope), the same version as
  project-rest-assured-api-framework.
- Live twins for lessons 11, 12 and 13 (`BeyondJsonLiveTest`, `OAuthGraphQlLiveTest`, `HttpInDepthLiveTest`,
  57 tests) on httpbin.org, the Duende IdentityServer demo, the Countries GraphQL API, DummyJSON,
  JSONPlaceholder and Restful-Booker, all checked from GitHub Actions on 2026-12-28. The live run is now 99 tests.
- Lesson 12, `lesson12_oauth_graphql`: OAuth 2 client credentials and authorization code, 401 or 403, a filter that
  renews a token, totals in nested JSON, a data-driven create-read-delete, and GraphQL, offline against a new
  `ShopServer`. Topics follow the Udemy course "Rest API Testing (Automation) from Scratch - Rest Assured Java"; the code is new.
- `docs/topic-finder.md`: every topic and where to find it.
- Lesson 11, `lesson11_beyond_json`: a form login with cookies (by hand and with `CookieFilter`), Basic auth,
  multipart upload of a file and of bytes, a file download, XML with GPath and `XmlPath`, a SOAP call and a SOAP
  fault, and connect and read timeouts through `HttpClientConfig`. All 15 tests run offline against a new
  `PracticeServer` on a free local port. Topics follow the bookmarked amuthansakthivel/RestAssuredPractice and
  SoapUIFramework repositories; the code is new. `io.rest-assured:xml-path-gpath` added (test scope).
- A live twin in `lesson10_live` for every lesson class written against a public API, and for
  the 2026 lessons that check the same kind of data: 13 classes, 42 live tests with lesson 10,
  on JSONPlaceholder, DummyJSON and Restful-Booker (no keys). `support.LiveApis` holds the
  addresses, `suites/live-lessons.xml` runs them from an IDE, and the README lists which lesson moved
  where and why.
- The live workflow runs on pull requests that change tests or the pom, and fails if a live test
  is skipped.

### Changed
- Shared naming convention (the same rules as the other learning repos): every lesson package
  (`lesson01_plainjava` to `lesson10_live`) and `support` moved under the base package
  `io.github.logeshlodi.restassured`; Maven coordinates are now `io.github.logeshlodi:learn-rest-assured`
  (were `RestAssuredLearnings:RestAssuredLearnings`).
- `testng.xml` → `suites/lessons.xml`, `testng-live.xml` → `suites/live-lessons.xml`,
  `Reference/data_Base.json` → `reference/data-base.json`, `data/logesh.json` → `data/person.json`
  (the files the JSON lessons write are now `person.json` and `person-jackson.json`), and every
  `docs/*.md` to lowercase kebab-case (`MIGRATION.md` → `migration-notes.md`,
  `LAPTOP-EXAMPLES.md` → `laptop-files.md`).
- Clearer names: `Students.logesh()`, `logeshWithAddress()`, `logeshWithTwoAddresses()` →
  `sampleStudent()`, `studentWithAddress()`, `studentWithTwoAddresses()`; short variables such as
  `jo`, `data`, `record`, `max`, `b`/`off`/`len` → `responseJson`, `filledBody`, `currentName`,
  `highestId`, `bytes`/`offset`/`length`. Test data, endpoints and assertions are unchanged.
- One lesson by path is now `-Dtest='**/lesson05_pojo/**'`.
- dummy.restapiexample.com is suspended and reqres.in is a rate-limited shared demo without a
  key (checked 2026-12-27), so their lessons' live versions use JSONPlaceholder and DummyJSON.
- The classic Unirest program can run against a live API (`-Dapi.base.url=...`): after POST it
  only follows the new user if the server really stored it.
- `lesson02_unirest.classic.UnirestHttpRequestExample`: the laptop version of the original Unirest
  `main` program, on Unirest 4 and the built-in json-server copy. Each call checks its status
  code; `classic.UnirestHttpRequestExampleTest` runs its `main` in every build.
- `docs/laptop-files.md`: where each laptop-files change went.

## [2.0.0] - 2026-12-23

### Added
- Docs: rewritten README, learning roadmap with exercises, interview prep per lesson,
  enterprise notes, setup and troubleshooting, migration notes, validation report.
- GitHub: issue and pull request templates, CODEOWNERS, security policy, contributing guide,
  dependency-review workflow, VS Code recommendations.

## [1.1.0] - 2026-12-23 (PR #6)

### Added
- Lessons 1 to 10 as numbered packages.
- `JavaHttpClientTest`, `ResponseValidationTest`, `MapAndTextBlockBodiesTest`,
  `PojoDeserializationTest`, `JaywayJsonPathTest`, `JacksonAndGsonTest`,
  `JsonSchemaValidationTest`, `SpecsFiltersAndDataDrivenTest`, `PublicApiLiveTest`.
- `live` profile and a weekly live workflow that also reports which demo sites still answer.
- Gson 2.15.0, Jayway JsonPath 3.0.0, Rest Assured json-schema-validator 7.0.1.

### Changed
- Classes, methods and variables follow Java naming; see the rename table in the migration notes.
- POJOs: private fields, inheritance instead of copied fields, one `Address` with
  `@JsonProperty("h_No")`, a `Students` test-data factory.

## [1.0.0] - 2026-12-23 (PR #4)

### Changed
- Project moved to the repository root; Java 25 with the Maven wrapper.
- Rest Assured 7.0.1, TestNG 7.12.0 on Surefire 3.7.0, Kong Unirest 4.13.3.
- Every example became a test that asserts, running offline against a built-in json-server copy.

### Fixed
- The test that waited for keyboard input; a placeholder that was never filled; missing
  `Content-Type` on JSON bodies; empty header and parameter names; deprecated `new URL(String)`;
  unclosed streams; `List<String>` that held objects; file paths that only worked on one machine.

### Removed
- Nine unused dependencies, generated TestNG reports, Eclipse files, duplicate and invalid data
  files, a third-party book PDF.
- dummy.restapiexample.com (offline) from every example.

### Added
- MIT licence, CI on Linux and Windows plus a real json-server job, Dependabot.

## [0.x] - 2021-11-28 to 2026-12-11

- 2021-11-28: initial course project. 2022-03-18 to 2024-04-18: examples and dependency updates.
- 2026-12-11: Apache POI 5.4.0 security fix; json-simple restored so the project compiled.
