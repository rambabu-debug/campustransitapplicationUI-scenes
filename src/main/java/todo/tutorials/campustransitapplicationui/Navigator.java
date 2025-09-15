package todo.tutorials.campustransitapplicationui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import java.net.URL;

public class Navigator {
    private final Stage stage;
    public Navigator(Stage stage){ this.stage = stage; }

    public void go(String fxmlPath, String title, double w, double h) {
        try {
            URL fxmlUrl = getClass().getResource(fxmlPath);
            if (fxmlUrl == null) {
                throw new IllegalStateException("Resource not found: " + fxmlPath);
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Scene scene = new Scene(loader.load(), w, h);

            URL cssUrl = getClass().getResource("/todo.tutorials.campustransitapplicationui/styles/app.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            stage.setScene(scene);
            stage.setTitle(title);
            stage.show();
        } catch (Exception e) {
            StringBuilder sb = new StringBuilder();
            sb.append(e.toString());
            Throwable c = e.getCause();
            int depth = 0;
            while (c != null && depth < 5) {
                sb.append("\nCaused by: ").append(c.toString());
                c = c.getCause();
                depth++;
            }
            sb.append("\nView: ").append(fxmlPath);
            System.err.println("[Navigator] Failed to load view: " + fxmlPath);
            e.printStackTrace();

            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Load Error");
            a.setHeaderText("Failed to open view");
            String msg = sb.toString();
            if (msg.length() > 1200) msg = msg.substring(0, 1200) + "...";
            a.setContentText(msg);
            try { a.showAndWait(); } catch (Exception ignored) {}
            throw new RuntimeException("Failed to load: " + fxmlPath, e);
        }
    }
}
