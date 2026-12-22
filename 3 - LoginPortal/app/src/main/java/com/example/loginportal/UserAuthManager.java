package com.example.loginportal;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Objects;

public class UserAuthManager {

    private static final String PREF_NAME = "LoginPortalUserPrefs";
    private static final String USER_PREFIX = "user_pwd_";

    // Default admin demo account
    private static final String DEFAULT_ADMIN_USER = "admin";
    private static final String DEFAULT_ADMIN_PASS = "12345";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isUsernameTaken(Context context, String username) {
        if (DEFAULT_ADMIN_USER.equalsIgnoreCase(username.trim())) {
            return true;
        }
        String key = USER_PREFIX + username.trim().toLowerCase();
        return getPrefs(context).contains(key);
    }

    public static boolean registerUser(Context context, String username, String password) {
        String cleanUsername = username.trim();
        if (isUsernameTaken(context, cleanUsername)) {
            return false;
        }

        String key = USER_PREFIX + cleanUsername.toLowerCase();
        getPrefs(context).edit().putString(key, password).apply();
        return true;
    }

    public static boolean validateUser(Context context, String username, String password) {
        String cleanUsername = username.trim();

        // Check default demo credentials
        if (DEFAULT_ADMIN_USER.equalsIgnoreCase(cleanUsername) && DEFAULT_ADMIN_PASS.equals(password)) {
            return true;
        }

        String key = USER_PREFIX + cleanUsername.toLowerCase();
        SharedPreferences prefs = getPrefs(context);
        if (prefs.contains(key)) {
            String savedPassword = prefs.getString(key, null);
            return Objects.equals(password, savedPassword);
        }

        return false;
    }
}
