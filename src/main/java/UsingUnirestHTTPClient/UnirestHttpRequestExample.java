package UsingUnirestHTTPClient;

import com.mashape.unirest.http.HttpResponse;
import com.mashape.unirest.http.JsonNode;
import com.mashape.unirest.http.Unirest;
import com.mashape.unirest.http.exceptions.UnirestException;

public class UnirestHttpRequestExample {

	public void getRequestMethod() throws UnirestException {

		HttpResponse<JsonNode> jsonResponse = Unirest.get("http://dummy.restapiexample.com/api/v1/employees").asJson();

		System.out.println("Status Code : "+jsonResponse.getStatus());
		System.out.println("Status Message : "+jsonResponse.getStatusText());
		System.out.println("Response Body : "+jsonResponse.getBody());
	}

	public void postRequestMethod() throws UnirestException {

		HttpResponse<JsonNode> jsonResponse = Unirest.post("http://dummy.restapiexample.com/api/v1/create").
		body("{\"name\":\"Logesh\",\"salary\":\"85000\",\"age\":\"23\"}").asJson();		

		System.out.println("Status Code : "+jsonResponse.getStatus());
		System.out.println("Status Message : "+jsonResponse.getStatusText());
		System.out.println("Response Body : "+jsonResponse.getBody());
	}
	
	public void putRequestMethod() throws UnirestException {

		HttpResponse<JsonNode> jsonResponse = Unirest.put("http://dummy.restapiexample.com/api/v1/update/2909").
		body("{\"name\":\"Logeshlodi\",\"salary\":\"85000\",\"age\":\"25\"}").asJson();		

		System.out.println("Status Code : "+jsonResponse.getStatus());
		System.out.println("Status Message : "+jsonResponse.getStatusText());
		System.out.println("Response Body : "+jsonResponse.getBody());
	}
	
	public void deleteRequestMethod() throws UnirestException {

		HttpResponse<JsonNode> jsonResponse = Unirest.delete("http://dummy.restapiexample.com/api/v1/delete/2909").asJson();		

		System.out.println("Status Code : "+jsonResponse.getStatus());
		System.out.println("Status Message : "+jsonResponse.getStatusText());
		System.out.println("Response Body : "+jsonResponse.getBody());
	}

	public static void main(String[] args) throws UnirestException {

		UnirestHttpRequestExample connection = new UnirestHttpRequestExample();
		//connection.getRequestMethod();
		//connection.postRequestMethod();
		//connection.putRequestMethod();
		connection.deleteRequestMethod();

	}

}
