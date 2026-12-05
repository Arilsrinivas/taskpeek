package com.taskpeek.app.util

import android.content.Context
import android.content.SharedPreferences

object PreferenceHelper {

    private const val PREF_NAME = "taskpeek_preferences"
    private const val KEY_MONITORING_ENABLED = "key_monitoring_enabled"
    private const val KEY_NOTIFICATIONS_ENABLED = "key_notifications_enabled"
    private const val KEY_DEFAULT_REMINDER = "key_default_reminder"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun isMonitoringEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_MONITORING_ENABLED, false)
    }

    fun setMonitoringEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_MONITORING_ENABLED, enabled).apply()
    }

    fun isNotificationsEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_NOTIFICATIONS_ENABLED, true)
    }

    fun setNotificationsEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply()
    }

    fun getDefaultReminder(context: Context): String {
        return getPrefs(context).getString(KEY_DEFAULT_REMINDER, "10 minutes before") ?: "10 minutes before"
    }

    fun setDefaultReminder(context: Context, reminder: String) {
        getPrefs(context).edit().putString(KEY_DEFAULT_REMINDER, reminder).apply()
    }
}
