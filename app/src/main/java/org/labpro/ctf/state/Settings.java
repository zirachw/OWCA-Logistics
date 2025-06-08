package org.labpro.ctf.state;

// import com.fasterxml.jackson.annotation.JsonProperty;
// import org.labpro.ctf.model.Identifiable;
// import java.util.List;
// import java.util.ArrayList;
// import java.nio.file.Path;
// import java.util.Objects;
// import org.labpro.ctf.datastore.StorageFormat;

public class Settings {
    //     private Path path;
    //     private StorageFormat StoreFormat;
    //     private String currentTheme;
    //     private List<String> loadedPlugins;

    //     public Settings() {
    //         this.path = "/data/settings.json";
    //         this.StoreFormat = StorageFormat.JSON;
    //         this.String = "Primer Dark";
    //         this.loadedPlugins = new ArrayList<>();
    //     }

    //     public String getCurrentTheme() {
    //         return currentTheme;
    //     }
    //     public void setCurrentTheme(String currentTheme) {
    //         this.currentTheme = currentTheme;
    //     }

    //     public List<String> getLoadedPlugins() {
    //         return loadedPlugins;
    //     }
    //     public void setLoadedPlugins(List<String> loadedPlugins) {
    //         this.loadedPlugins = loadedPlugins;
    //     }

    //     public String getPath() {
    //         return path;
    //     }

    //     public void setPath(String path) {
    //         this.path = path;
    //     }

    //     public StorageFormat getStoreFormat() {
    //         return StoreFormat;
    //     }

    //     public void setStoreFormat(StorageFormat storeFormat) {
    //         StoreFormat = storeFormat;
    //     }

    //     @Override
    //     public boolean equals(Object o) {
    //         if (this == o) return true;
    //         if (!(o instanceof Settings)) return false;
    //         Settings that = (Settings) o;
    //         return Objects.equals(id, that.id)
    //             && Objects.equals(currentTheme, that.currentTheme)
    //             && Objects.equals(loadedPlugins, that.loadedPlugins);
    //     }
    //     @Override
    //     public int hashCode() {
    //         return Objects.hash(id, currentTheme, loadedPlugins);
    //     }
    // }
    // ''''  ''''java
    // // filepath: app/src/main/java/org/labpro/ctf/state/Settings.java
    // package org.labpro.ctf.state;

    // import com.fasterxml.jackson.annotation.JsonProperty;
    // import org.labpro.ctf.model.Identifiable;
    // import java.util.List;
    // import java.util.Objects;

    // public class Settings implements Identifiable {
    //     private String id;
    //     private String currentTheme;
    //     private List<String> loadedPlugins;

    //     public Settings() {
    //         this.id = "settings";
    //     }

    //     @JsonProperty("id")
    //     @Override
    //     public String getId() {
    //         return id;
    //     }
    //     public void setId(String id) {
    //         this.id = id;
    //     }

    //     public String getCurrentTheme() {
    //         return currentTheme;
    //     }
    //     public void setCurrentTheme(String currentTheme) {
    //         this.currentTheme = currentTheme;
    //     }

    //     public List<String> getLoadedPlugins() {
    //         return loadedPlugins;
    //     }
    //     public void setLoadedPlugins(List<String> loadedPlugins) {
    //         this.loadedPlugins = loadedPlugins;
    //     }

    //     @Override
    //     public boolean equals(Object o) {
    //         if (this == o) return true;
    //         if (!(o instanceof Settings)) return false;
    //         Settings that = (Settings) o;
    //         return Objects.equals(id, that.id)
    //             && Objects.equals(currentTheme, that.currentTheme)
    //             && Objects.equals(loadedPlugins, that.loadedPlugins);
    //     }
    //     @Override
    //     public int hashCode() {
    //         return Objects.hash(id, currentTheme, loadedPlugins);
    //     }
}
