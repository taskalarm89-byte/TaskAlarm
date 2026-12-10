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
    ) {

        client
            .from("alarms")
            .insert(alarm)
    }

    suspend fun updateAlarm(
        alarm: AlarmDto
    ) {

        client
            .from("alarms")
            .update(alarm) {

                filter {

                    eq(
                        "id",
                        alarm.id ?: 0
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