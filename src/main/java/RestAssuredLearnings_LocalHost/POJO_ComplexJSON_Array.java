package RestAssuredLearnings_LocalHost;

import static io.restassured.RestAssured.given;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

class POJO_ComplexAddress_Array {

	String H_No;
	String Street;
	String ZipCode;

	public String getH_No() {
		return H_No;
	}

	public void setH_No(String h_No) {
		H_No = h_No;
	}

	public String getStreet() {
		return Street;
	}

	public void setStreet(String street) {
		Street = street;
	}

	public String getZipCode() {
		return ZipCode;
	}

	public void setZipCode(String zipCode) {
		ZipCode = zipCode;
	}

}

public class POJO_ComplexJSON_Array {

	String FirstName;
	String LastName;
	String Designation;
	String Id;
	String MentorName;
	String CourseName;
	POJO_ComplexAddress[] Address;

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

	public POJO_ComplexAddress[] getAddress() {
		return Address;
	}

	public void setAddress(POJO_ComplexAddress[] address) {
		Address = address;
	}
	
			

	public static void main(String[] args) {
		
		
		POJO_ComplexAddress[] address = new POJO_ComplexAddress[2];
		address[0] = new POJO_ComplexAddress();
		address[1] = new POJO_ComplexAddress();
		
		
		address[0].setH_No("17/A1");
		address[0].setStreet("Old GH Road");
		address[0].setZipCode("625531");
		
		address[1].setH_No("17/5A");
		address[1].setStreet("Sriram Nagar");
		address[1].setZipCode("600113");
		
		POJO_ComplexJSON_Array data = new POJO_ComplexJSON_Array();
		data.setFirstName("Logesh");
		data.setLastName("V");
		data.setDesignation("IT Analyst");
		data.setMentorName("Velu");
		data.setCourseName("API Testing");	
		data.setId("38");
		data.setAddress(address);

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
