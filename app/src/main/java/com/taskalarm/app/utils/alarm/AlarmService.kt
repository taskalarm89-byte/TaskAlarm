package com.taskalarm.app.utils.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.taskalarm.app.R

class AlarmService : Service() {

    private var mediaPlayer: MediaPlayer? = null

    private var vibrator: Vibrator? = null

    override fun onCreate() {
        super.onCreate()

        createNotificationChannel()

        startForeground(
            1,
            createNotification()
        )

        startAlarmSound()

        startVibration()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()

        stopAlarm()
    }

    override fun onBind(
        intent: Intent?
    ): IBinder? = null

    private fun startAlarmSound() {

        mediaPlayer = MediaPlayer.create(
            this,
            Settings.System.DEFAULT_ALARM_ALERT_URI
        )

        mediaPlayer?.apply {

            isLooping = true

            start()
        }
    }

    private fun startVibration() {

        vibrator =
            getSystemService(
                VIBRATOR_SERVICE
            ) as Vibrator

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            vibrator?.vibrate(
                VibrationEffect.createWaveform(
                    longArrayOf(0, 1000, 1000),
                    0
                )
            )

        } else {

            vibrator?.vibrate(
                longArrayOf(0, 1000, 1000),
                0
            )
        }
    }

    private fun stopAlarm() {

        mediaPlayer?.stop()

        mediaPlayer?.release()

        mediaPlayer = null

        vibrator?.cancel()
    }

    private fun createNotification(): Notification {

        return NotificationCompat.Builder(
            this,
            "alarm_channel"
        )
            .setContentTitle("TaskAlarm")
            .setContentText("Alarm is ringing")
            .setSmallIcon(R.mipmap.ic_launcher)
            .build()
    }

    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                "alarm_channel",
                "Alarm Service",
                NotificationManager.IMPORTANCE_HIGH
            )

            val manager =
                getSystemService(
                    NotificationManager::class.java
                )

            manager.createNotificationChannel(
                channel
            )
        }
    }
}