package com.example.studenthub.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(
                "StudentHubSession", Context.MODE_PRIVATE);
    }

    public void saveUser(int userId) {
        preferences.edit().putInt("user_id", userId).apply();
    }

    public int getUserId() {
        return preferences.getInt("user_id", -1);
    }

    public void logout() {
        preferences.edit().clear().apply();
    }
}