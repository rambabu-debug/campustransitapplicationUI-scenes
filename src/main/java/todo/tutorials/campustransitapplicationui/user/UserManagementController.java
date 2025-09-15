package todo.tutorials.campustransitapplicationui.user;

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

public class UserManagementController {
    @FXML private TableView<UserDto> userTable;
    @FXML private TableColumn<UserDto, String> emailColumn;
    @FXML private TableColumn<UserDto, String> roleColumn;
    @FXML private TableColumn<UserDto, String> createdAtColumn;
    
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleCombo;
    
    private final ApiClient api = new ApiClient();
    private final ObservableList<UserDto> users = FXCollections.observableArrayList();

    public void initialize() {
        try {
            roleCombo.setItems(FXCollections.observableArrayList("STUDENT", "DRIVER", "ADMIN"));

            emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
            roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
            createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

            userTable.setItems(users);
            Platform.runLater(this::loadUsers);
        } catch (Exception e) {
            // Surface but don't break view loading
            if (userTable != null && userTable.getScene() != null) {
                Toast.show(userTable.getScene(), "Init error: " + e.getMessage());
            }
        }
    }

    public void createUser() {
        try {
            String body = Json.M.writeValueAsString(Map.of(
                "email", emailField.getText(),
                "passwordHash", passwordField.getText(),
                "role", roleCombo.getValue()
            ));
            
            HttpResponse<String> res = api.post("/api/users", body);
            if (res.statusCode() == 201) {
                Toast.show(userTable.getScene(), "User created successfully!");
                loadUsers();
                clearFields();
            } else {
                Toast.show(userTable.getScene(), "Failed to create user: " + res.body());
            }
        } catch (Exception e) {
            Toast.show(userTable.getScene(), "Error: " + e.getMessage());
        }
    }

    public void loadUsers() {
        try {
            HttpResponse<String> res = api.get("/api/users");
            List<Map<String, Object>> userList = Json.M.readValue(res.body(), List.class);
            users.clear();
            for (Map<String, Object> user : userList) {
                users.add(new UserDto(
                    (String) user.get("email"),
                    (String) user.get("role"),
                    (String) user.get("createdAt")
                ));
            }
        } catch (Exception e) {
            Toast.show(userTable.getScene(), "Error loading users: " + e.getMessage());
        }
    }

    private void clearFields() {
        emailField.clear();
        passwordField.clear();
        roleCombo.setValue(null);
    }

    public static class UserDto {
        private final String email;
        private final String role;
        private final String createdAt;

        public UserDto(String email, String role, String createdAt) {
            this.email = email;
            this.role = role;
            this.createdAt = createdAt;
        }

        public String getEmail() { return email; }
        public String getRole() { return role; }
        public String getCreatedAt() { return createdAt; }
    }
}






