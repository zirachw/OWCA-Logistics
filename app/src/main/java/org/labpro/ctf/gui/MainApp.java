package org.labpro.ctf.gui;

import atlantafx.base.theme.PrimerDark;
import java.util.Map;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.labpro.ctf.datastore.DataStorageFactory;
import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.datastore.StorageFormat;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.Shipment;
import org.labpro.ctf.model.user.User;
import org.labpro.ctf.state.AppState;

public class MainApp extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        AppState appState = AppState.getInstance();

        DataStoreAdapter<Shipment, Map<String, Shipment>> shipmentAdapter =
                DataStorageFactory.createAdapter(
                        "data/JSON/shipments.json", Shipment.class, StorageFormat.JSON);
        DataStoreAdapter<User, Map<String, User>> userAdapter =
                DataStorageFactory.createAdapter(
                        "data/JSON/users.json", User.class, StorageFormat.JSON);
        DataStoreAdapter<Parcel, Map<String, Parcel>> parcelAdapter =
                DataStorageFactory.createAdapter(
                        "data/JSON/parcels.json", Parcel.class, StorageFormat.JSON);

        appState.initializeRepositories(shipmentAdapter, userAdapter, parcelAdapter);

        Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1280, 720);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

        primaryStage.setTitle("CTF - Login");
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
