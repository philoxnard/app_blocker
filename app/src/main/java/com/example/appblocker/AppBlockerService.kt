package com.example.appblocker

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class AppBlockerService : AccessibilityService() {

    // Package names of apps to block
    private val blockedApps = setOf(
        "com.android.chrome",           // Chrome Browser
        "com.chrome.beta",              // Chrome Beta
        "com.chrome.dev",               // Chrome Dev
        "com.chrome.canary",            // Chrome Canary
        "com.google.android.youtube",   // YouTube
        "com.google.android.youtube.tv" // YouTube TV
    )

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return

            // Check if blocker is active
            val prefs = getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)
            val isActive = prefs.getBoolean(MainActivity.KEY_IS_ACTIVE, false)

            if (isActive && packageName in blockedApps) {
                blockApp(packageName)
            }
        }
    }

    private fun blockApp(packageName: String) {
        // Go back to home screen to block the app
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)

        // Show a toast notification
        val appName = when (packageName) {
            "com.android.chrome", "com.chrome.beta", "com.chrome.dev", "com.chrome.canary" -> "Chrome"
            "com.google.android.youtube", "com.google.android.youtube.tv" -> "YouTube"
            else -> "This app"
        }

        Toast.makeText(
            this,
            "$appName is blocked. Scan the deactivation code to disable blocking.",
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onInterrupt() {
        // Required override - called when the service is interrupted
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Toast.makeText(this, "App Blocker Service Connected", Toast.LENGTH_SHORT).show()
    }
}
