package com.taskalarm.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AlarmDto(

    val id: Int? = null,

    @SerialName("user_id")
    val userId: String,

    val hour: Int,

    val minute: Int,

    @SerialName("repeat_daily")
    val repeatDaily: Boolean,

    val enabled: Boolean,

    @SerialName("task_type")
    val taskType: String
)