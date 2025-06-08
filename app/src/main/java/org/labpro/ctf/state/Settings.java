package org.labpro.ctf.state;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Settings {
    private String currentTheme;
    private List<String> loadedPluginPaths;

    public Settings() {
        this.currentTheme = "Primer Dark";
        this.loadedPluginPaths = new ArrayList<>();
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Settings)) return false;
        Settings that = (Settings) o;
        return Objects.equals(currentTheme, that.currentTheme)
                && Objects.equals(loadedPluginPaths, that.loadedPluginPaths);
    }

    @Override
    public int hashCode() {
        return Objects.hash(currentTheme, loadedPluginPaths);
    }
}
