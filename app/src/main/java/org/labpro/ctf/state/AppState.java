package org.labpro.ctf.state;

import java.util.ArrayList;
import java.util.List;
import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.datastore.InMemoryDataStoreAdapter;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.Shipment;
import org.labpro.ctf.model.user.Admin;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.model.user.User;
import org.labpro.ctf.plugins.AppPlugin;
import org.labpro.ctf.repository.ParcelRepository;
import org.labpro.ctf.repository.ShipmentRepository;
import org.labpro.ctf.repository.UserRepository;
import org.labpro.ctf.repository.plugin.PluginRepository;
import org.labpro.ctf.services.AuthService;
import org.labpro.ctf.services.CourierService;
import org.labpro.ctf.services.ParcelService;
import org.labpro.ctf.services.ShipmentService;
import org.labpro.ctf.services.UserService;

/** Singleton class that manages application state and repositories. */
public class AppState {

    // Singleton instance
    private static AppState instance;

    private DataStoreAdapter<User> userAdapter;
    private DataStoreAdapter<Shipment> shipmentAdapter;
    private DataStoreAdapter<Parcel> parcelAdapter;

    private UserRepository userRepo;
    private ParcelRepository parcelRepo;
    private ShipmentRepository shipmentRepo;
    private PluginRepository pluginRepository;

    private UserService userService;
    private AuthService authService;
    private ParcelService parcelService;
    private ShipmentService shipmentService;
    private CourierService courierService;

    private String userFile;
    private String shipmentFile;
    private String parcelFile;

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

        this.userAdapter = new InMemoryDataStoreAdapter<>();
        this.parcelAdapter = new InMemoryDataStoreAdapter<>();
        this.shipmentAdapter = new InMemoryDataStoreAdapter<>();

        this.userRepo = new UserRepository(userAdapter);
        this.parcelRepo = new ParcelRepository(parcelAdapter);
        this.shipmentRepo = new ShipmentRepository(shipmentAdapter, parcelRepo);
        this.shipmentRepo.setParcelRepository(parcelRepo);

        this.userService = new UserService(userRepo);
        this.authService = new AuthService(userService);
        this.parcelService = new ParcelService(parcelRepo, shipmentRepo);
        this.shipmentService = new ShipmentService(shipmentRepo, parcelRepo);
        courierService = new CourierService(userRepo, shipmentRepo);

        this.userRepo.loadAllAsMap();
        this.parcelRepo.loadAllAsMap();
        this.shipmentRepo.loadAllAsMap();
    }

    // Getters for repositories
    public ShipmentService getShipmentService() {
        return shipmentService;
    }

    public UserService getUserService() {
        return userService;
    }

    public ParcelService getParcelService() {
        return parcelService;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public CourierService getCourierService() {
        return courierService;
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
