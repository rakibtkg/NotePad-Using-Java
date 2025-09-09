package com.rakib;

import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

/**
 * Line number area that properly synchronizes with TextArea
 */
public class LineNumberArea extends VBox {
    private final TextArea textArea;
    private final VBox lineNumberContainer;
    private int currentLineCount = 0;
    private ChangeListener<String> textChangeListener;
    private ChangeListener<Number> caretListener;
    private ChangeListener<Number> scrollListener;
    
    public LineNumberArea(TextArea textArea) {
        this.textArea = textArea;
        this.lineNumberContainer = new VBox();
        
        setupLayout();
        setupListeners();
        updateLineNumbers();
    }
    
    private void setupLayout() {
        setAlignment(Pos.TOP_RIGHT);
        setPrefWidth(50);
        setMinWidth(50);
        setMaxWidth(50);
        setPadding(new Insets(4, 8, 4, 4));
        setStyle("-fx-background-color: #f8f8f8; -fx-border-color: #d0d0d0; -fx-border-width: 0 1 0 0;");
        
        lineNumberContainer.setAlignment(Pos.TOP_RIGHT);
        lineNumberContainer.setSpacing(0);
        getChildren().add(lineNumberContainer);
    }
    
    private void setupListeners() {
        // Text change listener
        textChangeListener = (obs, oldText, newText) -> updateLineNumbers();
        textArea.textProperty().addListener(textChangeListener);
        
        // Caret position listener for highlighting current line
        caretListener = (obs, oldPos, newPos) -> highlightCurrentLine();
        textArea.caretPositionProperty().addListener(caretListener);
        
        // Scroll position listener to keep line numbers in sync
        if (textArea.getParent() instanceof ScrollPane scrollPane) {
            scrollListener = (obs, oldVal, newVal) -> synchronizeScroll();
            scrollPane.vvalueProperty().addListener(scrollListener);
        }
    }
    
    private void updateLineNumbers() {
        String text = textArea.getText();
        int lineCount = countLines(text);
        
        if (lineCount != currentLineCount) {
            currentLineCount = lineCount;
            rebuildLineNumbers();
        }
        
        highlightCurrentLine();
    }
    
    private int countLines(String text) {
        if (text == null || text.isEmpty()) {
            return 1;
        }
        
        int lines = 1;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '\n') {
                lines++;
            }
        }
        return lines;
    }
    
    private void rebuildLineNumbers() {
        lineNumberContainer.getChildren().clear();
        
        for (int i = 1; i <= currentLineCount; i++) {
            Label lineLabel = createLineLabel(i);
            lineNumberContainer.getChildren().add(lineLabel);
        }
    }
    
    private Label createLineLabel(int lineNumber) {
        Label label = new Label(String.valueOf(lineNumber));
        
        // Use the same font as the text area for proper alignment
        Font textAreaFont = textArea.getFont();
        if (textAreaFont != null) {
            label.setFont(Font.font(textAreaFont.getFamily(), textAreaFont.getSize()));
        } else {
            label.setFont(Font.font("Courier New", 14));
        }
        
        label.setTextFill(Color.GRAY);
        label.setAlignment(Pos.CENTER_RIGHT);
        label.setPrefWidth(40);
        label.setMinHeight(getLineHeight());
        label.setStyle("-fx-padding: 0 4 0 0; -fx-background-color: transparent;");
        
        return label;
    }
    
    private double getLineHeight() {
        // Calculate line height based on font size
        Font font = textArea.getFont();
        if (font != null) {
            Text text = new Text("Ag");
            text.setFont(font);
            return text.getBoundsInLocal().getHeight() + 2; // Add small padding
        }
        return 20; // Default line height
    }
    
    private void highlightCurrentLine() {
        if (lineNumberContainer.getChildren().isEmpty()) {
            return;
        }
        
        // Reset all line labels
        for (int i = 0; i < lineNumberContainer.getChildren().size(); i++) {
            Label label = (Label) lineNumberContainer.getChildren().get(i);
            label.setStyle("-fx-padding: 0 4 0 0; -fx-background-color: transparent;");
            label.setTextFill(Color.GRAY);
        }
        
        // Highlight current line
        int currentLine = getCurrentLineNumber();
        if (currentLine > 0 && currentLine <= lineNumberContainer.getChildren().size()) {
            Label currentLabel = (Label) lineNumberContainer.getChildren().get(currentLine - 1);
            currentLabel.setStyle("-fx-padding: 0 4 0 0; -fx-background-color: #e8e8e8;");
            currentLabel.setTextFill(Color.BLACK);
        }
    }
    
    private int getCurrentLineNumber() {
        String text = textArea.getText();
        int caretPosition = textArea.getCaretPosition();
        
        if (text == null || text.isEmpty() || caretPosition <= 0) {
            return 1;
        }
        
        int lineNumber = 1;
        for (int i = 0; i < Math.min(caretPosition, text.length()); i++) {
            if (text.charAt(i) == '\n') {
                lineNumber++;
            }
        }
        
        return lineNumber;
    }
    
    private void synchronizeScroll() {
        // This method can be enhanced to synchronize scrolling
        // For now, we'll rely on the layout manager
    }
    
    public void updateFont(Font newFont) {
        // Update line number fonts when text area font changes
        for (int i = 0; i < lineNumberContainer.getChildren().size(); i++) {
            Label label = (Label) lineNumberContainer.getChildren().get(i);
            label.setFont(Font.font(newFont.getFamily(), newFont.getSize()));
            label.setMinHeight(getLineHeight());
        }
    }
    
    // Clean up listeners when the component is removed
    public void dispose() {
        if (textChangeListener != null) {
            textArea.textProperty().removeListener(textChangeListener);
        }
        if (caretListener != null) {
            textArea.caretPositionProperty().removeListener(caretListener);
        }
        if (scrollListener != null && textArea.getParent() instanceof ScrollPane) {
            ScrollPane scrollPane = (ScrollPane) textArea.getParent();
            scrollPane.vvalueProperty().removeListener(scrollListener);
        }
    }
}
