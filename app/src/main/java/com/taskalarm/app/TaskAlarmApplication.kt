package com.taskalarm.app

import android.app.Application
import com.taskalarm.app.data.remote.SupabaseClient

// Application class to initialize global services when the app starts
class TaskAlarmApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize Supabase database client
        SupabaseClient.initialize(this)
    }
}
