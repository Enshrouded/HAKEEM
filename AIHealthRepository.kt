package com.healthauto.repository

import com.healthauto.BuildConfig
import com.healthauto.model.AIHealthResult
import com.healthauto.model.Medication
import com.healthauto.model.Vitals
import com.healthauto.screen.AlertLevel
import com.healthauto.safety.RedFlagDetector
import com.healthauto.safety.RedFlagAction
import com.healthauto.knowledge.MedicalKnowledgeBase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

/**
 * AIHealthRepository
 *
 * Calls the Google Gemini API to analyse vitals, answer health questions,
 * and provide medication guidance. All prompts are carefully structured to
 * give concise, car-safe responses (short sentences, plain language).
 *
 * ──────────────────────────────────────────────────────────────────────────────
 * SETUP: Add your Gemini API key to local.properties:
 *   GEMINI_API_KEY=AIza...
 *
 * Then in build.gradle.kts:
 *   buildConfigField("String", "GEMINI_API_KEY", "\"${properties["GEMINI_API_KEY"]}\"")
 *
 * And reference it here as BuildConfig.GEMINI_API_KEY
 * ──────────────────────────────────────────────────────────────────────────────
 */
class AIHealthRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private val apiKey   = BuildConfig.GEMINI_API_KEY
    private val model    = "gemini-2.0-flash"
    private val endpoint
        get() = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"

    // ─────────────────────────────────────────────────────────────────────────
    // Vitals analysis
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Sends current vitals to Gemini and gets a short health status summary
     * suitable for display on an Android Auto screen (≤2 sentences).
     */
    suspend fun analyzeVitals(vitals: Vitals): AIHealthResult = withContext(Dispatchers.IO) {
        // ── Red-flag vitals check (runs BEFORE any AI call) ──────────────
        val redFlag = RedFlagDetector.scanVitals(vitals)
        if (redFlag.isRedFlag && redFlag.action == RedFlagAction.ESCALATE_EMERGENCY) {
            return@withContext AIHealthResult(
                summary    = redFlag.immediateResponse,
                alertLevel = AlertLevel.CRITICAL
            )
        }

        // ── RAG: Retrieve relevant medical guidelines ────────────────────
        val ragQuery = "heart rate ${vitals.heartRate} blood pressure ${vitals.bloodPressure} oxygen ${vitals.spO2} temperature ${vitals.tempCelsius}"
        val relevantGuidelines = MedicalKnowledgeBase.retrieveRelevant(ragQuery)
        val ragContext = MedicalKnowledgeBase.formatForPrompt(relevantGuidelines)

        val systemPrompt = """
            You are an AI health assistant for a general-purpose health monitoring app.
            Keep ALL responses to 1–2 short sentences.
            Be calm and clear. Never cause panic unless there is a genuine emergency.
            Flag genuine emergencies clearly.
            You are NOT a doctor — always recommend consulting a healthcare professional.
            
            $ragContext
        """.trimIndent()

        val userPrompt = """
            Current vitals snapshot:
            - Heart Rate: ${vitals.heartRate} bpm
            - SpO₂: ${vitals.spO2}%
            - Blood Pressure: ${vitals.bloodPressure}
            - Temperature: ${vitals.tempCelsius}°C
            - Respiratory Rate: ${vitals.respiratoryRate}/min
            
            Provide a 1-sentence status summary and a recommended action if needed.
            Format: JSON {"summary": "...", "alertLevel": "NORMAL|CAUTION|CRITICAL"}
        """.trimIndent()

        val responseText = callGemini(systemPrompt, userPrompt)

        return@withContext try {
            val json = JSONObject(responseText)
            AIHealthResult(
                summary    = json.getString("summary"),
                alertLevel = AlertLevel.valueOf(json.getString("alertLevel"))
            )
        } catch (_: Exception) {
            AIHealthResult(summary = responseText, alertLevel = AlertLevel.NORMAL)
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Voice health question
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Answers a free-form health question from the driver. Keeps response short
     * since it will be displayed on a car screen and optionally read by TTS.
     */
    suspend fun askHealthQuestion(question: String): String = withContext(Dispatchers.IO) {
        // ── Red-flag text check (runs BEFORE any AI call) ────────────────
        val redFlag = RedFlagDetector.scanText(question)
        if (redFlag.isRedFlag) {
            return@withContext redFlag.immediateResponse
        }

        // ── RAG: Retrieve relevant medical guidelines ────────────────────
        val relevantGuidelines = MedicalKnowledgeBase.retrieveRelevant(question)
        val ragContext = MedicalKnowledgeBase.formatForPrompt(relevantGuidelines)

        val systemPrompt = """
            You are an AI health assistant. The user asked a health question.
            Respond in plain, calm language. Maximum 3 sentences.
            If the question suggests a medical emergency, say "Call emergency services (112) immediately."
            You are NOT a doctor. Always recommend consulting one for serious concerns.
            When citing information, mention the source (e.g., "According to the WHO...").
            
            $ragContext
        """.trimIndent()

        callGemini(systemPrompt, question)
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Medication guidance
    // ─────────────────────────────────────────────────────────────────────────

    suspend fun getMedicationGuidance(medication: Medication): String = withContext(Dispatchers.IO) {
        val systemPrompt = """
            You are a medication assistant. Provide brief, clear guidance about the medication.
            Focus on: what it does, key side effects while driving, and what to do if a dose is missed.
            Keep it to 3–4 sentences max.
        """.trimIndent()

        val prompt = "Medication: ${medication.name}, Dosage: ${medication.dosage}. " +
                "Provide brief driving-safe guidance."

        callGemini(systemPrompt, prompt)
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Core HTTP helper — Gemini generateContent API
    // ─────────────────────────────────────────────────────────────────────────

    private fun callGemini(systemPrompt: String, userMessage: String): String {
        // Guard: catch missing API key early (build config not refreshed, etc.)
        if (apiKey.isBlank()) {
            throw Exception(
                "Gemini API key is empty. " +
                "Make sure GEMINI_API_KEY is set in local.properties and you've done a clean build."
            )
        }

        // Gemini expects the system instruction separately and user message in contents
        val body = JSONObject().apply {
            put("system_instruction", JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", systemPrompt)
                    })
                })
            })
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", userMessage)
                        })
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("maxOutputTokens", 256)
                put("temperature", 0.4)
            })
        }

        val request = Request.Builder()
            .url(endpoint)
            .post(body.toString().toRequestBody("application/json".toMediaType()))
            .addHeader("Content-Type", "application/json")
            .build()

        client.newCall(request).execute().use { response ->
            val rawBody = response.body?.string() ?: ""
            if (!response.isSuccessful) {
                // Parse Google's error message if present for clearer diagnostics
                val errorMsg = try {
                    JSONObject(rawBody)
                        .getJSONObject("error")
                        .getString("message")
                } catch (_: Exception) { rawBody }
                throw Exception("Gemini API ${response.code}: $errorMsg")
            }
            // Gemini response: candidates[0].content.parts[0].text
            val json = JSONObject(rawBody)
            return json
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
                .trim()
        }
    }
}
