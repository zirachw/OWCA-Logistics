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
import org.labpro.ctf.gui.components.NotificationPopup;
import org.labpro.ctf.gui.components.NotificationPopup.NotificationType;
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

    private NotificationPopup notificationPopup;

    private boolean isExpanded = true;
    private static final double EXPANDED_WIDTH = 200;
    private static final double COLLAPSED_WIDTH = 60;

    private ScreenController screenController;
    private ClockWidget clockWidget;

    private static final String ICON_EXPANDED = "mdi2b-backburger";
    private static final String ICON_COLLAPSED = "mdi2f-forwardburger";

    private AppState appState;

    @FXML
    private void initialize() {
        // Initialize AppState
        appState = AppState.getInstance();

        notificationPopup = new NotificationPopup(contentArea);

        sidebar.setPrefWidth(EXPANDED_WIDTH);
        screenController = new ScreenController(contentArea);

        // Set minimum sizes to ensure scroll bars appear when needed
        setupScrollBehavior();

        // Initialize clock widget
        initializeClockWidget();

        loadBuiltInPages();
        loadPluginPagesAtStartup();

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
        contentArea.setMinWidth(900); // Minimum width for content area
        contentArea.setMinHeight(400); // Minimum height for content area

        // Ensure the BorderPane has minimum dimensions
        if (sidebar.getParent() != null && sidebar.getParent().getParent() != null) {
            Node borderPane = sidebar.getParent().getParent();
            if (borderPane instanceof javafx.scene.layout.BorderPane) {
                ((javafx.scene.layout.BorderPane) borderPane).setMinWidth(COLLAPSED_WIDTH + 900);
                ((javafx.scene.layout.BorderPane) borderPane).setMinHeight(400);
            }
        }
    }

    private void loadBuiltInPages() {
        try {
            // ─ Courier Dashboard page ─
            FXMLLoader courierDashboardLoader =
                    new FXMLLoader(getClass().getResource("/fxml/courierDashboard.fxml"));
            Parent courierDashboardRoot = courierDashboardLoader.load();
            CourierDashboard courierDashboardCtrl = courierDashboardLoader.getController();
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
            e.printStackTrace();
            System.err.println("Failed to load built-in FXML pages: " + e.getMessage());
        }
    }

    private void loadPluginPagesAtStartup() {
        // TODO
    }

    public void registerPluginInstance(AppPlugin plugin) {
        String pluginName = plugin.getPluginName();

        plugin.setState(appState);

        // Now get the plugin's view
        Node pluginView = plugin.getView();
        if (pluginName == null || pluginView == null) {
            System.err.println("Plugin " + plugin + " returned null name or view; skipping.");
            return;
        }

        // Register it with the ScreenController
        screenController.addScreen(pluginName, pluginView);

        // Create & insert the sidebar Button… (same as before)
        Button pluginButton = new Button(pluginName);
        pluginButton.setId(pluginName);
        pluginButton.setMaxWidth(Double.MAX_VALUE);
        pluginButton.getStyleClass().add("nav-btn");

        Node icon = plugin.getIcon();
        if (icon != null) {
            pluginButton.setGraphic(icon);
            pluginButton.setContentDisplay(ContentDisplay.LEFT);
        }

        pluginButton.setOnAction(evt -> screenController.setScreen(pluginName));

        if (sidebar.lookup("#plugin-separator") == null) {
            Separator sep = new Separator();
            sep.setId("plugin-separator");
            sidebar.getChildren().add(sep);
        }
        sidebar.getChildren().add(pluginButton);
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
            sidebar.getChildren().stream()
                    .filter(n -> n instanceof Button && n != toggleButton)
                    .map(n -> (Button) n)
                    .forEach(
                            b -> {
                                if (!List.of(
                                                btnCourier,
                                                btnParcel,
                                                btnShipment,
                                                btnSettings,
                                                btnLogout)
                                        .contains(b)) {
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
                                if (!List.of(
                                                btnCourier,
                                                btnParcel,
                                                btnShipment,
                                                btnSettings,
                                                btnLogout)
                                        .contains(b)) {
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
    private void handleLogout() {
        try {
            // Cleanup clock widget before logging out
            if (clockWidget != null) {
                clockWidget.cleanup();
            }

            Parent loginRoot = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
            sidebar.getScene().setRoot(loginRoot);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void cleanup() {
        if (clockWidget != null) {
            clockWidget.cleanup();
        }
    }

    public void showNotification(String message, NotificationType type) {
        notificationPopup.show(message, type);
    }
}
