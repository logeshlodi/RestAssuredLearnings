package io.github.logeshlodi.restassured.lesson05_pojo;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import io.github.logeshlodi.restassured.lesson05_pojo.model.SimpleStudent;
import io.github.logeshlodi.restassured.lesson05_pojo.model.Students;
import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Lesson 5: sending Java objects instead of JSON text (serialisation).
 *
 * <p>{@code .body(pojo)} asks Rest Assured to turn the object into JSON. It uses Jackson when
 * Jackson is on the classpath (it is, see pom.xml); Gson and JSON-B work too. The reverse, JSON
 * into objects, is in {@link PojoDeserializationTest}.
 *
 * <p>2026 update: these three tests were the {@code main} methods of {@code POJO_SimpleJSON},
 * {@code POJO_ComplexJSON} and {@code POJO_ComplexJSON_Array}. As tests they run in every build
 * and check what the server stored. The sample data comes from {@link Students}, no fixed
 * {@code id} is sent (the server assigns one), and the people and addresses are made up.
 */
public class PojoSerializationTest extends LocalApiTest {

    @Test(priority = 1)
    public void postSimplePojo() {
        SimpleStudent student = Students.sampleStudent();

        given()
            .contentType(ContentType.JSON)
            .body(student)
            .log().body()
        .when()
            .post(baseUrl + "/friends")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("firstName", equalTo("Logesh"))
            .body("courseName", equalTo("API Testing"));
    }

    @Test(priority = 2)
    public void postPojoWithNestedObject() {
        given()
            .contentType(ContentType.JSON)
            .body(Students.studentWithAddress())
        .when()
            .post(baseUrl + "/friends")
        .then()
            .statusCode(201)
            .body("address.street", equalTo("Baker Street"))
            // @JsonProperty("h_No") on Address.houseNumber sets the JSON key.
            .body("address.h_No", equalTo("221B"));
    }

    @Test(priority = 3)
    public void postPojoWithListOfObjects() {
        given()
            .contentType(ContentType.JSON)
            .body(Students.studentWithTwoAddresses())
        .when()
            .post(baseUrl + "/friends")
        .then()
            .statusCode(201)
            .body("address", hasSize(2))
            .body("address[1].zipCode", equalTo("49007"));
    }
}
