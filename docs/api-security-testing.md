# Lesson 16: API security testing

Code: `src/test/java/.../lesson16_api_security`. Run: `./mvnw test -Dtest=ApiSecurityTest`.

Functional tests ask whether the API works for the right user. Security tests ask whether it refuses
everyone else and everything else. The checks here follow the
[OWASP API Security Top 10 (2023)](https://owasp.org/API-Security/editions/2023/en/0x11-t10/) and run
in every build against a local card-account API (`CardAccountServer`).

The server comes in two builds. `SECURE` does the right thing; `VULNERABLE` has one classic mistake
per check. `ApiSecurityTest` runs each check against both: the secure build must produce no findings,
and the vulnerable build must produce at least one. A security check you have never seen fail proves
very little.

| Check (`ApiSecurityChecks`) | OWASP item | The vulnerable build | What the test sends |
|---|---|---|---|
| `objectLevelAuthorisation` | API1 BOLA | returns any account by id | alice's token, bob's account id |
| `authentication` | API2 | accepts unverifiable tokens | no token, tampered signature, expired token, a signature moved to another user |
| `dataExposure` | API3 | returns the full PAN | the owner's own request; the PAN must be masked |
| `massAssignment` | API3 (BOPLA) | copies every field of the PATCH body | nickname plus `role: admin` and a new `dailyLimit` |
| `rateLimit` | API4 | no limit | one request more than the limit; expects 429 and `Retry-After` |
| `headers` | API8 | version banner, wildcard CORS with credentials, no `nosniff`, no HSTS | a normal request with a foreign `Origin` |
| `errorHandling` | API8 | stack trace in a 500 | malformed JSON |
| `inputValidation` | API8/API10 | accepts anything | negative, zero, too large and text amounts; SQL and script in a reference |

Why 404 and not 403 for another user's account? A 403 confirms the id exists, which lets an attacker
enumerate accounts. Many teams return 404 for objects the caller may not see; both are acceptable as
long as the data does not leak. Agree it with the security team and test for that one answer.

## What else belongs in an API security test plan

- **Function-level authorisation (API5):** a customer token calling admin endpoints (`DELETE`,
  `/admin/*`), and methods the API does not offer.
- **Business-flow abuse (API6):** buying a limited item a thousand times, replaying a refund,
  reusing an idempotency key with a different amount.
- **SSRF (API7):** any field that takes a URL (webhooks, image links) must not reach internal addresses.
- **Inventory (API9):** old versions (`/v1`) still live and unprotected.
- **Unsafe consumption (API10):** treat responses from third-party APIs as untrusted input too.
- **Tools:** run OWASP ZAP or Burp Suite scans against a test environment in a nightly job; keep
  these focused regression tests in every build so a fixed bug never returns.
- **Payments:** no PAN, CVV or track data in responses, logs or error messages; tokens instead of card
  numbers; TLS only; PCI DSS scope kept small.

## Interview questions

**Beginner**

1. **What is BOLA?** Broken object level authorisation: the API checks that you are logged in but not
   that the object you ask for is yours, so changing an id in the URL shows someone else's data. It is
   the most common API vulnerability. (`objectLevelAuthorisation`)
2. **401 or 403?** 401: we do not know who you are (no or bad credentials). 403: we know you and you
   may not do this. Some APIs answer 404 for objects you may not see.
3. **What is mass assignment?** The server copies every field of the request onto the object, so a
   client can set fields it should not, such as `role` or `limit`. Fix with an allow-list of fields.
4. **Which response headers would you check?** `X-Content-Type-Options: nosniff`,
   `Strict-Transport-Security`, `Cache-Control: no-store` on sensitive data, no version banners, and
   CORS that never combines `*` with credentials.
5. **What should an error response contain?** A status, a short message or code, maybe a correlation
   id. Never a stack trace, SQL, file paths or library names.

**Intermediate**

6. **How do you test authentication beyond "no token gives 401"?** Expired token, tampered signature,
   wrong audience or issuer, a token of a deleted user, `alg: none` for JWTs, and the same token after
   logout. (`authentication`)
7. **How do you test a rate limit without slowing the suite?** Use a low limit in the test environment,
   a fresh user or key per test, and check 429 plus `Retry-After`; test that the limit resets.
8. **How do you prove a security test works?** Run it once against a build with the bug (or break the
   rule temporarily) and see it fail. This lesson keeps a vulnerable build for exactly that.
9. **Data exposure checks in a payments API?** Every response and error that mentions a card shows at
   most the first six and last four digits; no CVV ever; tokens instead of PANs between services.
10. **Where do these tests run?** Fast checks like these in every pull request; scanners (ZAP baseline
    or full scan) nightly against a deployed test environment; penetration tests before major releases.

**Advanced**

11. **How would you find BOLA across a large API?** Build a matrix of endpoints x roles x object
    owners, generate the requests (two users, each other's ids), and assert the expected status for
    each cell. The matrix becomes the authorisation specification.
12. **How do you test for SQL injection safely?** Send classic payloads (`' OR 1=1 --`, `;--`, time
    delays) to every input and expect validation errors, never 500s or longer response times; confirm
    queries are parameterised in code review. Never run destructive payloads against shared data.
13. **What is BOPLA?** Broken object property level authorisation (OWASP 2023 merged mass assignment
    and excessive data exposure into it): the caller can read or write properties it should not.
14. **How does security testing fit shift-left?** Threat-model new endpoints in refinement, write the
    abuse cases as acceptance criteria, automate them like any test, and add SAST, dependency and
    secret scanning in CI.
15. **A pen test finds a leak your tests missed. What do you do?** Reproduce it as a failing automated
    test first, fix, keep the test, and look for the same pattern on other endpoints.

## Common mistakes

- Testing only the happy path with an admin token, so authorisation bugs never show.
- Checking that a vulnerable field is absent from one endpoint, while another endpoint returns it.
- Treating 500 on bad input as acceptable ("it did not succeed").
- Real tokens or secrets in test code. The signing key here is made up and lives only in the test.
