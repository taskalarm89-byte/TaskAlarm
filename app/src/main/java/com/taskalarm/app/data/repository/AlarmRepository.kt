package com.taskalarm.app.data.repository

import com.taskalarm.app.data.local.AlarmDao
import com.taskalarm.app.data.local.AlarmEntity

class AlarmRepository(
    private val alarmDao: AlarmDao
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
}