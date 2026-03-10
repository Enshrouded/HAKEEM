package com.healthauto.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.healthauto.model.Vitals
import com.healthauto.ui.theme.MinimalColors
import com.healthauto.viewmodel.HealthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VitalsDetailScreen(
    onBack: () -> Unit,
    vm: HealthViewModel = viewModel()
) {
    val vitals by vm.vitals.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Vitals Detail",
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                VitalDetailCard(
                    icon = Icons.Rounded.Favorite,
                    iconColor = MinimalColors.Coral,
                    label = "Heart Rate",
                    value = "${vitals.heartRate} bpm",
                    status = normalRangeLabel(vitals.heartRate, 60, 100)
                )
            }
            item {
                VitalDetailCard(
                    icon = Icons.Rounded.WaterDrop,
                    iconColor = MinimalColors.Primary,
                    label = "SpO₂",
                    value = "${vitals.spO2}%",
                    status = normalRangeLabel(vitals.spO2, 95, 100)
                )
            }
            item {
                VitalDetailCard(
                    icon = Icons.Rounded.MonitorHeart,
                    iconColor = MinimalColors.Purple,
                    label = "Blood Pressure",
                    value = vitals.bloodPressure,
                    status = "Normal: 90/60 – 120/80"
                )
            }
            item {
                VitalDetailCard(
                    icon = Icons.Rounded.Thermostat,
                    iconColor = MinimalColors.Amber,
                    label = "Temperature",
                    value = "${vitals.tempCelsius} °C",
                    status = normalRangeLabel(vitals.tempCelsius, 36.1f, 37.2f)
                )
            }
            item {
                VitalDetailCard(
                    icon = Icons.Rounded.Air,
                    iconColor = MinimalColors.Secondary,
                    label = "Respiratory Rate",
                    value = "${vitals.respiratoryRate}/min",
                    status = normalRangeLabel(vitals.respiratoryRate, 12, 20)
                )
            }
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Last updated: ${vitals.timestamp}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MinimalColors.TextTertiary,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun VitalDetailCard(
    icon: ImageVector,
    iconColor: Color,
    label: String,
    value: String,
    status: String
) {
    val isNormal = status.startsWith("✓")
    val statusColor = if (isNormal) MinimalColors.Secondary else MinimalColors.Amber

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MinimalColors.Surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MinimalColors.OutlineLight)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Icon circle
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(iconColor.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MinimalColors.TextTertiary
                )
                Text(
                    value,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MinimalColors.TextPrimary
                )
            }

            Surface(
                color = statusColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    status,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    color = statusColor,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

private fun normalRangeLabel(value: Int, low: Int, high: Int): String =
    if (value in low..high) "✓ Normal" else "⚠ $low – $high"

private fun normalRangeLabel(value: Float, low: Float, high: Float): String =
    if (value in low..high) "✓ Normal" else "⚠ $low – $high"
