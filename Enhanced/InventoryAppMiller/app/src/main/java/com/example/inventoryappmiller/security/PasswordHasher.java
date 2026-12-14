package com.example.inventoryappmiller.security;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// Hashes and verifies passwords with PBKDF2 (HMAC SHA-256) and a random salt
// per account, so plain text passwords are never stored in the database.
// This class has no Android dependencies, so it can be unit tested on the JVM.
public final class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 120_000;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_LENGTH_BYTES = 16;

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
        // Utility class, no instances.
    }

    // Creates a new random salt, encoded as Base64 so it can be stored as text.
    public static String generateSalt() {
        byte[] salt = new byte[SALT_LENGTH_BYTES];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    // Hashes a password with the given Base64 salt and returns the hash as Base64.
    public static String hash(String password, String saltBase64) {
        if (password == null || saltBase64 == null) {
            throw new IllegalArgumentException("Password and salt are required.");
        }
        byte[] salt = Base64.getDecoder().decode(saltBase64);
        char[] chars = password.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(chars, salt, ITERATIONS, KEY_LENGTH_BITS);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Password hashing is not available.", e);
        } finally {
            // Clear the password copies from memory as soon as they are used.
            spec.clearPassword();
            Arrays.fill(chars, '\0');
        }
    }

    // Returns true if the password matches the stored hash. Uses a constant-time
    // comparison so the check does not leak how many bytes matched.
    public static boolean verify(String password, String saltBase64, String expectedHashBase64) {
        if (password == null || saltBase64 == null || expectedHashBase64 == null) {
            return false;
        }
        byte[] actual = Base64.getDecoder().decode(hash(password, saltBase64));
        byte[] expected = Base64.getDecoder().decode(expectedHashBase64);
        return MessageDigest.isEqual(actual, expected);
    }
}
