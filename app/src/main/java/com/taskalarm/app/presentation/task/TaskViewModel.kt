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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TaskViewModel(
    private val repository: AlarmRepository,
    private val scheduler: AlarmScheduler
) : ViewModel() {

    private val _state =
        MutableStateFlow(TaskUiState())

    val state: StateFlow<TaskUiState> =
        _state.asStateFlow()

    private var currentAlarmId: Int? = null

    private var currentEnabledState = true

    fun updateHour(
        hour: Int
    ) {

        _state.update {
            it.copy(hour = hour)
        }
    }

    fun updateMinute(
        minute: Int
    ) {

        _state.update {
            it.copy(minute = minute)
        }
    }

    fun updateRepeat(
        value: Boolean
    ) {

        _state.update {
            it.copy(repeatDaily = value)
        }
    }

    fun updateTaskType(
        value: String
    ) {

        _state.update {
            it.copy(taskType = value)
        }
    }

    fun loadAlarm(
        alarmId: Int
    ) {

        currentAlarmId = alarmId

        viewModelScope.launch {

            val alarm =
                repository.getAlarmById(alarmId)
                    ?: return@launch

            currentEnabledState =
                alarm.enabled

            _state.value =
                TaskUiState(
                    hour = alarm.hour,

                    minute = alarm.minute,

                    repeatDaily =
                        alarm.repeatDaily,

                    taskType =
                        alarm.taskType,

                    isEditMode = true
                )
        }
    }

    fun saveAlarm(
        onSaved: () -> Unit
    ) {

        if (_state.value.loading) return
        _state.update { it.copy(loading = true) }

        viewModelScope.launch {

            val currentState = _state.value

            val alarm = AlarmEntity(

                id = currentAlarmId ?: 0,

                hour = currentState.hour,

                minute = currentState.minute,

                repeatDaily =
                    currentState.repeatDaily,

                enabled =
                    currentEnabledState,

                taskType =
                    currentState.taskType
            )

            val isNew = currentAlarmId == null
            val savedId = if (isNew) {
                repository.insertAlarm(alarm).toInt()
            } else {
                repository.updateAlarm(alarm)
                alarm.id
            }

            val userId =
                SupabaseClient.client
                    .auth
                    .currentUserOrNull()
                    ?.id

            val finalAlarm = alarm.copy(id = savedId)

            if (userId != null) {
                repository.syncAlarmToRemote(
                    finalAlarm,
                    userId,
                    isNew
                )
            }

            if (finalAlarm.enabled) {
                scheduler.scheduleAlarm(finalAlarm)
            } else {
                scheduler.cancelAlarm(finalAlarm)
            }

            _state.update { it.copy(loading = false) }
            onSaved()
        }
    }

    fun deleteAlarm(
        onDeleted: () -> Unit
    ) {

        val alarmId =
            currentAlarmId ?: return

        if (_state.value.loading) return
        _state.update { it.copy(loading = true) }

        viewModelScope.launch {

            val alarm =
                repository.getAlarmById(alarmId)
                    ?: return@launch

            repository.deleteAlarm(alarm)

            repository.deleteRemoteAlarm(
                alarm.id
            )

            scheduler.cancelAlarm(alarm)

            _state.update { it.copy(loading = false) }
            onDeleted()
        }
    }

    fun disableAlarm(
        alarm: AlarmEntity
    ) {

        viewModelScope.launch {

            repository.updateAlarm(
                alarm.copy(enabled = false)
            )

            scheduler.cancelAlarm(alarm)
        }
    }
}