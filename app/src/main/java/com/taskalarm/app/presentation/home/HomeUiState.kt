package com.taskalarm.app.presentation.home

import com.taskalarm.app.data.local.AlarmEntity

data class HomeUiState(

    val alarms: List<AlarmEntity> = emptyList(),

    val loading: Boolean = false
)