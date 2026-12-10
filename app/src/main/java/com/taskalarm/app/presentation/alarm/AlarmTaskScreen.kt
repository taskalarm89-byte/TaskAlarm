package com.taskalarm.app.presentation.alarm

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.taskalarm.app.utils.alarm.AlarmService
import com.taskalarm.app.utils.sensor.ShakeDetector

@Composable
fun AlarmTaskScreen(
    onCompleted: () -> Unit
) {

    val context = LocalContext.current

    val viewModel: AlarmTaskViewModel =
        viewModel()

    val state by viewModel.state
        .collectAsState()

    val sensorManager =
        context.getSystemService(
            Context.SENSOR_SERVICE
        ) as SensorManager

    val accelerometer =
        sensorManager.getDefaultSensor(
            Sensor.TYPE_ACCELEROMETER
        )

    val vibrator =
        context.getSystemService(
            Context.VIBRATOR_SERVICE
        ) as Vibrator

    DisposableEffect(Unit) {

        val shakeDetector =
            ShakeDetector {

                if (!state.completed) {

                    vibrate(vibrator)

                    val updatedProgress =
                        state.progress + 0.2f

                    viewModel.onShakeDetected()

                    if (updatedProgress >= 1f) {

                        context.stopService(
                            Intent(
                                context,
                                AlarmService::class.java
                            )
                        )
                    }
                }
            }

        sensorManager.registerListener(
            shakeDetector,
            accelerometer,
            SensorManager.SENSOR_DELAY_NORMAL
        )

        onDispose {

            sensorManager.unregisterListener(
                shakeDetector
            )
        }
    }

    AlarmTaskContent(
        state = state,

        onFakeProgress = {},
        
        onGoHome = onCompleted
    )
}

private fun vibrate(
    vibrator: Vibrator
) {

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

        vibrator.vibrate(
            VibrationEffect.createOneShot(
                200,
                VibrationEffect.DEFAULT_AMPLITUDE
            )
        )

    } else {

        vibrator.vibrate(200)
    }
}