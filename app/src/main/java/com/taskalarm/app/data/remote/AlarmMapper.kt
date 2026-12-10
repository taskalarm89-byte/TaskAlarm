package com.taskalarm.app.data.remote

import com.taskalarm.app.data.local.AlarmEntity

fun AlarmEntity.toDto(
    userId: String
): AlarmDto {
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

fun AlarmEntity.toInsertDto(
    userId: String
): AlarmInsertDto {
    return AlarmInsertDto(
        userId = userId,
        hour = hour,
        minute = minute,
        repeatDaily = repeatDaily,
        enabled = enabled,
        taskType = taskType
    )
}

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