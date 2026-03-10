package com.healthauto.model

import android.content.Context
import android.content.SharedPreferences
import com.healthauto.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * UserProfile
 *
 * Represents the user's basic health details.
 */
data class UserProfile(
    val name: String = "",
    val age: Int = 0,
    val gender: String = "Not specified",
    val heightCm: Float = 0f,
    val weightKg: Float = 0f,
    val dailyStepGoal: Int = 10_000
) {
    val bmi: Float
        get() {
            if (heightCm <= 0f || weightKg <= 0f) return 0f
            val heightM = heightCm / 100f
            return weightKg / (heightM * heightM)
        }

    val bmiCategory: String
        get() = when {
            bmi < 18.5f -> "Underweight"
            bmi < 25f -> "Normal weight"
            bmi < 30f -> "Overweight"
            bmi > 0f -> "Obese"
            else -> "N/A"
        }
}

/**
 * UserProfileRepository
 *
 * A lightweight repository using SharedPreferences to store the user profile.
 * Exposes the profile as a StateFlow for reactive UI updates.
 */
class UserProfileRepository(private val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_profile_prefs", Context.MODE_PRIVATE)

    private val _profile = MutableStateFlow(loadProfile())
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()

    private fun loadProfile(): UserProfile {
        return UserProfile(
            name = prefs.getString("name", "") ?: "",
            age = prefs.getInt("age", 0),
            gender = prefs.getString("gender", "Not specified") ?: "Not specified",
            heightCm = prefs.getFloat("heightCm", 0f),
            weightKg = prefs.getFloat("weightKg", 0f),
            dailyStepGoal = prefs.getInt("dailyStepGoal", 10_000)
        )
    }

    fun saveProfile(newProfile: UserProfile) {
        prefs.edit().apply {
            putString("name", newProfile.name)
            putInt("age", newProfile.age)
            putString("gender", newProfile.gender)
            putFloat("heightCm", newProfile.heightCm)
            putFloat("weightKg", newProfile.weightKg)
            putInt("dailyStepGoal", newProfile.dailyStepGoal)
            apply()
        }
        _profile.value = newProfile
    }
}
