package todo.tutorials.campustransitapplicationui.payment;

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

public class PaymentManagementController {
    @FXML private TableView<PaymentDto> paymentTable;
    @FXML private TableColumn<PaymentDto, String> idColumn;
    @FXML private TableColumn<PaymentDto, String> rideIdColumn;
    @FXML private TableColumn<PaymentDto, String> amountColumn;
    @FXML private TableColumn<PaymentDto, String> statusColumn;
    @FXML private TableColumn<PaymentDto, String> providerColumn;
    
    @FXML private TextField rideIdField;
    @FXML private TextField amountField;
    @FXML private TextField paymentIdField;
    
    private final ApiClient api = new ApiClient();
    private final ObservableList<PaymentDto> payments = FXCollections.observableArrayList();

    public void initialize() {
        try {
            idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
            rideIdColumn.setCellValueFactory(new PropertyValueFactory<>("rideId"));
            amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
            statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
            providerColumn.setCellValueFactory(new PropertyValueFactory<>("provider"));

            paymentTable.setItems(payments);
            Platform.runLater(this::loadPayments);
        } catch (Exception e) {
            if (paymentTable != null && paymentTable.getScene() != null) {
                Toast.show(paymentTable.getScene(), "Init error: " + e.getMessage());
            }
        }
    }

    public void initiatePayment() {
        try {
            String rideId = rideIdField.getText();
            String amount = amountField.getText();
            
            if (rideId.isEmpty() || amount.isEmpty()) {
                Toast.show(paymentTable.getScene(), "Please enter ride ID and amount");
                return;
            }
            
            HttpResponse<String> res = api.post("/api/payments/initiate?rideId=" + rideId + "&amountCents=" + amount, "");
            if (res.statusCode() == 200) {
                Map<String, Object> payment = Json.M.readValue(res.body(), Map.class);
                Toast.show(paymentTable.getScene(), "Payment initiated! ID: " + payment.get("id"));
                loadPayments();
            } else {
                Toast.show(paymentTable.getScene(), "Failed to initiate payment: " + res.body());
            }
        } catch (Exception e) {
            Toast.show(paymentTable.getScene(), "Error: " + e.getMessage());
        }
    }

    public void markSuccess() {
        updatePaymentStatus("/success", "Payment marked as successful!");
    }

    public void markFailed() {
        updatePaymentStatus("/failed", "Payment marked as failed!");
    }

    private void updatePaymentStatus(String endpoint, String successMessage) {
        try {
            String paymentId = paymentIdField.getText();
            if (paymentId.isEmpty()) {
                Toast.show(paymentTable.getScene(), "Please enter payment ID");
                return;
            }
            
            HttpResponse<String> res = api.post("/api/payments/" + paymentId + endpoint, "");
            if (res.statusCode() == 200) {
                Toast.show(paymentTable.getScene(), successMessage);
                loadPayments();
            } else {
                Toast.show(paymentTable.getScene(), "Failed to update payment: " + res.body());
            }
        } catch (Exception e) {
            Toast.show(paymentTable.getScene(), "Error: " + e.getMessage());
        }
    }

    public void loadPayments() {
        try {
            // This would need a GET /api/payments endpoint in your backend
            Toast.show(paymentTable.getScene(), "Payment loading not implemented yet - add GET /api/payments endpoint");
        } catch (Exception e) {
            Toast.show(paymentTable.getScene(), "Error loading payments: " + e.getMessage());
        }
    }

    public static class PaymentDto {
        private final String id;
        private final String rideId;
        private final String amount;
        private final String status;
        private final String provider;

        public PaymentDto(String id, String rideId, String amount, String status, String provider) {
            this.id = id;
            this.rideId = rideId;
            this.amount = amount;
            this.status = status;
            this.provider = provider;
        }

        public String getId() { return id; }
        public String getRideId() { return rideId; }
        public String getAmount() { return amount; }
        public String getStatus() { return status; }
        public String getProvider() { return provider; }
    }
}






