package university.management.system.db;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Salted SHA-256 password hashing helper with legacy plain-text compatibility check.
 */
public final class PasswordUtil {
    private static final String PREFIX = "sha256$";
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    public static String hash(String plainPassword) {
        try {
            byte[] salt = new byte[16];
            RANDOM.nextBytes(salt);
            String saltB64 = Base64.getEncoder().encodeToString(salt);
            String digestB64 = compute(salt, plainPassword);
            return PREFIX + saltB64 + "$" + digestB64;
        } catch (Exception e) {
            throw new RuntimeException("Failed to hash password", e);
        }
    }

    public static boolean verify(String plainPassword, String storedValue) {
        if (plainPassword == null || storedValue == null) {
            return false;
        }
        if (storedValue.startsWith(PREFIX)) {
            String[] parts = storedValue.split("\\$");
            if (parts.length != 3) {
                return false;
            }
            try {
                byte[] salt = Base64.getDecoder().decode(parts[1]);
                String expected = parts[2];
                String actual = compute(salt, plainPassword);
                return MessageDigest.isEqual(
                        expected.getBytes(StandardCharsets.UTF_8),
                        actual.getBytes(StandardCharsets.UTF_8)
                );
            } catch (Exception e) {
                return false;
            }
        }
        return MessageDigest.isEqual(
                storedValue.getBytes(StandardCharsets.UTF_8),
                plainPassword.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String compute(byte[] salt, String plainPassword) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(salt);
        byte[] hashed = md.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(hashed);
    }
}
