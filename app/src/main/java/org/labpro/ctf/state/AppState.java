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

    public String getCurrentTheme() {
        return this.currentTheme;
    }

    public void setCurrentTheme(String theme) {
        this.currentTheme = theme;
    }

    public List<AppPlugin> getLoadedPlugins() {
        return this.loadedPlugins;
    }

    public void addPlugin(AppPlugin plugin) {
        this.loadedPlugins.add(plugin);
    }

    public static void reset() {
        instance = null;
    }
}
