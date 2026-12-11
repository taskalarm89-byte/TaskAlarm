package com.taskalarm.app.data.repository

import com.taskalarm.app.data.local.AlarmDao
import com.taskalarm.app.data.local.AlarmEntity
import com.taskalarm.app.data.remote.SupabaseAlarmDataSource
import com.taskalarm.app.data.remote.SupabaseClient
import com.taskalarm.app.data.remote.toDto
import com.taskalarm.app.data.remote.toEntity
import com.taskalarm.app.data.remote.toInsertDto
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

    suspend fun syncAlarmToRemote(
        alarm: AlarmEntity,
        userId: String,
        isNew: Boolean
    ) {
        try {
            if (isNew) {
                val insertDto = alarm.toInsertDto(userId)
                val remoteDto = remoteDataSource.insertAlarm(insertDto)
                
                // Delete the locally generated placeholder and insert the true remote alarm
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
                // If there were no unsynced alarms or they all synced successfully (so getUnsyncedAlarms is empty),
                // wait, if they synced successfully, syncAlarmToRemote already inserted them as synced locally!
                // Actually it's safer to just fetch again if we had unsynced alarms.
                remoteDataSource.getRemoteAlarms()
            }

            alarmDao.deleteSyncedAlarms()

            finalRemoteAlarms.forEach { dto ->
                alarmDao.insertAlarm(
                    dto.toEntity().copy(isSynced = true)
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