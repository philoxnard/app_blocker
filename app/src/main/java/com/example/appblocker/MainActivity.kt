package com.example.appblocker

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.zxing.integration.android.IntentIntegrator
import com.google.zxing.integration.android.IntentResult

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var scanButton: Button
    private lateinit var enableAccessibilityButton: Button

    // QR code value for toggle
    companion object {
        const val TOGGLE_CODE = "APP_BLOCKER_TOGGLE_2024"
        const val PREFS_NAME = "AppBlockerPrefs"
        const val KEY_IS_ACTIVE = "isActive"
        private const val NOTIFICATION_PERMISSION_REQUEST_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        scanButton = findViewById(R.id.scanButton)
        enableAccessibilityButton = findViewById(R.id.enableAccessibilityButton)

        updateStatusDisplay()

        scanButton.setOnClickListener {
            startQRScanner()
        }

        enableAccessibilityButton.setOnClickListener {
            openAccessibilitySettings()
        }
    }

    override fun onResume() {
        super.onResume()
        updateStatusDisplay()
        checkAccessibilityService()
        manageMonitoringService()
    }

    private fun startQRScanner() {
        val integrator = IntentIntegrator(this)
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE)
        integrator.setPrompt("Scan the toggle QR code")
        integrator.setBeepEnabled(true)
        integrator.setBarcodeImageEnabled(false)
        integrator.initiateScan()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val result: IntentResult = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)

        if (result.contents != null) {
            handleScannedCode(result.contents)
        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    private fun handleScannedCode(code: String) {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        when (code) {
            TOGGLE_CODE -> {
                // Toggle the current state
                val currentState = prefs.getBoolean(KEY_IS_ACTIVE, false)
                val newState = !currentState

                prefs.edit().putBoolean(KEY_IS_ACTIVE, newState).apply()

                // Clear bypass log when authenticating with QR code
                if (BypassLogger.hasUnresolvedBypasses(this)) {
                    BypassLogger.clearBypassLog(this)
                }

                // Manage monitoring service based on new state
                if (newState) {
                    startMonitoringServiceWithPermissionCheck()
                } else {
                    MonitoringService.stop(this)
                }

                val message = if (newState) {
                    "App Blocker ACTIVATED"
                } else {
                    "App Blocker DEACTIVATED"
                }

                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                updateStatusDisplay()
            }
            else -> {
                Toast.makeText(this, "Invalid QR code", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateStatusDisplay() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isActive = prefs.getBoolean(KEY_IS_ACTIVE, false)

        if (isActive) {
            statusText.text = "Status: ACTIVE"
            statusText.setTextColor(Color.GREEN)
            // Hide accessibility button when active to prevent circumvention
            enableAccessibilityButton.visibility = View.GONE
        } else {
            statusText.text = "Status: INACTIVE"
            statusText.setTextColor(Color.RED)
            // Show accessibility button when inactive
            enableAccessibilityButton.visibility = View.VISIBLE
        }
    }

    private fun checkAccessibilityService() {
        if (!isAccessibilityServiceEnabled()) {
            Toast.makeText(
                this,
                "Please enable the Accessibility Service for app blocking to work",
                Toast.LENGTH_LONG
            ).show()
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

    private fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        startActivity(intent)
    }

    /**
     * Manages the monitoring service lifecycle based on isActive state
     * Only monitors when blocking should be active
     */
    private fun manageMonitoringService() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isActive = prefs.getBoolean(KEY_IS_ACTIVE, false)

        if (isActive) {
            startMonitoringServiceWithPermissionCheck()
        } else {
            MonitoringService.stop(this)
        }
    }

    /**
     * Start monitoring service, requesting notification permission if needed (Android 13+)
     */
    private fun startMonitoringServiceWithPermissionCheck() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ requires runtime permission for notifications
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // Request permission
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_REQUEST_CODE
                )
                return
            }
        }

        // Permission granted or not needed, start service
        try {
            MonitoringService.start(this)
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to start monitoring: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Handle permission request results
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            NOTIFICATION_PERMISSION_REQUEST_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Permission granted, start service
                    try {
                        MonitoringService.start(this)
                        Toast.makeText(this, "Monitoring service started", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(this, "Failed to start monitoring: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                } else {
                    // Permission denied
                    Toast.makeText(
                        this,
                        "Notification permission required for monitoring",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
