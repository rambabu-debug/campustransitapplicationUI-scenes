package todo.tutorials.campustransitapplicationui.booking;

import todo.tutorials.campustransitapplicationui.core.api.ApiClient;
import todo.tutorials.campustransitapplicationui.core.api.Json;
import todo.tutorials.campustransitapplicationui.core.ws.WsClient;
import todo.tutorials.campustransitapplicationui.map.MapBridge;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import java.net.http.HttpResponse;
import java.util.Map;

public class BookingController {
    @FXML private TextField pickup;
    @FXML private TextField drop;
    @FXML private TextField pax;
    @FXML private Label fareLabel;
    @FXML private Label etaLabel;
    @FXML private AnchorPane mapPane;

    private final ApiClient api = new ApiClient();
    private final WsClient ws = new WsClient();
    private WebView webView;
    private MapBridge mapBridge;

    public void initialize() {
        webView = new WebView();
        WebEngine engine = webView.getEngine();
        engine.load(getClass().getResource("/todo.tutorials.campustransitapplicationui/map/leaflet.html").toExternalForm());
        mapBridge = new MapBridge(engine);
        AnchorPane.setTopAnchor(webView, 0.0);
        AnchorPane.setBottomAnchor(webView, 0.0);
        AnchorPane.setLeftAnchor(webView, 0.0);
        AnchorPane.setRightAnchor(webView, 0.0);
        mapPane.getChildren().add(webView);
        ws.onMessage(msg -> Platform.runLater(() -> mapBridge.handle(msg)));
        ws.connect();
    }

    public void bookNow() {
        try {
            if (isBlank(pickup.getText()) || isBlank(drop.getText()) || isBlank(pax.getText())) {
                showError("Please enter pickup, drop and passenger count.");
                return;
            }
            double[] p = parseAndValidateLatLng(pickup.getText(), "pickup");
            double[] d = parseAndValidateLatLng(drop.getText(), "drop");
            int passengers = Integer.parseInt(pax.getText().trim());
            if (passengers <= 0) {
                showError("Passenger count must be greater than 0.");
                return;
            }

            Map<String, Object> body = Map.of(
                    "pickupLat", p[0], "pickupLng", p[1],
                    "dropLat", d[0], "dropLng", d[1],
                    "pax", passengers
            );
            String payload = Json.M.writeValueAsString(body);
            HttpResponse<String> res = api.post("/api/booking/ride", payload);
            if (res.statusCode() / 100 != 2) {
                String bodySnippet = res.body() == null ? "" : (res.body().length() > 500 ? res.body().substring(0,500) + "..." : res.body());
                showError("Booking failed: HTTP " + res.statusCode() + (bodySnippet.isEmpty()?"":"\n" + bodySnippet));
                return;
            }

            Map<String, Object> r = Json.M.readValue(res.body(), Map.class);
            Number fareCents = safeNumber(r.get("fareCents"));
            Number etaSeconds = safeNumber(r.get("etaSeconds"));
            if (fareCents == null || etaSeconds == null) {
                showError("Unexpected response from server.");
                return;
            }
            fareLabel.setText("Fare: ₹" + (fareCents.intValue() / 100.0));
            etaLabel.setText("ETA: " + etaSeconds + "s");
        } catch (NumberFormatException ex) {
            showError("Invalid number format. Use lat,lng and integer passengers.");
        } catch (Exception ex) {
            showError("Booking failed: " + ex.getMessage());
        }
    }

    public void batchBook() { bookNow(); }

    public void sos() {
        try {
            double[] p = parseAndValidateLatLng(pickup.getText(), "pickup");
            api.post("/api/ops/sos?lat=" + p[0] + "&lng=" + p[1], "");
        } catch (Exception ex) {
            showError("SOS failed: " + ex.getMessage());
        }
    }

    private static double[] parseAndValidateLatLng(String value, String label){
        if (value == null) throw new IllegalArgumentException("Please enter " + label + " coordinates as lat,lng");
        String[] parts = value.split(",");
        if (parts.length != 2) throw new IllegalArgumentException("Invalid " + label + ": expected format lat,lng");
        double lat = Double.parseDouble(parts[0].trim());
        double lng = Double.parseDouble(parts[1].trim());
        if (lat < -90 || lat > 90) throw new IllegalArgumentException("Invalid " + label + " latitude: must be between -90 and 90");
        if (lng < -180 || lng > 180) throw new IllegalArgumentException("Invalid " + label + " longitude: must be between -180 and 180");
        return new double[]{ lat, lng };
    }

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }

    private static Number safeNumber(Object o) {
        if (o instanceof Number) return (Number) o;
        try {
            return o == null ? null : Double.parseDouble(String.valueOf(o));
        } catch (Exception ignored) { return null; }
    }

    private void showError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}