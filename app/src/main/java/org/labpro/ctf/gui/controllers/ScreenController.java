package org.labpro.ctf.gui.controllers;

import java.util.HashMap;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

/** Simple utility to load and switch "screens" (each screen is a Node) into a StackPane. */
public class ScreenController {
    private StackPane container;
    private HashMap<String, Node> screens = new HashMap<>();
    private String currentScreen;

    public ScreenController(StackPane container) {
        this.container = container;
    }

    public void addScreen(String name, Node screen) {
        screens.put(name, screen);
    }

    public void removeScreen(String name) {
        screens.remove(name);

        // If the removed screen was currently displayed, clear the container
        if (name.equals(currentScreen)) {
            container.getChildren().clear();
            currentScreen = null;
        }
    }

    public void setScreen(String name) {
        Node screen = screens.get(name);
        if (screen == null) {
            System.err.println("Screen \"" + name + "\" not found!");
            return;
        }
        container.getChildren().clear();
        container.getChildren().add(screen);
        currentScreen = name;
    }

    public String getCurrentScreen() {
        return currentScreen;
    }

    public boolean hasScreen(String name) {
        return screens.containsKey(name);
    }

    public HashMap<String, Node> getAllScreens() {
        return new HashMap<>(screens);
    }
}
