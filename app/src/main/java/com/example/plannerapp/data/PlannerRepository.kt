package com.example.plannerapp.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class PlannerRepository(context: Context) {
    private val dataFile = context.filesDir.resolve("planner_data.json")

    fun load(): PlannerData {
        if (!dataFile.exists()) return PlannerData()

        return runCatching {
            val root = JSONObject(dataFile.readText())
            PlannerData(
                plans = root.optJSONArray("plans").toDayPlans(),
                categories = root.optJSONArray("categories").toCategories().withRequiredDefaults(),
                settings = root.optJSONObject("settings").toSettings()
            ).withoutEmptyPlans()
        }.getOrElse {
            PlannerData()
        }
    }

    fun save(data: PlannerData) {
        val normalizedData = data.withoutEmptyPlans()
        val root = JSONObject()
            .put("plans", normalizedData.plans.toPlansJson())
            .put("categories", normalizedData.categories.toCategoriesJson())
            .put("settings", normalizedData.settings.toJson())

        dataFile.writeText(root.toString(2))
    }

    private fun PlannerData.withoutEmptyPlans(): PlannerData {
        return copy(plans = plans.filter { it.tasks.isNotEmpty() })
    }

    private fun List<Category>.withRequiredDefaults(): List<Category> {
        val existingIds = map { it.id }.toSet()
        val missingDefaults = defaultCategories().filter { it.id !in existingIds }
        return if (missingDefaults.isEmpty()) this else missingDefaults + this
    }

    private fun JSONArray?.toDayPlans(): List<DayPlan> {
        if (this == null) return emptyList()
        return List(length()) { index ->
            val item = optJSONObject(index) ?: JSONObject()
            DayPlan(
                date = item.optString("date"),
                tasks = item.optJSONArray("tasks").toTasks()
            )
        }.filter { it.date.isNotBlank() }
    }

    private fun JSONArray?.toTasks(): List<Task> {
        if (this == null) return emptyList()
        return List(length()) { index ->
            val item = optJSONObject(index) ?: JSONObject()
            Task(
                id = item.optString("id"),
                title = item.optString("title"),
                isDone = item.optBoolean("isDone", false),
                categoryId = item.optString("categoryId", DEFAULT_CATEGORY_ID).ifBlank { DEFAULT_CATEGORY_ID },
                createdAt = item.optLong("createdAt", 0L)
            )
        }.filter { it.id.isNotBlank() && it.title.isNotBlank() }
    }

    private fun JSONArray?.toCategories(): List<Category> {
        if (this == null) return defaultCategories()
        return List(length()) { index ->
            val item = optJSONObject(index) ?: JSONObject()
            Category(
                id = item.optString("id"),
                name = item.optString("name"),
                color = item.optString("color", "#8A8F98"),
                createdAt = item.optLong("createdAt", 0L),
                isDefault = item.optBoolean("isDefault", false)
            )
        }.filter { it.id.isNotBlank() && it.name.isNotBlank() }
    }

    private fun JSONObject?.toSettings(): PlannerSettings {
        if (this == null) return PlannerSettings()
        return PlannerSettings(
            statusBarNotification = optBoolean("statusBarNotification", false),
            lockScreenNotification = optBoolean("lockScreenNotification", false),
            persistentNotification = optBoolean("persistentNotification", true),
            appThemeId = optString("appThemeId", DEFAULT_THEME_ID),
            widgetThemeId = optString("widgetThemeId", DEFAULT_THEME_ID),
            notificationPromptShown = optBoolean("notificationPromptShown", false)
        )
    }

    private fun List<DayPlan>.toPlansJson(): JSONArray {
        return JSONArray().also { array ->
            forEach { plan ->
                array.put(
                    JSONObject()
                        .put("date", plan.date)
                        .put("tasks", plan.tasks.toTasksJson())
                )
            }
        }
    }

    private fun List<Task>.toTasksJson(): JSONArray {
        return JSONArray().also { array ->
            forEach { task ->
                array.put(
                    JSONObject()
                        .put("id", task.id)
                        .put("title", task.title)
                        .put("isDone", task.isDone)
                        .put("categoryId", task.categoryId)
                        .put("createdAt", task.createdAt)
                )
            }
        }
    }

    private fun List<Category>.toCategoriesJson(): JSONArray {
        return JSONArray().also { array ->
            forEach { category ->
                array.put(
                    JSONObject()
                        .put("id", category.id)
                        .put("name", category.name)
                        .put("color", category.color)
                        .put("createdAt", category.createdAt)
                        .put("isDefault", category.isDefault)
                )
            }
        }
    }

    private fun PlannerSettings.toJson(): JSONObject {
        return JSONObject()
            .put("statusBarNotification", statusBarNotification)
            .put("lockScreenNotification", lockScreenNotification)
            .put("persistentNotification", persistentNotification)
            .put("appThemeId", appThemeId)
            .put("widgetThemeId", widgetThemeId)
            .put("notificationPromptShown", notificationPromptShown)
    }
}
