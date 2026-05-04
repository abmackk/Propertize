# Propertize - Android Property App

## Build & Run

```bash
export ANDROID_HOME=~/Android/Sdk
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
./gradlew assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`

## Session Resume Notes
- Last session: Project analysis complete, navigation type mismatch fixed (AuthScreen onLoginSuccess now accepts UserType parameter)
- Setup script created at `/home/odyssey/Work/Broker-app/setup-android-sdk.sh` - run if Android SDK not installed
- Next action: Run `bash setup-android-sdk.sh` then `./gradlew assembleDebug` to verify build
- Known issues to address after build succeeds:
  1. Filter chips (Furnished, New Construction, BHK, Bathrooms) have empty onClick handlers
  2. Property model missing bedrooms, bathrooms, bhk, furnished fields
  3. Broker model needs photo, rating, specialty fields
  4. Pagination not wired up (HomeViewModel has fields but repo loads all)
  5. Duplicate old files in `app/ui/` vs `app/src/main/java/com/propertize/app/ui/`
- Priority fixes: Wire up filter chips, add missing Property model fields, clean duplicates

## Key Commands

| Task | Command |
|------|---------|
| Debug APK | `./gradlew assembleDebug` |
| Release APK | `./gradlew assembleRelease` |

## Project Structure

- **Entry**: `MainActivity.kt` at `app/src/main/java/com/propertize/app/`
- **Source**: `app/src/main/java/com/propertize/app/`
- **Data**: Firebase Firestore (requires `app/google-services.json`)
- **DI**: Hilt (`AppModule.kt`)
- **Tests**: None currently configured

## Tech Stack

| Component | Version |
|-----------|---------|
| Kotlin | 1.9.22 |
| Compose BOM | 2024.02.00 |
| Compose Compiler | 1.5.8 |
| Hilt | 2.50 |
| Firebase BOM | 33.0.0 |
| AGP | 8.4.0 |

## Architecture

- Clean Architecture: `domain/` (models, repos), `data/` (Firebase, implementations), `ui/` (screens, components, viewmodels)
- Hilt modules in `di/AppModule.kt`
- Navigation via `ui/navigation/Screen.kt`
- Property model: `domain/model/Property.kt`

## Important Constraints

- JDK 17+ required (both source and target compatibility)
- minSdk 26, targetSdk 34
- `google-services.json` required at `app/google-services.json` for Firebase (not committed - uses Firebase Auth + Firestore)
- Login is bypassed (app loads directly to property listings)

## Firestore Collections

- `properties` - Property listings (flat, plot, house)
- `brokers` - Broker contacts

## Testing

- Unit tests use JUnit 4
- Android instrumented tests use Espresso
- No test task exposed in gradle - run via Android Studio or manually with `./gradlew test` (if available for this project)