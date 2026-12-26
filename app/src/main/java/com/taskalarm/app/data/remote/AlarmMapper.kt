package com.taskalarm.app.data.remote

import com.taskalarm.app.data.local.AlarmEntity

// Helper functions to convert between Entity and DTO models

// Convert local AlarmEntity to AlarmDto for API calls
fun AlarmEntity.toDto(userId: String): AlarmDto {
    return AlarmDto(
        id = id,
        userId = userId,
        hour = hour,
        minute = minute,
        repeatDaily = repeatDaily,
        enabled = enabled,
        taskType = taskType
    )
}

// Convert local AlarmEntity to AlarmInsertDto for API insertion
fun AlarmEntity.toInsertDto(userId: String): AlarmInsertDto {
    return AlarmInsertDto(
        userId = userId,
        hour = hour,
        minute = minute,
        repeatDaily = repeatDaily,
        enabled = enabled,
        taskType = taskType
    )
}

// Convert API AlarmDto to local AlarmEntity
fun AlarmDto.toEntity(): AlarmEntity {
    return AlarmEntity(
        id = id,
        hour = hour,
        minute = minute,
        repeatDaily = repeatDaily,
        enabled = enabled,
        taskType = taskType
    )
}
