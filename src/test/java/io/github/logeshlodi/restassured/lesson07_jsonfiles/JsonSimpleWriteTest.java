package io.github.logeshlodi.restassured.lesson07_jsonfiles;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.testng.annotations.Test;

/**
 * Lesson 7: writing a JSON file with json-simple.
 *
 * <p>What changed in the 2026 update, and why (it was {@code jsonOperations.JsonWriteExamples}):
 * <ul>
 *   <li>json-simple comes from Maven now. It used to be a jar added by hand from a local
 *       {@code D:\} folder, which broke the build on every other machine.</li>
 *   <li>The file goes to {@code target/}, not the project folder, so a run never changes a
 *       tracked file and {@code mvn clean} removes it.</li>
 *   <li>The writer is closed by try-with-resources even if writing fails, and the file is
 *       written as UTF-8 instead of the machine's default encoding.</li>
 * </ul>
 *
 * <p>json-simple's classes are raw {@code HashMap} and {@code ArrayList} subclasses, which is
 * why the compiler warns about unchecked calls. Newer libraries (org.json, Jackson, Gson) do not
 * have this problem; see {@link JacksonAndGsonTest}.
 */
public class JsonSimpleWriteTest {

    static final Path OUTPUT = Path.of("target", "json-examples", "person.json");

    @Test
    @SuppressWarnings("unchecked") // json-simple uses raw collection types
    public void writePersonToFile() throws IOException {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("Name", "Logesh");
        jsonObject.put("Age", 27);

        JSONArray array = new JSONArray();
        array.add("Simple");
        array.add("Active Person");
        jsonObject.put("Special Qualities", array);

        Files.createDirectories(OUTPUT.getParent());
        try (Writer fileWriter = Files.newBufferedWriter(OUTPUT, StandardCharsets.UTF_8)) {
            fileWriter.write(jsonObject.toJSONString());
        }

        String written = Files.readString(OUTPUT);
        System.out.println(written);
        assertTrue(written.contains("\"Name\":\"Logesh\""), written);
        assertEquals(array.size(), 2);
    }
}
