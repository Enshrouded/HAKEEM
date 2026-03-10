package com.healthauto.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.healthauto.model.Medication
import com.healthauto.repository.AIHealthRepository
import com.healthauto.ui.theme.MinimalColors
import kotlinx.coroutines.launch

private val sampleMedications = listOf(
    Medication(1, "Metformin",    "500mg", "Twice daily", "08:00", "Take with food"),
    Medication(2, "Lisinopril",   "10mg",  "Once daily",  "09:00"),
    Medication(3, "Atorvastatin", "20mg",  "Once daily",  "21:00", "Take in evening"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val aiRepo = remember { AIHealthRepository() }
    var guidanceText by remember { mutableStateOf("Tap a medication for AI guidance.") }
    var isLoading by remember { mutableStateOf(false) }
    var selectedMed by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Medications",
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
        LazyColumn(
            contentPadding = PaddingValues(
                start = 24.dp, end = 24.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(sampleMedications) { med ->
                MedicationCard(
                    medication = med,
                    isSelected = selectedMed == med.name,
                    onClick = {
                        if (!isLoading) {
                            selectedMed = med.name
                            isLoading = true
                            guidanceText = "Asking AI about ${med.name}…"
                            scope.launch {
                                guidanceText = try {
                                    aiRepo.getMedicationGuidance(med)
                                } catch (e: Exception) {
                                    "AI unavailable. Please check your API key. (${e.message?.take(60)})"
                                }
                                isLoading = false
                            }
                        }
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(6.dp)) }

            // AI guidance card
            item {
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
                                if (isLoading) "Loading guidance…" else "AI Guidance",
                                style = MaterialTheme.typography.titleSmall,
                                color = MinimalColors.Purple
                            )
                        }
                        Spacer(Modifier.height(8.dp))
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
                                guidanceText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MinimalColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MedicationCard(medication: Medication, isSelected: Boolean, onClick: () -> Unit) {
    val borderColor = if (isSelected) MinimalColors.Primary.copy(alpha = 0.3f) else MinimalColors.OutlineLight

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MinimalColors.Surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MinimalColors.SecondarySubtle, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Medication,
                    contentDescription = null,
                    tint = MinimalColors.Secondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        medication.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MinimalColors.TextPrimary
                    )
                    Surface(
                        color = MinimalColors.SecondarySubtle,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            medication.dosage,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            color = MinimalColors.Secondary,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                Text(
                    medication.frequency,
                    style = MaterialTheme.typography.bodySmall,
                    color = MinimalColors.TextSecondary
                )
                Text(
                    "Next dose: ${medication.nextDoseTime}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MinimalColors.Primary
                )
                if (medication.notes.isNotBlank()) {
                    Text(
                        medication.notes,
                        style = MaterialTheme.typography.labelSmall,
                        color = MinimalColors.TextTertiary
                    )
                }
            }

            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MinimalColors.Outline,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
