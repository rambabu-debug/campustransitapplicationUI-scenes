package todo.tutorials.campustransitapplicationui.notifications;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

public final class Toast {
    private Toast(){}

    public static void show(Scene scene, String text){
        if (scene == null) return;
        Runnable r = () -> {
            Label l = new Label(text);
            l.getStyleClass().add("toast");

            Parent existingRoot = scene.getRoot();
            StackPane stackRoot;
            if (existingRoot instanceof StackPane) {
                stackRoot = (StackPane) existingRoot;
            } else {
                stackRoot = new StackPane();
                stackRoot.getChildren().add(existingRoot);
                scene.setRoot(stackRoot);
            }

            StackPane box = new StackPane(l);
            box.setPickOnBounds(false);
            StackPane.setAlignment(box, Pos.BOTTOM_CENTER);
            stackRoot.getChildren().add(box);

            FadeTransition ft = new FadeTransition(Duration.seconds(3), box);
            ft.setFromValue(1); ft.setToValue(0);
            ft.setOnFinished(e -> stackRoot.getChildren().remove(box));
            ft.play();
        };
        if (Platform.isFxApplicationThread()) r.run(); else Platform.runLater(r);
    }
}
