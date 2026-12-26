package com.taskalarm.app.presentation.home

import com.taskalarm.app.data.local.AlarmEntity

// UI State for Home screen
data class HomeUiState(
    val alarms: List<AlarmEntity> = emptyList(),
    val loading: Boolean = false
)
