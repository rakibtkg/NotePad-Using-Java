package com.rakib;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Timer;
import java.util.TimerTask;
import java.util.prefs.Preferences;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Separator;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToolBar;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * Enhanced Smart Notepad with full features - CSS-free version
 */
public class EnhancedNotepadApp extends Application {
    
    // Core components
    private Stage primaryStage;
    private TabPane tabPane;
    private MenuBar menuBar;
    private StatusBar statusBar;
    private ToolBar toolBar;
    
    // Current tab tracking
    private DocumentTab currentTab;
    
    // Settings and preferences
    private Preferences prefs;
    private Font currentFont = Font.font("Courier New", 14);
    private Color textColor = Color.BLACK;
    private Color backgroundColor = Color.WHITE;
    private final BooleanProperty isDarkMode = new SimpleBooleanProperty(false);
    private final BooleanProperty showLineNumbers = new SimpleBooleanProperty(false);
    private final BooleanProperty wordWrap = new SimpleBooleanProperty(true);
    private double zoomLevel = 1.0;
    
    // Recent files
    private final ObservableList<String> recentFiles = FXCollections.observableArrayList();
    private static final int MAX_RECENT_FILES = 10;
    
    // Auto-save
    private Timer autoSaveTimer;
    private boolean autoSaveEnabled = true;
    private static final int AUTO_SAVE_INTERVAL = 30000; // 30 seconds
    
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        
        // Initialize preferences
        prefs = Preferences.userNodeForPackage(EnhancedNotepadApp.class);
        loadPreferences();
        
        // Create the main UI
        VBox root = createMainLayout();
        
        Scene scene = new Scene(root, 1000, 700);
        applyTheme(scene);
        
        primaryStage.setTitle("Smart Notepad - Enhanced");
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // Create initial tab
        newFile();
        
        // Setup auto-save
        setupAutoSave();
        
        // Handle window closing
        primaryStage.setOnCloseRequest(e -> {
            if (!closeAllTabs()) {
                e.consume();
            } else {
                savePreferences();
                if (autoSaveTimer != null) {
                    autoSaveTimer.cancel();
                }
            }
        });
    }
    
    private VBox createMainLayout() {
        VBox root = new VBox();
        
        // Create components
        menuBar = createMenuBar();
        toolBar = createToolBar();
        tabPane = createTabPane();
        statusBar = new StatusBar();
        
        // Layout
        VBox.setVgrow(tabPane, Priority.ALWAYS);
        
        root.getChildren().addAll(menuBar, toolBar, tabPane, statusBar.getNode());
        
        return root;
    }
    
    private MenuBar createMenuBar() {
        MenuBar menuBarComponent = new MenuBar();
        
        // File Menu
        Menu fileMenu = createFileMenu();
        
        // Edit Menu  
        Menu editMenu = createEditMenu();
        
        // Format Menu
        Menu formatMenu = createFormatMenu();
        
        // View Menu
        Menu viewMenu = createViewMenu();
        
        // Help Menu
        Menu helpMenu = createHelpMenu();
        
        menuBarComponent.getMenus().addAll(fileMenu, editMenu, formatMenu, viewMenu, helpMenu);
        
        return menuBarComponent;
    }
    
    private Menu createFileMenu() {
        Menu fileMenu = new Menu("File");
        
        MenuItem newItem = new MenuItem("New");
        newItem.setAccelerator(new KeyCodeCombination(KeyCode.N, KeyCombination.CONTROL_DOWN));
        newItem.setOnAction(e -> newFile());
        
        MenuItem openItem = new MenuItem("Open");
        openItem.setAccelerator(new KeyCodeCombination(KeyCode.O, KeyCombination.CONTROL_DOWN));
        openItem.setOnAction(e -> openFile());
        
        MenuItem saveItem = new MenuItem("Save");
        saveItem.setAccelerator(new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN));
        saveItem.setOnAction(e -> saveFile());
        
        MenuItem saveAsItem = new MenuItem("Save As");
        saveAsItem.setAccelerator(new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN));
        saveAsItem.setOnAction(e -> saveAsFile());
        
        Menu recentMenu = createRecentFilesMenu();
        
        CheckMenuItem autoSaveItem = new CheckMenuItem("Auto Save");
        autoSaveItem.setSelected(autoSaveEnabled);
        autoSaveItem.setOnAction(e -> {
            autoSaveEnabled = autoSaveItem.isSelected();
            if (autoSaveEnabled) {
                setupAutoSave();
            } else if (autoSaveTimer != null) {
                autoSaveTimer.cancel();
            }
        });
        
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> primaryStage.close());
        
        fileMenu.getItems().addAll(
            newItem, openItem, new SeparatorMenuItem(),
            saveItem, saveAsItem, new SeparatorMenuItem(),
            recentMenu, new SeparatorMenuItem(),
            autoSaveItem, new SeparatorMenuItem(),
            exitItem
        );
        
        return fileMenu;
    }
    
    private Menu createEditMenu() {
        Menu editMenu = new Menu("Edit");
        
        MenuItem undoItem = new MenuItem("Undo");
        undoItem.setAccelerator(new KeyCodeCombination(KeyCode.Z, KeyCombination.CONTROL_DOWN));
        undoItem.setOnAction(e -> getCurrentTextArea().undo());
        
        MenuItem redoItem = new MenuItem("Redo");
        redoItem.setAccelerator(new KeyCodeCombination(KeyCode.Y, KeyCombination.CONTROL_DOWN));
        redoItem.setOnAction(e -> getCurrentTextArea().redo());
        
        MenuItem cutItem = new MenuItem("Cut");
        cutItem.setAccelerator(new KeyCodeCombination(KeyCode.X, KeyCombination.CONTROL_DOWN));
        cutItem.setOnAction(e -> getCurrentTextArea().cut());
        
        MenuItem copyItem = new MenuItem("Copy");
        copyItem.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        copyItem.setOnAction(e -> getCurrentTextArea().copy());
        
        MenuItem pasteItem = new MenuItem("Paste");
        pasteItem.setAccelerator(new KeyCodeCombination(KeyCode.V, KeyCombination.CONTROL_DOWN));
        pasteItem.setOnAction(e -> getCurrentTextArea().paste());
        
        MenuItem selectAllItem = new MenuItem("Select All");
        selectAllItem.setAccelerator(new KeyCodeCombination(KeyCode.A, KeyCombination.CONTROL_DOWN));
        selectAllItem.setOnAction(e -> getCurrentTextArea().selectAll());
        
        MenuItem findItem = new MenuItem("Find");
        findItem.setAccelerator(new KeyCodeCombination(KeyCode.F, KeyCombination.CONTROL_DOWN));
        findItem.setOnAction(e -> showFindDialog());
        
        MenuItem replaceItem = new MenuItem("Replace");
        replaceItem.setAccelerator(new KeyCodeCombination(KeyCode.H, KeyCombination.CONTROL_DOWN));
        replaceItem.setOnAction(e -> showReplaceDialog());
        
        MenuItem insertDateTimeItem = new MenuItem("Insert Date/Time");
        insertDateTimeItem.setAccelerator(new KeyCodeCombination(KeyCode.D, KeyCombination.CONTROL_DOWN));
        insertDateTimeItem.setOnAction(e -> insertDateTime());
        
        editMenu.getItems().addAll(
            undoItem, redoItem, new SeparatorMenuItem(),
            cutItem, copyItem, pasteItem, new SeparatorMenuItem(),
            selectAllItem, new SeparatorMenuItem(),
            findItem, replaceItem, new SeparatorMenuItem(),
            insertDateTimeItem
        );
        
        return editMenu;
    }
    
    private Menu createFormatMenu() {
        Menu formatMenu = new Menu("Format");
        
        MenuItem fontItem = new MenuItem("Font");
        fontItem.setOnAction(e -> showFontDialog());
        
        MenuItem textColorItem = new MenuItem("Text Color");
        textColorItem.setOnAction(e -> showTextColorDialog());
        
        MenuItem backgroundColorItem = new MenuItem("Background Color");
        backgroundColorItem.setOnAction(e -> showBackgroundColorDialog());
        
        CheckMenuItem wordWrapItem = new CheckMenuItem("Word Wrap");
        wordWrapItem.selectedProperty().bindBidirectional(wordWrap);
        wordWrapItem.setOnAction(e -> updateWordWrap());
        
        formatMenu.getItems().addAll(
            fontItem, new SeparatorMenuItem(),
            textColorItem, backgroundColorItem, new SeparatorMenuItem(),
            wordWrapItem
        );
        
        return formatMenu;
    }
    
    private Menu createViewMenu() {
        Menu viewMenu = new Menu("View");
        
        MenuItem zoomInItem = new MenuItem("Zoom In");
        zoomInItem.setAccelerator(new KeyCodeCombination(KeyCode.PLUS, KeyCombination.CONTROL_DOWN));
        zoomInItem.setOnAction(e -> zoomIn());
        
        MenuItem zoomOutItem = new MenuItem("Zoom Out");
        zoomOutItem.setAccelerator(new KeyCodeCombination(KeyCode.MINUS, KeyCombination.CONTROL_DOWN));
        zoomOutItem.setOnAction(e -> zoomOut());
        
        MenuItem resetZoomItem = new MenuItem("Reset Zoom");
        resetZoomItem.setAccelerator(new KeyCodeCombination(KeyCode.DIGIT0, KeyCombination.CONTROL_DOWN));
        resetZoomItem.setOnAction(e -> resetZoom());
        
        CheckMenuItem lineNumbersItem = new CheckMenuItem("Show Line Numbers");
        lineNumbersItem.selectedProperty().bindBidirectional(showLineNumbers);
        lineNumbersItem.setOnAction(e -> updateLineNumbers());
        
        CheckMenuItem darkModeItem = new CheckMenuItem("Dark Mode");
        darkModeItem.selectedProperty().bindBidirectional(isDarkMode);
        darkModeItem.setOnAction(e -> toggleTheme());
        
        viewMenu.getItems().addAll(
            zoomInItem, zoomOutItem, resetZoomItem, new SeparatorMenuItem(),
            lineNumbersItem, new SeparatorMenuItem(),
            darkModeItem
        );
        
        return viewMenu;
    }
    
    private Menu createHelpMenu() {
        Menu helpMenu = new Menu("Help");
        
        MenuItem aboutItem = new MenuItem("About");
        aboutItem.setOnAction(e -> showAboutDialog());
        
        helpMenu.getItems().add(aboutItem);
        
        return helpMenu;
    }
    
    private ToolBar createToolBar() {
        ToolBar toolBarComponent = new ToolBar();
        
        Button newBtn = new Button("New");
        newBtn.setOnAction(e -> newFile());
        
        Button openBtn = new Button("Open");
        openBtn.setOnAction(e -> openFile());
        
        Button saveBtn = new Button("Save");
        saveBtn.setOnAction(e -> saveFile());
        
        Separator sep1 = new Separator(Orientation.VERTICAL);
        
        Button undoBtn = new Button("Undo");
        undoBtn.setOnAction(e -> getCurrentTextArea().undo());
        
        Button redoBtn = new Button("Redo");
        redoBtn.setOnAction(e -> getCurrentTextArea().redo());
        
        Separator sep2 = new Separator(Orientation.VERTICAL);
        
        Button findBtn = new Button("Find");
        findBtn.setOnAction(e -> showFindDialog());
        
        Button replaceBtn = new Button("Replace");
        replaceBtn.setOnAction(e -> showReplaceDialog());
        
        Separator sep3 = new Separator(Orientation.VERTICAL);
        
        Label zoomLabel = new Label("Zoom:");
        Label zoomValueLabel = new Label("100%");
        zoomValueLabel.textProperty().bind(Bindings.format("%.0f%%", zoomLevel * 100));
        
        Button zoomInBtn = new Button("+");
        zoomInBtn.setOnAction(e -> zoomIn());
        
        Button zoomOutBtn = new Button("-");
        zoomOutBtn.setOnAction(e -> zoomOut());
        
        toolBarComponent.getItems().addAll(
            newBtn, openBtn, saveBtn, sep1,
            undoBtn, redoBtn, sep2,
            findBtn, replaceBtn, sep3,
            zoomLabel, zoomValueLabel, zoomInBtn, zoomOutBtn
        );
        
        return toolBarComponent;
    }
    
    private TabPane createTabPane() {
        TabPane tabPaneComponent = new TabPane();
        tabPaneComponent.setTabClosingPolicy(TabPane.TabClosingPolicy.ALL_TABS);
        
        // Handle tab selection changes
        tabPaneComponent.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab instanceof DocumentTab docTab) {
                currentTab = docTab;
                updateStatusBar();
            }
        });
        
        return tabPaneComponent;
    }
    
    private Menu createRecentFilesMenu() {
        Menu recentMenu = new Menu("Recent Files");
        updateRecentFilesMenu(recentMenu);
        return recentMenu;
    }
    
    private void updateRecentFilesMenu(Menu recentMenu) {
        recentMenu.getItems().clear();
        
        if (recentFiles.isEmpty()) {
            MenuItem noRecentItem = new MenuItem("No recent files");
            noRecentItem.setDisable(true);
            recentMenu.getItems().add(noRecentItem);
        } else {
            for (String filePath : recentFiles) {
                MenuItem item = new MenuItem(Paths.get(filePath).getFileName().toString());
                item.setUserData(filePath);
                item.setOnAction(e -> openRecentFile((String) item.getUserData()));
                recentMenu.getItems().add(item);
            }
            
            recentMenu.getItems().add(new SeparatorMenuItem());
            MenuItem clearItem = new MenuItem("Clear Recent Files");
            clearItem.setOnAction(e -> {
                recentFiles.clear();
                updateRecentFilesMenu(recentMenu);
            });
            recentMenu.getItems().add(clearItem);
        }
    }
    
    // File Operations
    private void newFile() {
        DocumentTab tab = new DocumentTab();
        tabPane.getTabs().add(tab);
        tabPane.getSelectionModel().select(tab);
        currentTab = tab;
        updateStatusBar();
    }
    
    private void openFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open File");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Text Files", "*.txt"),
            new FileChooser.ExtensionFilter("Markdown Files", "*.md"),
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        File file = fileChooser.showOpenDialog(primaryStage);
        if (file != null) {
            openFile(file);
        }
    }
    
    private void openFile(File file) {
        try {
            String content = Files.readString(file.toPath());
            DocumentTab tab = new DocumentTab(file, content);
            tabPane.getTabs().add(tab);
            tabPane.getSelectionModel().select(tab);
            currentTab = tab;
            
            addToRecentFiles(file.getAbsolutePath());
            updateStatusBar();
        } catch (IOException e) {
            showAlert("Error", "Could not open file: " + e.getMessage());
        }
    }
    
    private void openRecentFile(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            openFile(file);
        } else {
            recentFiles.remove(filePath);
            showAlert("Error", "File not found: " + filePath);
        }
    }
    
    private void saveFile() {
        if (currentTab != null) {
            currentTab.save();
            updateStatusBar();
        }
    }
    
    private void saveAsFile() {
        if (currentTab != null) {
            currentTab.saveAs();
            updateStatusBar();
        }
    }
    
    private boolean closeAllTabs() {
        List<Tab> tabs = new ArrayList<>(tabPane.getTabs());
        for (Tab tab : tabs) {
            if (tab instanceof DocumentTab docTab) {
                if (!docTab.close()) {
                    return false;
                }
            }
        }
        return true;
    }
    
    // Edit Operations
    private TextArea getCurrentTextArea() {
        return currentTab != null ? currentTab.getTextArea() : null;
    }
    
    private void showFindDialog() {
        FindDialog dialog = new FindDialog(getCurrentTextArea());
        dialog.showAndWait();
    }
    
    private void showReplaceDialog() {
        ReplaceDialog dialog = new ReplaceDialog(getCurrentTextArea());
        dialog.showAndWait();
    }
    
    private void insertDateTime() {
        if (getCurrentTextArea() != null) {
            String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            getCurrentTextArea().insertText(getCurrentTextArea().getCaretPosition(), dateTime);
        }
    }
    
    // Format Operations
    private void showFontDialog() {
        FontDialog dialog = new FontDialog(currentFont);
        Optional<Font> result = dialog.showAndWait();
        if (result.isPresent()) {
            currentFont = result.get();
            applyFontToAllTabs();
        }
    }
    
    private void showTextColorDialog() {
        ColorPicker colorPicker = new ColorPicker(textColor);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Choose Text Color");
        alert.setHeaderText("Select text color:");
        alert.getDialogPane().setContent(colorPicker);
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            textColor = colorPicker.getValue();
            applyColorsToAllTabs();
        }
    }
    
    private void showBackgroundColorDialog() {
        ColorPicker colorPicker = new ColorPicker(backgroundColor);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Choose Background Color");
        alert.setHeaderText("Select background color:");
        alert.getDialogPane().setContent(colorPicker);
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            backgroundColor = colorPicker.getValue();
            applyColorsToAllTabs();
        }
    }
    
    private void updateWordWrap() {
        for (Tab tab : tabPane.getTabs()) {
            if (tab instanceof DocumentTab docTab) {
                docTab.getTextArea().setWrapText(wordWrap.get());
            }
        }
    }
    
    // View Operations
    private void zoomIn() {
        if (zoomLevel < 3.0) {
            zoomLevel += 0.1;
            applyZoomToAllTabs();
        }
    }
    
    private void zoomOut() {
        if (zoomLevel > 0.5) {
            zoomLevel -= 0.1;
            applyZoomToAllTabs();
        }
    }
    
    private void resetZoom() {
        zoomLevel = 1.0;
        applyZoomToAllTabs();
    }
    
    private void updateLineNumbers() {
        for (Tab tab : tabPane.getTabs()) {
            if (tab instanceof DocumentTab docTab) {
                docTab.setShowLineNumbers(showLineNumbers.get());
            }
        }
    }
    
    private void toggleTheme() {
        applyTheme(primaryStage.getScene());
    }
    
    // Helper Methods
    private void applyFontToAllTabs() {
        for (Tab tab : tabPane.getTabs()) {
            if (tab instanceof DocumentTab docTab) {
                Font scaledFont = Font.font(
                    currentFont.getFamily(),
                    currentFont.getSize() * zoomLevel
                );
                docTab.updateFont(scaledFont);
            }
        }
        updateStatusBar();
    }
    
    private void applyColorsToAllTabs() {
        for (Tab tab : tabPane.getTabs()) {
            if (tab instanceof DocumentTab docTab) {
                TextArea textArea = docTab.getTextArea();
                textArea.setStyle(String.format(
                    "-fx-text-fill: %s; -fx-control-inner-background: %s;",
                    toHexString(textColor),
                    toHexString(backgroundColor)
                ));
            }
        }
    }
    
    private void applyZoomToAllTabs() {
        for (Tab tab : tabPane.getTabs()) {
            if (tab instanceof DocumentTab docTab) {
                Font scaledFont = Font.font(
                    currentFont.getFamily(),
                    currentFont.getSize() * zoomLevel
                );
                docTab.updateFont(scaledFont);
            }
        }
        if (statusBar != null) {
            statusBar.setZoom(zoomLevel);
        }
    }
    
    private void applyTheme(Scene scene) {
        if (isDarkMode.get()) {
            scene.getRoot().setStyle(
                "-fx-base: #2b2b2b; " +
                "-fx-background: #2b2b2b; " +
                "-fx-control-inner-background: #3c3c3c;"
            );
        } else {
            scene.getRoot().setStyle(
                "-fx-base: #f0f0f0; " +
                "-fx-background: #f0f0f0; " +
                "-fx-control-inner-background: white;"
            );
        }
    }
    
    private String toHexString(Color color) {
        return String.format("#%02X%02X%02X",
            (int)(color.getRed() * 255),
            (int)(color.getGreen() * 255),
            (int)(color.getBlue() * 255)
        );
    }
    
    private void addToRecentFiles(String filePath) {
        recentFiles.remove(filePath);
        recentFiles.add(0, filePath);
        
        if (recentFiles.size() > MAX_RECENT_FILES) {
            recentFiles.remove(recentFiles.size() - 1);
        }
        
        // Update recent files menu
        Menu recentMenu = null;
        for (Menu menu : menuBar.getMenus()) {
            if (menu.getText().equals("File")) {
                for (MenuItem item : menu.getItems()) {
                    if (item instanceof Menu && ((Menu) item).getText().equals("Recent Files")) {
                        recentMenu = (Menu) item;
                        break;
                    }
                }
                break;
            }
        }
        if (recentMenu != null) {
            updateRecentFilesMenu(recentMenu);
        }
    }
    
    private void setupAutoSave() {
        if (autoSaveTimer != null) {
            autoSaveTimer.cancel();
        }
        
        if (autoSaveEnabled) {
            autoSaveTimer = new Timer(true);
            autoSaveTimer.scheduleAtFixedRate(new TimerTask() {
                @Override
                public void run() {
                    Platform.runLater(() -> {
                        for (Tab tab : tabPane.getTabs()) {
                            if (tab instanceof DocumentTab docTab) {
                                if (docTab.isModified() && docTab.getFile() != null) {
                                    docTab.save();
                                }
                            }
                        }
                    });
                }
            }, AUTO_SAVE_INTERVAL, AUTO_SAVE_INTERVAL);
        }
    }
    
    private void updateStatusBar() {
        if (currentTab != null && statusBar != null) {
            statusBar.update(currentTab);
        }
    }
    
    private void showAboutDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About Smart Notepad");
        alert.setHeaderText("Smart Notepad - Enhanced Edition");
        alert.setContentText("""
            Version 2.0
            A feature-rich text editor built with JavaFX

            Features:
            • Multi-tab editing
            • Find & Replace
            • Font & Color customization
            • Auto-save
            • Line numbers
            • Zoom control
            • Dark mode
            • Recent files
            • And much more!""");
        alert.showAndWait();
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    // Preferences
    private void loadPreferences() {
        // Load recent files
        for (int i = 0; i < MAX_RECENT_FILES; i++) {
            String recentFile = prefs.get("recent." + i, null);
            if (recentFile != null) {
                recentFiles.add(recentFile);
            }
        }
        
        // Load other preferences
        String fontFamily = prefs.get("font.family", "Courier New");
        double fontSize = prefs.getDouble("font.size", 14.0);
        currentFont = Font.font(fontFamily, fontSize);
        
        isDarkMode.set(prefs.getBoolean("theme.dark", false));
        showLineNumbers.set(prefs.getBoolean("view.lineNumbers", false));
        wordWrap.set(prefs.getBoolean("format.wordWrap", true));
        autoSaveEnabled = prefs.getBoolean("file.autoSave", true);
        
        double red = prefs.getDouble("color.text.red", 0.0);
        double green = prefs.getDouble("color.text.green", 0.0);
        double blue = prefs.getDouble("color.text.blue", 0.0);
        textColor = Color.color(red, green, blue);
        
        red = prefs.getDouble("color.background.red", 1.0);
        green = prefs.getDouble("color.background.green", 1.0);
        blue = prefs.getDouble("color.background.blue", 1.0);
        backgroundColor = Color.color(red, green, blue);
    }
    
    private void savePreferences() {
        // Save recent files
        for (int i = 0; i < recentFiles.size() && i < MAX_RECENT_FILES; i++) {
            prefs.put("recent." + i, recentFiles.get(i));
        }
        
        // Save other preferences
        prefs.put("font.family", currentFont.getFamily());
        prefs.putDouble("font.size", currentFont.getSize());
        prefs.putBoolean("theme.dark", isDarkMode.get());
        prefs.putBoolean("view.lineNumbers", showLineNumbers.get());
        prefs.putBoolean("format.wordWrap", wordWrap.get());
        prefs.putBoolean("file.autoSave", autoSaveEnabled);
        
        prefs.putDouble("color.text.red", textColor.getRed());
        prefs.putDouble("color.text.green", textColor.getGreen());
        prefs.putDouble("color.text.blue", textColor.getBlue());
        
        prefs.putDouble("color.background.red", backgroundColor.getRed());
        prefs.putDouble("color.background.green", backgroundColor.getGreen());
        prefs.putDouble("color.background.blue", backgroundColor.getBlue());
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
