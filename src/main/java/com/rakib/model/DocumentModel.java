package com.rakib.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Stack;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Model representing a text document with undo/redo functionality
 */
public class DocumentModel {

    // Document properties
    private final StringProperty content = new SimpleStringProperty("");
    private final StringProperty fileName = new SimpleStringProperty("Untitled");
    private final ObjectProperty<Path> filePath = new SimpleObjectProperty<>();
    private final BooleanProperty modified = new SimpleBooleanProperty(false);
    private final BooleanProperty saved = new SimpleBooleanProperty(true);

    // Document statistics
    private final IntegerProperty lineCount = new SimpleIntegerProperty(1);
    private final IntegerProperty wordCount = new SimpleIntegerProperty(0);
    private final IntegerProperty characterCount = new SimpleIntegerProperty(0);

    // Cursor position
    private final IntegerProperty caretLine = new SimpleIntegerProperty(1);
    private final IntegerProperty caretColumn = new SimpleIntegerProperty(1);
    private final IntegerProperty caretPosition = new SimpleIntegerProperty(0);

    // Undo/Redo functionality
    private final Stack<DocumentState> undoStack = new Stack<>();
    private final Stack<DocumentState> redoStack = new Stack<>();
    private final int maxUndoSteps = 100;

    // Find/Replace
    private final StringProperty searchText = new SimpleStringProperty("");
    private final BooleanProperty matchCase = new SimpleBooleanProperty(false);
    private final ObservableList<SearchResult> searchResults = FXCollections.observableArrayList();

    // Auto-save
    private LocalDateTime lastSaved;
    private LocalDateTime lastModified;

    public DocumentModel() {
        this("", null);
    }

    public DocumentModel(String initialContent, Path filePath) {
        setContent(initialContent);
        setFilePath(filePath);
        if (filePath != null) {
            setFileName(filePath.getFileName().toString());
        }

        // Listen for content changes to update statistics and modified state
        content.addListener((obs, oldContent, newContent) -> {
            updateStatistics(newContent);
            if (!oldContent.equals(newContent)) {
                setModified(true);
                setSaved(false);
                lastModified = LocalDateTime.now();
            }
        });

        // Initialize statistics
        updateStatistics(initialContent);
    }

    /**
     * Save the current state for undo functionality
     */
    public void saveStateForUndo() {
        DocumentState state = new DocumentState(
                getContent(),
                getCaretPosition(),
                LocalDateTime.now()
        );

        undoStack.push(state);

        // Limit stack size
        if (undoStack.size() > maxUndoSteps) {
            undoStack.remove(0);
        }

        // Clear redo stack when new state is saved
        redoStack.clear();
    }

    /**
     * Undo the last change
     */
    public boolean undo() {
        if (canUndo()) {
            // Save current state to redo stack
            DocumentState currentState = new DocumentState(
                    getContent(),
                    getCaretPosition(),
                    LocalDateTime.now()
            );
            redoStack.push(currentState);

            // Restore previous state
            DocumentState previousState = undoStack.pop();
            setContent(previousState.content);
            setCaretPosition(previousState.caretPosition);

            return true;
        }
        return false;
    }

    /**
     * Redo the last undone change
     */
    public boolean redo() {
        if (canRedo()) {
            // Save current state to undo stack
            DocumentState currentState = new DocumentState(
                    getContent(),
                    getCaretPosition(),
                    LocalDateTime.now()
            );
            undoStack.push(currentState);

            // Restore next state
            DocumentState nextState = redoStack.pop();
            setContent(nextState.content);
            setCaretPosition(nextState.caretPosition);

            return true;
        }
        return false;
    }

    /**
     * Check if undo is possible
     */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    /**
     * Check if redo is possible
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /**
     * Load content from file
     */
    public void loadFromFile(Path filePath) throws IOException {
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        String content = String.join("\n", lines);

        setContent(content);
        setFilePath(filePath);
        setFileName(filePath.getFileName().toString());
        setModified(false);
        setSaved(true);
        lastSaved = LocalDateTime.now();

        // Clear undo/redo history
        undoStack.clear();
        redoStack.clear();
    }

    /**
     * Save content to file
     */
    public void saveToFile(Path filePath) throws IOException {
        Files.write(filePath, getContent().getBytes(StandardCharsets.UTF_8));

        setFilePath(filePath);
        setFileName(filePath.getFileName().toString());
        setModified(false);
        setSaved(true);
        lastSaved = LocalDateTime.now();

        // Add to recent files
        SettingsModel.getInstance().addRecentFile(filePath.toString());
    }

    /**
     * Update document statistics based on content
     */
    private void updateStatistics(String content) {
        if (content == null) {
            content = "";
        }

        // Character count
        setCharacterCount(content.length());

        // Line count
        if (content.isEmpty()) {
            setLineCount(1);
        } else {
            setLineCount((int) content.chars().filter(ch -> ch == '\n').count() + 1);
        }

        // Word count
        if (content.trim().isEmpty()) {
            setWordCount(0);
        } else {
            String[] words = content.trim().split("\\s+");
            setWordCount(words.length);
        }
    }

    /**
     * Update caret position information
     */
    public void updateCaretPosition(int position, String content) {
        setCaretPosition(position);

        if (content == null || content.isEmpty()) {
            setCaretLine(1);
            setCaretColumn(1);
            return;
        }

        // Calculate line and column from caret position
        String beforeCaret = content.substring(0, Math.min(position, content.length()));
        int line = (int) beforeCaret.chars().filter(ch -> ch == '\n').count() + 1;

        int lastNewlineIndex = beforeCaret.lastIndexOf('\n');
        int column = lastNewlineIndex == -1 ? position + 1 : position - lastNewlineIndex;

        setCaretLine(line);
        setCaretColumn(column);
    }

    /**
     * Find text in the document
     */
    public void findText(String searchText, boolean matchCase) {
        setSearchText(searchText);
        setMatchCase(matchCase);
        searchResults.clear();

        if (searchText == null || searchText.isEmpty()) {
            return;
        }

        String content = getContent();
        String searchIn = matchCase ? content : content.toLowerCase();
        String searchFor = matchCase ? searchText : searchText.toLowerCase();

        int index = 0;
        while ((index = searchIn.indexOf(searchFor, index)) != -1) {
            searchResults.add(new SearchResult(index, searchText.length()));
            index += searchText.length();
        }
    }

    /**
     * Replace text in the document
     */
    public int replaceText(String searchText, String replaceText, boolean matchCase, boolean replaceAll) {
        if (searchText == null || searchText.isEmpty()) {
            return 0;
        }

        saveStateForUndo();

        String content = getContent();
        String result;
        int replacements;

        if (replaceAll) {
            if (matchCase) {
                result = content.replace(searchText, replaceText);
            } else {
                result = content.replaceAll("(?i)" + java.util.regex.Pattern.quote(searchText), replaceText);
            }
            replacements = (content.length() - result.length())
                    / (searchText.length() - replaceText.length());
        } else {
            // Replace first occurrence
            String searchIn = matchCase ? content : content.toLowerCase();
            String searchFor = matchCase ? searchText : searchText.toLowerCase();

            int index = searchIn.indexOf(searchFor);
            if (index != -1) {
                result = content.substring(0, index) + replaceText
                        + content.substring(index + searchText.length());
                replacements = 1;
            } else {
                result = content;
                replacements = 0;
            }
        }

        setContent(result);
        return replacements;
    }

    // Property getters
    public StringProperty contentProperty() {
        return content;
    }

    public StringProperty fileNameProperty() {
        return fileName;
    }

    public ObjectProperty<Path> filePathProperty() {
        return filePath;
    }

    public BooleanProperty modifiedProperty() {
        return modified;
    }

    public BooleanProperty savedProperty() {
        return saved;
    }

    public IntegerProperty lineCountProperty() {
        return lineCount;
    }

    public IntegerProperty wordCountProperty() {
        return wordCount;
    }

    public IntegerProperty characterCountProperty() {
        return characterCount;
    }

    public IntegerProperty caretLineProperty() {
        return caretLine;
    }

    public IntegerProperty caretColumnProperty() {
        return caretColumn;
    }

    public IntegerProperty caretPositionProperty() {
        return caretPosition;
    }

    public StringProperty searchTextProperty() {
        return searchText;
    }

    public BooleanProperty matchCaseProperty() {
        return matchCase;
    }

    public ObservableList<SearchResult> getSearchResults() {
        return searchResults;
    }

    // Getters and setters
    public String getContent() {
        return content.get();
    }

    public void setContent(String content) {
        this.content.set(content);
    }

    public String getFileName() {
        return fileName.get();
    }

    public void setFileName(String fileName) {
        this.fileName.set(fileName);
    }

    public Path getFilePath() {
        return filePath.get();
    }

    public void setFilePath(Path filePath) {
        this.filePath.set(filePath);
    }

    public boolean isModified() {
        return modified.get();
    }

    public void setModified(boolean modified) {
        this.modified.set(modified);
    }

    public boolean isSaved() {
        return saved.get();
    }

    public void setSaved(boolean saved) {
        this.saved.set(saved);
    }

    public int getLineCount() {
        return lineCount.get();
    }

    public void setLineCount(int lineCount) {
        this.lineCount.set(lineCount);
    }

    public int getWordCount() {
        return wordCount.get();
    }

    public void setWordCount(int wordCount) {
        this.wordCount.set(wordCount);
    }

    public int getCharacterCount() {
        return characterCount.get();
    }

    public void setCharacterCount(int characterCount) {
        this.characterCount.set(characterCount);
    }

    public int getCaretLine() {
        return caretLine.get();
    }

    public void setCaretLine(int caretLine) {
        this.caretLine.set(caretLine);
    }

    public int getCaretColumn() {
        return caretColumn.get();
    }

    public void setCaretColumn(int caretColumn) {
        this.caretColumn.set(caretColumn);
    }

    public int getCaretPosition() {
        return caretPosition.get();
    }

    public void setCaretPosition(int caretPosition) {
        this.caretPosition.set(caretPosition);
    }

    public String getSearchText() {
        return searchText.get();
    }

    public void setSearchText(String searchText) {
        this.searchText.set(searchText);
    }

    public boolean isMatchCase() {
        return matchCase.get();
    }

    public void setMatchCase(boolean matchCase) {
        this.matchCase.set(matchCase);
    }

    public LocalDateTime getLastSaved() {
        return lastSaved;
    }

    public LocalDateTime getLastModified() {
        return lastModified;
    }

    /**
     * Inner class to represent a document state for undo/redo
     */
    private static class DocumentState {

        final String content;
        final int caretPosition;
        final LocalDateTime timestamp;

        DocumentState(String content, int caretPosition, LocalDateTime timestamp) {
            this.content = content;
            this.caretPosition = caretPosition;
            this.timestamp = timestamp;
        }
    }

    /**
     * Inner class to represent a search result
     */
    public static class SearchResult {

        private final int startIndex;
        private final int length;

        public SearchResult(int startIndex, int length) {
            this.startIndex = startIndex;
            this.length = length;
        }

        public int getStartIndex() {
            return startIndex;
        }

        public int getLength() {
            return length;
        }

        public int getEndIndex() {
            return startIndex + length;
        }
    }
}
