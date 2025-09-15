package todo.tutorials.campustransitapplicationui.config;

import java.io.InputStream;
import java.util.Properties;

public final class AppConfig {
    private AppConfig(){}

    private static final Properties P = loadProperties();

    public static final String API_BASE = value("API_BASE", "http://localhost:8080");
    public static final String WS_ENDPOINT = value("WS_ENDPOINT", "ws://localhost:8080/ws");
    public static final String AUTH_VALIDATE_PATH = value("AUTH_VALIDATE_PATH", "/auth/me");
    public static final String SIGNUP_PATH = value("SIGNUP_PATH", "/auth/signup");

    private static String value(String key, String def){
        String sys = System.getProperty(key);
        if (sys != null && !sys.isBlank()) return sys;
        String env = System.getenv(key);
        if (env != null && !env.isBlank()) return env;
        String p = P.getProperty(key);
        return p != null && !p.isBlank() ? p : def;
    }

    private static Properties loadProperties(){
        Properties props = new Properties();
        try (InputStream in = AppConfig.class.getResourceAsStream("/application.properties")){
            if (in != null) props.load(in);
        } catch (Exception ignored) {}
        return props;
    }
}
