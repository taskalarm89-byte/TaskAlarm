package com.taskalarm.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AlarmDao {

    @Query("SELECT * FROM alarms ORDER BY hour, minute")
    fun getAlarms(): Flow<List<AlarmEntity>>

    @Query("SELECT * FROM alarms WHERE id = :alarmId")
    suspend fun getAlarmById(
        alarmId: Int
    ): AlarmEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarm(
        alarm: AlarmEntity
    ): Long

    @Update
    suspend fun updateAlarm(
        alarm: AlarmEntity
    )

    @Delete
    suspend fun deleteAlarm(
        alarm: AlarmEntity
    )

    @Query("DELETE FROM alarms")
    suspend fun deleteAllAlarms()
    
    @Query("SELECT * FROM alarms")
    suspend fun getAllAlarmsSnapshot(): List<AlarmEntity>

    @Query("SELECT * FROM alarms WHERE enabled = 1")
    suspend fun getEnabledAlarms(): List<AlarmEntity>

    @Query("SELECT * FROM alarms WHERE isSynced = 0")
    suspend fun getUnsyncedAlarms(): List<AlarmEntity>
    
    @Query("DELETE FROM alarms WHERE isSynced = 1")
    suspend fun deleteSyncedAlarms()
}