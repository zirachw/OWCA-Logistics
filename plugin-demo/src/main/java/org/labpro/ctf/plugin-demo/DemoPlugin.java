package org.labpro.ctf.sampleplugin;

import org.labpro.ctf.plugins.AppPlugin;
import org.labpro.ctf.state.AppState;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class DemoPlugin implements AppPlugin {
    private AppState appState;

    @Override
    public String getPluginName() {
        return "DemoPlugin";
    }

    @Override
    public Node getView() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

        String userName = appState.getCurrentUser() != null ? appState.getCurrentUser().getName() : "guest";
        Label greeting = new Label("Hello, " + userName + "! This is DemoPlugin.");
        greeting.setStyle("-fx-font-size: 18px; -fx-text-fill: #2c3e50;");

        Button logButton = new Button("Log a test action");
        logButton.setOnAction(e -> logAction(getPluginName(), "User clicked the test‐log button"));

        root.getChildren().addAll(greeting, logButton);
        return root;
    }

    @Override
    public Node getIcon() {
        return null;
    }

    @Override
    public void setState(AppState appState) {
        this.appState = appState;
    }
    
    private void logAction(String pluginName, String actionDescription) {
        System.out.println("Plugin [" + pluginName + "] action: " + actionDescription);
    }
}