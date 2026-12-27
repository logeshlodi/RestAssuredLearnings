package io.github.logeshlodi.restassured.lesson02_unirest.classic;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.expectThrows;
import static org.testng.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import kong.unirest.core.Unirest;
import io.github.logeshlodi.restassured.support.LocalApiTest;

/**
 * Runs the classic {@link UnirestHttpRequestExample} program the way you would by hand, so CI
 * proves that the laptop example still works and not only that it compiles.
 *
 * <p>{@code main} picks its server like every other example: the built-in json-server copy, or
 * the server given with {@code -Dapi.base.url} (the "real json-server" CI job passes one).
 */
public class UnirestHttpRequestExampleTest extends LocalApiTest {

    @Test
    public void mainRunsAllFourCallsWithTheRightStatusCodes() {
        String output = captureOutput(() -> UnirestHttpRequestExample.main(new String[0]));

        // GET 200, POST 201, PUT 200, DELETE 200, in that order.
        assertEquals(statusCodesIn(output), "200,201,200,200", "status codes printed by main");
        assertTrue(output.contains("\"name\":\"Logeshlodi\""), "PUT response should hold the new name:\n" + output);
    }

    @Test
    public void aWrongStatusCodeStopsTheProgram() {
        // There is no API under /no-such-api, so GET answers 404 and the check must throw.
        UnirestHttpRequestExample wrongPlace = new UnirestHttpRequestExample(baseUrl + "/no-such-api");
        IllegalStateException error = expectThrows(IllegalStateException.class, wrongPlace::getRequestMethod);
        assertTrue(error.getMessage().contains("expected status 200 but got 404"), error.getMessage());
    }

    /** The status codes the program printed, in order, for example {@code 200,201,200,200}. */
    public static String statusCodesIn(String output) {
        Matcher codes = Pattern.compile("Status Code : (\\d+)").matcher(output);
        StringBuilder seen = new StringBuilder();
        while (codes.find()) {
            seen.append(seen.length() == 0 ? "" : ",").append(codes.group(1));
        }
        return seen.toString();
    }

    @AfterClass(alwaysRun = true)
    public void shutDownUnirest() {
        Unirest.shutDown();
    }

    /**
     * Runs a program and returns what it printed (and still shows it in the build log). Public so
     * the live version ({@code io.github.logeshlodi.restassured.lesson10_live.UnirestClassicLiveTest}) checks the output the same way.
     */
    public static String captureOutput(Runnable program) {
        PrintStream original = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try (PrintStream both = new PrintStream(new TeeOutputStream(original, captured), true, StandardCharsets.UTF_8)) {
            System.setOut(both);
            program.run();
        } finally {
            System.setOut(original);
        }
        return captured.toString(StandardCharsets.UTF_8);
    }

    /** Writes to two streams at once. */
    private static final class TeeOutputStream extends java.io.OutputStream {
        private final java.io.OutputStream first;
        private final java.io.OutputStream second;

        TeeOutputStream(java.io.OutputStream first, java.io.OutputStream second) {
            this.first = first;
            this.second = second;
        }

        @Override
        public void write(int oneByte) throws java.io.IOException {
            first.write(oneByte);
            second.write(oneByte);
        }

        @Override
        public void write(byte[] bytes, int offset, int length) throws java.io.IOException {
            first.write(bytes, offset, length);
            second.write(bytes, offset, length);
        }

        @Override
        public void flush() throws java.io.IOException {
            first.flush();
            second.flush();
        }
    }
}
