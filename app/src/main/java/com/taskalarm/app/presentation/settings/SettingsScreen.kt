package com.taskalarm.app.presentation.settings

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.taskalarm.app.data.local.DatabaseProvider
import com.taskalarm.app.data.remote.SupabaseAlarmDataSource
import com.taskalarm.app.data.repository.AlarmRepository
import com.taskalarm.app.utils.alarm.ExactAlarmPermissionHelper

// Screen wrapper binding Settings ViewModel and Android System Settings launchers
@Composable
fun SettingsScreen(
    onLoggedOut: () -> Unit
) {
    val context = LocalContext.current
    val activity = LocalActivity.current

    val database = DatabaseProvider.provideDatabase(context)
    val repository = AlarmRepository(database.alarmDao(), SupabaseAlarmDataSource())
    val factory = SettingsViewModelFactory(repository)

    val viewModel: SettingsViewModel = viewModel(factory = factory)
    val state by viewModel.state.collectAsState()

    val showExactAlarmPermission = ExactAlarmPermissionHelper.isPermissionRequired()

    var exactAlarmPermissionGranted by remember {
        mutableStateOf(ExactAlarmPermissionHelper.canScheduleExactAlarms(context))
    }

    // Re-check permission status when screen resumes
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                exactAlarmPermissionGranted =
                    ExactAlarmPermissionHelper.canScheduleExactAlarms(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    SettingsContent(
        state = state,
        onLogout = {
            viewModel.logout(onLoggedOut)
        },
        onClearCache = {
            viewModel.clearLocalCache()
        },
        onMessageShown = {
            viewModel.clearMessage()
        },
        showExactAlarmPermission = showExactAlarmPermission,
        exactAlarmPermissionGranted = exactAlarmPermissionGranted,
        onOpenAlarmsAndRemindersSettings = {
            val targetContext = activity ?: context
            ExactAlarmPermissionHelper.openAlarmsAndRemindersSettings(targetContext)
        },
        onOpenBatterySettings = {
            val targetContext = activity ?: context
            ExactAlarmPermissionHelper.openBatteryOptimizationSettings(targetContext)
        }
    )
}
