package com.taskalarm.app.utils.alarm

import android.app.Activity
import android.app.AlarmManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast

// Helper object for managing exact alarm & battery optimization permissions
object ExactAlarmPermissionHelper {

    // Check if exact alarm permission is required (Android 12+)
    fun isPermissionRequired(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    }

    // Check if app can schedule exact alarms
    fun canScheduleExactAlarms(context: Context): Boolean {
        if (!isPermissionRequired()) return true
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        return alarmManager.canScheduleExactAlarms()
    }

    // Open exact alarm settings page
    fun openAlarmsAndRemindersSettings(context: Context): Boolean {
        if (!isPermissionRequired()) {
            Toast.makeText(
                context,
                "Alarms & reminders permission is only required on Android 12 and above.",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }

        val packageUri = Uri.parse("package:${context.packageName}")
        val launchContext = context.findActivity() ?: context

        val intents = listOf(
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = packageUri
            },
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = packageUri
            }
        )

        for (intent in intents) {
            try {
                if (intent.resolveActivity(launchContext.packageManager) == null) continue
                if (launchContext !is Activity) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                launchContext.startActivity(intent)
                return true
            } catch (_: Exception) {
            }
        }

        Toast.makeText(
            context,
            "Open Settings → Apps → TaskAlarm → Alarms and reminders, then turn Allow permission ON.",
            Toast.LENGTH_LONG
        ).show()
        return false
    }

    // Open battery optimization settings page
    fun openBatteryOptimizationSettings(context: Context): Boolean {
        val packageUri = Uri.parse("package:${context.packageName}")
        val launchContext = context.findActivity() ?: context

        val intents = listOf(
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = packageUri
            },
            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = packageUri
            }
        )

        for (intent in intents) {
            try {
                if (intent.resolveActivity(launchContext.packageManager) == null) continue
                if (launchContext !is Activity) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                launchContext.startActivity(intent)
                return true
            } catch (_: Exception) {
            }
        }

        Toast.makeText(
            context,
            "Open Settings → Apps → TaskAlarm → Battery, and set to Unrestricted.",
            Toast.LENGTH_LONG
        ).show()
        return false
    }

    // Extension method to extract Activity from Context
    private fun Context.findActivity(): Activity? {
        var current: Context? = this
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return null
    }
}
