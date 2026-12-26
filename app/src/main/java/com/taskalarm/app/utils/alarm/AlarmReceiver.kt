package com.taskalarm.app.utils.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import androidx.core.content.ContextCompat
import com.taskalarm.app.data.local.AlarmEntity
import com.taskalarm.app.data.local.DatabaseProvider
import com.taskalarm.app.data.remote.SupabaseAlarmDataSource
import com.taskalarm.app.data.repository.AlarmRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

// BroadcastReceiver to handle alarm triggers from AlarmManager
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        val taskType = intent.getStringExtra("task_type")
        val repeatDaily = intent.getBooleanExtra("repeat_daily", false)
        val alarmId = intent.getIntExtra("alarm_id", -1)
        val hour = intent.getIntExtra("hour", 0)
        val minute = intent.getIntExtra("minute", 0)

        // Wake CPU to ensure alarm fires even if device is sleeping
        val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "TaskAlarm:AlarmReceiver"
        ).apply {
            setReferenceCounted(false)
            acquire(60_000L)
        }

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val scheduler = AlarmScheduler(appContext)

                // Reschedule for next day if alarm repeats daily
                if (repeatDaily && alarmId != -1) {
                    val entity = AlarmEntity(
                        id = alarmId,
                        hour = hour,
                        minute = minute,
                        enabled = true,
                        repeatDaily = true,
                        taskType = taskType ?: "SHAKE"
                    )
                    scheduler.scheduleAlarm(entity)
                } else if (!repeatDaily && alarmId != -1) {
                    // Disable one-time alarm
                    try {
                        val db = DatabaseProvider.provideDatabase(appContext)
                        val repository = AlarmRepository(db.alarmDao(), SupabaseAlarmDataSource())
                        repository.disableOneTimeAlarmAfterFire(alarmId, scheduler)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                // Start alarm ringing foreground service
                startAlarmRinging(appContext, taskType, alarmId, repeatDaily)
            } finally {
                if (wakeLock.isHeld) {
                    wakeLock.release()
                }
                pendingResult.finish()
            }
        }
    }

    // Helper method to start Foreground AlarmService
    private fun startAlarmRinging(
        context: Context,
        taskType: String?,
        alarmId: Int,
        repeatDaily: Boolean
    ) {
        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            putExtra("task_type", taskType)
            putExtra("alarm_id", alarmId)
            putExtra("repeat_daily", repeatDaily)
        }

        try {
            ContextCompat.startForegroundService(context, serviceIntent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
