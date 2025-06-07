package org.labpro.ctf.plugins;

import javafx.scene.Node;
import org.labpro.ctf.repository.plugin.PluginRepository;

/**
 * Every plugin must implement this interface. The host (main app) will call setRepository(...)
 * before calling getView().
 *
 * <p>registered via: META-INF/services/com.example.app.plugins.AppPlugin
 */
public interface AppPlugin {
    /** A unique identifier for the plugin (used as a screen key). */
    String getPluginName();

    /** Return a JavaFX Node to display when this plugin’s page is selected. */
    Node getView();

    /** Optional: return an icon to use in the sidebar (when collapsed). */
    default Node getIcon() {
        return null;
    }

    /** Called by the host app so that the plugin can access application data. */
    void setRepository(PluginRepository repository);
}
