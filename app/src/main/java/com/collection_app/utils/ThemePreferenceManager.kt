package com.collection_app.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

/**
 * Gestiona la preferencia de tema (claro/oscuro) usando SharedPreferences.
 *
 * Uso en App.onCreate():
 *   AppCompatDelegate.setDefaultNightMode(ThemePreferenceManager.getNightMode(this))
 *
 * Uso al alternar tema (DashboardFragment):
 *   ThemePreferenceManager.saveNightMode(context, isNightMode)
 *   AppCompatDelegate.setDefaultNightMode(...)
 */
object ThemePreferenceManager {

    private const val PREFS_NAME = "theme_prefs"
    private const val KEY_NIGHT_MODE = "night_mode"

    fun saveNightMode(context: Context, isNightMode: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_NIGHT_MODE, isNightMode)
            .apply()
    }

    fun getNightMode(context: Context): Int {
        val isNight = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_NIGHT_MODE, false) // Por defecto: tema claro
        return if (isNight) AppCompatDelegate.MODE_NIGHT_YES
               else AppCompatDelegate.MODE_NIGHT_NO
    }
}
