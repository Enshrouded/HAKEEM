package com.healthauto.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.healthauto.ui.theme.HakeemColors
import com.healthauto.ui.theme.LocalHakeemColors
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

// ─── Profile Panel ──────────────────────────────────────────────────────────

@Composable
fun ProfilePanel(
    modifier: Modifier = Modifier
) {
    val colors = LocalHakeemColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // ── User Card ───
        UserCard()

        // ── Health Stats ───
        HealthStatsRow()

        // ── Reminders ───
        RemindersSection()

        // ── Calendar Strip ───
        WeeklyCalendarStrip()
    }
}

// ─── User Card ──────────────────────────────────────────────────────────────

@Composable
private fun UserCard() {
    val colors = LocalHakeemColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBackground,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(HakeemColors.Primary100),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "KS",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = HakeemColors.Primary700
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Kristina Stokes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "28 years · New York, NY",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted
            )
        }
    }
}

// ─── Health Stats ───────────────────────────────────────────────────────────

@Composable
private fun HealthStatsRow() {
    val colors = LocalHakeemColors.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatChip(
            label = "Height",
            value = "168 cm",
            modifier = Modifier.weight(1f)
        )
        StatChip(
            label = "Blood",
            value = "A+",
            modifier = Modifier.weight(1f)
        )
        StatChip(
            label = "Weight",
            value = "56 kg",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalHakeemColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = colors.cardBackground,
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
        }
    }
}

// ─── Reminders Section ──────────────────────────────────────────────────────

data class ReminderItem(
    val text: String,
    val isChecked: Boolean = false
)

@Composable
private fun RemindersSection() {
    val colors = LocalHakeemColors.current
    var reminders by remember {
        mutableStateOf(
            listOf(
                ReminderItem("Famotidine – 3 pills after meal"),
                ReminderItem("Pravastatin – 1 pill daily"),
                ReminderItem("Drink 8 glasses of water"),
                ReminderItem("30 min exercise"),
            )
        )
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBackground,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Reminders",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(12.dp))

            reminders.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            reminders = reminders.toMutableList().apply {
                                set(index, item.copy(isChecked = !item.isChecked))
                            }
                        }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (item.isChecked)
                            Icons.Outlined.CheckCircle
                        else
                            Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (item.isChecked) colors.primary else colors.textMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        item.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (item.isChecked) colors.textMuted else colors.textPrimary
                    )
                }
            }
        }
    }
}

// ─── Weekly Calendar Strip ──────────────────────────────────────────────────

@Composable
private fun WeeklyCalendarStrip() {
    val colors = LocalHakeemColors.current
    val today = remember { LocalDate.now() }
    var selectedDay by remember { mutableStateOf(today) }

    // Build 7-day range starting from Monday of this week
    val startOfWeek = today.minusDays(today.dayOfWeek.value.toLong() - 1)
    val days = (0L..6L).map { startOfWeek.plusDays(it) }

    // Days that have appointments (sample data)
    val appointmentDays = remember {
        setOf(
            startOfWeek.plusDays(1),  // Tuesday
            startOfWeek.plusDays(4)   // Friday
        )
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBackground,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Calendar",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Text(
                    today.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) + " " + today.year,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )
            }
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                days.forEach { day ->
                    val isSelected = day == selectedDay
                    val isToday = day == today
                    val hasAppt = day in appointmentDays

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .then(
                                if (isSelected) Modifier.background(colors.primary)
                                else Modifier
                            )
                            .clickable { selectedDay = day }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) colors.onPrimary else colors.textMuted
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${day.dayOfMonth}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) colors.onPrimary else colors.textPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        // Appointment dot
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        hasAppt && isSelected -> colors.onPrimary
                                        hasAppt -> HakeemColors.Warning
                                        else -> Color.Transparent
                                    }
                                )
                        )
                    }
                }
            }

            // Selected day appointment highlight
            if (selectedDay in appointmentDays) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = HakeemColors.Warning.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = HakeemColors.Warning,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                "Dental Checkup",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary
                            )
                            Text(
                                "09:30 – 10:00",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
