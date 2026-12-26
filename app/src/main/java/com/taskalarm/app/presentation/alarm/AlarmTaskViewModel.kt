package com.taskalarm.app.presentation.alarm

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// ViewModel for managing alarm task progress
class AlarmTaskViewModel : ViewModel() {

    private val _state = MutableStateFlow(AlarmTaskUiState())
    val state: StateFlow<AlarmTaskUiState> = _state.asStateFlow()

    fun updateTaskType(value: String) {
        _state.value = _state.value.copy(taskType = value)
    }

    fun updateProgress(value: Float) {
        _state.value = _state.value.copy(progress = value)
    }

    fun completeTask() {
        _state.value = _state.value.copy(completed = true, progress = 1f)
    }

    fun resetTask() {
        _state.value = AlarmTaskUiState()
    }

    // Handle shake gesture logic
    fun onShakeDetected() {
        val updatedProgress = _state.value.progress + 0.2f
        if (updatedProgress >= 1f) {
            completeTask()
        } else {
            updateProgress(updatedProgress)
        }
    }
}
