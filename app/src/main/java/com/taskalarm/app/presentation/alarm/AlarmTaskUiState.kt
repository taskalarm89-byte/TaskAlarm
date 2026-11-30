package com.taskalarm.app.presentation.alarm

data class AlarmTaskUiState(

    val taskType: String = "SHAKE",

    val progress: Float = 0f,

    val completed: Boolean = false
)