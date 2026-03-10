package com.healthauto.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.healthauto.ui.theme.HakeemColors
import com.healthauto.ui.theme.LocalHakeemColors
import kotlinx.coroutines.launch

// ─── Sample Data ────────────────────────────────────────────────────────────

private val sampleAppointments = listOf(
    AppointmentData(
        typeLabel = "Checkup",
        title = "General Health Checkup",
        doctorName = "Dr. Sarah Mitchell",
        specialization = "General Physician",
        date = "Mar 15, 2026",
        timeRange = "09:00 – 09:30",
        status = "Confirmed",
        statusColor = HakeemColors.Success,
        accentColor = HakeemColors.Primary500
    ),
    AppointmentData(
        typeLabel = "Follow-up",
        title = "Cardiology Review",
        doctorName = "Dr. James Park",
        specialization = "Cardiologist",
        date = "Mar 18, 2026",
        timeRange = "14:00 – 14:45",
        status = "Pending",
        statusColor = HakeemColors.Warning,
        accentColor = HakeemColors.Info
    )
)

private val sampleServices = listOf(
    ServiceData("Cardiology",      Icons.Outlined.FavoriteBorder,  12, HakeemColors.Danger),
    ServiceData("Dental",          Icons.Outlined.Mood,            8,  HakeemColors.Primary500),
    ServiceData("Ophthalmology",   Icons.Outlined.RemoveRedEye,    6,  HakeemColors.Info),
    ServiceData("Otolaryngology",  Icons.Outlined.Hearing,         5,  HakeemColors.Warning),
)

private val sampleTreatments = listOf(
    TreatmentData(
        medicationName = "Famotidine",
        dose = "20mg · 3 times daily",
        progress = 0.7f,
        taken = 14,
        total = 20,
        progressColor = HakeemColors.Primary500
    ),
    TreatmentData(
        medicationName = "Pravastatin",
        dose = "40mg · 1 time daily",
        progress = 0.85f,
        taken = 17,
        total = 20,
        progressColor = HakeemColors.Info
    )
)

private val sampleTransactions = listOf(
    TransactionData("Dr. Sarah Mitchell", "Consultation", "Mar 10, 2026", "$120"),
    TransactionData("Dr. James Park",     "ECG Test",     "Mar 08, 2026", "$85"),
    TransactionData("Dr. Emily Chen",     "Dental Clean", "Mar 05, 2026", "$95"),
    TransactionData("Dr. Omar Hassan",    "Eye Exam",     "Feb 28, 2026", "$110"),
)

// ─── Dashboard Screen ───────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    isDark: Boolean = false,
    onToggleDark: () -> Unit = {},
    onNavigate: (route: String) -> Unit = {},
) {
    val colors = LocalHakeemColors.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = colors.sidebarBackground,
                modifier = Modifier.width(280.dp)
            ) {
                HakeemDrawerContent(
                    currentRoute = "dashboard",
                    onNavigate = { route ->
                        scope.launch { drawerState.close() }
                        if (route != "dashboard") {
                            onNavigate(route)
                        }
                    },
                    onLogout = { /* handle */ }
                )
            }
        }
    ) {
        Scaffold(
            containerColor = colors.appBackground,
            topBar = {
                DashboardTopBar(
                    isDark = isDark,
                    onToggleDark = onToggleDark,
                    onMenuClick = { scope.launch { drawerState.open() } }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // ── Appointments ───
                SectionHeader("Upcoming Appointments")
                sampleAppointments.forEach { appt ->
                    AppointmentCard(data = appt)
                }

                // ── Services ───
                SectionHeader("Services")
                // 2-column grid
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (i in sampleServices.indices step 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ServiceCard(
                                data = sampleServices[i],
                                modifier = Modifier.weight(1f)
                            )
                            if (i + 1 < sampleServices.size) {
                                ServiceCard(
                                    data = sampleServices[i + 1],
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                // ── Treatments ───
                SectionHeader("Treatment Progress")
                sampleTreatments.forEach { treatment ->
                    TreatmentCard(data = treatment)
                }

                // ── Transactions ───
                SectionHeader("Recent Transactions")
                Surface(
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                    color = colors.cardBackground,
                    shadowElevation = 1.dp
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                        // Table header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Doctor", style = MaterialTheme.typography.labelSmall, color = colors.textMuted, modifier = Modifier.weight(1.5f))
                            Text("Date",    style = MaterialTheme.typography.labelSmall, color = colors.textMuted, modifier = Modifier.weight(1f))
                            Text("Price",   style = MaterialTheme.typography.labelSmall, color = colors.textMuted, modifier = Modifier.weight(0.6f))
                            Spacer(Modifier.width(32.dp))
                        }
                        HorizontalDivider(color = colors.borderSoft)

                        sampleTransactions.forEach { transaction ->
                            TransactionRow(data = transaction)
                            HorizontalDivider(color = colors.borderSoft)
                        }
                    }
                }

                // ── Profile Panel (below on phone) ───
                Spacer(Modifier.height(8.dp))
                Text(
                    "Your Profile",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                ProfilePanel()

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// ─── Top Bar ────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardTopBar(
    isDark: Boolean,
    onToggleDark: () -> Unit,
    onMenuClick: () -> Unit
) {
    val colors = LocalHakeemColors.current
    TopAppBar(
        title = {
            Text(
                "Dashboard",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
        },
        navigationIcon = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    Icons.Rounded.Menu,
                    contentDescription = "Menu",
                    tint = colors.textPrimary
                )
            }
        },
        actions = {
            IconButton(onClick = { }) {
                Icon(Icons.Outlined.Search, contentDescription = "Search", tint = colors.textSecondary)
            }
            IconButton(onClick = { }) {
                BadgedBox(
                    badge = {
                        Badge(containerColor = HakeemColors.Danger) {
                            Text("3")
                        }
                    }
                ) {
                    Icon(Icons.Outlined.Notifications, contentDescription = "Notifications", tint = colors.textSecondary)
                }
            }
            IconButton(onClick = onToggleDark) {
                Icon(
                    if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = "Toggle theme",
                    tint = colors.textSecondary
                )
            }
            Spacer(Modifier.width(4.dp))
            Button(
                onClick = { },
                shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("New Appt", style = MaterialTheme.typography.labelMedium)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colors.appBackground,
            scrolledContainerColor = colors.cardBackground
        )
    )
}
