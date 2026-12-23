package DataParsing_UsingJSONPath_LocalHost;

import static io.restassured.RestAssured.given;

import java.util.List;

import org.json.JSONObject;
import org.testng.annotations.Test;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class ResponseParsing_JSONPath {

	@Test(priority = 1)
	public void ResponseParsing_getFirstName() {

		Response response = 
				given()
				.contentType(ContentType.JSON)
				.when()
				.get("http://localhost:3000/friends");

		String firstname = response.jsonPath().get("[0].firstname");
		System.out.println(firstname);

	}


	@Test(priority = 2)
	public void ResponseParsing_getList() {

		Response response = 
				given()
				.contentType(ContentType.JSON)
				.when()
				.get("http://localhost:3000/lotto");

		List<String> winnerIds = response.jsonPath().getList("lotto.winners");
		System.out.println(winnerIds);

	}

	@Test(priority = 3)
	public void Json_Array_Parsing()
	{
		Response Res=
				given()
				.contentType(ContentType.JSON)
				.when()
				.get("http://dummy.restapiexample.com/api/v1/employees");

		//Method 1 - JSONPath
		String EmployeeName=Res.jsonPath().get("data[5].employee_name").toString();
		System.out.println(EmployeeName);

		//Method 2 = org.json
		JSONObject jo=new JSONObject(Res.asString());

		String employeeName=jo.getJSONArray("data")
				.getJSONObject(5).get("employee_name").toString();

		System.out.println("Employee Name of the 6th employe is: "+employeeName);

		//Method 3 - Retrieve All Employee Name
		JSONObject jsonObject=new JSONObject(Res.asString());
		for(int i=0; i<jsonObject.getJSONArray("data").length();i++)
		{
			String Record=jsonObject.getJSONArray("data").getJSONObject(i)
					.get("employee_name").toString(); System.out.println(i+" "+Record);
		}
	}

}
