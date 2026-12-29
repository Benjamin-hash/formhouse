package com.formhouse.config;

import com.formhouse.model.User;

/**
 * Holds the signed-in user for the current desktop session.
 * Controllers read this instead of threading User through every constructor.
 */
public final class Session {

    private static User currentUser;

    private Session() {}

    public static void setUser(User user) {
        currentUser = user;
    }

    public static User getUser() {
        return currentUser;
    }

    public static void clear() {
        currentUser = null;
    }

    public static boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public static int userId() {
        if (currentUser == null) {
            throw new IllegalStateException("No user signed in");
        }
        return currentUser.getId();
    }
}
