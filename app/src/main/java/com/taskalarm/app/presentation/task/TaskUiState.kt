package com.taskalarm.app.presentation.task

data class TaskUiState(

    val hour: Int = 7,

    val minute: Int = 0,

    val repeatDaily: Boolean = false,

    val taskType: String = "SHAKE",

    val loading: Boolean = false,

    val isEditMode: Boolean = false
)