package diary;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages database operations for users and diary entries
 */
public class DatabaseManager {
    // Database connection details - UPDATE THESE WITH YOUR MYSQL CREDENTIALS
    private static final String URL = "jdbc:mysql://localhost:3306/personal_diary";
    private static final String USER = "root"; // Change to your MySQL username
    private static final String PASSWORD = "qwert9003594227Q!"; // Change to your MySQL password
    
    private Connection connection;
    
    /**
     * Constructor - establishes database connection
     */
    public DatabaseManager() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✓ Database connected successfully!");
        } catch (ClassNotFoundException e) {
            System.err.println("✗ MySQL JDBC Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("✗ Database connection failed: " + e.getMessage());
        }
    }
    
    // ==================== USER OPERATIONS ====================
    
    /**
     * Registers a new user
     * @return true if registration successful, false otherwise
     */
    public boolean registerUser(String username, String password, String email) {
        // Check if username already exists
        if (usernameExists(username)) {
            System.out.println("✗ Username already taken!");
            return false;
        }
        
        String sql = "INSERT INTO users (username, password_hash, email) VALUES (?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            String passwordHash = PasswordUtil.createPasswordHash(password);
            
            pstmt.setString(1, username);
            pstmt.setString(2, passwordHash);
            pstmt.setString(3, email);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("✗ Error registering user: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Checks if a username already exists
     */
    private boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking username: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Authenticates a user (login)
     * @return User object if login successful, null otherwise
     */
    public User loginUser(String username, String password) {
        String sql = "SELECT user_id, username, password_hash, email FROM users WHERE username = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String storedPasswordHash = rs.getString("password_hash");
                
                // Verify password
                if (PasswordUtil.verifyPassword(password, storedPasswordHash)) {
                    int userId = rs.getInt("user_id");
                    String email = rs.getString("email");
                    return new User(userId, username, email);
                } else {
                    System.out.println("✗ Invalid password!");
                }
            } else {
                System.out.println("✗ Username not found!");
            }
        } catch (SQLException e) {
            System.err.println("✗ Login error: " + e.getMessage());
        }
        return null;
    }
    
    // ==================== DIARY ENTRY OPERATIONS ====================
    
    /**
     * Saves a diary entry for a specific user
     */
    public boolean saveEntry(DiaryEntry entry, String encryptedContent) {
        String sql = "INSERT INTO diary_entries (user_id, entry_date, mood, encrypted_content) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, entry.getUserId());
            pstmt.setDate(2, Date.valueOf(entry.getEntryDate()));
            pstmt.setString(3, entry.getMood());
            pstmt.setString(4, encryptedContent);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("✗ Error saving entry: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Retrieves all diary entries for a specific user
     */
    public List<DiaryEntry> getAllEntriesForUser(int userId, String password) {
        List<DiaryEntry> entries = new ArrayList<>();
        String sql = "SELECT * FROM diary_entries WHERE user_id = ? ORDER BY entry_date DESC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                LocalDate date = rs.getDate("entry_date").toLocalDate();
                String mood = rs.getString("mood");
                String encryptedContent = rs.getString("encrypted_content");
                
                // Decrypt the content
                String decryptedContent = EncryptionUtil.decrypt(encryptedContent, password);
                
                if (decryptedContent != null) {
                    DiaryEntry entry = new DiaryEntry(id, userId, date, mood, decryptedContent);
                    entries.add(entry);
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Error retrieving entries: " + e.getMessage());
        }
        
        return entries;
    }
    
    /**
     * Retrieves diary entries by date for a specific user
     */
    public List<DiaryEntry> getEntriesByDate(int userId, LocalDate date, String password) {
        List<DiaryEntry> entries = new ArrayList<>();
        String sql = "SELECT * FROM diary_entries WHERE user_id = ? AND entry_date = ? ORDER BY created_at DESC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setDate(2, Date.valueOf(date));
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                LocalDate entryDate = rs.getDate("entry_date").toLocalDate();
                String mood = rs.getString("mood");
                String encryptedContent = rs.getString("encrypted_content");
                
                String decryptedContent = EncryptionUtil.decrypt(encryptedContent, password);
                
                if (decryptedContent != null) {
                    DiaryEntry entry = new DiaryEntry(id, userId, entryDate, mood, decryptedContent);
                    entries.add(entry);
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Error retrieving entries by date: " + e.getMessage());
        }
        
        return entries;
    }
    
    /**
     * Retrieves diary entries by mood for a specific user
     */
    public List<DiaryEntry> getEntriesByMood(int userId, String mood, String password) {
        List<DiaryEntry> entries = new ArrayList<>();
        String sql = "SELECT * FROM diary_entries WHERE user_id = ? AND mood = ? ORDER BY entry_date DESC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, mood);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                LocalDate date = rs.getDate("entry_date").toLocalDate();
                String entryMood = rs.getString("mood");
                String encryptedContent = rs.getString("encrypted_content");
                
                String decryptedContent = EncryptionUtil.decrypt(encryptedContent, password);
                
                if (decryptedContent != null) {
                    DiaryEntry entry = new DiaryEntry(id, userId, date, entryMood, decryptedContent);
                    entries.add(entry);
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Error retrieving entries by mood: " + e.getMessage());
        }
        
        return entries;
    }
    
    /**
     * Gets the total number of entries for a user
     */
    public int getTotalEntriesCount(int userId) {
        String sql = "SELECT COUNT(*) FROM diary_entries WHERE user_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting entries: " + e.getMessage());
        }
        return 0;
    }
    
    /**
     * Closes the database connection
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("✗ Error closing connection: " + e.getMessage());
        }
    }
}