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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.taskalarm.app.data.local.DatabaseProvider
import com.taskalarm.app.data.remote.SupabaseAlarmDataSource
import com.taskalarm.app.data.repository.AlarmRepository
import com.taskalarm.app.utils.alarm.AlarmScheduler
import com.taskalarm.app.utils.alarm.AlarmService
import com.taskalarm.app.utils.sensor.ShakeDetector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AlarmTaskScreen(
    alarmId: Int = -1,
    repeatDaily: Boolean = true,
    onCompleted: () -> Unit
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val viewModel: AlarmTaskViewModel =
        viewModel()

    val state by viewModel.state
        .collectAsState()

    LaunchedEffect(alarmId, repeatDaily) {
        if (!repeatDaily && alarmId != -1) {
            withContext(Dispatchers.IO) {
                val db = DatabaseProvider.provideDatabase(context)
                val repository = AlarmRepository(
                    db.alarmDao(),
                    SupabaseAlarmDataSource()
                )
                repository.disableOneTimeAlarmAfterFire(
                    alarmId,
                    AlarmScheduler(context)
                )
            }
        }
    }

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
                        stopAlarmRinging(
                            context = context,
                            scope = scope,
                            alarmId = alarmId,
                            repeatDaily = repeatDaily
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

        onFakeProgress = {
            viewModel.completeTask()
            stopAlarmRinging(
                context = context,
                scope = scope,
                alarmId = alarmId,
                repeatDaily = repeatDaily
            )
        },

        onGoHome = onCompleted
    )
}

private fun stopAlarmRinging(
    context: Context,
    scope: CoroutineScope,
    alarmId: Int,
    repeatDaily: Boolean
) {
    context.stopService(
        Intent(context, AlarmService::class.java)
    )

    if (!repeatDaily && alarmId != -1) {
        scope.launch(Dispatchers.IO) {
            val db = DatabaseProvider.provideDatabase(context)
            val repository = AlarmRepository(
                db.alarmDao(),
                SupabaseAlarmDataSource()
            )
            repository.disableOneTimeAlarmAfterFire(
                alarmId,
                AlarmScheduler(context)
            )
        }
    }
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
