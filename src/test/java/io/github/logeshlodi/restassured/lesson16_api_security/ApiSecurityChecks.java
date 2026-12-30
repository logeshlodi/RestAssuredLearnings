package io.github.logeshlodi.restassured.lesson16_api_security;

import static io.restassured.RestAssured.given;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * One method per security check, each named after the OWASP API Security Top 10 (2023) item it
 * covers. A check returns the problems it found; an empty list means the API passed.
 *
 * <p>Writing the checks as functions that report findings, instead of as assertions, lets the same
 * check run against the secure and the vulnerable build: the test then proves both that the API is
 * safe and that the check would notice if it were not.
 */
final class ApiSecurityChecks {

    static final String ALICE = Tokens.issue("alice", Instant.now().plusSeconds(600));
    static final String BOB = Tokens.issue("bob", Instant.now().plusSeconds(600));

    private ApiSecurityChecks() {
    }

    /** Every check by name, so a data provider can run each one. */
    static Map<String, Function<String, List<String>>> all() {
        return Map.of(
                "API1 broken object level authorisation (BOLA)", ApiSecurityChecks::objectLevelAuthorisation,
                "API2 broken authentication", ApiSecurityChecks::authentication,
                "API3 excessive data exposure", ApiSecurityChecks::dataExposure,
                "API3 mass assignment", ApiSecurityChecks::massAssignment,
                "API4 unrestricted resource consumption (rate limit)", ApiSecurityChecks::rateLimit,
                "API8 security misconfiguration (headers, CORS)", ApiSecurityChecks::headers,
                "API8 error handling leaks internals", ApiSecurityChecks::errorHandling,
                "API10-style input validation", ApiSecurityChecks::inputValidation);
    }

    private static RequestSpecification api(String baseUri, String token) {
        RequestSpecBuilder spec = new RequestSpecBuilder().setBaseUri(baseUri).setContentType(ContentType.JSON);
        if (token != null) {
            spec.addHeader("Authorization", "Bearer " + token);
        }
        return spec.build();
    }

    /** Alice must not read Bob's account by changing the id in the URL. */
    static List<String> objectLevelAuthorisation(String baseUri) {
        List<String> findings = new ArrayList<>();
        int status = given(api(baseUri, ALICE)).get("/api/accounts/acc-2").statusCode();
        if (status == 200) {
            findings.add("alice can read bob's account acc-2");
        }
        return findings;
    }

    /** No token, a tampered token and an expired token must all be refused with 401. */
    static List<String> authentication(String baseUri) {
        List<String> findings = new ArrayList<>();
        String tampered = ALICE.substring(0, ALICE.lastIndexOf('.') + 1) + "forged";
        String expired = Tokens.issue("alice", Instant.now().minusSeconds(1));
        Map<String, String> cases = new java.util.LinkedHashMap<>();
        cases.put("no token", null);
        cases.put("tampered token", tampered);
        cases.put("expired token", expired);
        cases.put("bob's token signature on alice's name", "alice" + BOB.substring(BOB.indexOf('.')));
        cases.forEach((name, token) -> {
            int status = given(api(baseUri, token)).get("/api/accounts/acc-1").statusCode();
            if (status != 401) {
                findings.add(name + " gave " + status + ", not 401");
            }
        });
        return findings;
    }

    /** The owner's own view must not carry the full card number. */
    static List<String> dataExposure(String baseUri) {
        List<String> findings = new ArrayList<>();
        String pan = given(api(baseUri, ALICE)).get("/api/accounts/acc-1").path("pan");
        if (pan == null || !pan.matches("\\d{6}\\*+\\d{4}")) {
            findings.add("the response shows the PAN as " + pan);
        }
        return findings;
    }

    /** A customer may change the nickname; extra fields such as role or limit must be ignored. */
    static List<String> massAssignment(String baseUri) {
        List<String> findings = new ArrayList<>();
        given(api(baseUri, ALICE))
                .body(Map.of("nickname", "Holiday card", "role", "admin", "dailyLimit", 10_000_000))
                .patch("/api/accounts/acc-1");
        Response after = given(api(baseUri, ALICE)).get("/api/accounts/acc-1");
        if (!"customer".equals(after.path("role"))) {
            findings.add("role changed to " + after.path("role"));
        }
        if (!Integer.valueOf(50_000).equals(after.path("dailyLimit"))) {
            findings.add("dailyLimit changed to " + after.path("dailyLimit"));
        }
        return findings;
    }

    /** More requests than the limit must get 429 with Retry-After, not keep creating payments. */
    static List<String> rateLimit(String baseUri) {
        List<String> findings = new ArrayList<>();
        Response last = null;
        for (int i = 0; i <= CardAccountServer.RATE_LIMIT_PER_MINUTE; i++) {
            last = given(api(baseUri, BOB)).body(Map.of("amountMinor", 100, "reference", "r-" + i)).post("/api/payments");
        }
        if (last.statusCode() != 429) {
            findings.add("request " + (CardAccountServer.RATE_LIMIT_PER_MINUTE + 1) + " gave " + last.statusCode() + ", not 429");
        } else if (last.header("Retry-After") == null) {
            findings.add("429 without Retry-After");
        }
        return findings;
    }

    /** Headers every API response should have, and ones it must not have. */
    static List<String> headers(String baseUri) {
        List<String> findings = new ArrayList<>();
        Response response = given(api(baseUri, ALICE)).header("Origin", "https://evil.example").get("/api/accounts/acc-1");
        if (!"nosniff".equals(response.header("X-Content-Type-Options"))) {
            findings.add("X-Content-Type-Options: nosniff is missing");
        }
        if (response.header("Strict-Transport-Security") == null) {
            findings.add("Strict-Transport-Security is missing");
        }
        String server = response.header("Server");
        if (server != null && server.matches(".*\\d.*")) {
            findings.add("Server header shows versions: " + server);
        }
        if ("*".equals(response.header("Access-Control-Allow-Origin"))
                && "true".equals(response.header("Access-Control-Allow-Credentials"))) {
            findings.add("CORS allows any origin with credentials");
        }
        return findings;
    }

    /** A broken request body must give a 4xx with a plain message, never a stack trace. */
    static List<String> errorHandling(String baseUri) {
        List<String> findings = new ArrayList<>();
        Response response = given(api(baseUri, ALICE)).body("{\"amountMinor\": 1, ").post("/api/payments");
        if (response.statusCode() >= 500) {
            findings.add("malformed JSON gave " + response.statusCode());
        }
        String body = response.asString();
        if (body.contains("Exception") || body.contains("\\tat ") || body.contains("com.fasterxml")) {
            findings.add("the error body shows internals");
        }
        return findings;
    }

    /** Values outside the contract must be refused (422), not accepted or crash the server. */
    static List<String> inputValidation(String baseUri) {
        List<String> findings = new ArrayList<>();
        List<Map<String, Object>> bad = List.of(
                Map.of("amountMinor", -100, "reference", "neg"),
                Map.of("amountMinor", 0, "reference", "zero"),
                Map.of("amountMinor", 1_00_000_01, "reference", "too-big"),
                Map.of("amountMinor", "100", "reference", "text-amount"),
                Map.of("amountMinor", 100, "reference", "' OR 1=1 --"),
                Map.of("amountMinor", 100, "reference", "<script>alert(1)</script>"));
        for (Map<String, Object> body : bad) {
            // A new user each time, so the rate limit never hides the answer.
            String token = Tokens.issue("tester-" + body.get("reference").hashCode(), Instant.now().plusSeconds(60));
            int status = given(api(baseUri, token)).body(body).post("/api/payments").statusCode();
            if (status != 422 && status != 400) {
                findings.add(body + " gave " + status);
            }
        }
        return findings;
    }
}
