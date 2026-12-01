package com.taskalarm.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.taskalarm.app.navigation.TaskAlarmNavGraph
import com.taskalarm.app.ui.theme.TaskAlarmTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val openAlarmScreen =
            intent.getBooleanExtra(
                "open_alarm_screen",
                false
            )

        setContent {

            TaskAlarmTheme {

                TaskAlarmNavGraph(
                    openAlarmScreen =
                        openAlarmScreen
                )
            }
        }
    }
}