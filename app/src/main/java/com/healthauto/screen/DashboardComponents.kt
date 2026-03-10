package com.healthauto.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.RemoveRedEye
import androidx.compose.material.icons.outlined.Hearing
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.healthauto.ui.theme.HakeemColors
import com.healthauto.ui.theme.LocalHakeemColors

// ─── Section Header ─────────────────────────────────────────────────────────

@Composable
fun SectionHeader(
    title: String,
    actionText: String = "See all",
    onAction: () -> Unit = {}
) {
    val colors = LocalHakeemColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary
        )
        TextButton(onClick = onAction) {
            Text(
                actionText,
                style = MaterialTheme.typography.labelMedium,
                color = colors.primary
            )
        }
    }
}

// ─── Appointment Card ───────────────────────────────────────────────────────

data class AppointmentData(
    val typeLabel: String,         // e.g. "Checkup", "Follow-up"
    val title: String,             // e.g. "General Health Checkup"
    val doctorName: String,
    val specialization: String,
    val date: String,              // e.g. "Mar 15, 2026"
    val timeRange: String,         // e.g. "09:00 – 09:30"
    val status: String,            // e.g. "Confirmed", "Pending"
    val statusColor: Color = HakeemColors.Success,
    val accentColor: Color = HakeemColors.Primary500,
)

@Composable
fun AppointmentCard(
    data: AppointmentData,
    modifier: Modifier = Modifier
) {
    val colors = LocalHakeemColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBackground,
        shadowElevation = 2.dp,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Type badge
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = data.accentColor.copy(alpha = 0.1f)
            ) {
                Text(
                    data.typeLabel,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = data.accentColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                data.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(12.dp))

            // Doctor row
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar circle
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.primarySubtle),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        data.doctorName.take(1),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        data.doctorName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary
                    )
                    Text(
                        data.specialization,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Divider(color = colors.borderSoft)
            Spacer(Modifier.height(10.dp))

            // Bottom row: date, time, status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = colors.textMuted
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        data.date,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.width(12.dp))
                    Icon(
                        Icons.Outlined.AccessTime,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = colors.textMuted
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        data.timeRange,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = data.statusColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        data.status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = data.statusColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

// ─── Service Card ───────────────────────────────────────────────────────────

data class ServiceData(
    val name: String,
    val icon: ImageVector,
    val doctorCount: Int,
    val accentColor: Color
)

@Composable
fun ServiceCard(
    data: ServiceData,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val colors = LocalHakeemColors.current
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBackground,
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(data.accentColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    data.icon,
                    contentDescription = data.name,
                    tint = data.accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                data.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "${data.doctorCount} doctors",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
        }
    }
}

// ─── Circular Medication Progress ───────────────────────────────────────────

@Composable
fun CircularMedicationProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    strokeWidth: Dp = 5.dp,
    trackColor: Color = LocalHakeemColors.current.borderDefault,
    progressColor: Color = LocalHakeemColors.current.primary
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(800),
        label = "medProgress"
    )

    Canvas(modifier = modifier.size(size)) {
        val stroke = strokeWidth.toPx()
        val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
        val topLeft = Offset(stroke / 2, stroke / 2)

        // Track
        drawArc(
            color = trackColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        // Progress
        drawArc(
            color = progressColor,
            startAngle = -90f,
            sweepAngle = 360f * animatedProgress,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
    }
}

// ─── Treatment Card ─────────────────────────────────────────────────────────

data class TreatmentData(
    val medicationName: String,
    val dose: String,
    val progress: Float,             // 0..1
    val taken: Int,
    val total: Int,
    val progressColor: Color = HakeemColors.Primary500
)

@Composable
fun TreatmentCard(
    data: TreatmentData,
    modifier: Modifier = Modifier
) {
    val colors = LocalHakeemColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBackground,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular progress
            Box(contentAlignment = Alignment.Center) {
                CircularMedicationProgress(
                    progress = data.progress,
                    progressColor = data.progressColor
                )
                Text(
                    "${(data.progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    fontSize = 11.sp
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    data.medicationName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    data.dose,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${data.taken}/${data.total}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primary
                )
                Text(
                    "taken",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )
            }
        }
    }
}

// ─── Transaction Row ────────────────────────────────────────────────────────

data class TransactionData(
    val doctorName: String,
    val service: String,
    val date: String,
    val price: String
)

@Composable
fun TransactionRow(
    data: TransactionData,
    modifier: Modifier = Modifier
) {
    val colors = LocalHakeemColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(colors.primarySubtle),
            contentAlignment = Alignment.Center
        ) {
            Text(
                data.doctorName.take(1),
                style = MaterialTheme.typography.labelMedium,
                color = colors.primary,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.width(12.dp))

        // Name + Service
        Column(modifier = Modifier.weight(1f)) {
            Text(
                data.doctorName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary
            )
            Text(
                data.service,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
        }

        // Date
        Text(
            data.date,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        // Price
        Text(
            data.price,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary
        )

        // More menu
        IconButton(onClick = { }, modifier = Modifier.size(32.dp)) {
            Icon(
                Icons.Outlined.MoreVert,
                contentDescription = "More",
                tint = colors.textMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
