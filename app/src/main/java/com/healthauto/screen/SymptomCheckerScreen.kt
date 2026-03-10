package com.healthauto.screen

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.healthauto.repository.AIHealthRepository
import com.healthauto.triage.*
import com.healthauto.ui.theme.MinimalColors
import kotlinx.coroutines.launch

/**
 * SymptomCheckerScreen
 *
 * A 3-step triage flow:
 *   1. Select a symptom category
 *   2. Answer 2-4 structured follow-up questions
 *   3. View urgency result (🟢🟡🔴) + AI-enhanced advice
 *
 * Uses [TriageEngine] for rule-based assessment and optionally
 * enhances the result with AI advice from [AIHealthRepository].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SymptomCheckerScreen(onBack: () -> Unit) {
    var triageState by remember { mutableStateOf<TriageState>(TriageState.SelectSymptom) }
    val scope = rememberCoroutineScope()
    val aiRepo = remember { AIHealthRepository() }
    var aiAdvice by remember { mutableStateOf<String?>(null) }
    var aiLoading by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Symptom Checker",
                        style = MaterialTheme.typography.titleLarge,
                        color = MinimalColors.TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        // Go back within the flow, or exit the screen
                        when (triageState) {
                            is TriageState.SelectSymptom -> onBack()
                            else -> {
                                triageState = TriageState.SelectSymptom
                                aiAdvice = null
                            }
                        }
                    }) {
                        Icon(
                            Icons.Rounded.ArrowBackIosNew,
                            contentDescription = "Back",
                            tint = MinimalColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MinimalColors.Background
                )
            )
        },
        containerColor = MinimalColors.Background
    ) { padding ->
        AnimatedContent(
            targetState = triageState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            transitionSpec = {
                fadeIn(tween(250)) togetherWith fadeOut(tween(200))
            },
            label = "triageTransition"
        ) { state ->
            when (state) {
                is TriageState.SelectSymptom -> SymptomSelectionContent(
                    onSymptomSelected = { symptomId ->
                        val firstQ = TriageEngine.getFirstQuestion(symptomId)
                        if (firstQ != null) {
                            triageState = TriageState.Questioning(
                                symptomId = symptomId,
                                currentQuestion = firstQ,
                                answeredQuestions = emptyList(),
                                cumulativeScore = 0
                            )
                        }
                    }
                )
                is TriageState.Questioning -> QuestioningContent(
                    state = state,
                    onOptionSelected = { option ->
                        val newScore = state.cumulativeScore + option.urgencyDelta
                        val newAnswers = state.answeredQuestions + option.label

                        if (option.nextQuestionId != null) {
                            val nextQ = TriageEngine.getQuestion(state.symptomId, option.nextQuestionId)
                            if (nextQ != null) {
                                triageState = TriageState.Questioning(
                                    symptomId = state.symptomId,
                                    currentQuestion = nextQ,
                                    answeredQuestions = newAnswers,
                                    cumulativeScore = newScore
                                )
                            }
                        } else {
                            // End of tree — calculate result
                            val result = TriageEngine.calculateResult(
                                state.symptomId, newScore, newAnswers
                            )
                            triageState = TriageState.Result(result)

                            // Optionally ask AI for additional context
                            aiLoading = true
                            scope.launch {
                                aiAdvice = try {
                                    aiRepo.askHealthQuestion(
                                        "I have ${result.symptomName} symptoms. " +
                                        "My answers: ${newAnswers.joinToString("; ")}. " +
                                        "The triage suggests: ${result.urgency.label}. " +
                                        "Give me a brief, actionable health tip (2 sentences max)."
                                    )
                                } catch (_: Exception) {
                                    null
                                }
                                aiLoading = false
                            }
                        }
                    }
                )
                is TriageState.Result -> ResultContent(
                    result = state.result,
                    aiAdvice = aiAdvice,
                    aiLoading = aiLoading,
                    onStartOver = {
                        triageState = TriageState.SelectSymptom
                        aiAdvice = null
                    }
                )
            }
        }
    }
}

// ── Step 1: Symptom Selection ────────────────────────────────────────────────

@Composable
private fun SymptomSelectionContent(onSymptomSelected: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "What are you experiencing?",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            color = MinimalColors.TextPrimary
        )
        Text(
            "Select a symptom to begin the assessment",
            style = MaterialTheme.typography.bodyMedium,
            color = MinimalColors.TextSecondary
        )

        Spacer(Modifier.height(8.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(symptomCategories) { symptom ->
                Surface(
                    onClick = { onSymptomSelected(symptom.id) },
                    shape = RoundedCornerShape(16.dp),
                    color = MinimalColors.Surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MinimalColors.OutlineLight)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(MinimalColors.PrimarySubtle, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                symptom.icon,
                                contentDescription = symptom.name,
                                tint = MinimalColors.Primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            symptom.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MinimalColors.TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            symptom.description,
                            style = MaterialTheme.typography.labelSmall,
                            color = MinimalColors.TextTertiary,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
            }
        }

        Text(
            "This is not a diagnostic tool. Always consult a healthcare professional.",
            style = MaterialTheme.typography.labelSmall,
            color = MinimalColors.TextTertiary.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

// ── Step 2: Follow-up Questions ──────────────────────────────────────────────

@Composable
private fun QuestioningContent(
    state: TriageState.Questioning,
    onOptionSelected: (TriageOption) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Progress indicator
        val questionNumber = state.answeredQuestions.size + 1
        Surface(
            color = MinimalColors.PrimarySubtle,
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                "Question $questionNumber of 3",
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MinimalColors.Primary
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            state.currentQuestion.questionText,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Medium,
            color = MinimalColors.TextPrimary
        )

        Spacer(Modifier.height(16.dp))

        // Answer options
        state.currentQuestion.options.forEach { option ->
            Surface(
                onClick = { onOptionSelected(option) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MinimalColors.Surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MinimalColors.OutlineLight)
            ) {
                Text(
                    option.label,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MinimalColors.TextPrimary
                )
            }
        }

        Spacer(Modifier.weight(1f))

        // Show previously answered
        if (state.answeredQuestions.isNotEmpty()) {
            Text(
                "Previous: ${state.answeredQuestions.joinToString(" → ")}",
                style = MaterialTheme.typography.labelSmall,
                color = MinimalColors.TextTertiary
            )
        }
    }
}

// ── Step 3: Triage Result ────────────────────────────────────────────────────

@Composable
private fun ResultContent(
    result: TriageResult,
    aiAdvice: String?,
    aiLoading: Boolean,
    onStartOver: () -> Unit
) {
    val (urgencyColor, urgencyBg) = when (result.urgency) {
        UrgencyLevel.SELF_CARE  -> MinimalColors.Secondary to MinimalColors.SecondarySubtle
        UrgencyLevel.SEE_DOCTOR -> MinimalColors.Amber to MinimalColors.AmberSubtle
        UrgencyLevel.EMERGENCY  -> MinimalColors.Coral to MinimalColors.CoralSubtle
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        // Urgency icon
        Surface(
            modifier = Modifier.size(72.dp),
            shape = RoundedCornerShape(22.dp),
            color = urgencyBg
        ) {
            Box(contentAlignment = Alignment.Center) {
                val icon = when (result.urgency) {
                    UrgencyLevel.EMERGENCY  -> Icons.Rounded.Warning
                    UrgencyLevel.SEE_DOCTOR -> Icons.Rounded.AutoAwesome
                    UrgencyLevel.SELF_CARE  -> Icons.Rounded.CheckCircle
                }
                Icon(icon, contentDescription = null, tint = urgencyColor, modifier = Modifier.size(36.dp))
            }
        }

        // Urgency label
        Text(
            "${result.urgency.emoji}  ${result.urgency.label}",
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = urgencyColor
        )

        Text(
            result.symptomName,
            style = MaterialTheme.typography.bodyMedium,
            color = MinimalColors.TextSecondary
        )

        // Recommendation card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MinimalColors.Surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, urgencyColor.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Recommendation",
                    style = MaterialTheme.typography.titleSmall,
                    color = MinimalColors.TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    result.recommendation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MinimalColors.TextSecondary
                )
            }
        }

        // AI-enhanced advice
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MinimalColors.PurpleSubtle,
            border = androidx.compose.foundation.BorderStroke(1.dp, MinimalColors.Purple.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MinimalColors.Purple,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        if (aiLoading) "Getting AI advice…" else "AI Health Tip",
                        style = MaterialTheme.typography.titleSmall,
                        color = MinimalColors.Purple
                    )
                }
                Spacer(Modifier.height(8.dp))
                if (aiLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(2.dp),
                        color = MinimalColors.Purple,
                        trackColor = MinimalColors.Purple.copy(alpha = 0.15f)
                    )
                } else {
                    Text(
                        aiAdvice ?: "AI advice unavailable. Follow the recommendation above.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MinimalColors.TextSecondary
                    )
                }
            }
        }

        // Your answers summary
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MinimalColors.Surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MinimalColors.OutlineLight)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Your Answers",
                    style = MaterialTheme.typography.titleSmall,
                    color = MinimalColors.TextTertiary
                )
                Spacer(Modifier.height(6.dp))
                result.answers.forEachIndexed { i, answer ->
                    Text(
                        "${i + 1}. $answer",
                        style = MaterialTheme.typography.bodySmall,
                        color = MinimalColors.TextSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Start over button
        OutlinedButton(
            onClick = onStartOver,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MinimalColors.Primary),
            border = androidx.compose.foundation.BorderStroke(1.dp, MinimalColors.Primary.copy(alpha = 0.3f))
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Check Another Symptom", style = MaterialTheme.typography.bodyMedium)
        }

        // Disclaimer
        Text(
            result.disclaimer,
            style = MaterialTheme.typography.labelSmall,
            color = MinimalColors.TextTertiary.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))
    }
}
