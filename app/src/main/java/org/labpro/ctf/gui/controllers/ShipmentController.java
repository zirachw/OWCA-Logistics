package org.labpro.ctf.gui.controllers;

import atlantafx.base.controls.CustomTextField;
import atlantafx.base.controls.ModalPane;
import atlantafx.base.layout.ModalBox;
import atlantafx.base.theme.Styles;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.Optional;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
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
import org.kordamp.ikonli.javafx.FontIcon;
import org.labpro.ctf.gui.components.NotificationPopup.NotificationType;
import org.labpro.ctf.model.Address;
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
                        // 1. Create the dialog
                        Dialog<Shipment> dialog = new Dialog<>();
                        dialog.setTitle("Create New Shipment");
                        dialog.getDialogPane()
                                .getButtonTypes()
                                .addAll(
                                        new ButtonType("Create", ButtonBar.ButtonData.OK_DONE),
                                        new ButtonType(
                                                "Cancel", ButtonBar.ButtonData.CANCEL_CLOSE));

                        // 2. Build form controls
                        GridPane form = new GridPane();
                        form.setHgap(10);
                        form.setVgap(12);
                        form.setPadding(new Insets(20));

                        // Text fields
                        TextField txtSenderName = new TextField();
                        TextField txtSenderPhone = new TextField();
                        TextField txtRecipientName = new TextField();
                        TextField txtRecipientPhone = new TextField();

                        // Address fields (you could group them in sub-panes or custom controls)
                        TextField txtSrcStreet = new TextField();
                        TextField txtSrcCity = new TextField();
                        TextField txtDstStreet = new TextField();
                        TextField txtDstCity = new TextField();

                        // Shipment type
                        ComboBox<String> cbType = new ComboBox<>();
                        cbType.getItems().addAll("Domestic", "International");
                        cbType.getSelectionModel().selectFirst();

                        // Parcels multi-select
                        ObservableList<Parcel> parcels =
                                FXCollections.observableArrayList(
                                        appState.getParcelService().getAllParcelsAsList());
                        ListView<Parcel> lvParcels = new ListView<>(parcels);
                        lvParcels.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
                        lvParcels.setCellFactory(
                                tv ->
                                        new ListCell<>() {
                                            @Override
                                            protected void updateItem(Parcel p, boolean empty) {
                                                super.updateItem(p, empty);
                                                setText(
                                                        empty || p == null
                                                                ? null
                                                                : p.getId() + " – " + p.getType());
                                            }
                                        });
                        lvParcels.setPrefHeight(120);

                        // Courier selection
                        ObservableList<Courier> couriers =
                                FXCollections.observableArrayList(
                                        appState.getCourierService().getAllCouriersAsList());
                        ComboBox<Courier> cbCourier = new ComboBox<>(couriers);
                        cbCourier.setCellFactory(
                                tv ->
                                        new ListCell<>() {
                                            @Override
                                            protected void updateItem(Courier c, boolean empty) {
                                                super.updateItem(c, empty);
                                                setText(empty || c == null ? null : c.getName());
                                            }
                                        });
                        cbCourier.setButtonCell(cbCourier.getCellFactory().call(null));

                        // Lay out labels and controls
                        int row = 0;
                        form.add(new Label("Sender Name"), 0, row);
                        form.add(txtSenderName, 1, row++);
                        form.add(new Label("Sender Phone"), 0, row);
                        form.add(txtSenderPhone, 1, row++);
                        form.add(new Label("Recipient Name"), 0, row);
                        form.add(txtRecipientName, 1, row++);
                        form.add(new Label("Recipient Phone"), 0, row);
                        form.add(txtRecipientPhone, 1, row++);
                        form.add(new Label("Source Street"), 0, row);
                        form.add(txtSrcStreet, 1, row++);
                        form.add(new Label("Source City"), 0, row);
                        form.add(txtSrcCity, 1, row++);
                        form.add(new Label("Destination Street"), 0, row);
                        form.add(txtDstStreet, 1, row++);
                        form.add(new Label("Destination City"), 0, row);
                        form.add(txtDstCity, 1, row++);
                        form.add(new Label("Shipment Type"), 0, row);
                        form.add(cbType, 1, row++);
                        form.add(new Label("Select Parcels"), 0, row);
                        form.add(lvParcels, 1, row++);
                        form.add(new Label("Assign Courier"), 0, row);
                        form.add(cbCourier, 1, row++);

                        dialog.getDialogPane().setContent(form);

                        // 3. Convert result to a Shipment when 'Create' is clicked
                        dialog.setResultConverter(
                                btn -> {
                                    if (btn.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                                        // Build source/dest Address
                                        Address src =
                                                new Address(
                                                        txtSrcStreet.getText(),
                                                        txtSrcCity.getText(),
                                                        "",
                                                        "",
                                                        "");
                                        Address dst =
                                                new Address(
                                                        txtDstStreet.getText(),
                                                        txtDstCity.getText(),
                                                        "",
                                                        "",
                                                        "");

                                        // Choose shipment class
                                        Shipment newShipment =
                                                cbType.getValue().equals("Domestic")
                                                        ? new DomesticShipment()
                                                        : new InternationalShipment();

                                        newShipment.setSenderName(txtSenderName.getText());
                                        newShipment.setSenderPhoneNumber(txtSenderPhone.getText());
                                        newShipment.setRecipientName(txtRecipientName.getText());
                                        newShipment.setRecipientPhoneNumber(
                                                txtRecipientPhone.getText());
                                        newShipment.setSourceAddress(src);
                                        newShipment.setDestinationAddress(dst);
                                        newShipment.setCreatedDate(new Date());
                                        newShipment.setUpdatedDate(new Date());
                                        newShipment.setStatus(ShipmentStatus.WAITING_CONFIRMATION);

                                        // Add selected parcels
                                        lvParcels
                                                .getSelectionModel()
                                                .getSelectedItems()
                                                .forEach(newShipment::addParcel);

                                        // Assign courier
                                        newShipment.setAssignedCourier(cbCourier.getValue());

                                        return newShipment;
                                    }
                                    return null;
                                });

                        // 4. Show and handle
                        Optional<Shipment> result = dialog.showAndWait();
                        result.ifPresent(
                                shipment -> {
                                    try {
                                        appState.getShipmentService().createShipment(shipment);
                                    } catch (Exception err) {
                                        parentController.showNotification(
                                                err.getMessage(), NotificationType.ERROR);
                                    }
                                });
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
                                btnEdit.setOnAction(
                                        e -> {
                                            Shipment s = getTableView().getItems().get(getIndex());

                                            Dialog<Void> dialog = new Dialog<>();
                                            dialog.setTitle("Edit Shipment");

                                            ButtonType closeButtonType =
                                                    new ButtonType(
                                                            "Close",
                                                            ButtonBar.ButtonData.CANCEL_CLOSE);
                                            dialog.getDialogPane()
                                                    .getButtonTypes()
                                                    .add(closeButtonType);

                                            VBox content = new VBox(10);
                                            content.setPadding(new Insets(10));
                                            content.getChildren()
                                                    .add(
                                                            new Label(
                                                                    "Editing Shipment: "
                                                                            + s
                                                                                    .getTrackingNumber()));

                                            dialog.getDialogPane().setContent(content);
                                            dialog.showAndWait();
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
                                                    "Tracking Pengiriman: "
                                                            + s.getTrackingNumber());
                                    title.getStyleClass().add("page-header");

                                    // Info grid
                                    GridPane infoGrid = new GridPane();
                                    infoGrid.setHgap(8);
                                    infoGrid.setVgap(8);
                                    infoGrid.add(new Label("Status"), 0, 0);
                                    infoGrid.add(new Label(s.getStatus().name()), 1, 0);
                                    infoGrid.add(new Label("Kurir"), 0, 1);
                                    infoGrid.add(new Label(s.getAssignedCourierName()), 1, 1);
                                    infoGrid.add(new Label("Pengirim"), 0, 2);
                                    infoGrid.add(new Label(s.getSourceAddress().toString()), 1, 2);
                                    infoGrid.add(new Label("Penerima"), 0, 3);
                                    infoGrid.add(
                                            new Label(s.getDestinationAddress().toString()), 1, 3);

                                    // --- PARCEL TABLE ---
                                    Label parcelLabel = new Label("List Parcel");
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
