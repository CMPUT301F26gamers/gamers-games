package com.example.campsiteapp

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

//This notification implementation was provided by Copilot (2026-11-27)
// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/**
 * Creates the Android notification channel and displays notifications in the system notification area.
 */
object NotificationHelper {

    const val CHANNEL_ID = "campsite_notifications"

    /**
     * Creates the app's notification channel on Android 8.0 and later.
     *
     * @param context Context used to access the notification manager
     */
    fun createNotificationChannel(context: Context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "CampSite Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            )

            val notificationManager =
                context.getSystemService(NotificationManager::class.java)

            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Displays a system notification on the app's channel.
     * The caller must have notification permission and create the channel first where required.
     *
     * @param context Context used to build and post the notification
     * @param title The notification title
     * @param message The notification body
     * @param notificationId ID used to post or replace the notification
     */
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun showNotification(
        context: Context,
        title: String,
        message: String,
        notificationId: Int
    ) {

        val notification = NotificationCompat.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat
            .from(context)
            .notify(notificationId, notification)
    }
}