package db.vehicleidentificationsystem.utils;

import db.vehicleidentificationsystem.models.User;

public class SessionManager {

    private static int currentUserId;
    private static String currentUsername;
    private static String currentUserRole;
    private static User currentUser;

    public static void setCurrentUser(int userId, String username, String role) {
        currentUserId = userId;
        currentUsername = username;
        currentUserRole = role;

        // Create User object
        currentUser = new User();
        currentUser.setId(userId);
        currentUser.setUsername(username);
        currentUser.setRole(role);
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
        if (user != null) {
            currentUserId = user.getId();
            currentUsername = user.getUsername();
            currentUserRole = user.getRole();
        }
    }

    public static int getCurrentUserId() {
        return currentUserId;
    }

    public static void setCurrentUserId(int userId) {
        currentUserId = userId;
    }

    public static String getCurrentUsername() {
        return currentUsername;
    }

    public static String getCurrentUserRole() {
        return currentUserRole;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void clearSession() {
        currentUserId = 0;
        currentUsername = null;
        currentUserRole = null;
        currentUser = null;
    }

    public static boolean isLoggedIn() {
        return currentUserId > 0;
    }
}