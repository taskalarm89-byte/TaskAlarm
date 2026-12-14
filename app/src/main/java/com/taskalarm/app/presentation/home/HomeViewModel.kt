package com.taskalarm.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskalarm.app.data.remote.AlarmRealtimeManager
import com.taskalarm.app.data.repository.AlarmRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import com.taskalarm.app.data.local.AlarmEntity
import com.taskalarm.app.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth

class HomeViewModel(
    private val repository: AlarmRepository,
    private val realtimeManager: AlarmRealtimeManager
) : ViewModel() {

    private val _state =
        MutableStateFlow(HomeUiState())

    val state: StateFlow<HomeUiState> =
        _state.asStateFlow()

    init {

        realtimeManager.startListening()

        viewModelScope.launch {

            repository.refreshRemoteAlarms()
        }

        repository.getAlarms()
            .onEach { alarms ->

                _state.value =
                    HomeUiState(
                        alarms = alarms
                    )
            }
            .launchIn(viewModelScope)
    }

    fun refreshAlarms() {
        viewModelScope.launch {
            repository.refreshRemoteAlarms()
        }
    }

    fun toggleAlarm(alarm: AlarmEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.updateAlarmStatus(alarm, enabled)
            val userId = SupabaseClient.client.auth.currentUserOrNull()?.id
            if (userId != null) {
                repository.syncAlarmToRemote(alarm.copy(enabled = enabled), userId, isNew = false)
            }
        }
    }
}