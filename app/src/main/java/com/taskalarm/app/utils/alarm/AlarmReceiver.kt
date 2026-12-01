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