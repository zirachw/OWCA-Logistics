package org.labpro.ctf.gui.controllers;

import atlantafx.base.controls.CustomTextField;
import atlantafx.base.controls.ModalPane;
import atlantafx.base.layout.ModalBox;
import atlantafx.base.theme.Styles;
import java.io.File;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import org.kordamp.ikonli.javafx.FontIcon;
import org.labpro.ctf.gui.components.NotificationPopup;
import org.labpro.ctf.gui.components.NotificationPopup.NotificationType;
import org.labpro.ctf.model.Address;
import org.labpro.ctf.model.builder.ShipmentBuilder;
import org.labpro.ctf.model.impl.ShipmentSearcherImpl;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.search.SearchCriteria;
import org.labpro.ctf.model.shipment.*;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.state.AppState;

public class ShipmentController {

    private static final int ROWS_PER_PAGE = 10;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd-MM-yyyy");

    private AppState appState = AppState.getInstance();

    @FXML private ModalPane modalPane;
    @FXML private CustomTextField searchField;
    @FXML private Button createBtn;
    @FXML private ComboBox<String> typeFilter;
    @FXML private ComboBox<String> statusFilter;
    @FXML private TableView<Shipment> tableView;
    @FXML private TableColumn<Shipment, String> colTracking;
    @FXML private TableColumn<Shipment, Address> colDestination;
    @FXML private TableColumn<Shipment, String> colType;
    @FXML private TableColumn<Shipment, ShipmentStatus> colStatus;
    @FXML private TableColumn<Shipment, Date> colCreated;
    @FXML private TableColumn<Shipment, Date> colUpdated;
    @FXML private TableColumn<Shipment, Void> colAction;
    @FXML private Pagination pagination;

    private final ObservableList<Shipment> allShipments = FXCollections.observableArrayList();

    private MainController parentController;

    public MainController getParentController() {
        return parentController;
    }

    public void setParentController(MainController parentController) {
        this.parentController = parentController;
    }

    private void setupPagination() {
        int pageCount = (int) Math.ceil((double) allShipments.size() / ROWS_PER_PAGE);
        pagination.setPageCount(pageCount);
        pagination.setMaxPageIndicatorCount(pageCount);
        pagination.setPageFactory(this::createPage);
    }

    /** Helper to return an HBox with label and node */
    private HBox labeledNode(String label, Node node) {
        Label lbl = new Label(label);
        lbl.getStyleClass().add("form-label");
        HBox box = new HBox(8, lbl, node);
        box.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(node, Priority.ALWAYS);
        return box;
    }

    @FXML
    private void initialize() {
        appState.getShipmentService()
                .addOnUserModified(
                        event -> {
                            refreshTable();
                        });

        searchField.setLeft(new FontIcon("mdi2m-magnify"));

        createBtn.getStyleClass().addAll(Styles.BUTTON_OUTLINED, Styles.SUCCESS);

        createBtn.setStyle("-fx-background-color: -color-success-subtle;");

        createBtn.setOnAction(
                e -> {
                    try {
                        Dialog<Shipment> dialog = new Dialog<>();
                        dialog.setTitle("Create New Shipment");
                        dialog.getDialogPane().setMinWidth(1200);
                        dialog.getDialogPane().setMaxHeight(800);
                        ButtonType createType =
                                new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
                        dialog.getDialogPane()
                                .getButtonTypes()
                                .addAll(
                                        createType,
                                        new ButtonType(
                                                "Cancel", ButtonBar.ButtonData.CANCEL_CLOSE));

                        // --- Data sources ---
                        ObservableList<Parcel> allParcels =
                                FXCollections.observableArrayList(
                                        appState.getParcelService().getAllParcelsAsList());
                        FilteredList<Parcel> filteredParcels =
                                new FilteredList<>(allParcels, p -> true);
                        Set<Parcel> selectedParcels = new HashSet<>();

                        ObservableList<Courier> allCouriers =
                                FXCollections.observableArrayList(
                                        appState.getCourierService().getAllCouriersAsList());
                        FilteredList<Courier> filteredCouriers =
                                new FilteredList<>(allCouriers, c -> true);

                        // --- Form fields ---
                        // Left column - Personal Information
                        CustomTextField senderName = new CustomTextField();
                        senderName.setPromptText("e.g. John Doe");
                        senderName.setLeft(new FontIcon("mdi2a-account"));

                        CustomTextField senderPhone = new CustomTextField();
                        senderPhone.setPromptText("+62 812-3456-7890");
                        senderPhone.setLeft(new FontIcon("mdi2p-phone"));

                        CustomTextField recipientName = new CustomTextField();
                        recipientName.setPromptText("e.g. Jane Smith");
                        recipientName.setLeft(new FontIcon("mdi2a-account"));

                        CustomTextField recipientPhone = new CustomTextField();
                        recipientPhone.setPromptText("+62 813-9876-5432");
                        recipientPhone.setLeft(new FontIcon("mdi2p-phone"));

                        ComboBox<String> typeCombo = new ComboBox<>();
                        typeCombo.getItems().addAll("Domestic", "International");
                        typeCombo.getSelectionModel().selectFirst();

                        // Tax fields for international shipments
                        CustomTextField taxCode = new CustomTextField();
                        taxCode.setPromptText("e.g. PPN2025-CTF");
                        taxCode.setLeft(new FontIcon("mdi2i-invoice-list"));

                        CustomTextField taxDocPath = new CustomTextField();
                        taxDocPath.setPromptText("Select PDF document...");
                        taxDocPath.setLeft(new FontIcon("mdi2f-file-pdf-box"));
                        taxDocPath.setEditable(false);
                        Button browseBtn = new Button("Browse...");

                        // Right column - Address Information
                        // Source Address Group
                        Label srcAddressLabel = new Label("Source Address");
                        srcAddressLabel.getStyleClass().add("text-bold");

                        CustomTextField srcStreet = new CustomTextField();
                        srcStreet.setPromptText("Street address");
                        srcStreet.setLeft(new FontIcon("mdi2r-road"));

                        HBox srcCityStateBox = new HBox(5);
                        CustomTextField srcCity = new CustomTextField();
                        srcCity.setPromptText("City");
                        srcCity.setLeft(new FontIcon("mdi2c-city"));
                        CustomTextField srcState = new CustomTextField();
                        srcState.setPromptText("State/Province");
                        srcState.setLeft(new FontIcon("mdi2m-map"));
                        srcCityStateBox.getChildren().addAll(srcCity, srcState);

                        HBox srcPostalCountryBox = new HBox(5);
                        CustomTextField srcPostalCode = new CustomTextField();
                        srcPostalCode.setPromptText("Postal Code");
                        srcPostalCode.setLeft(new FontIcon("mdi2m-mailbox"));
                        CustomTextField srcCountry = new CustomTextField();
                        srcCountry.setPromptText("Country");
                        srcCountry.setLeft(new FontIcon("mdi2f-flag"));
                        srcCountry.setText("Indonesia"); // Default value
                        srcPostalCountryBox.getChildren().addAll(srcPostalCode, srcCountry);

                        // Destination Address Group
                        Label dstAddressLabel = new Label("Destination Address");
                        dstAddressLabel.getStyleClass().add("text-bold");

                        CustomTextField dstStreet = new CustomTextField();
                        dstStreet.setPromptText("Street address");
                        dstStreet.setLeft(new FontIcon("mdi2r-road"));

                        HBox dstCityStateBox = new HBox(5);
                        CustomTextField dstCity = new CustomTextField();
                        dstCity.setPromptText("City");
                        dstCity.setLeft(new FontIcon("mdi2c-city"));
                        CustomTextField dstState = new CustomTextField();
                        dstState.setPromptText("State/Province");
                        dstState.setLeft(new FontIcon("mdi2m-map"));
                        dstCityStateBox.getChildren().addAll(dstCity, dstState);

                        HBox dstPostalCountryBox = new HBox(5);
                        CustomTextField dstPostalCode = new CustomTextField();
                        dstPostalCode.setPromptText("Postal Code");
                        dstPostalCode.setLeft(new FontIcon("mdi2m-mailbox"));
                        CustomTextField dstCountry = new CustomTextField();
                        dstCountry.setPromptText("Country");
                        dstCountry.setLeft(new FontIcon("mdi2f-flag"));
                        dstPostalCountryBox.getChildren().addAll(dstPostalCode, dstCountry);

                        // Initially disable tax fields
                        Label taxCodeLabel = new Label("Tax Code");
                        Label taxDocLabel = new Label("Tax Document");
                        taxCode.setDisable(true);
                        taxDocPath.setDisable(true);
                        browseBtn.setDisable(true);
                        taxCodeLabel.setDisable(true);
                        taxDocLabel.setDisable(true);

                        // File chooser for tax document
                        FileChooser fileChooser = new FileChooser();
                        fileChooser.setTitle("Select Tax Document");
                        fileChooser
                                .getExtensionFilters()
                                .add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

                        browseBtn.setOnAction(
                                evt -> {
                                    File selectedFile =
                                            fileChooser.showOpenDialog(dialog.getOwner());
                                    if (selectedFile != null) {
                                        taxDocPath.setText(selectedFile.getAbsolutePath());
                                    }
                                });

                        // Enable/disable tax fields based on shipment type
                        typeCombo
                                .valueProperty()
                                .addListener(
                                        (obs, oldVal, newVal) -> {
                                            boolean isInternational =
                                                    "International".equals(newVal);
                                            taxCode.setDisable(!isInternational);
                                            taxDocPath.setDisable(!isInternational);
                                            browseBtn.setDisable(!isInternational);
                                            taxCodeLabel.setDisable(!isInternational);
                                            taxDocLabel.setDisable(!isInternational);

                                            if (!isInternational) {
                                                taxCode.clear();
                                                taxDocPath.clear();
                                            }
                                        });

                        // --- Grid layout for form ---
                        GridPane leftGrid = new GridPane();
                        leftGrid.setHgap(10);
                        leftGrid.setVgap(12);
                        leftGrid.add(new Label("Sender Name"), 0, 0);
                        leftGrid.add(senderName, 1, 0);
                        leftGrid.add(new Label("Sender Phone"), 0, 1);
                        leftGrid.add(senderPhone, 1, 1);
                        leftGrid.add(new Label("Recipient Name"), 0, 2);
                        leftGrid.add(recipientName, 1, 2);
                        leftGrid.add(new Label("Recipient Phone"), 0, 3);
                        leftGrid.add(recipientPhone, 1, 3);
                        leftGrid.add(new Label("Shipment Type"), 0, 4);
                        leftGrid.add(typeCombo, 1, 4);
                        leftGrid.add(taxCodeLabel, 0, 5);
                        leftGrid.add(taxCode, 1, 5);
                        leftGrid.add(taxDocLabel, 0, 6);
                        HBox taxDocBox = new HBox(5, taxDocPath, browseBtn);
                        leftGrid.add(taxDocBox, 1, 6);

                        GridPane rightGrid = new GridPane();
                        rightGrid.setHgap(10);
                        rightGrid.setVgap(12);

                        // Source Address section
                        rightGrid.add(srcAddressLabel, 0, 0, 2, 1);
                        rightGrid.add(new Label("Street"), 0, 1);
                        rightGrid.add(srcStreet, 1, 1);
                        rightGrid.add(new Label("City & State"), 0, 2);
                        rightGrid.add(srcCityStateBox, 1, 2);
                        rightGrid.add(new Label("Postal & Country"), 0, 3);
                        rightGrid.add(srcPostalCountryBox, 1, 3);

                        // Destination Address section
                        rightGrid.add(dstAddressLabel, 0, 4, 2, 1);
                        rightGrid.add(new Label("Street"), 0, 5);
                        rightGrid.add(dstStreet, 1, 5);
                        rightGrid.add(new Label("City & State"), 0, 6);
                        rightGrid.add(dstCityStateBox, 1, 6);
                        rightGrid.add(new Label("Postal & Country"), 0, 7);
                        rightGrid.add(dstPostalCountryBox, 1, 7);

                        HBox formBox = new HBox(40, leftGrid, rightGrid);
                        formBox.setPadding(new Insets(20));

                        // --- Tabs for Parcels & Courier ---
                        TabPane tabPane = new TabPane();
                        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

                        // Parcels tab
                        CustomTextField parcelSearch = new CustomTextField();
                        parcelSearch.setPromptText("Search parcels...");
                        parcelSearch
                                .textProperty()
                                .addListener(
                                        (obs, old, nw) -> {
                                            filteredParcels.setPredicate(
                                                    p ->
                                                            nw == null
                                                                    || nw.isEmpty()
                                                                    || p.getId()
                                                                            .toLowerCase()
                                                                            .contains(
                                                                                    nw
                                                                                            .toLowerCase())
                                                                    || p.getType()
                                                                            .toLowerCase()
                                                                            .contains(
                                                                                    nw
                                                                                            .toLowerCase()));
                                        });
                        ListView<Parcel> parcelList = new ListView<>(filteredParcels);
                        parcelList.setPrefHeight(180);
                        parcelList.setCellFactory(
                                tv ->
                                        new ListCell<>() {
                                            private final CheckBox chk = new CheckBox();

                                            {
                                                chk.selectedProperty()
                                                        .addListener(
                                                                (o, ov, nv) -> {
                                                                    if (getItem() != null) {
                                                                        if (nv)
                                                                            selectedParcels.add(
                                                                                    getItem());
                                                                        else
                                                                            selectedParcels.remove(
                                                                                    getItem());
                                                                    }
                                                                });
                                            }

                                            @Override
                                            protected void updateItem(Parcel p, boolean empty) {
                                                super.updateItem(p, empty);
                                                if (empty || p == null) {
                                                    setGraphic(null);
                                                } else {
                                                    chk.setText(p.getId() + " – " + p.getType());
                                                    chk.setSelected(selectedParcels.contains(p));
                                                    setGraphic(chk);
                                                }
                                            }
                                        });
                        VBox parcelBox = new VBox(8, parcelSearch, parcelList);
                        parcelBox.setPadding(new Insets(10));
                        tabPane.getTabs().add(new Tab("Parcels", parcelBox));

                        // Courier tab
                        CustomTextField courierSearch = new CustomTextField();
                        courierSearch.setPromptText("Search couriers...");
                        courierSearch
                                .textProperty()
                                .addListener(
                                        (obs, old, nw) -> {
                                            filteredCouriers.setPredicate(
                                                    c ->
                                                            nw == null
                                                                    || nw.isEmpty()
                                                                    || c.getName()
                                                                            .toLowerCase()
                                                                            .contains(
                                                                                    nw
                                                                                            .toLowerCase()));
                                        });
                        ListView<Courier> courierList = new ListView<>(filteredCouriers);
                        courierList.setPrefHeight(180);
                        courierList.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
                        courierList.setCellFactory(
                                tv ->
                                        new ListCell<>() {
                                            @Override
                                            protected void updateItem(Courier c, boolean empty) {
                                                super.updateItem(c, empty);
                                                setText(empty || c == null ? null : c.getName());
                                            }
                                        });
                        VBox courierBox = new VBox(8, courierSearch, courierList);
                        courierBox.setPadding(new Insets(10));
                        tabPane.getTabs().add(new Tab("Courier", courierBox));

                        // --- Scrollable wrapper ---
                        VBox content = new VBox(20, formBox, tabPane);
                        ScrollPane scrollPane = new ScrollPane(content);
                        scrollPane.setFitToWidth(true);
                        scrollPane.setMaxHeight(600);
                        StackPane dialogStackPane = new StackPane();
                        NotificationPopup dialogNotification =
                                new NotificationPopup(dialogStackPane);
                        dialogStackPane.getChildren().add(scrollPane);
                        dialog.getDialogPane().setContent(dialogStackPane);

                        // --- Handle Create button using ShipmentBuilder ---
                        Button createButton =
                                (Button) dialog.getDialogPane().lookupButton(createType);
                        createButton.addEventFilter(
                                ActionEvent.ACTION,
                                event -> {
                                    try {
                                        // Create addresses with all 5 fields
                                        Address sourceAddress =
                                                new Address(
                                                        srcStreet.getText(),
                                                        srcCity.getText(),
                                                        srcState.getText(),
                                                        srcPostalCode.getText(),
                                                        srcCountry.getText());
                                        Address destinationAddress =
                                                new Address(
                                                        dstStreet.getText(),
                                                        dstCity.getText(),
                                                        dstState.getText(),
                                                        dstPostalCode.getText(),
                                                        dstCountry.getText());

                                        // Convert selected parcels to Map
                                        Map<String, Parcel> parcelsMap = new HashMap<>();
                                        selectedParcels.forEach(p -> parcelsMap.put(p.getId(), p));

                                        // Get current date
                                        Date now = new Date();

                                        // Create ShipmentBuilder
                                        ShipmentBuilder shipmentBuilder =
                                                new ShipmentBuilder(appState.getShipmentService());

                                        // Handle customs information for international shipments
                                        if ("International".equals(typeCombo.getValue())) {
                                            if (taxCode.getText().trim().isEmpty()
                                                    || taxDocPath.getText().trim().isEmpty()) {
                                                throw new IllegalArgumentException(
                                                        "Tax code and tax document are required for international shipments");
                                            }

                                            CustomsInformation customsInfo =
                                                    new CustomsInformation(
                                                            taxCode.getText().trim(),
                                                            taxDocPath.getText().trim());
                                            shipmentBuilder.setCustomsInformation(customsInfo);
                                        }

                                        // Build the shipment
                                        Shipment s =
                                                shipmentBuilder.build(
                                                        typeCombo.getValue().toUpperCase(),
                                                        sourceAddress,
                                                        destinationAddress,
                                                        now,
                                                        now,
                                                        senderName.getText(),
                                                        senderPhone.getText(),
                                                        recipientName.getText(),
                                                        recipientPhone.getText());

                                        Courier selectedCourier =
                                                courierList.getSelectionModel().getSelectedItem();
                                        if (selectedCourier != null) {
                                            s.setAssignedCourier(selectedCourier);
                                        }

                                        // Save the shipment
                                        appState.getShipmentService().createShipment(s);
                                        for (Parcel entry : parcelsMap.values()) {
                                            String parcelId = entry.getId();
                                            appState.getShipmentService()
                                                    .addParcelToShipment(s.getId(), parcelId);
                                        }

                                        refreshTable();
                                        parentController.showNotification(
                                                "Shipment created successfully",
                                                NotificationType.SUCCESS);
                                        dialog.close();

                                    } catch (Exception ex) {
                                        event.consume(); // keep dialog open
                                        dialogNotification.show(
                                                ex.getMessage(), NotificationType.ERROR);
                                    }
                                });

                        dialog.show();
                    } catch (Exception err) {
                        parentController.showNotification(err.getMessage(), NotificationType.ERROR);
                    }
                });

        // populate filters
        typeFilter.getItems().addAll("All", "Domestic", "International");
        statusFilter
                .getItems()
                .addAll(
                        "All",
                        "Waiting Confirmation",
                        "Processing",
                        "Waiting Courier",
                        "Shipped",
                        "Arrived At Destination",
                        "Failed");
        // typeFilter.getSelectionModel().selectFirst();
        // statusFilter.getSelectionModel().selectFirst();

        typeFilter.setOnAction(
                e -> {
                    applyFilter(
                            searchField.getText(), typeFilter.getValue(), statusFilter.getValue());
                });

        statusFilter.setOnAction(
                e -> {
                    applyFilter(
                            searchField.getText(), typeFilter.getValue(), statusFilter.getValue());
                });

        searchField.setOnAction(
                e -> {
                    applyFilter(
                            searchField.getText(), typeFilter.getValue(), statusFilter.getValue());
                });

        // set up table columns
        colTracking.setCellValueFactory(new PropertyValueFactory<>("trackingNumber"));
        colDestination.setCellValueFactory(new PropertyValueFactory<>("destinationAddress"));
        colDestination.setCellFactory(
                col ->
                        new TableCell<Shipment, Address>() {
                            @Override
                            protected void updateItem(Address address, boolean empty) {
                                super.updateItem(address, empty);
                                setText((empty || address == null) ? null : address.toString());
                            }
                        });

        colType.setCellValueFactory(
                cellData -> {
                    Shipment s = cellData.getValue();
                    String type = s instanceof DomesticShipment ? "Domestic" : "International";
                    return new SimpleStringProperty(type);
                });

        colCreated.setCellValueFactory(new PropertyValueFactory<>("createdDate"));
        colUpdated.setCellValueFactory(new PropertyValueFactory<>("updatedDate"));
        colCreated.setCellFactory(
                col ->
                        new TableCell<Shipment, Date>() {
                            @Override
                            protected void updateItem(Date item, boolean empty) {
                                super.updateItem(item, empty);
                                setText((empty || item == null) ? null : DATE_FORMAT.format(item));
                            }
                        });

        colUpdated.setCellFactory(
                col ->
                        new TableCell<Shipment, Date>() {
                            @Override
                            protected void updateItem(Date item, boolean empty) {
                                super.updateItem(item, empty);
                                setText((empty || item == null) ? null : DATE_FORMAT.format(item));
                            }
                        });

        // status column with colored badge
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(
                tc ->
                        new TableCell<Shipment, ShipmentStatus>() {
                            @Override
                            protected void updateItem(ShipmentStatus status, boolean empty) {
                                super.updateItem(status, empty);
                                if (empty || status == null) {
                                    setText(null);
                                    setGraphic(null);
                                } else {
                                    Label badge =
                                            new Label(
                                                    Arrays.stream(status.name().split("_"))
                                                            .map(
                                                                    word -> {
                                                                        String lower =
                                                                                word.toLowerCase();
                                                                        return Character
                                                                                        .toUpperCase(
                                                                                                lower
                                                                                                        .charAt(
                                                                                                                0))
                                                                                + lower.substring(
                                                                                        1);
                                                                    })
                                                            .collect(Collectors.joining(" ")));
                                    badge.setStyle(getBadgeStyle(status));
                                    setGraphic(badge);
                                }
                            }
                        });

        // action column with edit/delete icons
        colAction.setCellFactory(
                tc ->
                        new TableCell<Shipment, Void>() {
                            private final Button btnEdit =
                                    new Button("", new FontIcon("mdi2p-pencil"));
                            private final Button btnDelete =
                                    new Button("", new FontIcon("mdi2d-delete"));
                            private final HBox container = new HBox(8, btnEdit, btnDelete);

                            {
                                container.setAlignment(Pos.CENTER_LEFT);
                                setAlignment(Pos.CENTER);

                                btnEdit.setOnAction(
                                        e -> {
                                            Shipment s = getTableView().getItems().get(getIndex());

                                            try {
                                                Dialog<Shipment> dialog = new Dialog<>();
                                                dialog.setTitle("Edit Shipment");
                                                dialog.getDialogPane().setMinWidth(1200);
                                                dialog.getDialogPane().setMaxHeight(800);
                                                ButtonType createType =
                                                        new ButtonType(
                                                                "Create",
                                                                ButtonBar.ButtonData.OK_DONE);
                                                dialog.getDialogPane()
                                                        .getButtonTypes()
                                                        .addAll(
                                                                createType,
                                                                new ButtonType(
                                                                        "Cancel",
                                                                        ButtonBar.ButtonData
                                                                                .CANCEL_CLOSE));

                                                // --- Data sources ---
                                                ObservableList<Parcel> allParcels =
                                                        FXCollections.observableArrayList(
                                                                appState.getParcelService()
                                                                        .getAllParcelsAsList());
                                                FilteredList<Parcel> filteredParcels =
                                                        new FilteredList<>(allParcels, p -> true);
                                                Set<Parcel> selectedParcels = new HashSet<>();

                                                ObservableList<Courier> allCouriers =
                                                        FXCollections.observableArrayList(
                                                                appState.getCourierService()
                                                                        .getAllCouriersAsList());
                                                FilteredList<Courier> filteredCouriers =
                                                        new FilteredList<>(allCouriers, c -> true);

                                                // --- Form fields ---
                                                // Left column - Personal Information
                                                CustomTextField senderName = new CustomTextField();
                                                senderName.setPromptText("e.g. John Doe");
                                                senderName.setText(s.getSenderName());
                                                senderName.setLeft(new FontIcon("mdi2a-account"));

                                                CustomTextField senderPhone = new CustomTextField();
                                                senderPhone.setPromptText("+62 812-3456-7890");
                                                senderPhone.setText(s.getSenderPhoneNumber());
                                                senderPhone.setLeft(new FontIcon("mdi2p-phone"));

                                                CustomTextField recipientName =
                                                        new CustomTextField();
                                                recipientName.setPromptText("e.g. Jane Smith");
                                                recipientName.setText(s.getRecipientName());
                                                recipientName.setLeft(
                                                        new FontIcon("mdi2a-account"));

                                                CustomTextField recipientPhone =
                                                        new CustomTextField();
                                                recipientPhone.setPromptText("+62 813-9876-5432");
                                                recipientPhone.setText(s.getRecipientPhoneNumber());
                                                recipientPhone.setLeft(new FontIcon("mdi2p-phone"));

                                                Boolean isDomestic =
                                                        s.getShipmentType() == "DOMESTIC";

                                                ComboBox<String> typeCombo = new ComboBox<>();
                                                typeCombo
                                                        .getItems()
                                                        .addAll("Domestic", "International");
                                                typeCombo
                                                        .getSelectionModel()
                                                        .select(
                                                                (isDomestic
                                                                        ? "Domestic"
                                                                        : "International"));

                                                // Tax fields for international shipments
                                                CustomTextField taxCode = new CustomTextField();
                                                taxCode.setPromptText("e.g. PPN2025-CTF");
                                                if (!isDomestic) {
                                                    InternationalShipment intShipment =
                                                            (InternationalShipment) s;
                                                    taxCode.setText(
                                                            intShipment
                                                                    .getCustomsInformation()
                                                                    .getTaxCode());
                                                }
                                                taxCode.setLeft(new FontIcon("mdi2i-invoice-list"));

                                                CustomTextField taxDocPath = new CustomTextField();
                                                taxDocPath.setPromptText("Select PDF document...");
                                                if (!isDomestic) {
                                                    InternationalShipment intShipment =
                                                            (InternationalShipment) s;
                                                    taxDocPath.setText(
                                                            intShipment
                                                                    .getCustomsInformation()
                                                                    .getTaxDocumentPath());
                                                }

                                                taxDocPath.setLeft(
                                                        new FontIcon("mdi2f-file-pdf-box"));
                                                taxDocPath.setEditable(false);
                                                Button browseBtn = new Button("Browse...");

                                                // Right column - Address Information
                                                // Source Address Group
                                                Label srcAddressLabel = new Label("Source Address");
                                                srcAddressLabel.getStyleClass().add("text-bold");

                                                Address sourceAddress = s.getSourceAddress();

                                                CustomTextField srcStreet = new CustomTextField();
                                                srcStreet.setPromptText("Street address");
                                                srcStreet.setText(sourceAddress.getStreetAddress());
                                                srcStreet.setLeft(new FontIcon("mdi2r-road"));

                                                HBox srcCityStateBox = new HBox(5);
                                                CustomTextField srcCity = new CustomTextField();
                                                srcCity.setPromptText("City");
                                                srcCity.setText(sourceAddress.getCity());
                                                srcCity.setLeft(new FontIcon("mdi2c-city"));
                                                CustomTextField srcState = new CustomTextField();
                                                srcState.setPromptText("State/Province");
                                                srcState.setText(sourceAddress.getState());
                                                srcState.setLeft(new FontIcon("mdi2m-map"));
                                                srcCityStateBox
                                                        .getChildren()
                                                        .addAll(srcCity, srcState);

                                                HBox srcPostalCountryBox = new HBox(5);
                                                CustomTextField srcPostalCode =
                                                        new CustomTextField();
                                                srcPostalCode.setPromptText("Postal Code");
                                                srcPostalCode.setText(
                                                        sourceAddress.getPostalCode());
                                                srcPostalCode.setLeft(
                                                        new FontIcon("mdi2m-mailbox"));
                                                CustomTextField srcCountry = new CustomTextField();
                                                srcCountry.setPromptText("Country");
                                                srcCountry.setLeft(new FontIcon("mdi2f-flag"));
                                                srcCountry.setText(sourceAddress.getCountry());
                                                srcPostalCountryBox
                                                        .getChildren()
                                                        .addAll(srcPostalCode, srcCountry);

                                                // Destination Address Group
                                                Label dstAddressLabel =
                                                        new Label("Destination Address");
                                                dstAddressLabel.getStyleClass().add("text-bold");

                                                Address destAddress = s.getDestinationAddress();

                                                CustomTextField dstStreet = new CustomTextField();
                                                dstStreet.setPromptText("Street address");
                                                dstStreet.setText(destAddress.getStreetAddress());
                                                dstStreet.setLeft(new FontIcon("mdi2r-road"));

                                                HBox dstCityStateBox = new HBox(5);
                                                CustomTextField dstCity = new CustomTextField();
                                                dstCity.setPromptText("City");
                                                dstCity.setText(destAddress.getCity());
                                                dstCity.setLeft(new FontIcon("mdi2c-city"));
                                                CustomTextField dstState = new CustomTextField();
                                                dstState.setPromptText("State/Province");
                                                dstState.setText(destAddress.getState());
                                                dstState.setLeft(new FontIcon("mdi2m-map"));
                                                dstCityStateBox
                                                        .getChildren()
                                                        .addAll(dstCity, dstState);

                                                HBox dstPostalCountryBox = new HBox(5);
                                                CustomTextField dstPostalCode =
                                                        new CustomTextField();
                                                dstPostalCode.setPromptText("Postal Code");
                                                dstPostalCode.setText(destAddress.getPostalCode());
                                                dstPostalCode.setLeft(
                                                        new FontIcon("mdi2m-mailbox"));
                                                CustomTextField dstCountry = new CustomTextField();
                                                dstCountry.setPromptText("Country");
                                                dstCountry.setText(destAddress.getCountry());
                                                dstCountry.setLeft(new FontIcon("mdi2f-flag"));
                                                dstPostalCountryBox
                                                        .getChildren()
                                                        .addAll(dstPostalCode, dstCountry);

                                                // Initially disable tax fields
                                                Label taxCodeLabel = new Label("Tax Code");
                                                Label taxDocLabel = new Label("Tax Document");
                                                taxCode.setDisable(true);
                                                taxDocPath.setDisable(true);
                                                browseBtn.setDisable(true);
                                                taxCodeLabel.setDisable(true);
                                                taxDocLabel.setDisable(true);

                                                // File chooser for tax document
                                                FileChooser fileChooser = new FileChooser();
                                                fileChooser.setTitle("Select Tax Document");
                                                fileChooser
                                                        .getExtensionFilters()
                                                        .add(
                                                                new FileChooser.ExtensionFilter(
                                                                        "PDF Files", "*.pdf"));

                                                browseBtn.setOnAction(
                                                        evt -> {
                                                            File selectedFile =
                                                                    fileChooser.showOpenDialog(
                                                                            dialog.getOwner());
                                                            if (selectedFile != null) {
                                                                taxDocPath.setText(
                                                                        selectedFile
                                                                                .getAbsolutePath());
                                                            }
                                                        });
                                                taxCode.setDisable(isDomestic);
                                                taxDocPath.setDisable(isDomestic);
                                                browseBtn.setDisable(isDomestic);
                                                taxCodeLabel.setDisable(isDomestic);
                                                taxDocLabel.setDisable(isDomestic);

                                                // Enable/disable tax fields based on shipment type
                                                typeCombo
                                                        .valueProperty()
                                                        .addListener(
                                                                (obs, oldVal, newVal) -> {
                                                                    boolean isInternational =
                                                                            "International"
                                                                                    .equals(newVal);
                                                                    taxCode.setDisable(
                                                                            !isInternational);
                                                                    taxDocPath.setDisable(
                                                                            !isInternational);
                                                                    browseBtn.setDisable(
                                                                            !isInternational);
                                                                    taxCodeLabel.setDisable(
                                                                            !isInternational);
                                                                    taxDocLabel.setDisable(
                                                                            !isInternational);

                                                                    if (!isInternational) {
                                                                        taxCode.clear();
                                                                        taxDocPath.clear();
                                                                    }
                                                                });

                                                // --- Grid layout for form ---
                                                GridPane leftGrid = new GridPane();
                                                leftGrid.setHgap(10);
                                                leftGrid.setVgap(12);
                                                leftGrid.add(new Label("Sender Name"), 0, 0);
                                                leftGrid.add(senderName, 1, 0);
                                                leftGrid.add(new Label("Sender Phone"), 0, 1);
                                                leftGrid.add(senderPhone, 1, 1);
                                                leftGrid.add(new Label("Recipient Name"), 0, 2);
                                                leftGrid.add(recipientName, 1, 2);
                                                leftGrid.add(new Label("Recipient Phone"), 0, 3);
                                                leftGrid.add(recipientPhone, 1, 3);
                                                leftGrid.add(new Label("Shipment Type"), 0, 4);
                                                leftGrid.add(typeCombo, 1, 4);
                                                leftGrid.add(taxCodeLabel, 0, 5);
                                                leftGrid.add(taxCode, 1, 5);
                                                leftGrid.add(taxDocLabel, 0, 6);
                                                HBox taxDocBox = new HBox(5, taxDocPath, browseBtn);
                                                leftGrid.add(taxDocBox, 1, 6);

                                                GridPane rightGrid = new GridPane();
                                                rightGrid.setHgap(10);
                                                rightGrid.setVgap(12);

                                                // Source Address section
                                                rightGrid.add(srcAddressLabel, 0, 0, 2, 1);
                                                rightGrid.add(new Label("Street"), 0, 1);
                                                rightGrid.add(srcStreet, 1, 1);
                                                rightGrid.add(new Label("City & State"), 0, 2);
                                                rightGrid.add(srcCityStateBox, 1, 2);
                                                rightGrid.add(new Label("Postal & Country"), 0, 3);
                                                rightGrid.add(srcPostalCountryBox, 1, 3);

                                                // Destination Address section
                                                rightGrid.add(dstAddressLabel, 0, 4, 2, 1);
                                                rightGrid.add(new Label("Street"), 0, 5);
                                                rightGrid.add(dstStreet, 1, 5);
                                                rightGrid.add(new Label("City & State"), 0, 6);
                                                rightGrid.add(dstCityStateBox, 1, 6);
                                                rightGrid.add(new Label("Postal & Country"), 0, 7);
                                                rightGrid.add(dstPostalCountryBox, 1, 7);

                                                HBox formBox = new HBox(40, leftGrid, rightGrid);
                                                formBox.setPadding(new Insets(20));

                                                // --- Tabs for Parcels & Courier ---
                                                TabPane tabPane = new TabPane();
                                                tabPane.setTabClosingPolicy(
                                                        TabPane.TabClosingPolicy.UNAVAILABLE);

                                                // Parcels tab
                                                CustomTextField parcelSearch =
                                                        new CustomTextField();
                                                parcelSearch.setPromptText("Search parcels...");
                                                parcelSearch
                                                        .textProperty()
                                                        .addListener(
                                                                (obs, old, nw) -> {
                                                                    filteredParcels.setPredicate(
                                                                            p ->
                                                                                    nw == null
                                                                                            || nw
                                                                                                    .isEmpty()
                                                                                            || p.getId()
                                                                                                    .toLowerCase()
                                                                                                    .contains(
                                                                                                            nw
                                                                                                                    .toLowerCase())
                                                                                            || p.getType()
                                                                                                    .toLowerCase()
                                                                                                    .contains(
                                                                                                            nw
                                                                                                                    .toLowerCase()));
                                                                });
                                                ListView<Parcel> parcelList =
                                                        new ListView<>(filteredParcels);
                                                parcelList.setPrefHeight(180);
                                                parcelList.setCellFactory(
                                                        tv ->
                                                                new ListCell<>() {
                                                                    private final CheckBox chk =
                                                                            new CheckBox();

                                                                    {
                                                                        chk.selectedProperty()
                                                                                .addListener(
                                                                                        (o,
                                                                                                ov,
                                                                                                nv) -> {
                                                                                            if (getItem()
                                                                                                    != null) {
                                                                                                if (nv)
                                                                                                    selectedParcels
                                                                                                            .add(
                                                                                                                    getItem());
                                                                                                else
                                                                                                    selectedParcels
                                                                                                            .remove(
                                                                                                                    getItem());
                                                                                            }
                                                                                        });
                                                                    }

                                                                    @Override
                                                                    protected void updateItem(
                                                                            Parcel p,
                                                                            boolean empty) {
                                                                        super.updateItem(p, empty);
                                                                        if (empty || p == null) {
                                                                            setGraphic(null);
                                                                        } else {
                                                                            chk.setText(
                                                                                    p.getId()
                                                                                            + " – "
                                                                                            + p
                                                                                                    .getType());
                                                                            chk.setSelected(
                                                                                    selectedParcels
                                                                                            .contains(
                                                                                                    p));
                                                                            setGraphic(chk);
                                                                        }
                                                                    }
                                                                });
                                                VBox parcelBox =
                                                        new VBox(8, parcelSearch, parcelList);
                                                parcelBox.setPadding(new Insets(10));
                                                tabPane.getTabs()
                                                        .add(new Tab("Parcels", parcelBox));

                                                // Courier tab
                                                CustomTextField courierSearch =
                                                        new CustomTextField();
                                                courierSearch.setPromptText("Search couriers...");
                                                courierSearch
                                                        .textProperty()
                                                        .addListener(
                                                                (obs, old, nw) -> {
                                                                    filteredCouriers.setPredicate(
                                                                            c ->
                                                                                    nw == null
                                                                                            || nw
                                                                                                    .isEmpty()
                                                                                            || c.getName()
                                                                                                    .toLowerCase()
                                                                                                    .contains(
                                                                                                            nw
                                                                                                                    .toLowerCase()));
                                                                });
                                                ListView<Courier> courierList =
                                                        new ListView<>(filteredCouriers);
                                                courierList.setPrefHeight(180);
                                                courierList
                                                        .getSelectionModel()
                                                        .setSelectionMode(SelectionMode.SINGLE);
                                                courierList.setCellFactory(
                                                        tv ->
                                                                new ListCell<>() {
                                                                    @Override
                                                                    protected void updateItem(
                                                                            Courier c,
                                                                            boolean empty) {
                                                                        super.updateItem(c, empty);
                                                                        setText(
                                                                                empty || c == null
                                                                                        ? null
                                                                                        : c
                                                                                                .getName());
                                                                    }
                                                                });
                                                VBox courierBox =
                                                        new VBox(8, courierSearch, courierList);
                                                courierBox.setPadding(new Insets(10));
                                                tabPane.getTabs()
                                                        .add(new Tab("Courier", courierBox));

                                                // --- Scrollable wrapper ---
                                                VBox content = new VBox(20, formBox, tabPane);
                                                ScrollPane scrollPane = new ScrollPane(content);
                                                scrollPane.setFitToWidth(true);
                                                scrollPane.setMaxHeight(600);
                                                StackPane dialogStackPane = new StackPane();
                                                NotificationPopup dialogNotification =
                                                        new NotificationPopup(dialogStackPane);
                                                dialogStackPane.getChildren().add(scrollPane);
                                                dialog.getDialogPane().setContent(dialogStackPane);

                                                // --- Handle Create button using ShipmentBuilder
                                                // ---
                                                Button createButton =
                                                        (Button)
                                                                dialog.getDialogPane()
                                                                        .lookupButton(createType);
                                                createButton.addEventFilter(
                                                        ActionEvent.ACTION,
                                                        event -> {
                                                            try {
                                                                // Create addresses with all 5
                                                                // fields
                                                                Address srcAddress =
                                                                        new Address(
                                                                                srcStreet.getText(),
                                                                                srcCity.getText(),
                                                                                srcState.getText(),
                                                                                srcPostalCode
                                                                                        .getText(),
                                                                                srcCountry
                                                                                        .getText());
                                                                Address destinationAddress =
                                                                        new Address(
                                                                                dstStreet.getText(),
                                                                                dstCity.getText(),
                                                                                dstState.getText(),
                                                                                dstPostalCode
                                                                                        .getText(),
                                                                                dstCountry
                                                                                        .getText());

                                                                // Convert selected parcels to Map
                                                                Map<String, Parcel> parcelsMap =
                                                                        new HashMap<>();
                                                                selectedParcels.forEach(
                                                                        p ->
                                                                                parcelsMap.put(
                                                                                        p.getId(),
                                                                                        p));

                                                                // Get current date
                                                                Date now = new Date();

                                                                // Create ShipmentBuilder
                                                                ShipmentBuilder shipmentBuilder =
                                                                        new ShipmentBuilder(
                                                                                appState
                                                                                        .getShipmentService());

                                                                // Handle customs information for
                                                                // international shipments
                                                                if ("International"
                                                                        .equals(
                                                                                typeCombo
                                                                                        .getValue())) {
                                                                    if (taxCode.getText()
                                                                                    .trim()
                                                                                    .isEmpty()
                                                                            || taxDocPath
                                                                                    .getText()
                                                                                    .trim()
                                                                                    .isEmpty()) {
                                                                        throw new IllegalArgumentException(
                                                                                "Tax code and tax document are required for international shipments");
                                                                    }

                                                                    CustomsInformation customsInfo =
                                                                            new CustomsInformation(
                                                                                    taxCode.getText()
                                                                                            .trim(),
                                                                                    taxDocPath
                                                                                            .getText()
                                                                                            .trim());
                                                                    shipmentBuilder
                                                                            .setCustomsInformation(
                                                                                    customsInfo);
                                                                }

                                                                // Build the shipment
                                                                Shipment sh =
                                                                        shipmentBuilder.build(
                                                                                typeCombo
                                                                                        .getValue()
                                                                                        .toUpperCase(),
                                                                                srcAddress,
                                                                                destinationAddress,
                                                                                parcelsMap,
                                                                                now,
                                                                                now,
                                                                                senderName
                                                                                        .getText(),
                                                                                senderPhone
                                                                                        .getText(),
                                                                                recipientName
                                                                                        .getText(),
                                                                                recipientPhone
                                                                                        .getText());

                                                                Courier selectedCourier =
                                                                        courierList
                                                                                .getSelectionModel()
                                                                                .getSelectedItem();
                                                                if (selectedCourier != null) {
                                                                    s.setAssignedCourier(
                                                                            selectedCourier);
                                                                }

                                                                // Save the shipment
                                                                appState.getShipmentService()
                                                                        .updateShipment(sh);
                                                                refreshTable();
                                                                parentController.showNotification(
                                                                        "Shipment updated successfully",
                                                                        NotificationType.SUCCESS);
                                                                dialog.close();

                                                            } catch (Exception ex) {
                                                                event.consume(); // keep dialog open
                                                                dialogNotification.show(
                                                                        ex.getMessage(),
                                                                        NotificationType.ERROR);
                                                            }
                                                        });

                                                dialog.show();
                                            } catch (Exception err) {
                                                parentController.showNotification(
                                                        err.getMessage(), NotificationType.ERROR);
                                            }
                                        });

                                btnEdit.getStyleClass().addAll(Styles.BUTTON_ICON, Styles.FLAT);
                                btnDelete.setOnAction(
                                        e -> {
                                            Shipment s = getTableView().getItems().get(getIndex());
                                            String sTrackingNumber = s.getTrackingNumber();
                                            var alert = new Alert(AlertType.WARNING);
                                            alert.setTitle("Deleting Shipment");
                                            alert.setHeaderText("WARNING: Deleting Shipment");
                                            alert.setContentText(
                                                    "Are you sure want to delete this shipment? (Changes cannot be reverted)\n\nShipment Number: "
                                                            + sTrackingNumber);

                                            ButtonType yesBtn =
                                                    new ButtonType("Yes", ButtonData.YES);
                                            ButtonType noBtn = new ButtonType("No", ButtonData.NO);
                                            ButtonType cancelBtn =
                                                    new ButtonType(
                                                            "Cancel", ButtonData.CANCEL_CLOSE);

                                            alert.getButtonTypes().setAll(noBtn, yesBtn, cancelBtn);
                                            alert.initOwner(getScene().getWindow());

                                            // showAndWait blocks until user makes a choice
                                            Optional<ButtonType> result = alert.showAndWait();

                                            if (result.isPresent()
                                                    && result.get().getButtonData()
                                                            == ButtonData.YES) {
                                                try {

                                                    appState.getShipmentService()
                                                            .deleteShipment(s.getId());

                                                } catch (Exception err) {
                                                    parentController.showNotification(
                                                            "Error!\n\n" + err.getMessage(),
                                                            NotificationType.ERROR);
                                                }

                                                parentController.showNotification(
                                                        "Success!\n\nShipment "
                                                                + sTrackingNumber
                                                                + " deleted",
                                                        NotificationType.SUCCESS);

                                                refreshTable();
                                            }
                                        });
                                btnDelete.getStyleClass().addAll(Styles.BUTTON_ICON, Styles.FLAT);
                            }

                            @Override
                            protected void updateItem(Void item, boolean empty) {
                                super.updateItem(item, empty);
                                setGraphic(empty ? null : container);
                            }
                        });

        // row click listener
        tableView.setRowFactory(
                tv -> {
                    TableRow<Shipment> row = new TableRow<>();
                    row.setOnMouseClicked(
                            ev -> {
                                if (!row.isEmpty()
                                        && ev.getButton() == MouseButton.PRIMARY
                                        && ev.getClickCount() == 1) {

                                    Shipment s = row.getItem();
                                    ModalBox modalBox = new ModalBox("#modalPane");

                                    // Title
                                    Label title =
                                            new Label(
                                                    "Shipment Tracking: " + s.getTrackingNumber());
                                    title.getStyleClass().add("page-header");
                                    Label badge =
                                            new Label(
                                                    Arrays.stream(s.getStatus().name().split("_"))
                                                            .map(
                                                                    word -> {
                                                                        String lower =
                                                                                word.toLowerCase();
                                                                        return Character
                                                                                        .toUpperCase(
                                                                                                lower
                                                                                                        .charAt(
                                                                                                                0))
                                                                                + lower.substring(
                                                                                        1);
                                                                    })
                                                            .collect(Collectors.joining(" ")));
                                    badge.setStyle(getBadgeStyle(s.getStatus()));

                                    // Info grid
                                    GridPane infoGrid = new GridPane();
                                    infoGrid.setHgap(8);
                                    infoGrid.setVgap(8);
                                    infoGrid.add(new Label("Tracking Number"), 0, 0);
                                    infoGrid.add(new Label(s.getTrackingNumber()), 1, 0);
                                    infoGrid.add(new Label("Status"), 0, 1);
                                    infoGrid.add(badge, 1, 1);
                                    infoGrid.add(new Label("Courier"), 0, 2);
                                    infoGrid.add(new Label(s.getAssignedCourierName()), 1, 2);
                                    infoGrid.add(new Label("Date created"), 0, 3);
                                    infoGrid.add(
                                            new Label(DATE_FORMAT.format(s.getCreatedDate())),
                                            1,
                                            3);
                                    infoGrid.add(new Label("Date updated"), 0, 4);
                                    infoGrid.add(
                                            new Label(DATE_FORMAT.format(s.getCreatedDate())),
                                            1,
                                            4);
                                    infoGrid.add(new Label("Type"), 0, 5);
                                    infoGrid.add(new Label(s.getShipmentType()), 1, 5);

                                    // Right side
                                    infoGrid.add(new Label("Sender Name"), 2, 0);
                                    infoGrid.add(new Label(s.getSenderName()), 3, 0);
                                    infoGrid.add(new Label("Sender Phone"), 2, 1);
                                    infoGrid.add(new Label(s.getSenderPhoneNumber()), 3, 1);
                                    infoGrid.add(new Label("Sender Address"), 2, 2);
                                    infoGrid.add(new Label(s.getSourceAddress().toString()), 3, 2);
                                    infoGrid.add(new Label("Destination Name"), 2, 3);
                                    infoGrid.add(new Label(s.getSenderName()), 3, 3);
                                    infoGrid.add(new Label("Destionation Phone"), 2, 4);
                                    infoGrid.add(new Label(s.getSenderPhoneNumber()), 3, 4);
                                    infoGrid.add(new Label("Destination Address"), 2, 5);
                                    infoGrid.add(
                                            new Label(s.getDestinationAddress().toString()), 3, 5);

                                    if (s.getShipmentType() == "INTERNATIONAL") {
                                        InternationalShipment intShipment =
                                                (InternationalShipment) s;
                                        infoGrid.add(new Label("Tax Code"), 0, 6);
                                        infoGrid.add(
                                                new Label(
                                                        intShipment
                                                                .getCustomsInformation()
                                                                .getTaxCode()),
                                                1,
                                                6);
                                        infoGrid.add(new Label("Tax Document"), 2, 6);
                                        infoGrid.add(
                                                new Label(
                                                        intShipment
                                                                .getCustomsInformation()
                                                                .getTaxDocumentPath()),
                                                3,
                                                6);
                                    }

                                    // --- PARCEL TABLE ---
                                    Label parcelLabel = new Label("Parcel List");
                                    TableView<Parcel> parcelTable = new TableView<>();
                                    parcelTable.setColumnResizePolicy(
                                            TableView.CONSTRAINED_RESIZE_POLICY);

                                    TableColumn<Parcel, String> colId =
                                            new TableColumn<>("Parcel ID");
                                    colId.setCellValueFactory(
                                            p -> {
                                                Parcel px = p.getValue();
                                                return new SimpleStringProperty(
                                                        px != null ? px.getId() : "");
                                            });
                                    colId.setPrefWidth(115);

                                    TableColumn<Parcel, String> colDimension =
                                            new TableColumn<>("Dimension");
                                    colDimension.setCellValueFactory(
                                            p -> {
                                                Parcel px = p.getValue();
                                                String dims = "";
                                                if (px != null && px.getDimension() != null) {
                                                    dims = px.getDimension().toString();
                                                }
                                                return new SimpleStringProperty(dims);
                                            });
                                    colDimension.setPrefWidth(200);

                                    TableColumn<Parcel, String> colWeight =
                                            new TableColumn<>("Weight");

                                    colWeight.setCellValueFactory(
                                            p -> {
                                                Parcel px = p.getValue();
                                                String w = px != null ? px.getWeight() + " g" : "";
                                                return new SimpleStringProperty(w);
                                            });
                                    colWeight.setPrefWidth(100);

                                    TableColumn<Parcel, String> colType = new TableColumn<>("Type");
                                    colType.setCellValueFactory(
                                            p -> {
                                                Parcel px = p.getValue();
                                                return new SimpleStringProperty(
                                                        px != null && px.getType() != null
                                                                ? px.getType()
                                                                : "");
                                            });
                                    colType.setPrefWidth(145);

                                    parcelTable
                                            .getColumns()
                                            .addAll(colId, colDimension, colWeight, colType);
                                    ObservableList<Parcel> parcelData =
                                            FXCollections.observableArrayList(
                                                    s.getParcels().values());
                                    parcelTable.setItems(parcelData);

                                    VBox parcelBox = new VBox(4, parcelLabel, parcelTable);
                                    parcelBox.setPrefWidth(560);
                                    parcelBox.setPrefHeight(300);
                                    VBox.setVgrow(parcelTable, Priority.ALWAYS);

                                    // --- LOG STATUS TABLE ---
                                    Label logLabel = new Label("Log Status");
                                    TableView<LogStatus> logTable = new TableView<>();
                                    logTable.setColumnResizePolicy(
                                            TableView.CONSTRAINED_RESIZE_POLICY);

                                    TableColumn<LogStatus, LocalDateTime> logDate =
                                            new TableColumn<>("Datetime");
                                    logDate.setCellValueFactory(
                                            p -> {
                                                LogStatus lg = p.getValue();
                                                return new SimpleObjectProperty<>(
                                                        lg != null ? lg.getTimestamp() : null);
                                            });
                                    logDate.setPrefWidth(180);

                                    TableColumn<LogStatus, String> logStatusCol =
                                            new TableColumn<>("Status");
                                    logStatusCol.setCellValueFactory(
                                            p -> {
                                                LogStatus lg = p.getValue();
                                                if (lg != null && lg.getStatus() != null) {
                                                    String pretty =
                                                            Arrays.stream(
                                                                            lg.getStatus()
                                                                                    .name()
                                                                                    .split("_"))
                                                                    .map(
                                                                            w ->
                                                                                    Character
                                                                                                    .toUpperCase(
                                                                                                            w
                                                                                                                    .charAt(
                                                                                                                            0))
                                                                                            + w.substring(
                                                                                                            1)
                                                                                                    .toLowerCase())
                                                                    .collect(
                                                                            Collectors.joining(
                                                                                    " "));
                                                    return new SimpleStringProperty(pretty);
                                                }
                                                return new SimpleStringProperty("");
                                            });

                                    logStatusCol.setPrefWidth(180);

                                    TableColumn<LogStatus, String> logMessage =
                                            new TableColumn<>("Message");
                                    logMessage.setCellValueFactory(
                                            p -> {
                                                LogStatus lg = p.getValue();
                                                return new SimpleStringProperty(
                                                        lg != null && lg.getMessage() != null
                                                                ? lg.getMessage()
                                                                : "");
                                            });
                                    logMessage.setPrefWidth(200);

                                    logTable.getColumns().addAll(logDate, logStatusCol, logMessage);
                                    ObservableList<LogStatus> logs =
                                            FXCollections.observableArrayList(s.getLogStatusList());
                                    logTable.setItems(logs);

                                    VBox logBox = new VBox(4, logLabel, logTable);
                                    logBox.setPrefWidth(560);
                                    logBox.setPrefHeight(300);
                                    VBox.setVgrow(logTable, Priority.ALWAYS);

                                    // Wrap up
                                    VBox content = new VBox(24, title, infoGrid, parcelBox, logBox);
                                    content.setPadding(new Insets(16));
                                    content.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                                    VBox.setMargin(parcelBox, new Insets(24, 0, 0, 0));

                                    modalBox.addContent(content);
                                    modalPane.show(modalBox);
                                }
                            });
                    return row;
                });

        pagination.setCurrentPageIndex(0);
        refreshTable();
    }

    private Node createPage(int pageIndex) {
        int from = pageIndex * ROWS_PER_PAGE;
        int to = Math.min(from + ROWS_PER_PAGE, allShipments.size());
        tableView.setItems(FXCollections.observableArrayList(allShipments.subList(from, to)));
        return new StackPane();
    }

    private String getBadgeStyle(ShipmentStatus status) {
        return switch (status) {
            case WAITING_CONFIRMATION ->
                    "-fx-background-color: -color-warning-muted; -fx-text-fill: -color-warning-fg; -fx-padding: 3 6; -fx-background-radius: 4;";
            case PROCESSING ->
                    "-fx-background-color: -color-bg-subtle; -fx-text-fill: -color-fg-default; -fx-padding: 3 6; -fx-background-radius: 4;";
            case WAITING_COURIER ->
                    "-fx-background-color: -color-warning-subtle; -fx-text-fill: -color-warning-fg; -fx-padding: 3 6; -fx-background-radius: 4;";
            case SHIPPED ->
                    "-fx-background-color: -color-accent-subtle; -fx-text-fill: -color-accent-fg; -fx-padding: 3 6; -fx-background-radius: 4;";
            case ARRIVED_AT_DESTINATION ->
                    "-fx-background-color: -color-success-subtle; -fx-text-fill: -color-success-fg; -fx-padding: 3 6; -fx-background-radius: 4;";
            case FAILED ->
                    "-fx-background-color: -color-danger-subtle; -fx-text-fill: -color-danger-fg; -fx-padding: 3 6; -fx-background-radius: 4;";
        };
    }

    private ShipmentStatus getShipmentStatus(String status) {
        if (status == null) {
            return null; // or a default status
        }
        return switch (status) {
            case "Waiting Confirmation" -> ShipmentStatus.WAITING_CONFIRMATION;
            case "Processing" -> ShipmentStatus.PROCESSING;
            case "Waiting Courier" -> ShipmentStatus.WAITING_COURIER;
            case "Shipped" -> ShipmentStatus.SHIPPED;
            case "Arrived At Destination" -> ShipmentStatus.ARRIVED_AT_DESTINATION;
            case "Failed" -> ShipmentStatus.FAILED;
            default -> null;
        };
    }

    private void refreshTable() {
        allShipments.clear();
        try {
            allShipments.addAll(appState.getShipmentService().getAllForRefresh());
        } catch (Exception e) {
            parentController.showNotification(e.getMessage(), NotificationType.ERROR);
        }
        pagination.setDisable(allShipments.size() == 0);
        // recompute pagination & refresh
        int oldIndex = pagination.getCurrentPageIndex();
        setupPagination(); // updates pageCount and factory
        // make sure we’re not past the last page:
        int newPageIndex = Math.min(oldIndex, pagination.getPageCount() - 1);
        pagination.setCurrentPageIndex(newPageIndex);
    }

    private void applyFilter(String prompt, String shipmentType, String shipmentStatus) {

        try {
            ShipmentStatus curStatusFilter = getShipmentStatus(statusFilter.getValue());
            Collection<Shipment> allShipmentsTemp =
                    appState.getShipmentService().getAllShipmentsAsList();

            ShipmentSearcherImpl<Shipment> searcher = new ShipmentSearcherImpl<>(allShipmentsTemp);

            SearchCriteria.Builder searchBuilder = new SearchCriteria.Builder();

            if (!prompt.equals("")) {
                searchBuilder.withTextQuery(prompt);
            }
            if (curStatusFilter != null) {
                searchBuilder.withStatusFilter(curStatusFilter);
            }
            if (shipmentType != null
                    && (shipmentType == "Domestic" || shipmentType == "International")) {
                searchBuilder.withShipmentTypeFilter(shipmentType);
            }

            SearchCriteria criteria = searchBuilder.build();
            Collection<? extends Shipment> results = searcher.search(criteria);
            allShipments.setAll(results);

            // recompute pagination & refresh
            int oldIndex = pagination.getCurrentPageIndex();
            setupPagination(); // updates pageCount and factory
            // make sure we’re not past the last page:
            int newPageIndex = Math.min(oldIndex, pagination.getPageCount() - 1);
            pagination.setCurrentPageIndex(newPageIndex);
        } catch (Exception e) {
            parentController.showNotification(e.getMessage(), NotificationType.ERROR);
        }
    }
}
