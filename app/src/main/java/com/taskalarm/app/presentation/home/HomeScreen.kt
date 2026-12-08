package com.taskalarm.app.presentation.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.taskalarm.app.data.local.DatabaseProvider
import com.taskalarm.app.data.remote.AlarmRealtimeManager
import com.taskalarm.app.data.remote.SupabaseAlarmDataSource
import com.taskalarm.app.data.repository.AlarmRepository

@Composable
fun HomeScreen(
    onAddAlarm: () -> Unit,
    onAlarmClick: (Int) -> Unit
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

    val realtimeManager =
        AlarmRealtimeManager(repository)

    val factory =
        HomeViewModelFactory(
            repository,
            realtimeManager
        )

    val viewModel: HomeViewModel =
        viewModel(factory = factory)

    val state by viewModel.state
        .collectAsState()

    HomeContent(
        state = state,

        onAddAlarm = onAddAlarm,

        onAlarmClick = onAlarmClick
    )
}