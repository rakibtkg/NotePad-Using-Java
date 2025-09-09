package com.rakib;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Find dialog for text search
 */
public class FindDialog extends Dialog<Void> {
    private final TextArea textArea;
    private TextField findField;
    private CheckBox matchCaseBox;
    private CheckBox regexBox;
    private Label statusLabel;
    
    public FindDialog(TextArea textArea) {
        this.textArea = textArea;
        
        setTitle("Find");
        setHeaderText("Find text in document");
        
        // Create the dialog pane
        DialogPane dialogPane = getDialogPane();
        dialogPane.getButtonTypes().addAll(ButtonType.CLOSE);
        
        // Create content
        VBox content = createContent();
        dialogPane.setContent(content);
        
        // Make dialog modeless
        initModality(Modality.NONE);
        
        // Focus on find field
        Platform.runLater(() -> findField.requestFocus());
    }
    
    private VBox createContent() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));
        
        // Create form
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        
        // Find field
        grid.add(new Label("Find:"), 0, 0);
        findField = new TextField();
        findField.setPrefColumnCount(20);
        grid.add(findField, 1, 0);
        
        // Options
        matchCaseBox = new CheckBox("Match case");
        regexBox = new CheckBox("Regular expression");
        
        VBox optionsBox = new VBox(5);
        optionsBox.getChildren().addAll(matchCaseBox, regexBox);
        grid.add(optionsBox, 1, 1);
        
        // Buttons
        Button findNextButton = new Button("Find Next");
        Button findPrevButton = new Button("Find Previous");
        
        findNextButton.setOnAction(e -> findNext());
        findPrevButton.setOnAction(e -> findPrevious());
        
        VBox buttonBox = new VBox(5);
        buttonBox.getChildren().addAll(findNextButton, findPrevButton);
        grid.add(buttonBox, 2, 0, 1, 2);
        
        // Status label
        statusLabel = new Label("");
        
        vbox.getChildren().addAll(grid, statusLabel);
        
        // Enter key handler
        findField.setOnAction(e -> findNext());
        
        return vbox;
    }
    
    private void findNext() {
        String searchText = findField.getText();
        if (searchText.isEmpty()) {
            statusLabel.setText("Please enter text to find");
            return;
        }
        
        String content = textArea.getText();
        int startIndex = Math.max(0, textArea.getCaretPosition());
        
        int foundIndex = findInText(content, searchText, startIndex, true);
        
        if (foundIndex >= 0) {
            selectFoundText(foundIndex, searchText.length());
            statusLabel.setText("Found");
        } else {
            // Try from beginning
            foundIndex = findInText(content, searchText, 0, true);
            if (foundIndex >= 0 && foundIndex < startIndex) {
                selectFoundText(foundIndex, searchText.length());
                statusLabel.setText("Found (wrapped to beginning)");
            } else {
                statusLabel.setText("Text not found");
            }
        }
    }
    
    private void findPrevious() {
        String searchText = findField.getText();
        if (searchText.isEmpty()) {
            statusLabel.setText("Please enter text to find");
            return;
        }
        
        String content = textArea.getText();
        int startIndex = Math.min(content.length(), textArea.getCaretPosition() - 1);
        
        int foundIndex = findInText(content, searchText, startIndex, false);
        
        if (foundIndex >= 0) {
            selectFoundText(foundIndex, searchText.length());
            statusLabel.setText("Found");
        } else {
            // Try from end
            foundIndex = findInText(content, searchText, content.length(), false);
            if (foundIndex >= 0 && foundIndex > startIndex) {
                selectFoundText(foundIndex, searchText.length());
                statusLabel.setText("Found (wrapped to end)");
            } else {
                statusLabel.setText("Text not found");
            }
        }
    }
    
    private int findInText(String content, String searchText, int startIndex, boolean forward) {
        try {
            if (regexBox.isSelected()) {
                int flags = matchCaseBox.isSelected() ? 0 : Pattern.CASE_INSENSITIVE;
                Pattern pattern = Pattern.compile(searchText, flags);
                Matcher matcher = pattern.matcher(content);
                
                if (forward) {
                    if (matcher.find(startIndex)) {
                        return matcher.start();
                    }
                } else {
                    int lastFound = -1;
                    matcher.region(0, startIndex);
                    while (matcher.find()) {
                        lastFound = matcher.start();
                    }
                    return lastFound;
                }
            } else {
                String textToSearch = matchCaseBox.isSelected() ? content : content.toLowerCase();
                String textToFind = matchCaseBox.isSelected() ? searchText : searchText.toLowerCase();
                
                if (forward) {
                    return textToSearch.indexOf(textToFind, startIndex);
                } else {
                    return textToSearch.lastIndexOf(textToFind, startIndex);
                }
            }
        } catch (PatternSyntaxException e) {
            statusLabel.setText("Invalid regular expression");
        }
        
        return -1;
    }
    
    private void selectFoundText(int index, int length) {
        textArea.selectRange(index, index + length);
        textArea.requestFocus();
    }
}
