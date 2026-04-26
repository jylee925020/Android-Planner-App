package com.example.plannerapp.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.plannerapp.data.PlannerRepository

class DateChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (
            action != ACTION_REFRESH_DATE &&
            action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_DATE_CHANGED &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) {
            return
        }

        val data = PlannerRepository(context).load()
        PlannerNotificationController(context).sync(data)
        PlannerWidgetProvider.updateAll(context)
        PlannerAlarmScheduler(context).scheduleNextDateRefresh()
    }

    companion object {
        const val ACTION_REFRESH_DATE = "com.example.plannerapp.action.REFRESH_DATE"
    }
}
