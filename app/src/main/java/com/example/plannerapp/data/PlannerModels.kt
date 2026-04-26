package com.example.plannerapp.data

const val DEFAULT_CATEGORY_ID = "default"

data class PlannerData(
    val plans: List<DayPlan> = emptyList(),
    val categories: List<Category> = defaultCategories(),
    val settings: PlannerSettings = PlannerSettings()
)

data class DayPlan(
    val date: String,
    val tasks: List<Task> = emptyList()
)

data class Task(
    val id: String,
    val title: String,
    val isDone: Boolean = false,
    val categoryId: String = DEFAULT_CATEGORY_ID,
    val createdAt: Long
)

data class Category(
    val id: String,
    val name: String,
    val color: String,
    val createdAt: Long,
    val isDefault: Boolean = false
)

data class PlannerSettings(
    val statusBarNotification: Boolean = false,
    val lockScreenNotification: Boolean = false
)

fun defaultCategories(): List<Category> {
    val createdAt = 0L
    return listOf(
        Category(DEFAULT_CATEGORY_ID, "기본", "#8A8F98", createdAt, isDefault = true),
        Category("exercise", "운동", "#E5484D", createdAt),
        Category("study", "공부", "#2563EB", createdAt),
        Category("life", "생활", "#2F9E44", createdAt)
    )
}
