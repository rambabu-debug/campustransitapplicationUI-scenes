package todo.tutorials.campustransitapplicationui.auth;

import todo.tutorials.campustransitapplicationui.Navigator;
import todo.tutorials.campustransitapplicationui.core.api.ApiClient;
import todo.tutorials.campustransitapplicationui.core.api.Json;
import todo.tutorials.campustransitapplicationui.core.api.SessionHolder;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import com.fasterxml.jackson.core.type.TypeReference;
import java.net.http.HttpResponse;
import java.util.Map;

public class LoginController {
    @FXML private TextField email;
    @FXML private PasswordField password;
    @FXML private Button signInButton;
    @FXML private Label statusLabel;
    @FXML private ProgressIndicator progressIndicator;
    
    private final ApiClient api = new ApiClient();

    public void initialize() {
        // Hide progress indicator initially
        progressIndicator.setVisible(false);
        statusLabel.setText("");
        
        // Add enter key support
        password.setOnAction(this::signIn);
        email.setOnAction(e -> password.requestFocus());
    }

    public void signIn(ActionEvent e) {
        // Validate input
        if (email.getText().trim().isEmpty() || password.getText().trim().isEmpty()) {
            showError("Please enter both email and password");
            return;
        }
        
        if (!isValidEmail(email.getText().trim())) {
            showError("Please enter a valid email address");
            return;
        }
        
        // Disable UI during login
        setLoadingState(true);
        
        // Perform login in background thread
        Task<Void> loginTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                try {
                    String body = Json.M.writeValueAsString(Map.of(
                        "email", email.getText().trim(), 
                        "password", password.getText()
                    ));
                    
                    HttpResponse<String> res = api.post("/auth/login", body);

                    if (res.statusCode() == 200) {
                        Map<String, Object> response = Json.M.readValue(res.body(), new TypeReference<Map<String,Object>>(){});
                        String token = (String) response.get("token");
                        if (token == null || token.isBlank()) {
                            Platform.runLater(() -> showError("Login failed: empty token from server"));
                            return null;
                        }

                        // Temporarily set token, then validate against a protected endpoint
                        SessionHolder.setToken(token);
                        boolean tokenValid;
                        String validatePath = todo.tutorials.campustransitapplicationui.config.AppConfig.AUTH_VALIDATE_PATH;
                        try {
                            HttpResponse<String> probe = api.get(validatePath);
                            // Consider valid if not 401 (unauthenticated)
                            tokenValid = probe.statusCode() != 401;
                        } catch (Exception exProbe) {
                            // Last resort: treat network errors as invalid
                            tokenValid = false;
                        }

                        if (!tokenValid) {
                            SessionHolder.setToken(null);
                            Platform.runLater(() -> showError("Login failed: token validation failed"));
                            return null;
                        }

                        Platform.runLater(() -> {
                            showSuccess("Login successful! Redirecting...");
                            new java.util.Timer().schedule(
                                new java.util.TimerTask() {
                                    @Override
                                    public void run() {
                                        Platform.runLater(() -> {
                                            Stage stage = (Stage)((Node)e.getSource()).getScene().getWindow();
                                            new Navigator(stage).go("/todo.tutorials.campustransitapplicationui/views/dashboard.fxml",
                                                "Campus Transit - Dashboard", 1000, 800);
                                        });
                                    }
                                }, 800
                            );
                        });
                    } else {
                        Platform.runLater(() -> showError("Invalid email or password"));
                    }
                } catch (Exception ex) {
                    Platform.runLater(() -> showError("Login failed: " + ex.getMessage()));
                } finally {
                    Platform.runLater(() -> setLoadingState(false));
                }
                return null;
            }
        };
        
        new Thread(loginTask).start();
    }

    public void goToSignup(ActionEvent e){
        Stage stage = (Stage)((Node)e.getSource()).getScene().getWindow();
        new Navigator(stage).go("/todo.tutorials.campustransitapplicationui/views/signup.fxml",
            "Campus Transit - Sign Up", 420, 600);
    }
    
    private void setLoadingState(boolean loading) {
        signInButton.setDisable(loading);
        email.setDisable(loading);
        password.setDisable(loading);
        progressIndicator.setVisible(loading);
        
        if (loading) {
            signInButton.setText("Signing In...");
            statusLabel.setText("Authenticating...");
            statusLabel.setTextFill(Color.BLUE);
        } else {
            signInButton.setText("Sign In");
        }
    }
    
    private void showError(String message) {
        statusLabel.setText(message);
        statusLabel.setTextFill(Color.RED);
    }
    
    private void showSuccess(String message) {
        statusLabel.setText(message);
        statusLabel.setTextFill(Color.GREEN);
    }
    
    private boolean isValidEmail(String email) {
        return email.contains("@") && email.contains(".") && email.length() > 5;
    }
}
