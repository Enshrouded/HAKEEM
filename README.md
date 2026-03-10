# AI Healthcare Assistant — Android Auto

A production-ready **Android Auto app** built in **Kotlin** that monitors your
health in real time while you drive, powered by the **Anthropic Claude API**.

---

## Architecture

```
HealthCarAppService          ← Android Auto entry point (bound by the car host)
    └── HealthSession        ← Manages screen lifecycle & back stack
         └── HomeScreen      ← Main dashboard (PaneTemplate)
              ├── VitalsDetailScreen    (ListTemplate)
              ├── VoiceQueryScreen      (PaneTemplate + voice)
              ├── MedicationScreen      (ListTemplate)
              └── EmergencyScreen       (PaneTemplate + ACTION_CALL)

HealthMonitorService         ← Foreground service — runs even off Auto screens
    ├── HealthRepository     ← Health Connect + BLE vitals aggregation
    └── AIHealthRepository   ← Anthropic Claude API calls
```

---

## Setup

### 1. Prerequisites
- Android Studio Hedgehog or newer
- Android Auto Desktop Head Unit (DHU) emulator — [install guide](https://developer.android.com/training/cars/testing/dhu)
- Anthropic API key

### 2. API Key

Add to `local.properties` (never commit this file):
```
ANTHROPIC_API_KEY=sk-ant-your-key-here
```

In `app/build.gradle.kts` add inside `android { defaultConfig { ... } }`:
```kotlin
buildConfigField(
    "String", "ANTHROPIC_API_KEY",
    "\"${project.properties["ANTHROPIC_API_KEY"]}\""
)
```

Then in `AIHealthRepository.kt` change:
```kotlin
private val apiKey = "YOUR_ANTHROPIC_API_KEY"
```
to:
```kotlin
private val apiKey = BuildConfig.ANTHROPIC_API_KEY
```

### 3. Run on DHU Emulator

```bash
# 1. Build and install the app on a phone (or emulator)
./gradlew installDebug

# 2. In a separate terminal, start the DHU
$ANDROID_HOME/extras/google/auto/desktop-head-unit

# 3. On the phone, open Android Auto and the app will appear
```

### 4. Run on Real Android Auto
- Plug your phone into a car with Android Auto
- The "Health Assistant" app will appear in the car's app launcher

---

## Key Files

| File | Purpose |
|------|---------|
| `HealthCarAppService.kt` | Android Auto entry point — **start here** |
| `HealthSession.kt` | Creates the first screen |
| `HomeScreen.kt` | Main dashboard with live vitals + AI status |
| `VitalsDetailScreen.kt` | Detailed vitals list |
| `VoiceQueryScreen.kt` | AI voice Q&A |
| `MedicationScreen.kt` | Medication schedule & guidance |
| `EmergencyScreen.kt` | SOS — 911 call + location SMS |
| `AIHealthRepository.kt` | Claude API integration |
| `HealthRepository.kt` | Vitals aggregation (Health Connect + BLE) |
| `HealthMonitorService.kt` | Background foreground service |

---

## Android Auto Rules (Important)

The Car App Library enforces these limits automatically:

| Rule | Limit |
|------|-------|
| Actions per Pane | Max **4** |
| List items (API level 1) | Max **6** |
| Custom drawing | ❌ Not allowed — use templates only |
| Direct mic access | ❌ Use CarVoiceInteractionSession |
| Emergency calls (911) | ✅ Always allowed |

---

## Replacing Simulated Data with Real Sensors

### Health Connect (stored vitals)
```kotlin
val client = HealthConnectClient.getOrCreate(context)
val request = ReadRecordsRequest(
    recordType = HeartRateRecord::class,
    timeRangeFilter = TimeRangeFilter.between(start, end)
)
val records = client.readRecords(request).records
val latestHR = records.lastOrNull()?.samples?.lastOrNull()?.beatsPerMinute?.toInt()
```

### BLE Wearable (real-time stream)
```kotlin
// Add dependency: no.nordicsemi.android:ble:2.7.5
class HeartRateManager(ctx: Context) : BleManager(ctx) {
    // Implement GATT characteristic reads for
    // UUID: 00002a37-0000-1000-8000-00805f9b34fb (Heart Rate Measurement)
}
```

---

## Medical Disclaimer

This app is for informational purposes only and is **not a medical device**.
It does not replace professional medical advice, diagnosis, or treatment.
Always consult a qualified healthcare provider for medical decisions.
