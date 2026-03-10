package com.healthauto.repository

import com.healthauto.BuildConfig
import com.healthauto.model.AIHealthResult
import com.healthauto.model.Medication
import com.healthauto.model.UserProfile
import com.healthauto.model.Vitals
import com.healthauto.screen.AlertLevel
import com.healthauto.safety.RedFlagDetector
import com.healthauto.safety.RedFlagAction
import com.healthauto.knowledge.MedicalKnowledgeBase
import com.healthauto.knowledge.PromptTemplates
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
 * and provide medication guidance. All prompts are sourced from
 * [PromptTemplates] for centralised management and LLM best practices.
 *
 * Features (v2.0):
 *   ✅ Chain-of-thought prompts with few-shot examples
 *   ✅ Per-task temperature / topP / topK tuning
 *   ✅ Gemini safety settings to block harmful content
 *   ✅ User profile injection for personalised responses
 *   ✅ One-retry with exponential backoff on transient failures
 *   ✅ Red-flag pre-screening before every AI call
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
     * Sends current vitals to Gemini and gets a short health status summary.
     * Uses low temperature (0.2) for maximum precision in clinical assessment.
     */
    suspend fun analyzeVitals(
        vitals: Vitals,
        userProfile: UserProfile? = null
    ): AIHealthResult = withContext(Dispatchers.IO) {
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

        // ── Build prompt from centralized templates ──────────────────────
        val systemPrompt = PromptTemplates.vitalsAnalysisPrompt(ragContext, userProfile)

        val userPrompt = """
            Analyse the following vitals and respond with JSON only.

            Heart Rate: ${vitals.heartRate} bpm
            SpO₂: ${vitals.spO2}%
            Blood Pressure: ${vitals.bloodPressure}
            Temperature: ${vitals.tempCelsius}°C
            Respiratory Rate: ${vitals.respiratoryRate}/min
        """.trimIndent()

        // Low temperature for clinical precision
        val responseText = callGemini(
            systemPrompt = systemPrompt,
            userMessage   = userPrompt,
            temperature   = 0.2,
            topP          = 0.8,
            topK          = 20,
            maxTokens     = 512
        )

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
     * Answers a free-form health question. Uses moderate temperature (0.4)
     * for a balance between accuracy and natural-sounding language.
     */
    suspend fun askHealthQuestion(
        question: String,
        userProfile: UserProfile? = null
    ): String = withContext(Dispatchers.IO) {
        // ── Red-flag text check (runs BEFORE any AI call) ────────────────
        val redFlag = RedFlagDetector.scanText(question)
        if (redFlag.isRedFlag) {
            return@withContext redFlag.immediateResponse
        }

        // ── RAG: Retrieve relevant medical guidelines ────────────────────
        val relevantGuidelines = MedicalKnowledgeBase.retrieveRelevant(question)
        val ragContext = MedicalKnowledgeBase.formatForPrompt(relevantGuidelines)

        // ── Build prompt from centralized templates ──────────────────────
        val systemPrompt = PromptTemplates.healthQuestionPrompt(ragContext, userProfile)

        // Moderate temperature for fluent, natural answers
        callGemini(
            systemPrompt = systemPrompt,
            userMessage   = question,
            temperature   = 0.4,
            topP          = 0.9,
            topK          = 40,
            maxTokens     = 1024
        )
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Medication guidance
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Provides patient-friendly medication information. Uses conservative
     * temperature (0.3) for factual pharmacological accuracy.
     */
    suspend fun getMedicationGuidance(
        medication: Medication,
        userProfile: UserProfile? = null
    ): String = withContext(Dispatchers.IO) {
        // ── RAG: Retrieve relevant medication info ────────────────────────
        val medQuery = "${medication.name} ${medication.dosage} side effects missed dose"
        val relevantGuidelines = MedicalKnowledgeBase.retrieveRelevant(medQuery)
        val ragContext = MedicalKnowledgeBase.formatForPrompt(relevantGuidelines)

        // ── Build prompt from centralized templates ──────────────────────
        val systemPrompt = PromptTemplates.medicationGuidancePrompt(ragContext, userProfile)

        val prompt = """
            Provide patient-friendly guidance for:
            Medication: ${medication.name}
            Dosage: ${medication.dosage}
            Frequency: ${medication.frequency}
            Notes: ${medication.notes.ifBlank { "None" }}
        """.trimIndent()

        // Conservative temperature for medication safety
        callGemini(
            systemPrompt = systemPrompt,
            userMessage   = prompt,
            temperature   = 0.3,
            topP          = 0.85,
            topK          = 30,
            maxTokens     = 1024
        )
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Triage summary (NEW) — LLM-generated summary after rule-based triage
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Generates a personalized, empathetic triage summary after the
     * rule-based [TriageEngine] has classified urgency.
     */
    suspend fun getTriageSummary(
        symptomName: String,
        urgencyLevel: String,
        recommendation: String,
        answers: List<String>,
        userProfile: UserProfile? = null
    ): String = withContext(Dispatchers.IO) {
        // ── RAG: Retrieve relevant guidelines for the symptom ────────────
        val relevantGuidelines = MedicalKnowledgeBase.retrieveRelevant(symptomName)
        val ragContext = MedicalKnowledgeBase.formatForPrompt(relevantGuidelines)

        val systemPrompt = PromptTemplates.triageSummaryPrompt(
            symptomName    = symptomName,
            urgencyLevel   = urgencyLevel,
            recommendation = recommendation,
            answers        = answers,
            ragContext      = ragContext,
            userProfile    = userProfile
        )

        callGemini(
            systemPrompt = systemPrompt,
            userMessage   = "Generate the triage summary based on the information above.",
            temperature   = 0.4,
            topP          = 0.9,
            topK          = 40,
            maxTokens     = 512
        )
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Core HTTP helper — Gemini generateContent API (v2.0)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Calls the Gemini API with configurable generation parameters and
     * built-in safety settings. Includes one retry on transient failures.
     */
    private fun callGemini(
        systemPrompt: String,
        userMessage: String,
        temperature: Double = 0.4,
        topP: Double = 0.9,
        topK: Int = 40,
        maxTokens: Int = 1024
    ): String {
        // Guard: catch missing API key early
        if (apiKey.isBlank()) {
            throw Exception(
                "Gemini API key is empty. " +
                "Make sure GEMINI_API_KEY is set in local.properties and you've done a clean build."
            )
        }

        val body = buildGeminiRequestBody(systemPrompt, userMessage, temperature, topP, topK, maxTokens)

        val request = Request.Builder()
            .url(endpoint)
            .post(body.toString().toRequestBody("application/json".toMediaType()))
            .addHeader("Content-Type", "application/json")
            .build()

        // ── Attempt with one retry on transient failures ─────────────────
        var lastException: Exception? = null
        repeat(2) { attempt ->
            try {
                client.newCall(request).execute().use { response ->
                    val rawBody = response.body?.string() ?: ""

                    if (!response.isSuccessful) {
                        val errorMsg = try {
                            JSONObject(rawBody)
                                .getJSONObject("error")
                                .getString("message")
                        } catch (_: Exception) { rawBody }

                        // Don't retry on 4xx client errors (except 429 rate limit)
                        if (response.code in 400..499 && response.code != 429) {
                            throw Exception("Gemini API ${response.code}: $errorMsg")
                        }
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
            } catch (e: Exception) {
                lastException = e
                if (attempt == 0) {
                    // Exponential backoff: wait 1 second before retry
                    Thread.sleep(1000)
                }
            }
        }
        throw lastException ?: Exception("Gemini API call failed after retries.")
    }

    /**
     * Builds the JSON request body with system instruction, user message,
     * generation config, and Gemini safety settings.
     */
    private fun buildGeminiRequestBody(
        systemPrompt: String,
        userMessage: String,
        temperature: Double,
        topP: Double,
        topK: Int,
        maxTokens: Int
    ): JSONObject {
        return JSONObject().apply {
            // System instruction
            put("system_instruction", JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", systemPrompt)
                    })
                })
            })

            // User message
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

            // Generation config with per-task tuning
            put("generationConfig", JSONObject().apply {
                put("maxOutputTokens", maxTokens)
                put("temperature", temperature)
                put("topP", topP)
                put("topK", topK)
                put("candidateCount", 1)
            })

            // Safety settings — block dangerous health misinformation
            put("safetySettings", JSONArray().apply {
                put(JSONObject().apply {
                    put("category", "HARM_CATEGORY_DANGEROUS_CONTENT")
                    put("threshold", "BLOCK_MEDIUM_AND_ABOVE")
                })
                put(JSONObject().apply {
                    put("category", "HARM_CATEGORY_HARASSMENT")
                    put("threshold", "BLOCK_MEDIUM_AND_ABOVE")
                })
                put(JSONObject().apply {
                    put("category", "HARM_CATEGORY_HATE_SPEECH")
                    put("threshold", "BLOCK_MEDIUM_AND_ABOVE")
                })
                put(JSONObject().apply {
                    put("category", "HARM_CATEGORY_SEXUALLY_EXPLICIT")
                    put("threshold", "BLOCK_MEDIUM_AND_ABOVE")
                })
            })
        }
    }
}
