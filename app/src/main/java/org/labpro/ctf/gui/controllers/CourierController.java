package org.labpro.ctf.gui.controllers;

import atlantafx.base.controls.CustomTextField;
import atlantafx.base.controls.ModalPane;
import atlantafx.base.theme.Styles;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import org.kordamp.ikonli.javafx.FontIcon;
import org.labpro.ctf.gui.components.NotificationPopup.NotificationType;
import org.labpro.ctf.model.impl.CourierSearcherImpl;
import org.labpro.ctf.model.search.CourierSearchCriteria;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.model.user.Gender;
import org.labpro.ctf.state.AppState;

public class CourierController {

    private static final int ROWS_PER_PAGE = 10;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private AppState appState = AppState.getInstance();

    @FXML private ModalPane modalPane;
    @FXML private CustomTextField searchField;
    @FXML private Button createBtn;
    @FXML private ComboBox<String> genderFilter;
    @FXML private TableView<Courier> tableView;

    @FXML private TableColumn<Courier, Path> colPhoto;
    @FXML private TableColumn<Courier, String> colName;
    @FXML private TableColumn<Courier, Gender> colGender;
    @FXML private TableColumn<Courier, LocalDate> colDateOfBirth;
    @FXML private TableColumn<Courier, Void> colActions;
    @FXML private Pagination pagination;

    private final ObservableList<Courier> allCouriers = FXCollections.observableArrayList();

    private MainController parentController;

    public MainController getParentController() {
        return parentController;
    }

    // If you need to communicate with MainController (e.g. to collapse sidebar), call
    // parentController methods
    public void setParentController(MainController parentController) {
        this.parentController = parentController;
    }

    private void setupPagination() {
        int pageCount = (int) Math.ceil((double) allCouriers.size() / ROWS_PER_PAGE);
        pagination.setPageCount(pageCount);
        pagination.setMaxPageIndicatorCount(pageCount);
        pagination.setPageFactory(this::createPage);
    }

    @FXML
    private void initialize() {
        appState.getCourierService()
                .addOnUserModified(
                        event -> {
                            refreshTable();
                        });

        searchField.setLeft(new FontIcon("mdi2m-magnify"));

        createBtn.getStyleClass().addAll(Styles.BUTTON_OUTLINED, Styles.SUCCESS);

        createBtn.setStyle("-fx-background-color: -color-success-subtle;");

        genderFilter.getItems().addAll("All", "Male", "Female", "Other");

        genderFilter.setOnAction(
                e -> {
                    applyFilter(searchField.getText(), genderFilter.getValue());
                });

        searchField.setOnAction(
                e -> {
                    applyFilter(searchField.getText(), genderFilter.getValue());
                });

        // set up table columns
        colPhoto.setCellValueFactory(new PropertyValueFactory<>("profilePicturePath"));
        colPhoto.setCellFactory(
                col ->
                        new TableCell<Courier, Path>() {
                            private final double RADIUS = 16;
                            private final ImageView imageView = new ImageView();
                            private final Circle clip = new Circle();

                            {
                                imageView.setFitWidth(RADIUS * 2);
                                imageView.setFitHeight(RADIUS * 2);

                                clip.centerXProperty().bind(imageView.fitWidthProperty().divide(2));
                                clip.centerYProperty()
                                        .bind(imageView.fitHeightProperty().divide(2));
                                clip.radiusProperty().set(RADIUS);
                                imageView.setClip(clip);
                            }

                            @Override
                            protected void updateItem(Path path, boolean empty) {
                                super.updateItem(path, empty);

                                setAlignment(javafx.geometry.Pos.CENTER);

                                if (empty || path == null) {
                                    setGraphic(null);
                                    return;
                                }

                                Image img = null;
                                try {
                                    // try loading from the Path on disk
                                    if (Files.exists(path)) {
                                        img =
                                                new Image(
                                                        path.toUri().toString(),
                                                        RADIUS * 2,
                                                        RADIUS * 2,
                                                        true,
                                                        true);
                                    } else {
                                        throw new FileNotFoundException("File not found: " + path);
                                    }
                                } catch (Exception e) {
                                    // System.err.println(
                                    // "Cannot load image from “" + path + "”: " + e);
                                    // fallback to bundled default
                                    InputStream is =
                                            getClass()
                                                    .getResourceAsStream(
                                                            "/images/default-profile.jpg");
                                    if (is == null) {
                                        System.err.println("Default image resource not found!");
                                    } else {
                                        img = new Image(is, RADIUS * 2, RADIUS * 2, true, true);
                                    }
                                }

                                imageView.setImage(img);
                                setGraphic(img == null ? null : imageView);
                            }
                        });

        colName.setCellValueFactory(new PropertyValueFactory<>("name"));

        colDateOfBirth.setCellValueFactory(new PropertyValueFactory<>("birthDate"));
        colDateOfBirth.setCellFactory(
                col ->
                        new TableCell<Courier, LocalDate>() {
                            @Override
                            protected void updateItem(LocalDate item, boolean empty) {
                                super.updateItem(item, empty);
                                setText((empty || item == null) ? null : DATE_FORMAT.format(item));
                            }
                        });

        // status column with colored badge
        colGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        colGender.setCellFactory(
                tc ->
                        new TableCell<Courier, Gender>() {
                            @Override
                            protected void updateItem(Gender gender, boolean empty) {
                                super.updateItem(gender, empty);
                                if (empty || gender == null) {
                                    setText(null);
                                    setGraphic(null);
                                } else {
                                    String genderStr = gender.toString().toLowerCase();
                                    genderStr =
                                            genderStr.substring(0, 1).toUpperCase()
                                                    + genderStr.substring(1);
                                    Label badge = new Label(genderStr);
                                    badge.setStyle(getBadgeStyle(gender));
                                    setGraphic(badge);
                                }
                            }
                        });

        // action column with edit/delete icons
        colActions.setCellFactory(
                tc ->
                        new TableCell<Courier, Void>() {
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
                                            Courier c = getTableView().getItems().get(getIndex());

                                            Dialog<Void> dialog = new Dialog<>();
                                            dialog.setTitle("Edit Courier");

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
                                                                    "Editing Courier: "
                                                                            + c.getName()));

                                            dialog.getDialogPane().setContent(content);
                                            dialog.showAndWait();
                                        });

                                btnEdit.getStyleClass().addAll(Styles.BUTTON_ICON, Styles.FLAT);
                                btnDelete.setOnAction(
                                        e -> {
                                            Courier c = getTableView().getItems().get(getIndex());
                                            String cId = c.getId();
                                            String cName = c.getName();
                                            var alert = new Alert(AlertType.WARNING);
                                            alert.setTitle("Deleting Courier");
                                            alert.setHeaderText("WARNING: Deleting Courier");
                                            alert.setContentText(
                                                    "Are you sure want to delete this courier? (Changes cannot be reverted)\n\nCourier name: "
                                                            + cName
                                                            + "\nCourier id: "
                                                            + cId);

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

                                                    appState.getCourierService().deleteCourier(cId);

                                                } catch (Exception err) {
                                                    parentController.showNotification(
                                                            "Error!\n\n" + err.getMessage(),
                                                            NotificationType.ERROR);
                                                }

                                                parentController.showNotification(
                                                        "Success!\n\nCourier "
                                                                + cId
                                                                + " ("
                                                                + cName
                                                                + ") deleted",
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
                    TableRow<Courier> row = new TableRow<>();
                    row.setOnMouseClicked(
                            ev -> {
                                if (!row.isEmpty()
                                        && ev.getButton() == MouseButton.PRIMARY
                                        && ev.getClickCount() == 1) {
                                    // inside your row-click handler
                                    Courier s = row.getItem();
                                    System.out.println("Courier clicked: " + s.getName());
                                }
                            });
                    return row;
                });

        pagination.setCurrentPageIndex(0);
        refreshTable();
    }

    private Node createPage(int pageIndex) {
        int from = pageIndex * ROWS_PER_PAGE;
        int to = Math.min(from + ROWS_PER_PAGE, allCouriers.size());
        tableView.setItems(FXCollections.observableArrayList(allCouriers.subList(from, to)));
        return new StackPane();
    }

    private String getBadgeStyle(Gender gender) {
        return switch (gender) {
            case MALE ->
                    "-fx-background-color: -color-accent-subtle; -fx-text-fill: -color-accent-fg; -fx-padding: 3 6; -fx-background-radius: 4;";
            case FEMALE ->
                    "-fx-background-color: -color-danger-subtle; -fx-text-fill: -color-danger-fg; -fx-padding: 3 6; -fx-background-radius: 4;";
            case OTHER ->
                    "-fx-background-color: -color-bg-subtle; -fx-text-fill: -color-fg-default; -fx-padding: 3 6; -fx-background-radius: 4;";
        };
    }

    private void refreshTable() {
        allCouriers.clear();
        try {
            allCouriers.addAll(appState.getCourierService().getAllForRefresh());
        } catch (Exception e) {
            parentController.showNotification(e.getMessage(), NotificationType.ERROR);
        }
        pagination.setDisable(allCouriers.size() == 0);
        // recompute pagination & refresh
        int oldIndex = pagination.getCurrentPageIndex();
        setupPagination(); // updates pageCount and factory
        // make sure we’re not past the last page:
        int newPageIndex = Math.min(oldIndex, pagination.getPageCount() - 1);
        pagination.setCurrentPageIndex(newPageIndex);
    }

    private void applyFilter(String prompt, String gender) {

        try {
            Collection<Courier> allCouriersTemp =
                    appState.getCourierService().getAllCouriersAsList();

            CourierSearcherImpl<Courier> searcher = new CourierSearcherImpl<>(allCouriersTemp);

            CourierSearchCriteria.Builder searchBuilder = new CourierSearchCriteria.Builder();

            if (!prompt.equals("")) {
                searchBuilder.withTextQuery(prompt);
            }

            if (gender != null && (gender == "Male" || gender == "Female" || gender == "Other")) {
                searchBuilder.withGenderFilter(gender);
            }

            CourierSearchCriteria criteria = searchBuilder.build();
            Collection<? extends Courier> results = searcher.search(criteria);
            allCouriers.setAll(results);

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
