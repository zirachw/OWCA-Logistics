package org.labpro.ctf.gui.components;

import atlantafx.base.controls.Notification;
import atlantafx.base.theme.Styles;
import atlantafx.base.util.Animations;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

public class NotificationPopup {
    private Notification notification;
    private StackPane contentArea;

    public enum NotificationType {
        ERROR,
        SUCCESS,
        WARNING,
        INFO,
    }

    public NotificationPopup(StackPane contentArea) {
        this.notification = new Notification("placeholder");
        this.contentArea = contentArea;
    }

    public void show(String message, NotificationType type) {
        notification
                .getStyleClass()
                .removeAll(Styles.DANGER, Styles.SUCCESS, Styles.WARNING, Styles.ACCENT);

        // always keep elevation
        if (!notification.getStyleClass().contains(Styles.ELEVATED_2)) {
            notification.getStyleClass().add(Styles.ELEVATED_2);
        }

        notification.setMessage(message);
        switch (type) {
            case ERROR:
                notification.getStyleClass().add(Styles.DANGER);
                notification.setGraphic(new FontIcon("mdi2a-alert-circle-outline"));
                System.out.println("ERROR: " + message);
                break;
            case SUCCESS:
                notification.getStyleClass().add(Styles.SUCCESS);
                notification.setGraphic(new FontIcon("mdi2c-check-circle-outline"));
                break;
            case WARNING:
                notification.getStyleClass().add(Styles.WARNING);
                notification.setGraphic(new FontIcon("mdi2a-alert-outline"));
                break;
            case INFO:
                notification.getStyleClass().add(Styles.ACCENT);
                notification.setGraphic(new FontIcon("mdi2i-information-outline"));
                break;

            default:
                notification.getStyleClass().add(Styles.ACCENT);
                break;
        }

        notification.setPrefHeight(100);
        notification.setMaxHeight(100);
        contentArea.setAlignment(notification, Pos.TOP_RIGHT);
        contentArea.setMargin(notification, new Insets(10, 10, 0, 0));

        notification.setMessage(message);

        notification.setOnClose(
                e -> {
                    var out = Animations.slideOutUp(notification, Duration.millis(250));
                    out.setOnFinished(f -> contentArea.getChildren().remove(notification));
                    out.playFromStart();
                });

        var in = Animations.slideInDown(notification, Duration.millis(250));
        if (!contentArea.getChildren().contains(notification)) {
            contentArea.getChildren().add(notification);
        }
        in.playFromStart();
    }
}
