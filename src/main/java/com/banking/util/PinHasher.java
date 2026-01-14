package com.banking.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * PIN Hashing Utility
 * Simple MD5 hashing for demo purposes (use BCrypt/Argon2 in production)
 */
public class PinHasher {
    /**
     * Hash a PIN using MD5
     * @param pin Plain text PIN
     * @return Hashed PIN
     */
    public static String hashPin(String pin) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(pin.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not found", e);
        }
    }

    /**
     * Verify PIN against hash
     * @param pin Plain text PIN
     * @param hash Stored hash
     * @return true if PIN matches hash
     */
    public static boolean verifyPin(String pin, String hash) {
        return hashPin(pin).equals(hash);
    }
}
