package RestAssuredLearnings;

import org.json.simple.JSONObject;
import org.testng.annotations.Test;

import io.restassured.RestAssured;

public class PutRequestExample {
	
	@Test
	public void PutRequest(){

		JSONObject jsonObject = new JSONObject();
		
		jsonObject.put("name", "Logesh");
		jsonObject.put("job", "Test Engineer");
		
		System.out.println(jsonObject.toString());		

		RestAssured.baseURI="https://reqres.in";

		RestAssured
		.given()
		.when()
		.body(jsonObject.toJSONString())
		.put("/api/users/2")
		.then()
		.statusCode(200);

	}
	
	@Test
	public void PatchRequest(){

		JSONObject jsonObject = new JSONObject();
		
		jsonObject.put("name", "Logesh");
		jsonObject.put("job", "QA Engineer");
		
		System.out.println(jsonObject.toString());
		

		RestAssured.baseURI="https://reqres.in";

		RestAssured
		.given()
		.when()
		.body(jsonObject.toJSONString())
		.patch("/api/users/2")
		.then()
		.statusCode(200);

	}
	
	@Test
	public void DeleteRequest(){
		
		RestAssured.baseURI="https://reqres.in";

		RestAssured
		.given()
		.header("","")
		.when()
		.delete("/api/users/2")
		.then()
		.statusCode(204);

	}

}
