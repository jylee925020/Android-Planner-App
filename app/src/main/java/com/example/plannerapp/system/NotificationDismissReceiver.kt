package com.example.plannerapp.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.plannerapp.data.PlannerRepository

class NotificationDismissReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != PlannerNotificationController.ACTION_TODAY_NOTIFICATION_DISMISSED) return

        val repository = PlannerRepository(context)
        val data = repository.load()
        if (data.settings.statusBarNotification && data.settings.persistentNotification) {
            PlannerNotificationController(context).sync(data)
        }
    }
}
