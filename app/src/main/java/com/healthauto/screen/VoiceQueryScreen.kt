package com.healthauto.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.healthauto.knowledge.MedicalKnowledgeBase
import com.healthauto.repository.AIHealthRepository
import com.healthauto.ui.theme.MinimalColors
import kotlinx.coroutines.launch

private data class QuickQuestion(val label: String, val question: String)

private val quickQuestions = listOf(
    QuickQuestion("Blood pressure tips",  "What lifestyle changes help lower blood pressure?"),
    QuickQuestion("Healthy heart rate?",  "What is a healthy resting heart rate for an adult?"),
    QuickQuestion("Chest pain advice",    "I have mild chest discomfort. What should I do?"),
    QuickQuestion("Fever management",     "How should I manage a moderate fever at home?"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceQueryScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val aiRepo = remember { AIHealthRepository() }
    var answerText by remember { mutableStateOf("Ask a health question below or tap a quick question.") }
    var isLoading by remember { mutableStateOf(false) }
    var userInput by remember { mutableStateOf("") }
    var sourceInfo by remember { mutableStateOf<String?>(null) }

    fun askQuestion(question: String) {
        if (isLoading || question.isBlank()) return
        isLoading = true
        answerText = "Thinking…"
        sourceInfo = null

        // Find relevant sources for citation display
        val sources = MedicalKnowledgeBase.retrieveRelevant(question, topN = 2)
        sourceInfo = if (sources.isNotEmpty()) {
            sources.joinToString("\n") { "📚 ${it.source}" }
        } else null

        scope.launch {
            answerText = try {
                aiRepo.askHealthQuestion(question)
            } catch (e: Exception) {
                "AI unavailable. Please check your API key. (${e.message?.take(60)})"
            }
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Ask Health AI",
                        style = MaterialTheme.typography.titleLarge,
                        color = MinimalColors.TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Free-text input ──────────────────────────────────────────
            OutlinedTextField(
                value = userInput,
                onValueChange = { userInput = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "Type your health question…",
                        color = MinimalColors.TextTertiary
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            askQuestion(userInput)
                            userInput = ""
                        },
                        enabled = userInput.isNotBlank() && !isLoading
                    ) {
                        Icon(
                            Icons.Rounded.Send,
                            contentDescription = "Ask",
                            tint = if (userInput.isNotBlank() && !isLoading)
                                MinimalColors.Primary else MinimalColors.TextTertiary
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MinimalColors.Primary,
                    unfocusedBorderColor = MinimalColors.OutlineLight,
                    focusedContainerColor = MinimalColors.Surface,
                    unfocusedContainerColor = MinimalColors.Surface,
                ),
                singleLine = false,
                maxLines = 3
            )

            // ── Answer card ─────────────────────────────────────────────
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MinimalColors.PurpleSubtle,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp, MinimalColors.Purple.copy(alpha = 0.15f)
                )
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
                            if (isLoading) "Thinking…" else "AI Answer",
                            style = MaterialTheme.typography.titleSmall,
                            color = MinimalColors.Purple
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    if (isLoading) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp),
                            color = MinimalColors.Purple,
                            trackColor = MinimalColors.Purple.copy(alpha = 0.15f)
                        )
                    } else {
                        Text(
                            answerText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MinimalColors.TextSecondary
                        )
                    }
                }
            }

            // ── Source citations ─────────────────────────────────────────
            if (sourceInfo != null && !isLoading) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MinimalColors.SecondarySubtle,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, MinimalColors.Secondary.copy(alpha = 0.15f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "Sources Referenced",
                            style = MaterialTheme.typography.labelMedium,
                            color = MinimalColors.Secondary,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            sourceInfo!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = MinimalColors.TextSecondary
                        )
                    }
                }
            }

            // ── Quick questions ──────────────────────────────────────────
            Text(
                "Quick Questions",
                style = MaterialTheme.typography.titleSmall,
                color = MinimalColors.TextTertiary
            )

            quickQuestions.forEach { q ->
                Surface(
                    onClick = { askQuestion(q.question) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MinimalColors.Surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MinimalColors.OutlineLight),
                    enabled = !isLoading
                ) {
                    Text(
                        q.label,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isLoading) MinimalColors.TextTertiary else MinimalColors.TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                "AI responses are grounded in CDC, WHO & AHA guidelines. Always consult a medical professional.",
                style = MaterialTheme.typography.labelSmall,
                color = MinimalColors.TextTertiary.copy(alpha = 0.7f)
            )
        }
    }
}
