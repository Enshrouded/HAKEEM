package com.healthauto.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.healthauto.model.UserProfile
import com.healthauto.model.UserProfileRepository
import com.healthauto.ui.theme.MinimalColors
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import android.app.Application

class UserProfileViewModel(app: Application) : AndroidViewModel(app) {
    
    private val userProfileRepository = UserProfileRepository(app)

    val profile = userProfileRepository.profile.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        userProfileRepository.profile.value
    )

    fun saveProfile(profile: UserProfile) {
        userProfileRepository.saveProfile(profile)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    onBack: () -> Unit,
    viewModel: UserProfileViewModel = viewModel()
) {
    val currentProfile by viewModel.profile.collectAsState()

    // Local mutable state for editing
    var name by remember(currentProfile) { mutableStateOf(currentProfile.name) }
    var ageStr by remember(currentProfile) { mutableStateOf(if (currentProfile.age > 0) currentProfile.age.toString() else "") }
    var heightStr by remember(currentProfile) { mutableStateOf(if (currentProfile.heightCm > 0f) currentProfile.heightCm.toString() else "") }
    var weightStr by remember(currentProfile) { mutableStateOf(if (currentProfile.weightKg > 0f) currentProfile.weightKg.toString() else "") }
    var stepGoal by remember(currentProfile) { mutableFloatStateOf(currentProfile.dailyStepGoal.toFloat()) }

    // Live preview of BMI based on edited inputs
    val previewBmi = remember(heightStr, weightStr) {
        val h = heightStr.toFloatOrNull() ?: 0f
        val w = weightStr.toFloatOrNull() ?: 0f
        if (h > 0f && w > 0f) {
            w / ((h / 100f) * (h / 100f))
        } else 0f
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", color = MinimalColors.TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back", tint = MinimalColors.TextSecondary)
                    }
                },
                actions = {
                    TextButton(onClick = {
                        val newProfile = UserProfile(
                            name = name,
                            age = ageStr.toIntOrNull() ?: 0,
                            heightCm = heightStr.toFloatOrNull() ?: 0f,
                            weightKg = weightStr.toFloatOrNull() ?: 0f,
                            dailyStepGoal = stepGoal.toInt(),
                            gender = currentProfile.gender
                        )
                        viewModel.saveProfile(newProfile)
                        onBack()
                    }) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save", fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MinimalColors.Background)
            )
        },
        containerColor = MinimalColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // Avatar Header
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(MinimalColors.PrimarySubtle, CircleShape)
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(40.dp), tint = MinimalColors.Primary)
            }

            // Basic Info Section
            Text("Personal Details", style = MaterialTheme.typography.titleMedium, color = MinimalColors.TextPrimary)

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MinimalColors.Primary,
                    unfocusedBorderColor = MinimalColors.OutlineLight
                )
            )

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = ageStr,
                    onValueChange = { ageStr = it },
                    label = { Text("Age") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = heightStr,
                    onValueChange = { heightStr = it },
                    label = { Text("Height (cm)") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            OutlinedTextField(
                value = weightStr,
                onValueChange = { weightStr = it },
                label = { Text("Weight (kg)") },
                modifier = Modifier.fillMaxWidth(0.5f).padding(end = 8.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp)
            )

            // BMI Preview Card
            if (previewBmi > 0f) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MinimalColors.PurpleSubtle
                ) {
                    val category = when {
                        previewBmi < 18.5f -> "Underweight"
                        previewBmi < 25f -> "Normal weight"
                        previewBmi < 30f -> "Overweight"
                        else -> "Obese"
                    }
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Body Mass Index (BMI)", style = MaterialTheme.typography.labelMedium, color = MinimalColors.Purple)
                            Text(String.format("%.1f", previewBmi), style = MaterialTheme.typography.headlineMedium, color = MinimalColors.Purple, fontWeight = FontWeight.Bold)
                            Text(category, style = MaterialTheme.typography.bodyMedium, color = MinimalColors.TextSecondary)
                        }
                    }
                }
            }

            Divider(color = MinimalColors.OutlineLight)

            // Step Goal Section
            Text("Activity Goals", style = MaterialTheme.typography.titleMedium, color = MinimalColors.TextPrimary)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MinimalColors.Surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MinimalColors.OutlineLight)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.DirectionsWalk, contentDescription = null, tint = MinimalColors.Primary, modifier = Modifier.size(20.dp))
                        Text("Daily Step Goal", style = MaterialTheme.typography.titleSmall, color = MinimalColors.TextPrimary)
                    }
                    Spacer(Modifier.height(16.dp))
                    
                    Text(
                        "${stepGoal.toInt()} steps",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MinimalColors.Primary,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    
                    Slider(
                        value = stepGoal,
                        onValueChange = { stepGoal = it },
                        valueRange = 1000f..20000f,
                        steps = 19,
                        colors = SliderDefaults.colors(
                            thumbColor = MinimalColors.Primary,
                            activeTrackColor = MinimalColors.Primary,
                            inactiveTrackColor = MinimalColors.PrimarySubtle
                        )
                    )
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}
