package org.labpro.ctf.gui.controllers;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.labpro.ctf.services.AuthService;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private AuthService authService = new AuthService();

    @FXML
    private void handleLogin(ActionEvent event) {
        String user = usernameField.getText();
        String pass = passwordField.getText();

        if (authService.authenticate(user, pass)) {
            try {
                // sementara buat admin, nanti tambah logic buat ke menu kurir
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
                Parent mainRoot = loader.load();

                MainController mainCtrl = loader.getController();

                Scene mainScene = new Scene(mainRoot, 1000, 600);
                mainScene
                        .getStylesheets()
                        .add(getClass().getResource("/css/styles.css").toExternalForm());

                Stage primaryStage = (Stage) usernameField.getScene().getWindow();
                primaryStage.setTitle("MyApp - Dashboard");
                primaryStage.setScene(mainScene);
            } catch (IOException e) {
                e.printStackTrace();
                errorLabel.setText("Failed to load main view.");
            }
        } else {
            errorLabel.setText("Invalid username or password.");
        }
    }
}
