package jsonOperations;

import java.io.FileWriter;
import java.io.IOException;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

public class JsonWriteExamples {

	public static void main(String[] args) throws IOException {
		// TODO Auto-generated method stub
		
		//JSON Simple Jar file need to configure
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("Name", "Logesh");
		jsonObject.put("Age", 27);
		
		JSONArray array = new JSONArray();
		array.add("Simple");
		array.add("Active Person");
		
		jsonObject.put("Special Qualities", array);
		
		FileWriter fileWriter = new  FileWriter("logesh.json");
		fileWriter.write(jsonObject.toJSONString());
		fileWriter.close();
		

	}

}
