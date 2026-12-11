package com.taskalarm.app.data.remote

import io.github.jan.supabase.postgrest.from

class SupabaseAlarmDataSource {

    private val client =
        SupabaseClient.client

    suspend fun getRemoteAlarms():
            List<AlarmDto> {

        return client
            .from("alarms")
            .select()
            .decodeList()
    }

    suspend fun insertAlarm(
        alarm: AlarmInsertDto
    ): AlarmDto {
        return client
            .from("alarms")
            .insert(alarm) {
                select()
            }.decodeSingle<AlarmDto>()
    }

    suspend fun updateAlarm(
        alarm: AlarmDto
    ) {

        val updateDto = AlarmInsertDto(
            userId = alarm.userId,
            hour = alarm.hour,
            minute = alarm.minute,
            repeatDaily = alarm.repeatDaily,
            enabled = alarm.enabled,
            taskType = alarm.taskType
        )

        client
            .from("alarms")
            .update(updateDto) {

                filter {

                    eq(
                        "id",
                        alarm.id
                    )
                }
            }
    }

    suspend fun deleteAlarm(
        alarmId: Int
    ) {

        client
            .from("alarms")
            .delete {

                filter {

                    eq(
                        "id",
                        alarmId
                    )
                }
            }
    }
}