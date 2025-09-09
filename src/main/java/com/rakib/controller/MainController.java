package com.rakib.controller;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Timer;
import java.util.TimerTask;

import com.rakib.model.DocumentModel;
import com.rakib.model.SettingsModel;
import com.rakib.view.MainView;

/**
 * Main controller class that handles user interactions and coordinates between
 * model and view
 */
public class MainController {

    private final Stage primaryStage;
    private final MainView mainView;
    private final SettingsModel settings;

    private final List<DocumentController> documentControllers;
    private DocumentController activeDocumentController;

    private Timer autoSaveTimer;

    public MainController(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.settings = SettingsModel.getInstance();
        this.documentControllers = new ArrayList<>();

        // Create the main view
        this.mainView = new MainView(primaryStage);

        // Setup event handlers
        setupEventHandlers();

        // Create initial document
        createNewDocument();

        // Setup auto-save if enabled
        setupAutoSave();
    }

    /**
     * Setup all event handlers for UI components
     */
    private void setupEventHandlers() {
        TabPane tabPane = mainView.getTabPane();

        // Tab selection change
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab != null) {
                // Find the document controller for this tab
                for (DocumentController controller : documentControllers) {
                    if (controller.getTab() == newTab) {
                        activeDocumentController = controller;
                        updateUIForActiveDocument();
                        break;
                    }
                }
            }
        });

        // Tab close request handling (tabs handle this individually)
        // The tab closing is handled in DocumentController
        // Setup menu and toolbar event handlers
        setupMenuHandlers();
        setupToolbarHandlers();
        setupDialogHandlers();
    }

    private void setupMenuHandlers() {
        MenuBar menuBar = mainView.getMenuBar();

        // File menu handlers would go here
        // For now, let's setup basic structure
    }

    private void setupToolbarHandlers() {
        ToolBar toolBar = mainView.getToolBar();

        // Toolbar handlers would go here
    }

    private void setupDialogHandlers() {
        // Find/Replace dialog
        mainView.getFindReplaceDialog().setOnFindNext(() -> {
            if (activeDocumentController != null) {
                activeDocumentController.findNext();
            }
        });

        mainView.getFindReplaceDialog().setOnReplace(() -> {
            if (activeDocumentController != null) {
                activeDocumentController.replace();
            }
        });

        mainView.getFindReplaceDialog().setOnReplaceAll(() -> {
            if (activeDocumentController != null) {
                activeDocumentController.replaceAll();
            }
        });
    }

    /**
     * Create a new document
     */
    public void createNewDocument() {
        DocumentModel document = new DocumentModel();
        DocumentController controller = new DocumentController(document, mainView);

        documentControllers.add(controller);
        mainView.getTabPane().getTabs().add(controller.getTab());

        // Select the new tab
        mainView.getTabPane().getSelectionModel().select(controller.getTab());
        activeDocumentController = controller;

        updateUIForActiveDocument();
    }

    /**
     * Open a file
     */
    public void openFile() {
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

    /**
     * Open a specific file
     */
    public void openFile(File file) {
        // Check if file is already open
        for (DocumentController controller : documentControllers) {
            if (file.toPath().equals(controller.getDocument().getFilePath())) {
                // File already open, just select its tab
                mainView.getTabPane().getSelectionModel().select(controller.getTab());
                return;
            }
        }

        // Load file in background task
        Task<Void> loadTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                DocumentModel document = new DocumentModel();
                document.loadFromFile(file.toPath());

                Platform.runLater(() -> {
                    DocumentController controller = new DocumentController(document, mainView);
                    documentControllers.add(controller);
                    mainView.getTabPane().getTabs().add(controller.getTab());
                    mainView.getTabPane().getSelectionModel().select(controller.getTab());
                    activeDocumentController = controller;
                    updateUIForActiveDocument();
                });

                return null;
            }

            @Override
            protected void failed() {
                Platform.runLater(() -> {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Error");
                    alert.setHeaderText("Failed to open file");
                    alert.setContentText("Could not open file: " + file.getName());
                    alert.showAndWait();
                });
            }
        };

        new Thread(loadTask).start();
    }

    /**
     * Save the active document
     */
    public void saveDocument() {
        if (activeDocumentController != null) {
            activeDocumentController.save();
        }
    }

    /**
     * Save the active document with a new name
     */
    public void saveDocumentAs() {
        if (activeDocumentController != null) {
            activeDocumentController.saveAs();
        }
    }

    /**
     * Close a document
     */
    public boolean closeDocument(DocumentController controller) {
        if (controller.getDocument().isModified()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Unsaved Changes");
            alert.setHeaderText("Do you want to save changes?");
            alert.setContentText("The document '" + controller.getDocument().getFileName() + "' has unsaved changes.");

            ButtonType saveButton = new ButtonType("Save");
            ButtonType dontSaveButton = new ButtonType("Don't Save");
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

            alert.getButtonTypes().setAll(saveButton, dontSaveButton, cancelButton);

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent()) {
                if (result.get() == saveButton) {
                    if (!controller.save()) {
                        return false; // Save was cancelled
                    }
                } else if (result.get() == cancelButton) {
                    return false; // User cancelled close
                }
            } else {
                return false; // Dialog was cancelled
            }
        }

        // Remove from collections
        documentControllers.remove(controller);
        mainView.getTabPane().getTabs().remove(controller.getTab());

        // If this was the active controller, select another one
        if (activeDocumentController == controller) {
            if (!documentControllers.isEmpty()) {
                activeDocumentController = documentControllers.get(documentControllers.size() - 1);
                mainView.getTabPane().getSelectionModel().select(activeDocumentController.getTab());
            } else {
                activeDocumentController = null;
                // Create a new document if all tabs are closed
                createNewDocument();
            }
        }

        return true;
    }

    /**
     * Close all documents and check if application can be closed
     */
    public boolean canCloseApplication() {
        // Save a copy of the list since we'll be modifying it
        List<DocumentController> controllersToClose = new ArrayList<>(documentControllers);

        for (DocumentController controller : controllersToClose) {
            if (!closeDocument(controller)) {
                return false; // User cancelled closing a document
            }
        }

        return true;
    }

    /**
     * Perform cleanup when application is closing
     */
    public void cleanup() {
        if (autoSaveTimer != null) {
            autoSaveTimer.cancel();
        }
    }

    /**
     * Update UI components based on active document
     */
    private void updateUIForActiveDocument() {
        if (activeDocumentController != null) {
            DocumentModel document = activeDocumentController.getDocument();

            // Update window title
            String title = "Smart Notepad - " + document.getFileName();
            if (document.isModified()) {
                title += " *";
            }
            primaryStage.setTitle(title);

            // Update status bar
            mainView.getStatusBar().updateLineColumn(
                    document.getCaretLine(),
                    document.getCaretColumn()
            );
            mainView.getStatusBar().updateWordCount(document.getWordCount());
            mainView.getStatusBar().updateCharacterCount(document.getCharacterCount());
            mainView.getStatusBar().updateModifiedStatus(document.isModified());
            mainView.getStatusBar().updateZoomLevel(settings.getZoomLevel());
        }
    }

    /**
     * Find document controller for a given tab
     */
    private DocumentController findControllerForTab(Tab tab) {
        for (DocumentController controller : documentControllers) {
            if (controller.getTab() == tab) {
                return controller;
            }
        }
        return null;
    }

    /**
     * Setup auto-save functionality
     */
    private void setupAutoSave() {
        if (settings.isAutoSave()) {
            startAutoSave();
        }

        // Listen for auto-save setting changes
        // This would be implemented with property listeners in a more complete version
    }

    private void startAutoSave() {
        if (autoSaveTimer != null) {
            autoSaveTimer.cancel();
        }

        autoSaveTimer = new Timer(true);
        autoSaveTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    for (DocumentController controller : documentControllers) {
                        if (controller.getDocument().isModified()
                                && controller.getDocument().getFilePath() != null) {
                            try {
                                controller.getDocument().saveToFile(controller.getDocument().getFilePath());
                            } catch (Exception e) {
                                System.err.println("Auto-save failed: " + e.getMessage());
                            }
                        }
                    }
                });
            }
        }, settings.getAutoSaveInterval() * 60000L, settings.getAutoSaveInterval() * 60000L);
    }

    // Action methods for menu items and toolbar buttons
    public void newFile() {
        createNewDocument();
    }

    public void openFile(String filePath) {
        openFile(new File(filePath));
    }

    public void save() {
        saveDocument();
    }

    public void saveAs() {
        saveDocumentAs();
    }

    public void undo() {
        if (activeDocumentController != null) {
            activeDocumentController.undo();
        }
    }

    public void redo() {
        if (activeDocumentController != null) {
            activeDocumentController.redo();
        }
    }

    public void cut() {
        if (activeDocumentController != null) {
            activeDocumentController.cut();
        }
    }

    public void copy() {
        if (activeDocumentController != null) {
            activeDocumentController.copy();
        }
    }

    public void paste() {
        if (activeDocumentController != null) {
            activeDocumentController.paste();
        }
    }

    public void selectAll() {
        if (activeDocumentController != null) {
            activeDocumentController.selectAll();
        }
    }

    public void find() {
        mainView.getFindReplaceDialog().show();
    }

    public void insertDateTime() {
        if (activeDocumentController != null) {
            LocalDateTime now = LocalDateTime.now();
            String dateTime = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            activeDocumentController.insertText(dateTime);
        }
    }

    public void zoomIn() {
        double newZoom = Math.min(settings.getZoomLevel() * 1.1, 3.0);
        settings.setZoomLevel(newZoom);
        updateZoom();
    }

    public void zoomOut() {
        double newZoom = Math.max(settings.getZoomLevel() * 0.9, 0.5);
        settings.setZoomLevel(newZoom);
        updateZoom();
    }

    public void resetZoom() {
        settings.setZoomLevel(1.0);
        updateZoom();
    }

    private void updateZoom() {
        // Update all document text areas
        for (DocumentController controller : documentControllers) {
            controller.updateZoom();
        }

        // Update status bar
        mainView.getStatusBar().updateZoomLevel(settings.getZoomLevel());
    }

    public void showPreferences() {
        mainView.getPreferencesDialog().show();
    }

    public void showAbout() {
        mainView.getAboutDialog().show();
    }

    // Getters
    public DocumentController getActiveDocumentController() {
        return activeDocumentController;
    }

    public List<DocumentController> getDocumentControllers() {
        return new ArrayList<>(documentControllers);
    }
}
