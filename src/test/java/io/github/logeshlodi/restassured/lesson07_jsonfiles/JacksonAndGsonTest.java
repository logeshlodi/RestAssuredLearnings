package io.github.logeshlodi.restassured.lesson07_jsonfiles;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.testng.annotations.Test;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;

/**
 * Lesson 7, part 2: the same file work with Jackson and Gson, the two libraries used most
 * today. New in 2026.
 *
 * <table>
 *   <caption>Choosing a JSON library</caption>
 *   <tr><th>Library</th><th>Strengths</th><th>Watch out for</th></tr>
 *   <tr><td>json-simple</td><td>Tiny, easy to read</td><td>No release since 2012, raw types, no POJO mapping</td></tr>
 *   <tr><td>org.json</td><td>Simple tree API, still maintained</td><td>No POJO mapping, unordered keys</td></tr>
 *   <tr><td>Jackson</td><td>Fast, full-featured, Spring's default, Rest Assured's first choice</td><td>Many modules and options to learn</td></tr>
 *   <tr><td>Gson</td><td>Small, simple POJO mapping</td><td>In maintenance mode; fewer features</td></tr>
 * </table>
 */
public class JacksonAndGsonTest {

    /** The same person as {@code data/person.json}. The JSON key has a space, so it needs a mapping. */
    static final class Person {
        @JsonProperty("Name")
        @SerializedName("Name")
        String name;

        @JsonProperty("Age")
        @SerializedName("Age")
        int age;

        @JsonProperty("Special Qualities")
        @SerializedName("Special Qualities")
        List<String> specialQualities;
    }

    private static final Path OUTPUT_DIRECTORY = Path.of("target", "json-examples");

    @Test(priority = 1)
    public void jacksonReadsAFileIntoAnObject() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        Person person;
        try (InputStream file = JacksonAndGsonTest.class.getResourceAsStream("/data/person.json")) {
            person = mapper.readValue(file, Person.class);
        }

        assertEquals(person.name, "Logesh");
        assertEquals(person.age, 27);
        assertEquals(person.specialQualities, List.of("Simple", "Active Person"));
    }

    @Test(priority = 2)
    public void jacksonTreeModelNeedsNoClass() throws IOException {
        // readTree is Jackson's version of org.json's JSONObject: no class needed.
        JsonNode tree;
        try (InputStream file = JacksonAndGsonTest.class.getResourceAsStream("/data/person.json")) {
            tree = new ObjectMapper().readTree(file);
        }

        assertEquals(tree.get("Name").asText(), "Logesh");
        assertEquals(tree.get("Special Qualities").get(1).asText(), "Active Person");
    }

    @Test(priority = 3)
    public void jacksonWritesPrettyJson() throws IOException {
        Person person = new Person();
        person.name = "Logesh";
        person.age = 27;
        person.specialQualities = List.of("Simple", "Active Person");

        Files.createDirectories(OUTPUT_DIRECTORY);
        Path file = OUTPUT_DIRECTORY.resolve("person-jackson.json");
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValue(file.toFile(), person);

        String written = Files.readString(file);
        assertTrue(written.contains("\"Special Qualities\""), written);
    }

    @Test(priority = 4)
    public void gsonDoesTheSameInTwoLines() throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Person person;
        try (InputStream file = JacksonAndGsonTest.class.getResourceAsStream("/data/person.json")) {
            person = gson.fromJson(new String(file.readAllBytes(), StandardCharsets.UTF_8), Person.class);
        }
        String backToJson = gson.toJson(person);

        assertEquals(person.age, 27);
        assertTrue(backToJson.contains("\"Name\": \"Logesh\""), backToJson);
    }
}
