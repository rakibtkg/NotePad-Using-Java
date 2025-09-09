package com.rakib;

import com.rakib.controller.MainController;
import com.rakib.model.SettingsModel;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

/**
 * Smart Notepad - A feature-rich text editor built with JavaFX
 *
 * Features: - File Operations (New, Open, Save, Recent Files) - Advanced
 * Editing (Undo/Redo, Find/Replace) - Text Formatting (Fonts, Colors, Styles) -
 * Themes (Light/Dark mode) - Multi-tab Support - Status Bar with statistics -
 * Zoom functionality - And much more!
 */
public class SmartNotepadApp extends Application {

    private MainController mainController;
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        try {
            // Initialize the application
            initializeApplication();

            // Create the main view and controller
            mainController = new MainController(primaryStage);

            // Set up the primary stage
            setupPrimaryStage();

            // Show the application
            primaryStage.show();

        } catch (Exception e) {
            showErrorDialog("Startup Error", "Failed to start Smart Notepad", e.getMessage());
            Platform.exit();
        }
    }

    private void initializeApplication() {
        // Set application properties
        System.setProperty("prism.lcdtext", "false"); // Better text rendering

        // Initialize settings
        SettingsModel.getInstance().loadSettings();
    }

    private void setupPrimaryStage() {
        primaryStage.setTitle("Smart Notepad - Untitled");
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);

        // Set application icon
        try {
            primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/icons/notepad-icon.png")));
        } catch (Exception e) {
            // Icon not found, continue without it
        }

        // Handle window close request
        primaryStage.setOnCloseRequest(this::handleCloseRequest);

        // Apply saved window settings
        SettingsModel settings = SettingsModel.getInstance();
        if (settings.isRememberWindowSize()) {
            primaryStage.setWidth(settings.getWindowWidth());
            primaryStage.setHeight(settings.getWindowHeight());
            if (settings.isWindowMaximized()) {
                primaryStage.setMaximized(true);
            }
        }
    }

    private void handleCloseRequest(WindowEvent event) {
        if (mainController != null && !mainController.canCloseApplication()) {
            event.consume(); // Cancel the close request
        } else {
            // Save settings before closing
            SettingsModel settings = SettingsModel.getInstance();
            if (settings.isRememberWindowSize()) {
                settings.setWindowWidth(primaryStage.getWidth());
                settings.setWindowHeight(primaryStage.getHeight());
                settings.setWindowMaximized(primaryStage.isMaximized());
            }
            settings.saveSettings();
        }
    }

    private void showErrorDialog(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @Override
    public void stop() {
        // Cleanup when application is closing
        if (mainController != null) {
            mainController.cleanup();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
