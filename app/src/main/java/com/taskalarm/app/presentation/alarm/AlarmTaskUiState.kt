package com.taskalarm.app.presentation.alarm

// UI state for Alarm ringing and task completion screen
data class AlarmTaskUiState(
    val taskType: String = "SHAKE",
    val progress: Float = 0f,
    val completed: Boolean = false
)
