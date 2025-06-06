package org.labpro.ctf.gui;

import atlantafx.base.theme.PrimerDark;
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
import org.labpro.ctf.utils.DataGenerator;

public class MainApp extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        AppState appState = AppState.getInstance();

        // TODO: Benerin path-nya
        DataStoreAdapter<Shipment> shipmentAdapter =
                DataStorageFactory.createAdapter(
                        "data/shipments.json", Shipment.class, StorageFormat.JSON);
        DataStoreAdapter<User> userAdapter =
                DataStorageFactory.createAdapter("data/users.json", User.class, StorageFormat.JSON);
        DataStoreAdapter<Parcel> parcelAdapter =
                DataStorageFactory.createAdapter(
                        "data/parcels.json", Parcel.class, StorageFormat.JSON);

        // Initialize repositories
        appState.initializeRepositories(shipmentAdapter, userAdapter, parcelAdapter);

        DataGenerator.generateDummyData(
                appState.getUserRepository(),
                appState.getShipmentRepository(),
                appState.getParcelRepository());

        // INI BUAT SAVE DATA KE FILE
        appState.getUserRepository().saveAllFromMap();
        appState.getShipmentRepository().saveAllFromMap();
        appState.getParcelRepository().saveAllFromMap();

        // INI BUAT LOAD DATA DARI FILE (BIKIN ERROR)
        appState.getUserRepository().loadAllAsMap();
        appState.getParcelRepository().loadAllAsMap();
        // System.out.println("Loaded parcel: " + appState.getParcelRepository().getAll());
        // appState.getShipmentRepository().loadAllAsMap();

        // Set up the UI
        Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1000, 600);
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
