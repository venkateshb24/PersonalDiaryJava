package diary;

import java.time.LocalDate;

/**
 * Represents a diary entry with date, mood, and content
 * Now includes user_id to associate entries with specific users
 */
public class DiaryEntry {
    private int id;
    private int userId;  // NEW: Links entry to a specific user
    private LocalDate entryDate;
    private String mood;
    private String content;
    
    // Constructor for creating new entries
    public DiaryEntry(int userId, LocalDate entryDate, String mood, String content) {
        this.userId = userId;
        this.entryDate = entryDate;
        this.mood = mood;
        this.content = content;
    }
    
    // Constructor for retrieved entries (with ID)
    public DiaryEntry(int id, int userId, LocalDate entryDate, String mood, String content) {
        this.id = id;
        this.userId = userId;
        this.entryDate = entryDate;
        this.mood = mood;
        this.content = content;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public LocalDate getEntryDate() {
        return entryDate;
    }
    
    public void setEntryDate(LocalDate entryDate) {
        this.entryDate = entryDate;
    }
    
    public String getMood() {
        return mood;
    }
    
    public void setMood(String mood) {
        this.mood = mood;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    @Override
    public String toString() {
        return "DiaryEntry{" +
                "id=" + id +
                ", userId=" + userId +
                ", entryDate=" + entryDate +
                ", mood='" + mood + '\'' +
                ", content='" + content + '\'' +
                '}';
    }
}