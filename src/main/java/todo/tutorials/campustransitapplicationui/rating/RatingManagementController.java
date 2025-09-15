package todo.tutorials.campustransitapplicationui.rating;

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

public class RatingManagementController {
    @FXML private TableView<RatingDto> ratingTable;
    @FXML private TableColumn<RatingDto, String> idColumn;
    @FXML private TableColumn<RatingDto, String> rideIdColumn;
    @FXML private TableColumn<RatingDto, String> raterRoleColumn;
    @FXML private TableColumn<RatingDto, String> scoreColumn;
    @FXML private TableColumn<RatingDto, String> commentColumn;
    
    @FXML private TextField rideIdField;
    @FXML private Slider scoreSlider;
    @FXML private TextArea commentArea;
    @FXML private Label scoreLabel;
    
    private final ApiClient api = new ApiClient();
    private final ObservableList<RatingDto> ratings = FXCollections.observableArrayList();

    public void initialize() {
        try {
            idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
            rideIdColumn.setCellValueFactory(new PropertyValueFactory<>("rideId"));
            raterRoleColumn.setCellValueFactory(new PropertyValueFactory<>("raterRole"));
            scoreColumn.setCellValueFactory(new PropertyValueFactory<>("score"));
            commentColumn.setCellValueFactory(new PropertyValueFactory<>("comment"));

            ratingTable.setItems(ratings);

            scoreSlider.setMin(1);
            scoreSlider.setMax(5);
            scoreSlider.setValue(3);
            scoreSlider.valueProperty().addListener((obs, oldVal, newVal) -> 
                scoreLabel.setText("Score: " + newVal.intValue()));
            scoreLabel.setText("Score: 3");

            Platform.runLater(this::loadRatings);
        } catch (Exception e) {
            if (ratingTable != null && ratingTable.getScene() != null) {
                Toast.show(ratingTable.getScene(), "Init error: " + e.getMessage());
            }
        }
    }

    public void createRating() {
        try {
            String rideId = rideIdField.getText();
            int score = (int) scoreSlider.getValue();
            String comment = commentArea.getText();
            
            if (rideId.isEmpty()) {
                Toast.show(ratingTable.getScene(), "Please enter ride ID");
                return;
            }
            if (score < 1 || score > 5) {
                Toast.show(ratingTable.getScene(), "Score must be between 1 and 5");
                return;
            }
            
            String body = Json.M.writeValueAsString(Map.of(
                "rideId", rideId,
                "score", score,
                "comment", comment
            ));
            
            HttpResponse<String> res = api.post("/api/ratings", body);
            if (res.statusCode() / 100 == 2) {
                Toast.show(ratingTable.getScene(), "Rating created successfully!");
                loadRatings();
                clearFields();
            } else {
                String msg = "";
                try {
                    msg = res.body();
                } catch (Exception ignored) {}
                if (msg != null && msg.length() > 200) msg = msg.substring(0,200) + "...";
                String auth = todo.tutorials.campustransitapplicationui.core.api.SessionHolder.isAuthenticated() ? "with token" : "without token";
                Toast.show(ratingTable.getScene(), "Failed to create rating (" + res.statusCode() + ", " + auth + "): " + msg);
            }
        } catch (Exception e) {
            Toast.show(ratingTable.getScene(), "Error: " + e.getMessage());
        }
    }

    public void loadRatings() {
        try {
            // This would need a GET /api/ratings endpoint in your backend
            Toast.show(ratingTable.getScene(), "Rating loading not implemented yet - add GET /api/ratings endpoint");
        } catch (Exception e) {
            Toast.show(ratingTable.getScene(), "Error loading ratings: " + e.getMessage());
        }
    }

    private void clearFields() {
        rideIdField.clear();
        scoreSlider.setValue(3);
        commentArea.clear();
    }

    public static class RatingDto {
        private final String id;
        private final String rideId;
        private final String raterRole;
        private final String score;
        private final String comment;

        public RatingDto(String id, String rideId, String raterRole, String score, String comment) {
            this.id = id;
            this.rideId = rideId;
            this.raterRole = raterRole;
            this.score = score;
            this.comment = comment;
        }

        public String getId() { return id; }
        public String getRideId() { return rideId; }
        public String getRaterRole() { return raterRole; }
        public String getScore() { return score; }
        public String getComment() { return comment; }
    }
}






