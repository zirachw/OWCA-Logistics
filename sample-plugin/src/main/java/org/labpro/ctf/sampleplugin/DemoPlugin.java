package org.labpro.ctf.sampleplugin;

import org.labpro.ctf.plugins.AppPlugin;
import org.labpro.ctf.repository.plugin.PluginRepository;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class DemoPlugin implements AppPlugin {
    private PluginRepository repository;

    @Override
    public String getPluginName() {
        return "DemoPlugin";
    }

    @Override
    public Node getView() {
        // You can now call repository.getCurrentUser(), repository.getConfigValue(...), etc.
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

        String user = repository.getCurrentUser();
        Label greeting = new Label("Hello, " + user + "! This is DemoPlugin.");
        greeting.setStyle("-fx-font-size: 18px; -fx-text-fill: #2c3e50;");

        Button logButton = new Button("Log a test action");
        logButton.setOnAction(e -> repository.logAction(getPluginName(), "User clicked the test‐log button"));

        root.getChildren().addAll(greeting, logButton);
        return root;
    }

    @Override
    public Node getIcon() {
        return null; // or return an ImageView if you have an icon
    }

    @Override
    public void setRepository(PluginRepository repository) {
        // The host calls this before getView()
        this.repository = repository;
    }
}
