package com.taskalarm.app.presentation.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskalarm.app.data.local.AlarmEntity
import com.taskalarm.app.data.remote.SupabaseClient
import com.taskalarm.app.data.repository.AlarmRepository
import com.taskalarm.app.utils.alarm.AlarmScheduler
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ViewModel for creating, updating, or deleting an alarm
class TaskViewModel(
    private val repository: AlarmRepository,
    private val scheduler: AlarmScheduler
) : ViewModel() {

    private val _state = MutableStateFlow(TaskUiState())
    val state: StateFlow<TaskUiState> = _state.asStateFlow()

    private var currentAlarmId: Int? = null
    private var currentEnabledState = true

    fun updateHour(hour: Int) {
        _state.value = _state.value.copy(hour = hour)
    }

    fun updateMinute(minute: Int) {
        _state.value = _state.value.copy(minute = minute)
    }

    fun updateRepeat(value: Boolean) {
        _state.value = _state.value.copy(repeatDaily = value)
    }

    fun updateTaskType(value: String) {
        _state.value = _state.value.copy(taskType = value)
    }

    // Load existing alarm data into form fields
    fun loadAlarm(alarmId: Int) {
        currentAlarmId = alarmId
        viewModelScope.launch {
            val alarm = repository.getAlarmById(alarmId)
            if (alarm != null) {
                currentEnabledState = alarm.enabled
                _state.value = TaskUiState(
                    hour = alarm.hour,
                    minute = alarm.minute,
                    repeatDaily = alarm.repeatDaily,
                    taskType = alarm.taskType,
                    isEditMode = true
                )
            }
        }
    }

    // Save alarm locally and sync with Supabase server
    fun saveAlarm(onSaved: () -> Unit) {
        if (_state.value.loading) return
        _state.value = _state.value.copy(loading = true)

        viewModelScope.launch {
            val currentState = _state.value
            val isNew = currentAlarmId == null
            val alarmIdToUse = currentAlarmId ?: 0

            val alarmToSave = AlarmEntity(
                id = alarmIdToUse,
                hour = currentState.hour,
                minute = currentState.minute,
                repeatDaily = currentState.repeatDaily,
                enabled = currentEnabledState,
                taskType = currentState.taskType
            )

            val savedId = if (isNew) {
                repository.insertAlarm(alarmToSave).toInt()
            } else {
                repository.updateAlarm(alarmToSave)
                alarmToSave.id
            }

            val finalAlarm = alarmToSave.copy(id = savedId)

            val currentUser = SupabaseClient.client.auth.currentUserOrNull()
            if (currentUser != null) {
                repository.syncAlarmToRemote(finalAlarm, currentUser.id, isNew)
            }

            if (finalAlarm.enabled) {
                scheduler.scheduleAlarm(finalAlarm)
            } else {
                scheduler.cancelAlarm(finalAlarm)
            }

            _state.value = _state.value.copy(loading = false)
            onSaved()
        }
    }

    // Delete existing alarm
    fun deleteAlarm(onDeleted: () -> Unit) {
        val alarmId = currentAlarmId ?: return
        if (_state.value.loading) return
        _state.value = _state.value.copy(loading = true)

        viewModelScope.launch {
            val alarm = repository.getAlarmById(alarmId)
            if (alarm != null) {
                repository.deleteAlarm(alarm)
                repository.deleteRemoteAlarm(alarm.id)
                scheduler.cancelAlarm(alarm)
            }
            _state.value = _state.value.copy(loading = false)
            onDeleted()
        }
    }

    // Disable alarm helper function
    fun disableAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            val disabledAlarm = alarm.copy(enabled = false)
            repository.updateAlarm(disabledAlarm)
            scheduler.cancelAlarm(disabledAlarm)
        }
    }
}
