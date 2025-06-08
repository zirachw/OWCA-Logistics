package org.labpro.ctf.gui;

import atlantafx.base.theme.NordDark;
import atlantafx.base.theme.NordLight;
import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.labpro.ctf.datastore.DataStorageFactory;
import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.Shipment;
import org.labpro.ctf.model.user.User;
import org.labpro.ctf.state.AppState;

public class MainApp extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        AppState appState = AppState.getInstance();

        DataStoreAdapter<Shipment> shipmentAdapter =
                DataStorageFactory.createAdapter(
                        appState.getUserSettings().getDataPath("shipments"),
                        Shipment.class,
                        appState.getUserSettings().getStorageFormat());
        DataStoreAdapter<User> userAdapter =
                DataStorageFactory.createAdapter(
                        appState.getUserSettings().getDataPath("users"),
                        User.class,
                        appState.getUserSettings().getStorageFormat());
        DataStoreAdapter<Parcel> parcelAdapter =
                DataStorageFactory.createAdapter(
                        appState.getUserSettings().getDataPath("parcels"),
                        Parcel.class,
                        appState.getUserSettings().getStorageFormat());

        appState.initializeRepositories(shipmentAdapter, userAdapter, parcelAdapter);

        Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1280, 720);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

        primaryStage.setTitle("CTF - Login");

        try {
            Image icon = new Image(getClass().getResourceAsStream("/images/main_logo.png"));
            primaryStage.getIcons().add(icon);
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }

        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
        handleThemeChange(appState);
    }

    public static void main(String[] args) {
        launch(args);
    }

    private void handleThemeChange(AppState appState) {
        String choice = appState.getUserSettings().getCurrentTheme();
        switch (choice) {
            case "Primer Light":
                Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
                break;
            case "Primer Dark":
                Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
                break;
            case "Nord Light":
                Application.setUserAgentStylesheet(new NordLight().getUserAgentStylesheet());
                break;
            case "Nord Dark":
                Application.setUserAgentStylesheet(new NordDark().getUserAgentStylesheet());
                break;
            default:
        }
    }
}
