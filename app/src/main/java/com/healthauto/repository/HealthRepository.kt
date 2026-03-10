package com.healthauto.repository

import android.content.Context
import com.healthauto.model.Vitals
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * HealthRepository
 *
 * Aggregates vitals from Health Connect and BLE wearables.
 * Currently returns simulated data — see README for how to wire up real sensors.
 */
class HealthRepository(private val context: Context) {

    /**
     * Returns a cold Flow that emits a new [Vitals] snapshot every 5 seconds.
     * In production replace the simulated data with Health Connect / BLE reads.
     */
    fun vitalsFlow(): Flow<Vitals> = flow {
        while (true) {
            emit(Vitals.simulated())
            delay(5_000L)
        }
    }

    // ── Health Connect integration (uncomment when ready) ────────────────────
    //
    // private val healthConnectClient by lazy {
    //     HealthConnectClient.getOrCreate(context)
    // }
    //
    // suspend fun readHeartRate(): Int? {
    //     val end   = Instant.now()
    //     val start = end.minusSeconds(300)
    //     val request = ReadRecordsRequest(
    //         recordType      = HeartRateRecord::class,
    //         timeRangeFilter = TimeRangeFilter.between(start, end)
    //     )
    //     return healthConnectClient.readRecords(request)
    //         .records.lastOrNull()?.samples?.lastOrNull()?.beatsPerMinute?.toInt()
    // }
}
