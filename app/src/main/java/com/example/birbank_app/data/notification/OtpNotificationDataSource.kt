package com.example.birbank_app.data.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.birbank_app.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class OtpNotificationDataSource @Inject constructor(@ApplicationContext private val context: Context) {
    fun show(otpCode: String) {
        createChannel()
        val messageText = "Diqqət! Bu kodu heç kimlə paylaşmayın.\nCode: $otpCode"
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.message)
            .setContentTitle("Birbank")
            .setStyle(NotificationCompat.BigTextStyle().bigText(messageText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "OTP Təsdiq Kodu", NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Birbank SMS bildirişləri" }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private companion object {
        const val CHANNEL_ID = "otp_channel"
        const val NOTIFICATION_ID = 1001
    }
}