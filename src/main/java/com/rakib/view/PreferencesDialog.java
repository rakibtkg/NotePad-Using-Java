package com.rakib.view;

import com.rakib.model.SettingsModel;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Preferences dialog for application settings
 */
public class PreferencesDialog {

    private final Stage stage;
    private final SettingsModel settings;

    // General tab controls
    private CheckBox rememberWindowSizeCheck;
    private CheckBox autoSaveCheck;
    private Spinner<Integer> autoSaveIntervalSpinner;
    private Spinner<Integer> maxRecentFilesSpinner;

    // Editor tab controls
    private ComboBox<String> fontFamilyCombo;
    private Spinner<Double> fontSizeSpinner;
    private CheckBox wordWrapCheck;
    private CheckBox showLineNumbersCheck;

    // Theme tab controls
    private RadioButton lightThemeRadio;
    private RadioButton darkThemeRadio;
    private TextField customThemeField;
    private Button browseThemeButton;

    public PreferencesDialog(Stage owner) {
        this.settings = SettingsModel.getInstance();

        stage = new Stage();
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(owner);
        stage.setTitle("Preferences");
        stage.setResizable(false);

        createComponents();
        setupLayout();
        loadCurrentSettings();
        setupEventHandlers();
    }

    private void createComponents() {
        // General tab
        rememberWindowSizeCheck = new CheckBox("Remember window size and position");
        autoSaveCheck = new CheckBox("Enable auto-save");
        autoSaveIntervalSpinner = new Spinner<>(1, 60, 5);
        maxRecentFilesSpinner = new Spinner<>(5, 20, 10);

        // Editor tab
        fontFamilyCombo = new ComboBox<>();
        fontFamilyCombo.getItems().addAll(javafx.scene.text.Font.getFamilies());
        fontSizeSpinner = new Spinner<>(8.0, 72.0, 14.0, 1.0);
        wordWrapCheck = new CheckBox("Enable word wrap");
        showLineNumbersCheck = new CheckBox("Show line numbers");

        // Theme tab
        ToggleGroup themeGroup = new ToggleGroup();
        lightThemeRadio = new RadioButton("Light Theme");
        lightThemeRadio.setToggleGroup(themeGroup);
        darkThemeRadio = new RadioButton("Dark Theme");
        darkThemeRadio.setToggleGroup(themeGroup);

        customThemeField = new TextField();
        customThemeField.setPromptText("Path to custom theme file...");
        browseThemeButton = new Button("Browse...");
    }

    private void setupLayout() {
        TabPane tabPane = new TabPane();

        // General tab
        Tab generalTab = new Tab("General");
        generalTab.setClosable(false);
        VBox generalContent = new VBox(10);
        generalContent.setPadding(new Insets(15));

        generalContent.getChildren().addAll(
                rememberWindowSizeCheck,
                new Separator(),
                autoSaveCheck,
                new HBox(10, new Label("Auto-save interval (minutes):"), autoSaveIntervalSpinner),
                new Separator(),
                new HBox(10, new Label("Maximum recent files:"), maxRecentFilesSpinner)
        );
        generalTab.setContent(generalContent);

        // Editor tab
        Tab editorTab = new Tab("Editor");
        editorTab.setClosable(false);
        VBox editorContent = new VBox(10);
        editorContent.setPadding(new Insets(15));

        editorContent.getChildren().addAll(
                new HBox(10, new Label("Font family:"), fontFamilyCombo),
                new HBox(10, new Label("Font size:"), fontSizeSpinner),
                new Separator(),
                wordWrapCheck,
                showLineNumbersCheck
        );
        editorTab.setContent(editorContent);

        // Theme tab
        Tab themeTab = new Tab("Theme");
        themeTab.setClosable(false);
        VBox themeContent = new VBox(10);
        themeContent.setPadding(new Insets(15));

        HBox customThemeBox = new HBox(10);
        customThemeBox.getChildren().addAll(customThemeField, browseThemeButton);
        HBox.setHgrow(customThemeField, Priority.ALWAYS);

        themeContent.getChildren().addAll(
                lightThemeRadio,
                darkThemeRadio,
                new Separator(),
                new Label("Custom theme:"),
                customThemeBox
        );
        themeTab.setContent(themeContent);

        tabPane.getTabs().addAll(generalTab, editorTab, themeTab);

        // Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(15));
        Button okButton = new Button("OK");
        Button cancelButton = new Button("Cancel");
        Button applyButton = new Button("Apply");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        buttonBox.getChildren().addAll(spacer, okButton, cancelButton, applyButton);

        // Main layout
        VBox mainLayout = new VBox();
        mainLayout.getChildren().addAll(tabPane, buttonBox);

        Scene scene = new Scene(mainLayout, 450, 400);
        stage.setScene(scene);

        // Button actions
        okButton.setOnAction(e -> {
            applySettings();
            stage.hide();
        });

        cancelButton.setOnAction(e -> stage.hide());

        applyButton.setOnAction(e -> applySettings());
    }

    private void loadCurrentSettings() {
        // General settings
        rememberWindowSizeCheck.setSelected(settings.isRememberWindowSize());
        autoSaveCheck.setSelected(settings.isAutoSave());
        autoSaveIntervalSpinner.getValueFactory().setValue(settings.getAutoSaveInterval());
        maxRecentFilesSpinner.getValueFactory().setValue(settings.getMaxRecentFiles());

        // Editor settings
        fontFamilyCombo.setValue(settings.getFontFamily());
        fontSizeSpinner.getValueFactory().setValue(settings.getFontSize());
        wordWrapCheck.setSelected(settings.isWordWrap());
        showLineNumbersCheck.setSelected(settings.isShowLineNumbers());

        // Theme settings
        switch (settings.getTheme()) {
            case "light" ->
                lightThemeRadio.setSelected(true);
            case "dark" ->
                darkThemeRadio.setSelected(true);
        }
        customThemeField.setText(settings.getCustomThemePath());
    }

    private void applySettings() {
        // General settings
        settings.setRememberWindowSize(rememberWindowSizeCheck.isSelected());
        settings.setAutoSave(autoSaveCheck.isSelected());
        settings.setAutoSaveInterval(autoSaveIntervalSpinner.getValue());
        settings.setMaxRecentFiles(maxRecentFilesSpinner.getValue());

        // Editor settings
        settings.setFontFamily(fontFamilyCombo.getValue());
        settings.setFontSize(fontSizeSpinner.getValue());
        settings.setWordWrap(wordWrapCheck.isSelected());
        settings.setShowLineNumbers(showLineNumbersCheck.isSelected());

        // Theme settings
        if (lightThemeRadio.isSelected()) {
            settings.setTheme("light");
        } else if (darkThemeRadio.isSelected()) {
            settings.setTheme("dark");
        }
        settings.setCustomThemePath(customThemeField.getText());

        // Save settings
        settings.saveSettings();
    }

    private void setupEventHandlers() {
        autoSaveCheck.setOnAction(e -> {
            autoSaveIntervalSpinner.setDisable(!autoSaveCheck.isSelected());
        });

        browseThemeButton.setOnAction(e -> {
            // TODO: Implement file chooser for custom theme
        });
    }

    public void show() {
        loadCurrentSettings();
        stage.show();
    }

    public void hide() {
        stage.hide();
    }
}
