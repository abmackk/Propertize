# Propertize - Android Property App

## RESUME MECHANISM
**When the user says "resume"**: Read `STATE.md` at project root first. It contains the `NEXT ACTION` to execute.

## Build & Run

```bash
export ANDROID_HOME=~/Android/Sdk
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
./gradlew assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`

## Session Resume Notes
- All phases 1-7 COMPLETE
- All known issues resolved (Firebase deprecations + client-side pagination + quality polish)
- 69 unit tests total, all passing
- Unit tests at: `app/src/test/java/com/propertize/app/`
  - `domain/model/PropertyModelTest.kt` (5 tests)
  - `domain/model/BrokerModelTest.kt` (2 tests)
  - `data/model/PropertyDtoMappingTest.kt` (8 tests)
  - `data/model/BrokerDtoMappingTest.kt` (6 tests)
  - `ui/screens/home/FilterLogicTest.kt` (10 tests)
  - `ui/screens/home/HomeViewModelFilterTest.kt` (12 tests)
  - `ui/screens/home/HomeScreenComposeTest.kt` (15 tests)
  - `integration/FilterPipelineIntegrationTest.kt` (12 tests) + 2 (2 dummy)

## Resolved Issues
1. Filter chips (Furnished, New Construction, BHK, Bathrooms) now wired to ViewModel
2. Map screen back navigation made optional for bottom nav tabs
3. All bottom nav screens (Map, Alerts, Recommendations, Brokers) use optional onBackClick
4. Error handling improved with ErrorStateView and retryLoad in HomeViewModel
5. ProGuard/R8 rules configured with proguard-rules.pro, release build minified
6. Compose UI tests and integration tests added (56 total tests)
7. **Phase 7: Quality & Polish** - 15 improvements applied (see changelog)

## Remaining Known Issues
- None. All known issues resolved.

## Latest Session Changelog
- **Firebase deprecation warnings fixed**: Replaced `doc.getString()`, `getLong()`, `getBoolean()`, `getDouble()` with `doc.get("field", Type::class.java)`. Removed `@file:Suppress("DEPRECATION")`
- **Cursor-based pagination implemented**: `getPropertiesPage()` now uses `startAfter(DocumentSnapshot)`. `Paginator` tracks `DocumentSnapshot?` cursor. `PaginatedResult` created.
- **Phase 7: Quality & Polish** - 15 improvements applied:
  - Extracted duplicate DocumentSnapshot → PropertyDto mapping into `toPropertyDto()`/`toBrokerDto()` helpers
  - Wired `BrokerListingsViewModel` to real broker data instead of dummy brokers
  - Consolidated 7 DataStores into 1 (`propertize_data`) in `UserRepositoryImpl`
  - Created `MortgageCalculatorViewModel` with proper `StateFlow<UiState>` pattern
  - Wired `NetworkMonitor` → `HomeViewModel.isOffline` → `NetworkStatusBanner` in HomeScreen
  - Enabled Firestore offline persistence via `FirebaseFirestoreSettings`
  - Created `SearchPresetsScreen` UI with navigation route
  - Fixed Map camera default to use first property location instead of hardcoded Delhi
  - Added "Calculate EMI" button in PropertyDetailScreen passing `initialPrice`
  - Removed unused `CALL_PHONE` permission from AndroidManifest
  - Removed unused `firebase-storage-ktx` dependency
  - Added Splash Screen theme (`Theme.Propertize.Splash`)
  - Added `firestore.rules` and `firestore.indexes.json` for production deployment
  - Added 13 new data-layer DTO mapping tests (PropertyDto 8 + BrokerDto 5)
  - Updated count: **69 unit tests total**

## Key Commands

| Task | Command |
|------|---------|
| Debug APK | `./gradlew assembleDebug` |
| Release APK | `./gradlew assembleRelease` |
| Unit Tests | `./gradlew testDebugUnitTest` |

## Project Structure

- **Entry**: `MainActivity.kt` at `app/src/main/java/com/propertize/app/`
- **Source**: `app/src/main/java/com/propertize/app/`
- **Data**: Firebase Firestore (requires `app/google-services.json`)
- **DI**: Hilt (`AppModule.kt`)
- **Tests**: `app/src/test/java/com/propertize/app/` (69 unit tests)

## Tech Stack

| Component | Version |
|-----------|---------|
| Kotlin | 1.9.22 |
| Compose BOM | 2024.02.00 |
| Compose Compiler | 1.5.8 |
| Hilt | 2.50 |
| Firebase BOM | 33.0.0 |
| AGP | 8.4.0 |
| Coil | 2.5.0 |

## Architecture

- Clean Architecture: `domain/` (models, repos), `data/` (Firebase, implementations), `ui/` (screens, components, viewmodels)
- Hilt modules in `di/AppModule.kt`
- Navigation via `ui/navigation/Screen.kt` + `PropertizeNavigation.kt`
- Pagination via `util/Pagination.kt` Paginator class
- Image caching via `ImageLoaderFactory` in `PropertizeApplication`
- Dark theme wired to `UserRepository.getThemeMode()` (DataStore persistence)

## Important Constraints

- JDK 17+ required (both source and target compatibility)
- minSdk 26, targetSdk 34
- `google-services.json` required at `app/google-services.json` for Firebase (not committed)
- Login is bypassed (app loads directly to property listings)

## Firestore Collections

- `properties` - Property listings (flat, plot, house) with new fields: bedrooms, bathrooms, bhk, furnished, amenities, createdAt
- `brokers` - Broker contacts with new fields: photoUrl, rating, reviewCount, specialty, bio, activeListings

## Firestore Configuration

- `firestore.rules` - Security rules with authenticated access patterns
- `firestore.indexes.json` - Composite indexes for createdAt DESC, brokerId + createdAt, type + createdAt

## Testing

- Unit tests use JUnit 4
- 69 unit tests total, all passing
- Android instrumented tests use Espresso (not yet configured)

## Current Progress Summary
- ✅ Phase 1: Foundation (clean build, duplicates removed, git+CI)
- ✅ Phase 2: Data layer (unified repos, auth fix, AddPropertyViewModel, new methods)
- ✅ Phase 3: Models + UI (Property/Broker extended, dark theme, Map screen wired)
- ✅ Phase 4: Optimization (real pagination, Coil image caching)
- ✅ Phase 5: Testing (56 tests: unit + Compose UI + integration)
- ✅ Phase 6: Release (error handling, ProGuard, documentation)
- ✅ Phase 7: Quality & Polish (15 improvements applied)