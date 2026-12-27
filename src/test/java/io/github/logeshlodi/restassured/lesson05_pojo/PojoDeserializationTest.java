package io.github.logeshlodi.restassured.lesson05_pojo;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

import java.util.List;

import org.testng.annotations.Test;

import io.restassured.common.mapper.TypeRef;
import io.restassured.http.ContentType;
import io.github.logeshlodi.restassured.lesson05_pojo.model.SimpleStudent;
import io.github.logeshlodi.restassured.lesson05_pojo.model.StudentWithAddress;
import io.github.logeshlodi.restassured.lesson05_pojo.model.Students;
import io.github.logeshlodi.restassured.lesson05_pojo.model.User;
import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Lesson 5, part 2: reading a response into Java objects (deserialisation). New in 2026.
 *
 * <p>Why bother when {@code jsonPath()} can read any value? Objects give you compile-time names
 * and types: a typo in {@code student.getFirstName()} does not compile, a typo in
 * {@code jsonPath().get("firstNmae")} quietly returns null. Most enterprise suites deserialise
 * responses and assert on the objects.
 */
public class PojoDeserializationTest extends LocalApiTest {

    @Test(priority = 1)
    public void responseIntoAPojo() {
        SimpleStudent student = given().accept(ContentType.JSON)
            .when().get(baseUrl + "/friends/1")
            .then().statusCode(200)
            .extract().as(SimpleStudent.class);

        assertEquals(student.getFirstName(), "Logesh");
        assertEquals(student.getCourseName(), "API Testing");
    }

    @Test(priority = 2)
    public void responseIntoARecord() {
        User user = given().accept(ContentType.JSON)
            .when().get(baseUrl + "/users/3")
            .then().statusCode(200)
            .extract().as(User.class);

        assertEquals(user, new User(3, "Alan Turing", "Cryptanalyst"));
    }

    @Test(priority = 3)
    public void responseIntoAListOfRecords() {
        // Java erases generic types at run time, so List<User>.class cannot exist.
        // TypeRef keeps the full type, so Jackson knows each item is a User.
        List<User> users = given().accept(ContentType.JSON)
            .when().get(baseUrl + "/users")
            .then().statusCode(200)
            .extract().as(new TypeRef<List<User>>() { });

        assertEquals(users.get(0).name(), "Ada Lovelace");
        assertEquals(users.get(0).getClass(), User.class);
    }

    @Test(priority = 4)
    public void roundTripANestedPojo() {
        StudentWithAddress created = given()
            .contentType(ContentType.JSON)
            .body(Students.studentWithAddress())
        .when()
            .post(baseUrl + "/friends")
        .then()
            .statusCode(201)
            .extract().as(StudentWithAddress.class);

        assertNotNull(created.getId(), "the server assigns an id");
        assertEquals(created.getAddress().getHouseNumber(), "221B");
        assertEquals(created.getAddress().getStreet(), Students.bakerStreet().getStreet());
    }
}
