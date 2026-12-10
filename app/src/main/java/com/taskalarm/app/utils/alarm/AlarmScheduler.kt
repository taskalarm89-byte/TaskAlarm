package com.taskalarm.app.utils.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.taskalarm.app.data.local.AlarmEntity
import java.util.Calendar
import kotlin.jvm.java

class AlarmScheduler(
    private val context: Context
) {

    private val alarmManager =
        context.getSystemService(
            AlarmManager::class.java
        )

    fun scheduleAlarm(
        alarm: AlarmEntity
    ) {

        val intent = Intent(
            context,
            AlarmReceiver::class.java
        ).apply {

            putExtra("alarm_id", alarm.id)

            putExtra(
                "task_type",
                alarm.taskType
            )
            
            putExtra("repeat_daily", alarm.repeatDaily)
            putExtra("hour", alarm.hour)
            putExtra("minute", alarm.minute)
        }

        val pendingIntent =
            PendingIntent.getBroadcast(
                context,
                alarm.id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        val calendar =
            Calendar.getInstance().apply {

                set(Calendar.HOUR_OF_DAY, alarm.hour)

                set(Calendar.MINUTE, alarm.minute)

                set(Calendar.SECOND, 0)
                
                set(Calendar.MILLISECOND, 0)
            }
            
        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        try {

            val canScheduleExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }
            if (canScheduleExact) {

                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )

            } else {

                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }

        } catch (e: SecurityException) {

            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    fun cancelAlarm(
        alarm: AlarmEntity
    ) {

        val intent = Intent(
            context,
            AlarmReceiver::class.java
        )

        val pendingIntent =
            PendingIntent.getBroadcast(
                context,
                alarm.id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        alarmManager.cancel(pendingIntent)
    }
}