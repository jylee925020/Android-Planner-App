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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.plannerapp.data.Category
import com.example.plannerapp.data.DEFAULT_CATEGORY_ID
import com.example.plannerapp.data.DayPlan
import com.example.plannerapp.data.PlannerData
import com.example.plannerapp.data.PlannerRepository
import com.example.plannerapp.data.PlannerSettings
import com.example.plannerapp.data.Task
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

private val dateKeyFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
private val displayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy년 M월 d일")
private val dayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("E")
private val monthDayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("M/d")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerApp() {
    val context = LocalContext.current
    val repository = remember(context) { PlannerRepository(context) }
    var data by remember { mutableStateOf(repository.load()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showSettings by remember { mutableStateOf(false) }

    fun updateData(nextData: PlannerData) {
        data = nextData
        repository.save(nextData)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (showSettings) "설정" else "Planner") },
                actions = {
                    TextButton(onClick = { showSettings = !showSettings }) {
                        Text(if (showSettings) "완료" else "설정")
                    }
                }
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (showSettings) {
                SettingsScreen(
                    data = data,
                    onDataChange = ::updateData
                )
            } else {
                WeekPlannerScreen(
                    data = data,
                    selectedDate = selectedDate,
                    onSelectedDateChange = { selectedDate = it },
                    onDataChange = ::updateData
                )
            }
        }
    }
}

@Composable
private fun WeekPlannerScreen(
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
                val tasks = data.tasksFor(dateKey)
                val categoryDots = tasks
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
                text = "+",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AddTaskDialog(
    categories: List<Category>,
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedCategoryId by remember(categories) { mutableStateOf(categories.firstOrNull()?.id ?: DEFAULT_CATEGORY_ID) }
    var showCategoryPicker by remember { mutableStateOf(false) }
    val selectedCategory = categories.firstOrNull { it.id == selectedCategoryId } ?: categories.first()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("할 일 추가") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    singleLine = true,
                    label = { Text("할 일") }
                )
                OutlinedButton(onClick = { showCategoryPicker = true }) {
                    CategoryDot(selectedCategory.color)
                    Spacer(Modifier.width(8.dp))
                    Text(selectedCategory.name)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = title.trim()
                    if (trimmed.isNotEmpty()) onAdd(trimmed, selectedCategoryId)
                }
            ) {
                Text("추가")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("취소") }
        }
    )

    if (showCategoryPicker) {
        CategoryPickerDialog(
            title = "카테고리 선택",
            categories = categories,
            selectedCategoryId = selectedCategoryId,
            onSelect = {
                selectedCategoryId = it
                showCategoryPicker = false
            },
            onDismiss = { showCategoryPicker = false }
        )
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

@Composable
private fun SettingsScreen(
    data: PlannerData,
    onDataChange: (PlannerData) -> Unit
) {
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var creatingCategory by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("알림", style = MaterialTheme.typography.titleMedium)
            SettingSwitchRow(
                title = "상단바 알림",
                checked = data.settings.statusBarNotification,
                onCheckedChange = {
                    onDataChange(data.copy(settings = data.settings.copy(statusBarNotification = it)))
                }
            )
            SettingSwitchRow(
                title = "잠금화면 표시",
                checked = data.settings.lockScreenNotification,
                onCheckedChange = {
                    onDataChange(data.copy(settings = data.settings.copy(lockScreenNotification = it)))
                }
            )
            Text(
                "알림 표시 기능은 다음 단계에서 Android 알림 권한과 함께 연결됩니다.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("카테고리", style = MaterialTheme.typography.titleMedium)
                Button(onClick = { creatingCategory = true }) {
                    Text("추가")
                }
            }
        }
        items(data.categories, key = { it.id }) { category ->
            CategoryRow(
                category = category,
                onEdit = { editingCategory = category },
                onDelete = {
                    if (!category.isDefault) {
                        onDataChange(data.deleteCategory(category.id))
                    }
                }
            )
        }
    }

    if (creatingCategory) {
        CategoryEditDialog(
            category = null,
            onDismiss = { creatingCategory = false },
            onSave = { name, color ->
                onDataChange(data.addCategory(name, color))
                creatingCategory = false
            }
        )
    }

    editingCategory?.let { category ->
        CategoryEditDialog(
            category = category,
            onDismiss = { editingCategory = null },
            onSave = { name, color ->
                onDataChange(data.updateCategory(category.id, name, color))
                editingCategory = null
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun CategoryRow(
    category: Category,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryDot(category.color)
            Spacer(Modifier.width(12.dp))
            Text(category.name, modifier = Modifier.weight(1f))
            TextButton(onClick = onEdit) { Text("수정") }
            TextButton(enabled = !category.isDefault, onClick = onDelete) { Text("삭제") }
        }
    }
}

@Composable
private fun TaskEditDialog(
    task: Task,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember(task.id) { mutableStateOf(task.title) }
    var selectedCategoryId by remember(task.id) { mutableStateOf(task.categoryId) }
    var showCategoryPicker by remember { mutableStateOf(false) }
    val selectedCategory = categories.firstOrNull { it.id == selectedCategoryId } ?: categories.first()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("할 일 수정") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    singleLine = true,
                    label = { Text("할 일") }
                )
                OutlinedButton(onClick = { showCategoryPicker = true }) {
                    CategoryDot(selectedCategory.color)
                    Spacer(Modifier.width(8.dp))
                    Text(selectedCategory.name)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = title.trim()
                    if (trimmed.isNotEmpty()) onSave(trimmed, selectedCategoryId)
                }
            ) {
                Text("저장")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("취소") }
        }
    )

    if (showCategoryPicker) {
        CategoryPickerDialog(
            title = "카테고리 선택",
            categories = categories,
            selectedCategoryId = selectedCategoryId,
            onSelect = {
                selectedCategoryId = it
                showCategoryPicker = false
            },
            onDismiss = { showCategoryPicker = false }
        )
    }
}

@Composable
private fun CategoryPickerDialog(
    title: String,
    categories: List<Category>,
    selectedCategoryId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { category ->
                    FilterChip(
                        selected = category.id == selectedCategoryId,
                        onClick = { onSelect(category.id) },
                        label = { Text(category.name) },
                        leadingIcon = { CategoryDot(category.color) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("닫기") }
        }
    )
}

@Composable
private fun CategoryEditDialog(
    category: Category?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    val colors = listOf("#8A8F98", "#E5484D", "#2563EB", "#2F9E44", "#F59F00", "#7950F2", "#0CA678")
    var name by remember(category?.id) { mutableStateOf(category?.name.orEmpty()) }
    var selectedColor by remember(category?.id) { mutableStateOf(category?.color ?: colors.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (category == null) "카테고리 추가" else "카테고리 수정") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text("이름") },
                    enabled = category?.isDefault != true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    colors.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color.toColor())
                                .border(
                                    width = if (color == selectedColor) 3.dp else 1.dp,
                                    color = if (color == selectedColor) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = color }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isNotEmpty()) onSave(trimmed, selectedColor)
                }
            ) {
                Text("저장")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("취소") }
        }
    )
}

@Composable
private fun CategoryDot(
    color: String,
    alpha: Float = 1f
) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .alpha(alpha)
            .clip(CircleShape)
            .background(color.toColor())
    )
}

private fun String.toColor(): Color {
    return runCatching { Color(android.graphics.Color.parseColor(this)) }
        .getOrDefault(Color.Gray)
}

private fun PlannerData.tasksFor(dateKey: String): List<Task> {
    return plans.firstOrNull { it.date == dateKey }?.tasks.orEmpty()
}

private fun PlannerData.categoryFor(categoryId: String): Category? {
    return categories.firstOrNull { it.id == categoryId }
        ?: categories.firstOrNull { it.id == DEFAULT_CATEGORY_ID }
}

private fun PlannerData.upsertTask(dateKey: String, title: String, categoryId: String): PlannerData {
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

private fun PlannerData.toggleTask(dateKey: String, taskId: String): PlannerData {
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

private fun PlannerData.updateTask(dateKey: String, taskId: String, title: String, categoryId: String): PlannerData {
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

private fun PlannerData.deleteTask(dateKey: String, taskId: String): PlannerData {
    return copy(plans = plans.mapNotNull { plan ->
        if (plan.date != dateKey) {
            plan
        } else {
            val nextTasks = plan.tasks.filterNot { it.id == taskId }
            if (nextTasks.isEmpty()) null else plan.copy(tasks = nextTasks)
        }
    })
}

private fun PlannerData.addCategory(name: String, color: String): PlannerData {
    return copy(categories = categories + Category(UUID.randomUUID().toString(), name, color, System.currentTimeMillis()))
}

private fun PlannerData.updateCategory(categoryId: String, name: String, color: String): PlannerData {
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

private fun PlannerData.deleteCategory(categoryId: String): PlannerData {
    val nextCategories = categories.filterNot { it.id == categoryId && !it.isDefault }
    val nextPlans = plans.map { plan ->
        plan.copy(tasks = plan.tasks.map { task ->
            if (task.categoryId == categoryId) task.copy(categoryId = DEFAULT_CATEGORY_ID) else task
        })
    }
    return copy(categories = nextCategories, plans = nextPlans)
}
