package RestAssuredLearnings_LocalHost;

import static io.restassured.RestAssured.given;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class POJO_SimpleJSON {

	String FirstName;
	String LastName;
	String Designation;
	String Id;
	String MentorName;
	String CourseName;

	public String getFirstName() {
		return FirstName;
	}

	public void setFirstName(String firstName) {
		FirstName = firstName;
	}

	public String getLastName() {
		return LastName;
	}

	public void setLastName(String lastName) {
		LastName = lastName;
	}

	public String getDesignation() {
		return Designation;
	}

	public void setDesignation(String designation) {
		Designation = designation;
	}

	public String getId() {
		return Id;
	}

	public void setId(String id) {
		Id = id;
	}

	public String getMentorName() {
		return MentorName;
	}

	public void setMentorName(String mentorName) {
		MentorName = mentorName;
	}

	public String getCourseName() {
		return CourseName;
	}

	public void setCourseName(String courseName) {
		CourseName = courseName;
	}

	public static void main(String[] args) {

		POJO_SimpleJSON data = new POJO_SimpleJSON();
		data.setFirstName("Logesh");
		data.setLastName("V");
		data.setDesignation("IT Analyst");
		data.setMentorName("Velu");
		data.setCourseName("API Testing");
		data.setId("36");

		Response response = 
		given()
		.contentType(ContentType.JSON)
		.body(data)
		.when()
		.post("http://localhost:3000/friends");

		System.out.println("Status Code for Post Request : " + response.getStatusCode());
		System.out.println("Data Posted is");
		System.out.println(response.asString());

	}

}
