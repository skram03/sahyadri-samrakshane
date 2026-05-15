# 🌿 Sahyadri Samrakshane
### AI-Powered Environmental Alert System for the Western Ghats

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue.svg)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-brightgreen.svg)](https://developer.android.com/jetpack/compose)
[![Firebase](https://img.shields.io/badge/Backend-Firebase-orange.svg)](https://firebase.google.com)
[![License](https://img.shields.io/badge/License-MIT-lightgrey.svg)](LICENSE)

---

## 📖 Overview

**Sahyadri Samrakshane** is a citizen-powered environmental protection app for the
Western Ghats and eco-sensitive regions of India. Trekkers, villagers, and local
citizens can report ecological incidents — forest fires, landslides, illegal tree
cutting, and wildlife sightings — even without internet connectivity.

> *"Every report you make protects a forest, a species, and a future."*

---

## ✨ Features

| Module | Highlights |
|---|---|
| 🔐 **Authentication** | Email/Password, Google Sign-In, Forgot Password, Session Persistence |
| 🏠 **Dashboard** | Welcome card, stats, quick actions, emergency contacts, recent reports |
| 📸 **Report Incident** | 3-step flow: select type → CameraX capture → GPS + AI review |
| 📍 **GPS Location** | FusedLocationProviderClient, high-accuracy, accuracy indicator |
| 💾 **Offline-First** | Room DB, pending sync queue, WorkManager auto-sync |
| 🔥 **Firebase Backend** | Firestore, Storage, FCM push notifications |
| 🗺️ **Map View** | Google Maps with colour-coded incident markers & legend |
| 📚 **Eco Education** | 5 categories, 20+ articles, expandable cards, 100% offline |
| 🤖 **AI Analysis** | ML Kit on-device image labelling, auto alert type, severity prediction |
| 👤 **Profile** | Stats, contribution badges, edit profile, sign out |
| ⚙️ **Settings** | Dark mode, notifications, GPS accuracy, auto-sync, cache management |
| 🔔 **Notifications** | FCM push for status changes, sync events, emergencies |

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────┐
│                  PRESENTATION LAYER                      │
│   Jetpack Compose UI  ←→  ViewModels (StateFlow)        │
├─────────────────────────────────────────────────────────┤
│                    DOMAIN LAYER                          │
│   Use Cases  ←→  Repository Interfaces  ←→  Models     │
├─────────────────────────────────────────────────────────┤
│                     DATA LAYER                           │
│  Room DB (offline)  ←→  Firebase (online)               │
│  WorkManager Sync       DataStore Prefs                  │
└─────────────────────────────────────────────────────────┘
```

**Pattern:** MVVM + Clean Architecture + Repository Pattern  
**DI:** Hilt  
**Async:** Kotlin Coroutines + StateFlow  
**Offline sync:** Room → WorkManager → Firebase Firestore/Storage

---

## 📁 Folder Structure

```
app/src/main/kotlin/com/sahyadri/samrakshane/
│
├── SahyadriApp.kt              # Application class (Hilt + WorkManager)
│
├── data/
│   ├── local/
│   │   ├── SahyadriDatabase.kt # Room database
│   │   ├── AlertReportDao.kt   # DAOs (via entity file)
│   │   └── entity/
│   │       └── Entities.kt     # Room entities + mappers + DAOs
│   ├── remote/
│   │   └── FirebaseDataSource.kt
│   ├── repository/
│   │   ├── AlertRepositoryImpl.kt
│   │   └── AuthRepositoryImpl.kt
│   └── workers/
│       └── SyncWorker.kt       # WorkManager sync
│
├── domain/
│   ├── model/
│   │   └── Models.kt           # AlertReport, User, AlertType, etc.
│   ├── repository/
│   │   └── Repositories.kt     # Repository interfaces
│   └── usecase/
│       └── UseCases.kt         # All use cases
│
├── di/
│   ├── AppModules.kt           # DB, Firebase, Repository bindings
│   └── PreferencesModule.kt    # DataStore
│
├── services/
│   ├── LocationService.kt      # FusedLocationProviderClient
│   ├── AiAnalysisService.kt    # ML Kit image labelling
│   └── SahyadriMessagingService.kt # FCM
│
└── ui/
    ├── MainActivity.kt
    ├── navigation/
    │   └── Navigation.kt       # NavHost + Routes
    ├── theme/
    │   └── Theme.kt            # Material 3 colour scheme + typography
    ├── components/
    │   └── AlertReportCard.kt
    ├── auth/
    │   ├── splash/             # SplashScreen + ViewModel
    │   ├── onboarding/         # OnboardingScreen (3 slides)
    │   ├── login/              # LoginScreen + ViewModel
    │   └── signup/             # SignupScreen + ViewModel
    ├── home/                   # HomeScreen + ViewModel
    ├── report/                 # ReportScreen + ReportDetailScreen + ViewModels
    ├── map/                    # MapScreen + ViewModel
    ├── education/              # EcoEducationScreen (offline articles)
    ├── profile/                # ProfileScreen + ViewModel
    └── settings/               # SettingsScreen + ViewModel + AppPreferences
```

---

## 🚀 Setup Instructions

### Prerequisites
- Android Studio Ladybug (2024.2.1) or later
- JDK 17
- Android SDK 26+
- A Firebase project (free Spark plan works)
- A Google Cloud project with Maps SDK enabled

---

### Step 1 — Clone the Repository
```bash
git clone https://github.com/yourorg/sahyadri-samrakshane.git
cd sahyadri-samrakshane
```

---

### Step 2 — Firebase Setup

1. Go to [Firebase Console](https://console.firebase.google.com) → **Add project**
2. Name it `sahyadri-samrakshane`
3. **Add Android app:**
   - Package name: `com.sahyadri.samrakshane`
   - Download `google-services.json`
   - Place it at `app/google-services.json`
4. **Enable Authentication:**
   - Firebase Console → Authentication → Sign-in method
   - Enable **Email/Password**
   - Enable **Google**
5. **Enable Firestore:**
   - Firebase Console → Firestore Database → Create database
   - Start in **production mode**
   - Deploy rules: copy `firestore.rules` content into the Rules tab
6. **Enable Storage:**
   - Firebase Console → Storage → Get started
   - Deploy rules: copy `storage.rules` content into the Rules tab
7. **Enable Cloud Messaging (FCM):**
   - Firebase Console → Cloud Messaging → Already enabled by default

---

### Step 3 — Google Maps API Key

1. Go to [Google Cloud Console](https://console.cloud.google.com)
2. Create a new project or select existing
3. Enable these APIs:
   - **Maps SDK for Android**
   - **Places API**
4. Credentials → Create API Key → Restrict to Android apps
5. Add your key to `local.properties`:
```properties
MAPS_API_KEY=AIzaSy...YOUR_KEY_HERE
```

---

### Step 4 — Build & Run

```bash
# Debug build
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Run unit tests
./gradlew test

# Run instrumented tests
./gradlew connectedAndroidTest
```

---

### Step 5 — Release Build

1. Generate a signing keystore:
```bash
keytool -genkey -v -keystore sahyadri-release.jks \
  -alias sahyadri -keyalg RSA -keysize 2048 -validity 10000
```
2. Add to `local.properties` (never commit):
```properties
KEYSTORE_PATH=../sahyadri-release.jks
KEYSTORE_PASSWORD=your_password
KEY_ALIAS=sahyadri
KEY_PASSWORD=your_key_password
```
3. Build release APK / AAB:
```bash
./gradlew bundleRelease   # Android App Bundle (recommended for Play Store)
./gradlew assembleRelease # APK
```

---

## 🗄️ Database Schema

### `alert_reports` table
| Column | Type | Description |
|---|---|---|
| id | TEXT (PK) | UUID |
| userId | TEXT | Firebase Auth UID |
| alertType | TEXT | FOREST_FIRE / LANDSLIDE / ILLEGAL_TREE_CUTTING / WILDLIFE_SIGHTING |
| description | TEXT | Optional user description |
| latitude | REAL | GPS latitude |
| longitude | REAL | GPS longitude |
| locationAccuracy | REAL | Accuracy in metres |
| imageLocalPath | TEXT? | Local file path before sync |
| imageUrl | TEXT? | Firebase Storage URL after sync |
| timestamp | INTEGER | Unix timestamp (ms) |
| status | TEXT | REPORTED / VERIFIED / TEAM_DISPATCHED / RESOLVED |
| severity | TEXT | LOW / MEDIUM / HIGH |
| aiSummary | TEXT? | AI-generated description |
| aiRecommendation | TEXT? | AI safety recommendation |
| syncStatus | TEXT | PENDING / SYNCING / SYNCED / FAILED |

### `pending_sync` table
| Column | Type | Description |
|---|---|---|
| reportId | TEXT (PK) | FK → alert_reports.id |
| retryCount | INTEGER | Number of failed attempts |
| lastAttempt | INTEGER | Timestamp of last sync attempt |
| createdAt | INTEGER | Queue entry timestamp |

### `users` table
| Column | Type | Description |
|---|---|---|
| uid | TEXT (PK) | Firebase Auth UID |
| email | TEXT | User email |
| displayName | TEXT | Display name |
| photoUrl | TEXT? | Profile photo URL |
| reportsCount | INTEGER | Cached count |
| joinedAt | INTEGER | Registration timestamp |

---

## 🤖 AI Features

The AI analysis runs entirely **on-device** using Google ML Kit Image Labeling — no
internet required and no images are sent to a remote AI server.

**Flow:**
1. Image captured with CameraX
2. ML Kit labels the image (50%+ confidence threshold)
3. Labels mapped to alert categories (fire/landslide/wildlife/trees keywords)
4. Severity predicted based on category + confidence score
5. AI summary + safety recommendation generated from templates

**Detected categories:**
- 🔥 Forest Fire — keywords: fire, flame, smoke, wildfire, burning
- ⛰️ Landslide — keywords: landslide, mud, debris, erosion, collapse
- 🌳 Tree Cutting — keywords: tree, wood, lumber, stump, logging
- 🐘 Wildlife — keywords: animal, elephant, tiger, leopard, deer

---

## 🔄 Offline Sync Flow

```
User Submits Report
        │
        ▼
  Save to Room DB
  (syncStatus = PENDING)
        │
        ▼
  Add to pending_sync
  queue table
        │
        ▼ (network available)
  WorkManager SyncWorker
  (triggered automatically)
        │
  ┌─────┴──────┐
  │            │
  ▼            ▼
Upload      Upload report
image to    to Firestore
Storage
  │            │
  └─────┬──────┘
        │
        ▼
  Update Room DB
  (syncStatus = SYNCED)
  Remove from queue
```

---

## 🧪 Testing

```bash
# Unit tests (use cases, repository, models)
./gradlew :app:test

# Instrumented UI tests
./gradlew :app:connectedAndroidTest

# Coverage report
./gradlew :app:createDebugCoverageReport
```

**Test coverage areas:**
- ✅ Use case validation logic
- ✅ Repository offline save flow
- ✅ Alert type / status enum helpers
- ✅ Sign-up form validation
- ✅ Sync worker success/failure paths

---

## 🐛 Known Debugging Notes

| Issue | Root Cause | Fix Applied |
|---|---|---|
| `MissingPermission` crash on location | Permission not yet granted at fetch time | Permission check with Accompanist before calling LocationService |
| WorkManager not firing on some OEMs | Aggressive battery optimisation (Xiaomi, OnePlus) | Guide user to disable battery optimisation in Settings |
| CameraX black preview on some devices | Surface provider set before bind | Used `PreviewView.implementationMode = COMPATIBLE` |
| Firestore offline + online conflict | Firestore persistence causes stale cache | Enabled `isPersistenceEnabled=true` with 100 MB cache |
| Hilt + WorkManager init crash | Default initialiser conflict | Removed `WorkManagerInitializer` in manifest |
| Room migration missing | Schema changed without migration | Used `fallbackToDestructiveMigration()` in debug; add proper migrations before production release |

---

## 📜 Emergency Contacts (Hardcoded)

| Service | Contact |
|---|---|
| Forest Fire Helpline | 1926 |
| Wildlife Helpline | 1800-425-4425 |
| Wildlife Crime Bureau | 1800-425-0510 |
| NDRF | 011-24363260 |
| MoEFCC | 1800-11-8197 |
| National Emergency | 112 |
| Police | 100 |

---

## 🌍 Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/your-feature`
3. Commit your changes: `git commit -m 'Add your feature'`
4. Push to the branch: `git push origin feature/your-feature`
5. Open a Pull Request

---

## 📄 License

```
MIT License

Copyright (c) 2024 Sahyadri Samrakshane Contributors

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software.
```

---

## 🙏 Acknowledgements

- [Western Ghats Ecology Expert Panel](https://moef.gov.in) — inspiration
- [Firebase](https://firebase.google.com) — backend infrastructure
- [Google ML Kit](https://developers.google.com/ml-kit) — on-device AI
- [Jetpack Compose](https://developer.android.com/jetpack/compose) — modern UI toolkit
- All the eco-warriors and forest rangers protecting India's biodiversity

---

> *"The clearest way into the Universe is through a forest wilderness." — John Muir*
