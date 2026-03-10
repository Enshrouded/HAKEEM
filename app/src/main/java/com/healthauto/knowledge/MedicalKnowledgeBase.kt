package com.healthauto.knowledge

/**
 * MedicalKnowledgeBase
 *
 * An on-device, lightweight knowledge retrieval system containing curated
 * medical guidelines from CDC, WHO, AHA, NIH and other trusted sources.
 * Uses keyword overlap scoring (TF-IDF-lite) to find relevant guidelines.
 *
 * This serves as a "RAG-lite" layer — relevant guidelines are injected into
 * the LLM system prompt using XML-style tags so the model can clearly
 * distinguish source material from instructions.
 *
 * v2.0 Changes:
 *   ✅ XML-style `<source>` / `<guideline>` tags for cleaner LLM parsing
 *   ✅ Increased default topN from 2 → 3 for richer context
 *   ✅ Added 3 new guidelines: Allergic Reactions, Sleep Hygiene, Hydration
 *   ✅ Improved scoring with partial match weighting
 *
 * ──────────────────────────────────────────────────────────────────────────────
 * Sources:
 *   - CDC: https://www.cdc.gov
 *   - WHO: https://www.who.int
 *   - AHA: https://www.heart.org
 *   - NIH: https://www.nih.gov
 * ──────────────────────────────────────────────────────────────────────────────
 */
object MedicalKnowledgeBase {

    // ── Public API ───────────────────────────────────────────────────────────

    /**
     * Retrieves the top-N most relevant guidelines for a user query.
     * Uses keyword overlap scoring with partial match weighting.
     *
     * @param topN Number of guidelines to return (default: 3)
     */
    fun retrieveRelevant(query: String, topN: Int = 3): List<MedicalGuideline> {
        val queryWords = query.lowercase().split(Regex("[\\s,;.!?]+")).filter { it.length > 2 }.toSet()

        return guidelines
            .map { guideline ->
                val score = guideline.keywords.sumOf { keyword ->
                    when {
                        // Exact match: full weight
                        queryWords.any { it == keyword } -> 3
                        // Query word contains keyword or vice versa: partial weight
                        queryWords.any { word -> word.contains(keyword) || keyword.contains(word) } -> 1
                        else -> 0
                    }
                }
                guideline to score
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(topN)
            .map { it.first }
    }

    /**
     * Formats retrieved guidelines into an XML-structured context block
     * for LLM prompt injection. XML tags help the model clearly distinguish
     * source material from instructions.
     */
    fun formatForPrompt(guidelines: List<MedicalGuideline>): String {
        if (guidelines.isEmpty()) return ""

        return buildString {
            appendLine("<medical_reference_context>")
            appendLine("Use the following trusted medical guidelines to ground your response.")
            appendLine("Cite the source in your answer when you use information from these guidelines.")
            appendLine()
            guidelines.forEachIndexed { i, g ->
                appendLine("<guideline id=\"${i + 1}\">")
                appendLine("  <source>${g.source}</source>")
                appendLine("  <topic>${g.topic}</topic>")
                appendLine("  <content>${g.content}</content>")
                appendLine("</guideline>")
                appendLine()
            }
            appendLine("</medical_reference_context>")
            appendLine()
            appendLine("IMPORTANT: Base your response on the above guidelines when relevant. Always cite the source.")
        }
    }

    // ── Curated Guidelines Database ──────────────────────────────────────────

    private val guidelines = listOf(
        // ── Cardiovascular / Heart ───────────────────────────────────────
        MedicalGuideline(
            id = "who_hypertension_1",
            source = "WHO — Guideline for Pharmacological Treatment of Hypertension (2021)",
            topic = "Hypertension / Blood Pressure",
            keywords = listOf("blood pressure", "hypertension", "high bp", "systolic", "diastolic"),
            content = "Normal blood pressure is below 120/80 mmHg. Elevated is 120-129/<80. " +
                    "Stage 1 hypertension is 130-139/80-89. Stage 2 is ≥140/≥90. " +
                    "Hypertensive crisis is >180/>120 — seek emergency care immediately. " +
                    "Lifestyle changes (reduced sodium, regular exercise, weight management) are first-line treatment."
        ),
        MedicalGuideline(
            id = "aha_heart_attack_1",
            source = "AHA — Warning Signs of a Heart Attack",
            topic = "Heart Attack / Chest Pain",
            keywords = listOf("chest pain", "heart attack", "cardiac", "heart", "angina", "chest pressure"),
            content = "Warning signs include: chest discomfort (pressure, squeezing, fullness, pain) lasting more than a few minutes; " +
                    "pain spreading to shoulders, neck, jaw, or arms; shortness of breath; cold sweats; nausea; lightheadedness. " +
                    "If you suspect a heart attack, call emergency services immediately. Do not drive yourself to the hospital."
        ),
        MedicalGuideline(
            id = "cdc_heart_rate_1",
            source = "CDC — Target Heart Rate and Estimated Maximum Heart Rate",
            topic = "Heart Rate",
            keywords = listOf("heart rate", "pulse", "bpm", "tachycardia", "bradycardia", "resting heart rate"),
            content = "Normal resting heart rate for adults is 60–100 bpm. Athletes may have rates as low as 40 bpm. " +
                    "Tachycardia (>100 bpm at rest) can indicate dehydration, anxiety, fever, or heart conditions. " +
                    "Bradycardia (<60 bpm) may be normal for fit individuals but can indicate heart block or medication effects. " +
                    "Seek medical attention if accompanied by dizziness, fainting, or shortness of breath."
        ),

        // ── Respiratory ─────────────────────────────────────────────────
        MedicalGuideline(
            id = "who_respiratory_1",
            source = "WHO — Oxygen Therapy for Acute Conditions",
            topic = "Blood Oxygen / SpO₂",
            keywords = listOf("oxygen", "spo2", "saturation", "hypoxia", "breathing", "respiratory"),
            content = "Normal SpO₂ is 95–100%. Values of 92–94% may require supplemental oxygen. " +
                    "Below 90% is considered hypoxemia and requires immediate medical attention. " +
                    "Below 85% is severe hypoxemia — a medical emergency. " +
                    "Common causes of low SpO₂: pneumonia, COPD, asthma, COVID-19, sleep apnea, high altitude."
        ),
        MedicalGuideline(
            id = "cdc_breathing_1",
            source = "CDC — Shortness of Breath: When to Seek Care",
            topic = "Breathing Difficulty",
            keywords = listOf("shortness of breath", "breathing difficulty", "dyspnea", "wheezing", "cough", "asthma"),
            content = "Seek emergency care if: breathing difficulty is sudden and severe; you have chest pain; " +
                    "lips/face turn blue; you feel confused or disoriented. " +
                    "See a doctor if: breathlessness occurs with mild activity; symptoms persist beyond 2 weeks; " +
                    "you have a cough that won't go away; wheezing disrupts sleep."
        ),

        // ── Fever ───────────────────────────────────────────────────────
        MedicalGuideline(
            id = "cdc_fever_1",
            source = "CDC — Fever: What You Need to Know",
            topic = "Fever / Temperature",
            keywords = listOf("fever", "temperature", "high temperature", "chills", "infection"),
            content = "Normal body temperature averages 36.1–37.2°C (97–99°F). A fever is generally 38°C (100.4°F) or higher. " +
                    "Seek emergency care for: fever above 39.4°C (103°F) that doesn't respond to medication; " +
                    "fever with stiff neck, confusion, or rash; fever lasting more than 3 days. " +
                    "Treatment: rest, stay hydrated, OTC fever reducers (acetaminophen, ibuprofen)."
        ),

        // ── Neurological ────────────────────────────────────────────────
        MedicalGuideline(
            id = "who_stroke_1",
            source = "WHO — Global Health Estimates: Stroke",
            topic = "Stroke / Neurological Emergency",
            keywords = listOf("stroke", "headache", "numbness", "confusion", "vision", "speech", "dizziness", "vertigo"),
            content = "Use FAST to identify stroke: Face drooping, Arm weakness, Speech difficulty, Time to call emergency. " +
                    "Additional signs: sudden severe headache, sudden vision loss, sudden confusion, sudden numbness. " +
                    "Acting FAST can save lives and reduce disability. Every minute counts — call emergency services immediately."
        ),

        // ── Diabetes ────────────────────────────────────────────────────
        MedicalGuideline(
            id = "who_diabetes_1",
            source = "WHO — Diabetes Fact Sheet (2023)",
            topic = "Diabetes / Blood Sugar",
            keywords = listOf("diabetes", "blood sugar", "glucose", "insulin", "type 2", "sugar level"),
            content = "Normal fasting blood sugar: 70–99 mg/dL. Prediabetes: 100–125 mg/dL. Diabetes: ≥126 mg/dL. " +
                    "Symptoms: increased thirst, frequent urination, unexplained weight loss, fatigue, blurred vision. " +
                    "Management: healthy diet, regular physical activity, maintaining healthy weight, medication as prescribed."
        ),

        // ── Mental Health ───────────────────────────────────────────────
        MedicalGuideline(
            id = "who_mental_health_1",
            source = "WHO — Mental Health: Strengthening Our Response (2022)",
            topic = "Mental Health / Stress / Anxiety",
            keywords = listOf("stress", "anxiety", "depression", "mental health", "sleep", "insomnia", "mood"),
            content = "Mental health is integral to overall health. Warning signs: persistent sadness, excessive worry, " +
                    "social withdrawal, significant sleep changes, difficulty concentrating. " +
                    "Self-care: regular physical activity, adequate sleep (7–9 hours), social connection, stress management. " +
                    "Seek professional help if symptoms interfere with daily functioning for more than 2 weeks."
        ),

        // ── Medication Safety ───────────────────────────────────────────
        MedicalGuideline(
            id = "cdc_medication_1",
            source = "CDC — Prescription Drug Safety",
            topic = "Medication Safety",
            keywords = listOf("medication", "medicine", "drug", "dose", "side effect", "interaction", "overdose"),
            content = "Always take medications as prescribed. Do not share prescription medications. " +
                    "Store medications safely away from children. Be aware of drug interactions — inform your doctor of all medications you take. " +
                    "Signs of adverse reaction: rash, swelling, difficulty breathing, unusual bleeding. " +
                    "If you suspect an overdose, call emergency services immediately."
        ),

        // ── General Emergency ───────────────────────────────────────────
        MedicalGuideline(
            id = "cdc_emergency_1",
            source = "CDC — When to Seek Emergency Medical Care",
            topic = "Emergency Care",
            keywords = listOf("emergency", "urgent", "911", "112", "ambulance", "hospital", "er"),
            content = "Call emergency services for: difficulty breathing or shortness of breath; " +
                    "persistent chest pain or pressure; confusion or inability to arouse; " +
                    "bluish lips or face; severe abdominal pain; uncontrolled bleeding; " +
                    "severe allergic reactions; seizures; sudden severe headache; signs of stroke. " +
                    "When in doubt, seek care — it's better to be safe."
        ),

        // ── BMI / Weight ────────────────────────────────────────────────
        MedicalGuideline(
            id = "who_bmi_1",
            source = "WHO — Body Mass Index Classification",
            topic = "BMI / Weight Management",
            keywords = listOf("bmi", "weight", "obese", "obesity", "overweight", "underweight"),
            content = "BMI categories: Underweight <18.5, Normal 18.5–24.9, Overweight 25–29.9, Obese ≥30. " +
                    "BMI is a screening tool, not a diagnostic measure. Waist circumference adds context. " +
                    "Healthy weight management: balanced diet, regular exercise (150+ min/week moderate activity), adequate sleep."
        ),

        // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
        // NEW GUIDELINES (v2.0)
        // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

        // ── Allergic Reactions ───────────────────────────────────────────
        MedicalGuideline(
            id = "cdc_allergy_1",
            source = "CDC — Allergies and Anaphylaxis: What You Need to Know",
            topic = "Allergic Reactions / Anaphylaxis",
            keywords = listOf("allergy", "allergic", "anaphylaxis", "hives", "swelling", "rash", "itching", "epinephrine"),
            content = "Mild allergic reactions include hives, itching, sneezing, and watery eyes — antihistamines may help. " +
                    "Anaphylaxis is a life-threatening reaction with symptoms: throat swelling, difficulty breathing, rapid pulse, " +
                    "dizziness, severe drop in blood pressure. Use epinephrine (EpiPen) immediately if prescribed and call 112. " +
                    "Common triggers: foods (nuts, shellfish), insect stings, medications, latex. " +
                    "If you've had anaphylaxis before, always carry your epinephrine auto-injector."
        ),

        // ── Sleep Hygiene ───────────────────────────────────────────────
        MedicalGuideline(
            id = "nih_sleep_1",
            source = "NIH — Sleep Deprivation and Deficiency",
            topic = "Sleep Hygiene / Insomnia",
            keywords = listOf("sleep", "insomnia", "tired", "fatigue", "rest", "sleeping", "wake", "drowsy", "nap"),
            content = "Adults need 7–9 hours of sleep per night. Chronic sleep deprivation increases risk of heart disease, " +
                    "obesity, diabetes, depression, and weakened immunity. " +
                    "Good sleep hygiene: consistent sleep/wake schedule, dark and cool room (18–20°C), " +
                    "avoid screens 30 min before bed, limit caffeine after noon, avoid heavy meals before sleep. " +
                    "See a doctor if you experience: persistent insomnia (>3 weeks), loud snoring with gasping, " +
                    "falling asleep uncontrollably during the day, or restless legs at night."
        ),

        // ── Hydration ───────────────────────────────────────────────────
        MedicalGuideline(
            id = "who_hydration_1",
            source = "WHO — Water, Sanitation, Hygiene, and Health",
            topic = "Hydration / Dehydration",
            keywords = listOf("water", "hydration", "dehydration", "thirst", "fluid", "drink", "electrolyte"),
            content = "Adequate daily fluid intake is approximately 2.7 L for women and 3.7 L for men (from all sources). " +
                    "Signs of dehydration: dark urine, dry mouth, fatigue, dizziness, decreased urination. " +
                    "Severe dehydration can cause rapid heartbeat, confusion, and fainting — seek medical care. " +
                    "Increase intake during exercise, hot weather, illness (fever, vomiting, diarrhea). " +
                    "Water is best — limit sugary drinks. Oral rehydration solutions (ORS) are recommended for moderate dehydration."
        ),

        // ── Skin Rash ───────────────────────────────────────────────────
        MedicalGuideline(
            id = "cdc_rash_1",
            source = "CDC — Rash Illness in Returning Travelers / Common Skin Conditions",
            topic = "Skin Rash / Dermatitis",
            keywords = listOf("rash", "skin", "itch", "hives", "eczema", "dermatitis", "redness", "spots"),
            content = "Common rash causes: allergic reactions, eczema, contact dermatitis, infections (fungal, viral, bacterial). " +
                    "Self-care: avoid scratching, apply cool compresses, use OTC hydrocortisone cream for mild rashes. " +
                    "See a doctor if: rash spreads rapidly, is accompanied by fever, forms blisters, or shows signs of infection (warmth, pus). " +
                    "Seek emergency care if rash accompanies difficulty breathing, facial swelling, or throat tightness (possible anaphylaxis)."
        ),

        // ── Fatigue ─────────────────────────────────────────────────────
        MedicalGuideline(
            id = "nih_fatigue_1",
            source = "NIH — Fatigue: What You Need to Know",
            topic = "Fatigue / Low Energy",
            keywords = listOf("fatigue", "tired", "exhaustion", "energy", "weakness", "lethargy"),
            content = "Fatigue is persistent tiredness not relieved by rest. Common causes: insufficient sleep, stress, poor nutrition, " +
                    "dehydration, sedentary lifestyle, anemia, thyroid disorders, depression. " +
                    "Self-care: aim for 7–9 hours of sleep, eat balanced meals, stay hydrated, exercise regularly (even light walks help). " +
                    "See a doctor if fatigue: persists for more than 2 weeks, is accompanied by unexplained weight loss, " +
                    "prevents daily activities, or is accompanied by fever, shortness of breath, or chest pain."
        ),
    )
}
