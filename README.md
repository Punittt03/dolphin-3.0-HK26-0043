# SafeSignal • Women's Safety Android Application

SafeSignal is a mission-critical personal safety Android application built with native Kotlin, Jetpack Compose, CameraX, Vosk offline voice recognition, Room SQLite database, and Firebase Realtime Cloud integration.


---

## 👥 Core Development Team & Contribution Breakdown

| Team Member | Role / Designation | Key Responsibilities & Modules |
| :--- | :--- | :--- |
| **Punit Gupta** ([@Punittt03](https://github.com/Punittt03)) | **Project Lead & Core Logic Developer** | • Offline Voice Recognition Engine (`VoskVoiceDetector.kt`)<br>• Emergency Orchestrator & Multi-stage SOS Triggers<br>• Foreground Emergency Services & Accelerometer Shake Detection |
| **Nikhil Gupta** ([@nikhilRRgupta](https://github.com/nikhilRRgupta)) | **Location & Spatial Intelligence Lead** | • Real-time GPS Tracking & Offline Breadcrumb Caching (`LocationTracker.kt`)<br>• Nearest Police Station Spatial Routing (`HaversineUtil.kt`)<br>• Local SQLite / Room Database Architecture (`data/local/`) |
| **Sunil Gupta** ([@sunilg2956-create](https://github.com/sunilg2956-create)) | **Cloud & Evidence Management Lead** | • Background CameraX 30s Chunk Evidence Video Recording (`EvidenceVideoRecorder.kt`)<br>• WorkManager Background Upload Queue (`UploadEvidenceWorker.kt`)<br>• Firebase Cloud Functions & Storage Security Rules Integration |
| **Dheeraj Gautam** ([@dheerajgautam966-max](https://github.com/dheerajgautam966-max)) | **UI/UX & Web Portal Developer** | • Jetpack Compose UI (Glowing SOS Button, Countdown Overlay, Alert History)<br>• Alert History & User Preferences System (`UserPreferences.kt`)<br>• Live Tracking Web Portal (`track.html` with Leaflet.js Maps) |

---

## 🏗️ Architecture & Component Overview

```
SafeSignal/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml          # Declares Android 14+ typed Foreground Services (location|camera|microphone)
│   │   ├── java/com/safesignal/app/
│   │   │   ├── SafeSignalApplication.kt # Notification channels & DB initialization
│   │   │   ├── camera/
│   │   │   │   └── EvidenceVideoRecorder.kt # CameraX video+audio 30s chunk recorder
│   │   │   ├── data/
│   │   │   │   ├── local/               # Room DB (Police Stations, Location Cache, Alerts, Contacts)
│   │   │   │   ├── model/               # Data entities & trigger enums
│   │   │   │   └── preferences/         # UserPreferences (Safe phrases, Safe Mode state)
│   │   │   ├── emergency/
│   │   │   │   ├── EmergencyOrchestrator.kt # 5s countdown, priority SMS, direct helpline (8176899218) dialing, live stream
│   │   │   │   ├── SmsHelper.kt         # Multi-part GSM SMS sender
│   │   │   │   └── CallHelper.kt        # Direct telephony emergency caller
│   │   │   ├── location/
│   │   │   │   ├── HaversineUtil.kt     # Offline spatial calculation for nearest police station
│   │   │   │   └── LocationTracker.kt   # High-accuracy GPS with 20-30s offline breadcrumb caching
│   │   │   ├── sensors/
│   │   │   │   ├── ShakeDetector.kt     # Multi-oscillation accelerometer shake pattern detector
│   │   │   │   └── VoskVoiceDetector.kt # 100% offline on-device speech recognizer
│   │   │   ├── service/
│   │   │   │   ├── SafeModeForegroundService.kt # Foreground service with location/camera/mic types
│   │   │   │   └── BatteryLevelReceiver.kt      # Proactive <15% low battery GPS broadcast
│   │   │   ├── ui/
│   │   │   │   ├── MainActivity.kt      # Compose host & runtime permission orchestrator
│   │   │   │   ├── components/          # Glowing SOS button, Countdown overlay
│   │   │   │   ├── screens/             # HomeScreen, SettingsScreen, AlertHistoryScreen
│   │   │   │   └── theme/               # Dark emergency UI theme
│   │   │   └── worker/
│   │   │       ├── RetrySmsWorker.kt    # WorkManager offline SMS retry queue
│   │   │       ├── SyncLocationWorker.kt# WorkManager offline GPS cache sync
│   │   │       └── UploadEvidenceWorker.kt # WorkManager chunked video evidence uploader
├── cloud_functions/                     # Firebase Cloud Function for automated alert emails
│   ├── index.js
│   └── package.json
└── web_tracking_portal/                 # Standalone live tracking web portal
    └── track.html                       # Leaflet.js + Firebase Realtime Database map
```

---

## ⚡ Step-by-Step Firebase Console Setup

### 1. Create a Firebase Project
1. Go to the [Firebase Console](https://console.firebase.google.com/).
2. Click **Add Project** and name it `SafeSignal` (or your preferred name).
3. Disable Google Analytics (optional) and click **Create Project**.

### 2. Add Android App to Firebase
1. Click the **Android** icon in project overview.
2. Package name: `com.safesignal.app`.
3. Download the `google-services.json` file and place it inside the `app/` folder (`c:\Users\pc\OneDrive\Desktop\Dolphin\app\google-services.json`).

### 3. Enable Firebase Realtime Database
1. In Firebase Console, go to **Build** &rarr; **Realtime Database**.
2. Click **Create Database** (choose US Central or your closest region).
3. Select **Start in test mode** for development, or use these security rules:
```json
{
  "rules": {
    "active_alerts": {
      ".read": true,
      ".write": true
    },
    "email_triggers": {
      ".read": true,
      ".write": true
    },
    "offline_breadcrumbs": {
      ".read": true,
      ".write": true
    }
  }
}
```

### 4. Enable Firebase Storage (for Evidence Videos)
1. Go to **Build** &rarr; **Storage** &rarr; **Get Started**.
2. Set Storage Rules:
```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /evidence/{alertId}/{allPaths=**} {
      allow read, write: if true;
    }
  }
}
```

### 5. Deploy Cloud Functions (for Emergency Emails)
1. Open a terminal in `cloud_functions/`:
   ```bash
   cd cloud_functions
   npm install -g firebase-tools
   firebase login
   firebase init functions # Select your Firebase project
   firebase deploy --only functions
   ```

### 6. Host Web Tracking Page
1. Place `web_tracking_portal/track.html` on any static hosting (Firebase Hosting, GitHub Pages, Vercel, or Netlify).
2. Update the `firebaseConfig` object in `track.html` with your project keys from Firebase Project Settings &rarr; Web Apps.

---

## 🚀 How to Run in Android Studio

1. Open Android Studio.
2. Click **Open** and select `c:\Users\pc\OneDrive\Desktop\Dolphin`.
3. Let Gradle sync.
4. Run on an Android 10+ or Android 14+ device / emulator.
5. Grant all runtime permissions (Location, Camera, Microphone, SMS, Phone calls, Notifications).
6. Enter Settings &rarr; Add your family phone numbers and emails.
7. Toggle **Safe Mode** ON &rarr; Test with:
   - Tapping the **SOS Button**
   - Shaking the device rapidly 3 times
   - Saying **"help help"** aloud.
