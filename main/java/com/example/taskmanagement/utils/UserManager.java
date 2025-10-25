package com.example.taskmanagement.utils;

public class UserManager {
    private static String currentUser = "Guest";

    public static String getCurrentUser() {
        return currentUser;
    }

    public static void login(String username) {
        currentUser = username;
    }

    public static void logout() {
        currentUser = "Guest";
    }

    public static boolean isGuest() {
        return "Guest".equals(currentUser);
    }
}
