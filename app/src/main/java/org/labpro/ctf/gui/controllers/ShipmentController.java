package org.labpro.ctf.gui.controllers;

import atlantafx.base.theme.Styles;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import org.kordamp.ikonli.javafx.FontIcon;
import org.labpro.ctf.model.shipment.*;

public class ShipmentController {

    private static final int ROWS_PER_PAGE = 10;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd-MM-yyyy");

    @FXML private TextField searchField;
    @FXML private Button createBtn;
    @FXML private ComboBox<String> typeFilter;
    @FXML private ComboBox<String> statusFilter;
    @FXML private TableView<Shipment> tableView;
    @FXML private TableColumn<Shipment, String> colTracking;
    @FXML private TableColumn<Shipment, String> colDestination;
    @FXML private TableColumn<Shipment, String> colType;
    @FXML private TableColumn<Shipment, ShipmentStatus> colStatus;
    @FXML private TableColumn<Shipment, Date> colCreated;
    @FXML private TableColumn<Shipment, Date> colUpdated;
    @FXML private TableColumn<Shipment, Void> colAction;
    @FXML private Pagination pagination;

    private final ObservableList<Shipment> allShipments = FXCollections.observableArrayList();

    private MainController parentController;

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
        createBtn.getStyleClass().addAll(Styles.BUTTON_OUTLINED, Styles.SUCCESS);

        createBtn.setStyle("-fx-background-color: -color-success-subtle;");

        // populate filters
        typeFilter.getItems().addAll("All", "Domestic", "International");
        statusFilter
                .getItems()
                .addAll(
                        "All",
                        "WAITING_CONFIRMATION",
                        "PROCESSING",
                        "WAITING_COURIER",
                        "SHIPPED",
                        "ARRIVED_AT_DESTINATION",
                        "FAILED");
        // typeFilter.getSelectionModel().selectFirst();
        // statusFilter.getSelectionModel().selectFirst();

        // load (dummy) data
        loadDummyData();

        // set up table columns
        colTracking.setCellValueFactory(new PropertyValueFactory<>("trackingNumber"));
        colDestination.setCellValueFactory(new PropertyValueFactory<>("destination"));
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
                                    Label badge = new Label(status.name().replace('_', ' '));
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
                                            System.out.println(
                                                    "Edit clicked: " + s.getTrackingNumber());
                                        });
                                btnEdit.getStyleClass().addAll(Styles.BUTTON_ICON, Styles.FLAT);
                                btnDelete.setOnAction(
                                        e -> {
                                            Shipment s = getTableView().getItems().get(getIndex());
                                            var alert = new Alert(AlertType.WARNING);
                                            alert.setTitle("Deleting Shipment");
                                            alert.setHeaderText("WARNING: Deleting Shipment");
                                            alert.setContentText(
                                                    "Are you sure want to delete this shipment? (Changes cannot be reverted)\n\nShipment Number: "
                                                            + s.getTrackingNumber());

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
                                                // remove from master list
                                                allShipments.remove(s);

                                                // recompute pagination & refresh
                                                int oldIndex = pagination.getCurrentPageIndex();
                                                setupPagination(); // updates pageCount and factory
                                                // make sure we’re not past the last page:
                                                int newPageIndex =
                                                        Math.min(
                                                                oldIndex,
                                                                pagination.getPageCount() - 1);
                                                pagination.setCurrentPageIndex(newPageIndex);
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
                                    System.out.println("Row clicked: " + s.getTrackingNumber());
                                }
                            });
                    return row;
                });

        setupPagination();
        pagination.setCurrentPageIndex(0);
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

    private void loadDummyData() {
        // simulate 95 shipments
        List<Shipment> dummy =
                IntStream.rangeClosed(1, 95)
                        .mapToObj(
                                i ->
                                        new DomesticShipment(
                                                "ID" + i,
                                                "SPX" + (694000000 + i),
                                                "Jl. Sekeloa No. " + i,
                                                ShipmentStatus.values()[
                                                        i % ShipmentStatus.values().length],
                                                new Date(),
                                                new Date(),
                                                "Sender",
                                                "1234",
                                                "Recipient",
                                                "5678"))
                        .collect(Collectors.toList());
        allShipments.addAll(dummy);
    }
}
