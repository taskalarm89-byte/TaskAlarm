package com.taskalarm.app.data.repository

import com.taskalarm.app.data.local.AlarmDao
import com.taskalarm.app.data.local.AlarmEntity
import com.taskalarm.app.data.remote.SupabaseAlarmDataSource
import com.taskalarm.app.data.remote.SupabaseClient
import com.taskalarm.app.data.remote.toDto
import com.taskalarm.app.data.remote.toEntity
import com.taskalarm.app.data.remote.toInsertDto
import com.taskalarm.app.utils.alarm.AlarmScheduler
import io.github.jan.supabase.auth.auth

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
    ): Long =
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

    suspend fun disableOneTimeAlarmAfterFire(
        alarmId: Int,
        scheduler: AlarmScheduler? = null
    ) {
        val alarm = alarmDao.getAlarmById(alarmId) ?: return
        if (alarm.repeatDaily || !alarm.enabled) return

        val disabled = alarm.copy(enabled = false, isSynced = false)
        alarmDao.updateAlarm(disabled)
        scheduler?.cancelAlarm(disabled)

        val userId = SupabaseClient.client.auth.currentUserOrNull()?.id
        if (userId != null) {
            try {
                syncAlarmToRemote(disabled, userId, isNew = false)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun syncAlarmToRemote(
        alarm: AlarmEntity,
        userId: String,
        isNew: Boolean
    ) {
        try {
            if (isNew) {
                val insertDto = alarm.toInsertDto(userId)
                val remoteDto = remoteDataSource.insertAlarm(insertDto)

                alarmDao.deleteAlarm(alarm)
                alarmDao.insertAlarm(remoteDto.toEntity().copy(isSynced = true))
            } else {
                val dto = alarm.toDto(userId)
                remoteDataSource.updateAlarm(dto)
                alarmDao.updateAlarm(alarm.copy(isSynced = true))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun refreshRemoteAlarms() {
        try {
            val remoteAlarms = remoteDataSource.getRemoteAlarms()
            val remoteIds = remoteAlarms.map { it.id }.toSet()
            
            val userId = SupabaseClient.client.auth.currentUserOrNull()?.id
            
            if (userId != null) {
                val unsynced = alarmDao.getUnsyncedAlarms()
                for (alarm in unsynced) {
                    val isNew = !remoteIds.contains(alarm.id)
                    syncAlarmToRemote(alarm, userId, isNew)
                }
            }
            
            val finalRemoteAlarms = if (userId != null && alarmDao.getUnsyncedAlarms().isNotEmpty()) {
                remoteDataSource.getRemoteAlarms()
            } else {
                remoteDataSource.getRemoteAlarms()
            }

            val localBeforeMerge = alarmDao.getAllAlarmsSnapshot()
            val disabledAlarmIds = localBeforeMerge
                .filter { !it.enabled }
                .map { it.id }
                .toSet()

            alarmDao.deleteSyncedAlarms()

            finalRemoteAlarms.forEach { dto ->
                val enabled = dto.id !in disabledAlarmIds && dto.enabled
                alarmDao.insertAlarm(
                    dto.toEntity().copy(enabled = enabled, isSynced = true)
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
    
    suspend fun clearLocalCache() {

        alarmDao.deleteAllAlarms()
    }
}