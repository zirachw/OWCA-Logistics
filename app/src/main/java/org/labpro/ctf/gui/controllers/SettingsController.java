package org.labpro.ctf.gui.controllers;

import atlantafx.base.theme.NordDark;
import atlantafx.base.theme.NordLight;
import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import org.labpro.ctf.datastore.StorageFormat;
import org.labpro.ctf.plugins.AppPlugin;
import org.labpro.ctf.state.AppState;
import org.labpro.ctf.state.Settings;

public class SettingsController {
    @FXML private Button btnLoadPlugin;
    @FXML private Button btnUnloadPlugin;
    @FXML private Label pluginStatusLabel;
    @FXML private ComboBox<String> themeComboBox;
    @FXML private ListView<String> loadedPluginsList;

    // New storage format controls
    @FXML private ComboBox<StorageFormat> storageFormatComboBox;
    @FXML private TextField folderPathTextField;
    @FXML private Button btnBrowseFolder;
    @FXML private Label storageStatusLabel;

    private MainController parentController;
    private AppState appState;
    private ObservableList<String> loadedPluginsData;
    private Settings settings;

    public void setParentController(MainController parentController) {
        this.parentController = parentController;
    }

    @FXML
    private void initialize() {
        // Initialize AppState
        appState = AppState.getInstance();

        try {
            settings = Settings.load();
        } catch (Exception e) {
            System.err.println("Failed to load settings: " + e.getMessage());
            settings = new Settings(); // Use defaults
        }

        // Initialize loaded plugins list
        loadedPluginsData = FXCollections.observableArrayList();
        loadedPluginsList.setItems(loadedPluginsData);
        loadedPluginsList.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        updateLoadedPluginsDisplay();

        // Populate the theme selector
        themeComboBox.setItems(
                FXCollections.observableArrayList(
                        "Primer Light", "Primer Dark", "Nord Light", "Nord Dark"));
        // Set current theme from loaded settings
        themeComboBox.getSelectionModel().select(settings.getCurrentTheme());

        // Initialize storage format selector
        storageFormatComboBox.setItems(FXCollections.observableArrayList(StorageFormat.values()));
        storageFormatComboBox.getSelectionModel().select(settings.getStorageFormat());

        // Initialize folder path field
        Path currentPath = settings.getFolderPath();
        if (currentPath != null) {
            folderPathTextField.setText(currentPath.toString());
        } else {
            // Set default path based on storage format
            String defaultPath = getDefaultPath(settings.getStorageFormat());
            folderPathTextField.setText(defaultPath);
            settings.setFolderPath(Paths.get(defaultPath));
        }

        // Enable/disable unload button based on selection
        loadedPluginsList
                .getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, oldValue, newValue) -> {
                            btnUnloadPlugin.setDisable(newValue == null);
                        });

        // Initially disable unload button if no plugins loaded
        btnUnloadPlugin.setDisable(loadedPluginsData.isEmpty());
    }

    /** Get default path based on storage format */
    private String getDefaultPath(StorageFormat format) {
        return format == StorageFormat.JSON ? "data/JSON" : "data/XML";
    }

    /** Handle storage format change */
    @FXML
    private void handleStorageFormatChange() {
        StorageFormat selectedFormat = storageFormatComboBox.getSelectionModel().getSelectedItem();
        if (selectedFormat != null) {
            // Update default path based on new format
            String defaultPath = getDefaultPath(selectedFormat);
            folderPathTextField.setText(defaultPath);

            // Update settings
            settings.setStorageFormat(selectedFormat);
            settings.setFolderPath(Paths.get(defaultPath));

            try {
                settings.save();
                storageStatusLabel.setText("Storage format updated to: " + selectedFormat);
                storageStatusLabel.setTextFill(javafx.scene.paint.Color.GREEN);
            } catch (Exception e) {
                storageStatusLabel.setText("Failed to save storage format: " + e.getMessage());
                storageStatusLabel.setTextFill(javafx.scene.paint.Color.RED);
                System.err.println("Failed to save storage format: " + e.getMessage());
            }
        }
    }

    /** Handle folder path browse button */
    @FXML
    private void handleBrowseFolder() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Select Storage Folder");

        // Set initial directory based on current path
        String currentPath = folderPathTextField.getText();
        if (currentPath != null && !currentPath.isEmpty()) {
            String absolutePath = convertToAbsolutePath(currentPath);
            File currentDir = new File(absolutePath);
            if (currentDir.exists()) {
                directoryChooser.setInitialDirectory(currentDir);
            }
        }

        Window stage = btnBrowseFolder.getScene().getWindow();
        File selectedDirectory = directoryChooser.showDialog(stage);

        if (selectedDirectory != null) {
            String selectedAbsolutePath = selectedDirectory.getAbsolutePath();
            String relativePath = convertToRelativePath(selectedAbsolutePath);

            // Display relative path in text field
            folderPathTextField.setText(relativePath);
            settings.setFolderPath(Paths.get(relativePath));

            try {
                settings.save();
                storageStatusLabel.setText("Storage folder updated to: " + relativePath);
                storageStatusLabel.setTextFill(javafx.scene.paint.Color.GREEN);
            } catch (Exception e) {
                storageStatusLabel.setText("Failed to save storage folder: " + e.getMessage());
                storageStatusLabel.setTextFill(javafx.scene.paint.Color.RED);
                System.err.println("Failed to save storage folder: " + e.getMessage());
            }
        }
    }

    /** Convert relative path to absolute path */
    private String convertToAbsolutePath(String relativePath) {
        Path path = Paths.get(relativePath);
        if (path.isAbsolute()) {}
        Path currentDir = Paths.get(System.getProperty("user.dir"));
        return currentDir.resolve(path).toString();
    }

    /** Convert absolute path to relative path from project root */
    private String convertToRelativePath(String absolutePath) {
        try {
            Path currentDir = Paths.get(System.getProperty("user.dir"));
            Path absolutePathObj = Paths.get(absolutePath);
            Path relativePath = currentDir.relativize(absolutePathObj);
            return relativePath.toString();
        } catch (Exception e) {
            System.err.println("Failed to convert to relative path: " + e.getMessage());
            return absolutePath;
        }
    }

    @FXML
    private void handleFolderPathChange() {
        String newPath = folderPathTextField.getText();
        if (newPath != null && !newPath.trim().isEmpty()) {
            try {
                // Update settings with the new path
                settings.setFolderPath(Paths.get(newPath.trim()));
                settings.save();

                storageStatusLabel.setText("Storage folder updated to: " + newPath.trim());
                storageStatusLabel.setTextFill(javafx.scene.paint.Color.GREEN);
            } catch (Exception e) {
                storageStatusLabel.setText("Invalid folder path: " + e.getMessage());
                storageStatusLabel.setTextFill(javafx.scene.paint.Color.RED);
                System.err.println("Failed to update folder path: " + e.getMessage());
            }
        }
    }

    /** Called when user clicks "Load Plugin JAR…" */
    @FXML
    private void handleLoadPlugin() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Plugin JAR");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JAR Files", "*.jar"));
        Window stage = btnLoadPlugin.getScene().getWindow();
        File selectedJar = chooser.showOpenDialog(stage);
        if (selectedJar == null) {
            pluginStatusLabel.setText("No file selected.");
            pluginStatusLabel.setTextFill(javafx.scene.paint.Color.GRAY);
            return;
        }

        String jarPath = selectedJar.getAbsolutePath();

        try {
            URL jarUrl = selectedJar.toURI().toURL();
            URLClassLoader pluginLoader =
                    new URLClassLoader(new URL[] {jarUrl}, getClass().getClassLoader());
            ServiceLoader<AppPlugin> loader = ServiceLoader.load(AppPlugin.class, pluginLoader);

            boolean foundAny = false;
            for (AppPlugin plugin : loader) {
                String pluginName = plugin.getPluginName();

                if (isPluginAlreadyLoaded(pluginName)) {
                    pluginStatusLabel.setText("Plugin already loaded: " + pluginName);
                    pluginStatusLabel.setTextFill(javafx.scene.paint.Color.ORANGE);
                    return;
                }

                plugin.setState(appState);
                appState.addPlugin(plugin, jarPath);

                if (parentController != null) {
                    parentController.registerPluginInstance(plugin);
                }

                updateLoadedPluginsDisplay();
                foundAny = true;

                pluginStatusLabel.setText("Successfully loaded: " + pluginName);
                pluginStatusLabel.setTextFill(javafx.scene.paint.Color.GREEN);
            }

            if (!foundAny) {
                pluginStatusLabel.setText("No valid plugins found in JAR");
                pluginStatusLabel.setTextFill(javafx.scene.paint.Color.RED);
            }

        } catch (IOException | ServiceConfigurationError e) {
            pluginStatusLabel.setText("Error loading plugin: " + e.getMessage());
            pluginStatusLabel.setTextFill(javafx.scene.paint.Color.RED);
            e.printStackTrace();
        }
    }

    /** Called when user clicks "Unload Selected Plugin" */
    @FXML
    private void handleUnloadPlugin() {
        String selectedPluginName = loadedPluginsList.getSelectionModel().getSelectedItem();
        if (selectedPluginName == null) {
            pluginStatusLabel.setText("Please select a plugin to unload.");
            pluginStatusLabel.setTextFill(javafx.scene.paint.Color.ORANGE);
            return;
        }

        // Show confirmation dialog
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Unload Plugin");
        confirmDialog.setHeaderText("Unload Plugin: " + selectedPluginName);
        confirmDialog.setContentText(
                "Are you sure you want to unload this plugin? "
                        + "This will remove all plugin functionality until the application is restarted.");

        confirmDialog
                .showAndWait()
                .ifPresent(
                        response -> {
                            if (response == ButtonType.OK) {
                                try {
                                    unloadPlugin(selectedPluginName);
                                    updateLoadedPluginsDisplay();
                                    pluginStatusLabel.setText(
                                            "Plugin '"
                                                    + selectedPluginName
                                                    + "' unloaded successfully.");
                                    pluginStatusLabel.setTextFill(javafx.scene.paint.Color.GREEN);
                                } catch (Exception e) {
                                    pluginStatusLabel.setText(
                                            "Failed to unload plugin: " + e.getMessage());
                                    pluginStatusLabel.setTextFill(javafx.scene.paint.Color.RED);
                                    e.printStackTrace();
                                }
                            }
                        });
    }

    /** Called when the user picks a different theme */
    @FXML
    private void handleThemeChange() {
        String choice = themeComboBox.getSelectionModel().getSelectedItem();
        switch (choice) {
            case "Primer Light":
                Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
                break;
            case "Primer Dark":
                Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
                break;
            case "Nord Light":
                Application.setUserAgentStylesheet(new NordLight().getUserAgentStylesheet());
                break;
            case "Nord Dark":
                Application.setUserAgentStylesheet(new NordDark().getUserAgentStylesheet());
                break;
            default:
                // fallback or log
        }

        settings.setCurrentTheme(choice);
        try {
            settings.save();
        } catch (Exception e) {
            System.err.println("Failed to save settings: " + e.getMessage());
        }

        // TODO: save user choice to app state
        if (appState != null) {
            appState.setCurrentTheme(choice);
        }
    }

    /** Updates the display of loaded plugins */
    private void updateLoadedPluginsDisplay() {
        loadedPluginsData.clear();

        if (appState != null && appState.getLoadedPlugins() != null) {
            for (AppPlugin plugin : appState.getLoadedPlugins()) {
                System.out.println("Loaded plugin: " + plugin.getPluginName());
                loadedPluginsData.add(plugin.getPluginName());
            }
        }

        // Update unload button state
        btnUnloadPlugin.setDisable(loadedPluginsData.isEmpty());
    }

    /** Checks if a plugin with the given name is already loaded */
    private boolean isPluginAlreadyLoaded(String pluginName) {
        if (appState == null || appState.getLoadedPlugins() == null) {
            return false;
        }

        return appState.getLoadedPlugins().stream()
                .anyMatch(plugin -> pluginName.equals(plugin.getPluginName()));
    }

    /**
     * Unloads a plugin by removing it from the app state and UI Note: This is a "soft" unload - the
     * plugin classes remain in memory but are no longer accessible through the UI
     */
    private void unloadPlugin(String pluginName) {
        if (appState == null) {
            throw new IllegalStateException("AppState is not initialized");
        }

        // Remove from app state (this will also update persistence)
        appState.removePlugin(pluginName);
        savePluginPaths();

        // Remove from parent controller (sidebar and screen controller)
        if (parentController != null) {
            parentController.unregisterPlugin(pluginName);
        }
    }

    private void savePluginPaths() {
        List<String> pluginPaths = new ArrayList<>();
        // Get plugin paths from app state or maintain them separately
        for (AppPlugin plugin : appState.getLoadedPlugins()) {
            String jarPath = appState.getPluginJarPath(plugin.getPluginName());
            if (jarPath != null) {
                pluginPaths.add(jarPath);
            }
        }

        settings.setLoadedPluginPaths(pluginPaths);
        try {
            settings.save();
        } catch (Exception e) {
            System.err.println("Failed to save plugin paths: " + e.getMessage());
        }
    }
}
