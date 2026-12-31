# ForecastFM

*A location-aware Android lifestyle companion for Sarajevo — pairing live weather with outfit recommendations, local venues and routing, music discovery, and social feeds.*

- **Weather-aware style feed:** Browse outfits tailored to current conditions, filter out already-liked outfits reactively as you save them, bookmark favorites, and publish new looks.
- **Interactive maps & routing:** Explore Sarajevo places, bus stations, and routes using MapLibre Compose and backend routing endpoints.
- **Music & listening history:** Curated playlists, track/history logging, and YouTube/YouTube Music integration.
- **Social layer:** Community posts, likes, comments, profiles, and saved collections backed by a Ktor, Exposed, and PostgreSQL API.
- **Media delivery & offline persistence:** Backblaze B2 presigned image URLs paired with Room and DataStore for local caching and state.

## Architecture & Database ER Diagram

ForecastFM uses a local-first Android client (MVVM, Room, DataStore, ServiceLocator) paired with a Ktor backend (Exposed ORM v1, PostgreSQL on Aiven, JWT, Backblaze B2 object storage).

![ForecastFM ER Diagram](docs/er-diagram.png)

## Download APK

Want to install and test ForecastFM right away without setting up Android Studio or Gradle? The prebuilt APK connects to the live backend out of the box.

1. Go to [Releases](https://github.com/emirgasi1/forecast-fm/releases/latest) and download the latest `.apk` asset.
2. Open the APK on your Android device. If prompted, enable **Install unknown apps** for your browser or file manager.
3. Launch **ForecastFM**. *(Debug builds can trigger a Play Protect warning — only proceed if you downloaded the file from this repository.)*

## Build from Source

If you want to inspect the Kotlin/Compose codebase, run tests, or compile your own APK:

### Prerequisites
- Android SDK installed locally with `ANDROID_HOME` configured (for example `%LOCALAPPDATA%\Android\Sdk`)
- Gradle wrapper (included in the repository; no separate Gradle install needed)
- A JDK supported by your Android Gradle Plugin / Gradle wrapper setup

### Build Commands (PowerShell)
```powershell
git clone [https://github.com/emirgasi1/forecast-fm.git](https://github.com/emirgasi1/forecast-fm.git)
Set-Location forecast-fm
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat clean assembleDebug
