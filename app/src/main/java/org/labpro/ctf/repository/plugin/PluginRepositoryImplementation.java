package org.labpro.ctf.repository.plugin;

/**
 * A basic implementation of PluginRepository. Replace the bodies with real code (database queries,
 * config lookups, etc.).
 */
public class PluginRepositoryImplementation implements PluginRepository {
    @Override
    public String getCurrentUser() {
        // For example, read from your session state
        return "admin";
    }

    @Override
    public String getConfigValue(String key) {
        // For example, look up a property file or in-memory map
        return System.getProperty(key, "");
    }

    @Override
    public void logAction(String pluginName, String actionDescription) {
        System.out.println("Plugin [" + pluginName + "] action: " + actionDescription);
    }
}
