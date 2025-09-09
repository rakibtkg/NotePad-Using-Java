package com.rakib.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * About dialog showing application information
 */
public class AboutDialog {

    private final Stage stage;

    public AboutDialog(Stage owner) {
        stage = new Stage();
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(owner);
        stage.setTitle("About Smart Notepad");
        stage.setResizable(false);

        setupLayout();
    }

    private void setupLayout() {
        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new Insets(20));
        mainLayout.setAlignment(Pos.CENTER);

        // App icon (if available)
        try {
            Image icon = new Image(getClass().getResourceAsStream("/icons/notepad-icon.png"));
            ImageView iconView = new ImageView(icon);
            iconView.setFitWidth(64);
            iconView.setFitHeight(64);
            mainLayout.getChildren().add(iconView);
        } catch (Exception e) {
            // Icon not found, continue without it
        }

        // Application name
        Label appNameLabel = new Label("Smart Notepad");
        appNameLabel.setFont(Font.font("System", FontWeight.BOLD, 18));

        // Version
        Label versionLabel = new Label("Version 1.0.0");
        versionLabel.setStyle("-fx-text-fill: gray;");

        // Description
        Label descriptionLabel = new Label("A feature-rich text editor built with JavaFX");
        descriptionLabel.setStyle("-fx-text-fill: gray;");

        // Author
        Label authorLabel = new Label("Developed by Rakib");

        // Features list
        VBox featuresBox = new VBox(5);
        featuresBox.setAlignment(Pos.CENTER_LEFT);
        featuresBox.getChildren().addAll(
                new Label("• Multi-tab document editing"),
                new Label("• Advanced find and replace"),
                new Label("• Customizable themes"),
                new Label("• Undo/Redo functionality"),
                new Label("• Auto-save capability"),
                new Label("• Rich text formatting"),
                new Label("• Zoom and view options")
        );

        // GitHub link (placeholder)
        Hyperlink githubLink = new Hyperlink("View on GitHub");
        githubLink.setOnAction(e -> {
            // TODO: Open browser to GitHub repository
        });

        // Close button
        Button closeButton = new Button("Close");
        closeButton.setOnAction(e -> stage.hide());
        closeButton.setPrefWidth(80);

        mainLayout.getChildren().addAll(
                appNameLabel,
                versionLabel,
                descriptionLabel,
                authorLabel,
                featuresBox,
                githubLink,
                closeButton
        );

        Scene scene = new Scene(mainLayout, 300, 450);
        stage.setScene(scene);
    }

    public void show() {
        stage.show();
    }

    public void hide() {
        stage.hide();
    }
}
