package org.labpro.ctf.gui;

import java.io.File;
import java.util.List;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.labpro.ctf.pluginapi.DashboardPlugin;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        BorderPane root = FXMLLoader.load(getClass().getResource("/fxml/main.fxml"));

        HostServicesImpl host = new HostServicesImpl();
        PluginLoader loader = new PluginLoader();
        File pluginDir = new File("../../sample-plugin/target"); // ngetest
        List<DashboardPlugin> plugins = loader.loadPlugins(pluginDir, host);

        if (!plugins.isEmpty()) {
            DashboardPlugin plugin = plugins.get(0);
            List<Node> ui = plugin.getUI();
            VBox container = new VBox(10, ui.toArray(Node[]::new));
            root.setCenter(container);
        } else {
            // root.setCenter(new Label("No plugins loaded"));
        }

        stage.setScene(new Scene(root, 800, 600));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
