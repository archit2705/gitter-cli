package com.example.gitter.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility class for hash operations.
 */
public class HashUtils {

    /**
     * Computes SHA-256 hash of the given bytes.
     *
     * @param bytes the input bytes to hash
     * @return the SHA-256 hash as a hex string
     * @throws Exception if the SHA-256 algorithm is not available
     */
    public static String computeSHA256(byte[] bytes) throws Exception {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(bytes);
            
            // Convert to hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new Exception("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Compares two hash strings for equality.
     *
     * @param hash1 the first hash string
     * @param hash2 the second hash string
     * @return true if the hashes are equal, false otherwise
     */
    public static boolean compareHashes(String hash1, String hash2) {
        if (hash1 == null && hash2 == null) {
            return true;
        }
        if (hash1 == null || hash2 == null) {
            return false;
        }
        return hash1.equals(hash2);
    }
}
