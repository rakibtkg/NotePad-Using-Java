package com.rakib.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Status bar component showing document statistics and cursor position
 */
public class StatusBar extends HBox {

    private final Label lineColumnLabel;
    private final Label wordCountLabel;
    private final Label charCountLabel;
    private final Label modifiedLabel;
    private final Label zoomLabel;

    public StatusBar() {
        super();

        // Initialize labels
        lineColumnLabel = new Label("Line: 1, Column: 1");
        wordCountLabel = new Label("Words: 0");
        charCountLabel = new Label("Characters: 0");
        modifiedLabel = new Label("Saved");
        zoomLabel = new Label("100%");

        // Create spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Setup layout
        setSpacing(10);
        setPadding(new Insets(2, 10, 2, 10));
        setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(
                lineColumnLabel,
                createSeparator(),
                wordCountLabel,
                createSeparator(),
                charCountLabel,
                createSeparator(),
                modifiedLabel,
                spacer,
                zoomLabel
        );

        // Apply styling
        setStyle("-fx-background-color: -fx-background; -fx-border-color: -fx-border-color; -fx-border-width: 1 0 0 0;");
    }

    private Label createSeparator() {
        Label separator = new Label("|");
        separator.setStyle("-fx-text-fill: -fx-text-background-color;");
        return separator;
    }

    public void updateLineColumn(int line, int column) {
        lineColumnLabel.setText(String.format("Line: %d, Column: %d", line, column));
    }

    public void updateWordCount(int words) {
        wordCountLabel.setText(String.format("Words: %d", words));
    }

    public void updateCharacterCount(int characters) {
        charCountLabel.setText(String.format("Characters: %d", characters));
    }

    public void updateModifiedStatus(boolean modified) {
        modifiedLabel.setText(modified ? "Modified" : "Saved");
        modifiedLabel.setStyle(modified ? "-fx-text-fill: orange;" : "-fx-text-fill: green;");
    }

    public void updateZoomLevel(double zoomLevel) {
        zoomLabel.setText(String.format("%.0f%%", zoomLevel * 100));
    }
}
