package org.labpro.ctf.gui.controllers;

import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Separator;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;
import org.labpro.ctf.gui.components.ClockWidget;
import org.labpro.ctf.plugins.AppPlugin;
import org.labpro.ctf.state.AppState;

public class MainController {
    @FXML private VBox sidebar;
    @FXML private Button toggleButton;
    @FXML private Button btnCourier;
    @FXML private Button btnParcel;
    @FXML private Button btnShipment;
    @FXML private Button btnSettings;
    @FXML private Button btnLogout;
    @FXML private StackPane contentArea;

    private boolean isExpanded = true;
    private static final double EXPANDED_WIDTH = 200;
    private static final double COLLAPSED_WIDTH = 60;

    private ScreenController screenController;
    private ClockWidget clockWidget;

    private static final String ICON_EXPANDED = "mdi2b-backburger";
    private static final String ICON_COLLAPSED = "mdi2f-forwardburger";

    private AppState appState;

    @FXML
    private void initialize() throws Exception {
        // Initialize AppState
        appState = AppState.getInstance();

        sidebar.setPrefWidth(EXPANDED_WIDTH);
        screenController = new ScreenController(contentArea);

        // Set minimum sizes to ensure scroll bars appear when needed
        setupScrollBehavior();

        // Initialize clock widget
        initializeClockWidget();

        loadBuiltInPages();
        loadPluginPagesAtStartup();

        // Set default screen based on user role
        if (appState.isAdmin()) {
            screenController.setScreen("shipment");
        } else {
            screenController.setScreen("courierDashboard");
        }
    }

    /** clock widget initialization */
    private void initializeClockWidget() {
        clockWidget = new ClockWidget();

        int insertIndex = findClockInsertPosition();

        if (insertIndex >= 0) {
            sidebar.getChildren().add(insertIndex, clockWidget);
        }
    }

    private int findClockInsertPosition() {
        return 1;
    }

    private void setupScrollBehavior() {
        // Set minimum sizes for the sidebar and content area
        sidebar.setMinWidth(COLLAPSED_WIDTH);
        contentArea.setMinWidth(300); // Minimum width for content area
        contentArea.setMinHeight(400); // Minimum height for content area

        // Ensure the BorderPane has minimum dimensions
        if (sidebar.getParent() != null && sidebar.getParent().getParent() != null) {
            Node borderPane = sidebar.getParent().getParent();
            if (borderPane instanceof javafx.scene.layout.BorderPane) {
                ((javafx.scene.layout.BorderPane) borderPane).setMinWidth(COLLAPSED_WIDTH + 300);
                ((javafx.scene.layout.BorderPane) borderPane).setMinHeight(400);
            }
        }
    }

    private void loadBuiltInPages() throws Exception {
        try {
            // ─ Courier Dashboard page ─
            FXMLLoader courierDashboardLoader =
                    new FXMLLoader(getClass().getResource("/fxml/courierDashboard.fxml"));
            Parent courierDashboardRoot = courierDashboardLoader.load();
            CourierController courierDashboardCtrl = courierDashboardLoader.getController();
            courierDashboardCtrl.setParentController(this);
            screenController.addScreen("courierDashboard", courierDashboardRoot);

            // ─ Courier page ─
            FXMLLoader courierLoader = new FXMLLoader(getClass().getResource("/fxml/courier.fxml"));
            Parent courierRoot = courierLoader.load();
            CourierController courierCtrl = courierLoader.getController();
            courierCtrl.setParentController(this);
            screenController.addScreen("courier", courierRoot);

            // ─ Parcel page ─
            FXMLLoader parcelLoader = new FXMLLoader(getClass().getResource("/fxml/parcel.fxml"));
            Parent parcelRoot = parcelLoader.load();
            ParcelController parcelCtrl = parcelLoader.getController();
            parcelCtrl.setParentController(this);
            screenController.addScreen("parcel", parcelRoot);

            // ─ Shipment page ─
            FXMLLoader shipmentLoader =
                    new FXMLLoader(getClass().getResource("/fxml/shipment.fxml"));
            Parent shipmentRoot = shipmentLoader.load();
            ShipmentController shipmentCtrl = shipmentLoader.getController();
            shipmentCtrl.setParentController(this);
            screenController.addScreen("shipment", shipmentRoot);

            // ─ Settings page ─
            FXMLLoader settingsLoader =
                    new FXMLLoader(getClass().getResource("/fxml/settings.fxml"));
            Parent settingsRoot = settingsLoader.load();
            SettingsController settingsCtrl = settingsLoader.getController();
            settingsCtrl.setParentController(this);
            screenController.addScreen("settings", settingsRoot);

        } catch (IOException e) {
            throw new Exception(
                    "[Loading Error] - Failed to load built-in pages: " + e.getMessage());
        }
    }

    private void loadPluginPagesAtStartup() {
        // Load any plugins that were previously loaded and saved
        if (appState != null && appState.getLoadedPlugins() != null) {
            for (AppPlugin plugin : appState.getLoadedPlugins()) {
                try {
                    registerPluginInstance(plugin);
                } catch (Exception e) {
                    System.err.println("Failed to load plugin at startup: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }
    }

    public void registerPluginInstance(AppPlugin plugin) throws Exception {
        String pluginName = plugin.getPluginName();

        plugin.setState(appState);

        // Now get the plugin's view
        Node pluginView = plugin.getView();
        if (pluginName == null || pluginView == null) {
            throw new Exception("Plugin " + plugin + " returned null name or view; skipping.");
        }

        // Register it with the ScreenController
        screenController.addScreen(pluginName, pluginView);

        // Create & insert the sidebar Button
        Button pluginButton = createPluginButton(pluginName, plugin);

        // Add separator if this is the first plugin
        ensurePluginSeparatorExists();

        // Add the button to sidebar
        sidebar.getChildren().add(pluginButton);
    }

    /**
     * Unregisters a plugin from the UI
     *
     * @param pluginName The name of the plugin to unregister
     */
    public void unregisterPlugin(String pluginName) {
        // Remove from screen controller
        screenController.removeScreen(pluginName);

        // Remove button from sidebar
        Button pluginButton = findPluginButton(pluginName);
        if (pluginButton != null) {
            sidebar.getChildren().remove(pluginButton);
        }

        // Remove separator if no plugins remain
        removePluginSeparatorIfNeeded();

        // If the removed plugin was currently displayed, switch to default screen
        if (screenController.getCurrentScreen() != null
                && screenController.getCurrentScreen().equals(pluginName)) {
            if (appState.isAdmin()) {
                screenController.setScreen("shipment");
            } else {
                screenController.setScreen("courierDashboard");
            }
        }
    }

    /** Creates a button for a plugin */
    private Button createPluginButton(String pluginName, AppPlugin plugin) {
        Button pluginButton = new Button(isExpanded ? pluginName : "");
        pluginButton.setId(pluginName);
        pluginButton.setMaxWidth(Double.MAX_VALUE);
        pluginButton.getStyleClass().add("nav-btn");

        Node icon = plugin.getIcon();
        if (icon != null) {
            pluginButton.setGraphic(icon);
            pluginButton.setContentDisplay(ContentDisplay.LEFT);
        }

        pluginButton.setOnAction(evt -> screenController.setScreen(pluginName));

        return pluginButton;
    }

    /** Finds a plugin button by plugin name */
    private Button findPluginButton(String pluginName) {
        return sidebar.getChildren().stream()
                .filter(node -> node instanceof Button)
                .map(node -> (Button) node)
                .filter(button -> pluginName.equals(button.getId()))
                .findFirst()
                .orElse(null);
    }

    /** Ensures the plugin separator exists */
    private void ensurePluginSeparatorExists() {
        if (sidebar.lookup("#plugin-separator") == null) {
            Separator sep = new Separator();
            sep.setId("plugin-separator");
            sidebar.getChildren().add(sep);
        }
    }

    /** Removes the plugin separator if no plugin buttons remain */
    private void removePluginSeparatorIfNeeded() {
        boolean hasPluginButtons =
                sidebar.getChildren().stream()
                        .filter(node -> node instanceof Button)
                        .map(node -> (Button) node)
                        .anyMatch(button -> !isBuiltInButton(button));

        if (!hasPluginButtons) {
            Node separator = sidebar.lookup("#plugin-separator");
            if (separator != null) {
                sidebar.getChildren().remove(separator);
            }
        }
    }

    /** Checks if a button is a built-in button */
    private boolean isBuiltInButton(Button button) {
        return List.of(btnCourier, btnParcel, btnShipment, btnSettings, btnLogout, toggleButton)
                .contains(button);
    }

    @FXML
    private void handleToggle() {
        FontIcon icon = (FontIcon) toggleButton.getGraphic();

        if (isExpanded) {
            // Collapse
            sidebar.setPrefWidth(COLLAPSED_WIDTH);
            sidebar.getStyleClass().setAll("sidebar-collapsed");

            // Update clock widget for collapsed mode
            if (clockWidget != null) {
                clockWidget.setCollapsedMode(true);
            }

            // Hide all texts
            Stream.of(btnCourier, btnParcel, btnShipment, btnSettings, btnLogout)
                    .forEach(b -> b.setText(""));

            // Hide plugin button texts
            sidebar.getChildren().stream()
                    .filter(n -> n instanceof Button && n != toggleButton)
                    .map(n -> (Button) n)
                    .forEach(
                            b -> {
                                if (!isBuiltInButton(b)) {
                                    b.setText("");
                                }
                            });

            // Swap to collapsed icon
            icon.setIconLiteral(ICON_COLLAPSED);

            isExpanded = false;
        } else {
            // Expand
            sidebar.setPrefWidth(EXPANDED_WIDTH);
            sidebar.getStyleClass().setAll("sidebar-expanded");

            // Update clock widget for expanded mode
            if (clockWidget != null) {
                clockWidget.setCollapsedMode(false);
            }

            // Restore built-ins
            btnCourier.setText("Courier");
            btnParcel.setText("Parcel");
            btnShipment.setText("Shipment");
            btnSettings.setText("Settings");
            btnLogout.setText("Logout");

            // Restore plugin buttons by fx:id
            sidebar.getChildren().stream()
                    .filter(n -> n instanceof Button && n != toggleButton)
                    .map(n -> (Button) n)
                    .forEach(
                            b -> {
                                if (!isBuiltInButton(b)) {
                                    b.setText(b.getId());
                                }
                            });

            // Swap to expanded icon
            icon.setIconLiteral(ICON_EXPANDED);

            isExpanded = true;
        }
    }

    // Built-in navigation handlers (unchanged)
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
    private void showSettings() {
        screenController.setScreen("settings");
    }

    @FXML
    private void handleLogout() throws Exception {
        try {
            // Cleanup clock widget before logging out
            if (clockWidget != null) {
                clockWidget.cleanup();
            }

            Parent loginRoot = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
            sidebar.getScene().setRoot(loginRoot);
        } catch (IOException e) {
            throw new Exception("[Logout Error] - Failed to load login view: " + e.getMessage());
        }
    }

    public void cleanup() {
        if (clockWidget != null) {
            clockWidget.cleanup();
        }
    }
}
