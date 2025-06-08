package org.labpro.ctf.gui.controllers;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Stream;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.kordamp.ikonli.javafx.FontIcon;
import org.labpro.ctf.gui.components.ClockWidget;
import org.labpro.ctf.gui.components.NotificationPopup;
import org.labpro.ctf.gui.components.NotificationPopup.NotificationType;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.plugins.AppPlugin;
import org.labpro.ctf.state.AppState;

public class MainController {
    @FXML private VBox sidebar;
    @FXML private Button toggleButton;
    @FXML private Button btnCourier;
    @FXML private Button btnParcel;
    @FXML private Button btnShipment;
    @FXML private Button btnCourierDashboard;
    @FXML private Button btnSettings;
    @FXML private StackPane contentArea;

    // Profile section elements
    @FXML private VBox profileSection;
    @FXML private MenuButton profileMenuButton;
    @FXML private HBox profileContent;
    @FXML private ImageView profileImage;
    @FXML private VBox profileText;
    @FXML private Label profileName;
    @FXML private Label profileRole;
    @FXML private MenuItem logoutMenuItem;

    private NotificationPopup notificationPopup;
    private ScreenController screenController;
    private ClockWidget clockWidget;
    private AppState appState;
    private boolean isExpanded = true;

    private static final double EXPANDED_WIDTH = 200;
    private static final double COLLAPSED_WIDTH = 60;
    private static final String ICON_EXPANDED = "mdi2b-backburger";
    private static final String ICON_COLLAPSED = "mdi2f-forwardburger";

    @FXML
    private void initialize() {
        appState = AppState.getInstance();
        notificationPopup = new NotificationPopup(contentArea);
        sidebar.setPrefWidth(EXPANDED_WIDTH);

        screenController = new ScreenController(contentArea);
        setupScrollBehavior();
        initializeProfile();
        initializeClockWidget();
        loadBuiltInPages();
        loadPluginPagesAtStartup();
        loadPluginsFromSettingsOnStartup();

        // show/hide nav buttons per role
        boolean isAdmin = appState.isAdmin();
        btnCourier.setVisible(isAdmin);
        btnCourier.setManaged(isAdmin);
        btnParcel.setVisible(isAdmin);
        btnParcel.setManaged(isAdmin);
        btnShipment.setVisible(isAdmin);
        btnShipment.setManaged(isAdmin);

        btnCourierDashboard.setVisible(!isAdmin);
        btnCourierDashboard.setManaged(!isAdmin);

        // pick initial screen
        if (isAdmin) {
            screenController.setScreen("shipment");
        } else {
            screenController.setScreen("courierDashboard");
            Courier curUser = (Courier) appState.getCurrentUser();

            try {
                if (curUser.isEnableNotification()) {
                    showNotification("Pengiriman baru ditugaskan!", NotificationType.INFO);
                    curUser.disableNotification();
                    appState.getUserService().updateUser(curUser);
                }
            } catch (Exception e) {
                showNotification(
                        "Failed to update notification status: " + e.getMessage(),
                        NotificationType.ERROR);
            }
        }

        // Debug: Print current user info
        if (appState.getCurrentUser() != null) {
            System.out.println("Current user: " + appState.getCurrentUser().getName());
            System.out.println("User type: " + appState.getCurrentUser().getUserType());
            System.out.println(
                    "Profile path: " + appState.getCurrentUser().getProfilePicturePath());
        } else {
            System.out.println("No current user set");
        }
    }

    private void initializeProfile() {
        // Set profile information from current user
        if (appState.getCurrentUser() != null) {
            String userName = appState.getCurrentUser().getName();
            String userRole = appState.isAdmin() ? "Administrator" : "Courier";

            profileName.setText(userName != null ? userName : "Unknown User");
            profileRole.setText(userRole);

            System.out.println("Setting profile: " + userName + " - " + userRole);
        } else {
            profileName.setText("Guest User");
            profileRole.setText("Not Logged In");
            System.out.println("No user found, setting default profile");
        }

        // Load profile image using similar method to CourierController
        loadProfileImage();

        // Make profile image circular and set properties
        profileImage.setPreserveRatio(true);
        profileImage.setSmooth(true);
        profileImage.setStyle("-fx-background-radius: 24px;");

        // Create circular clip
        javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle();
        clip.centerXProperty().bind(profileImage.fitWidthProperty().divide(2));
        clip.centerYProperty().bind(profileImage.fitHeightProperty().divide(2));
        clip.radiusProperty().bind(profileImage.fitWidthProperty().divide(2));
        profileImage.setClip(clip);
    }

    private void loadProfileImage() {
        final double IMAGE_SIZE = 40;
        Image img = null;

        try {
            // Try loading from user's profile picture path
            if (appState.getCurrentUser() != null
                    && appState.getCurrentUser().getProfilePicturePath() != null) {

                java.nio.file.Path path = appState.getCurrentUser().getProfilePicturePath();

                if (java.nio.file.Files.exists(path)) {
                    img = new Image(path.toUri().toString(), IMAGE_SIZE, IMAGE_SIZE, true, true);
                } else {
                    throw new java.io.FileNotFoundException("File not found: " + path);
                }
            } else {
                throw new java.io.FileNotFoundException("No profile picture path set");
            }
        } catch (Exception e) {
            // Fallback to bundled default image
            try {
                InputStream is = getClass().getResourceAsStream("/images/default-profile.jpg");
                if (is != null) {
                    img = new Image(is, IMAGE_SIZE, IMAGE_SIZE, true, true);
                } else {
                    // Create a simple colored background as final fallback
                    img = createDefaultAvatarImage();
                }
            } catch (Exception ex) {
                System.err.println("Failed to load default profile image: " + ex.getMessage());
                img = createDefaultAvatarImage();
            }
        }

        profileImage.setImage(img);
    }

    private Image createDefaultAvatarImage() {
        // Create a simple colored rectangle as fallback
        Canvas canvas = new Canvas(40, 40);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Set a nice background color
        gc.setFill(Color.web("#007ACC"));
        gc.fillOval(0, 0, 40, 40);

        // Add user initials if available
        if (appState.getCurrentUser() != null && appState.getCurrentUser().getName() != null) {
            String name = appState.getCurrentUser().getName();
            String initials = getInitials(name);

            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText(initials, 20, 26);
        }

        // Convert canvas to image
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        return canvas.snapshot(params, null);
    }

    private String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "U";
        }

        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        } else {
            return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1))
                    .toUpperCase();
        }
    }

    /** clock widget initialization */
    private void initializeClockWidget() {
        clockWidget = new ClockWidget();
        // Insert clock after settings button (last item before spacing ends)
        int settingsIndex = sidebar.getChildren().indexOf(btnSettings);
        sidebar.getChildren().add(settingsIndex + 1, clockWidget);
    }

    private void setupScrollBehavior() {
        sidebar.setMinWidth(COLLAPSED_WIDTH);
        contentArea.setMinWidth(900);
        contentArea.setMinHeight(400);
        Node bp = sidebar.getParent() != null ? sidebar.getParent().getParent() : null;
        if (bp instanceof javafx.scene.layout.BorderPane) {
            ((javafx.scene.layout.BorderPane) bp).setMinWidth(COLLAPSED_WIDTH + 900);
            ((javafx.scene.layout.BorderPane) bp).setMinHeight(400);
        }
    }

    private void loadBuiltInPages() {
        try {
            if (!appState.isAdmin()) {
                FXMLLoader dash =
                        new FXMLLoader(getClass().getResource("/fxml/courierDashboard.fxml"));
                Parent root = dash.load();
                dash.<CourierDashboard>getController().setParentController(this);
                screenController.addScreen("courierDashboard", root);
            } else {
                // Courier
                FXMLLoader c = new FXMLLoader(getClass().getResource("/fxml/courier.fxml"));
                Parent p = c.load();
                c.<CourierController>getController().setParentController(this);
                screenController.addScreen("courier", p);

                // Parcel
                FXMLLoader pl = new FXMLLoader(getClass().getResource("/fxml/parcel.fxml"));
                Parent pr = pl.load();
                pl.<ParcelController>getController().setParentController(this);
                screenController.addScreen("parcel", pr);

                // Shipment
                FXMLLoader sh = new FXMLLoader(getClass().getResource("/fxml/shipment.fxml"));
                Parent sr = sh.load();
                sh.<ShipmentController>getController().setParentController(this);
                screenController.addScreen("shipment", sr);
            }

            // Settings always
            FXMLLoader st = new FXMLLoader(getClass().getResource("/fxml/settings.fxml"));
            Parent sr = st.load();
            st.<SettingsController>getController().setParentController(this);
            screenController.addScreen("settings", sr);

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to load FXML: " + e.getMessage());
        }
    }

    private void loadPluginPagesAtStartup() {
        // existing or stub
    }

    public void registerPluginInstance(AppPlugin plugin) {
        // Register plugin with screen controller
        if (plugin != null) {
            try {
                plugin.setState(appState);
                Node pluginView = plugin.getView();
                screenController.addScreen(plugin.getPluginName(), pluginView);

                // Add plugin button to sidebar
                addPluginButton(plugin);
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException(
                        "Failed to register plugin: " + plugin.getPluginName(), e);
            }
        }
    }

    private void addPluginButton(AppPlugin plugin) {
        Button pluginButton = new Button();
        pluginButton.setText(isExpanded ? plugin.getPluginName() : "");
        pluginButton.setId(plugin.getPluginName());
        pluginButton.getStyleClass().add("nav-btn");

        // Set icon if available
        Node icon = plugin.getIcon();
        if (icon != null) {
            pluginButton.setGraphic(icon);
        } else {
            // Default plugin icon
            FontIcon defaultIcon = new FontIcon("mdi2p-puzzle");
            defaultIcon.setIconSize(32);
            pluginButton.setGraphic(defaultIcon);
        }

        // Set click handler
        pluginButton.setOnAction(e -> screenController.setScreen(plugin.getPluginName()));

        // Insert before settings button
        int settingsIndex = sidebar.getChildren().indexOf(btnSettings);
        sidebar.getChildren().add(settingsIndex, pluginButton);
    }

    public void unregisterPlugin(String pluginName) {
        // Remove plugin button from sidebar
        sidebar.getChildren()
                .removeIf(
                        node -> {
                            if (node instanceof Button) {
                                Button button = (Button) node;
                                // Check if this is a plugin button by comparing ID or text
                                return pluginName.equals(button.getId())
                                        || (button.getText() != null
                                                && pluginName.equals(button.getText()));
                            }
                            return false;
                        });

        // Remove plugin screen
        screenController.removeScreen(pluginName);

        // If we removed the currently displayed screen, switch to default
        if (pluginName.equals(screenController.getCurrentScreen())) {
            if (appState.isAdmin()) {
                screenController.setScreen("shipment");
            } else {
                screenController.setScreen("courierDashboard");
            }
        }
    }

    @FXML
    private void handleToggle() {
        FontIcon icon = (FontIcon) toggleButton.getGraphic();
        if (isExpanded) {
            sidebar.setPrefWidth(COLLAPSED_WIDTH);
            sidebar.getStyleClass().setAll("sidebar-collapsed");
            clockWidget.setCollapsedMode(true);

            // Hide profile text by setting managed to false
            profileText.setVisible(false);
            profileText.setManaged(false);

            // Position profile to float in center of sidebar
            profileSection.setAlignment(javafx.geometry.Pos.CENTER);
            profileMenuButton.setAlignment(javafx.geometry.Pos.CENTER);

            // Move profile section to a fixed position in collapsed sidebar
            profileSection.setTranslateX(0);
            profileSection.setTranslateY(0);

            // hide text for all nav buttons
            Stream.of(btnCourier, btnParcel, btnShipment, btnCourierDashboard, btnSettings)
                    .forEach(b -> b.setText(""));

            // Hide text for plugin buttons
            sidebar.getChildren().stream()
                    .filter(n -> n instanceof Button && n != toggleButton)
                    .map(n -> (Button) n)
                    .forEach(
                            b -> {
                                if (!List.of(
                                                btnCourier,
                                                btnParcel,
                                                btnShipment,
                                                btnCourierDashboard,
                                                btnSettings)
                                        .contains(b)) {
                                    b.setText("");
                                }
                            });

            icon.setIconLiteral(ICON_COLLAPSED);
            isExpanded = false;

        } else {
            sidebar.setPrefWidth(EXPANDED_WIDTH);
            sidebar.getStyleClass().setAll("sidebar-expanded");
            clockWidget.setCollapsedMode(false);

            // Show profile text by setting managed to true
            profileText.setVisible(true);
            profileText.setManaged(true);

            // Reset profile section positioning for expanded mode
            profileSection.setAlignment(javafx.geometry.Pos.CENTER);
            profileMenuButton.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            profileSection.setTranslateX(0);
            profileSection.setTranslateY(0);

            btnCourier.setText("Courier");
            btnParcel.setText("Parcel");
            btnShipment.setText("Shipment");
            btnCourierDashboard.setText("Dashboard");
            btnSettings.setText("Settings");

            // restore plugin buttons text
            sidebar.getChildren().stream()
                    .filter(n -> n instanceof Button && n != toggleButton)
                    .map(n -> (Button) n)
                    .forEach(
                            b -> {
                                if (!List.of(
                                                btnCourier,
                                                btnParcel,
                                                btnShipment,
                                                btnCourierDashboard,
                                                btnSettings)
                                        .contains(b)) {
                                    b.setText(b.getId());
                                }
                            });

            icon.setIconLiteral(ICON_EXPANDED);
            isExpanded = true;
        }
    }

    // Built-in nav handlers
    @FXML
    private void showCourier() {
        screenController.setScreen("courier");
    }

    @FXML
    private void showParcel() {
        screenController.setScreen("parcel");
    }

    @FXML
    private void showShipment() {
        screenController.setScreen("shipment");
    }

    @FXML
    private void showCourierDashboard() {
        screenController.setScreen("courierDashboard");
    }

    @FXML
    private void showSettings() {
        screenController.setScreen("settings");
    }

    @FXML
    private void handleLogout() {
        try {
            if (clockWidget != null) clockWidget.cleanup();

            // Clear app state
            appState.setCurrentUser(null);
            appState.setAuthenticated(false);

            Parent login = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
            sidebar.getScene().setRoot(login);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void cleanup() {
        if (clockWidget != null) clockWidget.cleanup();
    }

    public void showNotification(String message, NotificationType type) {
        notificationPopup.show(message, type);
    }

    /** Method to refresh profile when user data changes */
    public void refreshProfile() {
        initializeProfile();
    }

    /** Method to update profile display with new user data */
    public void updateProfileDisplay() {
        if (appState.getCurrentUser() != null) {
            String userName = appState.getCurrentUser().getName();
            String userRole = appState.isAdmin() ? "Administrator" : "Courier";

            profileName.setText(userName != null ? userName : "Unknown User");
            profileRole.setText(userRole);
            loadProfileImage();
        }
    }

    /** Load persisted plugins from settings on app startup */
    private void loadPluginsFromSettingsOnStartup() {
        appState.loadPluginsFromSettings();

        for (AppPlugin plugin : appState.getLoadedPlugins()) {
            try {
                registerPluginInstance(plugin);
            } catch (Exception e) {
                System.err.println(
                        "Failed to register plugin on startup: "
                                + plugin.getPluginName()
                                + " - "
                                + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
