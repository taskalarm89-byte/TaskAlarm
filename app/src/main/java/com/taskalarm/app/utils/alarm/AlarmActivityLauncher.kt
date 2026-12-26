package com.taskalarm.app.utils.alarm

import android.content.Context
import android.content.Intent
import com.taskalarm.app.MainActivity

// Helper object to launch MainActivity when an alarm fires
object AlarmActivityLauncher {

    // Launch MainActivity with alarm intent extras
    fun launch(
        context: Context,
        taskType: String?,
        alarmId: Int = -1,
        repeatDaily: Boolean = true
    ) {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            putExtra("open_alarm_screen", true)
            putExtra("task_type", taskType)
            putExtra("alarm_id", alarmId)
            putExtra("repeat_daily", repeatDaily)
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
        }
        context.startActivity(launchIntent)
    }
}
