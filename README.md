# HAKEEM

An Android phone prototype built with Kotlin and Jetpack Compose. The app demonstrates a dashboard with simulated vitals, a local symptom questionnaire and optional Gemini-generated responses. Use fictional data only. The project has not been clinically validated and should not guide medical decisions.

## Follow one interaction

1. [MainActivity](app/src/main/java/com/healthauto/MainActivity.kt) creates the navigation graph and starts at the dashboard.
2. The [symptom checker](app/src/main/java/com/healthauto/screen/SymptomCheckerScreen.kt) loads the first question for a selected symptom and follows the chosen answer to the next question.
3. [TriageEngine](app/src/main/java/com/healthauto/triage/TriageEngine.kt) implements the local decision rules. Inspect `getFirstQuestion`, `getQuestion` and `calculateResult` to trace a path.
4. [AIHealthRepository](app/src/main/java/com/healthauto/repository/AIHealthRepository.kt) handles optional network requests. The questionnaire rules are separate from generated text.

## Project layout

| Path | Responsibility |
| --- | --- |
| [settings.gradle.kts](settings.gradle.kts) | Includes the single Android application module, `:app`. |
| [app/build.gradle.kts](app/build.gradle.kts) | SDK levels, build configuration and libraries. |
| [App manifest](app/src/main/AndroidManifest.xml) | Launcher activity, foreground service, receiver and permissions. |
| [screen](app/src/main/java/com/healthauto/screen/) | Compose screens for the dashboard, profile, medication and questionnaire flows. |
| [HealthRepository](app/src/main/java/com/healthauto/repository/HealthRepository.kt) | Emits simulated vitals every five seconds. |
| [UserProfile](app/src/main/java/com/healthauto/model/UserProfile.kt) | Local profile storage using SharedPreferences and StateFlow. |
| [SmartStepTracker](app/src/main/java/com/healthauto/tracking/SmartStepTracker.kt) | Step tracking logic. |

The build uses `app/src/main`. The Kotlin files and manifest at the repository root are earlier experiments outside the app source set. In particular, the root car-service file does not make the current app an Android Auto build.

## Build a local demo

Use Android Studio with support for Android Gradle Plugin 9.0.1, JDK 17, Android SDK Platform 35 and a device or emulator running Android 8.0 (API 26) or newer. The project includes a Gradle 9.2.1 wrapper and a Windows launcher.

1. Open the repository root in Android Studio. Use your own SDK location. Start with a fresh local configuration and leave the optional API key blank.
2. Sync Gradle. In PowerShell at the repository root, run the following checks.

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:lintDebug
```

3. After a successful build, launch the app on an emulator. Check that the dashboard opens, a fictional profile survives a restart and questionnaire choices lead to the expected follow-up questions. Network-backed responses require separate configuration.

**Build status.** Earlier build records include both a successful task and a compilation failure involving Hilt and Kotlin metadata. If the compiler reports metadata 2.2.0 with a maximum of 2.1.0, check the Hilt processor and Kotlin version pairing in the [root build file](build.gradle.kts). A clean debug build and device run still need verification.

## Configuration and privacy

- [local.properties.example](local.properties.example) documents the optional property. Keep Android Studio’s SDK location on your machine. Never reuse credentials from a previous checkout or commit.
- The current build copies `GEMINI_API_KEY` into `BuildConfig`. Leave it empty for source review and offline tests. A key embedded in an APK can be extracted. Keep any configured build private and move provider requests behind a server before distribution.
- Do not share personal records, device logs or configuration files. Check `git status` before committing. Ignore rules do not protect files Git already tracks.
- Several navigation routes are placeholders. The simulated readings do not establish a live Health Connect or Bluetooth integration.

