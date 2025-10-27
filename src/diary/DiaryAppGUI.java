package diary;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.effect.DropShadow;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * JavaFX GUI for Personal Diary Application
 */
public class DiaryAppGUI extends Application {
    private DatabaseManager dbManager;
    private User currentUser;
    private String userPassword;
    private Stage primaryStage;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    // Styling constants
    private static final String BG_COLOR = "#1a1a2e";
    private static final String CARD_COLOR = "#16213e";
    private static final String ACCENT_COLOR = "#0f3460";
    private static final String HIGHLIGHT_COLOR = "#e94560";
    private static final String TEXT_COLOR = "#eaeaea";
    
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.dbManager = new DatabaseManager();
        
        primaryStage.setTitle("Personal Diary - Secure & Encrypted");
        showLoginScreen();
        primaryStage.show();
    }
    
    // ==================== LOGIN/REGISTER SCREEN ====================
    
    private void showLoginScreen() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: " + BG_COLOR + ";");
        
        // Title
        Label titleLabel = new Label("📔 Personal Diary");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 36));
        titleLabel.setTextFill(Color.web(TEXT_COLOR));
        
        Label subtitleLabel = new Label("Secure & Encrypted");
        subtitleLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
        subtitleLabel.setTextFill(Color.web(HIGHLIGHT_COLOR));
        
        // Login form
        VBox loginBox = createStyledCard();
        
        Label loginTitle = new Label("Login");
        loginTitle.setFont(Font.font("System", FontWeight.BOLD, 24));
        loginTitle.setTextFill(Color.web(TEXT_COLOR));
        
        TextField usernameField = createStyledTextField("Username");
        PasswordField passwordField = createStyledPasswordField("Password");
        
        Button loginButton = createStyledButton("Login", HIGHLIGHT_COLOR);
        Button registerButton = createStyledButton("Create Account", ACCENT_COLOR);
        
        Label messageLabel = new Label();
        messageLabel.setTextFill(Color.web(HIGHLIGHT_COLOR));
        
        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();
            
            if (username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("❌ Please fill in all fields!");
                return;
            }
            
            currentUser = dbManager.loginUser(username, password);
            if (currentUser != null) {
                userPassword = password;
                showMainDashboard();
            } else {
                messageLabel.setText("❌ Invalid credentials!");
            }
        });
        
        registerButton.setOnAction(e -> showRegisterScreen());
        
        loginBox.getChildren().addAll(
            loginTitle,
            usernameField,
            passwordField,
            loginButton,
            registerButton,
            messageLabel
        );
        
        root.getChildren().addAll(titleLabel, subtitleLabel, loginBox);
        
        Scene scene = new Scene(root, 500, 600);
        primaryStage.setScene(scene);
    }
    
    private void showRegisterScreen() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: " + BG_COLOR + ";");
        
        Label titleLabel = new Label("Create New Account");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web(TEXT_COLOR));
        
        VBox registerBox = createStyledCard();
        
        TextField usernameField = createStyledTextField("Username");
        TextField emailField = createStyledTextField("Email (optional)");
        PasswordField passwordField = createStyledPasswordField("Password (min 6 chars)");
        PasswordField confirmPasswordField = createStyledPasswordField("Confirm Password");
        
        Button registerButton = createStyledButton("Register", HIGHLIGHT_COLOR);
        Button backButton = createStyledButton("Back to Login", ACCENT_COLOR);
        
        Label messageLabel = new Label();
        messageLabel.setTextFill(Color.web(HIGHLIGHT_COLOR));
        messageLabel.setWrapText(true);
        
        registerButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText().trim();
            String confirmPassword = confirmPasswordField.getText().trim();
            
            if (username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("❌ Username and password required!");
                return;
            }
            
            if (password.length() < 6) {
                messageLabel.setText("❌ Password must be at least 6 characters!");
                return;
            }
            
            if (!password.equals(confirmPassword)) {
                messageLabel.setText("❌ Passwords don't match!");
                return;
            }
            
            if (dbManager.registerUser(username, password, email.isEmpty() ? null : email)) {
                messageLabel.setTextFill(Color.web("#4ecca3"));
                messageLabel.setText("✅ Registration successful! Redirecting...");
                
                // Delay before redirecting
                new Thread(() -> {
                    try {
                        Thread.sleep(1500);
                        javafx.application.Platform.runLater(this::showLoginScreen);
                    } catch (InterruptedException ex) {
                        ex.printStackTrace();
                    }
                }).start();
            } else {
                messageLabel.setText("❌ Username already taken!");
            }
        });
        
        backButton.setOnAction(e -> showLoginScreen());
        
        registerBox.getChildren().addAll(
            usernameField,
            emailField,
            passwordField,
            confirmPasswordField,
            registerButton,
            backButton,
            messageLabel
        );
        
        root.getChildren().addAll(titleLabel, registerBox);
        
        Scene scene = new Scene(root, 500, 650);
        primaryStage.setScene(scene);
    }
    
    // ==================== MAIN DASHBOARD ====================
    
    private void showMainDashboard() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG_COLOR + ";");
        
        // Top bar
        HBox topBar = new HBox(20);
        topBar.setPadding(new Insets(15, 20, 15, 20));
        topBar.setStyle("-fx-background-color: " + CARD_COLOR + ";");
        topBar.setAlignment(Pos.CENTER_LEFT);
        
        Label userLabel = new Label("👤 " + currentUser.getUsername());
        userLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        userLabel.setTextFill(Color.web(TEXT_COLOR));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        int entryCount = dbManager.getTotalEntriesCount(currentUser.getUserId());
        Label statsLabel = new Label("📝 " + entryCount + " entries");
        statsLabel.setFont(Font.font("System", 14));
        statsLabel.setTextFill(Color.web(HIGHLIGHT_COLOR));
        
        Button logoutButton = createSmallButton("Logout");
        logoutButton.setOnAction(e -> {
            currentUser = null;
            userPassword = null;
            showLoginScreen();
        });
        
        topBar.getChildren().addAll(userLabel, spacer, statsLabel, logoutButton);
        
        // Navigation buttons
        VBox navBox = new VBox(15);
        navBox.setPadding(new Insets(20));
        navBox.setPrefWidth(200);
        navBox.setStyle("-fx-background-color: " + CARD_COLOR + ";");
        
        Button newEntryBtn = createNavButton("✍️ New Entry");
        Button viewAllBtn = createNavButton("📖 All Entries");
        Button searchDateBtn = createNavButton("📅 Search by Date");
        Button searchMoodBtn = createNavButton("😊 Search by Mood");
        
        navBox.getChildren().addAll(newEntryBtn, viewAllBtn, searchDateBtn, searchMoodBtn);
        
        // Content area
        StackPane contentArea = new StackPane();
        contentArea.setPadding(new Insets(20));
        
        // Default welcome screen
        VBox welcomeBox = new VBox(20);
        welcomeBox.setAlignment(Pos.CENTER);
        
        Label welcomeLabel = new Label("Welcome back, " + currentUser.getUsername() + "! 🎉");
        welcomeLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        welcomeLabel.setTextFill(Color.web(TEXT_COLOR));
        
        Label instructionLabel = new Label("Select an option from the menu to get started");
        instructionLabel.setFont(Font.font("System", 16));
        instructionLabel.setTextFill(Color.web(HIGHLIGHT_COLOR));
        
        welcomeBox.getChildren().addAll(welcomeLabel, instructionLabel);
        contentArea.getChildren().add(welcomeBox);
        
        // Button actions
        newEntryBtn.setOnAction(e -> {
            contentArea.getChildren().clear();
            contentArea.getChildren().add(createNewEntryView());
        });
        
        viewAllBtn.setOnAction(e -> {
            contentArea.getChildren().clear();
            contentArea.getChildren().add(createViewAllEntriesView());
        });
        
        searchDateBtn.setOnAction(e -> {
            contentArea.getChildren().clear();
            contentArea.getChildren().add(createSearchByDateView());
        });
        
        searchMoodBtn.setOnAction(e -> {
            contentArea.getChildren().clear();
            contentArea.getChildren().add(createSearchByMoodView());
        });
        
        root.setTop(topBar);
        root.setLeft(navBox);
        root.setCenter(contentArea);
        
        Scene scene = new Scene(root, 1000, 700);
        primaryStage.setScene(scene);
    }
    
    // ==================== NEW ENTRY VIEW ====================
    
    private VBox createNewEntryView() {
        VBox box = new VBox(20);
        box.setPadding(new Insets(20));
        box.setMaxWidth(700);
        
        Label titleLabel = new Label("✍️ Write New Entry");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.web(TEXT_COLOR));
        
        // Date picker
        HBox dateBox = new HBox(10);
        dateBox.setAlignment(Pos.CENTER_LEFT);
        Label dateLabel = new Label("Date:");
        dateLabel.setTextFill(Color.web(TEXT_COLOR));
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setStyle("-fx-background-color: " + CARD_COLOR + "; -fx-text-fill: " + TEXT_COLOR + ";");
        dateBox.getChildren().addAll(dateLabel, datePicker);
        
        // Mood selector
        HBox moodBox = new HBox(10);
        moodBox.setAlignment(Pos.CENTER_LEFT);
        Label moodLabel = new Label("Mood:");
        moodLabel.setTextFill(Color.web(TEXT_COLOR));
        ComboBox<String> moodCombo = new ComboBox<>();
        moodCombo.getItems().addAll("Happy", "Sad", "Excited", "Anxious", "Calm", "Angry", "Grateful", "Tired", "Neutral");
        moodCombo.setValue("Neutral");
        moodCombo.setStyle("-fx-background-color: " + CARD_COLOR + "; -fx-text-fill: " + TEXT_COLOR + ";");
        moodBox.getChildren().addAll(moodLabel, moodCombo);
        
        // Content area
        Label contentLabel = new Label("Your Entry:");
        contentLabel.setTextFill(Color.web(TEXT_COLOR));
        TextArea contentArea = new TextArea();
        contentArea.setPromptText("Write your thoughts here...");
        contentArea.setPrefRowCount(15);
        contentArea.setWrapText(true);
        contentArea.setStyle("-fx-control-inner-background: " + CARD_COLOR + "; " +
                            "-fx-text-fill: " + TEXT_COLOR + "; " +
                            "-fx-prompt-text-fill: #888888;");
        
        Button saveButton = createStyledButton("💾 Save Entry", HIGHLIGHT_COLOR);
        Label messageLabel = new Label();
        messageLabel.setTextFill(Color.web(HIGHLIGHT_COLOR));
        
        saveButton.setOnAction(e -> {
            String content = contentArea.getText().trim();
            if (content.isEmpty()) {
                messageLabel.setText("❌ Please write something!");
                return;
            }
            
            DiaryEntry entry = new DiaryEntry(
                currentUser.getUserId(),
                datePicker.getValue(),
                moodCombo.getValue(),
                content
            );
            
            String encrypted = EncryptionUtil.encrypt(content, userPassword);
            if (encrypted != null && dbManager.saveEntry(entry, encrypted)) {
                messageLabel.setTextFill(Color.web("#4ecca3"));
                messageLabel.setText("✅ Entry saved successfully!");
                contentArea.clear();
                datePicker.setValue(LocalDate.now());
                moodCombo.setValue("Neutral");
            } else {
                messageLabel.setText("❌ Failed to save entry!");
            }
        });
        
        box.getChildren().addAll(titleLabel, dateBox, moodBox, contentLabel, contentArea, saveButton, messageLabel);
        return box;
    }
    
    // ==================== VIEW ALL ENTRIES ====================
    
    private ScrollPane createViewAllEntriesView() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(20));
        
        Label titleLabel = new Label("📖 My Diary Entries");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.web(TEXT_COLOR));
        
        box.getChildren().add(titleLabel);
        
        List<DiaryEntry> entries = dbManager.getAllEntriesForUser(currentUser.getUserId(), userPassword);
        
        if (entries.isEmpty()) {
            Label emptyLabel = new Label("No entries yet. Start writing! ✨");
            emptyLabel.setFont(Font.font("System", 16));
            emptyLabel.setTextFill(Color.web(HIGHLIGHT_COLOR));
            box.getChildren().add(emptyLabel);
        } else {
            for (DiaryEntry entry : entries) {
                box.getChildren().add(createEntryCard(entry));
            }
        }
        
        ScrollPane scrollPane = new ScrollPane(box);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: " + BG_COLOR + "; -fx-background-color: " + BG_COLOR + ";");
        return scrollPane;
    }
    
    // ==================== SEARCH BY DATE ====================
    
    private VBox createSearchByDateView() {
        VBox box = new VBox(20);
        box.setPadding(new Insets(20));
        
        Label titleLabel = new Label("📅 Search by Date");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.web(TEXT_COLOR));
        
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setStyle("-fx-background-color: " + CARD_COLOR + ";");
        Button searchButton = createStyledButton("🔍 Search", HIGHLIGHT_COLOR);
        searchBox.getChildren().addAll(datePicker, searchButton);
        
        VBox resultsBox = new VBox(15);
        
        searchButton.setOnAction(e -> {
            resultsBox.getChildren().clear();
            List<DiaryEntry> entries = dbManager.getEntriesByDate(
                currentUser.getUserId(),
                datePicker.getValue(),
                userPassword
            );
            
            if (entries.isEmpty()) {
                Label noResults = new Label("No entries found for this date.");
                noResults.setTextFill(Color.web(HIGHLIGHT_COLOR));
                resultsBox.getChildren().add(noResults);
            } else {
                for (DiaryEntry entry : entries) {
                    resultsBox.getChildren().add(createEntryCard(entry));
                }
            }
        });
        
        box.getChildren().addAll(titleLabel, searchBox, resultsBox);
        
        ScrollPane scrollPane = new ScrollPane(box);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: " + BG_COLOR + "; -fx-background-color: " + BG_COLOR + ";");
        return new VBox(scrollPane);
    }
    
    // ==================== SEARCH BY MOOD ====================
    
    private VBox createSearchByMoodView() {
        VBox box = new VBox(20);
        box.setPadding(new Insets(20));
        
        Label titleLabel = new Label("😊 Search by Mood");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.web(TEXT_COLOR));
        
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        ComboBox<String> moodCombo = new ComboBox<>();
        moodCombo.getItems().addAll("Happy", "Sad", "Excited", "Anxious", "Calm", "Angry", "Grateful", "Tired", "Neutral");
        moodCombo.setValue("Happy");
        moodCombo.setStyle("-fx-background-color: " + CARD_COLOR + ";");
        Button searchButton = createStyledButton("🔍 Search", HIGHLIGHT_COLOR);
        searchBox.getChildren().addAll(moodCombo, searchButton);
        
        VBox resultsBox = new VBox(15);
        
        searchButton.setOnAction(e -> {
            resultsBox.getChildren().clear();
            List<DiaryEntry> entries = dbManager.getEntriesByMood(
                currentUser.getUserId(),
                moodCombo.getValue(),
                userPassword
            );
            
            if (entries.isEmpty()) {
                Label noResults = new Label("No entries found with this mood.");
                noResults.setTextFill(Color.web(HIGHLIGHT_COLOR));
                resultsBox.getChildren().add(noResults);
            } else {
                for (DiaryEntry entry : entries) {
                    resultsBox.getChildren().add(createEntryCard(entry));
                }
            }
        });
        
        box.getChildren().addAll(titleLabel, searchBox, resultsBox);
        
        ScrollPane scrollPane = new ScrollPane(box);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: " + BG_COLOR + "; -fx-background-color: " + BG_COLOR + ";");
        return new VBox(scrollPane);
    }
    
    // ==================== HELPER METHODS ====================
    
    private VBox createEntryCard(DiaryEntry entry) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: " + CARD_COLOR + "; " +
                     "-fx-background-radius: 10; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 2);");
        card.setMaxWidth(700);
        
        HBox headerBox = new HBox(20);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        Label dateLabel = new Label("📅 " + entry.getEntryDate().format(dateFormatter));
        dateLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        dateLabel.setTextFill(Color.web(HIGHLIGHT_COLOR));
        
        Label moodLabel = new Label(getMoodEmoji(entry.getMood()) + " " + entry.getMood());
        moodLabel.setFont(Font.font("System", 14));
        moodLabel.setTextFill(Color.web(TEXT_COLOR));
        
        headerBox.getChildren().addAll(dateLabel, moodLabel);
        
        Label contentLabel = new Label(entry.getContent());
        contentLabel.setWrapText(true);
        contentLabel.setTextFill(Color.web(TEXT_COLOR));
        contentLabel.setFont(Font.font("System", 13));
        
        card.getChildren().addAll(headerBox, new Separator(), contentLabel);
        return card;
    }
    
    private String getMoodEmoji(String mood) {
        switch (mood.toLowerCase()) {
            case "happy": return "😊";
            case "sad": return "😢";
            case "excited": return "🤩";
            case "anxious": return "😰";
            case "calm": return "😌";
            case "angry": return "😠";
            case "grateful": return "🙏";
            case "tired": return "😴";
            default: return "😐";
        }
    }
    
    private VBox createStyledCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(30));
        card.setMaxWidth(400);
        card.setStyle("-fx-background-color: " + CARD_COLOR + "; " +
                     "-fx-background-radius: 15; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 15, 0, 0, 5);");
        return card;
    }
    
    private TextField createStyledTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefHeight(40);
        field.setStyle("-fx-background-color: " + ACCENT_COLOR + "; " +
                      "-fx-text-fill: " + TEXT_COLOR + "; " +
                      "-fx-prompt-text-fill: #888888; " +
                      "-fx-background-radius: 5;");
        return field;
    }
    
    private PasswordField createStyledPasswordField(String prompt) {
        PasswordField field = new PasswordField();
        field.setPromptText(prompt);
        field.setPrefHeight(40);
        field.setStyle("-fx-background-color: " + ACCENT_COLOR + "; " +
                      "-fx-text-fill: " + TEXT_COLOR + "; " +
                      "-fx-prompt-text-fill: #888888; " +
                      "-fx-background-radius: 5;");
        return field;
    }
    
    private Button createStyledButton(String text, String color) {
        Button button = new Button(text);
        button.setPrefWidth(200);
        button.setPrefHeight(40);
        button.setStyle("-fx-background-color: " + color + "; " +
                       "-fx-text-fill: " + TEXT_COLOR + "; " +
                       "-fx-font-weight: bold; " +
                       "-fx-background-radius: 5; " +
                       "-fx-cursor: hand;");
        
        button.setOnMouseEntered(e -> 
            button.setStyle("-fx-background-color: derive(" + color + ", 20%); " +
                          "-fx-text-fill: " + TEXT_COLOR + "; " +
                          "-fx-font-weight: bold; " +
                          "-fx-background-radius: 5; " +
                          "-fx-cursor: hand;")
        );
        
        button.setOnMouseExited(e -> 
            button.setStyle("-fx-background-color: " + color + "; " +
                          "-fx-text-fill: " + TEXT_COLOR + "; " +
                          "-fx-font-weight: bold; " +
                          "-fx-background-radius: 5; " +
                          "-fx-cursor: hand;")
        );
        
        return button;
    }
    
    private Button createNavButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(180);
        button.setPrefHeight(50);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle("-fx-background-color: " + ACCENT_COLOR + "; " +
                       "-fx-text-fill: " + TEXT_COLOR + "; " +
                       "-fx-font-size: 14; " +
                       "-fx-background-radius: 8; " +
                       "-fx-cursor: hand;");
        
        button.setOnMouseEntered(e -> 
            button.setStyle("-fx-background-color: " + HIGHLIGHT_COLOR + "; " +
                          "-fx-text-fill: " + TEXT_COLOR + "; " +
                          "-fx-font-size: 14; " +
                          "-fx-background-radius: 8; " +
                          "-fx-cursor: hand;")
        );
        
        button.setOnMouseExited(e -> 
            button.setStyle("-fx-background-color: " + ACCENT_COLOR + "; " +
                          "-fx-text-fill: " + TEXT_COLOR + "; " +
                          "-fx-font-size: 14; " +
                          "-fx-background-radius: 8; " +
                          "-fx-cursor: hand;")
        );
        
        return button;
    }
    
    private Button createSmallButton(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: " + HIGHLIGHT_COLOR + "; " +
                       "-fx-text-fill: " + TEXT_COLOR + "; " +
                       "-fx-font-size: 12; " +
                       "-fx-background-radius: 5; " +
                       "-fx-cursor: hand;");
        return button;
    }
    
    @Override
    public void stop() {
        dbManager.close();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}