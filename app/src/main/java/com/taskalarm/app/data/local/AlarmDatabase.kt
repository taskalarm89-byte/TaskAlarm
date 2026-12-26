package com.taskalarm.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

// Room database class setup
@Database(
    entities = [AlarmEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AlarmDatabase : RoomDatabase() {

    // Abstract method to get DAO
    abstract fun alarmDao(): AlarmDao
}
