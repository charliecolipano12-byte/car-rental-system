package com.mycompany.carrentalforms;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Password hashing for staff accounts (JDK only, no libraries; identical to the customer app).
 *
 * Stored format:  pbkdf2$65000$<16 hex salt>$<64 hex hash>   (94 characters)
 * Anything that does not start with "pbkdf2$" is treated as a LEGACY plaintext
 * password from before hashing was added; StaffDAO.authenticate accepts it once and re-saves it hashed.
 */
public final class PasswordUtil {

    private static final String PREFIX = "pbkdf2$";
    private static final int ITERATIONS = 65_000;
    private static final int SALT_BYTES = 8;
    private static final int KEY_BITS = 256;
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private PasswordUtil() { }

    /** Hashes a password with a fresh random salt. */
    public static String encode(char[] password) {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return PREFIX + ITERATIONS + "$" + toHex(salt) + "$" + toHex(derive(password, salt, ITERATIONS));
    }

    public static boolean isHashed(String stored) {
        return stored != null && stored.startsWith(PREFIX);
    }

    /** True if the typed password matches the stored value (hashed or legacy plaintext). */
    public static boolean verify(String stored, char[] typed) {
        if (stored == null) return false;
        if (!isHashed(stored)) {   // legacy plaintext row
            return MessageDigest.isEqual(
                    stored.getBytes(StandardCharsets.UTF_8),
                    new String(typed).getBytes(StandardCharsets.UTF_8));
        }
        String[] parts = stored.split("\\$");
        if (parts.length != 4) return false;
        try {
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = fromHex(parts[2]);
            byte[] expected = fromHex(parts[3]);
            return MessageDigest.isEqual(expected, derive(typed, salt, iterations));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations) {
        try {
            SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return f.generateSecret(new PBEKeySpec(password, salt, iterations, KEY_BITS)).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String toHex(byte[] bytes) {
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            out[i * 2]     = HEX[(bytes[i] >> 4) & 0xF];
            out[i * 2 + 1] = HEX[bytes[i] & 0xF];
        }
        return new String(out);
    }

    private static byte[] fromHex(String s) {
        if (s.length() % 2 != 0) throw new IllegalArgumentException("odd hex length");
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(s.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }
}
