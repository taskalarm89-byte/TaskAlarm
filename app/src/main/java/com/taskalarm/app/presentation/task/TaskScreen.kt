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

@Composable
fun TaskScreen(
    alarmId: Int? = null,
    onSaved: () -> Unit
) {

    val context = LocalContext.current

    val database =
        DatabaseProvider.provideDatabase(context)

    val remoteDataSource =
        SupabaseAlarmDataSource()

    val repository =
        AlarmRepository(
            database.alarmDao(),
            remoteDataSource
        )

    val scheduler =
        AlarmScheduler(context)

    val factory =
        TaskViewModelFactory(
            repository,
            scheduler
        )

    val viewModel: TaskViewModel =
        viewModel(factory = factory)

    val state by viewModel.state
        .collectAsState()

    LaunchedEffect(alarmId) {

        alarmId?.let {

            viewModel.loadAlarm(it)
        }
    }

    TaskContent(
        state = state,

        onHourChange = {

            viewModel.updateHour(
                it.toIntOrNull() ?: 0
            )
        },

        onMinuteChange = {

            viewModel.updateMinute(
                it.toIntOrNull() ?: 0
            )
        },

        onRepeatChange =
            viewModel::updateRepeat,

        onTaskTypeChange =
            viewModel::updateTaskType,

        onSave = {

            viewModel.saveAlarm(
                onSaved
            )
        },

        onDelete = {

            viewModel.deleteAlarm {

                onSaved()
            }
        }
    )
}