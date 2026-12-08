package com.taskalarm.app.data.remote

import android.util.Log
import com.taskalarm.app.data.repository.AlarmRepository
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.PostgresAction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class AlarmRealtimeManager(
    private val repository: AlarmRepository
) {

    private val scope =
        CoroutineScope(Dispatchers.IO)

    fun startListening() {

        scope.launch {

            val channel =
                SupabaseClient.client.channel(
                    "alarm-changes"
                )

            channel.subscribe()

            channel
                .postgresChangeFlow<PostgresAction.Insert>(
                    schema = "public"
                )
                .collect {

                    Log.d(
                        "TaskAlarm",
                        "Realtime insert received"
                    )

                    repository.refreshRemoteAlarms()
                }
        }
    }
}