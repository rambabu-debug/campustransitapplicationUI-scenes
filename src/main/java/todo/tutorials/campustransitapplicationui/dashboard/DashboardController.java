package todo.tutorials.campustransitapplicationui.dashboard;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import todo.tutorials.campustransitapplicationui.Navigator;
import todo.tutorials.campustransitapplicationui.core.api.SessionHolder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DashboardController {
    @FXML private VBox dashboardPane;
    @FXML private Label welcomeLabel;
    @FXML private Label timeLabel;
    @FXML private Label statusLabel;
    @FXML private Button userManagementBtn;
    @FXML private Button driverManagementBtn;
    @FXML private Button rideManagementBtn;
    @FXML private Button paymentManagementBtn;
    @FXML private Button ratingManagementBtn;
    @FXML private Button bookingBtn;
    @FXML private Button logoutBtn;

    public void initialize() {
        setupWelcomeMessage();
        setupTimeDisplay();
        setupButtonAnimations();
        setupStatusDisplay();
    }
    
    private void setupWelcomeMessage() {
        String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        String greeting = getGreeting();
        welcomeLabel.setText(greeting + " Welcome to Campus Transit Management System");
    }
    
    private void setupTimeDisplay() {
        if (timeLabel != null) {
            timeLabel.setText("Current Time: " + LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy - HH:mm:ss")));
        }
    }
    
    private void setupStatusDisplay() {
        if (statusLabel != null) {
            statusLabel.setText("🟢 System Online • Ready to serve");
        }
    }
    
    private String getGreeting() {
        int hour = LocalDateTime.now().getHour();
        if (hour < 12) return "Good Morning! ";
        if (hour < 17) return "Good Afternoon! ";
        return "Good Evening! ";
    }
    
    private void setupButtonAnimations() {
        Button[] buttons = {userManagementBtn, driverManagementBtn, rideManagementBtn, 
                          paymentManagementBtn, ratingManagementBtn, bookingBtn, logoutBtn};
        
        for (Button button : buttons) {
            if (button != null) {
                // Hover effects
                button.setOnMouseEntered(e -> {
                    ScaleTransition scaleIn = new ScaleTransition(Duration.millis(150), button);
                    scaleIn.setToX(1.05);
                    scaleIn.setToY(1.05);
                    scaleIn.play();
                });
                
                button.setOnMouseExited(e -> {
                    ScaleTransition scaleOut = new ScaleTransition(Duration.millis(150), button);
                    scaleOut.setToX(1.0);
                    scaleOut.setToY(1.0);
                    scaleOut.play();
                });
            }
        }
    }

    public void openUserManagement() {
        Navigator navigator =  new Navigator((Stage) dashboardPane.getScene().getWindow());
        navigator.go("/todo.tutorials.campustransitapplicationui/views/user-management.fxml",
                    "User Management", 800, 600);
    }

    public void openDriverManagement() {
        Navigator navigator = new Navigator((Stage) dashboardPane.getScene().getWindow());
        navigator.go("/todo.tutorials.campustransitapplicationui/views/driver-management.fxml",
                    "Driver Management", 800, 600);
    }

    public void openRideManagement() {
        Navigator navigator = new Navigator((Stage) dashboardPane.getScene().getWindow());
        navigator.go("/todo.tutorials.campustransitapplicationui/views/ride-management.fxml",
                    "Ride Management", 1000, 700);
    }

    public void openPaymentManagement() {
        Navigator navigator = new Navigator((Stage) dashboardPane.getScene().getWindow());
        navigator.go("/todo.tutorials.campustransitapplicationui/views/payment-management.fxml",
                    "Payment Management", 800, 600);
    }

    public void openRatingManagement() {
        Navigator navigator = new Navigator((Stage) dashboardPane.getScene().getWindow());
        navigator.go("/todo.tutorials.campustransitapplicationui/views/rating-management.fxml",
                    "Rating Management", 800, 600);
    }

    public void openBooking() {
        Navigator navigator = new Navigator((Stage) dashboardPane.getScene().getWindow());
        navigator.go("/todo.tutorials.campustransitapplicationui/views/booking.fxml",
                    "Ride Booking", 800, 600);
    }

    public void logout() {
        // Clear session
        SessionHolder.setToken(null);
        
        // Navigate back to Login
        Navigator navigator = new Navigator((Stage) dashboardPane.getScene().getWindow());
        navigator.go("/todo.tutorials.campustransitapplicationui/views/login.fxml",
                    "Campus Transit Login", 420, 560);
    }
}






