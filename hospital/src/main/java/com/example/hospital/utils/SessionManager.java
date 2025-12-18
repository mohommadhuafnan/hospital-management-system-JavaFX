package com.example.hospital.utils;

import com.example.hospital.models.User;
import com.example.hospital.enums.UserRole;

public class SessionManager {
    private static SessionManager instance;
    private User currentUser;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean hasPermission(UserRole requiredRole) {
        if (currentUser == null) return false;
        return currentUser.getRole() == requiredRole;
    }

    public boolean hasAnyPermission(UserRole... roles) {
        if (currentUser == null) return false;
        for (UserRole role : roles) {
            if (currentUser.getRole() == role) {
                return true;
            }
        }
        return false;
    }

    public void logout() {
        currentUser = null;
    }
}