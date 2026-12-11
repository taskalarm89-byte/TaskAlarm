package com.taskalarm.app.data.local

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    private var database: AlarmDatabase? = null

    fun provideDatabase(
        context: Context
    ): AlarmDatabase {

        return database ?: synchronized(this) {

            val instance = Room.databaseBuilder(
                context.applicationContext,
                AlarmDatabase::class.java,
                "task_alarm_database"
            ).fallbackToDestructiveMigration()
            .build()

            database = instance

            instance
        }
    }
}