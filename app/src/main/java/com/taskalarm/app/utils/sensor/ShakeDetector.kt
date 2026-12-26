package com.taskalarm.app.utils.sensor

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import kotlin.math.sqrt

// Sensor event listener for detecting device shake gestures
class ShakeDetector(
    private val onShake: () -> Unit
) : SensorEventListener {

    private var lastShakeTime = 0L

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        // Read acceleration along X, Y, and Z axes
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        // Calculate total g-force acceleration
        val accelerationSum = (x * x) + (y * y) + (z * z)
        val acceleration = sqrt(accelerationSum.toDouble()).toFloat()

        // Trigger shake callback if acceleration exceeds threshold (10.5 m/s^2)
        if (acceleration > 10.5f) {
            val currentTime = System.currentTimeMillis()

            // Prevent multiple rapid triggers within 800 milliseconds
            if (currentTime - lastShakeTime > 800) {
                lastShakeTime = currentTime
                onShake()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not used
    }
}
