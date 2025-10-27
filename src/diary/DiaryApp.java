package diary;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Main application class for the Personal Diary with User Authentication
 */
public class DiaryApp {
    private DatabaseManager dbManager;
    private Scanner scanner;
    private User currentUser;  // Currently logged-in user
    private String userPassword;  // User's password for encryption
    private DateTimeFormatter dateFormatter;
    
    public DiaryApp() {
        dbManager = new DatabaseManager();
        scanner = new Scanner(System.in);
        dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    }
    
    /**
     * Display welcome screen and authentication menu
     */
    public void showWelcomeScreen() {
        System.out.println("\n");
        System.out.println("╔════════════════════════════════════════════╗");
        System.out.println("║                                            ║");
        System.out.println("║      PERSONAL DIARY APPLICATION            ║");
        System.out.println("║      Secure & Encrypted                    ║");
        System.out.println("║                                            ║");
        System.out.println("╚════════════════════════════════════════════╝");
        System.out.println();
    }
    
    /**
     * Display login/register menu
     */
    public boolean showAuthMenu() {
        while (true) {
            System.out.println("\n┌────────────────────────────────────────┐");
            System.out.println("│         AUTHENTICATION MENU            │");
            System.out.println("├────────────────────────────────────────┤");
            System.out.println("│ 1. Login                               │");
            System.out.println("│ 2. Register New Account                │");
            System.out.println("│ 3. Exit                                │");
            System.out.println("└────────────────────────────────────────┘");
            System.out.print("\nEnter your choice: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    if (login()) {
                        return true;  // Login successful
                    }
                    break;
                case "2":
                    register();
                    break;
                case "3":
                    System.out.println("\nGoodbye! 👋\n");
                    return false;  // Exit application
                default:
                    System.out.println("\n✗ Invalid choice! Please try again.");
            }
        }
    }
    
    /**
     * Handle user login
     */
    private boolean login() {
        System.out.println("\n╔════ LOGIN ════╗");
        
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        
        currentUser = dbManager.loginUser(username, password);
        
        if (currentUser != null) {
            userPassword = password;  // Store for encryption/decryption
            System.out.println("\n✓ Login successful! Welcome, " + currentUser.getUsername() + "! 🎉");
            
            // Show user statistics
            int totalEntries = dbManager.getTotalEntriesCount(currentUser.getUserId());
            System.out.println("You have " + totalEntries + " diary entries.");
            
            return true;
        }
        
        return false;
    }
    
    /**
     * Handle user registration
     */
    private void register() {
        System.out.println("\n╔════ REGISTER NEW ACCOUNT ════╗");
        
        System.out.print("Choose a username: ");
        String username = scanner.nextLine().trim();
        
        if (username.isEmpty()) {
            System.out.println("✗ Username cannot be empty!");
            return;
        }
        
        System.out.print("Choose a password: ");
        String password = scanner.nextLine().trim();
        
        if (password.length() < 6) {
            System.out.println("✗ Password must be at least 6 characters long!");
            return;
        }
        
        System.out.print("Confirm password: ");
        String confirmPassword = scanner.nextLine().trim();
        
        if (!password.equals(confirmPassword)) {
            System.out.println("✗ Passwords do not match!");
            return;
        }
        
        System.out.print("Email (optional, press Enter to skip): ");
        String email = scanner.nextLine().trim();
        
        if (email.isEmpty()) {
            email = null;
        }
        
        if (dbManager.registerUser(username, password, email)) {
            System.out.println("\n✓ Registration successful! You can now login. 🎉");
        } else {
            System.out.println("\n✗ Registration failed. Please try again.");
        }
    }
    
    /**
     * Display main menu
     */
    public void displayMainMenu() {
        System.out.println("\n┌───────────────────────────────────────────┐");
        System.out.println("│           MAIN MENU                       │");
        System.out.println("│           User: " + String.format("%-28s", currentUser.getUsername()) + "│");
        System.out.println("├───────────────────────────────────────────┤");
        System.out.println("│ 1. Write New Entry                        │");
        System.out.println("│ 2. View All My Entries                    │");
        System.out.println("│ 3. Search by Date                         │");
        System.out.println("│ 4. Search by Mood                         │");
        System.out.println("│ 5. Logout                                 │");
        System.out.println("└───────────────────────────────────────────┘");
        System.out.print("\nEnter your choice: ");
    }
    
    /**
     * Handle writing a new diary entry
     */
    private void writeNewEntry() {
        System.out.println("\n╔════ NEW DIARY ENTRY ════╗");
        
        // Get date
        LocalDate entryDate = null;
        while (entryDate == null) {
            System.out.print("Enter date (yyyy-MM-dd) or press Enter for today: ");
            String dateInput = scanner.nextLine().trim();
            
            if (dateInput.isEmpty()) {
                entryDate = LocalDate.now();
            } else {
                try {
                    entryDate = LocalDate.parse(dateInput, dateFormatter);
                } catch (DateTimeParseException e) {
                    System.out.println("✗ Invalid date format! Please use yyyy-MM-dd");
                }
            }
        }
        
        // Get mood
        System.out.println("\nSelect your mood:");
        System.out.println("1. Happy    2. Sad      3. Excited");
        System.out.println("4. Anxious  5. Calm     6. Angry");
        System.out.println("7. Grateful 8. Tired    9. Other");
        System.out.print("Choice (1-9): ");
        
        String mood = getMoodFromChoice(scanner.nextLine().trim());
        
        // Get content
        System.out.println("\nWrite your diary entry (type 'END' on a new line to finish):");
        StringBuilder content = new StringBuilder();
        String line;
        while (!(line = scanner.nextLine()).equals("END")) {
            content.append(line).append("\n");
        }
        
        // Create entry with user ID
        DiaryEntry entry = new DiaryEntry(
            currentUser.getUserId(), 
            entryDate, 
            mood, 
            content.toString().trim()
        );
        
        // Encrypt and save
        String encryptedContent = EncryptionUtil.encrypt(entry.getContent(), userPassword);
        
        if (encryptedContent != null && dbManager.saveEntry(entry, encryptedContent)) {
            System.out.println("\n✓ Entry saved successfully! 📝");
        } else {
            System.out.println("\n✗ Failed to save entry.");
        }
    }
    
    /**
     * Convert mood choice number to mood string
     */
    private String getMoodFromChoice(String choice) {
        switch (choice) {
            case "1": return "Happy";
            case "2": return "Sad";
            case "3": return "Excited";
            case "4": return "Anxious";
            case "5": return "Calm";
            case "6": return "Angry";
            case "7": return "Grateful";
            case "8": return "Tired";
            case "9": 
                System.out.print("Enter custom mood: ");
                return scanner.nextLine().trim();
            default: return "Neutral";
        }
    }
    
    /**
     * View all diary entries for current user
     */
    private void viewAllEntries() {
        System.out.println("\n╔════ MY DIARY ENTRIES ════╗\n");
        List<DiaryEntry> entries = dbManager.getAllEntriesForUser(
            currentUser.getUserId(), 
            userPassword
        );
        
        if (entries.isEmpty()) {
            System.out.println("No entries found. Start writing! ✍️");
        } else {
            displayEntries(entries);
        }
    }
    
    /**
     * Search entries by date
     */
    private void searchByDate() {
        System.out.print("\nEnter date (yyyy-MM-dd): ");
        String dateInput = scanner.nextLine().trim();
        
        try {
            LocalDate date = LocalDate.parse(dateInput, dateFormatter);
            List<DiaryEntry> entries = dbManager.getEntriesByDate(
                currentUser.getUserId(), 
                date, 
                userPassword
            );
            
            System.out.println("\n╔════ ENTRIES FOR " + date + " ════╗\n");
            
            if (entries.isEmpty()) {
                System.out.println("No entries found for this date.");
            } else {
                displayEntries(entries);
            }
        } catch (DateTimeParseException e) {
            System.out.println("✗ Invalid date format!");
        }
    }
    
    /**
     * Search entries by mood
     */
    private void searchByMood() {
        System.out.print("\nEnter mood to search: ");
        String mood = scanner.nextLine().trim();
        
        List<DiaryEntry> entries = dbManager.getEntriesByMood(
            currentUser.getUserId(), 
            mood, 
            userPassword
        );
        
        System.out.println("\n╔════ ENTRIES WITH MOOD: " + mood.toUpperCase() + " ════╗\n");
        
        if (entries.isEmpty()) {
            System.out.println("No entries found with this mood.");
        } else {
            displayEntries(entries);
        }
    }
    
    /**
     * Display list of entries
     */
    private void displayEntries(List<DiaryEntry> entries) {
        for (DiaryEntry entry : entries) {
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("Date: " + entry.getEntryDate());
            System.out.println("Mood: " + entry.getMood());
            System.out.println("Content:");
            System.out.println(entry.getContent());
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        }
        System.out.println("Total entries: " + entries.size());
    }
    
    /**
     * Run the main diary application (after login)
     */
    public void runDiaryApp() {
        boolean running = true;
        while (running) {
            displayMainMenu();
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    writeNewEntry();
                    break;
                case "2":
                    viewAllEntries();
                    break;
                case "3":
                    searchByDate();
                    break;
                case "4":
                    searchByMood();
                    break;
                case "5":
                    System.out.println("\n✓ Logged out successfully. Goodbye, " + 
                                     currentUser.getUsername() + "! 👋\n");
                    currentUser = null;
                    userPassword = null;
                    running = false;
                    break;
                default:
                    System.out.println("\n✗ Invalid choice! Please try again.");
            }
        }
    }
    
    /**
     * Main run method - handles authentication and diary app
     */
    public void run() {
        showWelcomeScreen();
        
        boolean continueApp = true;
        while (continueApp) {
            // Show login/register menu
            if (showAuthMenu()) {
                // User logged in successfully, run diary app
                runDiaryApp();
                // After logout, show auth menu again
            } else {
                // User chose to exit
                continueApp = false;
            }
        }
        
        dbManager.close();
        scanner.close();
    }
}