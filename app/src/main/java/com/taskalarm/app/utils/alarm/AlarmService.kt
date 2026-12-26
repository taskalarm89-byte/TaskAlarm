package com.taskalarm.app.utils.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.taskalarm.app.MainActivity
import com.taskalarm.app.R
import com.taskalarm.app.data.local.DatabaseProvider
import com.taskalarm.app.data.remote.SupabaseAlarmDataSource
import com.taskalarm.app.data.repository.AlarmRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

// Foreground Service that plays alarm sound and vibrates until task is completed
class AlarmService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForegroundWithType(createNotification(null, -1, true))
        startAlarmSound()
        startVibration()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val taskType = intent?.getStringExtra("task_type")
        val alarmId = intent?.getIntExtra("alarm_id", -1) ?: -1
        val repeatDaily = intent?.getBooleanExtra("repeat_daily", true) ?: true

        if (!repeatDaily && alarmId != -1) {
            serviceScope.launch {
                val db = DatabaseProvider.provideDatabase(applicationContext)
                val repository = AlarmRepository(db.alarmDao(), SupabaseAlarmDataSource())
                val scheduler = AlarmScheduler(applicationContext)
                repository.disableOneTimeAlarmAfterFire(alarmId, scheduler)
            }
        }

        val notification = createNotification(taskType, alarmId, repeatDaily)
        val notificationManager = getSystemService(NotificationManager::class.java)
        startForegroundWithType(notification)
        notificationManager.notify(1, notification)

        AlarmActivityLauncher.launch(this, taskType, alarmId, repeatDaily)
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAlarm()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // Play default system alarm sound on loop
    private fun startAlarmSound() {
        try {
            mediaPlayer = MediaPlayer.create(this, Settings.System.DEFAULT_ALARM_ALERT_URI)
            mediaPlayer?.isLooping = true
            mediaPlayer?.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Start pattern vibration
    private fun startVibration() {
        vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(
                VibrationEffect.createWaveform(longArrayOf(0, 1000, 1000), 0)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(longArrayOf(0, 1000, 1000), 0)
        }
    }

    // Stop media player sound and cancel vibration
    private fun stopAlarm() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        vibrator?.cancel()
    }

    // Create high-priority full-screen alarm notification
    private fun createNotification(
        taskType: String?,
        alarmId: Int,
        repeatDaily: Boolean
    ): Notification {
        val alarmIntent = Intent(this, MainActivity::class.java).apply {
            putExtra("open_alarm_screen", true)
            putExtra("task_type", taskType)
            putExtra("alarm_id", alarmId)
            putExtra("repeat_daily", repeatDaily)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            1001,
            alarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, "alarm_channel")
            .setContentTitle("TaskAlarm")
            .setContentText("Alarm is ringing! Tap to complete the task.")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(pendingIntent)
            .setAutoCancel(false)
            .setOngoing(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

        if (canUseFullScreenIntent()) {
            builder.setFullScreenIntent(pendingIntent, true)
        }

        return builder.build()
    }

    // Helper method to start foreground service with appropriate flags
    private fun startForegroundWithType(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                1,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            @Suppress("DEPRECATION")
            startForeground(1, notification)
        }
    }

    // Create notification channel for alarm service on Android 8+
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "alarm_channel",
                "Alarm Service",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setBypassDnd(true)
                description = "Alarm notifications"
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    // Check full screen intent permission on Android 14+
    private fun canUseFullScreenIntent(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return true
        }
        val manager = getSystemService(NotificationManager::class.java)
        return manager.canUseFullScreenIntent()
    }
}
