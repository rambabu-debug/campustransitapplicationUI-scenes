package todo.tutorials.campustransitapplicationui.map;


import javafx.scene.web.WebEngine;
import netscape.javascript.JSObject;

public class MapBridge {
    private final WebEngine engine;
    public MapBridge(WebEngine engine) { this.engine = engine; }

    public void handle(String json) {
        // Expects leaflet.html to define window.handleEvent(evt)
        String script = "window.handleEvent && window.handleEvent(" + json + ");";
        engine.executeScript(script);
    }
}