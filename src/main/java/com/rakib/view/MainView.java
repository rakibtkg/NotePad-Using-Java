package com.rakib.view;

import com.rakib.model.SettingsModel;

import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.Separator;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TabPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.ToolBar;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/**
 * Main view class that creates and manages the UI components
 */
public class MainView {

    private final Stage primaryStage;
    private final SettingsModel settings;

    // Main layout components
    private BorderPane mainLayout;
    private MenuBar menuBar;
    private ToolBar toolBar;
    private TabPane tabPane;
    private StatusBar statusBar;
    private VBox sidePanel;
    private SplitPane mainSplitPane;

    // Dialogs
    private FindReplaceDialog findReplaceDialog;
    private PreferencesDialog preferencesDialog;
    private AboutDialog aboutDialog;

    public MainView(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.settings = SettingsModel.getInstance();

        initializeComponents();
        setupLayout();
        // applyTheme(); // Disabled temporarily
    }

    /**
     * Initialize all UI components
     */
    private void initializeComponents() {
        // Main layout
        mainLayout = new BorderPane();

        // Menu bar
        menuBar = createMenuBar();

        // Tool bar
        toolBar = createToolBar();

        // Tab pane for multi-tab support
        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.ALL_TABS);

        // Status bar
        statusBar = new StatusBar();

        // Side panel (for future features like file explorer)
        sidePanel = new VBox();
        sidePanel.setPrefWidth(200);
        sidePanel.setVisible(false); // Hidden by default

        // Main split pane
        mainSplitPane = new SplitPane();
        mainSplitPane.setOrientation(Orientation.HORIZONTAL);
        mainSplitPane.getItems().addAll(sidePanel, tabPane);
        mainSplitPane.setDividerPositions(0.2);

        // Initialize dialogs
        findReplaceDialog = new FindReplaceDialog(primaryStage);
        preferencesDialog = new PreferencesDialog(primaryStage);
        aboutDialog = new AboutDialog(primaryStage);
    }

    /**
     * Setup the main layout
     */
    private void setupLayout() {
        mainLayout.setTop(createTopSection());
        mainLayout.setCenter(mainSplitPane);
        mainLayout.setBottom(statusBar);

        // Create scene
        Scene scene = new Scene(mainLayout, 1000, 700);
        primaryStage.setScene(scene);

        // Add keyboard shortcuts
        setupKeyboardShortcuts(scene);
    }

    /**
     * Create the top section with menu and toolbar
     */
    private VBox createTopSection() {
        VBox topSection = new VBox();
        topSection.getChildren().addAll(menuBar, toolBar);
        return topSection;
    }

    /**
     * Create the menu bar
     */
    private MenuBar createMenuBar() {
        MenuBar newMenuBar = new MenuBar();

        // File Menu
        Menu fileMenu = new Menu("File");
        fileMenu.getItems().addAll(
                createMenuItem("New", "Ctrl+N"),
                createMenuItem("Open", "Ctrl+O"),
                createMenuItem("Save", "Ctrl+S"),
                createMenuItem("Save As", "Ctrl+Shift+S"),
                new SeparatorMenuItem(),
                createRecentFilesMenu(),
                new SeparatorMenuItem(),
                createMenuItem("Exit", "Alt+F4")
        );

        // Edit Menu
        Menu editMenu = new Menu("Edit");
        editMenu.getItems().addAll(
                createMenuItem("Undo", "Ctrl+Z"),
                createMenuItem("Redo", "Ctrl+Y"),
                new SeparatorMenuItem(),
                createMenuItem("Cut", "Ctrl+X"),
                createMenuItem("Copy", "Ctrl+C"),
                createMenuItem("Paste", "Ctrl+V"),
                new SeparatorMenuItem(),
                createMenuItem("Select All", "Ctrl+A"),
                createMenuItem("Find", "Ctrl+F"),
                createMenuItem("Replace", "Ctrl+H"),
                new SeparatorMenuItem(),
                createMenuItem("Insert Date/Time", "F5")
        );

        // Format Menu
        Menu formatMenu = new Menu("Format");
        formatMenu.getItems().addAll(
                createMenuItem("Font", ""),
                createMenuItem("Text Color", ""),
                createMenuItem("Background Color", ""),
                new SeparatorMenuItem(),
                createCheckMenuItem("Bold", "Ctrl+B"),
                createCheckMenuItem("Italic", "Ctrl+I"),
                createCheckMenuItem("Underline", "Ctrl+U"),
                new SeparatorMenuItem(),
                createCheckMenuItem("Word Wrap", "")
        );

        // View Menu
        Menu viewMenu = new Menu("View");
        viewMenu.getItems().addAll(
                createMenuItem("Zoom In", "Ctrl+Plus"),
                createMenuItem("Zoom Out", "Ctrl+Minus"),
                createMenuItem("Reset Zoom", "Ctrl+0"),
                new SeparatorMenuItem(),
                createCheckMenuItem("Show Line Numbers", ""),
                createCheckMenuItem("Show Status Bar", ""),
                createCheckMenuItem("Show Side Panel", ""),
                new SeparatorMenuItem(),
                createThemeMenu()
        );

        // Tools Menu
        Menu toolsMenu = new Menu("Tools");
        toolsMenu.getItems().addAll(
                createMenuItem("Preferences", "Ctrl+Comma"),
                createMenuItem("Word Count", ""),
                createMenuItem("Character Count", "")
        );

        // Help Menu
        Menu helpMenu = new Menu("Help");
        helpMenu.getItems().addAll(
                createMenuItem("About", "F1"),
                createMenuItem("Keyboard Shortcuts", "")
        );

        newMenuBar.getMenus().addAll(fileMenu, editMenu, formatMenu, viewMenu, toolsMenu, helpMenu);
        return newMenuBar;
    }

    /**
     * Create a menu item with accelerator text
     */
    private MenuItem createMenuItem(String text, String accelerator) {
        MenuItem item = new MenuItem(text);
        if (!accelerator.isEmpty()) {
            item.setAccelerator(KeyCodeCombination.valueOf(accelerator));
        }
        return item;
    }

    /**
     * Create a check menu item
     */
    private CheckMenuItem createCheckMenuItem(String text, String accelerator) {
        CheckMenuItem item = new CheckMenuItem(text);
        if (!accelerator.isEmpty()) {
            item.setAccelerator(KeyCodeCombination.valueOf(accelerator));
        }
        return item;
    }

    /**
     * Create recent files submenu
     */
    private Menu createRecentFilesMenu() {
        Menu recentMenu = new Menu("Recent Files");
        // This will be populated dynamically
        return recentMenu;
    }

    /**
     * Create theme submenu
     */
    private Menu createThemeMenu() {
        Menu themeMenu = new Menu("Theme");

        ToggleGroup themeGroup = new ToggleGroup();

        RadioMenuItem lightTheme = new RadioMenuItem("Light");
        lightTheme.setToggleGroup(themeGroup);
        lightTheme.setSelected(settings.getTheme().equals("light"));

        RadioMenuItem darkTheme = new RadioMenuItem("Dark");
        darkTheme.setToggleGroup(themeGroup);
        darkTheme.setSelected(settings.getTheme().equals("dark"));

        themeMenu.getItems().addAll(lightTheme, darkTheme);
        return themeMenu;
    }

    /**
     * Create the toolbar
     */
    private ToolBar createToolBar() {
        ToolBar newToolBar = new ToolBar();

        // File operations
        Button newBtn = new Button("New");
        Button openBtn = new Button("Open");
        Button saveBtn = new Button("Save");

        Separator sep1 = new Separator();

        // Edit operations
        Button undoBtn = new Button("Undo");
        Button redoBtn = new Button("Redo");

        Separator sep2 = new Separator();

        Button cutBtn = new Button("Cut");
        Button copyBtn = new Button("Copy");
        Button pasteBtn = new Button("Paste");

        Separator sep3 = new Separator();

        // Formatting
        ComboBox<String> fontFamilyCombo = new ComboBox<>();
        fontFamilyCombo.getItems().addAll(Font.getFamilies());
        fontFamilyCombo.setValue(settings.getFontFamily());
        fontFamilyCombo.setPrefWidth(150);

        ComboBox<Double> fontSizeCombo = new ComboBox<>();
        fontSizeCombo.getItems().addAll(8.0, 9.0, 10.0, 11.0, 12.0, 14.0, 16.0, 18.0, 20.0, 24.0, 28.0, 32.0, 36.0);
        fontSizeCombo.setValue(settings.getFontSize());
        fontSizeCombo.setPrefWidth(60);

        ToggleButton boldBtn = new ToggleButton("B");
        boldBtn.setSelected(settings.isBoldText());
        boldBtn.setStyle("-fx-font-weight: bold;");

        ToggleButton italicBtn = new ToggleButton("I");
        italicBtn.setSelected(settings.isItalicText());
        italicBtn.setStyle("-fx-font-style: italic;");

        ToggleButton underlineBtn = new ToggleButton("U");
        underlineBtn.setSelected(settings.isUnderlineText());
        underlineBtn.setStyle("-fx-underline: true;");

        Separator sep4 = new Separator();

        // View controls
        Button zoomInBtn = new Button("Zoom In");
        Button zoomOutBtn = new Button("Zoom Out");
        Label zoomLabel = new Label("100%");

        newToolBar.getItems().addAll(
                newBtn, openBtn, saveBtn, sep1,
                undoBtn, redoBtn, sep2,
                cutBtn, copyBtn, pasteBtn, sep3,
                fontFamilyCombo, fontSizeCombo, boldBtn, italicBtn, underlineBtn, sep4,
                zoomInBtn, zoomOutBtn, zoomLabel
        );

        return newToolBar;
    }

    /**
     * Setup keyboard shortcuts
     */
    private void setupKeyboardShortcuts(Scene scene) {
        scene.setOnKeyPressed(event -> {
            if (event.isControlDown()) {
                switch (event.getCode()) {
                    case N -> {
                    } // New file
                    case O -> {
                    } // Open file
                    case S -> {
                    } // Save file
                    case Z -> {
                    } // Undo
                    case Y -> {
                    } // Redo
                    case F -> {
                    } // Find
                    case H -> {
                    } // Replace
                    case PLUS, EQUALS -> {
                    } // Zoom in
                    case MINUS -> {
                    } // Zoom out
                    case DIGIT0 -> {
                    } // Reset zoom
                }
            }
        });
    }

    /**
     * Apply the current theme
     */
    private void applyTheme() {
        // Theme application temporarily disabled to avoid CSS issues
        // TODO: Re-enable after fixing CSS circular references
        /*
        Scene scene = primaryStage.getScene();
        if (scene != null) {
            scene.getStylesheets().clear();
            
            String themePath = switch (settings.getTheme()) {
                case "dark" -> "/css/dark-theme.css";
                case "custom" -> settings.getCustomThemePath();
                default -> "/css/light-theme.css";
            };
            
            try {
                if (settings.getTheme().equals("custom")) {
                    scene.getStylesheets().add("file:" + themePath);
                } else {
                    scene.getStylesheets().add(getClass().getResource(themePath).toExternalForm());
                }
            } catch (Exception e) {
                // Fallback to default theme
                System.err.println("Failed to load theme: " + e.getMessage());
            }
        }
         */
    }

    // Getters for components
    public BorderPane getMainLayout() {
        return mainLayout;
    }

    public MenuBar getMenuBar() {
        return menuBar;
    }

    public ToolBar getToolBar() {
        return toolBar;
    }

    public TabPane getTabPane() {
        return tabPane;
    }

    public StatusBar getStatusBar() {
        return statusBar;
    }

    public VBox getSidePanel() {
        return sidePanel;
    }

    public SplitPane getMainSplitPane() {
        return mainSplitPane;
    }

    public FindReplaceDialog getFindReplaceDialog() {
        return findReplaceDialog;
    }

    public PreferencesDialog getPreferencesDialog() {
        return preferencesDialog;
    }

    public AboutDialog getAboutDialog() {
        return aboutDialog;
    }

    /**
     * Update the theme
     */
    public void updateTheme() {
        // applyTheme(); // Disabled temporarily
    }
}
