package todo.tutorials.campustransitapplicationui.ride;

import todo.tutorials.campustransitapplicationui.core.api.ApiClient;
import todo.tutorials.campustransitapplicationui.core.api.Json;
import todo.tutorials.campustransitapplicationui.notifications.Toast;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import com.fasterxml.jackson.core.type.TypeReference;

import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

public class RideManagementController {
    @FXML private TableView<RideDto> rideTable;
    @FXML private TableColumn<RideDto, String> idColumn;
    @FXML private TableColumn<RideDto, String> statusColumn;
    @FXML private TableColumn<RideDto, String> pickupColumn;
    @FXML private TableColumn<RideDto, String> dropColumn;
    @FXML private TableColumn<RideDto, String> fareColumn;
    @FXML private TableColumn<RideDto, String> etaColumn;
    
    @FXML private TextField rideIdField;
    @FXML private ComboBox<Object> driverCombo;
    @FXML private Button assignButton;
    @FXML private Button startButton;
    @FXML private Button completeButton;
    @FXML private Button cancelButton;
    
    private final ApiClient api = new ApiClient();
    private final ObservableList<RideDto> rides = FXCollections.observableArrayList();

    public void initialize() {
        try {
            idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
            statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
            pickupColumn.setCellValueFactory(new PropertyValueFactory<>("pickup"));
            dropColumn.setCellValueFactory(new PropertyValueFactory<>("drop"));
            fareColumn.setCellValueFactory(new PropertyValueFactory<>("fare"));
            etaColumn.setCellValueFactory(new PropertyValueFactory<>("eta"));

            rideTable.setItems(rides);
            if (driverCombo != null) {
                driverCombo.setEditable(true);
                driverCombo.setConverter(new StringConverter<>() {
                    @Override public String toString(Object value) {
                        if (value == null) return "";
                        if (value instanceof DriverOption d) return d.name + " (" + d.id + ")";
                        return String.valueOf(value);
                    }
                    @Override public Object fromString(String s) { return s; }
                });
            }
            Platform.runLater(() -> {
                loadRides();
                loadDrivers();
            });
        } catch (Exception e) {
            if (rideTable != null && rideTable.getScene() != null) {
                Toast.show(rideTable.getScene(), "Init error: " + e.getMessage());
            }
        }
    }

    public void loadRides() {
        try {
            // This would need a GET /api/rides endpoint in your backend
            // For now, we'll show a message
            Toast.show(rideTable.getScene(), "Ride loading not implemented yet - add GET /api/rides endpoint");
        } catch (Exception e) {
            Toast.show(rideTable.getScene(), "Error loading rides: " + e.getMessage());
        }
    }

    public void loadDrivers() {
        try {
            HttpResponse<String> res = api.get("/api/drivers");
            List<Map<String, Object>> driverList = Json.M.readValue(res.body(), new TypeReference<List<Map<String,Object>>>(){});
            driverCombo.getItems().clear();
            for (Map<String, Object> driver : driverList) {
                Object idObj = driver.get("id");
                if (idObj == null) idObj = driver.get("driverId");
                String id = idObj == null ? null : String.valueOf(idObj);
                String name = driver.get("name") == null ? "Driver" : String.valueOf(driver.get("name"));
                if (id != null) driverCombo.getItems().add(new DriverOption(id, name));
            }
        } catch (Exception e) {
            Toast.show(rideTable.getScene(), "Error loading drivers: " + e.getMessage());
        }
    }

    public void assignDriver() {
        try {
            String rideId = rideIdField.getText();
            Object selected = driverCombo.getValue();
            String driverId;
            if (selected instanceof DriverOption d) driverId = d.id; else driverId = selected == null ? null : String.valueOf(selected).trim();
            
            if (rideId.isEmpty() || driverId == null) {
                Toast.show(rideTable.getScene(), "Please enter ride ID and select driver");
                return;
            }
            
            HttpResponse<String> res = api.post("/api/rides/" + rideId + "/assign?driverId=" + driverId, "");
            if (res.statusCode() == 200) {
                Toast.show(rideTable.getScene(), "Driver assigned successfully!");
                loadRides();
            } else {
                Toast.show(rideTable.getScene(), "Failed to assign driver: " + res.body());
            }
        } catch (Exception e) {
            Toast.show(rideTable.getScene(), "Error: " + e.getMessage());
        }
    }

    public void startRide() {
        updateRideStatus("/start", "Ride started!");
    }

    public void completeRide() {
        updateRideStatus("/complete", "Ride completed!");
    }

    public void cancelRide() {
        updateRideStatus("/cancel", "Ride canceled!");
    }

    private void updateRideStatus(String endpoint, String successMessage) {
        try {
            String rideId = rideIdField.getText();
            if (rideId.isEmpty()) {
                Toast.show(rideTable.getScene(), "Please enter ride ID");
                return;
            }
            
            HttpResponse<String> res = api.post("/api/rides/" + rideId + endpoint, "");
            if (res.statusCode() == 200) {
                Toast.show(rideTable.getScene(), successMessage);
                loadRides();
            } else {
                Toast.show(rideTable.getScene(), "Failed to update ride: " + res.body());
            }
        } catch (Exception e) {
            Toast.show(rideTable.getScene(), "Error: " + e.getMessage());
        }
    }

    public static class RideDto {
        private final String id;
        private final String status;
        private final String pickup;
        private final String drop;
        private final String fare;
        private final String eta;

        public RideDto(String id, String status, String pickup, String drop, String fare, String eta) {
            this.id = id;
            this.status = status;
            this.pickup = pickup;
            this.drop = drop;
            this.fare = fare;
            this.eta = eta;
        }

        public String getId() { return id; }
        public String getStatus() { return status; }
        public String getPickup() { return pickup; }
        public String getDrop() { return drop; }
        public String getFare() { return fare; }
        public String getEta() { return eta; }
    }

    private static class DriverOption {
        final String id;
        final String name;
        DriverOption(String id, String name){ this.id = id; this.name = name; }
        @Override public String toString(){ return name + " (" + id + ")"; }
    }
}






