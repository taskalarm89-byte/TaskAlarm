package com.taskalarm.app.presentation.task

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.taskalarm.app.data.local.DatabaseProvider
import com.taskalarm.app.data.remote.SupabaseAlarmDataSource
import com.taskalarm.app.data.repository.AlarmRepository
import com.taskalarm.app.utils.alarm.AlarmScheduler

// TaskScreen wrapper connecting ViewModel with UI
@Composable
fun TaskScreen(
    alarmId: Int? = null,
    onSaved: () -> Unit
) {
    val context = LocalContext.current

    val database = DatabaseProvider.provideDatabase(context)
    val remoteDataSource = SupabaseAlarmDataSource()
    val repository = AlarmRepository(database.alarmDao(), remoteDataSource)
    val scheduler = AlarmScheduler(context)

    val factory = TaskViewModelFactory(repository, scheduler)
    val viewModel: TaskViewModel = viewModel(factory = factory)
    val state by viewModel.state.collectAsState()

    // Load alarm details if editing existing alarm
    LaunchedEffect(alarmId) {
        if (alarmId != null) {
            viewModel.loadAlarm(alarmId)
        }
    }

    TaskContent(
        state = state,
        onHourChange = { value ->
            val hourInt = value.toIntOrNull() ?: 0
            viewModel.updateHour(hourInt)
        },
        onMinuteChange = { value ->
            val minuteInt = value.toIntOrNull() ?: 0
            viewModel.updateMinute(minuteInt)
        },
        onRepeatChange = { repeat -> viewModel.updateRepeat(repeat) },
        onTaskTypeChange = { taskType -> viewModel.updateTaskType(taskType) },
        onSave = {
            viewModel.saveAlarm(onSaved)
        },
        onDelete = {
            viewModel.deleteAlarm(onSaved)
        }
    )
}
