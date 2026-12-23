package RestAssuredLearnings_LocalHost;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import support.LocalApiTest;

/**
 * Step 5: sending Java objects instead of JSON text (serialisation).
 *
 * <p>{@code .body(pojo)} asks Rest Assured to turn the object into JSON. It uses Jackson when
 * Jackson is on the classpath (it is, see pom.xml); Gson or JSON-B work too.
 *
 * <p>These three tests were the {@code main} methods of the three POJO classes. As tests they
 * run in every build and check what the server stored. The person and addresses are made up,
 * and no fixed {@code id} is sent, so the server assigns one (json-server refuses a duplicate).
 */
public class PojoExamples extends LocalApiTest {

    @Test(priority = 1)
    public void postSimplePojo() {
        POJO_SimpleJSON data = new POJO_SimpleJSON();
        data.setFirstName("Logesh");
        data.setLastName("V");
        data.setDesignation("IT Analyst");
        data.setMentorName("Ada Lovelace");
        data.setCourseName("API Testing");

        given()
            .contentType(ContentType.JSON)
            .body(data)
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
        POJO_ComplexAddress address = new POJO_ComplexAddress();
        address.setH_No("221B");
        address.setStreet("Baker Street");
        address.setZipCode("NW1 6XE");

        POJO_ComplexJSON data = new POJO_ComplexJSON();
        data.setFirstName("Logesh");
        data.setLastName("V");
        data.setDesignation("IT Analyst");
        data.setMentorName("Ada Lovelace");
        data.setCourseName("API Testing");
        data.setAddress(address);

        given()
            .contentType(ContentType.JSON)
            .body(data)
        .when()
            .post(baseUrl + "/friends")
        .then()
            .statusCode(201)
            .body("address.street", equalTo("Baker Street"))
            // Jackson names the key after the getter getH_No(), so it is "h_No".
            .body("address.h_No", equalTo("221B"));
    }

    @Test(priority = 3)
    public void postPojoWithArrayOfObjects() {
        POJO_ComplexAddress[] address = new POJO_ComplexAddress[2];
        address[0] = new POJO_ComplexAddress();
        address[0].setH_No("221B");
        address[0].setStreet("Baker Street");
        address[0].setZipCode("NW1 6XE");

        address[1] = new POJO_ComplexAddress();
        address[1].setH_No("742");
        address[1].setStreet("Evergreen Terrace");
        address[1].setZipCode("49007");

        POJO_ComplexJSON_Array data = new POJO_ComplexJSON_Array();
        data.setFirstName("Logesh");
        data.setLastName("V");
        data.setDesignation("IT Analyst");
        data.setMentorName("Ada Lovelace");
        data.setCourseName("API Testing");
        data.setAddress(address);

        given()
            .contentType(ContentType.JSON)
            .body(data)
        .when()
            .post(baseUrl + "/friends")
        .then()
            .statusCode(201)
            .body("address", hasSize(2))
            .body("address[1].zipCode", equalTo("49007"));
    }
}
