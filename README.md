# ForecastFM

*A location-aware Android lifestyle companion for Sarajevo — pairing live weather with outfit recommendations, local venues and routing, music discovery, and social feeds.*

- **Weather-aware style feed:** Browse outfits tailored to current conditions, filter out already-liked outfits reactively as you save them, bookmark favorites, and publish new looks.
- **Interactive maps & routing:** Explore Sarajevo places, bus stations, and routes using MapLibre Compose and backend routing endpoints.
- **Music & listening history:** Curated playlists, track/history logging, and YouTube/YouTube Music integration.
- **Social layer:** Community posts, likes, comments, profiles, and saved collections backed by a Ktor, Exposed, and PostgreSQL API.
- **Media delivery & offline persistence:** Backblaze B2 presigned image URLs paired with Room and DataStore for local caching and state.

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
git clone https://github.com/emirgasi1/forecast-fm.git
Set-Location forecast-fm
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat clean assembleDebug

The debug APK is generated at:
`app\build\outputs\apk\debug\app-debug.apk`

### Running Tests
.\gradlew.bat testDebugUnitTest

## Architecture & Stack

| Layer | Technologies |
| :--- | :--- |
| **UI & State** | Kotlin, Jetpack Compose, Material 3, MVVM |
| **Maps** | MapLibre Compose, GeoJSON / OpenStreetMap venue data |
| **Local Storage** | Room, DataStore |
| **Networking & Auth** | Ktor client, JWT session/refresh handling |
| **Backend & Media** | Ktor, Exposed, PostgreSQL, Backblaze B2 (presigned URLs) |

## Repository Structure

forecast-fm/
├── app/
│   └── src/
│       ├── main/java/com/emirgasic/forecastfm/
│       │   ├── core/        # Shared UI components, map helpers, theme
│       │   ├── di/          # ServiceLocator & wiring
│       │   ├── feature/     # Feed, style, map, music, comments, onboarding
│       │   └── network/     # API clients & DTOs
│       └── test/            # Unit & ViewModel tests
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── LICENSE
└── README.md

## Security & Configuration Notes

- No API keys, signing keystores, Backblaze B2 credentials, or database connection strings are committed to Git history.
- Machine-specific paths (`local.properties`, `.idea/`, build outputs, and logs) are excluded via `.gitignore`.
- Secrets on the backend are injected via environment variables at runtime.

## External Services & Data

- **Weather & routing:** Open-Meteo / Visual Crossing weather integrations and OpenRouteService routing.
- **Geographic data:** OpenStreetMap / GeoJSON datasets focused on Sarajevo.
- **Media hosting:** Backblaze B2 object storage with time-limited presigned URLs.

## Related & Getting Involved

- **Backend service:** Companion Ktor/PostgreSQL API (`forecastfm-backend`).
- **Bug reports & feedback:** Open an issue with your Android version, device model, reproduction steps, and logcat output if applicable.
- **License:** Released under the [MIT License](LICENSE).
