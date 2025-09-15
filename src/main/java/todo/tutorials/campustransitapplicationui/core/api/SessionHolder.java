package todo.tutorials.campustransitapplicationui.core.api;

public final class SessionHolder {
    private static String token;
    private SessionHolder(){}
    public static String bearer(){
        return token == null ? "" : "Bearer " + token;
    }
    public static void setToken(String t){
        token = t;
    }
    public static boolean isAuthenticated(){
        return token != null && !token.isBlank();
    }
    public static String getToken(){
        return token;
    }
}