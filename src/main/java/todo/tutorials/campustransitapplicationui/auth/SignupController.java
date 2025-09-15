package todo.tutorials.campustransitapplicationui.auth;

import todo.tutorials.campustransitapplicationui.Navigator;
import todo.tutorials.campustransitapplicationui.core.api.ApiClient;
import todo.tutorials.campustransitapplicationui.core.api.Json;
import todo.tutorials.campustransitapplicationui.core.api.SessionHolder;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.http.HttpResponse;
import java.util.Map;

public class SignupController {
    @FXML private TextField email;
    @FXML private PasswordField password;
    @FXML private PasswordField confirm;
    @FXML private ComboBox<String> role;
    @FXML private ProgressIndicator progress;
    @FXML private Label status;

    private final ApiClient api = new ApiClient();

    public void initialize(){
        if (progress != null) progress.setVisible(false);
        if (status != null) status.setText("");
        if (role != null) role.getItems().addAll("STUDENT", "DRIVER", "ADMIN");
    }

    public void signup(javafx.event.ActionEvent e){
        if (isBlank(email.getText()) || isBlank(password.getText()) || isBlank(confirm.getText()) || role.getValue()==null) {
            setStatus("Please fill all fields", true); return;
        }
        if (!password.getText().equals(confirm.getText())) { setStatus("Passwords do not match", true); return; }

        setLoading(true);
        Task<Void> task = new Task<>(){
            @Override protected Void call() {
                try {
                    String body = Json.M.writeValueAsString(Map.of(
                        "email", email.getText().trim(),
                        "passwordHash", password.getText(),
                        "role", role.getValue()
                    ));
                    String path = todo.tutorials.campustransitapplicationui.config.AppConfig.SIGNUP_PATH;
                    HttpResponse<String> res = api.postNoAuth(path, body);
                    if (res.statusCode()/100 == 2) {
                        try {
                            Map<String,Object> resp = Json.M.readValue(res.body(), Map.class);
                            Object tokenObj = resp.get("token");
                            if (tokenObj instanceof String token && !token.isBlank()) {
                                SessionHolder.setToken(token);
                                Platform.runLater(() -> navigateToDashboard((Node)e.getSource()));
                                return null;
                            }
                        } catch (Exception ignored) {}
                        Platform.runLater(() -> {
                            setStatus("Signup successful. Please sign in.", false);
                            goToLogin();
                        });
                    } else {
                        String msg = safeBody(res);
                        if (msg != null && msg.length() > 400) msg = msg.substring(0,400) + "...";
                        String finalMsg = msg;
                        Platform.runLater(() -> setStatus("Signup failed: " + res.statusCode() + "\n" + finalMsg, true));
                    }
                } catch (Exception ex) {
                    Platform.runLater(() -> setStatus("Signup failed: " + ex.getMessage(), true));
                } finally {
                    Platform.runLater(() -> setLoading(false));
                }
                return null;
            }
        };
        new Thread(task).start();
    }

    public void goToLogin(){
        Stage stage = (Stage) email.getScene().getWindow();
        new Navigator(stage).go("/todo.tutorials.campustransitapplicationui/views/login.fxml", "Campus Transit Login", 420, 560);
    }

    private void navigateToDashboard(Node source){
        Stage stage = (Stage) source.getScene().getWindow();
        new Navigator(stage).go("/todo.tutorials.campustransitapplicationui/views/dashboard.fxml", "Campus Transit - Dashboard", 1000, 800);
    }

    private void setLoading(boolean b){ if (progress != null) progress.setVisible(b); }
    private void setStatus(String msg, boolean error){
        if (status != null) {
            status.setText(msg);
            status.setStyle(error ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
        }
    }
    private static boolean isBlank(String s){ return s==null || s.trim().isEmpty(); }
    private static String safeBody(HttpResponse<String> res){ try { return res.body(); } catch (Exception e){ return ""; } }
}

