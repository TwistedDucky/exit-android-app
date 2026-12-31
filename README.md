# Exit — Android Monorepo

[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.0-blue.svg)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Compose_BOM-2024.10.01-green.svg)](https://developer.android.com/jetpack/compose)
[![MapLibre](https://img.shields.io/badge/MapLibre-12.3.0-orange.svg)](https://maplibre.org/)
[![Min SDK](https://img.shields.io/badge/Min_SDK-26-lightgrey.svg)](https://android-arsenal.com/api?level=26)
[![Target SDK](https://img.shields.io/badge/Target_SDK-35-lightgrey.svg)](https://android-arsenal.com/api?level=35)
[![License: TBD](https://img.shields.io/badge/License-TBD-yellow.svg)](#license)

Exit is a stand-based rural auto-rickshaw dispatch and local Kerala tourism discovery platform. It is built as a single Gradle monorepo producing two independent Android applications: `Passenger` and `Driver`.

## Table of Contents
- [App Screenshots](#app-screenshots)
- [Key Features](#key-features)
- [Architecture & Module Graph](#architecture--module-graph)
- [Engineering Highlights](#engineering-highlights)
- [Tech Stack](#tech-stack)
- [Getting Started](#getting-started)
- [Testing](#testing)
- [Contributing](#contributing)
- [License](#license)

## App Screenshots

### Passenger App
| Kerala Tourism & Explore | MapLibre Destination Picker | Live Driver Assigned & OTP | Ride Complete & Cash Summary |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/photo_2026-12-31_13-19-19.jpg" width="220" alt="Passenger Explore" /> | <img src="docs/screenshots/photo_2026-12-31_13-19-25.jpg" width="220" alt="Destination Picker" /> | <img src="docs/screenshots/photo_2026-12-31_13-19-31.jpg" width="220" alt="Ride Tracking" /> | <img src="docs/screenshots/photo_2026-12-31_13-19-37.jpg" width="220" alt="Ride Complete" /> |

### Driver App
| Stand Queue & Online Toggle | Incoming Ride Offer | Pickup OTP Verification | Code Verified & Fare Summary |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/photo_2026-12-31_13-19-19.jpg" width="220" alt="Driver Home" /> | <img src="docs/screenshots/photo_2026-12-31_13-19-25.jpg" width="220" alt="Incoming Offer" /> | <img src="docs/screenshots/photo_2026-12-31_13-19-31.jpg" width="220" alt="Pickup OTP" /> | <img src="docs/screenshots/photo_2026-12-31_13-19-37.jpg" width="220" alt="Fare Summary" /> |

## Key Features

**Passenger App**
*   **Authentication & Profiles:** Phone-based or standard auth logic, secure session storage.
*   **Kerala Tourism & Saved Places:** Place discovery, ratings, category listings, and bookmarking.
*   **MapLibre Picker:** Self-hosted PMTiles integration for destination selection and bounds calculation.
*   **Fare & Route Estimation:** Instant distance rendering and transparent fare estimations.
*   **Live Dispatch & OTP Verification:** Real-time active ride polling, driver assignment tracing, and pickup security code.
*   **Ratings & History:** Past ride detail tracking and driver feedback mechanisms.

**Driver App**
*   **Onboarding & Stand Assignment:** Stand selection for automated rural dispatching.
*   **Online Toggle:** Heartbeat background service pushing driver readiness to the dispatch cluster.
*   **FCM Ride Offers:** ~30s Firebase Cloud Messaging push offers ensuring low latency.
*   **Pickup OTP Verification:** On-device entry of the passenger's generated ride code.
*   **Ride Tracking & Cancellations:** Graceful localized handling of passenger aborts and trip completions.

## Architecture & Module Graph

The project enforces a strict separation of concerns via independent `build-logic` convention plugins and a modular `:core` infrastructure. The Passenger and Driver modules remain completely uncoupled, converging only at standard core libraries.

```mermaid
graph TD
    subgraph Applications
        PA[:passenger:app]
        DA[:driver:app]
    end

    subgraph Passenger Features
        PA --> PF_Auth[:passenger:feature-auth]
        PA --> PF_Ride[:passenger:feature-ride]
        PA --> PF_History[:passenger:feature-history]
        PA --> PF_Profile[:passenger:feature-profile]
        PA --> PF_Tourism[:passenger:feature-tourism]
    end

    subgraph Driver Features
        DA --> DF_Auth[:driver:feature-auth]
        DA --> DF_Home[:driver:feature-home]
        DA --> DF_Ride[:driver:feature-ride]
        DA --> DF_Acct[:driver:feature-account]
    end

    subgraph Core Libraries
        PF_Auth --> CoreAuth[:core:auth]
        DF_Auth --> CoreAuth
        PF_Ride --> CoreRide[:core:ride]
        DF_Ride --> CoreRide
        PF_Tourism --> CoreMaps[:core:maps]
        DF_Home --> CorePush[:core:push]
        
        CoreRide --> CoreNetwork[:core:network]
        CoreMaps --> CoreLocation[:core:location]
        CoreNetwork --> CoreModel[:core:model]
        CoreAuth --> CoreDesign[:core:designsystem]
    end
```

| Module | Responsibility |
|:---|:---|
| `:build-logic:convention` | Gradle convention plugins ensuring standardized dependency variants. |
| `:passenger:app` | Passenger application entry point and Hilt DI graph root. |
| `:driver:app` | Driver application entry point and Hilt DI graph root. |
| `:passenger:feature-*` | Modular passenger workflows (Auth, Ride, Tourism, Profile, History). |
| `:driver:feature-*` | Modular driver workflows (Auth, Home/Stand, Ride, Account). |
| `:core:model` | Shared domain artifacts (DTOs, domain mapping, standard formatters). |
| `:core:designsystem` | Swiss-inspired minimalist tokens (0dp geometry, semantic colors, custom `ImageVector`s). |
| `:core:network` | Shared Retrofit, serialization, auth injection, and error envelopes. |
| `:core:auth` | Authentication credentials caching, session states. |
| `:core:location` | Location tracking and bounding logic primitives. |
| `:core:maps` | MapLibre SDK integration and standard tile layering configurations. |
| `:core:push` | Firebase Cloud Messaging (FCM) reception and token relay. |
| `:core:ride` | Cross-app active ride monitoring, state polling, and terminal state resolution. |
| `:core:testing` | Reusable JUnit and Coroutines test fixtures. |

## Engineering Highlights
*   **Self-hosted vector maps:** Utilizing MapLibre Android SDK `12.3.0` with `useLegacyPackaging = false` to enforce 16 KB page-size NDK alignment, rendering Kerala PMTiles via Martin to eliminate external mapping costs.
*   **Custom Design System (`:core:designsystem`):** Swiss-inspired minimalist tokens featuring 0dp geometry, strict semantic typography, custom SVG `ImageVector`s, and fully transparent edge-to-edge `SystemBars`.
*   **Networking & Lifecycle Safety (`:core:network`, `:core:ride`):** Integrated Retrofit and `kotlinx.serialization` applying strict `@SerialName` validation. Uses centralized error handling, robust terminal-state-aware polling algorithms, and localhost rewriting capabilities for physical-device QA.
*   **Background & Push (`:driver:feature-home` & FCM):** The Driver app runs an independent foreground heartbeat service for active queue tracking, leveraging `ACTION_STOP_LOCALLY` intent scopes, while reacting to Firebase Cloud Messaging for instant local dispatch payloads.

## Tech Stack

| Category | Technology | Version |
|:---|:---|:---|
| **Language** | Kotlin | `2.1.0` |
| **Build & Tooling** | AGP, KSP | `8.8.0`, `2.1.0-1.0.29` |
| **UI Framework** | Jetpack Compose (BOM) | `2024.10.01` |
| **Dependency Injection** | Dagger Hilt | `2.55` |
| **Maps** | MapLibre Android SDK | `12.3.0` |
| **Networking** | Retrofit, OkHttp | `2.11.0`, `4.12.0` |
| **Serialization** | kotlinx.serialization JSON | `1.7.3` |
| **Concurrency** | Kotlin Coroutines | `1.9.0` |
| **Image Loading** | Coil Compose | `2.6.0` |
| **Testing** | JUnit, MockK, Turbine | `4.13.2`, `1.13.11`, `1.1.0` |

## Getting Started

### Prerequisites
*   **Java:** JDK 17
*   **IDE:** Android Studio (Ladybug or newer)
*   **SDK:** Android SDK 35 (Min SDK 26)

### Companion Services
To test backend integrations, you should run the following stack:

| Service | Port | Description |
|:---|:---|:---|
| Django Ride API | `:8000` | Dispatch, Auth, Stand assignment |
| Go Tourism API | `:8080` | Place discovery, ratings, and routing logic |
| Martin Tile Server | `:3000` | PMTiles delivery engine |
| MinIO | `:9000` | Local S3-compatible image hosting |

*(Refer to internal companion repositories to boot these nodes).*

### Configuration
1. Generate `local.properties` from the example template.
   ```bash
   cp local.properties.example local.properties
   ```
2. Point the environment variables to your host machine's IP (e.g., `10.0.2.2` for emulator testing or `<YOUR_LAN_IP>` for physical device testing).
   ```properties
   exit.api.baseUrl=http://10.0.2.2:8000/api/v1/
   exit.tourism.baseUrl=http://10.0.2.2:8080/
   exit.map.baseUrl=http://10.0.2.2:3000
   ```
3. Secure your push dispatch: Drop valid `google-services.json` files into both `:passenger:app/` and `:driver:app/`.

### Build & Run
Assemble the debug variants:
```bash
./gradlew :passenger:app:assembleDebug
./gradlew :driver:app:assembleDebug
```

## Testing

Execute the JVM test suite across all modules:
```bash
./gradlew testDebugUnitTest
```
The unit test coverage includes:
*   **DTO Deserialization:** Precise kotlinx mapping for tokens, places, profiles, and error envelopes.
*   **Domain Mapping:** Formatter verification (date-time metrics, distances, fares, and phones).
*   **ViewModel State:** Validation of UDF state management and exhaustive flow emission streams (using Cash App's Turbine).
*   **Map & Tracking Logic:** Bounding box calculations and ride session state lifecycles.

## Contributing

1. **Branching Strategy:**
   *   `main`: Stable releases.
   *   `develop`: Primary integration branch.
   *   `feat/*` and `fix/*`: Ephemeral branches for feature development.
2. Ensure changes within `:core:designsystem` are strictly scoped and remain visually isolated.
3. Validate your feature branch using `./gradlew testDebugUnitTest` and review the debug assemblies before issuing a PR.

## License
License: TBD
