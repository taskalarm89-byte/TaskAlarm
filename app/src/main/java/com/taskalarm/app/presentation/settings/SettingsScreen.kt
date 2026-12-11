package com.taskalarm.app.presentation.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.taskalarm.app.data.local.DatabaseProvider
import com.taskalarm.app.data.remote.SupabaseAlarmDataSource
import com.taskalarm.app.data.repository.AlarmRepository

@Composable
fun SettingsScreen(
    onLoggedOut: () -> Unit
) {

    val context = LocalContext.current

    val database =
        DatabaseProvider.provideDatabase(context)

    val repository =
        AlarmRepository(
            database.alarmDao(),
            SupabaseAlarmDataSource()
        )

    val factory =
        SettingsViewModelFactory(
            repository
        )

    val viewModel: SettingsViewModel =
        viewModel(factory = factory)

    val state by viewModel.state
        .collectAsState()

    SettingsContent(
        state = state,

        onLogout = {

            viewModel.logout(
                onLoggedOut
            )
        },

        onClearCache = {

            viewModel.clearLocalCache()
        },

        onMessageShown =
            viewModel::clearMessage
    )
}