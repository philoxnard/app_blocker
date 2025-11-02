package com.example.appblocker

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*

/**
 * Foreground service that monitors accessibility service state
 * Only runs when blocking should be active (isActive = true)
 */
class MonitoringService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var monitoringJob: Job? = null
    private var bypassDetected = false
    private var startTimeMs: Long = 0

    companion object {
        private const val NOTIFICATION_CHANNEL_ID = "monitoring_channel"
        private const val MONITORING_NOTIFICATION_ID = 1
        private const val BYPASS_NOTIFICATION_ID = 2
        private const val SETUP_NOTIFICATION_ID = 3
        private const val CHECK_INTERVAL_MS = 2000L // Check every 2 seconds
        private const val GRACE_PERIOD_MS = 30000L // 30 seconds grace period to enable accessibility

        fun start(context: Context) {
            val intent = Intent(context, MonitoringService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, MonitoringService::class.java)
            context.stopService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        startTimeMs = System.currentTimeMillis()
        createNotificationChannel()
        startForeground(MONITORING_NOTIFICATION_ID, createMonitoringNotification())
        startMonitoring()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY // Restart service if killed
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        monitoringJob?.cancel()
        serviceScope.cancel()
    }

    private fun startMonitoring() {
        monitoringJob = serviceScope.launch {
            while (isActive) {
                try {
                    checkAccessibilityServiceState()
                } catch (e: Exception) {
                    // Log error but don't crash
                    e.printStackTrace()
                }
                delay(CHECK_INTERVAL_MS)
            }
        }
    }

    private fun checkAccessibilityServiceState() {
        try {
            val prefs = getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)
            val shouldBeActive = prefs.getBoolean(MainActivity.KEY_IS_ACTIVE, false)

            // Only care about accessibility state if blocking should be active
            if (!shouldBeActive) {
                return
            }

            val isAccessibilityEnabled = isAccessibilityServiceEnabled()
            val currentTimeMs = System.currentTimeMillis()
            val isInGracePeriod = (currentTimeMs - startTimeMs) < GRACE_PERIOD_MS

            if (!isAccessibilityEnabled) {
                if (isInGracePeriod) {
                    // During grace period: just show a warning notification, don't log as bypass
                    showSetupNotification()
                } else if (!bypassDetected) {
                    // After grace period: treat as bypass
                    bypassDetected = true
                    handleBypassDetected()
                }
            } else {
                // Accessibility is enabled
                removeSetupNotification()
                if (bypassDetected) {
                    // Accessibility service was re-enabled, but bypass log remains until cleared by QR
                    bypassDetected = false
                    removeBypassNotification()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handleBypassDetected() {
        try {
            // Log the bypass attempt
            BypassLogger.logBypass(this)

            // Show persistent bypass notification
            showBypassNotification()

            // Launch full-screen lock activity
            launchLockActivity()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val expectedComponentName = "$packageName/${AppBlockerService::class.java.canonicalName}"
        val enabledServicesSetting = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        return enabledServicesSetting.contains(expectedComponentName)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "App Blocker Monitoring",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitors app blocker status"
                setShowBadge(false)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }
    }

    private fun createMonitoringNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("App Blocker Active")
            .setContentText("Monitoring is active")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun showBypassNotification() {
        try {
            val intent = Intent(this, LockActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val notification = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
                .setContentTitle("⚠️ BLOCKING BYPASSED")
                .setContentText("Accessibility service was disabled. Tap to authenticate.")
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setOngoing(true) // Cannot be dismissed
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(false)
                .build()

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.notify(BYPASS_NOTIFICATION_ID, notification)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun removeBypassNotification() {
        try {
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.cancel(BYPASS_NOTIFICATION_ID)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun launchLockActivity() {
        try {
            val intent = Intent(this, LockActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showSetupNotification() {
        try {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            val pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val notification = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
                .setContentTitle("Setup Required")
                .setContentText("Enable Accessibility Service to activate app blocking. Tap to open settings.")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setOngoing(true)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(false)
                .build()

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.notify(SETUP_NOTIFICATION_ID, notification)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun removeSetupNotification() {
        try {
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.cancel(SETUP_NOTIFICATION_ID)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
