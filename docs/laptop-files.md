# More ways: your earlier laptop examples

The `laptop-files` branch (commit `bddde33`) holds work that was still uncommitted in an
old clone, under the old nested `RestAssuredLearnings/` folder. This page says where each
of those files lives now and what was kept as a second approach.

## Topic map: both ways

| Topic | Modernized lesson (runs in `./mvnw verify`) | Second approach (run by hand) | What is different |
| --- | --- | --- | --- |
| Unirest GET, POST, PUT, DELETE | `lesson02_unirest.UnirestTest` | `lesson02_unirest.classic.UnirestHttpRequestExample` | The lesson is a TestNG test with assertions. The classic one is the original `main` program: four methods that print status and body and stop with an error on a wrong status code. `classic.UnirestHttpRequestExampleTest` runs its `main` in `./mvnw verify`. Both use Kong's Unirest 4. |
| Parsing a response three ways | `lesson06_parsing.JsonPathParsingTest` | (none needed) | The laptop edit to `ResponseParsing_JSONPath` only reordered imports; the lesson already has the same three methods, with assertions. |

## Run the classic program

From the IDE, right-click `UnirestHttpRequestExample` and choose *Run as Java Application*.
It starts the built-in json-server copy on a free port, makes the four calls and stops it.
To use a real json-server instead, add the VM option `-Dapi.base.url=http://127.0.0.1:3000`.

Every build also runs it: `classic.UnirestHttpRequestExampleTest` calls its `main` and checks
that the four calls answer 200, 201, 200 and 200 in that order, and that a wrong status code
stops the program. In CI this runs against the built-in copy (both operating systems) and
against a real json-server 0.17.4 (the "Against a real json-server" job). PUT and DELETE go to
the user that POST just created, so the program can run again and again against the same server.

## Where each laptop file went

| Laptop file | Now |
| --- | --- |
| `RestAssuredLearnings/src/main/java/UsingUnirestHTTPClient/UnirestHttpRequestExample.java` | `src/test/java/io/github/logeshlodi/restassured/lesson02_unirest/classic/UnirestHttpRequestExample.java` (second approach) and `lesson02_unirest/UnirestTest` |
| `RestAssuredLearnings/src/main/java/DataParsing_UsingJSONPath_LocalHost/ResponseParsing_JSONPath.java` | `src/test/java/io/github/logeshlodi/restassured/lesson06_parsing/JsonPathParsingTest.java` (import order only; nothing to add) |
| `RestAssuredLearnings/pom.xml` | `pom.xml` already has every change: Java 25, Kong Unirest 4 (plus the Jackson module it needs), org.json, Gson |
| `.classpath`, `.project`, `.settings/` | Not in Git: Eclipse regenerates them from `pom.xml` (see `.gitignore`) |
