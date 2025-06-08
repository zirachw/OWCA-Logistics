package org.labpro.ctf.state;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.Shipment;
import org.labpro.ctf.model.user.Admin;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.model.user.User;
import org.labpro.ctf.plugins.AppPlugin;
import org.labpro.ctf.repository.ParcelRepository;
import org.labpro.ctf.repository.ShipmentRepository;
import org.labpro.ctf.repository.UserRepository;
import org.labpro.ctf.services.AuthService;
import org.labpro.ctf.services.CourierService;
import org.labpro.ctf.services.ParcelService;
import org.labpro.ctf.services.ShipmentService;
import org.labpro.ctf.services.UserService;

/** Singleton class that manages application state and repositories. */
public class AppState {

    // Singleton instance
    private static AppState instance;

    private UserService userService;
    private AuthService authService;
    private ParcelService parcelService;
    private ShipmentService shipmentService;
    private CourierService courierService;

    // Application state
    private User currentUser;
    private boolean authenticated = false;
    private Settings userSettings;
    private String currentTheme;

    // Plugin persistence - simple in-memory storage
    private static List<AppPlugin> persistedPlugins = new ArrayList<>();
    private static Map<String, String> persistedPluginJarPaths = new HashMap<>();

    // Current loaded plugins (runtime)
    private List<AppPlugin> loadedPlugins = new ArrayList<>();

    private AppState() {
        try {
            userSettings = Settings.load();
            this.currentTheme = userSettings.getCurrentTheme();
            System.out.println("Loaded settings - Theme: " + this.currentTheme);
        } catch (Exception e) {
            System.err.println("Failed to load settings: " + e.getMessage());
            userSettings = new Settings();
            this.currentTheme = userSettings.getCurrentTheme();
        }
    }

    public static synchronized AppState getInstance() {
        if (instance == null) {
            instance = new AppState();
        }
        return instance;
    }

    /** Initialize repositories with provided adapters */
    public void initializeRepositories(
            DataStoreAdapter<Shipment> shipmentAdapter,
            DataStoreAdapter<User> userAdapter,
            DataStoreAdapter<Parcel> parcelAdapter)
            throws Exception {

        UserRepository userRepo = new UserRepository(userAdapter);
        ParcelRepository parcelRepo = new ParcelRepository(parcelAdapter);
        ShipmentRepository shipmentRepo = new ShipmentRepository(shipmentAdapter, parcelRepo);

        shipmentRepo.setParcelRepository(parcelRepo);

        this.userService = new UserService(userRepo);
        this.authService = new AuthService(userService);
        this.shipmentService = new ShipmentService(shipmentRepo, parcelRepo);
        this.parcelService = new ParcelService(parcelRepo, shipmentRepo);
        this.courierService = new CourierService(userRepo, shipmentRepo);
    }

    // Getters for repositories
    public ShipmentService getShipmentService() {
        return this.shipmentService;
    }

    public UserService getUserService() {
        return this.userService;
    }

    public ParcelService getParcelService() {
        return this.parcelService;
    }

    public AuthService getAuthService() {
        return this.authService;
    }

    public CourierService getCourierService() {
        return this.courierService;
    }

    // User role checks
    public boolean isAdmin() {
        return this.authenticated && this.currentUser instanceof Admin;
    }

    public boolean isCourier() {
        return this.authenticated && this.currentUser instanceof Courier;
    }

    public User getCurrentUser() {
        return this.currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        this.authenticated = (user != null);
    }

    public boolean isAuthenticated() {
        return this.authenticated;
    }

    public void setAuthenticated(boolean authenticated) {
        this.authenticated = authenticated;
    }

    // ===== PLUGIN MANAGEMENT =====

    /** Get currently loaded plugins (runtime) */
    public List<AppPlugin> getLoadedPlugins() {
        return this.loadedPlugins;
    }

    /** Add plugin to both runtime and settings persistence */
    public void addPlugin(AppPlugin plugin, String jarPath) {
        // Add to runtime
        this.loadedPlugins.add(plugin);

        // Add to persistence (static variables survive logout)
        boolean alreadyPersisted =
                persistedPlugins.stream()
                        .anyMatch(p -> p.getPluginName().equals(plugin.getPluginName()));

        if (!alreadyPersisted) {
            persistedPlugins.add(plugin);
            persistedPluginJarPaths.put(plugin.getPluginName(), jarPath);

            // Save to settings JSON
            savePluginToSettings(jarPath);

            System.out.println("Plugin persisted: " + plugin.getPluginName());
        }
    }

    /** Save plugin path to settings JSON */
    private void savePluginToSettings(String jarPath) {
        if (userSettings != null) {
            List<String> currentPaths = new ArrayList<>(userSettings.getLoadedPluginPaths());

            // Convert absolute path to relative path
            String relativePath = convertToRelativePath(jarPath);

            if (!currentPaths.contains(relativePath)) {
                currentPaths.add(relativePath);
                userSettings.setLoadedPluginPaths(currentPaths);
                try {
                    userSettings.save();
                } catch (Exception e) {
                    System.err.println("Failed to save plugin path to settings: " + e.getMessage());
                }
            }
        }
    }

    /** Convert absolute path to relative path from project root */
    private String convertToRelativePath(String absolutePath) {
        try {
            // Get current working directory (project root)
            Path currentDir = Paths.get(System.getProperty("user.dir"));
            Path absolutePathObj = Paths.get(absolutePath);

            // Convert to relative path
            Path relativePath = currentDir.relativize(absolutePathObj);
            return relativePath.toString();
        } catch (Exception e) {
            // If conversion fails, return original path
            System.err.println("Failed to convert to relative path: " + e.getMessage());
            return absolutePath;
        }
    }

    public void removePlugin(String pluginName) {
        System.out.println("DEBUG AppState: Removing plugin: " + pluginName);

        // Get JAR path before removal
        String jarPath = persistedPluginJarPaths.get(pluginName);

        // Remove from runtime
        int runtimeCountBefore = loadedPlugins.size();
        loadedPlugins.removeIf(
                plugin -> {
                    boolean matches = pluginName.equals(plugin.getPluginName());
                    if (matches) {
                        System.out.println(
                                "DEBUG AppState: Removed from runtime: " + plugin.getPluginName());
                    }
                    return matches;
                });
        int runtimeCountAfter = loadedPlugins.size();
        System.out.println(
                "DEBUG AppState: Runtime plugins before: "
                        + runtimeCountBefore
                        + ", after: "
                        + runtimeCountAfter);

        // Remove from persistence
        int persistenceCountBefore = persistedPlugins.size();
        persistedPlugins.removeIf(
                plugin -> {
                    boolean matches = pluginName.equals(plugin.getPluginName());
                    if (matches) {
                        System.out.println(
                                "DEBUG AppState: Removed from persistence: "
                                        + plugin.getPluginName());
                    }
                    return matches;
                });
        int persistenceCountAfter = persistedPlugins.size();
        System.out.println(
                "DEBUG AppState: Persistence plugins before: "
                        + persistenceCountBefore
                        + ", after: "
                        + persistenceCountAfter);

        persistedPluginJarPaths.remove(pluginName);
        if (jarPath != null) {
            // Remove from settings JSON
            removePluginFromSettings(jarPath);
            System.out.println("DEBUG AppState: Removed JAR path: " + jarPath);
        }

        System.out.println("DEBUG AppState: Plugin removal completed for: " + pluginName);
    }

    /** Remove plugin path from settings JSON */
    private void removePluginFromSettings(String jarPath) {
        if (userSettings != null && jarPath != null) {
            List<String> currentPaths = new ArrayList<>(userSettings.getLoadedPluginPaths());
            if (currentPaths.remove(jarPath)) {
                userSettings.setLoadedPluginPaths(currentPaths);
                try {
                    userSettings.save();
                } catch (Exception e) {
                    System.err.println(
                            "Failed to remove plugin path from settings: " + e.getMessage());
                }
            }
        }
    }

    /** Load plugins from settings on app startup */
    public void loadPluginsFromSettings() {
        if (userSettings == null) return;

        List<String> pluginPaths = userSettings.getLoadedPluginPaths();
        if (pluginPaths == null || pluginPaths.isEmpty()) return;

        System.out.println("Loading " + pluginPaths.size() + " plugins from settings...");

        for (String jarPath : pluginPaths) {
            try {
                loadPluginFromJarPath(jarPath);
            } catch (Exception e) {
                System.err.println("Failed to load plugin from " + jarPath + ": " + e.getMessage());
            }
        }
    }

    /** Load a single plugin from JAR path */
    private void loadPluginFromJarPath(String jarPath) throws Exception {
        // Convert relative path to absolute path
        String absolutePath = convertToAbsolutePath(jarPath);

        File jarFile = new File(absolutePath);
        if (!jarFile.exists()) {
            throw new Exception("JAR file not found: " + absolutePath);
        }

        URL jarUrl = jarFile.toURI().toURL();
        URLClassLoader pluginLoader =
                new URLClassLoader(new URL[] {jarUrl}, getClass().getClassLoader());
        ServiceLoader<AppPlugin> loader = ServiceLoader.load(AppPlugin.class, pluginLoader);

        for (AppPlugin plugin : loader) {
            String pluginName = plugin.getPluginName();

            // Check if already loaded
            if (isPluginLoaded(pluginName)) {
                System.out.println("Plugin already loaded: " + pluginName);
                continue;
            }

            // Set app state for plugin
            plugin.setState(this);

            // Add to both runtime and persistence
            this.loadedPlugins.add(plugin);

            boolean alreadyPersisted =
                    persistedPlugins.stream()
                            .anyMatch(p -> p.getPluginName().equals(plugin.getPluginName()));

            if (!alreadyPersisted) {
                persistedPlugins.add(plugin);
                // Store the original relative path, not the converted absolute path
                persistedPluginJarPaths.put(plugin.getPluginName(), jarPath);
            }

            System.out.println("Loaded plugin from settings: " + pluginName);
        }
    }

    /** Convert relative path to absolute path */
    private String convertToAbsolutePath(String relativePath) {
        Path path = Paths.get(relativePath);
        if (path.isAbsolute()) {
            return relativePath; // Already absolute
        }

        // Convert relative to absolute using current working directory
        Path currentDir = Paths.get(System.getProperty("user.dir"));
        return currentDir.resolve(path).toString();
    }

    // ...existing code...

    /** Legacy method for backward compatibility */
    public void addPlugin(AppPlugin plugin) {
        this.loadedPlugins.add(plugin);
        // Note: Plugin ini tidak akan persisten karena tidak ada jarPath
    }

    /** Check if plugin is already loaded in runtime */
    public boolean isPluginLoaded(String pluginName) {
        return loadedPlugins.stream().anyMatch(plugin -> pluginName.equals(plugin.getPluginName()));
    }

    /** Get persisted plugins that should be auto-loaded */
    public List<AppPlugin> getPersistedPlugins() {
        return new ArrayList<>(persistedPlugins);
    }

    /** Get JAR path for a persisted plugin */
    public String getPluginJarPath(String pluginName) {
        return persistedPluginJarPaths.get(pluginName);
    }

    /** Check if plugin is persisted (should survive logout) */
    public boolean isPluginPersisted(String pluginName) {
        return persistedPlugins.stream()
                .anyMatch(plugin -> pluginName.equals(plugin.getPluginName()));
    }

    /** Clear only runtime plugins (for logout) - keep persistence */
    public void clearRuntimePlugins() {
        this.loadedPlugins.clear();
        System.out.println("Runtime plugins cleared, persistence kept");
    }

    /** Restore persisted plugins to runtime (for login) */
    public void restorePersistedPlugins() {
        this.loadedPlugins.clear();
        this.loadedPlugins.addAll(persistedPlugins);
        System.out.println("Restored " + persistedPlugins.size() + " persisted plugins to runtime");
    }

    /** Soft reset - clear user data but keep plugins persisted Used for logout */
    public void softReset() {
        this.currentUser = null;
        this.authenticated = false;
        clearRuntimePlugins(); // Clear runtime plugins only
    }

    /**
     * Hard reset - clear everything including persistence Use with caution - typically only for
     * application shutdown
     */
    public static void reset() {
        // Clear persistence
        persistedPlugins.clear();
        persistedPluginJarPaths.clear();
        // Clear singleton
        instance = null;
    }

    public Settings getUserSettings() {
        return userSettings;
    }

    public void setCurrentTheme(String theme) {
        this.currentTheme = theme;
        if (userSettings != null) {
            userSettings.setCurrentTheme(theme);
            try {
                userSettings.save();
            } catch (Exception e) {
                System.err.println("Failed to save theme setting: " + e.getMessage());
            }
        }
    }
}
