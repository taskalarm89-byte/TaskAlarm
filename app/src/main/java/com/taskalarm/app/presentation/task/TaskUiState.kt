package com.taskalarm.app.presentation.task

import java.util.Calendar

data class TaskUiState(

    val hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),

    val minute: Int = Calendar.getInstance().get(Calendar.MINUTE),

    val repeatDaily: Boolean = false,

    val taskType: String = "SHAKE",

    val loading: Boolean = false,

    val isEditMode: Boolean = false
)