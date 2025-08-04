package com.example.missedcallautoreply

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.ViewGroup.LayoutParams
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity() {

    private lateinit var messageInput: EditText
    private val prefsName = "MissedCallPrefs"
    private val smsPermissionCode = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val messageInput = findViewById<EditText>(R.id.messageInput)
        val saveButton = findViewById<Button>(R.id.saveButton)
        val notifButton = findViewById<Button>(R.id.notificationAccessButton)
        val statusText = findViewById<TextView>(R.id.statusText)

        messageInput.setText(loadSavedMessage())

        saveButton.setOnClickListener {
            saveMessage(messageInput.text.toString())
            Toast.makeText(this, "Message saved", Toast.LENGTH_SHORT).show()
        }

        notifButton.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        updateStatusText(statusText)

        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.SEND_SMS),
            smsPermissionCode
        )
    }

    private fun updateStatusText(statusText: TextView) {
        val smsGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
        val enabledListeners = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        val notifGranted = enabledListeners?.contains(packageName) == true

        val status = buildString {
            append("SMS Permission: ${if (smsGranted) "✅ Granted" else "❌ Denied"}\n")
            append("Notification Access: ${if (notifGranted) "✅ Enabled" else "❌ Disabled"}")
        }

        statusText.text = status
    }


    // Save message to SharedPreferences
    private fun saveMessage(message: String) {
        val prefs = getSharedPreferences(prefsName, MODE_PRIVATE)
        prefs.edit().putString("auto_reply", message).apply()
    }

    // Load saved message or default fallback
    private fun loadSavedMessage(): String {
        val prefs = getSharedPreferences(prefsName, MODE_PRIVATE)
        return prefs.getString("auto_reply", "Sorry I missed your call. I’ll get back to you soon.") ?: ""
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == smsPermissionCode && grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Log.d("MainActivity", "SMS permission granted")
        } else {
            Log.e("MainActivity", "SMS permission denied")
        }
    }
}
