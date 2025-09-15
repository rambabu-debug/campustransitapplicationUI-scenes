package todo.tutorials.campustransitapplicationui.core.ws;

import todo.tutorials.campustransitapplicationui.config.AppConfig;
import jakarta.websocket.*;
import java.net.URI;
import java.util.function.Consumer;

@ClientEndpoint
public class WsClient {
    private Session session;
    private Consumer<String> onMessage = s -> {};

    public void connect() {
        try {
            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            session = container.connectToServer(this, new URI(AppConfig.WS_ENDPOINT));
        } catch (Exception e) {
            throw new RuntimeException("WebSocket connect failed", e);
        }
    }

    public void onMessage(Consumer<String> handler){ this.onMessage = handler; }

    @OnMessage
    public void handle(String msg){
        onMessage.accept(msg); }

    public void close() {
        try {
            if (session != null) session.close();
        } catch (Exception ignored) {

        }
    }
}