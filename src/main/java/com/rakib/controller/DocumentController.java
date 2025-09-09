package com.rakib.controller;

import java.io.File;

import com.rakib.model.DocumentModel;
import com.rakib.model.SettingsModel;
import com.rakib.view.MainView;

import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;

/**
 * Controller for individual document tabs
 */
public class DocumentController {

    private final DocumentModel document;
    private final MainView mainView;
    private final SettingsModel settings;

    private final Tab tab;
    private final TextArea textArea;
    private final VBox lineNumberColumn;
    private ScrollPane textScrollPane;
    private final BorderPane documentPane;

    public DocumentController(DocumentModel document, MainView mainView) {
        this.document = document;
        this.mainView = mainView;
        this.settings = SettingsModel.getInstance();

        // Create UI components
        this.tab = new Tab();
        this.textArea = new TextArea();
        this.lineNumberColumn = new VBox();
        this.documentPane = new BorderPane();

        // Setup components
        setupTab();
        setupTextArea();
        setupLineNumbers();
        setupLayout();
        setupBindings();

        // Load initial content
        textArea.setText(document.getContent());
    }

    /**
     * Setup the tab
     */
    private void setupTab() {
        // Bind tab text to document file name
        tab.textProperty().bind(Bindings.createStringBinding(
                () -> {
                    String name = document.getFileName();
                    return document.isModified() ? name + " *" : name;
                },
                document.fileNameProperty(),
                document.modifiedProperty()
        ));

        // Set tab content
        tab.setContent(documentPane);

        // Handle tab close request
        tab.setOnCloseRequest(e -> {
            // This will be handled by MainController
            e.consume();
        });
    }

    /**
     * Setup the text area
     */
    private void setupTextArea() {
        textArea.setWrapText(settings.isWordWrap());

        // Apply font settings
        updateFont();
        updateZoom();

        // Setup text change listener
        textArea.textProperty().addListener((obs, oldText, newText) -> {
            if (!newText.equals(document.getContent())) {
                document.saveStateForUndo();
                document.setContent(newText);
            }
        });

        // Setup caret position listener
        textArea.caretPositionProperty().addListener((obs, oldPos, newPos) -> {
            document.updateCaretPosition(newPos.intValue(), textArea.getText());
        });

        // Apply current formatting settings
        updateTextFormatting();
    }

    /**
     * Setup line numbers
     */
    private void setupLineNumbers() {
        lineNumberColumn.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #d0d0d0; -fx-border-width: 0 1 0 0;");
        lineNumberColumn.setPrefWidth(50);
        lineNumberColumn.setVisible(settings.isShowLineNumbers());

        updateLineNumbers();

        // Update line numbers when text changes
        textArea.textProperty().addListener((obs, oldText, newText) -> {
            Platform.runLater(this::updateLineNumbers);
        });
    }

    /**
     * Setup the layout
     */
    private void setupLayout() {
        HBox editorContainer = new HBox();

        textScrollPane = new ScrollPane(textArea);
        textScrollPane.setFitToWidth(true);
        textScrollPane.setFitToHeight(true);

        HBox.setHgrow(textScrollPane, Priority.ALWAYS);
        editorContainer.getChildren().addAll(lineNumberColumn, textScrollPane);

        documentPane.setCenter(editorContainer);
    }

    /**
     * Setup property bindings
     */
    private void setupBindings() {
        // Sync document content with text area
        document.contentProperty().addListener((obs, oldContent, newContent) -> {
            if (!textArea.getText().equals(newContent)) {
                int caretPos = textArea.getCaretPosition();
                textArea.setText(newContent);
                textArea.positionCaret(Math.min(caretPos, newContent.length()));
            }
        });
    }

    /**
     * Update line numbers display
     */
    private void updateLineNumbers() {
        if (!settings.isShowLineNumbers()) {
            return;
        }

        lineNumberColumn.getChildren().clear();

        String text = textArea.getText();
        if (text.isEmpty()) {
            text = "\n";
        }

        String[] lines = text.split("\n", -1);
        for (int i = 1; i <= lines.length; i++) {
            Label lineLabel = new Label(String.valueOf(i));
            lineLabel.setStyle("-fx-text-fill: #666; -fx-font-family: monospace; -fx-font-size: " + settings.getFontSize() + ";");
            lineLabel.setPrefWidth(40);
            lineLabel.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
            lineNumberColumn.getChildren().add(lineLabel);
        }
    }

    /**
     * Update font settings
     */
    private void updateFont() {
        Font font = Font.font(
                settings.getFontFamily(),
                settings.getFontSize()
        );
        textArea.setFont(font);
    }

    /**
     * Update zoom level
     */
    public void updateZoom() {
        double scaledSize = settings.getFontSize() * settings.getZoomLevel();
        Font font = Font.font(
                settings.getFontFamily(),
                scaledSize
        );
        textArea.setFont(font);
        updateLineNumbers(); // Update line number font size too
    }

    /**
     * Update text formatting (colors, styles)
     */
    private void updateTextFormatting() {
        StringBuilder style = new StringBuilder();

        // Text color
        style.append("-fx-text-fill: ").append(settings.getTextColor()).append(";");

        // Background color
        style.append("-fx-control-inner-background: ").append(settings.getBackgroundColor()).append(";");

        // Font weight
        if (settings.isBoldText()) {
            style.append("-fx-font-weight: bold;");
        }

        // Font style
        if (settings.isItalicText()) {
            style.append("-fx-font-style: italic;");
        }

        // Underline
        if (settings.isUnderlineText()) {
            style.append("-fx-underline: true;");
        }

        textArea.setStyle(style.toString());
    }

    /**
     * Save the document
     */
    public boolean save() {
        if (document.getFilePath() == null) {
            return saveAs();
        } else {
            try {
                document.saveToFile(document.getFilePath());
                return true;
            } catch (Exception e) {
                showErrorAlert("Save Error", "Failed to save file", e.getMessage());
                return false;
            }
        }
    }

    /**
     * Save the document with a new name
     */
    public boolean saveAs() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save As");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Text Files", "*.txt"),
                new FileChooser.ExtensionFilter("Markdown Files", "*.md"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        // Set initial file name
        if (document.getFilePath() != null) {
            fileChooser.setInitialFileName(document.getFileName());
        }

        File file = fileChooser.showSaveDialog(mainView.getMainLayout().getScene().getWindow());
        if (file != null) {
            try {
                document.saveToFile(file.toPath());
                return true;
            } catch (Exception e) {
                showErrorAlert("Save Error", "Failed to save file", e.getMessage());
                return false;
            }
        }

        return false; // User cancelled
    }

    /**
     * Undo last action
     */
    public void undo() {
        if (document.canUndo()) {
            document.undo();
        }
    }

    /**
     * Redo last undone action
     */
    public void redo() {
        if (document.canRedo()) {
            document.redo();
        }
    }

    /**
     * Cut selected text
     */
    public void cut() {
        String selectedText = textArea.getSelectedText();
        if (!selectedText.isEmpty()) {
            copyToClipboard(selectedText);
            textArea.deleteText(textArea.getSelection());
        }
    }

    /**
     * Copy selected text
     */
    public void copy() {
        String selectedText = textArea.getSelectedText();
        if (!selectedText.isEmpty()) {
            copyToClipboard(selectedText);
        }
    }

    /**
     * Paste text from clipboard
     */
    public void paste() {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        if (clipboard.hasString()) {
            textArea.insertText(textArea.getCaretPosition(), clipboard.getString());
        }
    }

    /**
     * Select all text
     */
    public void selectAll() {
        textArea.selectAll();
    }

    /**
     * Insert text at current caret position
     */
    public void insertText(String text) {
        textArea.insertText(textArea.getCaretPosition(), text);
    }

    /**
     * Find next occurrence of search text
     */
    public void findNext() {
        String searchText = mainView.getFindReplaceDialog().getFindText();
        boolean matchCase = mainView.getFindReplaceDialog().isMatchCase();

        if (searchText != null && !searchText.isEmpty()) {
            document.findText(searchText, matchCase);

            if (!document.getSearchResults().isEmpty()) {
                // Find next result after current caret position
                int caretPos = textArea.getCaretPosition();
                for (DocumentModel.SearchResult result : document.getSearchResults()) {
                    if (result.getStartIndex() >= caretPos) {
                        textArea.selectRange(result.getStartIndex(), result.getEndIndex());
                        textArea.requestFocus();
                        return;
                    }
                }

                // If no result found after caret, select first result
                DocumentModel.SearchResult firstResult = document.getSearchResults().get(0);
                textArea.selectRange(firstResult.getStartIndex(), firstResult.getEndIndex());
                textArea.requestFocus();
            } else {
                showInfoAlert("Find", "Text not found", "'" + searchText + "' was not found.");
            }
        }
    }

    /**
     * Replace current selection or find next
     */
    public void replace() {
        String searchText = mainView.getFindReplaceDialog().getFindText();
        String replaceText = mainView.getFindReplaceDialog().getReplaceText();
        boolean matchCase = mainView.getFindReplaceDialog().isMatchCase();

        if (searchText != null && !searchText.isEmpty()) {
            String selectedText = textArea.getSelectedText();
            if (selectedText.equals(searchText)
                    || (!matchCase && selectedText.equalsIgnoreCase(searchText))) {
                // Replace current selection
                textArea.replaceSelection(replaceText);
            }

            // Find next occurrence
            findNext();
        }
    }

    /**
     * Replace all occurrences
     */
    public void replaceAll() {
        String searchText = mainView.getFindReplaceDialog().getFindText();
        String replaceText = mainView.getFindReplaceDialog().getReplaceText();
        boolean matchCase = mainView.getFindReplaceDialog().isMatchCase();

        if (searchText != null && !searchText.isEmpty()) {
            int count = document.replaceText(searchText, replaceText, matchCase, true);
            showInfoAlert("Replace All", "Replacement complete",
                    count + " occurrence(s) replaced.");
        }
    }

    /**
     * Copy text to system clipboard
     */
    private void copyToClipboard(String text) {
        ClipboardContent content = new ClipboardContent();
        content.putString(text);
        Clipboard.getSystemClipboard().setContent(content);
    }

    /**
     * Show error alert
     */
    private void showErrorAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Show information alert
     */
    private void showInfoAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Getters
    public DocumentModel getDocument() {
        return document;
    }

    public Tab getTab() {
        return tab;
    }

    public TextArea getTextArea() {
        return textArea;
    }
}
