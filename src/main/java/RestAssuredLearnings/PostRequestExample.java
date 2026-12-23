package RestAssuredLearnings;

import org.json.simple.JSONObject;
import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class PostRequestExample {

	@Test
	public void PostRequest(){

		JSONObject jsonObject = new JSONObject();
		
		jsonObject.put("name", "Logesh");
		jsonObject.put("job", "QA Engineer");
		
		System.out.println(jsonObject.toString());
		

		RestAssured.baseURI="https://reqres.in";

		RestAssured
		.given()
		.header("", "")
		.body(jsonObject.toJSONString())
		.post("/api/users")
		.then()
		.statusCode(201);

	}

}
