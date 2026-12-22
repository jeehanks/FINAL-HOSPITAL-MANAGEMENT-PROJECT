package hospital.security;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;

/**
 * Salted SHA-256. (Production systems would use bcrypt/argon2; fine for a
 * course project.)
 */
public final class PasswordHasher {
    private PasswordHasher() {
    }

    public static String newSalt() {
        byte[] b = new byte[16];
        new SecureRandom().nextBytes(b);
        return Base64.getEncoder().encodeToString(b);
    }

    public static String hash(String salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(md.digest((salt + password).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static boolean matches(String salt, String password, String expectedHash) {
        return MessageDigest.isEqual(hash(salt, password).getBytes(StandardCharsets.UTF_8),
                expectedHash.getBytes(StandardCharsets.UTF_8));
    }
}
