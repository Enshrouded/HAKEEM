package com.healthauto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.healthauto.screen.DashboardScreen
import com.healthauto.screen.EmergencyScreen
import com.healthauto.screen.HomeScreen
import com.healthauto.screen.MedicationScreen
import com.healthauto.screen.PlaceholderScreen
import com.healthauto.screen.SymptomCheckerScreen
import com.healthauto.screen.UserProfileScreen
import com.healthauto.screen.VitalsDetailScreen
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import android.Manifest
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.LaunchedEffect
import com.healthauto.screen.VoiceQueryScreen
import com.healthauto.ui.theme.HealthAutoTheme

/**
 * MainActivity – the single Activity that hosts all Compose screens.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HealthAssistantApp()
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun HealthAssistantApp() {
    val systemDark = isSystemInDarkTheme()
    var isDark by remember { mutableStateOf(systemDark) }

    HealthAutoTheme(darkTheme = isDark) {
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            permissions.add(Manifest.permission.ACTIVITY_RECOGNITION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val permissionState = rememberMultiplePermissionsState(permissions)

        LaunchedEffect(Unit) {
            permissionState.launchMultiplePermissionRequest()
        }

        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = "dashboard") {

            // ── Dashboard (start) ───
            composable("dashboard") {
                DashboardScreen(
                    isDark       = isDark,
                    onToggleDark = { isDark = !isDark },
                    onNavigate   = { route -> navController.navigate(route) },
                )
            }

            // ── Existing screens ───
            composable("home") {
                HomeScreen(
                    onProfileClick      = { navController.navigate("profile") },
                    onVitalsClick       = { navController.navigate("vitals") },
                    onMedicationsClick  = { navController.navigate("medications") },
                    onVoiceQueryClick   = { navController.navigate("voice") },
                    onEmergencyClick    = { navController.navigate("emergency") },
                    onSymptomsClick     = { navController.navigate("symptoms") }
                )
            }
            composable("profile")     { UserProfileScreen(onBack = { navController.popBackStack() }) }
            composable("vitals")      { VitalsDetailScreen(onBack = { navController.popBackStack() }) }
            composable("medications") { MedicationScreen(onBack = { navController.popBackStack() }) }
            composable("voice")       { VoiceQueryScreen(onBack = { navController.popBackStack() }) }
            composable("emergency")   { EmergencyScreen(onBack = { navController.popBackStack() }) }
            composable("symptoms")    { SymptomCheckerScreen(onBack = { navController.popBackStack() }) }

            // ── Placeholder screens for drawer nav items ───
            composable("calendar") {
                PlaceholderScreen(
                    title = "Calendar",
                    icon  = Icons.Outlined.CalendarMonth,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("doctors") {
                PlaceholderScreen(
                    title = "Doctors",
                    icon  = Icons.Outlined.LocalHospital,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("chats") {
                PlaceholderScreen(
                    title = "Chats",
                    icon  = Icons.Outlined.Chat,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("therapy") {
                PlaceholderScreen(
                    title = "Online Therapy",
                    icon  = Icons.Outlined.Psychology,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("balance") {
                PlaceholderScreen(
                    title = "Balance",
                    icon  = Icons.Outlined.AccountBalanceWallet,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("settings") {
                PlaceholderScreen(
                    title = "Settings",
                    icon  = Icons.Outlined.Settings,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
