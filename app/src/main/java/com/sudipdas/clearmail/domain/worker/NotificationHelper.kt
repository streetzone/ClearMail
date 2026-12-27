package com.sudipdas.clearmail.domain.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.sudipdas.clearmail.MainActivity
import com.sudipdas.clearmail.R
import com.sudipdas.clearmail.sms.OtpCopyReceiver

object NotificationHelper {
    const val CHANNEL_URGENT = "clearmail_urgent_alerts"
    const val CHANNEL_UPDATES = "clearmail_app_updates"
    const val CHANNEL_CAMPAIGN = "clearmail_bulk_campaign"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_URGENT,
                    "Urgent Mail & SMS Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Priority notifications for VIP, Bank, OTP, and urgent messages."
                    enableVibration(true)
                }
            )
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_UPDATES,
                    "App Updates (GitHub)",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Notifies when a new ClearMail release is published on GitHub."
                }
            )
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_CAMPAIGN,
                    "Bulk Mail Queue",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Shows progress for personalized bulk email campaigns."
                }
            )
        }
    }

    fun showUrgentAlert(
        context: Context,
        id: Int,
        title: String,
        body: String,
        otpCode: String? = null
    ) {
        ensureChannels(context)
        val openIntent = Intent(context, MainActivity::class.java)
        val openPending = PendingIntent.getActivity(
            context, id, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_URGENT)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openPending)

        if (!otpCode.isNullOrBlank()) {
            val copyIntent = Intent(context, OtpCopyReceiver::class.java).apply {
                putExtra("otp_code", otpCode)
            }
            val copyPending = PendingIntent.getBroadcast(
                context, id + 1000, copyIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "Copy OTP: $otpCode", copyPending)
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(id, builder.build())
    }

    fun showUpdateAlert(context: Context, version: String) {
        ensureChannels(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            putExtra("open_tab", "settings")
        }
        val pending = PendingIntent.getActivity(
            context, 9001, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_UPDATES)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("ClearMail v$version available")
            .setContentText("A new release was published on GitHub. Tap to update in-app.")
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(9001, notification)
    }
}
