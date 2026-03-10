package com.healthauto.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.healthauto.model.Vitals
import com.healthauto.repository.AIHealthRepository
import com.healthauto.repository.HealthRepository
import com.healthauto.screen.AlertLevel
import com.healthauto.tracking.SmartStepTracker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * HealthViewModel
 *
 * Exposes vitals, AI status text, and alert level as StateFlows that
 * Compose screens observe. Uses [HealthRepository] to stream simulated vitals
 * and [AIHealthRepository] to analyse abnormal readings.
 */
class HealthViewModel(app: Application) : AndroidViewModel(app) {

    private val healthRepo = HealthRepository(app)
    private val aiRepo     = AIHealthRepository()
    private val stepTracker = SmartStepTracker.getInstance(app)

    private val _vitals       = MutableStateFlow(Vitals.empty())
    private val _aiStatusText = MutableStateFlow("Monitoring your health…")
    private val _alertLevel   = MutableStateFlow(AlertLevel.NORMAL)

    val vitals:       StateFlow<Vitals>      = _vitals.asStateFlow()
    val aiStatusText: StateFlow<String>      = _aiStatusText.asStateFlow()
    val alertLevel:   StateFlow<AlertLevel>  = _alertLevel.asStateFlow()
    val steps:        StateFlow<Int>         = stepTracker.validSteps

    init {
        viewModelScope.launch {
            healthRepo.vitalsFlow().collect { newVitals ->
                _vitals.value = newVitals
                analyzeIfNeeded(newVitals)
            }
        }
    }

    private suspend fun analyzeIfNeeded(v: Vitals) {
        if (v.heartRate > 100 || v.heartRate < 50 || v.spO2 < 94) {
            _aiStatusText.value = "Analysing abnormal vitals…"
            _alertLevel.value   = AlertLevel.CAUTION
            try {
                val result = aiRepo.analyzeVitals(v)
                _aiStatusText.value = result.summary
                _alertLevel.value   = result.alertLevel
            } catch (e: Exception) {
                // If AI is not configured, just show a generic warning
                _aiStatusText.value = "Vitals outside normal range — check with a doctor."
                _alertLevel.value   = AlertLevel.CAUTION
            }
        } else {
            _aiStatusText.value = "All vitals within normal range. Stay healthy!"
            _alertLevel.value   = AlertLevel.NORMAL
        }
    }
}
