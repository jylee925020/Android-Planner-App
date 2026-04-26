package com.example.plannerapp.ui

import com.example.plannerapp.data.Category
import com.example.plannerapp.data.DEFAULT_CATEGORY_ID
import com.example.plannerapp.data.DayPlan
import com.example.plannerapp.data.PlannerData
import com.example.plannerapp.data.Task
import java.util.UUID

internal fun PlannerData.tasksFor(dateKey: String): List<Task> {
    return plans.firstOrNull { it.date == dateKey }?.tasks.orEmpty()
}

internal fun PlannerData.categoryFor(categoryId: String): Category? {
    return categories.firstOrNull { it.id == categoryId }
        ?: categories.firstOrNull { it.id == DEFAULT_CATEGORY_ID }
}

internal fun PlannerData.upsertTask(dateKey: String, title: String, categoryId: String): PlannerData {
    val task = Task(
        id = UUID.randomUUID().toString(),
        title = title,
        categoryId = categoryId,
        createdAt = System.currentTimeMillis()
    )
    val existingPlan = plans.firstOrNull { it.date == dateKey }
    val nextPlans = if (existingPlan == null) {
        plans + DayPlan(dateKey, listOf(task))
    } else {
        plans.map { plan ->
            if (plan.date == dateKey) plan.copy(tasks = plan.tasks + task) else plan
        }
    }
    return copy(plans = nextPlans)
}

internal fun PlannerData.toggleTask(dateKey: String, taskId: String): PlannerData {
    return copy(plans = plans.map { plan ->
        if (plan.date != dateKey) {
            plan
        } else {
            plan.copy(tasks = plan.tasks.map { task ->
                if (task.id == taskId) task.copy(isDone = !task.isDone) else task
            })
        }
    })
}

internal fun PlannerData.updateTask(dateKey: String, taskId: String, title: String, categoryId: String): PlannerData {
    return copy(plans = plans.map { plan ->
        if (plan.date != dateKey) {
            plan
        } else {
            plan.copy(tasks = plan.tasks.map { task ->
                if (task.id == taskId) task.copy(title = title, categoryId = categoryId) else task
            })
        }
    })
}

internal fun PlannerData.deleteTask(dateKey: String, taskId: String): PlannerData {
    return copy(plans = plans.mapNotNull { plan ->
        if (plan.date != dateKey) {
            plan
        } else {
            val nextTasks = plan.tasks.filterNot { it.id == taskId }
            if (nextTasks.isEmpty()) null else plan.copy(tasks = nextTasks)
        }
    })
}

internal fun PlannerData.addCategory(name: String, color: String): PlannerData {
    return copy(categories = categories + Category(UUID.randomUUID().toString(), name, color, System.currentTimeMillis()))
}

internal fun PlannerData.updateCategory(categoryId: String, name: String, color: String): PlannerData {
    return copy(categories = categories.map { category ->
        if (category.id == categoryId) {
            category.copy(
                name = if (category.isDefault) category.name else name,
                color = color
            )
        } else {
            category
        }
    })
}

internal fun PlannerData.deleteCategory(categoryId: String): PlannerData {
    val nextCategories = categories.filterNot { it.id == categoryId && !it.isDefault }
    val nextPlans = plans.map { plan ->
        plan.copy(tasks = plan.tasks.map { task ->
            if (task.categoryId == categoryId) task.copy(categoryId = DEFAULT_CATEGORY_ID) else task
        })
    }
    return copy(categories = nextCategories, plans = nextPlans)
}
