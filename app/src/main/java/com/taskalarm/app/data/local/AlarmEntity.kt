package com.taskalarm.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Room database table for alarms
@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
    val repeatDaily: Boolean = false,
    val taskType: String = "SHAKE",
    val isSynced: Boolean = false
)
