package com.taskalarm.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// Room Database Access Object (DAO) for Alarm operations
@Dao
interface AlarmDao {

    // Get all alarms ordered by time
    @Query("SELECT * FROM alarms ORDER BY hour, minute")
    fun getAlarms(): Flow<List<AlarmEntity>>

    // Find alarm by its unique ID
    @Query("SELECT * FROM alarms WHERE id = :alarmId")
    suspend fun getAlarmById(alarmId: Int): AlarmEntity?

    // Insert new alarm into local database
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarm(alarm: AlarmEntity): Long

    // Update existing alarm
    @Update
    suspend fun updateAlarm(alarm: AlarmEntity)

    // Delete a single alarm
    @Delete
    suspend fun deleteAlarm(alarm: AlarmEntity)

    // Delete all alarms from local database
    @Query("DELETE FROM alarms")
    suspend fun deleteAllAlarms()

    // Get snapshot of all alarms
    @Query("SELECT * FROM alarms")
    suspend fun getAllAlarmsSnapshot(): List<AlarmEntity>

    // Get list of enabled alarms
    @Query("SELECT * FROM alarms WHERE enabled = 1")
    suspend fun getEnabledAlarms(): List<AlarmEntity>

    // Get unsynced alarms
    @Query("SELECT * FROM alarms WHERE isSynced = 0")
    suspend fun getUnsyncedAlarms(): List<AlarmEntity>

    // Delete alarms that are already synced
    @Query("DELETE FROM alarms WHERE isSynced = 1")
    suspend fun deleteSyncedAlarms()
}
