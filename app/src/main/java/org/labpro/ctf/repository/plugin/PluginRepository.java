package org.labpro.ctf.repository.plugin;

/** ONLY FOR TESTING */
public interface PluginRepository {
    /** Example: return the current logged-in username */
    String getCurrentUser();

    /** Example: plugins can request a configuration value by key */
    String getConfigValue(String key);

    /** Example: log something for auditing */
    void logAction(String pluginName, String actionDescription);
}
