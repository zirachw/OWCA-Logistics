package org.labpro.ctf.state;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    /** Add plugin to both runtime and persistence */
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
            System.out.println("Plugin persisted: " + plugin.getPluginName());
        }
    }

    /** Legacy method for backward compatibility */
    public void addPlugin(AppPlugin plugin) {
        this.loadedPlugins.add(plugin);
        // Note: Plugin ini tidak akan persisten karena tidak ada jarPath
    }

    public void removePlugin(String pluginName) {
        System.out.println("DEBUG AppState: Removing plugin: " + pluginName);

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

        String jarPath = persistedPluginJarPaths.remove(pluginName);
        if (jarPath != null) {
            System.out.println("DEBUG AppState: Removed JAR path: " + jarPath);
        }

        System.out.println("DEBUG AppState: Plugin removal completed for: " + pluginName);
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
