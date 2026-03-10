package com.healthauto.model

import java.time.LocalTime
import java.time.format.DateTimeFormatter

// ── Vitals snapshot ──────────────────────────────────────────────────────────

data class Vitals(
    val heartRate: Int,           // bpm
    val spO2: Int,                // %
    val bloodPressure: String,    // e.g. "120/80"
    val tempCelsius: Float,       // °C
    val respiratoryRate: Int,     // breaths/min
    val timestamp: String
) {
    companion object {
        fun empty() = Vitals(
            heartRate       = 72,
            spO2            = 98,
            bloodPressure   = "120/80",
            tempCelsius     = 36.6f,
            respiratoryRate = 16,
            timestamp       = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        )

        /** Generate a plausible simulated reading (replace with real sensors) */
        fun simulated() = Vitals(
            heartRate       = (60..100).random(),
            spO2            = (95..100).random(),
            bloodPressure   = "${(110..130).random()}/${(70..85).random()}",
            tempCelsius     = (365..374).random() / 10f,
            respiratoryRate = (14..20).random(),
            timestamp       = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        )
    }
}

// ── AI analysis result ───────────────────────────────────────────────────────

data class AIHealthResult(
    val summary: String,
    val alertLevel: com.healthauto.screen.AlertLevel
)

// ── Medication ───────────────────────────────────────────────────────────────

data class Medication(
    val id: Int = 0,
    val name: String,
    val dosage: String,
    val frequency: String,       // e.g. "Twice daily"
    val nextDoseTime: String,    // e.g. "14:00"
    val notes: String = ""
)
