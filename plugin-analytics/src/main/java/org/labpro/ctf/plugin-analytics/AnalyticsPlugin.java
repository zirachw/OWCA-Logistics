package org.labpro.ctf.sampleplugin;

import java.util.List;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.labpro.ctf.model.shipment.Shipment;
import org.labpro.ctf.model.shipment.ShipmentStatus;
import org.labpro.ctf.plugins.AppPlugin;
import org.labpro.ctf.state.AppState;

public class AnalyticsPlugin implements AppPlugin {
    private AppState appState;

    @Override
    public String getPluginName() {
        return "Analytics Dashboard";
    }

    @Override
    public Node getView() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_CENTER);

        // Title
        Label titleLabel = new Label("Shipment Analytics");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // User info
        String userName = appState.getCurrentUser() != null ? appState.getCurrentUser().getName() : "guest";
        String userType = appState.isAdmin() ? "Admin" : "Courier";
        Label userLabel = new Label("User: " + userName + " (" + userType + ")");
        userLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");

        // Create pie chart
        PieChart pieChart = createShipmentStatusChart(appState);
        
        root.getChildren().addAll(titleLabel, userLabel, pieChart);
        return root;
    }

    private PieChart createShipmentStatusChart(AppState appState) {
        try
        {
            PieChart pieChart = new PieChart();
            pieChart.setTitle("Shipment Status Distribution");
            pieChart.setPrefSize(400, 400);
            
            // Count shipments by status
            int[] counters = new int[6]; // [waitingConfirmation, processing, waitingCourier, shipped, arrived, failed]
            
            // Get shipment data based on user type
            if (appState.isAdmin()) {
                Map<String, Shipment> allShipments = appState.getShipmentService().getAllShipmentsAsMap();
                for (Shipment shipment : allShipments.values()) {
                    countShipmentStatus(shipment.getStatus(), counters);
                }
            } else if (appState.isCourier()) {
                String courierId = appState.getCurrentUser().getId();
                List<Shipment> courierShipments = appState.getCourierService().getShipmentsByCourier(courierId);
                for (Shipment shipment : courierShipments) {
                    countShipmentStatus(shipment.getStatus(), counters);
                }
            }
            
            // Add data to chart (only non-zero values)
            String[] labels = {"Waiting Confirmation", "Processing", "Waiting Courier", "Shipped", "Arrived", "Failed"};
            for (int i = 0; i < counters.length; i++) {
                if (counters[i] > 0) {
                    pieChart.getData().add(new PieChart.Data(labels[i], counters[i]));
                }
            }
            
            // If no data, show a message
            if (pieChart.getData().isEmpty()) {
                pieChart.getData().add(new PieChart.Data("No Data", 1));
            }
            
            // Log analytics action
            int totalShipments = counters[0] + counters[1] + counters[2] + counters[3] + counters[4] + counters[5];
            System.out.println("Plugin [" + getPluginName() + "] action: Generated shipment status chart with " + totalShipments + " shipments");
            
            return pieChart;
        }
        catch (Exception e) {
            e.printStackTrace();
            return new PieChart(); // Return empty chart on error
        }
    }
    
    private void countShipmentStatus(ShipmentStatus status, int[] counters) {
        switch (status) {
            case WAITING_CONFIRMATION:
                counters[0]++;
                break;
            case PROCESSING:
                counters[1]++;
                break;
            case WAITING_COURIER:
                counters[2]++;
                break;
            case SHIPPED:
                counters[3]++;
                break;
            case ARRIVED_AT_DESTINATION:
                counters[4]++;
                break;
            case FAILED:
                counters[5]++;
                break;
        }
    }

    @Override
    public Node getIcon() {
        return null;
    }

    @Override
    public void setState(AppState appState) {
        this.appState = appState;
    }
}