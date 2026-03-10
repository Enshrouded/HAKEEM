package com.healthauto.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.healthauto.model.Vitals
import com.healthauto.repository.AIHealthRepository
import com.healthauto.repository.HealthRepository
import com.healthauto.screen.AlertLevel
import kotlinx.coroutines.*

/**
 * HealthMonitorService
 *
 * A foreground service that runs continuously in the background — even when the
 * Android Auto head unit is showing a map or music app. It:
 *
 *  1. Streams vitals every 5 seconds from [HealthRepository]
 *  2. Calls the AI for analysis when values are abnormal
 *  3. Posts a persistent notification with the current health status
 *  4. Triggers emergency alerts if critical values are detected
 *
 * Declared in AndroidManifest.xml with:
 *   android:foregroundServiceType="health"
 * (requires android.permission.FOREGROUND_SERVICE_HEALTH on API 34+)
 */
class HealthMonitorService : Service() {

    private val scope      = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val healthRepo by lazy { HealthRepository(this) }
    private val aiRepo     = AIHealthRepository()

    companion object {
        private const val NOTIFICATION_ID      = 1001
        private const val CHANNEL_ID           = "health_monitor_channel"
        private const val CHANNEL_NAME         = "Health Monitor"

        fun start(context: Context) {
            context.startForegroundService(
                Intent(context, HealthMonitorService::class.java)
            )
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, HealthMonitorService::class.java))
        }
    }

    // ─────────────────────────────────────────────────────────────────────────

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification("Starting health monitor…"))
        beginMonitoring()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int =
        START_STICKY   // Restart automatically if killed by the system

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Monitoring loop
    // ─────────────────────────────────────────────────────────────────────────

    private fun beginMonitoring() {
        scope.launch {
            healthRepo.vitalsFlow().collect { vitals ->
                val result = evaluateVitals(vitals)
                updateNotification(vitals, result.summary)

                if (result.alertLevel == AlertLevel.CRITICAL) {
                    triggerCriticalAlert(vitals, result.summary)
                }
            }
        }
    }

    private suspend fun evaluateVitals(vitals: Vitals) =
        if (vitals.heartRate > 100 || vitals.heartRate < 50 || vitals.spO2 < 94) {
            aiRepo.analyzeVitals(vitals)
        } else {
            com.healthauto.model.AIHealthResult(
                summary    = "❤️ ${vitals.heartRate} bpm  💧 ${vitals.spO2}%  All normal",
                alertLevel = AlertLevel.NORMAL
            )
        }

    // ─────────────────────────────────────────────────────────────────────────
    // Notifications
    // ─────────────────────────────────────────────────────────────────────────

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_LOW   // LOW = no sound, stays in status bar
        ).apply {
            description = "Continuous health monitoring while driving"
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification(text: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_compass) // Replace with your health icon
            .setContentTitle("Health Assistant Active")
            .setContentText(text)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

    private fun updateNotification(vitals: Vitals, summary: String) {
        val text = "HR: ${vitals.heartRate}bpm · SpO₂: ${vitals.spO2}% · $summary"
        val notifManager = getSystemService(NotificationManager::class.java)
        notifManager.notify(NOTIFICATION_ID, buildNotification(text))
    }

    private fun triggerCriticalAlert(vitals: Vitals, reason: String) {
        // Post a high-priority notification
        val alertNotif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("🚨 Health Alert")
            .setContentText(reason)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .build()

        getSystemService(NotificationManager::class.java).notify(1002, alertNotif)

        // In production: also push this alert to the Auto head unit via
        // CarContext.getCarService(AppNotificationManager::class.java)
    }
}
