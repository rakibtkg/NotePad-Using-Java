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
 * Replace dialog for text search and replace
 */
public class ReplaceDialog extends Dialog<Void> {
    private final TextArea textArea;
    private TextField findField;
    private TextField replaceField;
    private CheckBox matchCaseBox;
    private CheckBox regexBox;
    private Label statusLabel;
    
    public ReplaceDialog(TextArea textArea) {
        this.textArea = textArea;
        
        setTitle("Replace");
        setHeaderText("Find and replace text in document");
        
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
        
        // Replace field
        grid.add(new Label("Replace:"), 0, 1);
        replaceField = new TextField();
        replaceField.setPrefColumnCount(20);
        grid.add(replaceField, 1, 1);
        
        // Options
        matchCaseBox = new CheckBox("Match case");
        regexBox = new CheckBox("Regular expression");
        
        VBox optionsBox = new VBox(5);
        optionsBox.getChildren().addAll(matchCaseBox, regexBox);
        grid.add(optionsBox, 1, 2);
        
        // Buttons
        Button findNextButton = new Button("Find Next");
        Button replaceButton = new Button("Replace");
        Button replaceAllButton = new Button("Replace All");
        
        findNextButton.setOnAction(e -> findNext());
        replaceButton.setOnAction(e -> replace());
        replaceAllButton.setOnAction(e -> replaceAll());
        
        VBox buttonBox = new VBox(5);
        buttonBox.getChildren().addAll(findNextButton, replaceButton, replaceAllButton);
        grid.add(buttonBox, 2, 0, 1, 3);
        
        // Status label
        statusLabel = new Label("");
        
        vbox.getChildren().addAll(grid, statusLabel);
        
        // Enter key handler
        findField.setOnAction(e -> findNext());
        replaceField.setOnAction(e -> replace());
        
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
        
        int foundIndex = findInText(content, searchText, startIndex);
        
        if (foundIndex >= 0) {
            selectFoundText(foundIndex, getMatchLength(content, searchText, foundIndex));
            statusLabel.setText("Found");
        } else {
            // Try from beginning
            foundIndex = findInText(content, searchText, 0);
            if (foundIndex >= 0 && foundIndex < startIndex) {
                selectFoundText(foundIndex, getMatchLength(content, searchText, foundIndex));
                statusLabel.setText("Found (wrapped to beginning)");
            } else {
                statusLabel.setText("Text not found");
            }
        }
    }
    
    private void replace() {
        String searchText = findField.getText();
        String replaceText = replaceField.getText();
        
        if (searchText.isEmpty()) {
            statusLabel.setText("Please enter text to find");
            return;
        }
        
        String selectedText = textArea.getSelectedText();
        if (selectedText != null && matches(selectedText, searchText)) {
            textArea.replaceSelection(replaceText);
            statusLabel.setText("Replaced");
            findNext(); // Find next occurrence
        } else {
            findNext(); // Find first occurrence
        }
    }
    
    private void replaceAll() {
        String searchText = findField.getText();
        String replaceText = replaceField.getText();
        
        if (searchText.isEmpty()) {
            statusLabel.setText("Please enter text to find");
            return;
        }
        
        String content = textArea.getText();
        String newContent;
        int replaceCount = 0;
        
        try {
            if (regexBox.isSelected()) {
                int flags = matchCaseBox.isSelected() ? 0 : Pattern.CASE_INSENSITIVE;
                Pattern pattern = Pattern.compile(searchText, flags);
                Matcher matcher = pattern.matcher(content);
                
                StringBuffer sb = new StringBuffer();
                while (matcher.find()) {
                    matcher.appendReplacement(sb, replaceText);
                    replaceCount++;
                }
                matcher.appendTail(sb);
                newContent = sb.toString();
            } else {
                if (matchCaseBox.isSelected()) {
                    String temp = content;
                    while (temp.contains(searchText)) {
                        temp = temp.replaceFirst(Pattern.quote(searchText), Matcher.quoteReplacement(replaceText));
                        replaceCount++;
                    }
                    newContent = temp;
                } else {
                    String temp = content;
                    String lowerContent = content.toLowerCase();
                    String lowerSearch = searchText.toLowerCase();
                    
                    while (lowerContent.contains(lowerSearch)) {
                        int index = lowerContent.indexOf(lowerSearch);
                        temp = temp.substring(0, index) + replaceText + temp.substring(index + searchText.length());
                        lowerContent = temp.toLowerCase();
                        replaceCount++;
                    }
                    newContent = temp;
                }
            }
            
            textArea.setText(newContent);
            statusLabel.setText("Replaced " + replaceCount + " occurrence(s)");
            
        } catch (PatternSyntaxException e) {
            statusLabel.setText("Invalid regular expression");
        }
    }
    
    private int findInText(String content, String searchText, int startIndex) {
        try {
            if (regexBox.isSelected()) {
                int flags = matchCaseBox.isSelected() ? 0 : Pattern.CASE_INSENSITIVE;
                Pattern pattern = Pattern.compile(searchText, flags);
                Matcher matcher = pattern.matcher(content);
                
                if (matcher.find(startIndex)) {
                    return matcher.start();
                }
            } else {
                String textToSearch = matchCaseBox.isSelected() ? content : content.toLowerCase();
                String textToFind = matchCaseBox.isSelected() ? searchText : searchText.toLowerCase();
                
                return textToSearch.indexOf(textToFind, startIndex);
            }
        } catch (PatternSyntaxException e) {
            statusLabel.setText("Invalid regular expression");
        }
        
        return -1;
    }
    
    private int getMatchLength(String content, String searchText, int index) {
        if (regexBox.isSelected()) {
            try {
                int flags = matchCaseBox.isSelected() ? 0 : Pattern.CASE_INSENSITIVE;
                Pattern pattern = Pattern.compile(searchText, flags);
                Matcher matcher = pattern.matcher(content);
                
                if (matcher.find(index) && matcher.start() == index) {
                    return matcher.end() - matcher.start();
                }
            } catch (PatternSyntaxException e) {
                // Fall back to literal length
            }
        }
        
        return searchText.length();
    }
    
    private boolean matches(String text, String searchText) {
        if (regexBox.isSelected()) {
            try {
                int flags = matchCaseBox.isSelected() ? 0 : Pattern.CASE_INSENSITIVE;
                Pattern pattern = Pattern.compile(searchText, flags);
                return pattern.matcher(text).matches();
            } catch (PatternSyntaxException e) {
                return false;
            }
        } else {
            if (matchCaseBox.isSelected()) {
                return text.equals(searchText);
            } else {
                return text.equalsIgnoreCase(searchText);
            }
        }
    }
    
    private void selectFoundText(int index, int length) {
        textArea.selectRange(index, index + length);
        textArea.requestFocus();
    }
}
