package UsingJavaNet;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class HttpUrlConnectionExample {

	public void getRequestMethod() throws IOException {

		URL url = new URL("http://dummy.restapiexample.com/api/v1/employees");
		HttpURLConnection connection = (HttpURLConnection) url.openConnection();
		connection.setRequestMethod("GET");
		connection.connect();

		int statusCode = connection.getResponseCode();
		System.out.println("Status Code is : " + statusCode);

		String message = connection.getResponseMessage();
		System.out.println("Response Message is : " + message);

		InputStream inputStream = connection.getInputStream();
		InputStreamReader inputStreamReader = new InputStreamReader(inputStream);

		BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
		String line;
		StringBuffer buffer = new StringBuffer();
		while ((line = bufferedReader.readLine()) != null) {
			buffer.append(line);
		}
		System.out.println(buffer);
	}

	public void postRequestMethod() throws IOException {

		URL url = new URL("http://dummy.restapiexample.com/api/v1/create");
		HttpURLConnection connection = (HttpURLConnection) url.openConnection();
		connection.setRequestMethod("POST");

		connection.setRequestProperty("Content-Type", "application/json");
		connection.setDoOutput(true);

		String jsonBody = "{\"name\":\"Logesh\",\"salary\":\"85000\",\"age\":\"23\"}";

		byte[] inputJson = jsonBody.getBytes();

		OutputStream outputStream = connection.getOutputStream();
		outputStream.write(inputJson);

		int statusCode = connection.getResponseCode();
		System.out.println("Status Code is : " + statusCode);

		String message = connection.getResponseMessage();
		System.out.println("Response Message is : " + message);

		InputStream inputStream = connection.getInputStream();
		InputStreamReader inputStreamReader = new InputStreamReader(inputStream);

		BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
		String line;
		StringBuffer buffer = new StringBuffer();
		while ((line = bufferedReader.readLine()) != null) {
			buffer.append(line);
		}
		System.out.println(buffer);

	}
	
	public void putRequestMethod() throws IOException {

		URL url = new URL("http://dummy.restapiexample.com/api/v1/update/9630");
		HttpURLConnection connection = (HttpURLConnection) url.openConnection();
		connection.setRequestMethod("PUT");

		connection.setRequestProperty("Content-Type", "application/json");
		connection.setDoOutput(true);

		String jsonBody = "{\"name\":\"Logeshlodi\",\"salary\":\"85000\",\"age\":\"25\"}";

		byte[] inputJson = jsonBody.getBytes();

		OutputStream outputStream = connection.getOutputStream();
		outputStream.write(inputJson);

		int statusCode = connection.getResponseCode();
		System.out.println("Status Code is : " + statusCode);

		String message = connection.getResponseMessage();
		System.out.println("Response Message is : " + message);

		InputStream inputStream = connection.getInputStream();
		InputStreamReader inputStreamReader = new InputStreamReader(inputStream);

		BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
		String line;
		StringBuffer buffer = new StringBuffer();
		while ((line = bufferedReader.readLine()) != null) {
			buffer.append(line);
		}
		System.out.println(buffer);

	}
	
	public void deleteRequestMethod() throws IOException {

		URL url = new URL("http://dummy.restapiexample.com/api/v1/delete/9630");
		HttpURLConnection connection = (HttpURLConnection) url.openConnection();
		connection.setRequestMethod("DELETE");

		connection.setRequestProperty("Content-Type", "application/json");
		connection.setDoOutput(true);

		int statusCode = connection.getResponseCode();
		System.out.println("Status Code is : " + statusCode);

		String message = connection.getResponseMessage();
		System.out.println("Response Message is : " + message);

		InputStream inputStream = connection.getInputStream();
		InputStreamReader inputStreamReader = new InputStreamReader(inputStream);

		BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
		String line;
		StringBuffer buffer = new StringBuffer();
		while ((line = bufferedReader.readLine()) != null) {
			buffer.append(line);
		}
		System.out.println(buffer);

	}
		

	public static void main(String[] args) throws IOException {

		HttpUrlConnectionExample connector = new HttpUrlConnectionExample();
		//connector.getRequestMethod();
		//connector.postRequestMethod();
		//connector.putRequestMethod();
		connector.deleteRequestMethod();

	}

}
