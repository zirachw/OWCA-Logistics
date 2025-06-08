package org.labpro.ctf.gui.controllers;

import atlantafx.base.controls.CustomTextField;
import atlantafx.base.controls.ModalPane;
import atlantafx.base.theme.Styles;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.kordamp.ikonli.javafx.FontIcon;
import org.labpro.ctf.gui.components.NotificationPopup;
import org.labpro.ctf.gui.components.NotificationPopup.NotificationType;
import org.labpro.ctf.model.Dimension;
import org.labpro.ctf.model.builder.ParcelBuilder;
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

        createBtn.setOnAction(
                e -> {
                    try {
                        Dialog<Parcel> dialog = new Dialog<>();
                        dialog.setTitle("Add New Parcel");
                        dialog.getDialogPane().setMinWidth(500);
                        dialog.getDialogPane().setMaxHeight(400);
                        ButtonType createType =
                                new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
                        dialog.getDialogPane()
                                .getButtonTypes()
                                .addAll(
                                        createType,
                                        new ButtonType(
                                                "Cancel", ButtonBar.ButtonData.CANCEL_CLOSE));

                        // --- Form fields ---
                        // Left column - Personal Information
                        Spinner<Double> lengthSpinner = createPositiveDoubleSpinner(1.0, 1000);
                        Spinner<Double> widthSpinner = createPositiveDoubleSpinner(1.0, 1000);
                        Spinner<Double> heightSpinner = createPositiveDoubleSpinner(1.0, 1000);
                        Spinner<Double> weightSpinner = createPositiveDoubleSpinner(1.0, 1000000);

                        CustomTextField parcelType = new CustomTextField();
                        parcelType.setPromptText("e.g., 'box', 'envelope'");
                        parcelType.setLeft(new FontIcon("mdi2p-package-variant"));

                        // --- Grid layout for form ---
                        GridPane leftGrid = new GridPane();
                        leftGrid.setHgap(10);
                        leftGrid.setVgap(12);
                        leftGrid.add(new Label("Length (cm)"), 0, 0);
                        leftGrid.add(lengthSpinner, 1, 0);
                        leftGrid.add(new Label("Width (cm)"), 0, 1);
                        leftGrid.add(widthSpinner, 1, 1);
                        leftGrid.add(new Label("Height (cm)"), 0, 2);
                        leftGrid.add(heightSpinner, 1, 2);
                        leftGrid.add(new Label("Weight (g)"), 0, 3);
                        leftGrid.add(weightSpinner, 1, 3);
                        leftGrid.add(new Label("Type"), 0, 4);
                        leftGrid.add(parcelType, 1, 4);

                        HBox formBox = new HBox(40, leftGrid);
                        formBox.setPadding(new Insets(20));

                        // --- Scrollable wrapper ---
                        VBox content = new VBox(20, formBox);
                        ScrollPane scrollPane = new ScrollPane(content);
                        scrollPane.setFitToWidth(true);
                        scrollPane.setMaxHeight(600);
                        StackPane dialogStackPane = new StackPane();
                        NotificationPopup dialogNotification =
                                new NotificationPopup(dialogStackPane);
                        dialogStackPane.getChildren().add(scrollPane);
                        dialog.getDialogPane().setContent(dialogStackPane);

                        Button createButton =
                                (Button) dialog.getDialogPane().lookupButton(createType);
                        createButton.addEventFilter(
                                ActionEvent.ACTION,
                                event -> {
                                    try {

                                        ParcelBuilder parcelBuilder =
                                                new ParcelBuilder(appState.getParcelService());

                                        Parcel p =
                                                parcelBuilder.build(
                                                        lengthSpinner.getValue(),
                                                        widthSpinner.getValue(),
                                                        heightSpinner.getValue(),
                                                        weightSpinner.getValue(),
                                                        parcelType.getText());

                                        appState.getParcelService().createParcel(p);

                                        refreshTable();
                                        parentController.showNotification(
                                                "Parcel created successfully",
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
                                            try {
                                                Dialog<Parcel> dialog = new Dialog<>();
                                                dialog.setTitle("Edit Parcel");
                                                dialog.getDialogPane().setMinWidth(500);
                                                dialog.getDialogPane().setMaxHeight(400);
                                                ButtonType createType =
                                                        new ButtonType(
                                                                "Edit",
                                                                ButtonBar.ButtonData.OK_DONE);
                                                dialog.getDialogPane()
                                                        .getButtonTypes()
                                                        .addAll(
                                                                createType,
                                                                new ButtonType(
                                                                        "Cancel",
                                                                        ButtonBar.ButtonData
                                                                                .CANCEL_CLOSE));

                                                // --- Form fields ---
                                                // Left column - Personal Information
                                                Dimension parcelDimension = p.getDimension();
                                                Spinner<Double> lengthSpinner =
                                                        createPositiveDoubleSpinner(
                                                                parcelDimension.getLength(), 1000);
                                                Spinner<Double> widthSpinner =
                                                        createPositiveDoubleSpinner(
                                                                parcelDimension.getWidth(), 1000);
                                                Spinner<Double> heightSpinner =
                                                        createPositiveDoubleSpinner(
                                                                parcelDimension.getHeight(), 1000);
                                                Spinner<Double> weightSpinner =
                                                        createPositiveDoubleSpinner(
                                                                p.getWeight(), 1000000);

                                                CustomTextField parcelType = new CustomTextField();
                                                parcelType.setPromptText("e.g., 'box', 'envelope'");
                                                parcelType.setText(p.getType());
                                                parcelType.setLeft(
                                                        new FontIcon("mdi2p-package-variant"));

                                                // --- Grid layout for form ---
                                                GridPane leftGrid = new GridPane();
                                                leftGrid.setHgap(10);
                                                leftGrid.setVgap(12);
                                                leftGrid.add(new Label("Length (cm)"), 0, 0);
                                                leftGrid.add(lengthSpinner, 1, 0);
                                                leftGrid.add(new Label("Width (cm)"), 0, 1);
                                                leftGrid.add(widthSpinner, 1, 1);
                                                leftGrid.add(new Label("Height (cm)"), 0, 2);
                                                leftGrid.add(heightSpinner, 1, 2);
                                                leftGrid.add(new Label("Weight (g)"), 0, 3);
                                                leftGrid.add(weightSpinner, 1, 3);
                                                leftGrid.add(new Label("Type"), 0, 4);
                                                leftGrid.add(parcelType, 1, 4);

                                                HBox formBox = new HBox(40, leftGrid);
                                                formBox.setPadding(new Insets(20));

                                                // --- Scrollable wrapper ---
                                                VBox content = new VBox(20, formBox);
                                                ScrollPane scrollPane = new ScrollPane(content);
                                                scrollPane.setFitToWidth(true);
                                                scrollPane.setMaxHeight(600);
                                                StackPane dialogStackPane = new StackPane();
                                                NotificationPopup dialogNotification =
                                                        new NotificationPopup(dialogStackPane);
                                                dialogStackPane.getChildren().add(scrollPane);
                                                dialog.getDialogPane().setContent(dialogStackPane);

                                                Button createButton =
                                                        (Button)
                                                                dialog.getDialogPane()
                                                                        .lookupButton(createType);
                                                createButton.addEventFilter(
                                                        ActionEvent.ACTION,
                                                        event -> {
                                                            try {

                                                                ParcelBuilder parcelBuilder =
                                                                        new ParcelBuilder(
                                                                                appState
                                                                                        .getParcelService());

                                                                Parcel parcel =
                                                                        parcelBuilder.build(
                                                                                p.getId(),
                                                                                lengthSpinner
                                                                                        .getValue(),
                                                                                widthSpinner
                                                                                        .getValue(),
                                                                                heightSpinner
                                                                                        .getValue(),
                                                                                weightSpinner
                                                                                        .getValue(),
                                                                                parcelType
                                                                                        .getText());

                                                                appState.getParcelService()
                                                                        .updateParcel(parcel);

                                                                refreshTable();
                                                                parentController.showNotification(
                                                                        "Parcel updated successfully",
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
            tableView.refresh();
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

    private Spinner<Double> createPositiveDoubleSpinner(double initialValue, double maxValue) {
        SpinnerValueFactory.DoubleSpinnerValueFactory factory =
                new SpinnerValueFactory.DoubleSpinnerValueFactory(1.0, maxValue, initialValue, 0.1);

        Spinner<Double> spinner = new Spinner<>(factory);
        spinner.setEditable(true);

        StringConverter<Double> converter = factory.getConverter();

        TextFormatter<Double> formatter =
                new TextFormatter<>(
                        converter,
                        factory.getValue(),
                        change -> {
                            String text = change.getControlNewText();
                            if (text.isEmpty()) {
                                return change; // allow clearing so user can type
                            }
                            try {
                                double val = Double.parseDouble(text);
                                return val >= 0.0 ? change : null;
                            } catch (NumberFormatException ex) {
                                return null;
                            }
                        });

        spinner.getEditor().setTextFormatter(formatter);
        factory.valueProperty().bindBidirectional(formatter.valueProperty());

        return spinner;
    }
}
