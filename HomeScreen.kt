package com.healthauto.screen

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.*
import androidx.car.app.model.Action
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.healthauto.model.Vitals
import com.healthauto.repository.HealthRepository
import com.healthauto.repository.AIHealthRepository
import kotlinx.coroutines.*

/**
 * HomeScreen
 *
 * The main dashboard shown on the car's head unit. Displays live vitals,
 * AI health status, and quick-action buttons. Built with Car App Library
 * [MessageTemplate] and [PaneTemplate] — templates that the Auto host renders
 * in a distraction-optimised way safe for driving.
 *
 * ⚠️ Car App Library RULES (enforced by the host):
 *   - Max 4 Action buttons per screen
 *   - No custom drawing — only provided template types
 *   - Text is length-limited (host truncates if too long)
 *   - Navigation must use ScreenManager, not Intents
 */
class HomeScreen(carContext: CarContext) : Screen(carContext) {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val healthRepo = HealthRepository(carContext)
    private val aiRepo = AIHealthRepository()

    // Current state — calling invalidate() triggers onGetTemplate() to refresh
    private var vitals: Vitals = Vitals.empty()
    private var aiStatusText: String = "Monitoring your health…"
    private var alertLevel: AlertLevel = AlertLevel.NORMAL

    init {
        // Observe lifecycle so we clean up coroutines properly
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) = startVitalsStream()
            override fun onStop(owner: LifecycleOwner)  = scope.coroutineContext.cancelChildren()
        })
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Template rendering  (called by the host on first show and after invalidate)
    // ─────────────────────────────────────────────────────────────────────────

    override fun onGetTemplate(): Template {
        val pane = Pane.Builder()
            .addRow(buildVitalsRow())
            .addRow(buildAIStatusRow())
            .addAction(actionVoiceQuery())
            .addAction(actionMedications())
            .addAction(actionVitalsDetail())
            .addAction(actionEmergency())
            .build()

        return PaneTemplate.Builder(pane)
            .setHeaderAction(Action.APP_ICON)
            .setTitle(screenTitle())
            .build()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Rows
    // ─────────────────────────────────────────────────────────────────────────

    private fun buildVitalsRow(): Row {
        val heartStatus = when {
            vitals.heartRate > 100 -> "⚠ HIGH"
            vitals.heartRate < 50  -> "⚠ LOW"
            else                   -> "NORMAL"
        }
        return Row.Builder()
            .setTitle("❤️  ${vitals.heartRate} BPM  ·  🩸 ${vitals.bloodPressure}  ·  💧 SpO₂ ${vitals.spO2}%")
            .addText("Heart: $heartStatus  ·  Temp: ${vitals.tempCelsius}°C  ·  ${vitals.timestamp}")
            .build()
    }

    private fun buildAIStatusRow(): Row {
        val icon = when (alertLevel) {
            AlertLevel.NORMAL   -> "🟢"
            AlertLevel.CAUTION  -> "🟡"
            AlertLevel.CRITICAL -> "🔴"
        }
        return Row.Builder()
            .setTitle("$icon AI Health Status")
            .addText(aiStatusText)
            .build()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Actions (max 4 allowed per Pane)
    // ─────────────────────────────────────────────────────────────────────────

    /** Opens a voice input dialog asking the AI a health question */
    private fun actionVoiceQuery(): Action =
        Action.Builder()
            .setTitle("Ask AI")
            .setOnClickListener {
                screenManager.push(VoiceQueryScreen(carContext))
            }
            .build()

    private fun actionMedications(): Action =
        Action.Builder()
            .setTitle("Medications")
            .setOnClickListener {
                screenManager.push(MedicationScreen(carContext))
            }
            .build()

    private fun actionVitalsDetail(): Action =
        Action.Builder()
            .setTitle("Vitals")
            .setOnClickListener {
                screenManager.push(VitalsDetailScreen(carContext))
            }
            .build()

    /** One-tap emergency: calls 911 + sends location SMS to contacts */
    private fun actionEmergency(): Action =
        Action.Builder()
            .setTitle("SOS")
            .setBackgroundColor(CarColor.RED)
            .setOnClickListener {
                screenManager.push(EmergencyScreen(carContext))
            }
            .build()

    // ─────────────────────────────────────────────────────────────────────────
    // Data streaming
    // ─────────────────────────────────────────────────────────────────────────

    private fun startVitalsStream() {
        scope.launch {
            healthRepo.vitalsFlow().collect { newVitals ->
                vitals = newVitals
                updateAIAnalysis(newVitals)
                invalidate()   // tells the Auto host to call onGetTemplate() again
            }
        }
    }

    private suspend fun updateAIAnalysis(v: Vitals) {
        // Only call AI if something looks abnormal (save battery/data)
        if (v.heartRate > 100 || v.heartRate < 50 || v.spO2 < 94) {
            val result = aiRepo.analyzeVitals(v)
            aiStatusText = result.summary
            alertLevel    = result.alertLevel
        } else {
            aiStatusText = "All vitals within normal range. Drive safely!"
            alertLevel    = AlertLevel.NORMAL
        }
    }

    private fun screenTitle(): String = when (alertLevel) {
        AlertLevel.NORMAL   -> "Health Assistant"
        AlertLevel.CAUTION  -> "⚠ Health Caution"
        AlertLevel.CRITICAL -> "🚨 Health Alert"
    }
}

enum class AlertLevel { NORMAL, CAUTION, CRITICAL }
