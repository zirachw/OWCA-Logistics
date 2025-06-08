package org.labpro.ctf.gui.controllers;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.labpro.ctf.model.Address;
import org.labpro.ctf.model.builder.ParcelBuilder;
import org.labpro.ctf.model.builder.ShipmentBuilder;
import org.labpro.ctf.model.builder.UserBuilder;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.CustomsInformation;
import org.labpro.ctf.model.shipment.DomesticShipment;
import org.labpro.ctf.model.shipment.InternationalShipment;
import org.labpro.ctf.model.user.Admin;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.model.user.Gender;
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
            Courier testCourier = null;
            try {
                /*() */
                // Create a courier
                UserBuilder userBuilder = new UserBuilder(appState.getUserService());
                testCourier =
                        (Courier)
                                userBuilder.build(
                                        "COURIER",
                                        "John Delivery",
                                        "jdelivery",
                                        "courier123",
                                        Gender.MALE,
                                        LocalDate.of(1995, 5, 15),
                                        Paths.get("/profiles/jdelivery.jpg"));
                testCourier.enableNotification();
                appState.getUserService().createUser(testCourier);
                System.out.println("Created test courier: " + testCourier.getName());
            } catch (Exception e) {
                System.err.println("Failed to create test courier: " + e.getMessage());
            }

            try {
                // Create an admin and parcels
                UserBuilder userBuilder = new UserBuilder(appState.getUserService());
                Admin testAdmin =
                        (Admin)
                                userBuilder.build(
                                        "ADMIN",
                                        "Admin Manager",
                                        "admin2025",
                                        "admin456",
                                        Gender.FEMALE,
                                        LocalDate.of(1990, 10, 20),
                                        Paths.get("/profiles/admin.jpg"));
                appState.getUserService().createUser(testAdmin);

                // Create several parcels
                ParcelBuilder parcelBuilder = new ParcelBuilder(appState.getParcelService());
                Parcel box1 = parcelBuilder.build(30.0, 20.0, 15.0, 2.5, "box");
                appState.getParcelService().createParcel(box1);
                Parcel envelope = parcelBuilder.build(25.0, 15.0, 1.0, 0.2, "envelope");
                appState.getParcelService().createParcel(envelope);
                Parcel box2 = parcelBuilder.build(50.0, 40.0, 30.0, 10.0, "box");
                appState.getParcelService().createParcel(box2);

                System.out.println("Created test admin and parcels");
            } catch (Exception e) {
                System.err.println("Failed to create test admin or parcels: " + e.getMessage());
            }

            try {
                // Create shipments (domestic and international)
                ShipmentBuilder shipmentBuilder =
                        new ShipmentBuilder(appState.getShipmentService());

                // Create addresses
                Address sourceAddress =
                        new Address("123 Main St", "Anytown", "State", "12345", "Indonesia");

                Address domesticDestination =
                        new Address("456 Oak Ave", "Othertown", "State", "67890", "Indonesia");

                Address internationalDestination =
                        new Address(
                                "789 Foreign Blvd",
                                "Foreign City",
                                "Province",
                                "XYZ-123",
                                "Singapore");

                // Get parcels for shipment
                Map<String, Parcel> parcelsMap = new HashMap<>();
                List<Parcel> allParcels = appState.getParcelService().getAllParcelsAsList();
                if (!allParcels.isEmpty()) {
                    for (Parcel p : allParcels.subList(0, Math.min(2, allParcels.size()))) {
                        parcelsMap.put(p.getId(), p);
                    }
                }

                // Create domestic shipment
                Date now = new Date();
                DomesticShipment domesticShipment =
                        (DomesticShipment)
                                shipmentBuilder.build(
                                        "DOMESTIC",
                                        sourceAddress,
                                        domesticDestination,
                                        parcelsMap,
                                        now,
                                        now,
                                        "Sender Person",
                                        "081234567890",
                                        "Recipient Person",
                                        "089876543210");
                // Create customs information for international shipment
                domesticShipment.setAssignedCourier(testCourier);
                appState.getShipmentService().createShipment(domesticShipment);

                CustomsInformation customsInfo =
                        new CustomsInformation("PPN2025-CTF", "/data/pajak/invoice-123.pdf");
                // Set customs info for international shipment
                shipmentBuilder.setCustomsInformation(customsInfo);
                // Create international shipment
                InternationalShipment internationalShipment =
                        (InternationalShipment)
                                shipmentBuilder.build(
                                        "INTERNATIONAL",
                                        sourceAddress,
                                        internationalDestination,
                                        parcelsMap,
                                        now,
                                        now,
                                        "International Sender",
                                        "081234567891",
                                        "International Recipient",
                                        "6598765432");

                internationalShipment.setAssignedCourier(testCourier);
                // Add shipments to service
                appState.getShipmentService().createShipment(internationalShipment);

                System.out.println("Created test shipments");
            } catch (Exception e) {
                System.err.println("Failed to create test shipments: " + e.getMessage());
            }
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

                    Scene mainScene = new Scene(mainRoot, 1280, 720);
                    mainScene
                            .getStylesheets()
                            .add(getClass().getResource("/css/styles.css").toExternalForm());

                    Stage primaryStage = (Stage) usernameField.getScene().getWindow();
                    primaryStage.setTitle("MyApp - Dashboard");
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
