package com.taskalarm.app

import android.Manifest
import android.app.KeyguardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.taskalarm.app.navigation.TaskAlarmNavGraph
import com.taskalarm.app.ui.theme.TaskAlarmTheme
import com.taskalarm.app.utils.alarm.AlarmScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Main activity of the TaskAlarm application
class MainActivity : ComponentActivity() {

    // Simple state variables to track alarm intent actions
    private var openAlarmRequest by mutableIntStateOf(0)
    private var triggeringAlarmId by mutableIntStateOf(-1)
    private var triggeringRepeatDaily by mutableStateOf(true)

    // Launcher to ask for notification permission on Android 13+
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ask for notification permission if running on Android 13 (Tiramisu) or higher
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionCheck = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // Process any alarm extras from launch intent
        handleAlarmIntent(intent)

        // Reschedule alarms when app opens normally (not from alarm trigger)
        val openingFromAlarm = intent.getBooleanExtra("open_alarm_screen", false)
        if (!openingFromAlarm) {
            lifecycleScope.launch(Dispatchers.IO) {
                val scheduler = AlarmScheduler(applicationContext)
                scheduler.rescheduleAllEnabledAlarms()
            }
        }

        // Show activity over lockscreen if alarm is ringing
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        enableEdgeToEdge()

        // Set Jetpack Compose UI content
        setContent {
            TaskAlarmTheme {
                TaskAlarmNavGraph(
                    initialOpenAlarm = openingFromAlarm,
                    openAlarmRequest = openAlarmRequest,
                    triggeringAlarmId = triggeringAlarmId,
                    triggeringRepeatDaily = triggeringRepeatDaily
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAlarmIntent(intent)
    }

    // Helper function to read alarm details from intent
    private fun handleAlarmIntent(intent: Intent?) {
        if (intent != null && intent.getBooleanExtra("open_alarm_screen", false)) {
            openAlarmRequest++
            triggeringAlarmId = intent.getIntExtra("alarm_id", -1)
            triggeringRepeatDaily = intent.getBooleanExtra("repeat_daily", true)
        }
    }
}
