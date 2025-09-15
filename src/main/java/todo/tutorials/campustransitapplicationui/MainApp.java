package todo.tutorials.campustransitapplicationui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        try {
            System.out.println("Attempting to load FXML...");
            
            // Let's try the exact path from the file structure we saw earlier
            String fxmlPath = "/todo.tutorials.campustransitapplicationui/views/login.fxml";
            java.net.URL resource = getClass().getResource(fxmlPath);
            System.out.println("Trying path: " + fxmlPath + " -> " + resource);
            
            if (resource == null) {
                // If that doesn't work, let's try creating a simple login screen programmatically
                System.out.println("FXML not found, creating simple login screen...");
                Scene scene = createSimpleLoginScene(stage);
                stage.setScene(scene);
                stage.setTitle("Campus Transit");
                stage.setResizable(false);
                stage.show();
                return;
            }
            
            FXMLLoader fxml = new FXMLLoader(resource);
            Scene scene = new Scene(fxml.load(), 420, 560);
            
            // Load CSS
            try {
                java.net.URL cssResource = getClass().getResource("/todo.tutorials.campustransitapplicationui/styles/app.css");
                System.out.println("CSS Resource URL: " + cssResource);
                if (cssResource != null) {
                    scene.getStylesheets().add(cssResource.toExternalForm());
                    System.out.println("✅ CSS loaded successfully");
                } else {
                    System.out.println("⚠️ CSS not found, continuing without styles");
                }
            } catch (Exception cssEx) {
                System.out.println("⚠️ CSS loading failed: " + cssEx.getMessage());
            }
            
            stage.setScene(scene);
            stage.setTitle("Campus Transit");
            stage.setResizable(false);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private Scene createSimpleLoginScene(Stage stage) {
        VBox root = new VBox(10);
        root.setStyle("-fx-padding: 20; -fx-alignment: center; -fx-background-color: linear-gradient(to bottom right, #667eea, #764ba2);");
        
        Label title = new Label("🚌 Campus Transit");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.setPrefWidth(200);
        emailField.setStyle("-fx-background-color: white; -fx-background-radius: 5; -fx-border-radius: 5;");
        
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefWidth(200);
        passwordField.setStyle("-fx-background-color: white; -fx-background-radius: 5; -fx-border-radius: 5;");
        
        Button loginButton = new Button("Sign In");
        loginButton.setPrefWidth(200);
        loginButton.setStyle("-fx-background-color: #4f46e5; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        
        loginButton.setOnAction(e -> {
            System.out.println("Login clicked - Email: " + emailField.getText());
            // For now, just show a simple message
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Login");
            alert.setHeaderText("Login Successful!");
            alert.setContentText("Welcome to Campus Transit Management System");
            alert.showAndWait();
        });
        
        root.getChildren().addAll(title, emailField, passwordField, loginButton);
        
        return new Scene(root, 420, 560);
    }
    
    public static void main(String[] args) {
         launch(args);
        }
    }

