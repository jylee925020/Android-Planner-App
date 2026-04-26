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
    val lockScreenNotification: Boolean = false,
    val persistentNotification: Boolean = true,
    val appThemeId: String = DEFAULT_THEME_ID,
    val widgetThemeId: String = DEFAULT_THEME_ID,
    val notificationPromptShown: Boolean = false
)

data class PlannerThemeOption(
    val id: String,
    val name: String,
    val backgroundColor: String,
    val contentColor: String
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

const val DEFAULT_THEME_ID = "mist"

fun plannerThemeOptions(): List<PlannerThemeOption> {
    return listOf(
        PlannerThemeOption("mist", "미스트", "#F8F7FB", "#1F2328"),
        PlannerThemeOption("paper", "페이퍼", "#FFFFFF", "#1F2328"),
        PlannerThemeOption("mint", "민트", "#F1FBF6", "#163B2A"),
        PlannerThemeOption("sky", "스카이", "#F2F7FF", "#17335C"),
        PlannerThemeOption("lavender", "라벤더", "#F7F3FF", "#35235E"),
        PlannerThemeOption("warm", "웜", "#FFF8ED", "#46321A"),
        PlannerThemeOption("rose", "로즈", "#FFF4F6", "#562536"),
        PlannerThemeOption("charcoal", "차콜", "#202124", "#F3F4F6")
    )
}

fun plannerThemeOptionFor(id: String): PlannerThemeOption {
    return plannerThemeOptions().firstOrNull { it.id == id }
        ?: plannerThemeOptions().first()
}
