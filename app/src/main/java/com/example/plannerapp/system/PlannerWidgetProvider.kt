package com.example.plannerapp.system

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.RemoteViews
import com.example.plannerapp.MainActivity
import com.example.plannerapp.R
import com.example.plannerapp.data.Category
import com.example.plannerapp.data.DEFAULT_CATEGORY_ID
import com.example.plannerapp.data.PlannerData
import com.example.plannerapp.data.PlannerRepository
import com.example.plannerapp.data.Task
import com.example.plannerapp.data.plannerThemeOptionFor
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class PlannerWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val data = PlannerRepository(context).load()
        appWidgetIds.forEach { appWidgetId ->
            appWidgetManager.updateAppWidget(appWidgetId, buildRemoteViews(context, data))
        }
    }

    companion object {
        fun updateAll(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val widgetIds = appWidgetManager.getAppWidgetIds(ComponentName(context, PlannerWidgetProvider::class.java))
            if (widgetIds.isEmpty()) return

            val data = PlannerRepository(context).load()
            widgetIds.forEach { widgetId ->
                appWidgetManager.updateAppWidget(widgetId, buildRemoteViews(context, data))
            }
        }

        private fun buildRemoteViews(context: Context, data: PlannerData): RemoteViews {
            val today = LocalDate.now()
            val todayKey = today.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val tasks = data.plans.firstOrNull { it.date == todayKey }?.tasks.orEmpty()
            val views = RemoteViews(context.packageName, R.layout.planner_widget)
            val widgetTheme = plannerThemeOptionFor(data.settings.widgetThemeId)
            val taskViewIds = listOf(
                R.id.widget_task_1,
                R.id.widget_task_2,
                R.id.widget_task_3,
                R.id.widget_task_4,
                R.id.widget_task_5,
                R.id.widget_task_6,
                R.id.widget_task_7,
                R.id.widget_task_8,
                R.id.widget_task_9,
                R.id.widget_task_10,
                R.id.widget_task_11
            )

            views.setInt(R.id.widget_root, "setBackgroundColor", widgetTheme.backgroundColor.toAndroidColor())
            views.setTextColor(R.id.widget_title, widgetTheme.contentColor.toAndroidColor())
            views.setTextColor(R.id.widget_date, widgetTheme.contentColor.toAndroidColor())
            views.setTextColor(R.id.widget_more, widgetTheme.contentColor.toAndroidColor())
            taskViewIds.forEach { viewId ->
                views.setTextColor(viewId, widgetTheme.contentColor.toAndroidColor())
            }

            views.setTextViewText(R.id.widget_date, today.format(DateTimeFormatter.ofPattern("yyyy년 M월 d일")))
            taskViewIds.forEach { viewId ->
                views.setViewVisibility(viewId, View.GONE)
            }
            views.setViewVisibility(R.id.widget_more, View.GONE)

            if (tasks.isEmpty()) {
                views.setViewVisibility(R.id.widget_task_1, View.VISIBLE)
                views.setTextViewText(R.id.widget_task_1, "오늘의 할 일: 없음")
            } else {
                tasks.take(MAX_WIDGET_TASKS).forEachIndexed { index, task ->
                    val viewId = taskViewIds[index]
                    views.setViewVisibility(viewId, View.VISIBLE)
                    views.setTextViewText(viewId, task.toWidgetLine(data.categories))
                }
                if (tasks.size > MAX_WIDGET_TASKS) {
                    views.setViewVisibility(R.id.widget_more, View.VISIBLE)
                    views.setTextViewText(R.id.widget_more, "+${tasks.size - MAX_WIDGET_TASKS}개 더 있음")
                }
            }

            views.setOnClickPendingIntent(R.id.widget_root, context.openAppPendingIntent())
            return views
        }

        private fun Context.openAppPendingIntent(): PendingIntent {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            return PendingIntent.getActivity(
                this,
                2,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun Task.toWidgetLine(categories: List<Category>): CharSequence {
            val category = categories.firstOrNull { it.id == categoryId }
                ?: categories.firstOrNull { it.id == DEFAULT_CATEGORY_ID }
            val check = if (isDone) "☑" else "☐"
            val categoryName = category?.name ?: "기본"
            val line = "$check ● $categoryName  $title"
            val dotIndex = line.indexOf("●")
            return SpannableString(line).apply {
                if (dotIndex >= 0 && category != null) {
                    setSpan(
                        ForegroundColorSpan(category.color.toAndroidColor()),
                        dotIndex,
                        dotIndex + 1,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                }
            }
        }

        private fun String.toAndroidColor(): Int {
            return runCatching { android.graphics.Color.parseColor(this) }
                .getOrDefault(android.graphics.Color.GRAY)
        }

        private const val MAX_WIDGET_TASKS = 11
    }
}
