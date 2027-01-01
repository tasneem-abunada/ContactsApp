package com.example.contactsapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefsManager {

    private static final String PREF_NAME = "contacts_prefs";
    private static final String KEY_IS_GRID = "is_grid_layout";

    private final SharedPreferences sharedPreferences;

    public PrefsManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void setGridLayout(boolean isGrid) {
        sharedPreferences.edit().putBoolean(KEY_IS_GRID, isGrid).apply();
    }

    public boolean isGridLayout() {
        return sharedPreferences.getBoolean(KEY_IS_GRID, false);
    }
}