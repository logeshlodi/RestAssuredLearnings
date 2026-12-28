package io.github.logeshlodi.restassured.support;

/**
 * The free public practice APIs that the live lessons ({@code lesson10_live}, {@code ./mvnw verify -Plive})
 * call. None of them needs an account or an API key.
 *
 * <p>Checked from GitHub Actions on 2026-12-27:
 * <ul>
 *   <li><b>JSONPlaceholder</b>: users, posts and comments in json-server style (it is built on
 *       json-server, like the local copy in {@link LocalJsonServer}). Writes answer as if they
 *       worked, but nothing is stored.</li>
 *   <li><b>DummyJSON</b>: lists wrapped in an object ({@code {"users": [...], "total": 208}}),
 *       the same shape as dummy.restapiexample.com's {@code {"data": [...]}}, which is gone
 *       (it redirects to a hosting company's "account suspended" page).</li>
 *   <li><b>Restful-Booker</b>: a practice booking API that really stores what you POST, so a
 *       created id can be read back. Its token login uses the demo login it prints in its own docs
 *       ({@code admin} / {@code password123}).</li>
 * </ul>
 *
 * <p>Added on 2026-12-28 for lessons 11 to 14 (checked from GitHub Actions the same day):
 * <ul>
 *   <li><b>httpbin.org</b>: echoes what you send and has an endpoint for each HTTP case (Basic,
 *       Digest and bearer logins, redirects, cookies, gzip, XML, files, any status code, delays).
 *       Its demo logins are part of the address, for example {@code /basic-auth/user/passwd}.</li>
 *   <li><b>Duende IdentityServer demo</b>: a real OAuth 2 server; client {@code m2m} with secret
 *       {@code secret} is printed on its home page.</li>
 *   <li><b>Countries GraphQL</b>: a public GraphQL API with no login.</li>
 * </ul>
 *
 * <p>The course also used reqres.in. It still answers without a key, but only as a shared demo
 * with a low daily limit per address (40 requests a day in December 2026) and it asks for a
 * personal key beyond that, so CI runners that share addresses would fail. Keys never go in this
 * repository, so those lessons moved to JSONPlaceholder.
 */
public final class LiveApis {

    public static final String JSONPLACEHOLDER = "https://jsonplaceholder.typicode.com";
    public static final String DUMMYJSON = "https://dummyjson.com";
    public static final String RESTFUL_BOOKER = "https://restful-booker.herokuapp.com";
    public static final String HTTPBIN = "https://httpbin.org";
    public static final String DUENDE_DEMO = "https://demo.duendesoftware.com";
    public static final String COUNTRIES_GRAPHQL = "https://countries.trevorblades.com";

    /** The demo logins each site prints in its own documentation; nothing secret. */
    public static final String RESTFUL_BOOKER_USER = "admin";
    public static final String RESTFUL_BOOKER_PASSWORD = "password123";
    public static final String HTTPBIN_USER = "user";
    public static final String HTTPBIN_PASSWORD = "passwd";
    public static final String DUENDE_CLIENT_ID = "m2m";
    public static final String DUENDE_CLIENT_SECRET = "secret";

    private LiveApis() {
    }
}
