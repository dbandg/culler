# Culler

Android app project built with Gradle and Kotlin.

## Project structure

- `app/` - Android application module
- `app/src/main/` - application source and resources
- `app/build.gradle.kts` - module Gradle configuration
- `build.gradle.kts` - root Gradle configuration
- `gradle/` - dependency version and wrapper configuration

## Build

From the repository root:

```bash
./gradlew assembleDebug
./gradlew assembleRelease
```

The build output APKs are located at:

- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release.apk`

## Signing

The current `release` build type uses the debug signing config from the Android Gradle plugin. For production releases, replace the signing config with a dedicated keystore and secure passwords.

## Notes

- Compile SDK: 34
- Minimum SDK: 24
- Kotlin target JVM: 17
