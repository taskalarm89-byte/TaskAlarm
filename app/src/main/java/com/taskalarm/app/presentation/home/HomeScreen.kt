package com.taskalarm.app.presentation.home

import android.content.Context
import android.net.ConnectivityManager
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.taskalarm.app.data.local.DatabaseProvider
import com.taskalarm.app.data.remote.AlarmRealtimeManager
import com.taskalarm.app.data.remote.SupabaseAlarmDataSource
import com.taskalarm.app.data.repository.AlarmRepository
import com.taskalarm.app.utils.alarm.AlarmScheduler
import com.taskalarm.app.utils.alarm.ExactAlarmPermissionHelper

@Composable
fun HomeScreen(
    onAddAlarm: () -> Unit,
    onAlarmClick: (Int) -> Unit,
    onNavigateToSettings: () -> Unit
) {

    val context = LocalContext.current
    val activity = LocalActivity.current

    val openExactAlarmSettings: () -> Unit = {
        ExactAlarmPermissionHelper.openAlarmsAndRemindersSettings(activity ?: context)
    }

    val database = DatabaseProvider.provideDatabase(context)

    val remoteDataSource = SupabaseAlarmDataSource()

    val repository = AlarmRepository(
        database.alarmDao(),
        remoteDataSource
    )

    val realtimeManager = AlarmRealtimeManager(repository)

    val factory = HomeViewModelFactory(
        repository,
        realtimeManager
    )

    val viewModel: HomeViewModel =
        viewModel(factory = factory)

    val state by viewModel.state.collectAsState()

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

    DisposableEffect(context) {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) {
                viewModel.refreshAlarms()
            }
        }

        connectivityManager.registerDefaultNetworkCallback(callback)

        onDispose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }

    HomeContent(
        state = state,
        onAddAlarm = onAddAlarm,
        onAlarmClick = onAlarmClick,
        onNavigateToSettings = onNavigateToSettings,
        onToggleAlarm = { alarm, enabled ->

            if (
                enabled &&
                ExactAlarmPermissionHelper.isPermissionRequired() &&
                !ExactAlarmPermissionHelper.canScheduleExactAlarms(context)
            ) {
                openExactAlarmSettings()
            } else {
                viewModel.toggleAlarm(alarm, enabled)

                val scheduler = AlarmScheduler(context)

                if (enabled) {
                    scheduler.scheduleAlarm(alarm)
                } else {
                    scheduler.cancelAlarm(alarm)
                }
            }
        }
    )
}