# Propertize - Development Plan & Session State

## Project Overview
- **Name**: Propertize - Android Property Listing App
- **Stack**: Kotlin 1.9.22, Jetpack Compose, MVVM + Clean Architecture, Firebase (Auth, Firestore, Storage), Hilt 2.50, Coil
- **Min SDK**: 26, **Target SDK**: 34, **JDK**: 17
- **Build**: `export ANDROID_HOME=~/Android/Sdk && ./gradlew assembleDebug`
- **SDK Setup Script**: `setup-android-sdk.sh` (in project root)

## Session State
- **Last Phase**: 0 (Planning complete)
- **Next Task**: Phase 1.1 (Remove duplicate old files)
- **Last Build**: ✅ PASS (18 warnings)
- **Known Issues**: See "Known Issues" section below
- **Pending Decisions**: None

## Phase Completion Log
| Phase | Status | Date | Notes |
|-------|--------|------|-------|
| 1.1: Remove duplicates | ⏳ Pending | | |
| 1.2: Fix syntax/deprecations | ⏳ Pending | | |
| 1.3: Git + CI | ⏳ Pending | | |
| 2.1: Unify data layer | ⏳ Pending | | |
| 2.2: Fix getCurrentUserId | ⏳ Pending | | |
| 2.3: Fix AddPropertyViewModel | ⏳ Pending | | |
| 2.4: Add repo methods | ⏳ Pending | | |
| 3.1: Extend Property model | ⏳ Pending | | |
| 3.2: Extend Broker model | ⏳ Pending | | |
| 3.3: Dark theme | ⏳ Pending | | |
| 3.4: Wire Map screen | ⏳ Pending | | |
| 4.1: Real pagination | ⏳ Pending | | |
| 4.2: Network optimization | ⏳ Pending | | |
| 5.1: Unit tests | ⏳ Pending | | |
| 5.2: Compose UI tests | ⏳ Pending | | |
| 5.3: Integration test | ⏳ Pending | | |
| 6.1: Error handling | ⏳ Pending | | |
| 6.2: ProGuard + Release | ⏳ Pending | | |
| 6.3: Documentation | ⏳ Pending | | |

## Known Issues
1. **16 duplicate old files** in `app/` root mirroring `app/src/main/java/`
2. **Accessibility.kt syntax error** (line 25-27: `+Accessibility.PROPERTY_TYPE`)
3. **Unused vars**: `token` (PropertizeApplication), `yearlyPrincipal` (MortgageCalculatorScreen)
4. **Deprecated icons**: `Icons.Default.Send`, `Icons.Default.Sort` → use AutoMirrored
5. **Deprecated composable**: `Divider` → `HorizontalDivider`
6. **AddPropertyViewModel** bypasses repository layer, uses FirebaseDataSource directly
7. **getCurrentUserId()** returns hardcoded `"demo_user"`
8. **FavoritesRepository/RecentlyViewedRepository** not in Hilt DI, duplicate with UserRepositoryImpl
9. **Filter chips** (Furnished, New Construction, BHK, Bathrooms) have empty onClick
10. **Property model** missing bedrooms, bathrooms, bhk, furnished fields
11. **Broker model** missing photo, rating, specialty fields
12. **Dark theme** not wired to Theme.kt
13. **Map screen** not wired to navigation
14. **Pagination** fields defined but unused
15. **NetworkMonitor/Pagination** utilities unused
16. **BrokerListingsViewModel** creates placeholder brokers
17. **No tests** exist
18. **No git repo** initialized

## Target Folder Structure
```
app/src/main/java/com/propertize/app/
├── PropertizeApplication.kt
├── MainActivity.kt
├── di/
├── domain/ (model/, repository/)
├── data/ (model/, repository/, firebase/, local/)
├── ui/ (theme/, navigation/, components/, screens/)
└── util/
```

## Failure Management
- If build breaks: revert changes, log error, try alternative
- Each phase requires `assembleDebug` pass before marking complete
- Phase 5 requires all tests pass

## Agent Execution Order
Phase 1: 1.1 → 1.2 → 1.3 (sequential)
Phase 2: 2.1 → 2.2, then 2.3, then 2.4 (2.4 after 2.1)
Phase 3: 3.1 → 3.2 → 3.3 → 3.4 (sequential)
Phase 4: 4.1 → 4.2 (sequential)
Phase 5: 5.1 → 5.2 → 5.3 (sequential)
Phase 6: 6.1 → 6.2 → 6.3 (sequential)
