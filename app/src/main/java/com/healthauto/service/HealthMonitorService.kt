package com.healthauto.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.healthauto.model.Vitals
import com.healthauto.model.AIHealthResult
import com.healthauto.repository.AIHealthRepository
import com.healthauto.repository.HealthRepository
import com.healthauto.screen.AlertLevel
import com.healthauto.tracking.SmartStepTracker
import kotlinx.coroutines.*

/**
 * HealthMonitorService
 *
 * A foreground service that runs in the background and:
 *  1. Streams vitals every 5 seconds
 *  2. Posts a persistent notification with current health status
 *  3. Triggers a high-priority notification on critical readings
 */
class HealthMonitorService : Service() {

    private val scope      = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val healthRepo by lazy { HealthRepository(this) }
    private val aiRepo     = AIHealthRepository()
    private val stepTracker by lazy { SmartStepTracker.getInstance(this) }

    companion object {
        private const val NOTIFICATION_ID  = 1001
        private const val CHANNEL_ID       = "health_monitor_channel"
        private const val CHANNEL_NAME     = "Health Monitor"

        fun start(context: Context) {
            context.startForegroundService(Intent(context, HealthMonitorService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, HealthMonitorService::class.java))
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        // Android 14+ requires the foreground service type to be passed explicitly
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                buildNotification("Starting health monitor…"),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH
            )
        } else {
            startForeground(NOTIFICATION_ID, buildNotification("Starting health monitor…"))
        }
        stepTracker.startTracking()
        beginMonitoring()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stepTracker.stopTracking()
        scope.cancel()
        super.onDestroy()
    }

    private fun beginMonitoring() {
        scope.launch {
            healthRepo.vitalsFlow().collect { vitals ->
                val result = evaluateVitals(vitals)
                updateNotification(vitals, result.summary)
                if (result.alertLevel == AlertLevel.CRITICAL) {
                    triggerCriticalAlert(result.summary)
                }
            }
        }
    }

    private suspend fun evaluateVitals(vitals: Vitals): AIHealthResult =
        if (vitals.heartRate > 100 || vitals.heartRate < 50 || vitals.spO2 < 94) {
            try {
                aiRepo.analyzeVitals(vitals)
            } catch (e: Exception) {
                AIHealthResult(
                    summary = "❤️ ${vitals.heartRate} bpm  💧 ${vitals.spO2}% — Abnormal reading",
                    alertLevel = AlertLevel.CAUTION
                )
            }
        } else {
            AIHealthResult(
                summary = "❤️ ${vitals.heartRate} bpm  💧 ${vitals.spO2}%  All normal",
                alertLevel = AlertLevel.NORMAL
            )
        }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_LOW
        ).apply { description = "Continuous health monitoring" }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification(text: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle("Health Assistant Active")
            .setContentText(text)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

    private fun updateNotification(vitals: Vitals, summary: String) {
        val text = "HR: ${vitals.heartRate}bpm · SpO₂: ${vitals.spO2}% · $summary"
        getSystemService(NotificationManager::class.java)
            .notify(NOTIFICATION_ID, buildNotification(text))
    }

    private fun triggerCriticalAlert(reason: String) {
        val alertNotif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("🚨 Health Alert")
            .setContentText(reason)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .build()
        getSystemService(NotificationManager::class.java).notify(1002, alertNotif)
    }
}
