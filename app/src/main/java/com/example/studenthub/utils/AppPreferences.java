
package com.example.studenthub.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public class AppPreferences {

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(
                "StudentHubPreferences", Context.MODE_PRIVATE);
    }

    public static String getLanguage(Context context) {
        return getPrefs(context).getString("language", "fr");
    }

    public static String getTheme(Context context) {
        return getPrefs(context).getString("theme", "light");
    }

    public static void setLanguage(Context context, String language) {
        getPrefs(context).edit().putString("language", language).apply();

        AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(language));
    }

    public static void setTheme(Context context, String theme) {
        getPrefs(context).edit().putString("theme", theme).apply();

        AppCompatDelegate.setDefaultNightMode(
                "dark".equals(theme)
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO);
    }

    public static void apply(Context context) {
        setThemeModeOnly(context);
        AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(getLanguage(context)));
    }

    private static void setThemeModeOnly(Context context) {
        AppCompatDelegate.setDefaultNightMode(
                "dark".equals(getTheme(context))
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO);
    }
}
