package com.example.taskreminder.data.local.pref

import android.content.Context
import android.content.SharedPreferences

/**
 * Manager class for handling Application Shared Preferences.
 */
class PreferenceManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    var isFirstRun: Boolean
        get() = prefs.getBoolean(KEY_IS_FIRST_RUN, true)
        set(value) = prefs.edit().putBoolean(KEY_IS_FIRST_RUN, value).apply()

    var isDarkModeEnabled: Boolean
        get() = prefs.getBoolean(KEY_DARK_MODE, false)
        set(value) = prefs.edit().putBoolean(KEY_DARK_MODE, value).apply()

    var userName: String
        get() = prefs.getString(KEY_USER_NAME, "Pengguna") ?: "Pengguna"
        set(value) = prefs.edit().putString(KEY_USER_NAME, value).apply()

    var isNotificationEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATION, false)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFICATION, value).apply()
   
    fun clearAllPreferences() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREF_NAME = "task_reminder_prefs"
        private const val KEY_IS_FIRST_RUN = "key_is_first_run"
        private const val KEY_DARK_MODE = "key_dark_mode"
        private const val KEY_USER_NAME = "key_user_name"
        private const val KEY_NOTIFICATION = "key_notification"
    }
}
