package tools;

import entities.Role;
import entities.User;

/**
 * Remembers who is logged in.
 *
 * @author rayen
 */
public final class SessionManager {

    private static User currentUser;

    private SessionManager() {
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean hasRole(Role role) {
        return currentUser != null && currentUser.getRole() == role;
    }

    public static void logout() {
        currentUser = null;
    }
}
