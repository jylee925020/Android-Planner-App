package com.example.plannerapp.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.example.plannerapp.R
import com.example.plannerapp.data.PlannerData
import com.example.plannerapp.data.PlannerRepository
import com.example.plannerapp.data.plannerThemeOptionFor
import com.example.plannerapp.system.PlannerAlarmScheduler
import com.example.plannerapp.system.PlannerNotificationController
import com.example.plannerapp.system.PlannerWidgetProvider
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerApp() {
    val context = LocalContext.current
    val repository = remember(context) { PlannerRepository(context) }
    val notificationController = remember(context) { PlannerNotificationController(context) }
    val alarmScheduler = remember(context) { PlannerAlarmScheduler(context) }
    var data by remember { mutableStateOf(repository.load()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showSettings by remember { mutableStateOf(false) }
    var showCalendar by remember { mutableStateOf(false) }
    var showNotificationPrompt by remember { mutableStateOf(!data.settings.notificationPromptShown) }
    val appTheme = plannerThemeOptionFor(data.settings.appThemeId)

    fun updateData(nextData: PlannerData) {
        data = nextData
        repository.save(nextData)
        notificationController.sync(nextData)
        PlannerWidgetProvider.updateAll(context)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            notificationController.sync(data)
        } else {
            updateData(data.copy(settings = data.settings.copy(statusBarNotification = false)))
        }
    }

    fun updateStatusBarNotification(enabled: Boolean) {
        val nextData = data.copy(
            settings = data.settings.copy(
                statusBarNotification = enabled,
                notificationPromptShown = true
            )
        )
        updateData(nextData)

        if (
            enabled &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !notificationController.hasNotificationPermission()
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun dismissNotificationPrompt() {
        showNotificationPrompt = false
        updateData(data.copy(settings = data.settings.copy(notificationPromptShown = true)))
    }

    LaunchedEffect(Unit) {
        notificationController.sync(data)
        PlannerWidgetProvider.updateAll(context)
        alarmScheduler.scheduleNextDateRefresh()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (showSettings) "설정" else "체크 플래너") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = appTheme.backgroundColor.toColor(),
                    titleContentColor = appTheme.contentColor.toColor(),
                    actionIconContentColor = appTheme.contentColor.toColor()
                ),
                actions = {
                    if (!showSettings) {
                        IconButton(onClick = { showCalendar = true }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_calendar),
                                contentDescription = "달력"
                            )
                        }
                    }
                    TextButton(
                        onClick = { showSettings = !showSettings },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = appTheme.contentColor.toColor()
                        )
                    ) {
                        Text(if (showSettings) "완료" else "설정")
                    }
                }
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = appTheme.backgroundColor.toColor(),
            contentColor = appTheme.contentColor.toColor()
        ) {
            if (showSettings) {
                SettingsScreen(
                    data = data,
                    onStatusBarNotificationChange = ::updateStatusBarNotification,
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

    if (showCalendar) {
        MonthCalendarDialog(
            data = data,
            selectedDate = selectedDate,
            onDismiss = { showCalendar = false },
            onDateSelected = { date ->
                selectedDate = date
                showCalendar = false
            }
        )
    }

    if (showNotificationPrompt) {
        AlertDialog(
            onDismissRequest = ::dismissNotificationPrompt,
            title = { Text("오늘의 할 일을 알림으로 받을까요?") },
            text = { Text("상단바와 잠금화면에서 오늘의 미완료 할 일을 빠르게 확인할 수 있습니다.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showNotificationPrompt = false
                        updateStatusBarNotification(true)
                    }
                ) {
                    Text("설정")
                }
            },
            dismissButton = {
                TextButton(onClick = ::dismissNotificationPrompt) {
                    Text("나중에")
                }
            }
        )
    }
}
