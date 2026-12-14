package com.taskalarm.app.utils.sensor

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import kotlin.math.sqrt

class ShakeDetector(
    private val onShake: () -> Unit
) : SensorEventListener {

    private var lastShakeTime = 0L

    override fun onSensorChanged(
        event: SensorEvent?
    ) {

        event ?: return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val acceleration =
            sqrt(
                (x * x + y * y + z * z).toDouble()
            ).toFloat()

        if (acceleration > 10.5f) {

            val currentTime =
                System.currentTimeMillis()

            if (
                currentTime - lastShakeTime > 800
            ) {

                lastShakeTime = currentTime

                onShake()
            }
        }
    }

    override fun onAccuracyChanged(
        sensor: Sensor?,
        accuracy: Int
    ) = Unit
}