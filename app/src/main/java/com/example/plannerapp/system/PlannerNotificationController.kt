package com.example.plannerapp.system

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.plannerapp.MainActivity
import com.example.plannerapp.R
import com.example.plannerapp.data.PlannerData
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class PlannerNotificationController(
    private val context: Context
) {
    private val notificationManager = NotificationManagerCompat.from(context)

    fun sync(data: PlannerData) {
        if (!data.settings.statusBarNotification || !hasNotificationPermission()) {
            cancelTodayNotification()
            return
        }

        ensureChannel()
        runCatching {
            notificationManager.notify(TODAY_NOTIFICATION_ID, buildTodayNotification(data))
        }
    }

    fun cancelTodayNotification() {
        notificationManager.cancel(TODAY_NOTIFICATION_ID)
    }

    fun hasNotificationPermission(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }

    private fun buildTodayNotification(data: PlannerData): android.app.Notification {
        val todayKey = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val todayTasks = data.plans.firstOrNull { it.date == todayKey }?.tasks.orEmpty()
        val openTasks = todayTasks.filterNot { it.isDone }
        val contentText = if (openTasks.isEmpty()) {
            "없음"
        } else {
            openTasks.joinToString(", ") { it.title }
        }

        val launchIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val deleteIntent = Intent(context, NotificationDismissReceiver::class.java).apply {
            action = ACTION_TODAY_NOTIFICATION_DISMISSED
        }
        val deletePendingIntent = PendingIntent.getBroadcast(
            context,
            1,
            deleteIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val bigTextStyle = NotificationCompat.BigTextStyle()
            .setBigContentTitle("오늘의 할 일")
            .bigText(contentText)

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("오늘의 할 일")
            .setContentText(contentText)
            .setStyle(bigTextStyle)
            .setContentIntent(pendingIntent)
            .setDeleteIntent(deletePendingIntent)
            .setOngoing(data.settings.persistentNotification)
            .setAutoCancel(!data.settings.persistentNotification)
            .setShowWhen(false)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(
                if (data.settings.lockScreenNotification) {
                    NotificationCompat.VISIBILITY_PUBLIC
                } else {
                    NotificationCompat.VISIBILITY_SECRET
                }
            )
            .build()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(NotificationManager::class.java)
        val existingChannel = manager.getNotificationChannel(CHANNEL_ID)
        if (existingChannel != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "오늘의 할 일을 상단바와 잠금화면에 표시합니다."
            setShowBadge(false)
            setSound(null, AudioAttributes.Builder().build())
            enableVibration(false)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val ACTION_TODAY_NOTIFICATION_DISMISSED = "com.example.plannerapp.action.TODAY_NOTIFICATION_DISMISSED"

        const val CHANNEL_ID = "today_tasks_silent"
        const val CHANNEL_NAME = "오늘의 할 일"
        const val TODAY_NOTIFICATION_ID = 1001
    }
}
