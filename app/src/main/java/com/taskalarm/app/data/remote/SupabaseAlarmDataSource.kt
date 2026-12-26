package com.taskalarm.app.data.remote

import io.github.jan.supabase.postgrest.from

// Data source for Supabase database operations
class SupabaseAlarmDataSource {

    private val client = SupabaseClient.client

    // Fetch all remote alarms from server
    suspend fun getRemoteAlarms(): List<AlarmDto> {
        return client.from("alarms").select().decodeList()
    }

    // Insert new alarm on server
    suspend fun insertAlarm(alarm: AlarmInsertDto): AlarmDto {
        return client.from("alarms").insert(alarm) {
            select()
        }.decodeSingle<AlarmDto>()
    }

    // Update existing alarm on server
    suspend fun updateAlarm(alarm: AlarmDto) {
        val updateDto = AlarmInsertDto(
            userId = alarm.userId,
            hour = alarm.hour,
            minute = alarm.minute,
            repeatDaily = alarm.repeatDaily,
            enabled = alarm.enabled,
            taskType = alarm.taskType
        )

        client.from("alarms").update(updateDto) {
            filter {
                eq("id", alarm.id)
            }
        }
    }

    // Delete alarm from server
    suspend fun deleteAlarm(alarmId: Int) {
        client.from("alarms").delete {
            filter {
                eq("id", alarmId)
            }
        }
    }
}
