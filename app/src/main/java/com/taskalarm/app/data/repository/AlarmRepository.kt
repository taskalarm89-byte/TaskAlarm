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

// Repository to handle local and remote alarm data operations
class AlarmRepository(
    private val alarmDao: AlarmDao,
    private val remoteDataSource: SupabaseAlarmDataSource
) {

    // Get live list of alarms from local database
    fun getAlarms() = alarmDao.getAlarms()

    // Get a single alarm by ID
    suspend fun getAlarmById(alarmId: Int): AlarmEntity? {
        return alarmDao.getAlarmById(alarmId)
    }

    // Insert new alarm locally
    suspend fun insertAlarm(alarm: AlarmEntity): Long {
        return alarmDao.insertAlarm(alarm)
    }

    // Update alarm locally
    suspend fun updateAlarm(alarm: AlarmEntity) {
        alarmDao.updateAlarm(alarm)
    }

    // Delete alarm locally
    suspend fun deleteAlarm(alarm: AlarmEntity) {
        alarmDao.deleteAlarm(alarm)
    }

    // Enable or disable an alarm
    suspend fun updateAlarmStatus(alarm: AlarmEntity, enabled: Boolean) {
        val updatedAlarm = alarm.copy(enabled = enabled)
        alarmDao.updateAlarm(updatedAlarm)
    }

    // Disable one-time alarm after it rings
    suspend fun disableOneTimeAlarmAfterFire(
        alarmId: Int,
        scheduler: AlarmScheduler? = null
    ) {
        val alarm = alarmDao.getAlarmById(alarmId) ?: return
        if (alarm.repeatDaily || !alarm.enabled) return

        val disabledAlarm = alarm.copy(enabled = false, isSynced = false)
        alarmDao.updateAlarm(disabledAlarm)

        scheduler?.cancelAlarm(disabledAlarm)

        val currentUser = SupabaseClient.client.auth.currentUserOrNull()
        if (currentUser != null) {
            try {
                syncAlarmToRemote(disabledAlarm, currentUser.id, isNew = false)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Sync an alarm with Supabase remote backend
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
                val syncedEntity = remoteDto.toEntity().copy(isSynced = true)
                alarmDao.insertAlarm(syncedEntity)
            } else {
                val dto = alarm.toDto(userId)
                remoteDataSource.updateAlarm(dto)
                val syncedEntity = alarm.copy(isSynced = true)
                alarmDao.updateAlarm(syncedEntity)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Refresh remote alarms and merge with local database
    suspend fun refreshRemoteAlarms() {
        try {
            val remoteAlarms = remoteDataSource.getRemoteAlarms()
            val currentUser = SupabaseClient.client.auth.currentUserOrNull()

            if (currentUser != null) {
                val unsyncedList = alarmDao.getUnsyncedAlarms()
                for (alarm in unsyncedList) {
                    var existsRemotely = false
                    for (remote in remoteAlarms) {
                        if (remote.id == alarm.id) {
                            existsRemotely = true
                            break
                        }
                    }
                    val isNew = !existsRemotely
                    syncAlarmToRemote(alarm, currentUser.id, isNew)
                }
            }

            val finalRemoteAlarms = remoteDataSource.getRemoteAlarms()
            val localSnapshot = alarmDao.getAllAlarmsSnapshot()

            // Keep track of disabled alarms
            val disabledIds = mutableSetOf<Int>()
            for (alarm in localSnapshot) {
                if (!alarm.enabled) {
                    disabledIds.add(alarm.id)
                }
            }

            alarmDao.deleteSyncedAlarms()

            for (dto in finalRemoteAlarms) {
                val isCurrentlyDisabled = disabledIds.contains(dto.id)
                val isEnabled = !isCurrentlyDisabled && dto.enabled

                val entityToSave = dto.toEntity().copy(
                    enabled = isEnabled,
                    isSynced = true
                )
                alarmDao.insertAlarm(entityToSave)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Delete alarm from remote server
    suspend fun deleteRemoteAlarm(alarmId: Int) {
        try {
            remoteDataSource.deleteAlarm(alarmId)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Clear all local alarms from database
    suspend fun clearLocalCache() {
        alarmDao.deleteAllAlarms()
    }
}
