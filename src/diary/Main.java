package diary;

import javafx.application.Application;

/**
 * Main entry point for the Personal Diary Application
 * Launches JavaFX GUI
 */
public class Main {
    public static void main(String[] args) {
        // Launch JavaFX GUI
        Application.launch(DiaryAppGUI.class, args);
        
        // To run the old console version instead, uncomment below:
        // DiaryApp app = new DiaryApp();
        // app.run();
    }
}