package com.taskalarm.app.data.remote

import android.util.Log
import com.taskalarm.app.data.repository.AlarmRepository
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.PostgresAction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Manager class to listen to real-time changes from Supabase
class AlarmRealtimeManager(
    private val repository: AlarmRepository
) {
    private val scope = CoroutineScope(Dispatchers.IO)

    // Listen for database insertions in Supabase
    fun startListening() {
        scope.launch {
            try {
                val channel = SupabaseClient.client.channel("alarm-changes")
                channel.subscribe()

                channel.postgresChangeFlow<PostgresAction.Insert>(schema = "public")
                    .collect {
                        Log.d("TaskAlarm", "Realtime update received from server")
                        repository.refreshRemoteAlarms()
                    }
            } catch (e: Exception) {
                Log.e("TaskAlarm", "Error starting realtime listener", e)
            }
        }
    }
}
