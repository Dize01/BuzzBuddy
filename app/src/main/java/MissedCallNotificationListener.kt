package com.example.missedcallautoreply

import android.os.Handler
import android.os.Looper
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.telephony.SmsManager
import android.util.Log
import android.widget.Toast

class MissedCallNotificationListener : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val packageName = sbn.packageName
        val extras = sbn.notification.extras
        val title = extras.getString("android.title") ?: ""
        val text = extras.getString("android.text") ?: ""

        Log.d("MissedCall", "📢 Package: $packageName")
        Log.d("MissedCall", "🔔 Title: $title")
        Log.d("MissedCall", "📝 Text: $text")

        // Check if it's a missed call notification
        if (title.contains("missed call", ignoreCase = true) || text.contains("missed call", ignoreCase = true)) {
            val number = extractNumber(text)
            if (number != null && isValidNumber(number)) {
                if (shouldSendSMS(number)) {
                    Log.d("MissedCall", "📞 Missed call from: $number")
                    sendAutoSMS(number)
                    updateLastSentTime(number)
                } else {
                    Log.w("MissedCall", "⏳ Skipping SMS to $number (recently sent)")
                }
            } else {
                Log.w("MissedCall", "❌ No valid number found to reply to.")
            }
        }
    }

    private fun extractNumber(text: String): String? {
        val regex = Regex("\\+?\\d[\\d\\s()-]{7,}")
        return regex.find(text)?.value
    }

    private fun isValidNumber(number: String): Boolean {
        return !number.contains("*") && number.length >= 8
    }

    private fun shouldSendSMS(number: String): Boolean {
        val prefs = getSharedPreferences("MissedCallPrefs", MODE_PRIVATE)
        val lastSent = prefs.getLong("last_sent_$number", 0L)
        val now = System.currentTimeMillis()
        val cooldownMillis = 1 * 60 * 1000  // 30 minutes

        return (now - lastSent) > cooldownMillis
    }

    private fun updateLastSentTime(number: String) {
        val prefs = getSharedPreferences("MissedCallPrefs", MODE_PRIVATE)
        prefs.edit().putLong("last_sent_$number", System.currentTimeMillis()).apply()
    }

    private fun sendAutoSMS(number: String) {
        try {
            val prefs = getSharedPreferences("MissedCallPrefs", MODE_PRIVATE)
            val message = prefs.getString(
                "auto_reply",
                "Sorry I missed your call. I’ll get back to you soon."
            ) ?: ""

            val smsManager = SmsManager.getDefault()
            val parts = smsManager.divideMessage(message)

            if (parts.size > 1) {
                smsManager.sendMultipartTextMessage(number, null, parts, null, null)
                Log.d("MissedCall", "✅ Sent multipart SMS (${parts.size} parts) to $number")
            } else {
                smsManager.sendTextMessage(number, null, message, null, null)
                Log.d("MissedCall", "✅ Sent SMS to $number")
            }

            Handler(Looper.getMainLooper()).post {
                Toast.makeText(applicationContext, "SMS sent to $number", Toast.LENGTH_SHORT).show()
            }

        } catch (e: Exception) {
            Log.e("MissedCall", "❌ Failed to send SMS: ${e.message}")
        }
    }
}
