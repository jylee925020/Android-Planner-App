package com.example.plannerapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.plannerapp.data.Category
import com.example.plannerapp.data.PlannerData
import java.time.LocalDate
import java.time.YearMonth

@Composable
internal fun MonthCalendarDialog(
    data: PlannerData,
    selectedDate: LocalDate,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    var visibleMonth by remember(selectedDate) { mutableStateOf(YearMonth.from(selectedDate)) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                MonthHeader(
                    visibleMonth = visibleMonth,
                    onPreviousMonth = { visibleMonth = visibleMonth.minusMonths(1) },
                    onNextMonth = { visibleMonth = visibleMonth.plusMonths(1) }
                )
                Spacer(Modifier.height(12.dp))
                WeekdayHeader()
                Spacer(Modifier.height(6.dp))
                MonthGrid(
                    data = data,
                    visibleMonth = visibleMonth,
                    selectedDate = selectedDate,
                    onDateSelected = onDateSelected
                )
            }
        }
    }
}

@Composable
private fun MonthHeader(
    visibleMonth: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onPreviousMonth) {
            Text("<")
        }
        Text(
            text = "${visibleMonth.year}년 ${visibleMonth.monthValue}월",
            style = MaterialTheme.typography.titleLarge
        )
        TextButton(onClick = onNextMonth) {
            Text(">")
        }
    }
}

@Composable
private fun WeekdayHeader() {
    val labels = listOf("일", "월", "화", "수", "목", "금", "토")
    Row(modifier = Modifier.fillMaxWidth()) {
        labels.forEach { label ->
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MonthGrid(
    data: PlannerData,
    visibleMonth: YearMonth,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {
    val firstDay = visibleMonth.atDay(1)
    val startOffset = firstDay.dayOfWeek.value % 7
    val startDate = firstDay.minusDays(startOffset.toLong())
    val dates = List(42) { startDate.plusDays(it.toLong()) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        dates.chunked(7).forEach { weekDates ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                weekDates.forEach { date ->
                    MonthDateCell(
                        data = data,
                        date = date,
                        isCurrentMonth = YearMonth.from(date) == visibleMonth,
                        isSelected = date == selectedDate,
                        onDateSelected = onDateSelected
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.MonthDateCell(
    data: PlannerData,
    date: LocalDate,
    isCurrentMonth: Boolean,
    isSelected: Boolean,
    onDateSelected: (LocalDate) -> Unit
) {
    val dateKey = date.format(dateKeyFormatter)
    val categoryDots = data.tasksFor(dateKey)
        .groupBy { it.categoryId }
        .mapNotNull { (categoryId, categoryTasks) ->
            data.categoryFor(categoryId)?.let { it to categoryTasks.all { task -> task.isDone } }
        }

    Column(
        modifier = Modifier
            .weight(1f)
            .height(72.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onDateSelected(date) }
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = if (isCurrentMonth) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
            }
        )
        Spacer(Modifier.height(4.dp))
        CalendarCategoryDots(categoryDots)
    }
}

@Composable
private fun CalendarCategoryDots(
    categoryDots: List<Pair<Category, Boolean>>
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        categoryDots.take(4).chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                rowItems.forEach { (category, allDone) ->
                    CategoryDot(category.color, alpha = if (allDone) 0.35f else 1f)
                }
            }
        }
        if (categoryDots.size > 4) {
            Text(
                text = "+${categoryDots.size - 4}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
