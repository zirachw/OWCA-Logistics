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
import javafx.scene.image.Image;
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
        String user = usernameField.getText();
        String pass = passwordField.getText();

        try {
            User authenticatedUser = appState.getAuthService().authenticate(user, pass);
            if (authenticatedUser != null) {
                // Load the full user data from the service, not just the minimal authenticated user
                User fullUser = appState.getUserService().findByUsername(user);
                if (fullUser != null) {
                    appState.setCurrentUser(fullUser);
                } else {
                    appState.setCurrentUser(authenticatedUser);
                }

                if (authenticatedUser.getUserType().equals("ADMIN")) {
                    appState.setAuthenticated(true);
                }

                try {
                    // Load main view
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
                    Parent mainRoot = loader.load();

                    MainController mainCtrl = loader.getController();

                    Scene mainScene = new Scene(mainRoot, 1280, 720);
                    mainScene
                            .getStylesheets()
                            .add(getClass().getResource("/css/styles.css").toExternalForm());

                    Stage primaryStage = (Stage) usernameField.getScene().getWindow();

                    try {
                        Image icon =
                                new Image(getClass().getResourceAsStream("/images/main_logo.png"));
                        primaryStage.getIcons().add(icon);
                    } catch (Exception e) {
                        System.err.println(e.getMessage());
                    }

                    primaryStage.setTitle("CTF - Dashboard");
                    primaryStage.setScene(mainScene);
                } catch (IOException e) {
                    e.printStackTrace();
                    errorLabel.setText("Failed to load main view.");
                }
            } else {
                errorLabel.setText("Invalid username or password.");
            }
        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
        }
    }
}
