package diary;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.spec.KeySpec;
import java.util.Base64;

/**
 * Utility class for encrypting and decrypting diary entries
 * Uses AES encryption algorithm
 */
public class EncryptionUtil {
    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES";
    
    // Generate a secret key from password
    private static SecretKey getKeyFromPassword(String password) throws Exception {
        // Use a fixed salt for simplicity (in production, use random salt per entry)
        byte[] salt = "DiaryApp2024Salt".getBytes();
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 65536, 128);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] key = factory.generateSecret(spec).getEncoded();
        return new SecretKeySpec(key, ALGORITHM);
    }
    
    /**
     * Encrypts the given text using the provided password
     * @param plainText Text to encrypt
     * @param password Password for encryption
     * @return Base64 encoded encrypted text
     */
    public static String encrypt(String plainText, String password) {
        try {
            SecretKey key = getKeyFromPassword(password);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes());
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            System.err.println("Encryption error: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Decrypts the given encrypted text using the provided password
     * @param encryptedText Base64 encoded encrypted text
     * @param password Password for decryption
     * @return Decrypted plain text
     */
    public static String decrypt(String encryptedText, String password) {
        try {
            SecretKey key = getKeyFromPassword(password);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key);
            byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedText));
            return new String(decryptedBytes);
        } catch (Exception e) {
            System.err.println("Decryption error: " + e.getMessage());
            return null;
        }
    }
}