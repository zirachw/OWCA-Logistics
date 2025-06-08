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
import java.util.stream.Collectors;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import javafx.util.StringConverter;
import org.kordamp.ikonli.javafx.FontIcon;
import org.labpro.ctf.gui.components.NotificationPopup.NotificationType;
import org.labpro.ctf.model.Address;
import org.labpro.ctf.model.impl.ShipmentSearcherImpl;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.search.SearchCriteria;
import org.labpro.ctf.model.shipment.*;
import org.labpro.ctf.state.AppState;

public class CourierDashboard {

    private static final int ROWS_PER_PAGE = 10;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd-MM-yyyy");

    private AppState appState = AppState.getInstance();

    @FXML private ModalPane modalPane;
    @FXML private CustomTextField searchField;
    @FXML private ComboBox<String> typeFilter;
    @FXML private ComboBox<String> statusFilter;
    @FXML private TableView<Shipment> tableView;
    @FXML private TableColumn<Shipment, String> colTracking;
    @FXML private TableColumn<Shipment, Address> colDestination;
    @FXML private TableColumn<Shipment, String> colType;
    @FXML private TableColumn<Shipment, ShipmentStatus> colStatus;
    @FXML private TableColumn<Shipment, Date> colCreated;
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
        colCreated.setCellFactory(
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
        // action column with status combo + confirm button
        colAction.setCellFactory(
                tc ->
                        new TableCell<Shipment, Void>() {
                            private final ComboBox<ShipmentStatus> statusCombo = new ComboBox<>();
                            private final Button confirmBtn = new Button("Confirm");
                            private final HBox container = new HBox(8, statusCombo, confirmBtn);

                            {
                                // 1) install a StringConverter so the button part shows prettified
                                // text
                                statusCombo.setConverter(
                                        new StringConverter<>() {
                                            @Override
                                            public String toString(ShipmentStatus status) {
                                                if (status == null) return "";
                                                // split on underscore, capitalize each word, join
                                                // with spaces
                                                return Arrays.stream(status.name().split("_"))
                                                        .map(
                                                                w -> {
                                                                    String lower = w.toLowerCase();
                                                                    return Character.toUpperCase(
                                                                                    lower.charAt(0))
                                                                            + lower.substring(1);
                                                                })
                                                        .collect(Collectors.joining(" "));
                                            }

                                            @Override
                                            public ShipmentStatus fromString(String string) {
                                                // not needed unless you're editing free-form text
                                                return null;
                                            }
                                        });

                                // 2) also tell the drop-down list cells how to render
                                statusCombo.setCellFactory(
                                        lv ->
                                                new ListCell<>() {
                                                    @Override
                                                    protected void updateItem(
                                                            ShipmentStatus item, boolean empty) {
                                                        super.updateItem(item, empty);
                                                        setText(
                                                                empty || item == null
                                                                        ? null
                                                                        : statusCombo
                                                                                .getConverter()
                                                                                .toString(item));
                                                    }
                                                });

                                container.setAlignment(Pos.CENTER_LEFT);
                                setAlignment(Pos.CENTER);

                                statusCombo.setPrefWidth(140);
                                statusCombo
                                        .getStyleClass()
                                        .addAll(Styles.SMALL, Styles.BUTTON_OUTLINED);

                                confirmBtn.getStyleClass().addAll(Styles.SMALL);
                                confirmBtn.setOnAction(
                                        e -> {
                                            Shipment s = getTableView().getItems().get(getIndex());
                                            ShipmentStatus newStatus = statusCombo.getValue();

                                            Alert alert = new Alert(AlertType.CONFIRMATION);
                                            alert.setTitle("Confirm Status Change");
                                            alert.setHeaderText(
                                                    "Change status of “"
                                                            + s.getTrackingNumber()
                                                            + "”");
                                            try {
                                                alert.setContentText(
                                                        "Are you sure you want to change status\n"
                                                                + "from “"
                                                                + statusCombo
                                                                        .getConverter()
                                                                        .toString(
                                                                                appState.getShipmentService()
                                                                                        .getShipmentById(
                                                                                                s
                                                                                                        .getId())
                                                                                        .getStatus())
                                                                + "” to “"
                                                                + statusCombo
                                                                        .getConverter()
                                                                        .toString(newStatus)
                                                                + "”?");
                                            } catch (Exception ex) {
                                                parentController.showNotification(
                                                        ex.getMessage(), NotificationType.ERROR);
                                            }
                                            alert.initOwner(getTableView().getScene().getWindow());
                                            alert.showAndWait()
                                                    .ifPresent(
                                                            btnType -> {
                                                                if (btnType.getButtonData()
                                                                        == ButtonData.OK_DONE) {
                                                                    s.setStatus(newStatus);
                                                                    try {
                                                                        appState.getShipmentService()
                                                                                .updateShipment(s);
                                                                        if (newStatus
                                                                                == ShipmentStatus
                                                                                        .FAILED) {
                                                                            appState.getShipmentService()
                                                                                    .failShipment(
                                                                                            s
                                                                                                    .getId());
                                                                        }
                                                                    } catch (Exception err) {
                                                                        parentController
                                                                                .showNotification(
                                                                                        err
                                                                                                .getMessage(),
                                                                                        NotificationType
                                                                                                .ERROR);
                                                                        return;
                                                                    }
                                                                    refreshTable();
                                                                    parentController
                                                                            .showNotification(
                                                                                    "Success change status to "
                                                                                            + statusCombo
                                                                                                    .getConverter()
                                                                                                    .toString(
                                                                                                            newStatus),
                                                                                    NotificationType
                                                                                            .INFO);
                                                                }
                                                            });
                                        });
                            }

                            @Override
                            protected void updateItem(Void item, boolean empty) {
                                super.updateItem(item, empty);
                                if (empty) {
                                    setGraphic(null);
                                } else {
                                    Shipment s = getTableView().getItems().get(getIndex());
                                    // pre-select current status
                                    statusCombo.getSelectionModel().select(s.getStatus());
                                    try {
                                        statusCombo.setItems(
                                                FXCollections.observableArrayList(
                                                        appState.getShipmentService()
                                                                .getAllowedNextStatus(
                                                                        s.getStatus(), false)));
                                        setGraphic(container);
                                    } catch (Exception e) {
                                        parentController.showNotification(
                                                e.getMessage(), NotificationType.ERROR);
                                    }
                                }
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
            allShipments.addAll(
                    appState.getCourierService()
                            .getShipmentsByCourier(appState.getCurrentUser().getId()));
            tableView.refresh();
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
                    appState.getCourierService()
                            .getShipmentsByCourier(appState.getCurrentUser().getId());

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
