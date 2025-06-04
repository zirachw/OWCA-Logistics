package org.labpro.ctf.gui.controllers;

import atlantafx.base.theme.NordDark;
import atlantafx.base.theme.NordLight;
import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import org.labpro.ctf.plugins.AppPlugin;

public class SettingsController {
    @FXML private Button btnLoadPlugin;
    @FXML private Label pluginStatusLabel;
    @FXML private ComboBox<String> themeComboBox;

    private MainController parentController;

    public void setParentController(MainController parentController) {
        this.parentController = parentController;
    }

    @FXML
    private void initialize() {
        // Populate the theme selector
        themeComboBox.setItems(
                FXCollections.observableArrayList(
                        "Primer Light", "Primer Dark", "Nord Light", "Nord Dark"));
        // default to what's currently set (TODO: change to the saved settings)
        themeComboBox.getSelectionModel().select("Primer Dark");
    }

    /** Called when user clicks “Load Plugin JAR…” */
    @FXML
    private void handleLoadPlugin() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Plugin JAR");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JAR Files", "*.jar"));
        Window stage = btnLoadPlugin.getScene().getWindow();
        File selectedJar = chooser.showOpenDialog(stage);
        if (selectedJar == null) {
            pluginStatusLabel.setText("No file selected.");
            return;
        }

        try {
            URL jarUrl = selectedJar.toURI().toURL();
            URLClassLoader pluginLoader =
                    new URLClassLoader(new URL[] {jarUrl}, getClass().getClassLoader());
            ServiceLoader<AppPlugin> loader = ServiceLoader.load(AppPlugin.class, pluginLoader);

            boolean foundAny = false;
            for (AppPlugin plugin : loader) {
                foundAny = true;
                parentController.registerPluginInstance(plugin);
            }

            if (foundAny) {
                pluginStatusLabel.setText("Plugin(s) loaded successfully.");
                pluginStatusLabel.setTextFill(javafx.scene.paint.Color.GREEN);
            } else {
                pluginStatusLabel.setText("No AppPlugin found in JAR.");
                pluginStatusLabel.setTextFill(javafx.scene.paint.Color.ORANGE);
            }
        } catch (IOException | ServiceConfigurationError e) {
            pluginStatusLabel.setText("Failed to load plugin: " + e.getMessage());
            pluginStatusLabel.setTextFill(javafx.scene.paint.Color.RED);
            e.printStackTrace();
        }
    }

    /** Called when the user picks a different theme */
    @FXML
    private void handleThemeChange() {
        String choice = themeComboBox.getSelectionModel().getSelectedItem();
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
                // fallback or log
        }
        // TODO: save user choice
    }
}
