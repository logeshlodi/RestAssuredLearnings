# Modernization and validation report

**Date:** 2026-12-23 · **Baseline:** `master` at `a9c87d3` (Dec 11) · **Delivered in:** PR #4 (build and
fixes), PR #6 (lessons and new examples), and this docs PR.

> **Names in this report are the names of December 23, 2026.** On December 27, 2026 the repository moved to the shared naming convention: the lessons and `support` moved under the base package `io.github.logeshlodi.restassured`, `testng.xml` and `testng-live.xml` became `suites/lessons.xml` and `suites/live-lessons.xml`, `Reference/` became `reference/`, `data/logesh.json` became `data/person.json` and the docs became lowercase kebab-case. See [migration-notes.md](migration-notes.md).

## Executive summary

On the baseline the project compiled, but most of it could not run. Five examples called an
offline site, the Rest Assured tests sat in `src/main` with four of six disabled, one test waited
for keyboard input so a full run never ended, and the build targeted Java 8 one folder below the
repository root. There was no README, licence or CI, and a third-party book PDF was committed.

Now every example is a test that asserts, runs offline in CI on Java 25 on Linux and Windows,
and also passes against a real json-server. The original learning flow is kept and numbered as
lessons 1 to 7, with lessons 8 to 10 and eight new example classes added.

| Area | Before | After | Main reason |
| --- | --- | --- | --- |
| Learning quality | 45 | 88 | Ten ordered lessons, Javadoc on every class explaining why, roadmap with exercises |
| Enterprise readiness | 20 | 80 | Offline fixture, specs instead of globals, schema checks, Linux and Windows CI, live checks kept separate |
| Interview readiness | 25 | 85 | Beginner to advanced Q&A per lesson, scenarios, mistakes, trade-offs, references |
| Code quality | 35 | 86 | Java naming, assertions everywhere, no dead code, no deprecated APIs, closed resources |
| Maintainability | 30 | 87 | Maven wrapper, grouped Dependabot, unused libraries gone, no IDE or report files |
| Documentation | 5 | 88 | README, roadmap, interview prep, enterprise notes, setup, migration notes, this report |
| **Overall** | **27/100** | **86/100** | |

Scores are a reviewer's judgement against the modernization brief's goals, not a tool metric.

## Validation results

| Check | Result |
| --- | --- |
| `./mvnw verify` on Java 25, Ubuntu (GitHub Actions) | **58 tests, 0 failures** |
| `./mvnw verify` on Java 25, Windows (GitHub Actions) | **58 tests, 0 failures** |
| Every test against a real `json-server@0.17.4` (GitHub Actions and locally) | **58 tests, 0 failures** |
| Lesson 10, `-Plive`, against JSONPlaceholder (GitHub Actions) | **4 tests, 0 failures** |
| `-Plive` selects only the live group (local) | Yes, 4 tests |
| **2026-12-27:** every live example, `-Plive` (lesson 10 plus the live twins of lessons 1, 2, 3, 6, 8, 9), GitHub Actions | **42 tests, 0 failures, 0 skipped** against JSONPlaceholder, DummyJSON and Restful-Booker |
| `testng.xml` run directly with TestNG (the IDE path, local) | **58 tests, 58 passes** |
| `-Dtest=Class`, `-Dtest=Class#method` and `-Dtest='lesson05_pojo/**'` (local) | All work as documented; one method needed a fix to run alone (below) |
| Deprecation warnings with `-Xlint:deprecation` | None |
| Local JDK | **JDK 21 only** (`-Dmaven.compiler.release=21`), because JDK 25 couldn't be installed here. GitHub Actions confirms Java 25 (Temurin 25.0.5). |
| Live sites from this environment | **Not reachable** (network policy). Checked from GitHub's runners instead. |
| Docker command in the setup guide | **Not run**: Docker isn't available here. |

**Demo sites, checked from GitHub's runners on 2026-12-23:**

| Site | Status | Decision |
| --- | --- | --- |
| dummy.restapiexample.com | 302, redirects to a hosting page | Replaced by the built-in json-server copy, which serves the same `/employees` shape |
| reqres.in | 200, no API key needed | Kept only as a comparison in Javadoc; the examples use the local copy so CI never depends on it |
| JSONPlaceholder | 200 | Used for lesson 10 |
| Restful-Booker | 201 on `/ping` | Already covered in RestAssuredFramework_Project |
| google.co.in | Not an API | Removed from the GET example |

**Checked again from GitHub's runners on 2026-12-27**, when every lesson written against a
public API got a live twin in `lesson10_live` (see the README section "Live versions of the
lessons"):

| Site | Status | Decision |
| --- | --- | --- |
| dummy.restapiexample.com | 302 to `/cgi-sys/suspendedpage.cgi` (hosting account suspended) | Gone. Its lessons' live twins use JSONPlaceholder (`/users`) and DummyJSON (`/users`, the same wrapped-list shape) |
| reqres.in | 200 and 201 without a key, but as a "shared demo" with `x-ratelimit-limit: 40` a day and a message to get a personal key | Not used live: CI runners share addresses, and keys never go in this repo. Its lessons' live twins use JSONPlaceholder |
| JSONPlaceholder | 200; writes answer 201/200 but nothing is stored | Live target for lessons 1, 2, 3, 6, 8, 9 and 10 |
| DummyJSON | 200, no key | Live target for the wrapped-list examples (lessons 3 and 6) |
| Restful-Booker | 200 on create, and the booking can be read back | Live target for the extract-and-reuse chain (lesson 3); needs a single `Accept: application/json` (418 otherwise) |
| google.co.in | 301 to google.com, a web page | Still not used |

The weekly live workflow repeats this check and fails if any live test is skipped.

## Licence, third-party material and secrets

- **Licence:** none before; MIT added on the owner's decision.
- **Third-party material:** `Reference/API Testing.pdf`, a 146-page book by another author, was
  removed from the files. It is still in commits before Dec 23, because removing it there would
  mean rewriting history.
- **Personal-looking data:** sample people with house numbers, streets and postcodes were
  replaced with made-up ones; an invalid backup file holding more of them was removed.
- **Secrets:** none found in any file or in the git history (searched for keys, tokens,
  passwords, bearer and authorization values).

## File-by-file review

| File | Purpose | Problems found | Change and reason | Breaking? |
| --- | --- | --- | --- | --- |
| `pom.xml` | Build | Java 1.8; Rest Assured 5.4.0; 9 unused libraries; abandoned Unirest; org.json and Jackson only arrived through other libraries | Java 25, Rest Assured 7.0.1, Kong Unirest 4, explicit dependencies, enforcer, `live` profile | Yes: JDK 25 needed |
| `.classpath`, `.project`, `.settings/` | Eclipse metadata | Machine-specific; a jar on `D:\` | Removed; Eclipse regenerates them | No |
| `test-output/` | TestNG reports from 2024 | Generated files in Git | Removed; `.gitignore` | No |
| `HttpUrlConnectionExample` | Plain Java HTTP | Dead site; deprecated `new URL`; unclosed streams; no asserts; ran only DELETE | `HttpUrlConnectionTest`: local API, `URI.toURL()`, try-with-resources, UTF-8, timeouts, four asserted tests | Renamed |
| `UnirestHttpRequestExample` | Unirest | Dead site; abandoned library; no `Content-Type`; no asserts | `UnirestTest` on Unirest 4 | Renamed, imports changed |
| `GetRequestExample` | Rest Assured GET | Two tests disabled; google.co.in; empty `param("", "")` and `header("", "")`; no asserts | `GetRequestTest`: local API, a real query param and header, asserts | Renamed |
| `PostRequestExample` | POST | No `Content-Type`; empty header; status-only check | `PostRequestTest`: content type, body asserts | Renamed |
| `PutRequestExample` | PUT, PATCH, DELETE | No `Content-Type`; `.body()` after `.when()`; reqres-only status codes | `PutPatchDeleteTest`: correct order, proof of delete, PATCH test runs on its own | Renamed |
| `updateRequest` | Non-BDD style | Dead site; class name against Java rules | `RequestSpecificationStyleTest` | Renamed |
| `RestAssuredExamples` | Body building | Four tests disabled; keyboard input hang; placeholder mismatch; unsent second body; `../` file paths; fixed ids; personal-looking data | `OrgJsonBodiesTest` | Renamed |
| `POJO_SimpleJSON`, `POJO_ComplexJSON`, `POJO_ComplexJSON_Array` | POJOs with `main` | Package-private capitalised fields; copied fields; a duplicate unused class; `main` not run by the build | `model/` classes with encapsulation, inheritance, `@JsonProperty`, a `List`, a `Students` factory; tests in `PojoSerializationTest` | Renamed; JSON unchanged |
| `ResponseParsing_JSONPath` | Parsing | Dead site; `List<String>` that held maps; no asserts | `JsonPathParsingTest` | Renamed |
| `JsonWriteExamples`, `JsonReadExamples` | json-simple | Wrote into the project folder; cwd-relative path; unclosed writer; raw iterator | `JsonSimpleWriteTest`, `JsonSimpleReadTest`: `target/`, classpath, UTF-8 | Renamed |
| `*.json` data files | Test data | Duplicates; one invalid; personal-looking data; loose in the root | `src/test/resources/` with `db.json`, `payloads/`, `data/` | Paths changed |
| `Comment to start Json-Server.txt` | Notes | Pointed at `D:\Reports\` | Folded into the README | No |
| `Reference/API Testing.pdf` | A book | Third-party copyright | Removed | No |
| `.gitignore` | Ignore rules | Only `/target/` | Reports, IDE files, OS files, `.env` | No |
| New: `support/LocalJsonServer`, `support/LocalApiTest` | Offline API | | json-server 0.17 copy per test class | |
| New: 8 example classes, 2 schemas | Lessons 1, 3 to 10 | | See the README lesson table | |
| New: CI, live and dependency-review workflows, Dependabot | Automation | | Linux and Windows builds, real json-server job, weekly live check | |
| New: README, `docs/`, `CHANGELOG.md`, `CONTRIBUTING.md`, `SECURITY.md`, `LICENSE`, templates | Documentation and governance | | | |

## Dependency report

| Dependency | Before | After |
| --- | --- | --- |
| rest-assured | 5.4.0 | 7.0.1 |
| json-path (Rest Assured) | 5.4.0 | `json-path-gpath` 7.0.1 |
| json-schema-validator (Rest Assured) | 5.4.0, unused | 7.0.1, used in lesson 8 (networknt 3.0.9 underneath) |
| testng | 7.10.1 | 7.12.0, plus `testng-engine` 1.1.0 and JUnit BOM 6.1.3 |
| unirest-java (com.mashape) | 1.4.9 | replaced by `com.konghq:unirest-java-core` 4.13.3 + `unirest-modules-jackson` |
| org.json | transitive | 20261213, explicit |
| jackson-databind | transitive | 2.23.1, explicit |
| gson | none | 2.15.0 (lesson 7) |
| Jayway json-path | 2.9.0, unused | 3.0.0, used in lesson 6 |
| json-simple | 1.1.1 | 1.1.1, kept to teach it; junit 4.10 still excluded |
| **Removed** | rest-assured-all, spring-mock-mvc, spring-web-test-client, scala-support, kotlin-extensions, xml-path, poi, poi-ooxml | |
| Maven plugins | compiler 3.13.0, surefire 3.2.5 | compiler 3.16.0, surefire 3.7.0, enforcer 3.7.0, jar 3.5.1 |

**Deprecated or abandoned and still present on purpose:** json-simple (no release since 2012),
kept because lesson 7 compares it with modern libraries. `HttpURLConnection` is legacy but not
deprecated, and lesson 1 shows `HttpClient` next to it.

## Code quality report

- **Duplicate code:** three POJOs repeated the same six fields and a duplicate address class
  existed; now inheritance and one `Address`. Test data is built in one factory.
- **Complexity:** every test is one concept and under about 30 lines. The fixture is the only
  larger class (about 250 lines), with one method per HTTP method.
- **Naming:** packages, classes, methods and variables follow Java conventions.
- **Test quality:** 58 offline tests, every one asserting. Tests are isolated per class (fresh
  data, a free port), and the shared-state cases against a real json-server were designed out
  (each class changes its own users).
- **Coverage observations:** this is test code, so line coverage isn't meaningful. Topic coverage
  is in the README lesson table.

## Compatibility report

| Item | Supported |
| --- | --- |
| Java | 25 required (enforced); CI on Temurin 25 |
| Maven | 3.9 or newer; the wrapper uses 3.10.3 |
| Gradle | Not used |
| Node.js | Optional, for the real json-server; CI uses the runner's Node |
| OS | Linux and Windows in CI; macOS expected to work (not tested) |
| Browsers | Not applicable (no UI tests) |
| IDEs | IntelliJ IDEA, Eclipse with TestNG plugin, VS Code with the Java pack |

## Risk report

- **High:** none open.
- **Medium:** the built-in json-server copy could drift from json-server's real behaviour; the
  real-json-server CI job is the guard. JSONPlaceholder, DummyJSON or Restful-Booker could change or add limits; only
  the separate live job depends on them, and it reports each site's status.
- **Low:** json-simple is unmaintained (test scope only, kept for teaching). The removed PDF is
  still in old commits.

## Future improvements

- **High priority:** none needed for the learning goal.
- **Medium:** Checkstyle and SpotBugs gates as in RestAssuredFramework_Project; an XML lesson
  (`xmlPath()`), since some legacy APIs still answer XML.
- **Nice to have:** a parallel-run example (`@DataProvider(parallel = true)` and TestNG parallel
  classes), and Allure reporting. Both already exist in RestAssuredFramework_Project, so linking
  may be better than repeating them.
