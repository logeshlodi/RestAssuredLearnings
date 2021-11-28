package RestAssuredLearnings;

import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.response.ResponseBody;

public class GetRequestExample {

	@Test(enabled = false)
	public void SampleGetRequest() {

		Response response = RestAssured.get("http://www.google.co.in");

		int StatusCode = response.statusCode();
		String StatusLine = response.statusLine();

		System.out.println("Status Code is : " + StatusCode);
		System.out.println("Status Line is : " + StatusLine);

	}
	
	@Test(enabled = false)
	public void GetRequest() {

		Response response = RestAssured.get("https://reqres.in/api/users/3");
		
		//response.getBody();
		ResponseBody responseBody = response.body();
		
		//System.out.println(responseBody.asString());
		System.out.println(responseBody.asPrettyString());

	}
	
	@Test
	public void BDDGetRequest() {

		//URI stands for Uniform Resource Indicator
		RestAssured.baseURI="https://reqres.in/api";
		
	    Response response = RestAssured
		.given()
		     .param("", "")
		     .header("", "")
		.when()
		     .get("/users/3");
		   
		
		System.out.println(response.asPrettyString());

	}
	
}
