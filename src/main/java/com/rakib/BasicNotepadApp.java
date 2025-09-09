package com.rakib;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * A minimal, CSS-free Smart Notepad to avoid JavaFX CSS StackOverflow issues
 */
public class BasicNotepadApp extends Application {
    private TextArea textArea;
    private Stage primaryStage;
    private File currentFile;
    private boolean isModified = false;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        
        // Create the main UI without any CSS
        VBox root = createMainLayout();
        
        Scene scene = new Scene(root, 800, 600);
        
        primaryStage.setTitle("Smart Notepad (Basic)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createMainLayout() {
        VBox root = new VBox();
        
        // Menu bar
        MenuBar menuBar = createMenuBar();
        
        // Text area
        textArea = new TextArea();
        textArea.setWrapText(true);
        textArea.textProperty().addListener((obs, oldText, newText) -> {
            if (!isModified) {
                isModified = true;
                updateTitle();
            }
        });
        
        VBox.setVgrow(textArea, Priority.ALWAYS);
        
        // Status bar
        Label statusBar = new Label("Ready");
        statusBar.setPadding(new Insets(5));
        
        root.getChildren().addAll(menuBar, textArea, statusBar);
        
        return root;
    }

    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();
        
        // File menu
        Menu fileMenu = new Menu("File");
        
        MenuItem newItem = new MenuItem("New");
        newItem.setOnAction(e -> newFile());
        
        MenuItem openItem = new MenuItem("Open");
        openItem.setOnAction(e -> openFile());
        
        MenuItem saveItem = new MenuItem("Save");
        saveItem.setOnAction(e -> saveFile());
        
        MenuItem saveAsItem = new MenuItem("Save As");
        saveAsItem.setOnAction(e -> saveAsFile());
        
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> primaryStage.close());
        
        fileMenu.getItems().addAll(newItem, openItem, new SeparatorMenuItem(), 
                                   saveItem, saveAsItem, new SeparatorMenuItem(), exitItem);
        
        // Edit menu
        Menu editMenu = new Menu("Edit");
        
        MenuItem undoItem = new MenuItem("Undo");
        undoItem.setOnAction(e -> textArea.undo());
        
        MenuItem redoItem = new MenuItem("Redo");
        redoItem.setOnAction(e -> textArea.redo());
        
        MenuItem cutItem = new MenuItem("Cut");
        cutItem.setOnAction(e -> textArea.cut());
        
        MenuItem copyItem = new MenuItem("Copy");
        copyItem.setOnAction(e -> textArea.copy());
        
        MenuItem pasteItem = new MenuItem("Paste");
        pasteItem.setOnAction(e -> textArea.paste());
        
        MenuItem selectAllItem = new MenuItem("Select All");
        selectAllItem.setOnAction(e -> textArea.selectAll());
        
        editMenu.getItems().addAll(undoItem, redoItem, new SeparatorMenuItem(),
                                   cutItem, copyItem, pasteItem, new SeparatorMenuItem(),
                                   selectAllItem);
        
        menuBar.getMenus().addAll(fileMenu, editMenu);
        
        return menuBar;
    }

    private void newFile() {
        if (checkSaveBeforeAction()) {
            textArea.clear();
            currentFile = null;
            isModified = false;
            updateTitle();
        }
    }

    private void openFile() {
        if (checkSaveBeforeAction()) {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Open File");
            fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text Files", "*.txt")
            );
            fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("All Files", "*.*")
            );
            
            File file = fileChooser.showOpenDialog(primaryStage);
            if (file != null) {
                loadFile(file);
            }
        }
    }

    private void saveFile() {
        if (currentFile != null) {
            saveToFile(currentFile);
        } else {
            saveAsFile();
        }
    }

    private void saveAsFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save File");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        File file = fileChooser.showSaveDialog(primaryStage);
        if (file != null) {
            saveToFile(file);
            currentFile = file;
            updateTitle();
        }
    }

    private void loadFile(File file) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            textArea.setText(content.toString());
            currentFile = file;
            isModified = false;
            updateTitle();
        } catch (IOException e) {
            showAlert("Error", "Could not load file: " + e.getMessage());
        }
    }

    private void saveToFile(File file) {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(textArea.getText());
            isModified = false;
            updateTitle();
        } catch (IOException e) {
            showAlert("Error", "Could not save file: " + e.getMessage());
        }
    }

    private boolean checkSaveBeforeAction() {
        if (isModified) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Unsaved Changes");
            alert.setHeaderText("You have unsaved changes.");
            alert.setContentText("Do you want to save before continuing?");
            
            ButtonType saveButton = new ButtonType("Save");
            ButtonType discardButton = new ButtonType("Discard");
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            
            alert.getButtonTypes().setAll(saveButton, discardButton, cancelButton);
            
            var result = alert.showAndWait();
            if (result.isPresent()) {
                if (result.get() == saveButton) {
                    saveFile();
                    return !isModified; // Only continue if save was successful
                }
                return result.get() == discardButton; // true for discard, false for cancel
            }
        }
        return true;
    }

    private void updateTitle() {
        String title = "Smart Notepad (Basic)";
        if (currentFile != null) {
            title += " - " + currentFile.getName();
        }
        if (isModified) {
            title += " *";
        }
        primaryStage.setTitle(title);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
