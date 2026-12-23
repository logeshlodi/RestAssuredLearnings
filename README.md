# RestAssuredLearnings

[![Build and test](https://github.com/logeshlodi/RestAssuredLearnings/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/logeshlodi/RestAssuredLearnings/actions/workflows/ci.yml)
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

## The examples, in learning order

| Step | Class | What it teaches |
| --- | --- | --- |
| 1 | `UsingJavaNet.HttpUrlConnectionExample` | GET, POST, PUT, DELETE with only the JDK, so you see every step |
| 2 | `UsingUnirestHTTPClient.UnirestHttpRequestExample` | The same calls with a small HTTP library |
| 3 | `RestAssuredLearnings.GetRequestExample` | Rest Assured GET: short form, response body, BDD `given/when/then` |
| 3 | `RestAssuredLearnings.PostRequestExample` | POST with a JSON body and `Content-Type` |
| 3 | `RestAssuredLearnings.PutRequestExample` | PUT replaces, PATCH merges, DELETE removes |
| 3 | `RestAssuredLearnings.updateRequest` | The non-BDD style with a `RequestSpecification` |
| 4 | `RestAssuredLearnings_LocalHost.RestAssuredExamples` | Five ways to build a body with org.json, including file templates |
| 5 | `RestAssuredLearnings_LocalHost.PojoExamples` | Sending Java objects (POJOs) as JSON with Jackson |
| 6 | `DataParsing_UsingJSONPath_LocalHost.ResponseParsing_JSONPath` | Reading values with JsonPath and with org.json |
| 7 | `jsonOperations.JsonWriteExamples`, `JsonReadExamples` | Writing and reading JSON files with json-simple |

`testng.xml` lists them in this order: right-click it in IntelliJ or Eclipse to run the suite.

Run one class:

```bash
./mvnw test -Dtest=PutRequestExample
```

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
  UsingJavaNet/                        step 1
  UsingUnirestHTTPClient/              step 2
  RestAssuredLearnings/                step 3
  RestAssuredLearnings_LocalHost/      steps 4 and 5
  DataParsing_UsingJSONPath_LocalHost/ step 6
  jsonOperations/                      step 7
  support/                             the local json-server copy and the base test class
src/test/resources/
  db.json                              the data every test starts with
  payloads/                            request bodies read from files
  data/                                files for the json-simple examples
Reference/                             the original course's json-server start file
testng.xml                             the suite in learning order, for IDEs
```

## Versions

| Tool | Version |
| --- | --- |
| Java (Temurin) | 25 LTS |
| Maven (through the wrapper) | 3.10.3 |
| Rest Assured | 7.0.1 |
| TestNG / Surefire | 7.12.0 / 3.7.0 |
| Unirest (Kong) | 4.13.3 |
| org.json / json-simple / Jackson | 20261213 / 1.1.1 / 2.23.1 |

These match RestAssuredFramework_Project.

## Licence

[MIT](LICENSE). You can copy, change and reuse the examples, keeping the copyright notice.
