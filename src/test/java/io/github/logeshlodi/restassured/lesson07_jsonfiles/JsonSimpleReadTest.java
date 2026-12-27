package io.github.logeshlodi.restassured.lesson07_jsonfiles;

import static org.testng.Assert.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.testng.annotations.Test;

/**
 * Lesson 7: reading a JSON file with json-simple.
 *
 * <p>What changed in the 2026 update, and why (it was {@code jsonOperations.JsonReadExamples}):
 * <ul>
 *   <li>The file is read from the classpath ({@code src/test/resources/data/person.json}), so
 *       the example works from any folder, IDE or CI runner. A bare {@code "person.json"}
 *       only worked when the program was started from the project folder.</li>
 *   <li>The reader is closed by try-with-resources, and the file is read as UTF-8.</li>
 *   <li>A for-each loop replaces the raw {@code Iterator}, which gave an unchecked warning.</li>
 * </ul>
 */
public class JsonSimpleReadTest {

    @Test
    public void readPersonFromFile() throws IOException, ParseException {
        JSONParser jsonParse = new JSONParser();
        JSONObject jsonObject;
        try (InputStream file = JsonSimpleReadTest.class.getResourceAsStream("/data/person.json");
             Reader fileReader = new InputStreamReader(file, StandardCharsets.UTF_8)) {
            jsonObject = (JSONObject) jsonParse.parse(fileReader);
        }

        String name = (String) jsonObject.get("Name");
        // json-simple reads every whole number as Long, never Integer.
        Long age = (Long) jsonObject.get("Age");
        JSONArray array = (JSONArray) jsonObject.get("Special Qualities");

        System.out.println("Name is : " + name);
        System.out.println("Age is : " + age);
        List<String> qualities = new ArrayList<>();
        for (Object quality : array) {
            System.out.println("Special Quality : " + quality);
            qualities.add((String) quality);
        }

        assertEquals(name, "Logesh");
        assertEquals(age, Long.valueOf(27));
        assertEquals(qualities, List.of("Simple", "Active Person"));
    }
}
