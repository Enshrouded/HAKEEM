package com.healthauto.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.healthauto.ui.theme.HakeemColors
import com.healthauto.ui.theme.LocalHakeemColors

// ─── Navigation Drawer Content ──────────────────────────────────────────────

data class NavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

val navItems = listOf(
    NavItem("Dashboard",       Icons.Outlined.Dashboard,          "dashboard"),
    NavItem("Profile",         Icons.Outlined.Person,             "profile"),
    NavItem("Vitals",          Icons.Outlined.MonitorHeart,       "vitals"),
    NavItem("Medications",     Icons.Outlined.Medication,         "medications"),
    NavItem("Ask AI",          Icons.Outlined.RecordVoiceOver,    "voice"),
    NavItem("Symptom Checker", Icons.Outlined.Healing,            "symptoms"),
    NavItem("Emergency / SOS", Icons.Outlined.Warning,            "emergency"),
    NavItem("Calendar",        Icons.Outlined.CalendarMonth,      "calendar"),
    NavItem("Doctors",         Icons.Outlined.LocalHospital,      "doctors"),
    NavItem("Chats",           Icons.AutoMirrored.Outlined.Chat,  "chats"),
    NavItem("Online Therapy",  Icons.Outlined.Psychology,         "therapy"),
    NavItem("Balance",         Icons.Outlined.AccountBalanceWallet,"balance"),
    NavItem("Settings",        Icons.Outlined.Settings,           "settings"),
)

@Composable
fun HakeemDrawerContent(
    currentRoute: String = "dashboard",
    onNavigate: (String) -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val colors = LocalHakeemColors.current

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(280.dp)
            .background(colors.sidebarBackground)
            .padding(vertical = 24.dp, horizontal = 16.dp)
    ) {
        // ── Logo ───
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                "HAKEEM",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = HakeemColors.Primary500,
                letterSpacing = 1.sp
            )
        }

        Spacer(Modifier.height(32.dp))

        // ── Nav Items ───
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            navItems.forEach { item ->
                val isActive = currentRoute == item.route
                NavigationItem(
                    label = item.label,
                    icon = item.icon,
                    isActive = isActive,
                    onClick = { onNavigate(item.route) }
                )
                Spacer(Modifier.height(4.dp))
            }
        }

        // ── Log Out ───
        NavigationItem(
            label = "Log Out",
            icon = Icons.AutoMirrored.Outlined.ExitToApp,
            isActive = false,
            onClick = onLogout,
            isDanger = true
        )
    }
}

@Composable
private fun NavigationItem(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    onClick: () -> Unit,
    isDanger: Boolean = false
) {
    val colors = LocalHakeemColors.current
    val bgColor = when {
        isActive -> HakeemColors.Primary50
        else -> colors.sidebarBackground
    }
    val contentColor = when {
        isDanger -> HakeemColors.Danger
        isActive -> HakeemColors.Primary500
        else -> colors.textSecondary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(22.dp)
        )
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
            color = contentColor
        )
    }
}
