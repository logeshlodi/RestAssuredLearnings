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
 *       created id can be read back.</li>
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

    private LiveApis() {
    }
}
