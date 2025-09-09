package com.rakib.view;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Find and Replace dialog window
 */
public class FindReplaceDialog {

    private final Stage stage;
    private final TextField findField;
    private final TextField replaceField;
    private final CheckBox matchCaseCheckBox;
    private final Button findNextButton;
    private final Button replaceButton;
    private final Button replaceAllButton;
    private final Button closeButton;

    // Callback interfaces
    private Runnable onFindNext;
    private Runnable onReplace;
    private Runnable onReplaceAll;

    public FindReplaceDialog(Stage owner) {
        stage = new Stage();
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(owner);
        stage.setTitle("Find and Replace");
        stage.setResizable(false);

        // Create UI components
        findField = new TextField();
        findField.setPromptText("Find what...");
        findField.setPrefColumnCount(20);

        replaceField = new TextField();
        replaceField.setPromptText("Replace with...");
        replaceField.setPrefColumnCount(20);

        matchCaseCheckBox = new CheckBox("Match case");

        findNextButton = new Button("Find Next");
        replaceButton = new Button("Replace");
        replaceAllButton = new Button("Replace All");
        closeButton = new Button("Close");

        setupLayout();
        setupEventHandlers();
    }

    private void setupLayout() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        // Add components to grid
        grid.add(new Label("Find:"), 0, 0);
        grid.add(findField, 1, 0);
        grid.add(findNextButton, 2, 0);

        grid.add(new Label("Replace:"), 0, 1);
        grid.add(replaceField, 1, 1);
        grid.add(replaceButton, 2, 1);

        grid.add(matchCaseCheckBox, 1, 2);
        grid.add(replaceAllButton, 2, 2);

        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().add(closeButton);
        grid.add(buttonBox, 1, 3);

        Scene scene = new Scene(grid);
        stage.setScene(scene);
    }

    private void setupEventHandlers() {
        findNextButton.setOnAction(e -> {
            if (onFindNext != null) {
                onFindNext.run();
            }
        });

        replaceButton.setOnAction(e -> {
            if (onReplace != null) {
                onReplace.run();
            }
        });

        replaceAllButton.setOnAction(e -> {
            if (onReplaceAll != null) {
                onReplaceAll.run();
            }
        });

        closeButton.setOnAction(e -> stage.hide());

        // Allow Enter key to trigger Find Next
        findField.setOnAction(e -> findNextButton.fire());
        replaceField.setOnAction(e -> replaceButton.fire());
    }

    public void show() {
        stage.show();
        findField.requestFocus();
    }

    public void hide() {
        stage.hide();
    }

    public String getFindText() {
        return findField.getText();
    }

    public void setFindText(String text) {
        findField.setText(text);
    }

    public String getReplaceText() {
        return replaceField.getText();
    }

    public void setReplaceText(String text) {
        replaceField.setText(text);
    }

    public boolean isMatchCase() {
        return matchCaseCheckBox.isSelected();
    }

    public void setMatchCase(boolean matchCase) {
        matchCaseCheckBox.setSelected(matchCase);
    }

    // Callback setters
    public void setOnFindNext(Runnable callback) {
        this.onFindNext = callback;
    }

    public void setOnReplace(Runnable callback) {
        this.onReplace = callback;
    }

    public void setOnReplaceAll(Runnable callback) {
        this.onReplaceAll = callback;
    }
}
