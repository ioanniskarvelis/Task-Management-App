package com.example.taskmanagement.utils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class ProfileManager {
    private static final String PROFILE_FILE = "user_profiles.json";
    private static final Map<String, String> userProfiles = new HashMap<>();

    static {
        loadProfiles();
    }

    // Create a new profile
    public static boolean createProfile(String username, String password) {
        if (userProfiles.containsKey(username)) {
            return false; // Username already exists
        }
        userProfiles.put(username, password);
        saveProfiles();
        return true;
    }

    // Validate user credentials
    public static boolean validateProfile(String username, String password) {
        return userProfiles.containsKey(username) && userProfiles.get(username).equals(password);
    }

    // Check if username is taken
    public static boolean isUsernameTaken(String username) {
        return userProfiles.containsKey(username);
    }

    // Save profiles to a file
    private static void saveProfiles() {
        try (Writer writer = new FileWriter(PROFILE_FILE)) {
            Gson gson = new Gson();
            gson.toJson(userProfiles, writer);
        } catch (IOException e) {
            System.err.println("Error saving profiles: " + e.getMessage());
        }
    }

    // Load profiles from a file
    private static void loadProfiles() {
        File file = new File(PROFILE_FILE);
        if (!file.exists()) {
            return; // No profiles to load
        }
        try (Reader reader = new FileReader(PROFILE_FILE)) {
            Gson gson = new Gson();
            Type type = new TypeToken<Map<String, String>>() {}.getType();
            Map<String, String> loadedProfiles = gson.fromJson(reader, type);
            if (loadedProfiles != null) {
                userProfiles.putAll(loadedProfiles);
            }
        } catch (IOException e) {
            System.err.println("Error loading profiles: " + e.getMessage());
        }
    }
}
