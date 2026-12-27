package io.github.logeshlodi.restassured.lesson05_pojo.model;

/**
 * A user as the API returns it, written as a Java record (Java 16+).
 *
 * <p>A record is a short way to write an immutable data class: the compiler adds the
 * constructor, the accessors ({@code name()}), {@code equals}, {@code hashCode} and
 * {@code toString}. Jackson 2.12+ reads JSON straight into records, which makes them a good fit
 * for response models.
 */
public record User(long id, String name, String job) {
}
