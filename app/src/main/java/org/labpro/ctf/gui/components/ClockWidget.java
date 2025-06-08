package org.labpro.ctf.gui.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.labpro.ctf.services.ClockService;

/** Widget to show clock in sidebar. */
public class ClockWidget extends VBox implements ClockService.ClockUpdateListener {
    private final Label timeLabel;
    private final Label dateLabel;
    private final ClockService clockService;

    /** Constructor untuk ClockWidget */
    public ClockWidget() {
        this(new ClockService());
    }

    /** Constructor */
    public ClockWidget(ClockService clockService) {
        this.clockService = clockService;

        // Initialize UI components
        timeLabel = new Label("--:--:--");
        dateLabel = new Label("--/--/----");

        setupUI();
        setupClockService();
    }

    /** Setup */
    private void setupUI() {
        timeLabel.getStyleClass().add("clock-time");
        timeLabel.setStyle(
                "-fx-font-family: 'Courier New', monospace; "
                        + "-fx-font-size: 14px; "
                        + "-fx-font-weight: bold; "
                        + "-fx-text-fill: -color-fg-default;");

        dateLabel.getStyleClass().add("clock-date");
        dateLabel.setStyle(
                "-fx-font-family: 'Courier New', monospace; "
                        + "-fx-font-size: 10px; "
                        + "-fx-text-fill: -color-fg-muted;");

        this.setAlignment(Pos.CENTER);
        this.setSpacing(1);
        this.setPadding(new Insets(5, 5, 5, 5));
        this.getStyleClass().add("clock-widget");
        this.setStyle(
                "-fx-background-color: -color-neutral-subtle; "
                        + "-fx-background-radius: 3px; "
                        + "-fx-border-color: -color-border-default; "
                        + "-fx-border-radius: 3px; "
                        + "-fx-border-width: 0.5px;");

        // Add labels to container
        this.getChildren().addAll(timeLabel, dateLabel);
    }

    /** Setup clock service and start clock */
    private void setupClockService() {
        clockService.addListener(this);
        clockService.start();
    }

    /** Update display in collapsed mode */
    public void setCollapsedMode(boolean collapsed) {
        if (collapsed) {
            // In collapsed mode, show full time on two lines but smaller
            dateLabel.setVisible(false);
            dateLabel.setManaged(false);

            // Make time label smaller but keep all digits
            timeLabel.setStyle(
                    "-fx-font-family: 'Courier New', monospace; "
                            + "-fx-font-size: 8px; " // Smaller font for collapsed mode
                            + "-fx-font-weight: bold; "
                            + "-fx-text-fill: -color-fg-default;");

            // Adjust padding for collapsed mode
            this.setPadding(new Insets(2, 1, 2, 1));

            // Set smaller width constraints
            this.setMaxWidth(50);
            this.setPrefWidth(50);
            this.setMinWidth(50);

        } else {
            // In expanded mode, show both time and date normally
            dateLabel.setVisible(true);
            dateLabel.setManaged(true);

            timeLabel.setStyle(
                    "-fx-font-family: 'Courier New', monospace; "
                            + "-fx-font-size: 14px; "
                            + "-fx-font-weight: bold; "
                            + "-fx-text-fill: -color-fg-default;");

            this.setPadding(new Insets(5, 5, 5, 5));

            // Reset width constraints
            this.setMaxWidth(Double.MAX_VALUE);
            this.setPrefWidth(-1);
            this.setMinWidth(-1);
        }
    }

    @Override
    public void onTimeUpdate(String time, String date) {
        timeLabel.setText(time);
        dateLabel.setText(date);
    }

    @Override
    public void onClockError(Exception error) {
        timeLabel.setText("ERROR");
        dateLabel.setText("--/--/----");
        System.err.println("Clock error: " + error.getMessage());
    }

    /** Cleanup method to stop clock service */
    public void cleanup() {
        clockService.removeListener(this);
        clockService.stop();
    }

    /** Getter */
    public ClockService getClockService() {
        return clockService;
    }
}
