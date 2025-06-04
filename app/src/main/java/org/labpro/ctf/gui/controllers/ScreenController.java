package org.labpro.ctf.gui.controllers;

import java.util.HashMap;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

/** Simple utility to load and switch “screens” (each screen is a Node) into a StackPane. */
public class ScreenController {
    private StackPane container;
    private HashMap<String, Node> screens = new HashMap<>();

    public ScreenController(StackPane container) {
        this.container = container;
    }

    public void addScreen(String name, Node screen) {
        screens.put(name, screen);
    }

    public void setScreen(String name) {
        Node screen = screens.get(name);
        if (screen == null) {
            System.err.println("Screen \"" + name + "\" not found!");
            return;
        }
        container.getChildren().clear();
        container.getChildren().add(screen);
    }
}
