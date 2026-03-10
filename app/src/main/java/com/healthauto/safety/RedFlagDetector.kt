package com.healthauto.safety

import com.healthauto.model.Vitals

/**
 * RedFlagDetector
 *
 * A pure-Kotlin safety layer that scans user text and vitals for
 * dangerous patterns BEFORE any AI call is made. This ensures
 * critical symptoms are caught instantly — no network required.
 *
 * v2.0 Changes:
 *   ✅ Added pregnancy red-flag phrases
 *   ✅ Added pediatric red-flag phrases
 *   ✅ Improved response formatting with numbered action steps
 *   ✅ Added severity tiers: CRITICAL vs URGENT
 *   ✅ Expanded cardiac, respiratory, and neurological coverage
 *
 * Red-flag phrases sourced from:
 *   - CDC "When to Seek Emergency Care" guidelines
 *   - WHO Emergency Triage Assessment protocols
 *   - AHA Heart Attack & Stroke Warning Signs
 */
object RedFlagDetector {

    // ── Red-flag phrases (lowercase) ─────────────────────────────────────────
    // Grouped by clinical category for maintainability

    private val cardiacFlags = listOf(
        "chest pain", "chest tightness", "chest pressure",
        "heart attack", "irregular heartbeat", "heart pounding",
        "crushing chest", "pain in left arm", "jaw pain with chest",
        "heart stopped", "no pulse", "cardiac arrest",
        "chest pain spreading", "squeezing in chest"
    )

    private val respiratoryFlags = listOf(
        "can't breathe", "cannot breathe", "difficulty breathing",
        "shortness of breath", "struggling to breathe", "choking",
        "turning blue", "lips turning blue", "gasping for air",
        "stopped breathing", "not breathing", "airways blocked",
        "severe asthma attack", "can't get air"
    )

    private val neurologicalFlags = listOf(
        "sudden numbness", "can't move", "cannot move",
        "sudden confusion", "trouble speaking", "slurred speech",
        "sudden severe headache", "worst headache", "vision loss",
        "sudden vision", "face drooping", "seizure", "convulsion",
        "loss of consciousness", "fainted", "passed out", "unresponsive",
        "paralyzed", "can't feel my", "sudden weakness one side",
        "stroke symptoms"
    )

    private val traumaFlags = listOf(
        "severe bleeding", "won't stop bleeding", "heavy bleeding",
        "broken bone", "deep wound", "head injury", "hit my head",
        "overdose", "poisoning", "swallowed poison", "allergic reaction",
        "anaphylaxis", "throat swelling", "swollen throat",
        "severe burn", "electrocution", "drowning", "near drowning",
        "gunshot", "stabbed", "severe fall"
    )

    private val pregnancyFlags = listOf(
        "severe cramping pregnant", "heavy bleeding pregnant",
        "bleeding during pregnancy", "water broke early",
        "premature labor", "preterm contractions",
        "no fetal movement", "baby not moving",
        "eclampsia", "preeclampsia severe",
        "pregnant severe headache", "pregnant swelling face"
    )

    private val pediatricFlags = listOf(
        "child not breathing", "baby not breathing",
        "baby turning blue", "child turning blue",
        "infant seizure", "child seizure",
        "child unresponsive", "baby unresponsive",
        "child swallowed", "baby choking",
        "infant high fever", "newborn fever"
    )

    private val emergencyFlags = listOf(
        "suicidal", "want to die", "kill myself", "self harm",
        "suicide", "ending my life", "don't want to live",
        "harming myself", "hurting myself", "want to end it"
    )

    private val allFlags: List<String> = buildList {
        addAll(cardiacFlags)
        addAll(respiratoryFlags)
        addAll(neurologicalFlags)
        addAll(traumaFlags)
        addAll(pregnancyFlags)
        addAll(pediatricFlags)
        addAll(emergencyFlags)
    }

    // ── Text scanning ────────────────────────────────────────────────────────

    /**
     * Scans user input text for known red-flag symptom phrases.
     * Returns a [RedFlagResult] indicating whether immediate action is needed.
     *
     * Priority order:
     *   1. Mental health crisis (highest)
     *   2. Pediatric emergency
     *   3. Pregnancy emergency
     *   4. All other medical emergencies
     */
    fun scanText(userText: String): RedFlagResult {
        val lower = userText.lowercase()

        // 1. Check for mental health crisis FIRST — highest priority
        val mentalHealthMatch = emergencyFlags.firstOrNull { lower.contains(it) }
        if (mentalHealthMatch != null) {
            return RedFlagResult(
                isRedFlag = true,
                matchedPhrase = mentalHealthMatch,
                reason = "Mental health crisis indicators detected.",
                action = RedFlagAction.ESCALATE_EMERGENCY,
                immediateResponse = buildString {
                    appendLine("🚨 If you or someone you know is in crisis:")
                    appendLine()
                    appendLine("1. Call emergency services (112) immediately")
                    appendLine("2. Vandrevala Foundation Helpline: 1860-2662-345 (India)")
                    appendLine("3. iCALL: 9152987821")
                    appendLine("4. Stay with someone you trust — do not be alone")
                    appendLine()
                    appendLine("You are not alone. Help is available right now.")
                    appendLine()
                    appendLine("⚠️ This app is NOT a substitute for professional crisis support.")
                }
            )
        }

        // 2. Check for pediatric emergencies
        val pediatricMatch = pediatricFlags.firstOrNull { lower.contains(it) }
        if (pediatricMatch != null) {
            return RedFlagResult(
                isRedFlag = true,
                matchedPhrase = pediatricMatch,
                reason = "Pediatric emergency indicators detected: \"$pediatricMatch\"",
                action = RedFlagAction.ESCALATE_EMERGENCY,
                immediateResponse = buildString {
                    appendLine("🚨 PEDIATRIC EMERGENCY: Your message mentions \"$pediatricMatch\".")
                    appendLine()
                    appendLine("1. Call emergency services (112) immediately")
                    appendLine("2. Do NOT wait for an AI response")
                    appendLine("3. Keep the child in a safe position")
                    appendLine("4. Do not leave the child unattended")
                    appendLine()
                    appendLine("⚠️ This app is NOT a substitute for emergency medical care for children.")
                }
            )
        }

        // 3. Check for pregnancy emergencies
        val pregnancyMatch = pregnancyFlags.firstOrNull { lower.contains(it) }
        if (pregnancyMatch != null) {
            return RedFlagResult(
                isRedFlag = true,
                matchedPhrase = pregnancyMatch,
                reason = "Pregnancy emergency indicators detected: \"$pregnancyMatch\"",
                action = RedFlagAction.ESCALATE_EMERGENCY,
                immediateResponse = buildString {
                    appendLine("🚨 PREGNANCY EMERGENCY: Your message mentions \"$pregnancyMatch\".")
                    appendLine()
                    appendLine("1. Call emergency services (112) immediately")
                    appendLine("2. Go to the nearest hospital with maternity services")
                    appendLine("3. Lie on your left side if possible while waiting")
                    appendLine("4. Do NOT take any medication without medical guidance")
                    appendLine()
                    appendLine("⚠️ This app is NOT a substitute for emergency obstetric care.")
                }
            )
        }

        // 4. Check all other red-flag phrases
        val match = allFlags.firstOrNull { lower.contains(it) }
        if (match != null) {
            val category = when (match) {
                in cardiacFlags -> "cardiac"
                in respiratoryFlags -> "respiratory"
                in neurologicalFlags -> "neurological"
                in traumaFlags -> "trauma/poisoning"
                else -> "emergency"
            }
            return RedFlagResult(
                isRedFlag = true,
                matchedPhrase = match,
                reason = "Potential $category emergency detected: \"$match\"",
                action = RedFlagAction.ESCALATE_EMERGENCY,
                immediateResponse = buildString {
                    appendLine("🚨 IMPORTANT: Your message mentions \"$match\".")
                    appendLine()
                    appendLine("This could indicate a medical emergency.")
                    appendLine("If you are experiencing this right now:")
                    appendLine()
                    appendLine("1. Call emergency services (112) immediately")
                    appendLine("2. Do NOT wait for an AI response")
                    appendLine("3. If possible, have someone stay with you")
                    appendLine()
                    appendLine("⚠️ This app is NOT a substitute for emergency medical care.")
                }
            )
        }

        return RedFlagResult.safe()
    }

    // ── Vitals scanning ──────────────────────────────────────────────────────

    /**
     * Checks if current vitals indicate a dangerous combination
     * that warrants an automatic safety prompt. Now includes
     * severity tiers (CRITICAL vs URGENT).
     */
    fun scanVitals(vitals: Vitals): RedFlagResult {
        // Parse systolic BP
        val systolic = vitals.bloodPressure.split("/").firstOrNull()?.toIntOrNull()
        val diastolic = vitals.bloodPressure.split("/").getOrNull(1)?.toIntOrNull()

        return when {
            // ── CRITICAL tier: immediate life-threatening ────────────────

            // Cardiac arrest risk: very high HR + very low oxygen
            vitals.heartRate > 150 && vitals.spO2 < 88 -> RedFlagResult(
                isRedFlag = true,
                matchedPhrase = "HR=${vitals.heartRate}, SpO₂=${vitals.spO2}%",
                reason = "Critical: Dangerously high heart rate with low oxygen saturation",
                action = RedFlagAction.ESCALATE_EMERGENCY,
                immediateResponse = "🚨 CRITICAL: Your heart rate (${vitals.heartRate} bpm) is very high " +
                        "and your oxygen (${vitals.spO2}%) is dangerously low. Call 112 immediately."
            )

            // Severe bradycardia
            vitals.heartRate < 40 -> RedFlagResult(
                isRedFlag = true,
                matchedPhrase = "HR=${vitals.heartRate}",
                reason = "Critical: Severe bradycardia detected",
                action = RedFlagAction.ESCALATE_EMERGENCY,
                immediateResponse = "🚨 CRITICAL: Your heart rate (${vitals.heartRate} bpm) is dangerously low. " +
                        "This may indicate a cardiac emergency. Call 112 immediately."
            )

            // Severe hypoxia
            vitals.spO2 < 85 -> RedFlagResult(
                isRedFlag = true,
                matchedPhrase = "SpO₂=${vitals.spO2}%",
                reason = "Critical: Severe hypoxia detected",
                action = RedFlagAction.ESCALATE_EMERGENCY,
                immediateResponse = "🚨 CRITICAL: Your blood oxygen (${vitals.spO2}%) is dangerously low. " +
                        "Seek emergency medical attention immediately."
            )

            // Hypertensive crisis
            systolic != null && systolic > 180 -> RedFlagResult(
                isRedFlag = true,
                matchedPhrase = "BP=${vitals.bloodPressure}",
                reason = "Critical: Hypertensive crisis detected",
                action = RedFlagAction.ESCALATE_EMERGENCY,
                immediateResponse = "🚨 CRITICAL: Your blood pressure (${vitals.bloodPressure}) indicates a " +
                        "hypertensive crisis. Seek emergency medical attention immediately."
            )

            // Very low blood pressure — shock risk
            systolic != null && systolic < 80 -> RedFlagResult(
                isRedFlag = true,
                matchedPhrase = "BP=${vitals.bloodPressure}",
                reason = "Critical: Dangerously low blood pressure — possible shock",
                action = RedFlagAction.ESCALATE_EMERGENCY,
                immediateResponse = "🚨 CRITICAL: Your blood pressure (${vitals.bloodPressure}) is dangerously low. " +
                        "This may indicate shock. Lie down, elevate your legs, and call 112 immediately."
            )

            // Severe hypothermia
            vitals.tempCelsius < 35.0f -> RedFlagResult(
                isRedFlag = true,
                matchedPhrase = "Temp=${vitals.tempCelsius}°C",
                reason = "Critical: Severe hypothermia detected",
                action = RedFlagAction.ESCALATE_EMERGENCY,
                immediateResponse = "🚨 CRITICAL: Your temperature (${vitals.tempCelsius}°C) indicates severe hypothermia. " +
                        "Seek emergency medical attention immediately."
            )

            // Dangerously high temperature
            vitals.tempCelsius > 40.0f -> RedFlagResult(
                isRedFlag = true,
                matchedPhrase = "Temp=${vitals.tempCelsius}°C",
                reason = "Critical: Dangerously high fever detected",
                action = RedFlagAction.ESCALATE_EMERGENCY,
                immediateResponse = "🚨 CRITICAL: Your temperature (${vitals.tempCelsius}°C) is dangerously high. " +
                        "This may indicate heat stroke or severe infection. Seek emergency care immediately."
            )

            // ── URGENT tier: needs prompt medical attention ──────────────

            // High fever (but not critical)
            vitals.tempCelsius > 39.5f -> RedFlagResult(
                isRedFlag = true,
                matchedPhrase = "Temp=${vitals.tempCelsius}°C",
                reason = "Warning: High fever detected",
                action = RedFlagAction.WARN,
                immediateResponse = "⚠️ WARNING: Your temperature (${vitals.tempCelsius}°C) indicates a high fever. " +
                        "If accompanied by other symptoms, seek medical attention promptly."
            )

            // Moderate hypoxia
            vitals.spO2 in 85..89 -> RedFlagResult(
                isRedFlag = true,
                matchedPhrase = "SpO₂=${vitals.spO2}%",
                reason = "Warning: Low blood oxygen detected",
                action = RedFlagAction.WARN,
                immediateResponse = "⚠️ WARNING: Your blood oxygen (${vitals.spO2}%) is below normal range. " +
                        "Monitor closely and seek medical attention if it drops further or you feel short of breath."
            )

            // Very high respiratory rate
            vitals.respiratoryRate > 30 -> RedFlagResult(
                isRedFlag = true,
                matchedPhrase = "Resp=${vitals.respiratoryRate}/min",
                reason = "Warning: Very high respiratory rate detected",
                action = RedFlagAction.WARN,
                immediateResponse = "⚠️ WARNING: Your respiratory rate (${vitals.respiratoryRate}/min) is abnormally high. " +
                        "This may indicate breathing difficulty. Seek medical attention if accompanied by other symptoms."
            )

            // Very low respiratory rate
            vitals.respiratoryRate < 8 -> RedFlagResult(
                isRedFlag = true,
                matchedPhrase = "Resp=${vitals.respiratoryRate}/min",
                reason = "Critical: Dangerously low respiratory rate",
                action = RedFlagAction.ESCALATE_EMERGENCY,
                immediateResponse = "🚨 CRITICAL: Your respiratory rate (${vitals.respiratoryRate}/min) is dangerously low. " +
                        "This may indicate respiratory depression. Call 112 immediately."
            )

            else -> RedFlagResult.safe()
        }
    }
}

// ── Data classes ─────────────────────────────────────────────────────────────

enum class RedFlagAction {
    NONE,
    WARN,
    ESCALATE_EMERGENCY
}

data class RedFlagResult(
    val isRedFlag: Boolean,
    val matchedPhrase: String = "",
    val reason: String = "",
    val action: RedFlagAction = RedFlagAction.NONE,
    val immediateResponse: String = ""
) {
    companion object {
        fun safe() = RedFlagResult(isRedFlag = false)
    }
}
