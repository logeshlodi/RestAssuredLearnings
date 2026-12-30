package io.github.logeshlodi.restassured.lesson16_api_security;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Signed bearer tokens in the shape of a JWT without the library: {@code user.expiresAt.signature},
 * where the signature is an HMAC-SHA256 of the first two parts. The key is made up for the tests and
 * lives only in memory; real services use a JWT library and keys from a vault.
 */
final class Tokens {

    private static final byte[] KEY = "practice-only-signing-key-not-a-secret".getBytes(StandardCharsets.UTF_8);

    private Tokens() {
    }

    static String issue(String user, Instant expiresAt) {
        String body = user + "." + expiresAt.getEpochSecond();
        return body + "." + sign(body);
    }

    /** The user the token belongs to, or null when it is malformed, tampered with or expired. */
    static String verify(String token, Instant now) {
        if (token == null) {
            return null;
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return null;
        }
        String body = parts[0] + "." + parts[1];
        // Constant-time comparison, so the time taken does not leak how much of the signature matched.
        if (!MessageDigest.isEqual(sign(body).getBytes(StandardCharsets.UTF_8), parts[2].getBytes(StandardCharsets.UTF_8))) {
            return null;
        }
        long expiry;
        try {
            expiry = Long.parseLong(parts[1]);
        } catch (NumberFormatException e) {
            return null;
        }
        return now.getEpochSecond() < expiry ? parts[0] : null;
    }

    private static String sign(String body) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(KEY, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(body.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException(e);
        }
    }
}
