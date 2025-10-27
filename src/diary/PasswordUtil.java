package diary;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility class for password hashing and verification
 * Uses SHA-256 with salt for secure password storage
 */
public class PasswordUtil {
    
    /**
     * Generates a random salt
     */
    private static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
    
    /**
     * Hashes a password with a salt using SHA-256
     * @param password Plain text password
     * @param salt Salt for hashing
     * @return Hashed password
     */
    private static String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt.getBytes());
            byte[] hashedPassword = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hashedPassword);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }
    
    /**
     * Creates a password hash that includes the salt
     * Format: salt:hashedPassword
     * @param password Plain text password
     * @return Complete password hash with salt
     */
    public static String createPasswordHash(String password) {
        String salt = generateSalt();
        String hashedPassword = hashPassword(password, salt);
        return salt + ":" + hashedPassword;
    }
    
    /**
     * Verifies if a password matches the stored hash
     * @param password Plain text password to verify
     * @param storedHash Stored password hash (salt:hashedPassword)
     * @return true if password matches, false otherwise
     */
    public static boolean verifyPassword(String password, String storedHash) {
        String[] parts = storedHash.split(":");
        if (parts.length != 2) {
            return false;
        }
        
        String salt = parts[0];
        String originalHash = parts[1];
        
        String hashToVerify = hashPassword(password, salt);
        return hashToVerify.equals(originalHash);
    }
}