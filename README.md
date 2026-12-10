# KTT Tracker (Kotlin + Jetpack Compose)

## Setup
1. Open the `KTTracker` folder in Android Studio (Koala+), let Gradle sync.
2. Copy `local.properties.example` content into `local.properties` and set `MAPS_API_KEY` (Maps SDK for Android enabled).
3. Run on a device/emulator with Google Play services.

## Demo accounts (seeded on first launch)
- demo@ktt.com / demo123  (Chennai trail, 10 points)
- priya@ktt.com / priya123 (Madurai trail, 6 points)

## Features
- Sign up / log in, Gmail-style account switcher (avatar -> sheet: switch, add another account, sign out)
- WorkManager saves location every 15 min in the background (+ "Record now" for testing)
- List with image + address; tap -> map zooms to the point and shows a custom info window
- Playback button animates the logged-in user's saved history (moving marker + trail + camera follow)
- Local storage: Jetpack DataStore (kotlinx-serialization JSON)
