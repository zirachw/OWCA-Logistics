package org.labpro.ctf.state;

import java.util.ArrayList;
import java.util.List;
import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.Shipment;
import org.labpro.ctf.model.user.Admin;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.model.user.User;
import org.labpro.ctf.plugins.AppPlugin;
import org.labpro.ctf.repository.ParcelRepository;
import org.labpro.ctf.repository.PluginRepository;
import org.labpro.ctf.repository.ShipmentRepository;
import org.labpro.ctf.repository.UserRepository;

/** Singleton class that manages application state and repositories. */
public class AppState {

    // Singleton instance
    private static AppState instance;

    // Repositories
    private ShipmentRepository shipmentRepository;
    private UserRepository userRepository;
    private ParcelRepository parcelRepository;
    private PluginRepository pluginRepository;

    // Application state
    private User currentUser;
    private String currentTheme = "light";
    private boolean authenticated = false;

    // Loaded plugins
    private List<AppPlugin> loadedPlugins = new ArrayList<>();

    private AppState() {
        // Private constructor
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
            DataStoreAdapter<Parcel> parcelAdapter) {

        this.userRepository = new UserRepository(userAdapter);
        this.parcelRepository = new ParcelRepository(parcelAdapter);
        this.shipmentRepository = new ShipmentRepository(shipmentAdapter, parcelRepository);

        // Set up cross-references between repositories
        this.shipmentRepository.setParcelRepository(this.parcelRepository);
        this.userRepository.setShipmentRepository(this.shipmentRepository);
        this.parcelRepository.setShipmentRepository(this.shipmentRepository);
    }

    // Getters for repositories
    public ShipmentRepository getShipmentRepository() {
        return shipmentRepository;
    }

    public UserRepository getUserRepository() {
        return userRepository;
    }

    public ParcelRepository getParcelRepository() {
        return parcelRepository;
    }

    public PluginRepository getPluginRepository() {
        return pluginRepository;
    }

    public void setPluginRepository(PluginRepository pluginRepository) {
        this.pluginRepository = pluginRepository;
    }

    // User role checks
    public boolean isAdmin() {
        return authenticated && currentUser instanceof Admin;
    }

    public boolean isCourier() {
        return authenticated && currentUser instanceof Courier;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        this.authenticated = (user != null);
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public void setAuthenticated(boolean authenticated) {
        this.authenticated = authenticated;
    }

    public String getCurrentTheme() {
        return currentTheme;
    }

    public void setCurrentTheme(String theme) {
        this.currentTheme = theme;
    }

    public List<AppPlugin> getLoadedPlugins() {
        return loadedPlugins;
    }

    public void addPlugin(AppPlugin plugin) {
        loadedPlugins.add(plugin);
        if (pluginRepository != null) {
            plugin.setRepository(pluginRepository);
        }
    }

    public static void reset() {
        instance = null;
    }
}
