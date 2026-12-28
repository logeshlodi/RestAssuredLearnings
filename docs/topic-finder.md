# Find a topic

Every topic in this repository, and where it is. Everything except lesson 10 (the live twins) runs offline.

## Send a request

| I want to... | Look at |
| --- | --- |
| GET, POST, PUT, PATCH, DELETE | [lesson 3, `GetRequestTest`](../src/test/java/io/github/logeshlodi/restassured/lesson03_restassured/GetRequestTest.java) and its neighbours |
| build a body from a Map, text or file | [lesson 4, `MapAndTextBlockBodiesTest`](../src/test/java/io/github/logeshlodi/restassured/lesson04_requestbodies/MapAndTextBlockBodiesTest.java) |
| build a body from a Java object | [lesson 5, `PojoSerializationTest`](../src/test/java/io/github/logeshlodi/restassured/lesson05_pojo/PojoSerializationTest.java) |
| send a form, keep cookies, upload or download a file | [lesson 11, `BeyondJsonTest`](../src/test/java/io/github/logeshlodi/restassured/lesson11_beyond_json/BeyondJsonTest.java) |
| send XML or call SOAP | [lesson 11, `BeyondJsonTest`](../src/test/java/io/github/logeshlodi/restassured/lesson11_beyond_json/BeyondJsonTest.java) |
| HEAD, OPTIONS, path and query parameters | [lesson 13, `HttpInDepthTest`](../src/test/java/io/github/logeshlodi/restassured/lesson13_http_in_depth/HttpInDepthTest.java) |
| read every page of a list | [lesson 13, `HttpInDepthTest`](../src/test/java/io/github/logeshlodi/restassured/lesson13_http_in_depth/HttpInDepthTest.java) |
| follow, stop or limit redirects; read a gzip answer | [lesson 13, `HttpInDepthTest`](../src/test/java/io/github/logeshlodi/restassured/lesson13_http_in_depth/HttpInDepthTest.java) |
| pass an id or a `Location` header to the next request | [lesson 13, `HttpInDepthTest`](../src/test/java/io/github/logeshlodi/restassured/lesson13_http_in_depth/HttpInDepthTest.java) |
| call GraphQL | [lesson 12, `OAuthNestedJsonGraphQlTest`](../src/test/java/io/github/logeshlodi/restassured/lesson12_oauth_graphql/OAuthNestedJsonGraphQlTest.java) |

## Log in

| I want to... | Look at |
| --- | --- |
| Basic auth, a login form | [lesson 11, `BeyondJsonTest`](../src/test/java/io/github/logeshlodi/restassured/lesson11_beyond_json/BeyondJsonTest.java) |
| API key, bearer token, Digest | [lesson 13, `HttpInDepthTest`](../src/test/java/io/github/logeshlodi/restassured/lesson13_http_in_depth/HttpInDepthTest.java) |
| OAuth 2, renew a token, 401 or 403 | [lesson 12, `OAuthNestedJsonGraphQlTest`](../src/test/java/io/github/logeshlodi/restassured/lesson12_oauth_graphql/OAuthNestedJsonGraphQlTest.java) |

## Check the answer

| I want to... | Look at |
| --- | --- |
| status, headers, body, time | [lesson 3, `ResponseValidationTest`](../src/test/java/io/github/logeshlodi/restassured/lesson03_restassured/ResponseValidationTest.java) |
| read values with GPath or JSONPath | [lesson 6, `JsonPathParsingTest`](../src/test/java/io/github/logeshlodi/restassured/lesson06_parsing/JsonPathParsingTest.java), [lesson 6, `JaywayJsonPathTest`](../src/test/java/io/github/logeshlodi/restassured/lesson06_parsing/JaywayJsonPathTest.java) |
| add up values in nested JSON | [lesson 12, `OAuthNestedJsonGraphQlTest`](../src/test/java/io/github/logeshlodi/restassured/lesson12_oauth_graphql/OAuthNestedJsonGraphQlTest.java) |
| every common status code and error body (`problem+json`, 409, 415, 422) | [lesson 13, `HttpInDepthTest`](../src/test/java/io/github/logeshlodi/restassured/lesson13_http_in_depth/HttpInDepthTest.java) |
| turn JSON into Java objects | [lesson 5, `PojoDeserializationTest`](../src/test/java/io/github/logeshlodi/restassured/lesson05_pojo/PojoDeserializationTest.java) |
| check the shape with JSON Schema | [lesson 8, `JsonSchemaValidationTest`](../src/test/java/io/github/logeshlodi/restassured/lesson08_schema/JsonSchemaValidationTest.java) |

## Stop repeating yourself

| I want to... | Look at |
| --- | --- |
| request and response specs, filters | [lesson 9, `SpecsFiltersAndDataDrivenTest`](../src/test/java/io/github/logeshlodi/restassured/lesson09_reuse/SpecsFiltersAndDataDrivenTest.java) |
| one test per data row | [lesson 9, `SpecsFiltersAndDataDrivenTest`](../src/test/java/io/github/logeshlodi/restassured/lesson09_reuse/SpecsFiltersAndDataDrivenTest.java), [lesson 12, `OAuthNestedJsonGraphQlTest`](../src/test/java/io/github/logeshlodi/restassured/lesson12_oauth_graphql/OAuthNestedJsonGraphQlTest.java) |
| set timeouts | [lesson 11, `BeyondJsonTest`](../src/test/java/io/github/logeshlodi/restassured/lesson11_beyond_json/BeyondJsonTest.java) |
| run tests at the same time | [lesson 15, `ParallelTestsTest`](../src/test/java/io/github/logeshlodi/restassured/lesson15_parallel/ParallelTestsTest.java) |

## Fake an API

| I want to... | Look at |
| --- | --- |
| stub an answer, verify what arrived, inject a fault or a delay | [lesson 14, `WireMockBasicsTest`](../src/test/java/io/github/logeshlodi/restassured/lesson14_mocking/WireMockBasicsTest.java) |

## Run it against a live API

| I want to... | Look at |
| --- | --- |
| the live twin of any lesson | [`lesson10_live`](../src/test/java/io/github/logeshlodi/restassured/lesson10_live), `./mvnw verify -Plive` |

## Compare the tools

| I want to... | Look at |
| --- | --- |
| plain Java HTTP | [lesson 1, `JavaHttpClientTest`](../src/test/java/io/github/logeshlodi/restassured/lesson01_plainjava/JavaHttpClientTest.java) |
| Unirest | [lesson 2, `UnirestTest`](../src/test/java/io/github/logeshlodi/restassured/lesson02_unirest/UnirestTest.java) |
| json-simple, Jackson, Gson | [lesson 7, `JacksonAndGsonTest`](../src/test/java/io/github/logeshlodi/restassured/lesson07_jsonfiles/JacksonAndGsonTest.java) |

## In other repositories

| I want to... | Look at |
| --- | --- |
| Cucumber, WireMock in depth, Allure, a full framework | `project-rest-assured-api-framework` |
| test data from Excel | `learn-apache-poi-excel` |
