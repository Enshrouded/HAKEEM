package com.healthauto.triage

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector

// ── Urgency classification ───────────────────────────────────────────────────

enum class UrgencyLevel(val label: String, val emoji: String) {
    SELF_CARE("Self-care at home", "🟢"),
    SEE_DOCTOR("See a doctor soon", "🟡"),
    EMERGENCY("Seek emergency care", "🔴")
}

// ── Symptom category ─────────────────────────────────────────────────────────

data class SymptomCategory(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val description: String
)

val symptomCategories = listOf(
    SymptomCategory("chest_pain",   "Chest Pain",        Icons.Rounded.Favorite,       "Pain, pressure, or tightness in chest"),
    SymptomCategory("headache",     "Headache",          Icons.Rounded.Psychology,      "Head pain, migraine, or pressure"),
    SymptomCategory("fever",        "Fever",             Icons.Rounded.Thermostat,      "High temperature, chills, sweating"),
    SymptomCategory("breathing",    "Breathing Issues",  Icons.Rounded.Air,             "Shortness of breath, wheezing, cough"),
    SymptomCategory("abdominal",    "Abdominal Pain",    Icons.Rounded.LocalHospital,   "Stomach pain, nausea, vomiting"),
    SymptomCategory("dizziness",    "Dizziness",         Icons.Rounded.RotateRight,     "Lightheadedness, vertigo, fainting"),
    SymptomCategory("skin_rash",    "Skin Rash",         Icons.Rounded.Healing,         "Rash, hives, itching, skin redness"),
    SymptomCategory("fatigue",      "Fatigue",           Icons.Rounded.BatteryAlert,    "Persistent tiredness, low energy, weakness"),
)

// ── Triage question tree ─────────────────────────────────────────────────────

data class TriageQuestion(
    val id: String,
    val questionText: String,
    val options: List<TriageOption>
)

data class TriageOption(
    val label: String,
    val urgencyDelta: Int,       // positive = more urgent, negative = less urgent
    val nextQuestionId: String?  // null = end of tree
)

// ── Triage result ────────────────────────────────────────────────────────────

data class TriageResult(
    val symptomName: String,
    val urgency: UrgencyLevel,
    val recommendation: String,
    val answers: List<String>,
    val disclaimer: String = "⚠️ This is not a medical diagnosis. Always consult a qualified healthcare professional for medical advice."
)

// ── Triage state for UI ──────────────────────────────────────────────────────

sealed class TriageState {
    data object SelectSymptom : TriageState()
    data class Questioning(
        val symptomId: String,
        val currentQuestion: TriageQuestion,
        val answeredQuestions: List<String>,
        val cumulativeScore: Int
    ) : TriageState()
    data class Result(val result: TriageResult) : TriageState()
}
