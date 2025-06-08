package org.labpro.ctf.gui.controllers;

import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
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
    @FXML private Button btnCourierDashboard;
    @FXML private Button btnSettings;
    @FXML private Button btnLogout;
    @FXML private StackPane contentArea;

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
        initializeClockWidget();
        loadBuiltInPages();
        loadPluginPagesAtStartup();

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
        }
    }

    /** clock widget initialization */
    private void initializeClockWidget() {
        clockWidget = new ClockWidget();
        int idx = findClockInsertPosition();
        if (idx >= 0) {
            sidebar.getChildren().add(idx, clockWidget);
        }
    }

    private int findClockInsertPosition() {
        return 1;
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
        // unchanged…
    }

    @FXML
    private void handleToggle() {
        FontIcon icon = (FontIcon) toggleButton.getGraphic();
        if (isExpanded) {
            sidebar.setPrefWidth(COLLAPSED_WIDTH);
            sidebar.getStyleClass().setAll("sidebar-collapsed");
            clockWidget.setCollapsedMode(true);

            // hide text for all nav buttons
            Stream.of(
                            btnCourier,
                            btnParcel,
                            btnShipment,
                            btnCourierDashboard,
                            btnSettings,
                            btnLogout)
                    .forEach(b -> b.setText(""));

            icon.setIconLiteral(ICON_COLLAPSED);
            isExpanded = false;

        } else {
            sidebar.setPrefWidth(EXPANDED_WIDTH);
            sidebar.getStyleClass().setAll("sidebar-expanded");
            clockWidget.setCollapsedMode(false);

            btnCourier.setText("Courier");
            btnParcel.setText("Parcel");
            btnShipment.setText("Shipment");
            btnCourierDashboard.setText("Courier Dashboard");
            btnSettings.setText("Settings");
            btnLogout.setText("Logout");

            // restore plugin buttons...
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
                                                btnSettings,
                                                btnLogout)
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
}
