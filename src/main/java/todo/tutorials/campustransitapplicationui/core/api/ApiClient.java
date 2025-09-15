package todo.tutorials.campustransitapplicationui.core.api;

import todo.tutorials.campustransitapplicationui.config.AppConfig;

import java.net.URI;
import java.net.http.*;

public class ApiClient {
    private final HttpClient http = HttpClient.newHttpClient();

    public HttpResponse<String> post(String path, String json) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(AppConfig.API_BASE + path))
                .header("Content-Type","application/json")
                .header("Authorization", SessionHolder.bearer())
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return http.send(req, HttpResponse.BodyHandlers.ofString());
    }

    public HttpResponse<String> postNoAuth(String path, String json) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(AppConfig.API_BASE + path))
                .header("Content-Type","application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return http.send(req, HttpResponse.BodyHandlers.ofString());
    }

    public HttpResponse<String> get(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(AppConfig.API_BASE + path))
                .header("Authorization", SessionHolder.bearer())
                .GET().build();
        return http.send(req, HttpResponse.BodyHandlers.ofString());
    }

    public HttpResponse<String> getNoAuth(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(AppConfig.API_BASE + path))
                .GET().build();
        return http.send(req, HttpResponse.BodyHandlers.ofString());
    }

    public HttpResponse<String> patch(String path, String json) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(AppConfig.API_BASE + path))
                .header("Content-Type","application/json")
                .header("Authorization", SessionHolder.bearer())
                .method("PATCH", HttpRequest.BodyPublishers.ofString(json))
                .build();
        return http.send(req, HttpResponse.BodyHandlers.ofString());
    }

    public HttpResponse<String> delete(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(AppConfig.API_BASE + path))
                .header("Authorization", SessionHolder.bearer())
                .DELETE().build();
        return http.send(req, HttpResponse.BodyHandlers.ofString());
    }
}