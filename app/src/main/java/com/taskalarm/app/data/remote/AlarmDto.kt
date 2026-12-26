package com.taskalarm.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Data Transfer Object (DTO) for Supabase backend response
@Serializable
data class AlarmDto(
    val id: Int,
    @SerialName("user_id") val userId: String,
    val hour: Int,
    val minute: Int,
    @SerialName("repeat_daily") val repeatDaily: Boolean,
    val enabled: Boolean,
    @SerialName("task_type") val taskType: String
)

// DTO for inserting new alarm into Supabase backend
@Serializable
data class AlarmInsertDto(
    @SerialName("user_id") val userId: String,
    val hour: Int,
    val minute: Int,
    @SerialName("repeat_daily") val repeatDaily: Boolean,
    val enabled: Boolean,
    @SerialName("task_type") val taskType: String
)
