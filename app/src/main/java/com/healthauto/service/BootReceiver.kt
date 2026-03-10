package com.healthauto.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * BootReceiver
 *
 * Restarts the health monitor service after device reboot.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Android 14+: Foreground service type="health" crashes if we start it
            // without holding the required health/activity permissions.
            val hasPermission = android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q ||
                androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.ACTIVITY_RECOGNITION
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                HealthMonitorService.start(context)
            }
        }
    }
}
