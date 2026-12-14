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

class MainActivity : ComponentActivity() {

    private var openAlarmRequest by mutableIntStateOf(0)
    private var triggeringAlarmId by mutableIntStateOf(-1)
    private var triggeringRepeatDaily by mutableStateOf(true)

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { }

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        handleAlarmIntent(intent)

        val openingFromAlarm = intent.getBooleanExtra("open_alarm_screen", false)
        if (!openingFromAlarm) {
            lifecycleScope.launch(Dispatchers.IO) {
                AlarmScheduler(applicationContext).rescheduleAllEnabledAlarms()
            }
        }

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

        val initialOpenAlarm = openingFromAlarm

        setContent {

            TaskAlarmTheme {

                TaskAlarmNavGraph(
                    initialOpenAlarm = initialOpenAlarm,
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

    private fun handleAlarmIntent(intent: Intent?) {
        if (intent?.getBooleanExtra("open_alarm_screen", false) == true) {
            openAlarmRequest++
            triggeringAlarmId = intent.getIntExtra("alarm_id", -1)
            triggeringRepeatDaily = intent.getBooleanExtra("repeat_daily", true)
        }
    }

}