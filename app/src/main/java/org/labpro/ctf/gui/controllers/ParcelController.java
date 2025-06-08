package org.labpro.ctf.gui.controllers;

import atlantafx.base.controls.CustomTextField;
import atlantafx.base.controls.ModalPane;
import atlantafx.base.theme.Styles;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Optional;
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
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;
import org.labpro.ctf.gui.components.NotificationPopup.NotificationType;
import org.labpro.ctf.model.Dimension;
import org.labpro.ctf.model.impl.ParcelSearcherImpl;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.search.ParcelSearchCriteria;
import org.labpro.ctf.state.AppState;

public class ParcelController {

    private static final int ROWS_PER_PAGE = 10;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private AppState appState = AppState.getInstance();

    @FXML private StackPane stackPane;
    @FXML private ModalPane modalPane;
    @FXML private CustomTextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Button createBtn;
    @FXML private TableView<Parcel> tableView;

    @FXML private TableColumn<Parcel, String> colParcelId;
    @FXML private TableColumn<Parcel, Dimension> colDimension;
    @FXML private TableColumn<Parcel, Double> colWeight;
    @FXML private TableColumn<Parcel, String> colType;
    @FXML private TableColumn<Parcel, Boolean> colStatus;
    @FXML private TableColumn<Parcel, Void> colActions;
    @FXML private Pagination pagination;

    private final ObservableList<Parcel> allParcels = FXCollections.observableArrayList();

    private MainController parentController;

    public MainController getParentController() {
        return parentController;
    }

    public void setParentController(MainController parentController) {
        this.parentController = parentController;
    }

    private void setupPagination() {
        int pageCount = (int) Math.ceil((double) allParcels.size() / ROWS_PER_PAGE);
        pagination.setPageCount(pageCount);
        pagination.setMaxPageIndicatorCount(pageCount);
        pagination.setPageFactory(this::createPage);
    }

    @FXML
    private void initialize() {
        appState.getParcelService()
                .addOnParcelModified(
                        event -> {
                            refreshTable();
                        });

        searchField.setLeft(new FontIcon("mdi2m-magnify"));

        createBtn.getStyleClass().addAll(Styles.BUTTON_OUTLINED, Styles.SUCCESS);

        createBtn.setStyle("-fx-background-color: -color-success-subtle;");

        statusFilter.getItems().addAll("All", "Registered", "Unregistered");

        statusFilter.setOnAction(
                e -> {
                    applyFilter(searchField.getText(), statusFilter.getValue());
                });

        searchField.setOnAction(
                e -> {
                    applyFilter(searchField.getText(), statusFilter.getValue());
                });

        // set up table columns
        colParcelId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDimension.setCellValueFactory(new PropertyValueFactory<>("Dimension"));
        colDimension.setCellFactory(
                col ->
                        new TableCell<Parcel, Dimension>() {
                            @Override
                            protected void updateItem(Dimension dimension, boolean empty) {
                                super.updateItem(dimension, empty);
                                if (empty || dimension == null) {
                                    setText(null);
                                    setGraphic(null);
                                } else {
                                    setText(dimension.toString());
                                }
                            }
                        });

        colWeight.setCellValueFactory(new PropertyValueFactory<>("weight"));
        colWeight.setCellFactory(
                col ->
                        new TableCell<Parcel, Double>() {
                            @Override
                            protected void updateItem(Double weight, boolean empty) {
                                super.updateItem(weight, empty);
                                if (empty || weight == null) {
                                    setText(null);
                                    setGraphic(null);
                                } else {
                                    setText(String.format("%.2f", weight));
                                }
                            }
                        });

        colType.setCellValueFactory(new PropertyValueFactory<>("type"));

        // status column with colored badge
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(
                tc ->
                        new TableCell<Parcel, Boolean>() {
                            @Override
                            protected void updateItem(Boolean status, boolean empty) {
                                super.updateItem(status, empty);
                                if (empty || status == null) {
                                    setText(null);
                                    setGraphic(null);
                                } else {
                                    Label badge = new Label(status ? "Registered" : "Unregistered");
                                    badge.setStyle(getBadgeStyle(status));
                                    setGraphic(badge);
                                }
                            }
                        });

        // action column with edit/delete icons
        colActions.setCellFactory(
                tc ->
                        new TableCell<Parcel, Void>() {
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
                                            Parcel p = getTableView().getItems().get(getIndex());

                                            Dialog<Void> dialog = new Dialog<>();
                                            dialog.setTitle("Edit Parcel");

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
                                                    .add(new Label("Editing Parcel: " + p.getId()));

                                            dialog.getDialogPane().setContent(content);
                                            dialog.showAndWait();
                                        });

                                btnEdit.getStyleClass().addAll(Styles.BUTTON_ICON, Styles.FLAT);
                                btnDelete.setOnAction(
                                        e -> {
                                            Parcel p = getTableView().getItems().get(getIndex());
                                            String pId = p.getId();
                                            var alert = new Alert(AlertType.WARNING);
                                            alert.setTitle("Deleting Parcel");
                                            alert.setHeaderText("WARNING: Deleting Parcel");
                                            alert.setContentText(
                                                    "Are you sure want to delete this Parcel? (Changes cannot be reverted)\n\nParcel ID: "
                                                            + pId);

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

                                                    appState.getParcelService()
                                                            .deleteParcel(p.getId());

                                                } catch (Exception err) {
                                                    parentController.showNotification(
                                                            "Error!\n\n" + err.getMessage(),
                                                            NotificationType.ERROR);
                                                }

                                                parentController.showNotification(
                                                        "Success!\n\nParcel " + pId + " deleted",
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
                    TableRow<Parcel> row = new TableRow<>();
                    row.setOnMouseClicked(
                            ev -> {
                                if (!row.isEmpty()
                                        && ev.getButton() == MouseButton.PRIMARY
                                        && ev.getClickCount() == 1) {
                                    // inside your row-click handler
                                    Parcel p = row.getItem();
                                    System.out.println("Parcel clicked: " + p.getId());
                                }
                            });
                    return row;
                });

        pagination.setCurrentPageIndex(0);
        refreshTable();
    }

    private Node createPage(int pageIndex) {
        int from = pageIndex * ROWS_PER_PAGE;
        int to = Math.min(from + ROWS_PER_PAGE, allParcels.size());
        tableView.setItems(FXCollections.observableArrayList(allParcels.subList(from, to)));
        return new StackPane();
    }

    private String getBadgeStyle(Boolean status) {
        return (status
                ? "-fx-background-color: -color-success-subtle; -fx-text-fill: -color-success-fg; -fx-padding: 3 6; -fx-background-radius: 4;"
                : "-fx-background-color: -color-danger-subtle; -fx-text-fill: -color-danger-fg; -fx-padding: 3 6; -fx-background-radius: 4;");
    }

    private void refreshTable() {
        allParcels.clear();
        try {
            allParcels.addAll(appState.getParcelService().getAllForRefresh());
        } catch (Exception e) {
            parentController.showNotification(e.getMessage(), NotificationType.ERROR);
        }
        pagination.setDisable(allParcels.size() == 0);
        // recompute pagination & refresh
        int oldIndex = pagination.getCurrentPageIndex();
        setupPagination(); // updates pageCount and factory
        // make sure we’re not past the last page:
        int newPageIndex = Math.min(oldIndex, pagination.getPageCount() - 1);
        pagination.setCurrentPageIndex(newPageIndex);
    }

    private void applyFilter(String prompt, String status) {

        try {
            Collection<Parcel> allParcelsTemp = appState.getParcelService().getAllParcelsAsList();

            ParcelSearcherImpl<Parcel> searcher = new ParcelSearcherImpl<>(allParcelsTemp);

            ParcelSearchCriteria.Builder searchBuilder = new ParcelSearchCriteria.Builder();

            if (!prompt.equals("")) {
                searchBuilder.withTextQuery(prompt);
            }

            if (status != null && (status == "Registered" || status == "Unregistered")) {
                searchBuilder.withStatusFilter(status);
            }

            ParcelSearchCriteria criteria = searchBuilder.build();
            Collection<? extends Parcel> results = searcher.search(criteria);
            allParcels.setAll(results);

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
