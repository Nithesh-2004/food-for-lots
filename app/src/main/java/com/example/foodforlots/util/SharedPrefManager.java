package com.example.foodforlots.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefManager {
    private static final String PREF_NAME = "foodforlots_pref";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_CARD_STYLE = "card_style";
    private static final String KEY_HISTORY_LIMIT = "history_limit";
    private static final String KEY_PROFILE_IMAGE_URI = "profile_image_uri";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public SharedPrefManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void setLoggedIn(boolean isLoggedIn, String email, String name) {
        editor.putBoolean(KEY_IS_LOGGED_IN, isLoggedIn);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_USER_NAME, name);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public String getUserEmail() {
        return pref.getString(KEY_USER_EMAIL, "");
    }

    public String getUserName() {
        return pref.getString(KEY_USER_NAME, "User");
    }

    public void setDarkMode(boolean isDarkMode) {
        editor.putBoolean(KEY_DARK_MODE, isDarkMode);
        editor.apply();
    }

    public boolean isDarkMode() {
        return pref.getBoolean(KEY_DARK_MODE, false);
    }

    public void setCardStyle(String style) {
        editor.putString(KEY_CARD_STYLE, style);
        editor.apply();
    }

    public String getCardStyle() {
        return pref.getString(KEY_CARD_STYLE, "Default");
    }

    public void setHistoryLimit(int limit) {
        editor.putInt(KEY_HISTORY_LIMIT, limit);
        editor.apply();
    }

    public int getHistoryLimit() {
        return pref.getInt(KEY_HISTORY_LIMIT, 20);
    }

    public void setProfileImageUri(String uri) {
        editor.putString(KEY_PROFILE_IMAGE_URI, uri);
        editor.apply();
    }

    public String getProfileImageUri() {
        return pref.getString(KEY_PROFILE_IMAGE_URI, "");
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}
