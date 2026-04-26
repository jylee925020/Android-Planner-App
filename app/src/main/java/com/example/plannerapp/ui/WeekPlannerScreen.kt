package com.example.plannerapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.plannerapp.data.Category
import com.example.plannerapp.data.PlannerData
import com.example.plannerapp.data.Task
import java.time.LocalDate

@Composable
internal fun WeekPlannerScreen(
    data: PlannerData,
    selectedDate: LocalDate,
    onSelectedDateChange: (LocalDate) -> Unit,
    onDataChange: (PlannerData) -> Unit
) {
    val today = LocalDate.now()
    val dates = remember(today) { List(7) { today.plusDays(it.toLong()) } }
    val selectedDateKey = selectedDate.format(dateKeyFormatter)
    val tasks = data.tasksFor(selectedDateKey)
    var editingTask by remember { mutableStateOf<Task?>(null) }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            WeekStrip(
                dates = dates,
                selectedDate = selectedDate,
                data = data,
                onSelectedDateChange = onSelectedDateChange
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = selectedDate.format(displayFormatter),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(12.dp))
            if (tasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = 88.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("이 날짜의 할 일이 없습니다.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(tasks, key = { it.id }) { task ->
                        TaskRow(
                            task = task,
                            category = data.categoryFor(task.categoryId),
                            onToggle = { onDataChange(data.toggleTask(selectedDateKey, task.id)) },
                            onEdit = { editingTask = task },
                            onDelete = { onDataChange(data.deleteTask(selectedDateKey, task.id)) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 24.dp),
            onClick = { showAddTaskDialog = true }
        ) {
            Text("+", style = MaterialTheme.typography.headlineMedium)
        }
    }

    if (showAddTaskDialog) {
        AddTaskDialog(
            categories = data.categories,
            onDismiss = { showAddTaskDialog = false },
            onAdd = { title, categoryId ->
                onDataChange(data.upsertTask(selectedDateKey, title, categoryId))
                showAddTaskDialog = false
            }
        )
    }

    editingTask?.let { task ->
        TaskEditDialog(
            task = task,
            categories = data.categories,
            onDismiss = { editingTask = null },
            onSave = { title, categoryId ->
                onDataChange(data.updateTask(selectedDateKey, task.id, title, categoryId))
                editingTask = null
            }
        )
    }
}

@Composable
private fun WeekStrip(
    dates: List<LocalDate>,
    selectedDate: LocalDate,
    data: PlannerData,
    onSelectedDateChange: (LocalDate) -> Unit
) {
    Column {
        Text("오늘부터 7일", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            dates.forEach { date ->
                val isSelected = date == selectedDate
                val dateKey = date.format(dateKeyFormatter)
                val categoryDots = data.tasksFor(dateKey)
                    .groupBy { it.categoryId }
                    .mapNotNull { (categoryId, categoryTasks) ->
                        data.categoryFor(categoryId)?.let { it to categoryTasks.all { task -> task.isDone } }
                    }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelectedDateChange(date) }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(date.format(dayFormatter), style = MaterialTheme.typography.labelMedium)
                    Text(date.format(monthDayFormatter), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    WeekCategoryDots(categoryDots)
                }
            }
        }
    }
}

@Composable
private fun WeekCategoryDots(
    categoryDots: List<Pair<Category, Boolean>>
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        categoryDots.take(6).chunked(3).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                rowItems.forEach { (category, allDone) ->
                    CategoryDot(category.color, alpha = if (allDone) 0.35f else 1f)
                }
            }
        }
        if (categoryDots.size > 6) {
            Text(
                text = "+${categoryDots.size - 6}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TaskRow(
    task: Task,
    category: Category?,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = task.isDone, onCheckedChange = { onToggle() })
            category?.let {
                CategoryDot(it.color, alpha = if (task.isDone) 0.35f else 1f)
                Spacer(Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else null,
                    color = if (task.isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
                if (category != null) {
                    Text(category.name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            TextButton(onClick = onEdit) { Text("수정") }
            TextButton(onClick = onDelete) { Text("삭제") }
        }
    }
}
