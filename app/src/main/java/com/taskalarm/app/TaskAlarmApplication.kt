package com.taskalarm.app

import android.app.Application
import com.taskalarm.app.data.remote.SupabaseClient

class TaskAlarmApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        SupabaseClient.initialize(this)
    }
}
