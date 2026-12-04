# AAR metadata mismatch fix (v0.3.1)

## Error

Android Studio reported 26 `checkDebugAarMetadata` errors because
`androidx.compose.*:1.12.1` and `androidx.lifecycle:*:2.11.0` require
`compileSdk >= 37` and Android Gradle Plugin >= 9.1.0. The project uses
`compileSdk=36` and AGP 8.11.1; the latter recommends SDK 36.

## Changes

File: `gradle/libs.versions.toml`

| Dependency | Previously | Now |
| --- | --- | --- |
| Compose BOM | 2026.09.00 | **2025.08.00** |
| Activity Compose | 1.13.0 | **1.11.0** |
| Lifecycle ViewModel Compose | 2.11.0 | **2.9.4** |
| Android Gradle Plugin | 8.11.1 | **8.11.1 (unchanged)** |
| Kotlin | 2.2.21 | **2.2.21 (unchanged)** |
| compileSdk | 36 | **36 (unchanged)** |
| targetSdk | 35 | **35 (unchanged)** |

The project deliberately avoids AGP 9 / SDK 37 migrations as they are not
needed for Module 1 UI functionality. Existing Kotlin code and UI screen
behaviors have not been changed by this dependency fix.

## Steps

1. Replace the old project with the full contents of v0.3.1, or apply the three version-catalog changes above.
2. Open `YouAbsorbAndroid` in Android Studio with JDK 17, SDK 36, and Gradle 8.13 available.
3. **Sync Project with Gradle Files**. Avoid automatic suggestions to bump Compose or Lifecycle to newer versions.
4. Run `gradle --refresh-dependencies :app:checkDebugAarMetadata :app:assembleDebug`.
   If a generated Gradle wrapper exists, substitute `./gradlew` for `gradle`.
5. If metadata checks still fail, inspect resolved versions with
   `gradle :app:dependencies --configuration debugRuntimeClasspath` and check
   for an external override that upgrades Compose to 1.12+ or Lifecycle to 2.11+.

`compileSdk` does **not** need to equal `targetSdk` or `minSdk`.

## Verification status

The exact root cause is confirmed by the supplied Android Studio log.
Dependency versions are aligned with the Android developer release documentation.
This environment lacks the Android SDK and Gradle; full `assembleDebug` remains
unverified here and must be run in Android Studio or CI.

Sources:
- https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler
- https://android-developers.googleblog.com/2025/08/whats-new-in-jetpack-compose-august-25-release.html
- https://developer.android.com/jetpack/androidx/releases/activity
- https://developer.android.com/jetpack/androidx/releases/lifecycle
