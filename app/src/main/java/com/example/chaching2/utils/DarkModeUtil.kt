package com.example.chaching2.utils
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
object DarkModeUtil {

    private const val PREFS_NAME = "settings"
    private const val DARK_MODE_KEY = "dark_mode"

    // Function to check if dark mode is enabled
    fun isDarkModeEnabled(context: Context): Boolean {
        val sharedPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return sharedPrefs.getBoolean(DARK_MODE_KEY, false)  // Default is false (light mode)
    }

    // Function to apply dark mode setting and save preference
    fun setDarkMode(context: Context, isEnabled: Boolean) {
        // Save the dark mode preference
        val sharedPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        sharedPrefs.edit().putBoolean(DARK_MODE_KEY, isEnabled).apply()

        // Apply the dark mode to the app
        AppCompatDelegate.setDefaultNightMode(
            if (isEnabled) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}