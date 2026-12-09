# ConjuQuiz

A French verb conjugation quiz app for Android. Users fill in the blank with the correct conjugated verb, save sentences to review later, and unlock new levels by scoring 100%.

**Team Sudachi Lime Devs:** Crystal Bafro, Elijah Harnadek, Shanice M
MAD 511, St. Clair College, Fall 2026

## Features

- 4 quiz levels (avoir, aller, dire, être) with instant answer checking
- Results screen with score and mistakes
- Saved answers
- Verb list with full conjugation tables
- Works offline after the first load
- Light and dark theme

## Tech Stack

Kotlin, Jetpack Compose, Navigation 3, Hilt, Room 3, Retrofit, Firebase Crashlytics

Conjugations come from a self-hosted [verbecc](https://github.com/bretttolbert/verbecc) API (see `server/`).

## Running the App

1. Clone the repo and open it in Android Studio
2. Install **Android API 37** in the SDK Manager if it isn't already installed
3. Run the `app` configuration

## Tests

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

The second command needs an emulator running.

## Docs

Planning documents are in the [Docs](Docs/) folder.

## Citation AI

- Used Claude to help update legacy API integration snippets for compatibility with the Android client. All changes were reviewed and tested manually.
  
