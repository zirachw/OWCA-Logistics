package org.labpro.ctf.gui.controllers;

import atlantafx.base.controls.CustomTextField;
import atlantafx.base.controls.ModalPane;
import atlantafx.base.controls.PasswordTextField;
import atlantafx.base.theme.Styles;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.util.Callback;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.materialdesign2.MaterialDesignE;
import org.labpro.ctf.gui.components.NotificationPopup;
import org.labpro.ctf.gui.components.NotificationPopup.NotificationType;
import org.labpro.ctf.model.builder.UserBuilder;
import org.labpro.ctf.model.impl.CourierSearcherImpl;
import org.labpro.ctf.model.search.CourierSearchCriteria;
import org.labpro.ctf.model.user.Courier;
import org.labpro.ctf.model.user.Gender;
import org.labpro.ctf.model.user.User;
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

        createBtn.setOnAction(
                e -> {
                    try {
                        Dialog<Courier> dialog = new Dialog<>();
                        dialog.setTitle("Add New Courier");
                        dialog.getDialogPane().setMinWidth(1000);
                        dialog.getDialogPane().setMaxHeight(800);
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
                        CustomTextField name = new CustomTextField();
                        name.setPromptText("e.g. John Doe");
                        name.setLeft(new FontIcon("mdi2a-account"));

                        CustomTextField userName = new CustomTextField();
                        userName.setPromptText("johndoe");
                        userName.setLeft(new FontIcon("mdi2r-rename"));

                        PasswordTextField password = new PasswordTextField();
                        FontIcon eyeOff = new FontIcon(MaterialDesignE.EYE_OFF);
                        eyeOff.setCursor(Cursor.HAND);
                        eyeOff.setOnMouseClicked(
                                evnt -> {
                                    eyeOff.setIconCode(
                                            password.getRevealPassword()
                                                    ? MaterialDesignE.EYE_OFF
                                                    : MaterialDesignE.EYE);
                                    password.setRevealPassword(!password.getRevealPassword());
                                });
                        password.setRight(eyeOff);
                        password.setLeft(new FontIcon("mdi2f-form-textbox-password"));

                        var today = LocalDate.now(ZoneId.systemDefault());
                        DatePicker birthDate = new DatePicker(today);
                        birthDate.setEditable(false);
                        birthDate.setDayCellFactory(
                                new Callback<>() {
                                    @Override
                                    public DateCell call(DatePicker picker) {
                                        return new DateCell() {
                                            @Override
                                            public void updateItem(LocalDate date, boolean empty) {
                                                super.updateItem(date, empty);
                                                if (date.isAfter(LocalDate.now())) {
                                                    setDisable(true);
                                                    // visually mark disabled cells
                                                    setStyle("-fx-background-color: #EEEEEE;");
                                                }
                                            }
                                        };
                                    }
                                });

                        ComboBox<String> genderCombo = new ComboBox<>();
                        genderCombo.getItems().addAll("Male", "Female", "Other");
                        genderCombo.getSelectionModel().selectFirst();

                        CustomTextField profilePicturePath = new CustomTextField();
                        profilePicturePath.setPromptText("Select profile picture...");
                        profilePicturePath.setLeft(new FontIcon("mdi2a-account-circle"));
                        profilePicturePath.setEditable(false);
                        Button browseBtn = new Button("Browse...");

                        // Initially disable tax fields
                        Label profilePicturePathLabel = new Label("Profile Picture Path");

                        // File chooser for tax document
                        FileChooser fileChooser = new FileChooser();
                        fileChooser.setTitle("Select Profile picture path");
                        fileChooser
                                .getExtensionFilters()
                                .add(
                                        new FileChooser.ExtensionFilter(
                                                "Image Files (*.jpg, *.jpeg, *.png)",
                                                "*.jpg",
                                                "*.jpeg",
                                                "*.png"));

                        browseBtn.setOnAction(
                                evt -> {
                                    File selectedFile =
                                            fileChooser.showOpenDialog(dialog.getOwner());
                                    if (selectedFile != null) {
                                        profilePicturePath.setText(selectedFile.getAbsolutePath());
                                    }
                                });

                        // --- Grid layout for form ---
                        GridPane leftGrid = new GridPane();
                        leftGrid.setHgap(10);
                        leftGrid.setVgap(12);
                        leftGrid.add(new Label("Courier Name"), 0, 0);
                        leftGrid.add(name, 1, 0);
                        leftGrid.add(new Label("Courier Username"), 0, 1);
                        leftGrid.add(userName, 1, 1);
                        leftGrid.add(new Label("Password"), 0, 2);
                        leftGrid.add(password, 1, 2);

                        GridPane rightGrid = new GridPane();
                        rightGrid.setHgap(10);
                        rightGrid.setVgap(12);

                        // Destination Address section
                        rightGrid.add(new Label("Gender"), 0, 0);
                        rightGrid.add(genderCombo, 1, 0);
                        rightGrid.add(new Label("Birth Date"), 0, 1);
                        rightGrid.add(birthDate, 1, 1);

                        HBox profilePicturePathBox = new HBox(5, profilePicturePath, browseBtn);
                        rightGrid.add(profilePicturePathLabel, 0, 2);
                        rightGrid.add(profilePicturePathBox, 1, 2);

                        HBox formBox = new HBox(40, leftGrid, rightGrid);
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

                        // --- Handle Create button using ShipmentBuilder ---
                        Button createButton =
                                (Button) dialog.getDialogPane().lookupButton(createType);
                        createButton.addEventFilter(
                                ActionEvent.ACTION,
                                event -> {
                                    try {
                                        // Create addresses with all 5 fields
                                        Gender genderChoosen;
                                        switch (genderCombo.getValue()) {
                                            case "Male":
                                                genderChoosen = Gender.MALE;
                                                break;
                                            case "Female":
                                                genderChoosen = Gender.FEMALE;
                                            case "Other":
                                                genderChoosen = Gender.OTHER;
                                                break;
                                            default:
                                                genderChoosen = Gender.OTHER;
                                                break;
                                        }

                                        Path ppPath = Path.of(profilePicturePath.getText());

                                        UserBuilder userBuilder =
                                                new UserBuilder(appState.getUserService());

                                        User s =
                                                userBuilder.build(
                                                        "COURIER",
                                                        name.getText(),
                                                        userName.getText(),
                                                        password.getText(),
                                                        genderChoosen,
                                                        birthDate.getValue(),
                                                        ppPath);

                                        // Save the shipment
                                        appState.getUserService().createUser(s);

                                        refreshTable();
                                        parentController.showNotification(
                                                "User created successfully",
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

                                if (empty) {
                                    setGraphic(null);
                                    return;
                                }
                                if (path == null || path.toString().equals("")) {
                                    Image img = null;
                                    InputStream is =
                                            getClass()
                                                    .getResourceAsStream(
                                                            "/images/default-profile.jpg");
                                    if (is == null) {
                                        System.err.println("Default image resource not found!");
                                    } else {
                                        img = new Image(is, RADIUS * 2, RADIUS * 2, true, true);
                                    }
                                    imageView.setImage(img);
                                    setGraphic(img == null ? null : imageView);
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
                                            try {
                                                Dialog<Courier> dialog = new Dialog<>();
                                                dialog.setTitle("Edit Courier");
                                                dialog.getDialogPane().setMinWidth(1000);
                                                dialog.getDialogPane().setMaxHeight(800);
                                                ButtonType createType =
                                                        new ButtonType(
                                                                "Update",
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
                                                CustomTextField name = new CustomTextField();
                                                name.setPromptText("e.g. John Doe");
                                                name.setText(c.getName());
                                                name.setLeft(new FontIcon("mdi2a-account"));

                                                CustomTextField userName = new CustomTextField();
                                                userName.setPromptText("johndoe");
                                                userName.setText(c.getUsername());
                                                userName.setLeft(new FontIcon("mdi2r-rename"));

                                                DatePicker birthDate =
                                                        new DatePicker(c.getBirthDate());
                                                birthDate.setEditable(false);
                                                birthDate.setDayCellFactory(
                                                        new Callback<>() {
                                                            @Override
                                                            public DateCell call(
                                                                    DatePicker picker) {
                                                                return new DateCell() {
                                                                    @Override
                                                                    public void updateItem(
                                                                            LocalDate date,
                                                                            boolean empty) {
                                                                        super.updateItem(
                                                                                date, empty);
                                                                        if (date.isAfter(
                                                                                LocalDate.now())) {
                                                                            setDisable(true);
                                                                            // visually mark
                                                                            // disabled cells
                                                                            setStyle(
                                                                                    "-fx-background-color: #EEEEEE;");
                                                                        }
                                                                    }
                                                                };
                                                            }
                                                        });

                                                String genderStr;
                                                switch (c.getGender()) {
                                                    case MALE:
                                                        genderStr = "Male";
                                                        break;
                                                    case FEMALE:
                                                        genderStr = "Female";
                                                        break;
                                                    case OTHER:
                                                        genderStr = "Other";
                                                        break;
                                                    default:
                                                        genderStr = "Other";
                                                        break;
                                                }
                                                ComboBox<String> genderCombo = new ComboBox<>();
                                                genderCombo
                                                        .getItems()
                                                        .addAll("Male", "Female", "Other");
                                                genderCombo.getSelectionModel().select(genderStr);

                                                CustomTextField profilePicturePath =
                                                        new CustomTextField();
                                                profilePicturePath.setPromptText(
                                                        "Select profile picture...");
                                                profilePicturePath.setText(
                                                        c.getProfilePicturePath().toString());
                                                profilePicturePath.setLeft(
                                                        new FontIcon("mdi2a-account-circle"));
                                                profilePicturePath.setEditable(false);
                                                Button browseBtn = new Button("Browse...");

                                                // Initially disable tax fields
                                                Label profilePicturePathLabel =
                                                        new Label("Profile Picture Path");

                                                // File chooser for tax document
                                                FileChooser fileChooser = new FileChooser();
                                                fileChooser.setTitle("Select Profile picture path");
                                                fileChooser
                                                        .getExtensionFilters()
                                                        .add(
                                                                new FileChooser.ExtensionFilter(
                                                                        "Image Files (*.jpg, *.jpeg, *.png)",
                                                                        "*.jpg",
                                                                        "*.jpeg",
                                                                        "*.png"));

                                                browseBtn.setOnAction(
                                                        evt -> {
                                                            File selectedFile =
                                                                    fileChooser.showOpenDialog(
                                                                            dialog.getOwner());
                                                            if (selectedFile != null) {
                                                                profilePicturePath.setText(
                                                                        selectedFile
                                                                                .getAbsolutePath());
                                                            }
                                                        });

                                                // --- Grid layout for form ---
                                                GridPane leftGrid = new GridPane();
                                                leftGrid.setHgap(10);
                                                leftGrid.setVgap(12);
                                                leftGrid.add(new Label("Courier Name"), 0, 0);
                                                leftGrid.add(name, 1, 0);
                                                leftGrid.add(new Label("Courier Username"), 0, 1);
                                                leftGrid.add(userName, 1, 1);

                                                GridPane rightGrid = new GridPane();
                                                rightGrid.setHgap(10);
                                                rightGrid.setVgap(12);

                                                // Destination Address section
                                                rightGrid.add(new Label("Gender"), 0, 0);
                                                rightGrid.add(genderCombo, 1, 0);
                                                rightGrid.add(new Label("Birth Date"), 0, 1);
                                                rightGrid.add(birthDate, 1, 1);

                                                HBox profilePicturePathBox =
                                                        new HBox(5, profilePicturePath, browseBtn);
                                                rightGrid.add(profilePicturePathLabel, 0, 2);
                                                rightGrid.add(profilePicturePathBox, 1, 2);

                                                HBox formBox = new HBox(40, leftGrid, rightGrid);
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
                                                                Gender genderChoosen;
                                                                switch (genderCombo.getValue()) {
                                                                    case "Male":
                                                                        genderChoosen = Gender.MALE;
                                                                        break;
                                                                    case "Female":
                                                                        genderChoosen =
                                                                                Gender.FEMALE;
                                                                    case "Other":
                                                                        genderChoosen =
                                                                                Gender.OTHER;
                                                                        break;
                                                                    default:
                                                                        genderChoosen =
                                                                                Gender.OTHER;
                                                                        break;
                                                                }

                                                                Path ppPath =
                                                                        Path.of(
                                                                                profilePicturePath
                                                                                        .getText());

                                                                UserBuilder userBuilder =
                                                                        new UserBuilder(
                                                                                appState
                                                                                        .getUserService());

                                                                User s =
                                                                        userBuilder.build(
                                                                                c.getId(),
                                                                                "COURIER",
                                                                                name.getText(),
                                                                                userName.getText(),
                                                                                c.getPasswordHash(),
                                                                                genderChoosen,
                                                                                birthDate
                                                                                        .getValue(),
                                                                                ppPath);

                                                                // Save the shipment
                                                                appState.getUserService()
                                                                        .updateUser(s);

                                                                refreshTable();
                                                                parentController.showNotification(
                                                                        "User created successfully",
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
                                    // Courier s = row.getItem();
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
            tableView.refresh();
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
