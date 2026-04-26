package com.example.plannerapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.plannerapp.data.Category
import com.example.plannerapp.data.DEFAULT_CATEGORY_ID
import com.example.plannerapp.data.Task

@Composable
internal fun AddTaskDialog(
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
internal fun TaskEditDialog(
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
internal fun CategoryEditDialog(
    category: Category?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    val colors = listOf(
        "#8A8F98", "#E5484D", "#F97316", "#F59F00", "#FACC15",
        "#84CC16", "#2F9E44", "#0CA678", "#14B8A6", "#06B6D4",
        "#0EA5E9", "#2563EB", "#4F46E5", "#7950F2", "#A855F7",
        "#D946EF", "#EC4899", "#F43F5E", "#78716C", "#111827"
    )
    var name by remember(category?.id) { mutableStateOf(category?.name.orEmpty()) }
    var selectedColor by remember(category?.id) { mutableStateOf(category?.color ?: colors.first()) }
    var customColor by remember(category?.id) { mutableStateOf(category?.color ?: colors.first()) }
    val isCustomColorValid = customColor.isValidHexColor()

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
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    colors.chunked(5).forEach { rowColors ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowColors.forEach { color ->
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
                                        .clickable {
                                            selectedColor = color
                                            customColor = color
                                        }
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = customColor,
                    onValueChange = { value ->
                        customColor = value
                        if (value.isValidHexColor()) {
                            selectedColor = value.normalizedHexColor()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("색상 직접 입력") },
                    supportingText = { Text("예: #3B82F6") },
                    isError = customColor.isNotBlank() && !isCustomColorValid
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isNotEmpty() && isCustomColorValid) {
                        onSave(trimmed, selectedColor.normalizedHexColor())
                    }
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

private fun String.isValidHexColor(): Boolean {
    return matches(Regex("^#[0-9A-Fa-f]{6}$"))
}

private fun String.normalizedHexColor(): String {
    return uppercase()
}
