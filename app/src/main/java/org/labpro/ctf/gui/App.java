package org.labpro.ctf.gui;

import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        Label titleLabel = new Label("AtlantaFX Test Application");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label statusLabel = new Label("AtlantaFX is loaded successfully!");
        statusLabel.setStyle("-fx-text-fill: #28a745; -fx-font-size: 14px;");

        Button testButton = new Button("Test Button");
        testButton.getStyleClass().add("accent");
        testButton.setOnAction(
                e -> {
                    statusLabel.setText("Button clicked! AtlantaFX styling is working!");
                });

        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));
        root.getChildren().addAll(titleLabel, statusLabel, testButton);

        Scene scene = new Scene(root, 400, 300);
        primaryStage.setTitle("AtlantaFX Test");
        primaryStage.setScene(scene);
        primaryStage.show();

        System.out.println("AtlantaFX theme applied: " + new PrimerLight().getName());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
