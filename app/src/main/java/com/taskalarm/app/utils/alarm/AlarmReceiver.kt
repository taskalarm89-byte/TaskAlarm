package com.taskalarm.app.utils.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.taskalarm.app.MainActivity

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        val taskType =
            intent.getStringExtra("task_type")

        Toast.makeText(
            context,
            "Alarm Ringing: $taskType",
            Toast.LENGTH_LONG
        ).show()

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