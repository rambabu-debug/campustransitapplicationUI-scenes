package todo.tutorials.campustransitapplicationui.driver;

import todo.tutorials.campustransitapplicationui.core.api.ApiClient;
import todo.tutorials.campustransitapplicationui.core.api.Json;
import todo.tutorials.campustransitapplicationui.notifications.Toast;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

public class DriverManagementController {
    @FXML private TableView<DriverDto> driverTable;
    @FXML private TableColumn<DriverDto, String> nameColumn;
    @FXML private TableColumn<DriverDto, String> phoneColumn;
    @FXML private TableColumn<DriverDto, String> ratingColumn;
    @FXML private TableColumn<DriverDto, String> activeColumn;
    
    @FXML private ComboBox<String> userCombo;
    @FXML private TextField nameField;
    @FXML private TextField phoneField;
    
    private final ApiClient api = new ApiClient();
    private final ObservableList<DriverDto> drivers = FXCollections.observableArrayList();

    public void initialize() {
        try {
            nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
            phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
            ratingColumn.setCellValueFactory(new PropertyValueFactory<>("rating"));
            activeColumn.setCellValueFactory(new PropertyValueFactory<>("active"));

            driverTable.setItems(drivers);
            if (userCombo != null) userCombo.setEditable(true);
            Platform.runLater(() -> {
                loadUsers();
                loadDrivers();
            });
        } catch (Exception e) {
            if (driverTable != null && driverTable.getScene() != null) {
                Toast.show(driverTable.getScene(), "Init error: " + e.getMessage());
            }
        }
    }

    public void createDriver() {
        try {
            String body = Json.M.writeValueAsString(Map.of(
                "userId", userCombo.getValue(),
                "name", nameField.getText(),
                "phone", phoneField.getText()
            ));
            
            HttpResponse<String> res = api.post("/api/drivers", body);
            if (res.statusCode() == 201) {
                Toast.show(driverTable.getScene(), "Driver created successfully!");
                loadDrivers();
                clearFields();
            } else {
                Toast.show(driverTable.getScene(), "Failed to create driver: " + res.body());
            }
        } catch (Exception e) {
            Toast.show(driverTable.getScene(), "Error: " + e.getMessage());
        }
    }

    public void loadUsers() {
        try {
            HttpResponse<String> res = api.get("/api/users");
            List<Map<String, Object>> userList = Json.M.readValue(res.body(), List.class);
            userCombo.getItems().clear();
            for (Map<String, Object> user : userList) {
                Object idObj = user.get("id");
                if (idObj == null) idObj = user.get("userId");
                if (idObj == null) continue;
                String id = String.valueOf(idObj);
                if (!userCombo.getItems().contains(id)) userCombo.getItems().add(id);
            }
            if (userCombo.getItems().isEmpty()) {
                Toast.show(driverTable.getScene(), "No users found from /api/users");
            }
        } catch (Exception e) {
            Toast.show(driverTable.getScene(), "Error loading users: " + e.getMessage());
        }
    }

    public void loadDrivers() {
        try {
            HttpResponse<String> res = api.get("/api/drivers");
            List<Map<String, Object>> driverList = Json.M.readValue(res.body(), List.class);
            drivers.clear();
            for (Map<String, Object> driver : driverList) {
                drivers.add(new DriverDto(
                    (String) driver.get("name"),
                    (String) driver.get("phone"),
                    driver.get("rating") != null ? driver.get("rating").toString() : "N/A",
                    driver.get("active") != null ? driver.get("active").toString() : "N/A"
                ));
            }
        } catch (Exception e) {
            Toast.show(driverTable.getScene(), "Error loading drivers: " + e.getMessage());
        }
    }

    private void clearFields() {
        nameField.clear();
        phoneField.clear();
        userCombo.setValue(null);
    }

    public static class DriverDto {
        private final String name;
        private final String phone;
        private final String rating;
        private final String active;

        public DriverDto(String name, String phone, String rating, String active) {
            this.name = name;
            this.phone = phone;
            this.rating = rating;
            this.active = active;
        }

        public String getName() { return name; }
        public String getPhone() { return phone; }
        public String getRating() { return rating; }
        public String getActive() { return active; }
    }
}






