package com.taskalarm.app.data.local

import android.content.Context
import androidx.room.Room

// Helper object to provide database singleton instance
object DatabaseProvider {

    private var database: AlarmDatabase? = null

    // Get database instance (creates one if not already created)
    fun provideDatabase(context: Context): AlarmDatabase {
        if (database == null) {
            synchronized(this) {
                if (database == null) {
                    database = Room.databaseBuilder(
                        context.applicationContext,
                        AlarmDatabase::class.java,
                        "task_alarm_database"
                    ).fallbackToDestructiveMigration()
                    .build()
                }
            }
        }
        return database!!
    }
}
