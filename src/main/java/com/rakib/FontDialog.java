package com.rakib;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

/**
 * Font selection dialog
 */
public class FontDialog extends Dialog<Font> {
    private ListView<String> fontFamilyList;
    private ListView<String> fontStyleList;
    private ListView<Integer> fontSizeList;
    private Label previewLabel;
    private Font currentFont;
    
    public FontDialog(Font initialFont) {
        this.currentFont = initialFont;
        
        setTitle("Font");
        setHeaderText("Choose font settings");
        
        // Create the dialog pane
        DialogPane dialogPane = getDialogPane();
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        // Create content
        GridPane content = createContent();
        dialogPane.setContent(content);
        
        // Set result converter
        setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                return getSelectedFont();
            }
            return null;
        });
        
        // Initialize selections
        Platform.runLater(this::initializeSelections);
    }
    
    private GridPane createContent() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));
        
        // Font family
        grid.add(new Label("Font Family:"), 0, 0);
        fontFamilyList = new ListView<>();
        fontFamilyList.setItems(FXCollections.observableList(Font.getFamilies()));
        fontFamilyList.setPrefHeight(150);
        fontFamilyList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> updatePreview());
        grid.add(fontFamilyList, 0, 1);
        
        // Font style
        grid.add(new Label("Font Style:"), 1, 0);
        fontStyleList = new ListView<>();
        fontStyleList.setItems(FXCollections.observableArrayList("Regular", "Bold", "Italic", "Bold Italic"));
        fontStyleList.setPrefHeight(150);
        fontStyleList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> updatePreview());
        grid.add(fontStyleList, 1, 1);
        
        // Font size
        grid.add(new Label("Font Size:"), 2, 0);
        fontSizeList = new ListView<>();
        fontSizeList.setItems(FXCollections.observableArrayList(
            8, 9, 10, 11, 12, 14, 16, 18, 20, 22, 24, 26, 28, 36, 48, 72
        ));
        fontSizeList.setPrefHeight(150);
        fontSizeList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> updatePreview());
        grid.add(fontSizeList, 2, 1);
        
        // Preview
        grid.add(new Label("Preview:"), 0, 2, 3, 1);
        previewLabel = new Label("AaBbCc 123");
        previewLabel.setPrefHeight(60);
        previewLabel.setStyle("-fx-border-color: lightgray; -fx-padding: 10;");
        grid.add(previewLabel, 0, 3, 3, 1);
        
        return grid;
    }
    
    private void initializeSelections() {
        // Select current font family
        String currentFamily = currentFont.getFamily();
        fontFamilyList.getSelectionModel().select(currentFamily);
        fontFamilyList.scrollTo(currentFamily);
        
        // Select current font style
        String style = getFontStyleString(currentFont);
        fontStyleList.getSelectionModel().select(style);
        
        // Select current font size
        int size = (int) currentFont.getSize();
        fontSizeList.getSelectionModel().select((Integer) size);
        fontSizeList.scrollTo((Integer) size);
        
        updatePreview();
    }
    
    private String getFontStyleString(Font font) {
        String name = font.getName().toLowerCase();
        
        if (name.contains("bold") && name.contains("italic")) {
            return "Bold Italic";
        } else if (name.contains("bold")) {
            return "Bold";
        } else if (name.contains("italic")) {
            return "Italic";
        } else {
            return "Regular";
        }
    }
    
    private void updatePreview() {
        Font selectedFont = getSelectedFont();
        if (selectedFont != null) {
            previewLabel.setFont(selectedFont);
        }
    }
    
    private Font getSelectedFont() {
        String family = fontFamilyList.getSelectionModel().getSelectedItem();
        String style = fontStyleList.getSelectionModel().getSelectedItem();
        Integer size = fontSizeList.getSelectionModel().getSelectedItem();
        
        if (family == null || style == null || size == null) {
            return currentFont;
        }
        
        FontWeight weight = style.contains("Bold") ? FontWeight.BOLD : FontWeight.NORMAL;
        FontPosture posture = style.contains("Italic") ? FontPosture.ITALIC : FontPosture.REGULAR;
        
        return Font.font(family, weight, posture, size);
    }
}
