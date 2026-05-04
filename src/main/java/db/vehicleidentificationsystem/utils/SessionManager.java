package db.vehicleidentificationsystem.utils;

public class SessionManager {
    private static int currentUserId = -1;
    private static String currentUsername = null;
    private static String currentRole = null;

    public static void setCurrentUser(int userId, String username, String role) {
        currentUserId = userId;
        currentUsername = username;
        currentRole = role;
    }

    public static int getCurrentUserId() { return currentUserId; }
    public static String getCurrentUsername() { return currentUsername; }
    public static String getCurrentRole() { return currentRole; }

    public static void clearSession() {
        currentUserId = -1;
        currentUsername = null;
        currentRole = null;
    }

    public static boolean isLoggedIn() {
        return currentUserId != -1;
    }
}