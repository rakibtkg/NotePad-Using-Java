package com.rakib.model;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Settings model to manage application preferences and configuration
 */
public class SettingsModel {

    private static SettingsModel instance;
    private static final String SETTINGS_FILE = "smart-notepad-settings.json";
    private static final String USER_HOME = System.getProperty("user.home");
    private static final Path SETTINGS_PATH = Paths.get(USER_HOME, ".smartnotepad", SETTINGS_FILE);

    // Window settings
    private double windowWidth = 1000;
    private double windowHeight = 700;
    private boolean windowMaximized = false;
    private boolean rememberWindowSize = true;

    // Editor settings
    private String fontFamily = "Consolas";
    private double fontSize = 14.0;
    private boolean wordWrap = true;
    private boolean showLineNumbers = true;
    private double zoomLevel = 1.0;

    // Theme settings
    private String theme = "light"; // light, dark
    private String customThemePath = "";

    // File settings
    private boolean autoSave = false;
    private int autoSaveInterval = 5; // minutes
    private List<String> recentFiles = new ArrayList<>();
    private int maxRecentFiles = 10;

    // Formatting settings
    private String textColor = "#000000";
    private String backgroundColor = "#FFFFFF";
    private boolean boldText = false;
    private boolean italicText = false;
    private boolean underlineText = false;

    private SettingsModel() {
        // Private constructor for singleton
    }

    public static SettingsModel getInstance() {
        if (instance == null) {
            instance = new SettingsModel();
        }
        return instance;
    }

    /**
     * Load settings from file
     */
    public void loadSettings() {
        try {
            if (Files.exists(SETTINGS_PATH)) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode rootNode = mapper.readTree(SETTINGS_PATH.toFile());

                // Load window settings
                if (rootNode.has("window")) {
                    JsonNode windowNode = rootNode.get("window");
                    windowWidth = windowNode.path("width").asDouble(windowWidth);
                    windowHeight = windowNode.path("height").asDouble(windowHeight);
                    windowMaximized = windowNode.path("maximized").asBoolean(windowMaximized);
                    rememberWindowSize = windowNode.path("rememberSize").asBoolean(rememberWindowSize);
                }

                // Load editor settings
                if (rootNode.has("editor")) {
                    JsonNode editorNode = rootNode.get("editor");
                    fontFamily = editorNode.path("fontFamily").asText(fontFamily);
                    fontSize = editorNode.path("fontSize").asDouble(fontSize);
                    wordWrap = editorNode.path("wordWrap").asBoolean(wordWrap);
                    showLineNumbers = editorNode.path("showLineNumbers").asBoolean(showLineNumbers);
                    zoomLevel = editorNode.path("zoomLevel").asDouble(zoomLevel);
                }

                // Load theme settings
                if (rootNode.has("theme")) {
                    JsonNode themeNode = rootNode.get("theme");
                    theme = themeNode.path("current").asText(theme);
                    customThemePath = themeNode.path("customPath").asText(customThemePath);
                }

                // Load file settings
                if (rootNode.has("files")) {
                    JsonNode filesNode = rootNode.get("files");
                    autoSave = filesNode.path("autoSave").asBoolean(autoSave);
                    autoSaveInterval = filesNode.path("autoSaveInterval").asInt(autoSaveInterval);
                    maxRecentFiles = filesNode.path("maxRecentFiles").asInt(maxRecentFiles);

                    if (filesNode.has("recentFiles")) {
                        recentFiles.clear();
                        filesNode.get("recentFiles").forEach(node -> recentFiles.add(node.asText()));
                    }
                }

                // Load formatting settings
                if (rootNode.has("formatting")) {
                    JsonNode formattingNode = rootNode.get("formatting");
                    textColor = formattingNode.path("textColor").asText(textColor);
                    backgroundColor = formattingNode.path("backgroundColor").asText(backgroundColor);
                    boldText = formattingNode.path("bold").asBoolean(boldText);
                    italicText = formattingNode.path("italic").asBoolean(italicText);
                    underlineText = formattingNode.path("underline").asBoolean(underlineText);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading settings: " + e.getMessage());
            // Use default settings
        }
    }

    /**
     * Save settings to file
     */
    public void saveSettings() {
        try {
            // Create directory if it doesn't exist
            Files.createDirectories(SETTINGS_PATH.getParent());

            ObjectMapper mapper = new ObjectMapper();
            ObjectNode rootNode = mapper.createObjectNode();

            // Window settings
            ObjectNode windowNode = rootNode.putObject("window");
            windowNode.put("width", windowWidth);
            windowNode.put("height", windowHeight);
            windowNode.put("maximized", windowMaximized);
            windowNode.put("rememberSize", rememberWindowSize);

            // Editor settings
            ObjectNode editorNode = rootNode.putObject("editor");
            editorNode.put("fontFamily", fontFamily);
            editorNode.put("fontSize", fontSize);
            editorNode.put("wordWrap", wordWrap);
            editorNode.put("showLineNumbers", showLineNumbers);
            editorNode.put("zoomLevel", zoomLevel);

            // Theme settings
            ObjectNode themeNode = rootNode.putObject("theme");
            themeNode.put("current", theme);
            themeNode.put("customPath", customThemePath);

            // File settings
            ObjectNode filesNode = rootNode.putObject("files");
            filesNode.put("autoSave", autoSave);
            filesNode.put("autoSaveInterval", autoSaveInterval);
            filesNode.put("maxRecentFiles", maxRecentFiles);

            var recentFilesArray = filesNode.putArray("recentFiles");
            for (String file : recentFiles) {
                recentFilesArray.add(file);
            }

            // Formatting settings
            ObjectNode formattingNode = rootNode.putObject("formatting");
            formattingNode.put("textColor", textColor);
            formattingNode.put("backgroundColor", backgroundColor);
            formattingNode.put("bold", boldText);
            formattingNode.put("italic", italicText);
            formattingNode.put("underline", underlineText);

            // Write to file
            mapper.writerWithDefaultPrettyPrinter().writeValue(SETTINGS_PATH.toFile(), rootNode);

        } catch (Exception e) {
            System.err.println("Error saving settings: " + e.getMessage());
        }
    }

    /**
     * Add a file to recent files list
     */
    public void addRecentFile(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return;
        }

        // Remove if already exists
        recentFiles.remove(filePath);

        // Add to beginning
        recentFiles.add(0, filePath);

        // Limit size
        while (recentFiles.size() > maxRecentFiles) {
            recentFiles.remove(recentFiles.size() - 1);
        }
    }

    // Getters and Setters
    public double getWindowWidth() {
        return windowWidth;
    }

    public void setWindowWidth(double windowWidth) {
        this.windowWidth = windowWidth;
    }

    public double getWindowHeight() {
        return windowHeight;
    }

    public void setWindowHeight(double windowHeight) {
        this.windowHeight = windowHeight;
    }

    public boolean isWindowMaximized() {
        return windowMaximized;
    }

    public void setWindowMaximized(boolean windowMaximized) {
        this.windowMaximized = windowMaximized;
    }

    public boolean isRememberWindowSize() {
        return rememberWindowSize;
    }

    public void setRememberWindowSize(boolean rememberWindowSize) {
        this.rememberWindowSize = rememberWindowSize;
    }

    public String getFontFamily() {
        return fontFamily;
    }

    public void setFontFamily(String fontFamily) {
        this.fontFamily = fontFamily;
    }

    public double getFontSize() {
        return fontSize;
    }

    public void setFontSize(double fontSize) {
        this.fontSize = fontSize;
    }

    public boolean isWordWrap() {
        return wordWrap;
    }

    public void setWordWrap(boolean wordWrap) {
        this.wordWrap = wordWrap;
    }

    public boolean isShowLineNumbers() {
        return showLineNumbers;
    }

    public void setShowLineNumbers(boolean showLineNumbers) {
        this.showLineNumbers = showLineNumbers;
    }

    public double getZoomLevel() {
        return zoomLevel;
    }

    public void setZoomLevel(double zoomLevel) {
        this.zoomLevel = zoomLevel;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public String getCustomThemePath() {
        return customThemePath;
    }

    public void setCustomThemePath(String customThemePath) {
        this.customThemePath = customThemePath;
    }

    public boolean isAutoSave() {
        return autoSave;
    }

    public void setAutoSave(boolean autoSave) {
        this.autoSave = autoSave;
    }

    public int getAutoSaveInterval() {
        return autoSaveInterval;
    }

    public void setAutoSaveInterval(int autoSaveInterval) {
        this.autoSaveInterval = autoSaveInterval;
    }

    public List<String> getRecentFiles() {
        return new ArrayList<>(recentFiles);
    }

    public int getMaxRecentFiles() {
        return maxRecentFiles;
    }

    public void setMaxRecentFiles(int maxRecentFiles) {
        this.maxRecentFiles = maxRecentFiles;
    }

    public String getTextColor() {
        return textColor;
    }

    public void setTextColor(String textColor) {
        this.textColor = textColor;
    }

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public boolean isBoldText() {
        return boldText;
    }

    public void setBoldText(boolean boldText) {
        this.boldText = boldText;
    }

    public boolean isItalicText() {
        return italicText;
    }

    public void setItalicText(boolean italicText) {
        this.italicText = italicText;
    }

    public boolean isUnderlineText() {
        return underlineText;
    }

    public void setUnderlineText(boolean underlineText) {
        this.underlineText = underlineText;
    }
}
