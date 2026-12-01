package com.taskalarm.app.presentation.alarm

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AlarmTaskViewModel : ViewModel() {

    private val _state =
        MutableStateFlow(AlarmTaskUiState())

    val state: StateFlow<AlarmTaskUiState> =
        _state.asStateFlow()

    fun updateTaskType(
        value: String
    ) {

        _state.update {
            it.copy(taskType = value)
        }
    }

    fun updateProgress(
        value: Float
    ) {

        _state.update {

            it.copy(
                progress = value
            )
        }
    }

    fun completeTask() {

        _state.update {

            it.copy(
                completed = true,
                progress = 1f
            )
        }
    }

    fun resetTask() {

        _state.value =
            AlarmTaskUiState()
    }

    fun onShakeDetected() {

        val updatedProgress =
            state.value.progress + 0.2f

        if (updatedProgress >= 1f) {

            completeTask()

        } else {

            updateProgress(updatedProgress)
        }
    }
}