package org.labpro.ctf.gui.controllers;

import javafx.fxml.FXML;

public class ShipmentController {
    private MainController parentController;

    public MainController getParentController() {
        return parentController;
    }

    public void setParentController(MainController parentController) {
        this.parentController = parentController;
    }

    @FXML
    private void initialize() {
        // e.g. initialize shipment data
    }
}
