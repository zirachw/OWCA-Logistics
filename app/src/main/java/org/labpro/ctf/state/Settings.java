package org.labpro.ctf.state;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.labpro.ctf.datastore.JsonAdapter;
import org.labpro.ctf.datastore.StorageFormat;
import org.labpro.ctf.model.Identifiable;

public class Settings implements Identifiable {
    private String id = "settings";
    private String currentTheme;
    private List<String> loadedPluginPaths;
    private StorageFormat storageFormat;
    private Path folderPath;

    private static JsonAdapter<Settings> adapter =
            new JsonAdapter<>("data/settings.json", Settings.class);

    public Settings() {
        this.currentTheme = "Primer Dark";
        this.loadedPluginPaths = new ArrayList<>();
        this.storageFormat = StorageFormat.JSON;
        // Default path karena format def JSON ya di foler JSON
        this.folderPath = Paths.get("data/JSON/");
    }

    public String getId() {
        return id;
    }

    @JsonProperty("folderPath")
    public Path getFolderPath() {
        return folderPath;
    }

    public void setFolderPath(Path folderPath) {
        this.folderPath = folderPath;
    }

    @JsonProperty("storageFormat")
    public StorageFormat getStorageFormat() {
        return storageFormat;
    }

    public void setStorageFormat(StorageFormat storageFormat) {
        this.storageFormat = storageFormat;
    }

    @JsonProperty("currentTheme")
    public String getCurrentTheme() {
        return currentTheme;
    }

    public void setCurrentTheme(String currentTheme) {
        this.currentTheme = currentTheme;
    }

    @JsonProperty("loadedPluginPaths")
    public List<String> getLoadedPluginPaths() {
        return loadedPluginPaths;
    }

    public void setLoadedPluginPaths(List<String> loadedPluginPaths) {
        this.loadedPluginPaths = loadedPluginPaths;
    }

    public String getDataPath(String dataType) {
        String extension = storageFormat == StorageFormat.JSON ? ".json" : ".xml";

        // Convert relative path to absolute path for file operations
        Path absoluteFolderPath = convertToAbsolutePath(folderPath);
        String fullPath = absoluteFolderPath.resolve(dataType + extension).toString();

        System.out.println("PATH : " + fullPath);
        return fullPath;
    }

    /** Convert relative path to absolute path */
    private Path convertToAbsolutePath(Path relativePath) {
        if (relativePath.isAbsolute()) {
            return relativePath; // Already absolute
        }

        // Convert relative to absolute using current working directory
        Path currentDir = Paths.get(System.getProperty("user.dir"));
        return currentDir.resolve(relativePath);
    }

    public void save() throws Exception {
        Map<String, Settings> map = Map.of("settings", this);
        adapter.saveAll(map);
    }

    public static Settings load() throws Exception {
        Map<String, Settings> map = adapter.loadAll();
        // Try to get by ID first, otherwise get first element
        Settings settings = map.get("settings");
        if (settings == null && !map.isEmpty()) {
            settings = map.values().iterator().next();
        }

        // If loaded settings is null or has null folderPath, create new with defaults
        if (settings == null) {
            settings = new Settings();
        } else if (settings.folderPath == null) {
            // Migrate old settings that don't have folderPath
            settings.folderPath =
                    Paths.get(
                            settings.storageFormat == StorageFormat.JSON
                                    ? "data/JSON"
                                    : "data/XML");
        }

        return settings;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Settings)) return false;
        Settings that = (Settings) o;
        return Objects.equals(currentTheme, that.currentTheme)
                && Objects.equals(loadedPluginPaths, that.loadedPluginPaths)
                && Objects.equals(storageFormat, that.storageFormat)
                && Objects.equals(folderPath, that.folderPath);
    }

    @Override
    public int hashCode() {
        return Objects.hash(currentTheme, loadedPluginPaths, storageFormat, folderPath);
    }
}
