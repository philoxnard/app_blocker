package com.example.appblocker

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.integration.android.IntentIntegrator

/**
 * Full-screen lock activity that requires QR authentication to dismiss
 * Shown when accessibility service is disabled while blocking should be active
 */
class LockActivity : AppCompatActivity() {

    private lateinit var bypassCountText: TextView
    private lateinit var bypassLogText: TextView
    private lateinit var scanButton: Button
    private lateinit var openSettingsButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lock)

        // Make this activity full-screen and difficult to dismiss
        supportActionBar?.hide()

        bypassCountText = findViewById(R.id.bypassCountText)
        bypassLogText = findViewById(R.id.bypassLogText)
        scanButton = findViewById(R.id.scanButton)
        openSettingsButton = findViewById(R.id.openSettingsButton)

        updateBypassInfo()

        scanButton.setOnClickListener {
            startQRScanner()
        }

        openSettingsButton.setOnClickListener {
            openAccessibilitySettings()
        }
    }

    override fun onResume() {
        super.onResume()
        updateBypassInfo()
    }

    private fun updateBypassInfo() {
        val count = BypassLogger.getBypassCount(this)
        val log = BypassLogger.getBypassLog(this)

        bypassCountText.text = "Bypass Attempts: $count"
        bypassLogText.text = log
    }

    private fun startQRScanner() {
        val integrator = IntentIntegrator(this)
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE)
        integrator.setPrompt("Scan QR code to authenticate")
        integrator.setBeepEnabled(true)
        integrator.setCameraId(0)
        integrator.initiateScan()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
        if (result != null) {
            if (result.contents != null) {
                handleScannedCode(result.contents)
            } else {
                Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show()
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    private fun handleScannedCode(code: String) {
        when (code) {
            MainActivity.TOGGLE_CODE -> {
                // Valid QR code - clear bypass log and dismiss
                BypassLogger.clearBypassLog(this)
                Toast.makeText(this, "Authenticated - Bypass log cleared", Toast.LENGTH_SHORT).show()
                finish()
            }
            else -> {
                Toast.makeText(this, "Invalid QR code", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        startActivity(intent)
    }

    /**
     * Prevent back button from dismissing without authentication
     */
    override fun onBackPressed() {
        Toast.makeText(this, "QR code authentication required", Toast.LENGTH_SHORT).show()
        // Don't call super.onBackPressed() to prevent dismissal
    }
}
