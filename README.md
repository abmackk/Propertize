# Propertize - Property Listing App

A simple Android app for browsing property sale listings, built with Kotlin, Jetpack Compose, MVVM architecture, and Firebase.

## Quick Start

| Item | Location |
|------|----------|
| **APK** | `/home/orion/Work/Broker-app/Propertize-debug.apk` |
| **Project** | `/home/orion/Work/Broker-app/Propertize/` |
| **Sample Data** | `sample_data.json` |

## Features

- **Property Listing**: Browse sale properties (Plot/Flat/House)
- **Filters**: Filter by type, location, price range
- **Property Details**: Images, area, description, vastu details
- **Broker Contact**: Call or WhatsApp directly
- **No Login Required**: App starts directly at listings

## Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| Backend | Firebase Firestore |
| DI | Hilt |
| Images | Coil |

## Firebase Setup (Required)

### Step 1: Create Firebase Project
1. Go to https://console.firebase.google.com
2. Click "Add project" → Name: `propertize-app`
3. Disable Google Analytics (optional)
4. Create project

### Step 2: Add Android App
1. Click "Add app" → Android icon
2. Package name: `com.propertize.app`
3. Register app

### Step 3: Download Config
1. Download `google-services.json`
2. Place in: `Propertize/app/google-services.json`

### Step 4: Enable Firestore
1. Go to "Firestore Database"
2. Click "Create database"
3. Start in test mode (or set rules to allow read/write)

### Step 5: Add Sample Data

#### Option A: Manual (Recommended)
Go to Firestore Console and add:

**Collection: `brokers`**
| ID | name | phoneNumber |
|---|------|-------------|
| broker1 | Rajesh Sharma | +919876543210 |
| broker2 | Priya Verma | +919876543211 |
| broker3 | Amit Patel | +919876543212 |

**Collection: `properties`**
Add from `sample_data.json`:
- prop1: 3BHK Flat, Mumbai, 85L
- prop2: Plot, Bangalore, 45L
- prop3: House, Hyderabad, 1.5Cr
- prop4-8: More properties

#### Option B: Import JSON
1. In Firestore, click three dots menu
2. Select "Import JSON"
3. Upload `brokers.json` then `properties.json`

## Build APK

```bash
cd /home/orion/Work/Broker-app/Propertize
export ANDROID_HOME=~/Android/Sdk
./gradlew assembleDebug
```

APK location: `app/build/outputs/apk/debug/app-debug.apk`

## Project Structure

```
Propertize/
├── app/src/main/java/com/propertize/app/
│   ├── data/           # Firebase data layer
│   ├── domain/        # Repository interfaces
│   ├── di/           # Hilt modules
│   ├── ui/
│   │   ├── components/   # PropertyCard, chips
│   │   ├── navigation/  # Nav setup
│   │   ├── screens/     # Home, Detail screens
│   │   └── theme/       # Material 3 theme
│   └── MainActivity.kt
├── build.gradle.kts
├── sample_data.json
└── README.md
```

## App Screens

1. **Home Screen**: Property cards with filters
2. **Property Detail**: Images, vastu, broker info, call buttons

## Troubleshooting

| Issue | Solution |
|-------|----------|
| No properties show | Check Firestore has data, check rules |
| Images not loading | Check internet connection |
| App crashes | Check logcat for errors |

## Firestore Security Rules (For Development)

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: true;
    }
  }
}
```

## Requirements

- Android SDK 34
- JDK 17+
- Firebase project with Firestore enabled

## Notes

- Login screen removed (bypassed)
- App loads properties directly
- All 8 sample properties included in data file
- Images load from Unsplash URLs

---

**For help**: Check Firebase Console → Firestore → Data tab to verify data exists.