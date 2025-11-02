package com.example.appblocker

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.*

/**
 * Manages logging of bypass attempts (when accessibility service is disabled while blocking is active)
 */
object BypassLogger {
    private const val PREFS_NAME = "BypassLogPrefs"
    private const val KEY_BYPASS_LOG = "bypassLog"
    private const val KEY_BYPASS_COUNT = "bypassCount"
    private const val MAX_LOG_ENTRIES = 100

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

    /**
     * Log a bypass attempt
     */
    fun logBypass(context: Context) {
        val prefs = getPrefs(context)
        val currentLog = prefs.getString(KEY_BYPASS_LOG, "") ?: ""
        val currentCount = prefs.getInt(KEY_BYPASS_COUNT, 0)

        val timestamp = dateFormat.format(Date())
        val newEntry = "[$timestamp] Accessibility service disabled while blocking was active\n"

        // Keep only the most recent entries
        val logLines = currentLog.split("\n").filter { it.isNotBlank() }
        val updatedLog = if (logLines.size >= MAX_LOG_ENTRIES) {
            logLines.takeLast(MAX_LOG_ENTRIES - 1).joinToString("\n") + "\n" + newEntry
        } else {
            currentLog + newEntry
        }

        prefs.edit()
            .putString(KEY_BYPASS_LOG, updatedLog)
            .putInt(KEY_BYPASS_COUNT, currentCount + 1)
            .apply()
    }

    /**
     * Get the full bypass log
     */
    fun getBypassLog(context: Context): String {
        return getPrefs(context).getString(KEY_BYPASS_LOG, "No bypass attempts logged") ?: "No bypass attempts logged"
    }

    /**
     * Get the count of bypass attempts
     */
    fun getBypassCount(context: Context): Int {
        return getPrefs(context).getInt(KEY_BYPASS_COUNT, 0)
    }

    /**
     * Clear the bypass log (requires QR code authentication)
     */
    fun clearBypassLog(context: Context) {
        getPrefs(context).edit()
            .putString(KEY_BYPASS_LOG, "")
            .putInt(KEY_BYPASS_COUNT, 0)
            .apply()
    }

    /**
     * Check if there are unresolved bypass attempts
     */
    fun hasUnresolvedBypasses(context: Context): Boolean {
        return getBypassCount(context) > 0
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
}
