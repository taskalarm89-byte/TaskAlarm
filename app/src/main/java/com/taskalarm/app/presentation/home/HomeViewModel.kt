package com.taskalarm.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskalarm.app.data.local.AlarmEntity
import com.taskalarm.app.data.remote.AlarmRealtimeManager
import com.taskalarm.app.data.remote.SupabaseClient
import com.taskalarm.app.data.repository.AlarmRepository
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

// ViewModel for managing alarm list on Home screen
class HomeViewModel(
    private val repository: AlarmRepository,
    private val realtimeManager: AlarmRealtimeManager
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        // Start listening to real-time changes
        realtimeManager.startListening()

        // Fetch remote alarms
        viewModelScope.launch {
            repository.refreshRemoteAlarms()
        }

        // Collect local alarms from repository Flow
        repository.getAlarms()
            .onEach { alarmsList ->
                _state.value = HomeUiState(alarms = alarmsList)
            }
            .launchIn(viewModelScope)
    }

    // Refresh alarms manually
    fun refreshAlarms() {
        viewModelScope.launch {
            repository.refreshRemoteAlarms()
        }
    }

    // Toggle single alarm ON/OFF
    fun toggleAlarm(alarm: AlarmEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.updateAlarmStatus(alarm, enabled)
            val currentUser = SupabaseClient.client.auth.currentUserOrNull()
            if (currentUser != null) {
                val updatedAlarm = alarm.copy(enabled = enabled)
                repository.syncAlarmToRemote(updatedAlarm, currentUser.id, isNew = false)
            }
        }
    }
}
