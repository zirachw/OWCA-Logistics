package org.labpro.ctf.gui;

import atlantafx.base.theme.PrimerDark;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.labpro.ctf.model.datastore.DataStoreAdapter;
import org.labpro.ctf.state.AppState;

public class MainApp extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        AppState appState = AppState.getInstance();

        // TODO: Initialize repositories with appropriate adapters
        DataStoreAdapter shipmentAdapter = new DataStoreAdapter();
        DataStoreAdapter courierAdapter = new DataStoreAdapter();
        DataStoreAdapter parcelAdapter = new DataStoreAdapter();
        // appState.initializeRepositories(shipmentAdapter, courierAdapter, parcelAdapter);

        Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1000, 600);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());

        primaryStage.setTitle("MyApp - Login");
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
