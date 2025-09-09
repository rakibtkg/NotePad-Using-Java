package com.rakib;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Status bar component for the Smart Notepad
 */
public class StatusBar {
    private HBox statusBar;
    private Label positionLabel;
    private Label wordCountLabel;
    private Label charCountLabel;
    private Label modifiedLabel;
    private Label zoomLabel;
    
    public StatusBar() {
        createStatusBar();
    }
    
    private void createStatusBar() {
        statusBar = new HBox(10);
        statusBar.setPadding(new Insets(5));
        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.setStyle("-fx-border-color: lightgray; -fx-border-width: 1 0 0 0;");
        
        // Position label
        positionLabel = new Label("Line: 1, Column: 1");
        
        // Separator
        Region spacer1 = new Region();
        spacer1.setPrefWidth(20);
        
        // Word count label
        wordCountLabel = new Label("Words: 0");
        
        // Character count label
        charCountLabel = new Label("Characters: 0");
        
        // Separator
        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);
        
        // Modified status
        modifiedLabel = new Label("");
        
        // Zoom level
        zoomLabel = new Label("Zoom: 100%");
        
        statusBar.getChildren().addAll(
            positionLabel,
            spacer1,
            wordCountLabel,
            charCountLabel,
            spacer2,
            modifiedLabel,
            zoomLabel
        );
    }
    
    public HBox getNode() {
        return statusBar;
    }
    
    public void update(DocumentTab tab) {
        if (tab == null) {
            positionLabel.setText("Line: 1, Column: 1");
            wordCountLabel.setText("Words: 0");
            charCountLabel.setText("Characters: 0");
            modifiedLabel.setText("");
            return;
        }
        
        var textArea = tab.getTextArea();
        
        // Update position
        int caretPosition = textArea.getCaretPosition();
        String text = textArea.getText();
        
        int line = 1;
        int column = 1;
        
        for (int i = 0; i < caretPosition && i < text.length(); i++) {
            if (text.charAt(i) == '\n') {
                line++;
                column = 1;
            } else {
                column++;
            }
        }
        
        positionLabel.setText(String.format("Line: %d, Column: %d", line, column));
        
        // Update word count
        String[] words = text.trim().split("\\s+");
        int wordCount = text.trim().isEmpty() ? 0 : words.length;
        wordCountLabel.setText("Words: " + wordCount);
        
        // Update character count
        charCountLabel.setText("Characters: " + text.length());
        
        // Update modified status
        modifiedLabel.setText(tab.isModified() ? "Modified" : "Saved");
    }
    
    public void setZoom(double zoomLevel) {
        zoomLabel.setText(String.format("Zoom: %.0f%%", zoomLevel * 100));
    }
}
