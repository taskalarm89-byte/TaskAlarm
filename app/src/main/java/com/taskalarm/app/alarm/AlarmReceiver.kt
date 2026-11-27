package com.taskalarm.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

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
    }
}