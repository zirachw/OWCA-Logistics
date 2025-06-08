package org.labpro.ctf.gui.controllers;

import javafx.fxml.FXML;

/** Controller for courier.fxml */
public class CourierController {
    private MainController parentController;

    public MainController getParentController() {
        return parentController;
    }

    // If you need to communicate with MainController (e.g. to collapse sidebar), call
    // parentController methods
    public void setParentController(MainController parentController) {
        this.parentController = parentController;
    }

    @FXML
    private void initialize() {
        // Initialize your courier‐page data, e.g. populate a TableView
    }
}
