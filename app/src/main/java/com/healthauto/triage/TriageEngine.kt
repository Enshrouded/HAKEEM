package com.healthauto.triage

/**
 * TriageEngine
 *
 * A rule-based symptom triage engine that walks users through structured
 * follow-up questions and classifies urgency into:
 *   🟢 Self-care  |  🟡 See doctor  |  🔴 Emergency
 *
 * Decision trees are based on publicly available guidelines from:
 *   - CDC "When to Seek Emergency Care"
 *   - WHO Integrated Management protocols
 *   - Standard clinical triage flowcharts
 *
 * ⚠️ This is NOT a diagnostic tool. Rules are simplified for preliminary
 * assessment only and must be reviewed by a medical professional.
 */
object TriageEngine {

    // ── Public API ───────────────────────────────────────────────────────────

    /** Get the first question for a given symptom category */
    fun getFirstQuestion(symptomId: String): TriageQuestion? =
        questionTrees[symptomId]?.get("q1")

    /** Get a specific question by symptom + question ID */
    fun getQuestion(symptomId: String, questionId: String): TriageQuestion? =
        questionTrees[symptomId]?.get(questionId)

    /** Calculate final triage result from cumulative score */
    fun calculateResult(
        symptomId: String,
        cumulativeScore: Int,
        answers: List<String>
    ): TriageResult {
        val symptomName = symptomCategories.find { it.id == symptomId }?.name ?: symptomId

        val (urgency, recommendation) = when {
            cumulativeScore >= 6 -> UrgencyLevel.EMERGENCY to getEmergencyRecommendation(symptomId)
            cumulativeScore >= 3 -> UrgencyLevel.SEE_DOCTOR to getDoctorRecommendation(symptomId)
            else                 -> UrgencyLevel.SELF_CARE to getSelfCareRecommendation(symptomId)
        }

        return TriageResult(
            symptomName = symptomName,
            urgency = urgency,
            recommendation = recommendation,
            answers = answers
        )
    }

    // ── Question trees ───────────────────────────────────────────────────────

    private val questionTrees: Map<String, Map<String, TriageQuestion>> = mapOf(
        // ── CHEST PAIN ───────────────────────────────────────────────────
        "chest_pain" to mapOf(
            "q1" to TriageQuestion(
                id = "q1",
                questionText = "How would you describe the chest pain?",
                options = listOf(
                    TriageOption("Sharp or stabbing",           urgencyDelta = 2, nextQuestionId = "q2"),
                    TriageOption("Crushing or squeezing",       urgencyDelta = 4, nextQuestionId = "q2"),
                    TriageOption("Dull ache or mild discomfort", urgencyDelta = 1, nextQuestionId = "q2"),
                )
            ),
            "q2" to TriageQuestion(
                id = "q2",
                questionText = "Does the pain spread to your arm, jaw, or back?",
                options = listOf(
                    TriageOption("Yes, it spreads",     urgencyDelta = 3, nextQuestionId = "q3"),
                    TriageOption("No, it stays in one spot", urgencyDelta = 0, nextQuestionId = "q3"),
                )
            ),
            "q3" to TriageQuestion(
                id = "q3",
                questionText = "Are you also experiencing shortness of breath, sweating, or nausea?",
                options = listOf(
                    TriageOption("Yes, one or more",    urgencyDelta = 3, nextQuestionId = null),
                    TriageOption("No additional symptoms", urgencyDelta = 0, nextQuestionId = null),
                )
            ),
        ),

        // ── HEADACHE ─────────────────────────────────────────────────────
        "headache" to mapOf(
            "q1" to TriageQuestion(
                id = "q1",
                questionText = "How severe is the headache?",
                options = listOf(
                    TriageOption("Worst headache of my life", urgencyDelta = 5, nextQuestionId = "q2"),
                    TriageOption("Moderate — affects daily tasks", urgencyDelta = 2, nextQuestionId = "q2"),
                    TriageOption("Mild — manageable",         urgencyDelta = 0, nextQuestionId = "q2"),
                )
            ),
            "q2" to TriageQuestion(
                id = "q2",
                questionText = "Did it come on suddenly (within seconds/minutes)?",
                options = listOf(
                    TriageOption("Yes, very sudden",         urgencyDelta = 3, nextQuestionId = "q3"),
                    TriageOption("No, gradual onset",        urgencyDelta = 0, nextQuestionId = "q3"),
                )
            ),
            "q3" to TriageQuestion(
                id = "q3",
                questionText = "Do you have any of these: stiff neck, vision changes, confusion, or high fever?",
                options = listOf(
                    TriageOption("Yes, one or more",         urgencyDelta = 3, nextQuestionId = null),
                    TriageOption("No, none of these",        urgencyDelta = 0, nextQuestionId = null),
                )
            ),
        ),

        // ── FEVER ────────────────────────────────────────────────────────
        "fever" to mapOf(
            "q1" to TriageQuestion(
                id = "q1",
                questionText = "What is your temperature?",
                options = listOf(
                    TriageOption("Above 39.4°C (103°F)",     urgencyDelta = 3, nextQuestionId = "q2"),
                    TriageOption("38°C – 39.4°C (100.4–103°F)", urgencyDelta = 1, nextQuestionId = "q2"),
                    TriageOption("Below 38°C or unsure",     urgencyDelta = 0, nextQuestionId = "q2"),
                )
            ),
            "q2" to TriageQuestion(
                id = "q2",
                questionText = "How long have you had the fever?",
                options = listOf(
                    TriageOption("More than 3 days",          urgencyDelta = 2, nextQuestionId = "q3"),
                    TriageOption("1–3 days",                  urgencyDelta = 1, nextQuestionId = "q3"),
                    TriageOption("Less than 24 hours",        urgencyDelta = 0, nextQuestionId = "q3"),
                )
            ),
            "q3" to TriageQuestion(
                id = "q3",
                questionText = "Do you have any of these: rash, severe headache, stiff neck, difficulty breathing, or confusion?",
                options = listOf(
                    TriageOption("Yes, one or more",          urgencyDelta = 3, nextQuestionId = null),
                    TriageOption("No, just fever and mild symptoms", urgencyDelta = 0, nextQuestionId = null),
                )
            ),
        ),

        // ── BREATHING ISSUES ─────────────────────────────────────────────
        "breathing" to mapOf(
            "q1" to TriageQuestion(
                id = "q1",
                questionText = "How severe is the breathing difficulty?",
                options = listOf(
                    TriageOption("Can barely speak or catch breath", urgencyDelta = 5, nextQuestionId = "q2"),
                    TriageOption("Breathless with light activity",   urgencyDelta = 2, nextQuestionId = "q2"),
                    TriageOption("Mild — only with exertion",        urgencyDelta = 0, nextQuestionId = "q2"),
                )
            ),
            "q2" to TriageQuestion(
                id = "q2",
                questionText = "Do you have chest pain, wheezing, or a cough with blood?",
                options = listOf(
                    TriageOption("Yes, one or more",          urgencyDelta = 3, nextQuestionId = "q3"),
                    TriageOption("No",                        urgencyDelta = 0, nextQuestionId = "q3"),
                )
            ),
            "q3" to TriageQuestion(
                id = "q3",
                questionText = "Are your lips or fingertips turning blue or grey?",
                options = listOf(
                    TriageOption("Yes",                       urgencyDelta = 4, nextQuestionId = null),
                    TriageOption("No",                        urgencyDelta = 0, nextQuestionId = null),
                )
            ),
        ),

        // ── ABDOMINAL PAIN ───────────────────────────────────────────────
        "abdominal" to mapOf(
            "q1" to TriageQuestion(
                id = "q1",
                questionText = "Where is the pain located?",
                options = listOf(
                    TriageOption("Lower right side",          urgencyDelta = 3, nextQuestionId = "q2"),
                    TriageOption("Upper abdomen / chest area",urgencyDelta = 2, nextQuestionId = "q2"),
                    TriageOption("General / all over",        urgencyDelta = 1, nextQuestionId = "q2"),
                )
            ),
            "q2" to TriageQuestion(
                id = "q2",
                questionText = "Are you experiencing vomiting, blood in stool, or inability to keep fluids down?",
                options = listOf(
                    TriageOption("Yes, one or more",          urgencyDelta = 3, nextQuestionId = "q3"),
                    TriageOption("No",                        urgencyDelta = 0, nextQuestionId = "q3"),
                )
            ),
            "q3" to TriageQuestion(
                id = "q3",
                questionText = "Has the pain been getting worse over the past few hours?",
                options = listOf(
                    TriageOption("Yes, progressively worse",  urgencyDelta = 2, nextQuestionId = null),
                    TriageOption("About the same or improving", urgencyDelta = 0, nextQuestionId = null),
                )
            ),
        ),

        // ── DIZZINESS ────────────────────────────────────────────────────
        "dizziness" to mapOf(
            "q1" to TriageQuestion(
                id = "q1",
                questionText = "What type of dizziness are you feeling?",
                options = listOf(
                    TriageOption("Room is spinning (vertigo)",     urgencyDelta = 2, nextQuestionId = "q2"),
                    TriageOption("Lightheaded / about to faint",  urgencyDelta = 2, nextQuestionId = "q2"),
                    TriageOption("Slightly off-balance",          urgencyDelta = 0, nextQuestionId = "q2"),
                )
            ),
            "q2" to TriageQuestion(
                id = "q2",
                questionText = "Did it start suddenly? Are you also experiencing headache, vision changes, or slurred speech?",
                options = listOf(
                    TriageOption("Yes, sudden + other symptoms",  urgencyDelta = 4, nextQuestionId = "q3"),
                    TriageOption("Just dizziness, nothing else",  urgencyDelta = 0, nextQuestionId = "q3"),
                )
            ),
            "q3" to TriageQuestion(
                id = "q3",
                questionText = "Have you fainted or lost consciousness?",
                options = listOf(
                    TriageOption("Yes",                           urgencyDelta = 3, nextQuestionId = null),
                    TriageOption("No",                            urgencyDelta = 0, nextQuestionId = null),
                )
            ),
        ),

        // ── SKIN RASH (NEW) ──────────────────────────────────────────────
        "skin_rash" to mapOf(
            "q1" to TriageQuestion(
                id = "q1",
                questionText = "How would you describe the rash?",
                options = listOf(
                    TriageOption("Red, raised welts or hives",           urgencyDelta = 2, nextQuestionId = "q2"),
                    TriageOption("Blisters or open sores",               urgencyDelta = 3, nextQuestionId = "q2"),
                    TriageOption("Flat, red patches or mild irritation", urgencyDelta = 0, nextQuestionId = "q2"),
                )
            ),
            "q2" to TriageQuestion(
                id = "q2",
                questionText = "Is the rash spreading rapidly or accompanied by fever, swelling, or difficulty breathing?",
                options = listOf(
                    TriageOption("Yes, spreading + other symptoms",      urgencyDelta = 4, nextQuestionId = "q3"),
                    TriageOption("Spreading slowly, no other symptoms",  urgencyDelta = 1, nextQuestionId = "q3"),
                    TriageOption("Staying in one area",                  urgencyDelta = 0, nextQuestionId = "q3"),
                )
            ),
            "q3" to TriageQuestion(
                id = "q3",
                questionText = "Have you recently started a new medication, eaten a new food, or been exposed to a known allergen?",
                options = listOf(
                    TriageOption("Yes, possible allergic trigger",       urgencyDelta = 2, nextQuestionId = null),
                    TriageOption("No known trigger",                     urgencyDelta = 0, nextQuestionId = null),
                )
            ),
        ),

        // ── FATIGUE (NEW) ────────────────────────────────────────────────
        "fatigue" to mapOf(
            "q1" to TriageQuestion(
                id = "q1",
                questionText = "How long have you been feeling persistently tired?",
                options = listOf(
                    TriageOption("More than 2 weeks",                    urgencyDelta = 2, nextQuestionId = "q2"),
                    TriageOption("1–2 weeks",                           urgencyDelta = 1, nextQuestionId = "q2"),
                    TriageOption("A few days",                          urgencyDelta = 0, nextQuestionId = "q2"),
                )
            ),
            "q2" to TriageQuestion(
                id = "q2",
                questionText = "Is the fatigue accompanied by unexplained weight loss, fever, shortness of breath, or chest pain?",
                options = listOf(
                    TriageOption("Yes, one or more of these",           urgencyDelta = 3, nextQuestionId = "q3"),
                    TriageOption("No, just tiredness",                  urgencyDelta = 0, nextQuestionId = "q3"),
                )
            ),
            "q3" to TriageQuestion(
                id = "q3",
                questionText = "Is the fatigue severe enough to prevent you from doing daily activities?",
                options = listOf(
                    TriageOption("Yes, can barely function",            urgencyDelta = 2, nextQuestionId = null),
                    TriageOption("No, manageable but annoying",         urgencyDelta = 0, nextQuestionId = null),
                )
            ),
        ),
    )

    // ── Recommendation text by category + urgency ────────────────────────────

    private fun getEmergencyRecommendation(symptomId: String): String = when (symptomId) {
        "chest_pain"  -> "Your symptoms suggest a possible cardiac event. According to AHA guidelines, call emergency services (112) immediately. Do not drive — have someone take you or wait for an ambulance."
        "headache"    -> "A sudden, severe headache with neurological symptoms could indicate a stroke or aneurysm. WHO recommends using FAST (Face, Arm, Speech, Time) to identify stroke. Call 112 now."
        "fever"       -> "High fever with danger signs may indicate meningitis or sepsis. CDC recommends seeking emergency care for fever above 39.4°C with stiff neck, confusion, or rash."
        "breathing"   -> "Severe breathing difficulty is a medical emergency. According to CDC guidelines, seek emergency care if you have sudden/severe breathlessness or blue lips/face. Call 112 immediately."
        "abdominal"   -> "Your symptoms may indicate appendicitis or internal bleeding. Go to the emergency room now. Do not eat or drink until medically evaluated."
        "dizziness"   -> "Sudden dizziness with neurological symptoms could indicate a stroke. WHO recommends calling emergency services immediately — every minute counts."
        "skin_rash"   -> "A rapidly spreading rash with breathing difficulty or swelling suggests anaphylaxis. CDC recommends using epinephrine if prescribed and calling 112 immediately."
        "fatigue"     -> "Severe fatigue with chest pain, shortness of breath, or confusion requires emergency evaluation. Call 112 immediately."
        else          -> "Based on your answers, please seek emergency medical attention immediately. Call 112."
    }

    private fun getDoctorRecommendation(symptomId: String): String = when (symptomId) {
        "chest_pain"  -> "Your chest pain warrants medical evaluation. AHA recommends seeing a doctor within 24 hours, or sooner if symptoms worsen. Do not ignore recurring chest discomfort."
        "headache"    -> "Your headache symptoms should be evaluated by a doctor. Schedule an appointment within 24–48 hours, especially if headaches are recurring or worsening."
        "fever"       -> "Persistent or high fever should be checked by a doctor. CDC recommends medical evaluation if fever persists beyond 3 days or exceeds 39.4°C (103°F)."
        "breathing"   -> "Breathing issues affecting daily activities need medical attention. CDC recommends seeing a doctor within 24 hours if breathlessness occurs with mild activity."
        "abdominal"   -> "Your abdominal symptoms should be evaluated. See a doctor within 24 hours, especially if pain is localized to the lower right side."
        "dizziness"   -> "Recurring or significant dizziness should be checked by a doctor. Avoid driving until evaluated. Stay hydrated and avoid sudden position changes."
        "skin_rash"   -> "A rash with blisters, spreading, or possible allergic trigger should be evaluated by a doctor within 24–48 hours. Avoid scratching and apply cool compresses."
        "fatigue"     -> "Fatigue lasting more than 2 weeks should be evaluated by a doctor. NIH recommends checking for underlying causes like anemia, thyroid issues, or vitamin deficiencies."
        else          -> "Based on your answers, we recommend seeing a doctor within 24 hours."
    }

    private fun getSelfCareRecommendation(symptomId: String): String = when (symptomId) {
        "chest_pain"  -> "Mild chest discomfort without spreading pain or other symptoms may be muscular. Rest, monitor, and see a doctor if it persists beyond 2 days."
        "headache"    -> "A mild, gradual headache can often be managed with rest, hydration, and OTC pain relief (per CDC guidance). See a doctor if it persists beyond 3 days."
        "fever"       -> "A low-grade fever often resolves on its own. CDC recommends staying hydrated, resting, and taking OTC fever reducers as directed. See a doctor if it lasts over 3 days."
        "breathing"   -> "Mild breathing difficulty only with exertion may be fitness-related. Monitor and see a doctor if it worsens or persists."
        "abdominal"   -> "Mild abdominal discomfort may be dietary. Try bland foods, stay hydrated, and rest. See a doctor if pain worsens or persists beyond 48 hours."
        "dizziness"   -> "Mild dizziness can be caused by dehydration, low blood sugar, or fatigue. Sit down, drink water, and rest. See a doctor if it recurs frequently."
        "skin_rash"   -> "A mild, localized rash without other symptoms can often be managed with OTC hydrocortisone cream and cool compresses. Avoid known irritants. See a doctor if it persists beyond 5 days."
        "fatigue"     -> "Short-term fatigue is often caused by poor sleep, stress, or dehydration. NIH recommends 7–9 hours of sleep, balanced meals, regular light exercise, and adequate hydration. See a doctor if it persists."
        else          -> "Your symptoms appear mild. Rest and monitor. See a doctor if they worsen or persist beyond a few days."
    }
}
