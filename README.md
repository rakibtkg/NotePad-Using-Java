# Smart Notepad

A feature-rich text editor built with JavaFX that goes beyond the default Windows Notepad.

## Features

### ✅ File Operations
- **New File** - Create new documents
- **Open File** - Support for TXT, MD, and other text files
- **Save / Save As** - Save documents with ease
- **Auto-save** - Automatic saving at configurable intervals
- **Recent Files** - Quick access to recently opened files

### 🔤 Edit Options
- **Undo / Redo** - Full undo/redo functionality with history
- **Cut / Copy / Paste** - Standard clipboard operations
- **Find / Replace** with:
  - Match case option
  - Replace all functionality
- **Select All** - Select entire document
- **Insert Date/Time** - Insert current date and time

### 🎨 Text Formatting
- **Font selection** - Choose font family and size
- **Text color & background color** - Customize appearance
- **Bold / Italic / Underline** - Text styling options
- **Word Wrap** - Toggle word wrapping

### 🌙 Themes
- **Light / Dark mode** - Built-in themes
- **Custom color themes** - Load custom CSS themes

### 📈 Status Bar
Shows:
- **Cursor position** (Line:Column)
- **Word count**
- **Character count**
- **File modified status** (saved/unsaved)
- **Zoom level**

### 📚 Multi-tab Support
- **Open multiple files** in separate tabs
- **Close tab, Save tab** functionality
- **Tab management** with modified indicators

### 🔍 Zoom & View
- **Zoom In / Zoom Out / Reset Zoom** - Scale text size
- **Show Line Numbers** - Toggle line number display

## Technical Stack

- **Java 17** - Modern Java features
- **JavaFX 19** - Rich UI framework
- **Maven** - Build and dependency management
- **Jackson** - JSON processing for settings

## Building and Running

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Build
```bash
mvn clean compile
```

### Run
```bash
mvn javafx:run
```

### Package
```bash
mvn package
```

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/rakib/
│   │       ├── SmartNotepadApp.java          # Main application entry
│   │       ├── model/
│   │       │   ├── DocumentModel.java        # Document data and operations
│   │       │   └── SettingsModel.java        # Application settings
│   │       ├── view/
│   │       │   ├── MainView.java             # Main UI layout
│   │       │   ├── StatusBar.java            # Status bar component
│   │       │   ├── FindReplaceDialog.java    # Find/Replace dialog
│   │       │   ├── PreferencesDialog.java    # Settings dialog
│   │       │   └── AboutDialog.java          # About dialog
│   │       └── controller/
│   │           ├── MainController.java       # Main application controller
│   │           └── DocumentController.java   # Individual document controller
│   └── resources/
│       └── css/
│           ├── light-theme.css              # Light theme styles
│           └── dark-theme.css               # Dark theme styles
```

## Features in Detail

### Multi-Document Support
Each document runs in its own tab with independent:
- Content and editing state
- Undo/redo history
- Search/replace operations
- File associations

### Advanced Text Operations
- **Smart Undo/Redo**: Tracks document states with timestamps
- **Powerful Search**: Case-sensitive/insensitive search with highlighting
- **Bulk Replace**: Replace all occurrences in one operation

### Persistent Settings
All user preferences are saved including:
- Window size and position
- Font preferences
- Theme selection
- Auto-save settings
- Recent files list

### Professional UI
- Modern, clean interface
- Responsive design
- Keyboard shortcuts
- Context-sensitive menus
- Visual feedback for all operations

## Keyboard Shortcuts

| Action | Shortcut |
|--------|----------|
| New File | Ctrl+N |
| Open File | Ctrl+O |
| Save | Ctrl+S |
| Save As | Ctrl+Shift+S |
| Undo | Ctrl+Z |
| Redo | Ctrl+Y |
| Cut | Ctrl+X |
| Copy | Ctrl+C |
| Paste | Ctrl+V |
| Select All | Ctrl+A |
| Find | Ctrl+F |
| Replace | Ctrl+H |
| Bold | Ctrl+B |
| Italic | Ctrl+I |
| Underline | Ctrl+U |
| Zoom In | Ctrl++ |
| Zoom Out | Ctrl+- |
| Reset Zoom | Ctrl+0 |
| Insert Date/Time | F5 |

## Development

This project follows the MVC (Model-View-Controller) architecture:

- **Models**: Handle data and business logic
- **Views**: Manage UI components and layout
- **Controllers**: Coordinate between models and views

The application is designed to be:
- **Extensible**: Easy to add new features
- **Maintainable**: Clean separation of concerns
- **Testable**: Modular design enables unit testing

## Future Enhancements

Potential features for future versions:
- Plugin system
- Syntax highlighting for various languages
- File explorer panel
- Advanced text analytics
- Cloud synchronization
- Collaborative editing
- Custom key bindings

## License

This project is open source and available under the MIT License.

## Author

Developed by Rakib as a portfolio project demonstrating advanced JavaFX development skills.
