package io.github.logeshlodi.restassured.lesson16_api_security;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.logeshlodi.restassured.lesson16_api_security.CardAccountServer.Mode;

/**
 * Lesson 16: API security testing. New in December 2026.
 *
 * <p>Functional tests ask "does it work for the right user?". Security tests ask "does it refuse
 * everyone else, and everything else?". The checks follow the OWASP API Security Top 10 (2023):
 * object-level authorisation, authentication, data exposure and mass assignment, rate limits,
 * misconfiguration and input validation.
 *
 * <p>Each check runs twice, each time on a fresh server: against the secure build it must find
 * nothing, and against the vulnerable build it must find the planted bug. A security check that has
 * never been seen failing proves little.
 *
 * <p>These checks belong in the regression suite of every API. They do not replace a penetration
 * test or a scanner such as OWASP ZAP; they make sure the basics never come back once fixed.
 */
public class ApiSecurityTest {

    @DataProvider(name = "checks")
    public Object[][] checks() {
        return ApiSecurityChecks.all().keySet().stream().sorted().map(name -> new Object[] { name }).toArray(Object[][]::new);
    }

    @Test(dataProvider = "checks", description = "the secure build passes every check")
    public void secureBuildPasses(String check) throws IOException {
        assertThat(run(check, Mode.SECURE)).as(check).isEmpty();
    }

    @Test(dataProvider = "checks", description = "each check catches the bug planted in the vulnerable build")
    public void vulnerableBuildIsCaught(String check) throws IOException {
        assertThat(run(check, Mode.VULNERABLE)).as(check).isNotEmpty();
    }

    private static List<String> run(String check, Mode mode) throws IOException {
        Map<String, Function<String, List<String>>> all = ApiSecurityChecks.all();
        try (CardAccountServer server = new CardAccountServer(mode)) {
            return all.get(check).apply(server.baseUri());
        }
    }

    @Test(description = "a token is bound to its user and its expiry")
    public void tokensAreSignedAndExpire() {
        var now = java.time.Instant.now();
        String token = Tokens.issue("alice", now.plusSeconds(60));

        assertThat(Tokens.verify(token, now)).isEqualTo("alice");
        assertThat(Tokens.verify(token, now.plusSeconds(61))).as("expired").isNull();
        assertThat(Tokens.verify(token.replace("alice", "bob"), now)).as("user changed").isNull();
        assertThat(Tokens.verify("not-a-token", now)).isNull();
    }
}
