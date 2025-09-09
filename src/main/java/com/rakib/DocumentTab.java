package com.rakib;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Optional;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Tab;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.FileChooser;

/**
 * Represents a document tab with text editing capabilities
 */
public class DocumentTab extends Tab {
    private TextArea textArea;
    private File file;
    private final BooleanProperty modified = new SimpleBooleanProperty(false);
    private LineNumberArea lineNumberArea;
    private HBox contentBox;
    
    public DocumentTab() {
        this(null, "");
    }
    
    public DocumentTab(File file, String content) {
        this.file = file;
        
        // Create text area
        textArea = new TextArea(content);
        textArea.setWrapText(true);
        
        // Create line number area
        lineNumberArea = new LineNumberArea(textArea);
        
        // Create content layout
        contentBox = new HBox();
        contentBox.getChildren().add(textArea);
        HBox.setHgrow(textArea, Priority.ALWAYS);
        
        setContent(contentBox);
        
        // Setup text change listener
        textArea.textProperty().addListener((obs, oldText, newText) -> {
            if (!modified.get()) {
                modified.set(true);
                updateTitle();
            }
        });
        
        // Setup tab close request
        setOnCloseRequest(e -> {
            if (!close()) {
                e.consume();
            }
        });
        
        updateTitle();
    }
    
    public TextArea getTextArea() {
        return textArea;
    }
    
    public File getFile() {
        return file;
    }
    
    public boolean isModified() {
        return modified.get();
    }
    
    public BooleanProperty modifiedProperty() {
        return modified;
    }
    
    public void setShowLineNumbers(boolean show) {
        if (show && !contentBox.getChildren().contains(lineNumberArea)) {
            contentBox.getChildren().add(0, lineNumberArea);
        } else if (!show && contentBox.getChildren().contains(lineNumberArea)) {
            contentBox.getChildren().remove(lineNumberArea);
        }
    }
    
    public void updateFont(javafx.scene.text.Font font) {
        textArea.setFont(font);
        if (lineNumberArea != null) {
            lineNumberArea.updateFont(font);
        }
    }
    
    public boolean save() {
        if (file == null) {
            return saveAs();
        }
        
        try {
            Files.writeString(file.toPath(), textArea.getText());
            modified.set(false);
            updateTitle();
            return true;
        } catch (IOException e) {
            showAlert("Error", "Could not save file: " + e.getMessage());
            return false;
        }
    }
    
    public boolean saveAs() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save File");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Text Files", "*.txt"),
            new FileChooser.ExtensionFilter("Markdown Files", "*.md"),
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        if (file != null) {
            fileChooser.setInitialFileName(file.getName());
            fileChooser.setInitialDirectory(file.getParentFile());
        }
        
        File newFile = fileChooser.showSaveDialog(getTabPane().getScene().getWindow());
        if (newFile != null) {
            file = newFile;
            return save();
        }
        
        return false;
    }
    
    public boolean close() {
        if (modified.get()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Unsaved Changes");
            alert.setHeaderText("Save changes to " + getText() + "?");
            alert.setContentText("Your changes will be lost if you don't save them.");
            
            ButtonType saveButton = new ButtonType("Save");
            ButtonType discardButton = new ButtonType("Don't Save");
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            
            alert.getButtonTypes().setAll(saveButton, discardButton, cancelButton);
            
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent()) {
                if (result.get() == saveButton) {
                    return save();
                }
                return result.get() == discardButton;
            }
        }
        
        return true;
    }
    
    private void updateTitle() {
        String title = file != null ? file.getName() : "Untitled";
        if (modified.get()) {
            title += " *";
        }
        setText(title);
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
