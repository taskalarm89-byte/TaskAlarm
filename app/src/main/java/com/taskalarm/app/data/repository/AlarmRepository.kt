package com.taskalarm.app.data.repository

import com.taskalarm.app.data.local.AlarmDao
import com.taskalarm.app.data.local.AlarmEntity
import com.taskalarm.app.data.remote.SupabaseAlarmDataSource
import com.taskalarm.app.data.remote.toDto
import com.taskalarm.app.data.remote.toEntity
import com.taskalarm.app.data.remote.toInsertDto

class AlarmRepository(
    private val alarmDao: AlarmDao,
    private val remoteDataSource: SupabaseAlarmDataSource
) {

    fun getAlarms() =
        alarmDao.getAlarms()

    suspend fun getAlarmById(
        alarmId: Int
    ) =
        alarmDao.getAlarmById(alarmId)

    suspend fun insertAlarm(
        alarm: AlarmEntity
    ) =
        alarmDao.insertAlarm(alarm)

    suspend fun updateAlarm(
        alarm: AlarmEntity
    ) =
        alarmDao.updateAlarm(alarm)

    suspend fun deleteAlarm(
        alarm: AlarmEntity
    ) =
        alarmDao.deleteAlarm(alarm)

    suspend fun updateAlarmStatus(
        alarm: AlarmEntity,
        enabled: Boolean
    ) {

        alarmDao.updateAlarm(
            alarm.copy(
                enabled = enabled
            )
        )
    }

    suspend fun syncAlarmToRemote(
        alarm: AlarmEntity,
        userId: String
    ) {

        try {

            if (alarm.id == 0) {
                val insertDto = alarm.toInsertDto(userId)
                remoteDataSource.insertAlarm(insertDto)
            } else {
                val dto = alarm.toDto(userId)
                remoteDataSource.updateAlarm(dto)
            }

        } catch (e: Exception) {

            e.printStackTrace()
        }
    }

    suspend fun refreshRemoteAlarms() {

        try {

            val remoteAlarms =
                remoteDataSource
                    .getRemoteAlarms()

            alarmDao.deleteAllAlarms()

            remoteAlarms.forEach { dto ->

                alarmDao.insertAlarm(
                    dto.toEntity()
                )
            }

        } catch (e: Exception) {

            e.printStackTrace()
        }
    }

    suspend fun deleteRemoteAlarm(
        alarmId: Int
    ) {

        try {

            remoteDataSource.deleteAlarm(
                alarmId
            )

        } catch (e: Exception) {

            e.printStackTrace()
        }
    }
}