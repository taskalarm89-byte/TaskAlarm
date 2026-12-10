package com.taskalarm.app.utils.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.taskalarm.app.MainActivity

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        val taskType =
            intent.getStringExtra("task_type")
            
        val repeatDaily = intent.getBooleanExtra("repeat_daily", false)
        val alarmId = intent.getIntExtra("alarm_id", -1)
        val hour = intent.getIntExtra("hour", 0)
        val minute = intent.getIntExtra("minute", 0)
        
        if (repeatDaily && alarmId != -1) {
            val calendar = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, hour)
                set(java.util.Calendar.MINUTE, minute)
                set(java.util.Calendar.SECOND, 0)
                set(java.util.Calendar.MILLISECOND, 0)
                add(java.util.Calendar.DAY_OF_YEAR, 1)
            }
            
            val alarmManager = context.getSystemService(android.app.AlarmManager::class.java)
            val pendingIntent = android.app.PendingIntent.getBroadcast(
                context, alarmId, intent, 
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            
            val canScheduleExact = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }
            
            try {
                if (canScheduleExact) {
                    alarmManager.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
                } else {
                    alarmManager.set(android.app.AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
                }
            } catch (e: SecurityException) {
                alarmManager.set(android.app.AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            }
        }

        val serviceIntent = Intent(
            context,
            AlarmService::class.java
        )

        ContextCompat.startForegroundService(
            context,
            serviceIntent
        )

        val alarmIntent = Intent(
            context,
            MainActivity::class.java
        ).apply {

            putExtra(
                "open_alarm_screen",
                true
            )

            putExtra(
                "task_type",
                taskType
            )

            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
            )
        }

        context.startActivity(alarmIntent)
    }
}