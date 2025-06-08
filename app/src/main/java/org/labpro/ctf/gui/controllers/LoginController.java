package org.labpro.ctf.gui.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.labpro.ctf.model.user.User;
import org.labpro.ctf.state.AppState;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private AppState appState = AppState.getInstance();

    @FXML
    private void handleLogin(ActionEvent event) {
        try {
            String user = usernameField.getText();
            String pass = passwordField.getText();

            User authenticatedUser = appState.getAuthService().authenticate(user, pass);

            if (authenticatedUser != null) {
                appState.setCurrentUser(authenticatedUser);

                if (authenticatedUser.getUserType().equals("ADMIN")) {
                    appState.setAuthenticated(true);
                }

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
                } catch (Exception e) {
                    e.printStackTrace();
                    errorLabel.setText("[Login Error] - Failed to load main view.");
                }
            } else {
                errorLabel.setText("[Login Error] - Invalid username or password.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText(e.getMessage());
        }
    }
}
