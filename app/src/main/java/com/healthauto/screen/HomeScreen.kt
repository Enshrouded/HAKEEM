package com.healthauto.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.healthauto.model.Vitals
import com.healthauto.screen.UserProfileViewModel
import com.healthauto.ui.theme.MinimalColors
import com.healthauto.viewmodel.HealthViewModel

enum class AlertLevel { NORMAL, CAUTION, CRITICAL }

@Composable
fun HomeScreen(
    onProfileClick: () -> Unit,
    onVitalsClick: () -> Unit,
    onMedicationsClick: () -> Unit,
    onVoiceQueryClick: () -> Unit,
    onEmergencyClick: () -> Unit,
    onSymptomsClick: () -> Unit = {},
    vm: HealthViewModel = viewModel(),
    profileVm: UserProfileViewModel = viewModel()
) {
    val vitals by vm.vitals.collectAsStateWithLifecycle()
    val aiStatus by vm.aiStatusText.collectAsStateWithLifecycle()
    val alertLevel by vm.alertLevel.collectAsStateWithLifecycle()
    val steps by vm.steps.collectAsStateWithLifecycle(initialValue = 0)
    val profile by profileVm.profile.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MinimalColors.Background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // ── Header ──────────────────────────────────────────────────
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Profile & Title
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Surface(
                        onClick = onProfileClick,
                        shape = CircleShape,
                        color = MinimalColors.PrimarySubtle,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Person,
                                contentDescription = "Profile",
                                tint = MinimalColors.Primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            "Health Assistant",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MinimalColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "Live monitoring",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MinimalColors.TextTertiary
                        )
                    }
                }
                StatusIndicator(alertLevel)
            }

            // ── Today's Steps ────────────────────────────────────────────────
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MinimalColors.Surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MinimalColors.OutlineLight)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.DirectionsWalk, contentDescription = null, tint = MinimalColors.Primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Today's Steps", style = MaterialTheme.typography.titleSmall, color = MinimalColors.TextSecondary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "$steps",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MinimalColors.TextPrimary
                        )
                        Text(
                            "Goal: ${profile.dailyStepGoal}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MinimalColors.TextTertiary
                        )
                    }
                    val progress = (steps.toFloat() / profile.dailyStepGoal.toFloat()).coerceIn(0f, 1f)
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(60.dp),
                        color = MinimalColors.Primary,
                        trackColor = MinimalColors.PrimarySubtle,
                        strokeWidth = 6.dp
                    )
                }
            }

            // ── Vitals Grid ─────────────────────────────────────────────
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VitalCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Favorite,
                        value = "${vitals.heartRate}",
                        unit = "bpm",
                        label = "Heart Rate",
                        accentColor = MinimalColors.Coral,
                        isAbnormal = vitals.heartRate > 100 || vitals.heartRate < 50
                    )
                    VitalCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.WaterDrop,
                        value = "${vitals.spO2}",
                        unit = "%",
                        label = "SpO₂",
                        accentColor = MinimalColors.Primary,
                        isAbnormal = vitals.spO2 < 94
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VitalCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Thermostat,
                        value = "${vitals.tempCelsius}°",
                        unit = "C",
                        label = "Temperature",
                        accentColor = MinimalColors.Amber,
                        isAbnormal = false
                    )
                    VitalCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Air,
                        value = "${vitals.respiratoryRate}",
                        unit = "/min",
                        label = "Respiration",
                        accentColor = MinimalColors.Secondary,
                        isAbnormal = false
                    )
                }
            }

            // ── Blood Pressure (wide card) ──────────────────────────────
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MinimalColors.Surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MinimalColors.OutlineLight)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MinimalColors.PrimarySubtle, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.BarChart,
                            contentDescription = null,
                            tint = MinimalColors.Primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            "Blood Pressure",
                            style = MaterialTheme.typography.bodySmall,
                            color = MinimalColors.TextTertiary
                        )
                        Text(
                            vitals.bloodPressure,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MinimalColors.TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        vitals.timestamp,
                        style = MaterialTheme.typography.labelSmall,
                        color = MinimalColors.TextTertiary
                    )
                }
            }

            // ── AI Status Card ──────────────────────────────────────────
            AIStatusCard(aiStatus, alertLevel)

            // ── Quick Actions ───────────────────────────────────────────
            Text(
                "Quick Actions",
                style = MaterialTheme.typography.titleSmall,
                color = MinimalColors.TextTertiary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.BarChart,
                    label = "Vitals",
                    color = MinimalColors.Primary,
                    bgColor = MinimalColors.PrimarySubtle,
                    onClick = onVitalsClick
                )
                QuickActionButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Medication,
                    label = "Meds",
                    color = MinimalColors.Secondary,
                    bgColor = MinimalColors.SecondarySubtle,
                    onClick = onMedicationsClick
                )
                QuickActionButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.RecordVoiceOver,
                    label = "Ask AI",
                    color = MinimalColors.Purple,
                    bgColor = MinimalColors.PurpleSubtle,
                    onClick = onVoiceQueryClick
                )
                QuickActionButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Warning,
                    label = "SOS",
                    color = MinimalColors.Coral,
                    bgColor = MinimalColors.CoralSubtle,
                    onClick = onEmergencyClick
                )
            }

            // Second row: Symptom Checker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Healing,
                    label = "Symptoms",
                    color = MinimalColors.Amber,
                    bgColor = MinimalColors.AmberSubtle,
                    onClick = onSymptomsClick
                )
                // Spacer to keep the button size consistent
                Spacer(modifier = Modifier.weight(3f))
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                "Vitals update every 5s · Simulated data",
                style = MaterialTheme.typography.labelSmall,
                color = MinimalColors.TextTertiary.copy(alpha = 0.6f),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Components
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StatusIndicator(alertLevel: AlertLevel) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val alpha by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "pulseAlpha"
    )
    val color = when (alertLevel) {
        AlertLevel.NORMAL   -> MinimalColors.Secondary
        AlertLevel.CAUTION  -> MinimalColors.Amber
        AlertLevel.CRITICAL -> MinimalColors.Coral
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            when (alertLevel) {
                AlertLevel.NORMAL   -> "Normal"
                AlertLevel.CAUTION  -> "Caution"
                AlertLevel.CRITICAL -> "Alert"
            },
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
        Box(
            modifier = Modifier
                .size(8.dp)
                .graphicsLayer { this.alpha = alpha }
                .background(color, CircleShape)
        )
    }
}

@Composable
private fun VitalCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    value: String,
    unit: String,
    label: String,
    accentColor: Color,
    isAbnormal: Boolean
) {
    val borderColor by animateColorAsState(
        targetValue = if (isAbnormal) accentColor.copy(alpha = 0.4f) else MinimalColors.OutlineLight,
        animationSpec = tween(600),
        label = "vitalBorder"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MinimalColors.Surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    value,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MinimalColors.TextPrimary
                )
                Text(
                    unit,
                    style = MaterialTheme.typography.bodySmall,
                    color = MinimalColors.TextTertiary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MinimalColors.TextTertiary
            )
        }
    }
}

@Composable
private fun AIStatusCard(text: String, alertLevel: AlertLevel) {
    val borderColor by animateColorAsState(
        targetValue = when (alertLevel) {
            AlertLevel.NORMAL   -> MinimalColors.SecondaryMuted
            AlertLevel.CAUTION  -> MinimalColors.Amber.copy(alpha = 0.4f)
            AlertLevel.CRITICAL -> MinimalColors.Coral.copy(alpha = 0.5f)
        },
        animationSpec = tween(600),
        label = "aiBorder"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MinimalColors.Surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .offset(y = 6.dp)
                    .background(
                        when (alertLevel) {
                            AlertLevel.NORMAL   -> MinimalColors.Secondary
                            AlertLevel.CAUTION  -> MinimalColors.Amber
                            AlertLevel.CRITICAL -> MinimalColors.Coral
                        },
                        CircleShape
                    )
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "AI Health Status",
                    style = MaterialTheme.typography.titleSmall,
                    color = MinimalColors.TextPrimary
                )
                Text(
                    text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MinimalColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    color: Color,
    bgColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(22.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = color)
        }
    }
}
