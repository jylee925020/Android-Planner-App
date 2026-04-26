package com.example.plannerapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.example.plannerapp.data.Category
import com.example.plannerapp.data.PlannerData
import com.example.plannerapp.data.PlannerThemeOption
import com.example.plannerapp.data.plannerThemeOptions

@Composable
internal fun SettingsScreen(
    data: PlannerData,
    onStatusBarNotificationChange: (Boolean) -> Unit,
    onDataChange: (PlannerData) -> Unit
) {
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var creatingCategory by remember { mutableStateOf(false) }
    val contentColor = LocalContentColor.current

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
                onCheckedChange = onStatusBarNotificationChange
            )
            SettingSwitchRow(
                title = "잠금화면 표시",
                checked = data.settings.lockScreenNotification,
                onCheckedChange = {
                    onDataChange(data.copy(settings = data.settings.copy(lockScreenNotification = it)))
                }
            )
            SettingSwitchRow(
                title = "항상 표시",
                checked = data.settings.persistentNotification,
                enabled = data.settings.statusBarNotification,
                description = "알림을 지우더라도 남아있게 합니다.",
                onCheckedChange = {
                    onDataChange(data.copy(settings = data.settings.copy(persistentNotification = it)))
                }
            )
        }
        item {
            HorizontalDivider(color = contentColor.copy(alpha = 0.35f))
            Text("테마", style = MaterialTheme.typography.titleMedium)
            ThemeSelector(
                title = "앱 바탕색",
                selectedThemeId = data.settings.appThemeId,
                onThemeSelected = {
                    onDataChange(data.copy(settings = data.settings.copy(appThemeId = it)))
                }
            )
            ThemeSelector(
                title = "위젯 바탕색",
                selectedThemeId = data.settings.widgetThemeId,
                onThemeSelected = {
                    onDataChange(data.copy(settings = data.settings.copy(widgetThemeId = it)))
                }
            )
        }
        item {
            HorizontalDivider(color = contentColor.copy(alpha = 0.35f))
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
private fun ThemeSelector(
    title: String,
    selectedThemeId: String,
    onThemeSelected: (String) -> Unit
) {
    val themes = plannerThemeOptions()
    val contentColor = LocalContentColor.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = contentColor.copy(alpha = 0.7f)
        )
        themes.chunked(4).forEach { rowThemes ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowThemes.forEach { theme ->
                    ThemeChip(
                        theme = theme,
                        selected = theme.id == selectedThemeId,
                        onClick = { onThemeSelected(theme.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeChip(
    theme: PlannerThemeOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    val contentColor = LocalContentColor.current
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(theme.name) },
        leadingIcon = { ThemePreviewDot(theme.backgroundColor) },
        colors = FilterChipDefaults.filterChipColors(
            labelColor = contentColor,
            iconColor = contentColor,
            selectedLabelColor = contentColor,
            selectedLeadingIconColor = contentColor
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = contentColor.copy(alpha = 0.65f),
            selectedBorderColor = contentColor.copy(alpha = 0.9f)
        )
    )
}

@Composable
private fun ThemePreviewDot(color: String) {
    val contentColor = LocalContentColor.current
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color.toColor())
            .border(1.dp, contentColor.copy(alpha = 0.65f), CircleShape)
    )
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    enabled: Boolean = true,
    description: String? = null,
    onCheckedChange: (Boolean) -> Unit
) {
    val contentColor = LocalContentColor.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (enabled) contentColor else contentColor.copy(alpha = 0.45f)
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.65f)
                )
            }
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange
        )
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
