package RestAssuredLearnings_LocalHost;

import org.json.JSONArray;
import org.json.JSONTokener;
import org.json.JSONObject;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.Scanner;
import java.util.regex.Pattern;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class RestAssuredExamples {

	@Test(priority = 1, enabled = false)
	public void SImpleGetRequest() {

		Response response = given().contentType(ContentType.JSON).when().get("http://localhost:3000/friends");

		System.out.println("Status Code is : " + response.getStatusCode());
		System.out.println("Data is");
		System.out.println(response.asString());

	}

	@Test(priority = 2, enabled = false)
	public void SimpleJson() {

		JSONObject BasicInfo = new JSONObject();
		BasicInfo.put("First Name", "Preethi");
		BasicInfo.put("Last Name", "N");
		BasicInfo.put("Age", "26");
		BasicInfo.put("id", "39");

		Response response = given().contentType(ContentType.JSON).body(BasicInfo.toString()).when()
				.post("http://localhost:3000/friends");

		System.out.println("Status Code is Post Request : " + response.getStatusCode());
		System.out.println("Data is");
		System.out.println(response.asString());

	}

	@Test(priority = 3, enabled = false)
	public void ComplexJson() {

		JSONObject AddressInfo = new JSONObject();
		AddressInfo.put("H.No", "3726");
		AddressInfo.put("Street Name", "Edward Road");

		JSONObject BasicInfo = new JSONObject();
		BasicInfo.put("First Name", "Yuvasree");
		BasicInfo.put("Last Name", "N");
		BasicInfo.put("Age", "22");
		BasicInfo.put("id", "40");
		BasicInfo.put("Address", AddressInfo);

		Response response = given().contentType(ContentType.JSON).body(BasicInfo.toString()).when()
				.post("http://localhost:3000/friends");

		System.out.println("Status Code is Post Request : " + response.getStatusCode());
		System.out.println("Data is");
		System.out.println(response.asString());

	}

	@Test(priority = 4, enabled = false)
	public void ComplexJson_Array() {

		JSONArray Address = new JSONArray();

		JSONObject Primary_AddressInfo = new JSONObject();
		Primary_AddressInfo.put("H.No", "3726");
		Primary_AddressInfo.put("Street Name", "Edward Road");

		JSONObject Secondary_AddressInfo = new JSONObject();
		Secondary_AddressInfo.put("H.No", "3726/89");
		Secondary_AddressInfo.put("Street Name", "Periyar Road");

		Address.put(0, Primary_AddressInfo);
		Address.put(1, Secondary_AddressInfo);

		JSONObject BasicInfo = new JSONObject();
		BasicInfo.put("First Name", "Gowri");
		BasicInfo.put("Last Name", "V");
		BasicInfo.put("Age", "25");
		BasicInfo.put("id", "41");
		BasicInfo.put("Address", Address);

		Response response = given().contentType(ContentType.JSON).body(BasicInfo.toString()).when()
				.post("http://localhost:3000/friends");

		System.out.println("Status Code is Post Request : " + response.getStatusCode());
		System.out.println("Data is");
		System.out.println(response.asString());

	}

	@Test(priority = 5 , enabled = false)
	public void ExistingJson() throws FileNotFoundException {

		File file = new File("../RestAssuredLearnings/body.json");
		FileReader fileReader = new FileReader(file);
		JSONTokener jsonTokener = new JSONTokener(fileReader);
		JSONObject jsonObject = new JSONObject(jsonTokener);

		Response response = 
		given()
		.contentType(ContentType.JSON)
		.body(jsonObject.toString())
		.when()
		.post("http://localhost:3000/friends");

		System.out.println("Status Code is Post Request : " + response.getStatusCode());
		System.out.println("Data is");
		System.out.println(response.asString());

	}
	
	@Test(priority = 6)
	public void ExistingJson_Varaiable() throws FileNotFoundException {

		File file = new File("../RestAssuredLearnings/JsonVaraiableFile.json");
		FileReader fileReader = new FileReader(file);
		JSONTokener jsonTokener = new JSONTokener(fileReader);
		JSONObject jsonObject = new JSONObject(jsonTokener);
		
		String data = jsonObject.toString();
		data = data.replaceAll(Pattern.quote("{{"+"id"+"}}"), "51");
		data = data.replaceAll(Pattern.quote("{{"+"firstname"+"}}"), "Dhoni");
		data = data.replaceAll(Pattern.quote("{{"+"Designation"+"}}"), "Captain");
		data = data.replaceAll(Pattern.quote("{{"+"Experience"+"}}"), "10");
		
		
		String firstname, id, Designation;
		Scanner Variables=new Scanner(System.in);
		id=Variables.next();
		firstname=Variables.next();
		Designation=Variables.next();
		String Data=jsonObject.toString();
		Data=Data.replaceAll(Pattern.quote("{{"+"id"+"}}"),id );
		Data=Data.replaceAll(Pattern.quote("{{"+"firstName"+"}}"),firstname);
		Data=Data.replaceAll(Pattern.quote("{{"+"Designation"+"}}"),Designation);

		Response response = 
		given()
		.contentType(ContentType.JSON)
		.body(data.toString())
		.when()
		.post("http://localhost:3000/friends");

		System.out.println("Status Code is Post Request : " + response.getStatusCode());
		System.out.println("Data is");
		System.out.println(response.asString());

		Variables.close();
	}

}
