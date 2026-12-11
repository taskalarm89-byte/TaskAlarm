package com.taskalarm.app.presentation.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.DisposableEffect
import com.taskalarm.app.data.local.DatabaseProvider
import com.taskalarm.app.data.remote.AlarmRealtimeManager
import com.taskalarm.app.data.remote.SupabaseAlarmDataSource
import com.taskalarm.app.data.repository.AlarmRepository

@Composable
fun HomeScreen(
    onAddAlarm: () -> Unit,
    onAlarmClick: (Int) -> Unit,
    onNavigateToSettings: () -> Unit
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

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshAlarms()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    HomeContent(
        state = state,

        onAddAlarm = onAddAlarm,

        onAlarmClick = onAlarmClick,
        
        onNavigateToSettings = onNavigateToSettings
    )
}