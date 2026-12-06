# exit — Multi-Module Android Build Plan (Two Apps + Shared Core)

> One Gradle monorepo producing **two separate Android apps** sharing `:core:*` modules:
>
> * **Passenger APK** (`:passenger:app`) — `applicationId = "com.exitcreations.exit"`
>
> * **Driver APK** (`:driver:app`) — `applicationId = "com.exitcreations.exit.driver"`
>
> Kotlin · Jetpack Compose · Hilt · Retrofit · kotlinx.serialization · MapLibre (Passenger P9 only) · FCM.
> Backend = Django (`/api/v1/`, port 8000) + Go tourism service (port 8080) + Vector tile server (port 3000).
> Legacy name in API doc is **OTO**; in all Android code, UI copy, and package names it is **exit**.

## 0. Workspace Layout & Source of Truth

Before starting `WP-00`, the user drops all reference and input files into the repo root:

* `docs/PLAN.md` (this file)

* `docs/API_REFERENCE.md` (scrub any LAN IPs to `<host>` before committing)

* `docs/design/exit_refined_final_screens_50.html`

* `docs/design/exit_design_system_component_kit.html`

* `incoming/` (git-ignored drop folder where the user puts their two Firebase `google-services*.json` files and Google Fonts `.ttf` files — the AI agent inspects, renames, and moves them into place automatically during `WP-00` and `WP-01`).

**Sources of truth (strongest first).** If two disagree, stop and log the conflict in §15 instead of guessing:

| \# | Source | Use it for | 
| ----- | ----- | ----- | 
| 1 | `docs/API_REFERENCE.md` | endpoint paths, field names, HTTP status codes, error codes | 
| 2 | `docs/design/exit_refined_final_screens_50.html` | screen layout, copy text, states, API calls per screen | 
| 3 | `docs/design/exit_design_system_component_kit.html` | exact CSS numbers (`1 CSS px = 1 dp / 1 sp`), tokens, variants | 
| 4 | `docs/PLAN.md` (this file) | multi-module boundaries, state machines, MapLibre port-3000 spec, FCM, polling, agent work packages | 

## 1. Product Scope & Priority Order

### 1.1 Two-App Split

* **Passenger App (`:passenger:app`, P1–P19):** Browse nearby places (category index → listing → detail → rate/save), request an auto from the nearest stand, track assignment, share 4-digit OTP, rate driver. Cash only. Role accent = Acid `#D7F36A`.

* **Driver App (`:driver:app`, D1–D16):** 4-step registration → approval pending → go online inside geofenced home stand → receive 30 s sequential ride offers → accept → navigate to pickup → verify passenger OTP → done. Role accent = Orange `#FF6847`.

* **System States (S1–S15):** Built into `:core:designsystem` and `:core:location` / `:core:push`, wired into whichever feature needs them.

### 1.2 Build Priority Order

1. **Core infrastructure + Ride Module** (Passenger P8–P15 + Driver D8–D13) — complete and verify first.

2. **Category & Detail Listing** (Passenger P4, P5, P6, P7, P18).

3. **Registration, History, Profiles & Ratings List** (P3, D3–D6, P16–P17, P19, D14–D16).

Minimal Login (P1/P2, D1/D2/D7) is built just before Ride Module so both apps can authenticate with seeded accounts.

### 1.3 Screen Inventory → Module → Work Package

| ID | Screen | Module | API | WP | 
| ----- | ----- | ----- | ----- | ----- | 
| P1 | Welcome | `:passenger:feature-auth` | — | WP-03 | 
| P2 | Log in | `:passenger:feature-auth` | `POST users/login/` | WP-03 | 
| D1 | Driver welcome | `:driver:feature-auth` | — | WP-03 | 
| D2 | Driver login | `:driver:feature-auth` | `POST drivers/login/` | WP-03 | 
| D7 | Application pending | `:driver:feature-auth` | `GET drivers/details/` | WP-03 | 
| **P8** | Request a ride | `:passenger:feature-ride` | `GET stands/nearby/` · `GET rides/fare-config/` | **WP-04** | 
| **P9** | Choose destination (map) | `:passenger:feature-ride` (+ `:core:maps`) | Go `GET geo/suggest` · Map `GET /style/style` | **WP-04** | 
| **P10** | Ride estimate | `:passenger:feature-ride` | `POST rides/estimate/` | **WP-04** | 
| **P11** | Waiting for driver | `:passenger:feature-ride` | `POST rides/request/` · `GET rides/{id}/` · `cancel/` | **WP-04** | 
| **P12** | Driver assigned (+ OTP) | `:passenger:feature-ride` | `GET rides/{id}/` (ACCEPTED) · `cancel/` | **WP-04** | 
| **P13** | Code verified (+ Rate sheet) | `:passenger:feature-ride` | `GET rides/{id}/` (COMPLETED) · `POST drivers/ratings/` | **WP-04** | 
| **P14** | No driver | `:passenger:feature-ride` | `TIMED_OUT` / `503 NO_DRIVERS_AVAILABLE` | **WP-04** | 
| **P15** | Driver cancelled | `:passenger:feature-ride` | `CANCELLED` by `DRIVER` | **WP-04** | 
| **D8** | Driver home — online | `:driver:feature-home` | `GET stands/driver-status/` · `leave/` · `heartbeat/` | **WP-05** | 
| **D9** | Driver home — offline | `:driver:feature-home` | `POST stands/enter/` | **WP-05** | 
| **D10** | Incoming request | `:driver:feature-ride` | FCM `RIDE_REQUEST` · `rides/{id}/` · `geometry/` · `accept/decline/` | **WP-05** | 
| **D11** | Pickup + OTP | `:driver:feature-ride` | `accept/` · `verify-otp/` · `cancel/` | **WP-05** | 
| **D12** | Code verified | `:driver:feature-ride` | `verify-otp/` → `COMPLETED` | **WP-05** | 
| **D13** | Passenger cancelled | `:driver:feature-ride` | FCM `RIDE_UPDATE` (by `PASSENGER`) | **WP-05** | 
| P4 | Explore / Home | `:passenger:feature-tourism` | Go `GET categories/counts` · `GET stands/nearby/` | WP-07 | 
| P5 | Category listing | `:passenger:feature-tourism` | Go `GET places/?filter=` | WP-07 | 
| P6 | Place detail | `:passenger:feature-tourism` | Go `GET place/{uuid}` · `GET tourism/ratings/` · `save/` | WP-07 | 
| P7 | Rate a place | `:passenger:feature-tourism` | `POST tourism/ratings/` | WP-07 | 
| P18 | Saved places | `:passenger:feature-tourism` | Go `GET saved` · `DELETE tourism/places/{uuid}/save/` | WP-07 | 
| P3 | Create account | `:passenger:feature-auth` | `POST users/register/passenger/` | WP-08 | 
| D3–D6 | Driver register (steps 1–4) | `:driver:feature-auth` | `POST drivers/register/` (multipart) · `states/districts/stands/` | WP-08 | 
| P16 | Your rides | `:passenger:feature-history` | `GET rides/history/?role=passenger&page=` | WP-08 | 
| P17 | Ride detail + rate driver | `:passenger:feature-history` | `GET rides/{id}/` · `POST/PUT drivers/ratings/` | WP-08 | 
| P19 | Profile | `:passenger:feature-profile` | `GET users/profile/` · `POST auth/logout/` | WP-08 | 
| D14 | Driver rides | `:driver:feature-account` | `GET rides/history/?role=driver&page=` | WP-08 | 
| D15 | Driver profile | `:driver:feature-account` | `GET drivers/details/` · `POST auth/logout/` | WP-08 | 
| D16 | Ratings & reviews | `:driver:feature-account` | `GET drivers/ratings/?page=` | WP-08 | 
| S1–S15 | System states | `:core:designsystem` / feature screens | Built with the screen that first requires each | WP-01–08 | 

### 1.4 Explicitly Out of Scope (v1)

Guest browsing; search UI (`GET /places/search` optional if time left); splash animation; passenger profile-photo upload (no endpoint); editing a driver rating after app restart (history has no rating `id`); earnings; digital payments; Malayalam strings; Go `GET /home/` (unused by final screens).

## 2. Locked Technical Decisions

| Area | Decision | Why | 
| ----- | ----- | ----- | 
| Repo structure | Multi-module Gradle monorepo with `build-logic/` convention plugins, shared `:core:*`, two app roots (`:passenger:app`, `:driver:app`) | Strict isolation between apps, clean shared core, zero duplicated design system or networking | 
| SDK | `minSdk 26`, `compileSdk`/`targetSdk` = latest stable (35), Kotlin DSL, `gradle/libs.versions.toml` | `java.time` without desugaring; single version catalog | 
| UI | Jetpack Compose + Material 3 primitives only (`Scaffold`, `ModalBottomSheet`, `Snackbar`). All visuals via `:core:designsystem` | Sharp 0 dp buttons, underline inputs, mono labels | 
| Icons | Kotlin `ImageVector` builder in `:core:designsystem` (`ExitIcons.kt`). No `material-icons-extended`, no `make_icons.py` | Exact Lucide look, fast builds, tiny APK | 
| Architecture | UDF: `Route` → `ViewModel` (`StateFlow<UiState>` + `Channel<Effect>`) → `Repository` → `Api` | Predictable, testable, agent-friendly | 
| DI | Hilt (+ KSP) across all modules; each `app` module provides `Role` (`PASSENGER` vs `DRIVER`) | Eliminates runtime role switching | 
| Network | Retrofit 2.11 + OkHttp 4.12 + `kotlinx.serialization` (no Gson) | Respects Kotlin nullability & defaults; matches Navigation type-safe routes | 
| Navigation | `navigation-compose` ≥ 2.8 type-safe `@Serializable` routes | Compile-time route safety across feature modules | 
| Images | Coil 2.6 (`coil-compose`) wrapped in `ExitAsyncImage` | Consistent loading/error states (S2) | 
| Storage | DataStore Preferences + Android Keystore AES-GCM encryption (`SecureTokenStore`) | `EncryptedSharedPreferences` is deprecated | 
| Location | `play-services-location` 21.2 (Fused) in `:core:location` | Reliable one-shot GPS + settings checks | 
| Maps | MapLibre Android in `:core:maps`, depended on **only by `:passenger:feature-ride` (P9)**, loading live style from port 3000 (`/style/style`). P10 & D10 use Compose `Canvas` (`RoutePreview` in `:core:designsystem`) | Keeps Driver APK free of MapLibre native libs; eliminates map lifecycle bugs | 
| Pagination | Hand-written `Paginator<T>` in `:core:model` | Fits `{items, total, page, total_pages, page_size}` cleanly | 
| Push & Realtime | FCM data-only high-priority messages + HTTP polling fallback. No WebSockets | Matches backend contract | 
| Money / Time | `BigDecimal`/verbatim `String` for fares (never `Float`); `OffsetDateTime.parse(...).toInstant()` | Zero rounding or timezone bugs | 
| Logging | Timber (debug only); never log tokens, OTP, phones, or FCM tokens | Privacy | 

## 3. Repository & Module Structure

```
exit/
├── settings.gradle.kts                  # declares ALL 20 modules once in WP-00
├── build.gradle.kts                     # plugin aliases (apply false)
├── gradle/
│   └── libs.versions.toml               # single source of dependency versions
├── local.properties                     # git-ignored; real LAN URLs
├── local.properties.example             # committed template
├── incoming/                            # git-ignored; user drops Firebase JSONs & font .ttf files here
├── scripts/
│   └── check-no-ips.sh                  # pre-commit private-IP guard
├── docs/
│   ├── PLAN.md
│   ├── API_REFERENCE.md
│   └── design/
│       ├── exit_refined_final_screens_50.html
│       └── exit_design_system_component_kit.html
│
├── build-logic/
│   ├── settings.gradle.kts
│   └── convention/
│       ├── build.gradle.kts
│       └── src/main/kotlin/
│           ├── ExitAndroidApplicationPlugin.kt    # id("exit.android.application")
│           ├── ExitAndroidLibraryPlugin.kt        # id("exit.android.library")
│           ├── ExitAndroidComposePlugin.kt        # id("exit.android.compose")
│           ├── ExitAndroidHiltPlugin.kt           # id("exit.android.hilt")
│           ├── ExitAndroidFeaturePlugin.kt        # id("exit.android.feature")
│           └── LocalProps.kt                      # reads local.properties + CI env fallback
│
├── core/
│   ├── model/         # com.exitcreations.exit.core.model
│   │                  # Outcome, AppError, ApiErrorCode, UiText, Role, LatLng, LngLat,
│   │                  # Async, PageEnvelope, Paginator, Constants, Dispatchers,
│   │                  # Formatters (Fare, Distance, DateTime, Phone), ErrorUi
│   ├── designsystem/  # com.exitcreations.exit.core.designsystem
│   │                  # res/font/*, Theme, Color, Type, Shape, Dimens, RoleColors,
│   │                  # SystemBars, IconBuilder, ExitIcons, Components (Tier A/B/C),
│   │                  # RoutePreview (Canvas), RateDriverSheet, ComponentGalleryScreen
│   ├── network/       # com.exitcreations.exit.core.network
│   │                  # AppConfig (BuildConfig), NetworkModule, AuthInterceptor,
│   │                  # TokenAuthenticator, ErrorEnvelope, SafeApiCall, MediaUrl,
│   │                  # ConnectivityObserver, Api interfaces (AuthApi, StandsApi,
│   │                  # RideApi, DriverApi, TourismDjangoApi, TourismApi), all *Dto
│   ├── auth/          # com.exitcreations.exit.core.auth
│   │                  # Session, SessionEvent, SessionManager, SecureTokenStore,
│   │                  # AuthRepository (login, register passenger/driver, logout, profile)
│   ├── location/      # com.exitcreations.exit.core.location
│   │                  # LocationProvider, GpsState, LocationPermissions (S8/S9)
│   ├── maps/          # com.exitcreations.exit.core.maps
│   │                  # ExitMapView, MapTileCacheClient, MapExt
│   ├── push/          # com.exitcreations.exit.core.push
│   │                  # NotificationChannels, NotificationFactory, FcmTokenManager,
│   │                  # RideEventBus, PushPayload, PushHandler, DeepLinks,
│   │                  # BaseExitFirebaseService, AppNavigator (NavCommand bus)
│   ├── ride/          # com.exitcreations.exit.core.ride
│   │                  # RideView (PassengerRide, DriverAssignedRide, DriverOffer),
│   │                  # RideStatus, Estimate, NearbyStand, FareConfig, LastTripStore,
│   │                  # RideRepository, StandsRepository, RatingRepository, ActiveRideStore
│   └── testing/       # com.exitcreations.exit.core.testing
│                      # MainDispatcherRule, FixtureLoader, MockWebServerExt, Fakes
│
├── passenger/
│   ├── app/             # com.exitcreations.exit (applicationId = com.exitcreations.exit)
│   │                    # google-services.json, AndroidManifest, debug/AndroidManifest,
│   │                    # ExitPassengerApplication, MainActivity, PassengerApp,
│   │                    # PassengerNavHost, PassengerRoleModule, PassengerFirebaseService,
│   │                    # StartupViewModel
│   ├── feature-auth/    # com.exitcreations.exit.passenger.auth       (P1, P2, P3)
│   ├── feature-ride/    # com.exitcreations.exit.passenger.ride       (P8–P15)
│   ├── feature-history/ # com.exitcreations.exit.passenger.history    (P16, P17)
│   ├── feature-profile/ # com.exitcreations.exit.passenger.profile    (P19, S14)
│   └── feature-tourism/ # com.exitcreations.exit.passenger.tourism    (P4, P5, P6, P7, P18, TourismRepository)
│
└── driver/
    ├── app/             # com.exitcreations.exit.driver (applicationId = com.exitcreations.exit.driver)
    │                    # google-services.json, AndroidManifest, debug/AndroidManifest,
    │                    # ExitDriverApplication, MainActivity, DriverApp,
    │                    # DriverNavHost, DriverRoleModule, DriverFirebaseService,
    │                    # StartupViewModel
    ├── feature-auth/    # com.exitcreations.exit.driver.auth          (D1, D2, D3–D6, D7)
    ├── feature-home/    # com.exitcreations.exit.driver.home          (D8, D9, DriverOnlineService)
    ├── feature-ride/    # com.exitcreations.exit.driver.ride          (D10, D11, D12, D13)
    └── feature-account/ # com.exitcreations.exit.driver.account       (D14, D15, D16, S14)
```

### Module Dependency Rules (Strictly Enforced)

1. **No feature-to-feature imports:** `:passenger:feature-*` never depends on another `:passenger:feature-*`; `:driver:feature-*` never depends on another `:driver:feature-*`. Cross-feature navigation happens via lambdas wired in `:passenger:app` / `:driver:app` (or `AppNavigator`).

2. **No cross-app dependencies:** Nothing under `:driver:*` imports anything under `:passenger:*` or `:core:maps`.

3. **Core dependency DAG (acyclic):**

   * `:core:model` → Kotlin stdlib, coroutines, `kotlinx-serialization-json` (zero Android UI deps).

   * `:core:designsystem` → `:core:model`, Compose, Coil.

   * `:core:network` → `:core:model`, Retrofit, OkHttp, `kotlinx-serialization`. (Token provider interface defined in `:core:network` and implemented/bound in `:core:auth` to avoid a circular dependency.)

   * `:core:auth` → `:core:model`, `:core:network`, DataStore, Firebase Messaging (for `deleteToken()`).

   * `:core:location` → `:core:model`, `:core:designsystem` (for S8/S9 UI), Play Services Location.

   * `:core:maps` → `:core:model`, `:core:network` (for `AppConfig.mapTileBaseUrl`), OkHttp, MapLibre.

   * `:core:push` → `:core:model`, `:core:auth`, `:core:network`, Firebase Messaging, Lifecycle Process.

   * `:core:ride` → `:core:model`, `:core:network`, `:core:auth`, `:core:push`.

   * `:core:testing` → `:core:model`, `:core:network`, `:core:ride`, JUnit, Coroutines Test, Turbine, MockWebServer.

4. **Convention plugin `exit.android.feature`** automatically applies `exit.android.library`, `exit.android.compose`, `exit.android.hilt`, `kotlin.serialization`, and adds `:core:model`, `:core:designsystem`, `hilt-nav-compose`, `navigation-compose`, `lifecycle-runtime-compose`.

## 4. Gradle Setup, Secrets, Firebase & Manifests (WP-00)

### 4.1 `settings.gradle.kts`

Include `pluginManagement { includeBuild("build-logic") }` and declare all 20 modules once:

```kotlin
include(
    ":core:model", ":core:designsystem", ":core:network", ":core:auth",
    ":core:location", ":core:maps", ":core:push", ":core:ride", ":core:testing",
    ":passenger:app", ":passenger:feature-auth", ":passenger:feature-ride",
    ":passenger:feature-history", ":passenger:feature-profile", ":passenger:feature-tourism",
    ":driver:app", ":driver:feature-auth", ":driver:feature-home",
    ":driver:feature-ride", ":driver:feature-account",
)
```

### 4.2 `gradle/libs.versions.toml`

Use the AGP / Kotlin / KSP / Compose BOM versions from Android Studio's stable template (they must match each other), plus these known-good minimums:

```toml
[versions]
retrofit = "2.11.0"
okhttp = "4.12.0"
kotlinxSerialization = "1.7.3"
coil = "2.6.0"
datastore = "1.1.1"
navigation = "2.8.5"
lifecycle = "2.8.7"
hilt = "2.51.1"
hiltNavCompose = "1.2.0"
playServicesLocation = "21.2.0"
firebaseBom = "33.7.0"
timber = "5.0.1"
coroutines = "1.9.0"
maplibre = "11.5.2"            # or latest stable org.maplibre.gl:android-sdk
coreSplashscreen = "1.0.1"
turbine = "1.1.0"

[libraries]
retrofit = { module = "com.squareup.retrofit2:retrofit", version.ref = "retrofit" }
retrofit-kotlinx = { module = "com.squareup.retrofit2:converter-kotlinx-serialization", version.ref = "retrofit" }
okhttp = { module = "com.squareup.okhttp3:okhttp", version.ref = "okhttp" }
okhttp-logging = { module = "com.squareup.okhttp3:logging-interceptor", version.ref = "okhttp" }
kotlinx-serialization-json = { module = "org.jetbrains.kotlinx:kotlinx-serialization-json", version.ref = "kotlinxSerialization" }
coil-compose = { module = "io.coil-kt:coil-compose", version.ref = "coil" }
datastore-prefs = { module = "androidx.datastore:datastore-preferences", version.ref = "datastore" }
navigation-compose = { module = "androidx.navigation:navigation-compose", version.ref = "navigation" }
lifecycle-runtime-compose = { module = "androidx.lifecycle:lifecycle-runtime-compose", version.ref = "lifecycle" }
lifecycle-viewmodel-compose = { module = "androidx.lifecycle:lifecycle-viewmodel-compose", version.ref = "lifecycle" }
lifecycle-process = { module = "androidx.lifecycle:lifecycle-process", version.ref = "lifecycle" }
hilt-android = { module = "com.google.dagger:hilt-android", version.ref = "hilt" }
hilt-compiler = { module = "com.google.dagger:hilt-android-compiler", version.ref = "hilt" }
hilt-nav-compose = { module = "androidx.hilt:hilt-navigation-compose", version.ref = "hiltNavCompose" }
play-location = { module = "com.google.android.gms:play-services-location", version.ref = "playServicesLocation" }
firebase-bom = { module = "com.google.firebase:firebase-bom", version.ref = "firebaseBom" }
firebase-messaging = { module = "com.google.firebase:firebase-messaging" }
timber = { module = "com.jakewharton.timber:timber", version.ref = "timber" }
coroutines-android = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-android", version.ref = "coroutines" }
coroutines-play = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-play-services", version.ref = "coroutines" }
maplibre-android = { module = "org.maplibre.gl:android-sdk", version.ref = "maplibre" }
core-splashscreen = { module = "androidx.core:core-splashscreen", version.ref = "coreSplashscreen" }
# test
coroutines-test = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-test", version.ref = "coroutines" }
turbine = { module = "app.cash.turbine:turbine", version.ref = "turbine" }
okhttp-mockwebserver = { module = "com.squareup.okhttp3:mockwebserver", version.ref = "okhttp" }
```

### 4.3 `local.properties` & `AppConfig` (Read Once in `:core:network`)

`local.properties` (root, git-ignored; commit `local.properties.example` with `<host>` placeholders):

```properties
exit.api.baseUrl=http://192.168.0.10:8000/api/v1/
exit.tourism.baseUrl=http://192.168.0.10:8080/
exit.map.baseUrl=http://192.168.0.10:3000
```

In `:core:network/build.gradle.kts`, enable `buildFeatures { buildConfig = true }` and read these three keys via `build-logic`'s `LocalProps.kt` (falling back to `System.getenv(...)` for CI). Expose `AppConfig` inside `:core:network`:
* `apiBaseUrl` (normalized with trailing `/`)
* `tourismBaseUrl` (normalized with trailing `/`)
* `mapTileBaseUrl` (normalized without trailing `/`, e.g. `http://192.168.0.10:3000`)

### 4.4 Firebase (`google-services.json`) for Two Apps (Auto-Placed by Agent in WP-00)

* The user drops their two Firebase config files into `incoming/` (any filename, e.g. `google-services.json`, `google-services-driver.json`).
* In `WP-00`, the AI agent inspects `client[].client_info.android_client_info.package_name` inside each `.json` file in `incoming/`:
  * Copies the file containing `com.exitcreations.exit` to `passenger/app/google-services.json`.
  * Copies the file containing `com.exitcreations.exit.driver` to `driver/app/google-services.json`.
  * (If a single file contains both package names, copies it to both paths.)
  * If either package name is missing, stops and asks the user.
* Apply `com.google.gms.google-services` in both `:passenger:app` and `:driver:app` (never in library modules).
* `.gitignore` must include: `local.properties`, `**/google-services.json`, `incoming/`, `*.jks`, `*.keystore`, `keystore.properties`, `**/release/`.
* Add `scripts/check-no-ips.sh` to block staging private IPv4 addresses (`10.*`, `192.168.*`, `172.16–31.*`).

### 4.5 Manifest Essentials (Split Cleanly by App)

* **`:passenger:app`:**

  * App label: `exit`

  * Permissions: `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `POST_NOTIFICATIONS`. (No `FOREGROUND_SERVICE*`, no `CALL_PHONE` — uses `ACTION_DIAL`.)

  * `<service android:name=".PassengerFirebaseService" android:exported="false">` with `MESSAGING_EVENT`.

  * `MainActivity`: `launchMode="singleTop"`, `windowSoftInputMode="adjustResize"`.

  * `passenger/app/src/debug/AndroidManifest.xml`: `<application android:usesCleartextTraffic="true" />`.

* **`:driver:app`:**

  * App label: `exit driver`

  * Permissions: `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `POST_NOTIFICATIONS`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_LOCATION`, `VIBRATE`.

  * `FileProvider` (`res/xml/file_paths.xml`) for `TakePicture` document uploads (D5).

  * `<service android:name=".DriverFirebaseService" android:exported="false">` with `MESSAGING_EVENT`.

  * `<service android:name="com.exitcreations.exit.driver.home.service.DriverOnlineService" android:foregroundServiceType="location" android:exported="false" />`.

  * `MainActivity`: `launchMode="singleTop"`, `windowSoftInputMode="adjustResize"`.

  * `driver/app/src/debug/AndroidManifest.xml`: `<application android:usesCleartextTraffic="true" />`.

* Both `Application` classes (`@HiltAndroidApp`): plant Timber in debug, call `NotificationChannels.createAll(this, role)`. No network calls in `onCreate`.

## 5. Architecture, Error Pipeline & Standards

### 5.1 Layering & Screen Anatomy

* ViewModels talk to Repositories only. DTOs (`*Dto`) never leave `:core:network` / repository mappers. Repositories return `Outcome<T>` and never throw for expected failures.

* Every screen consists of:

  1. `XxxRoute` (`@Composable`, gets `hiltViewModel()`, collects `state` with `collectAsStateWithLifecycle()`, handles `effects`, wires nav lambdas).

  2. `XxxScreen(state, onEvent, modifier)` (stateless, previewable at `widthDp = 360, heightDp = 780`).

  3. `XxxViewModel` (`StateFlow<XxxUiState>`, `fun onEvent(XxxEvent)`, `Channel<XxxEffect>(BUFFERED)`).

  4. `Async<T>` (`Loading | Success(data) | Failure(error)`) for every remote load, rendering Skeleton (S1), Content, Empty (S3), and Error (S4).

* Naming: screen files start with KDoc `/** P11 · Waiting for driver — see PLAN §8.3 */`. Strings live in `res/values/strings.xml` with keys `feature_screen_purpose`.

### 5.2 Unified Error Pipeline (`:core:model` + `:core:network`)

Server error envelope: `{ "error": { "code": "...", "message": "...", "details": { ... } } }`.

* `Outcome<T>` = `Success(value)` | `Failure(AppError)`.

* `AppError` = `Api(httpStatus, code: ApiErrorCode, rawCode, message, details)` | `Network` | `Parse` | `Unexpected`.

* `ApiErrorCode` contains every code in `docs/API_REFERENCE.md` + `UNKNOWN`. **Always branch on `code`, never on `message`.**

* Helper accessors on `AppError.Api`: `attemptsLeft`, `rideId`, `currentStatus`, `fieldErrors: Map<String, List<String>>`, `retryAfterS`.

* `safeApiCall(json) { ... }` rethrows `CancellationException`, maps `HttpException`, `IOException`, `SerializationException`.

**Error Code → UX Contract:**

| Code (HTTP) | Treatment | 
| ----- | ----- | 
| `VALIDATION_ERROR` (400) | Map `details.fields[x]` inline under matching field (S11); unmatched → snackbar. | 
| `INVALID_CREDENTIALS` (401) | Inline under password: `"Invalid phone number or password."` | 
| `NO_DRIVER_ACCOUNT` / `NO_PASSENGER_ACCOUNT` (403) | Inline + link to matching registration screen. | 
| `TOKEN_EXPIRED` (401) | Silent refresh once in `TokenAuthenticator` + retry. Never shown. | 
| `TOKEN_INVALID` (401), `REFRESH_TOKEN_INVALID` (400), `AUTHENTICATION_REQUIRED` (401 logged-in) | Clear session → S7 `"Session expired."` dialog → app's Login screen. | 
| `PERMISSION_DENIED` (403) | Driver app: re-fetch `drivers/details/`; if `!is_approved` → D7. Otherwise generic error. | 
| `NOT_YOUR_RIDE` (403), `RIDE_NOT_FOUND` (404) | Snackbar `"This ride is no longer available"` → `ActiveRideStore.clear()` → Home. | 
| `INVALID_STATE` (409) | **Refetch ride and render returned status.** Snackbar only if tap was lost. | 
| `REQUEST_EXPIRED` (409) | Driver: snackbar `"Request expired"` → Driver Home. | 
| `ACTIVE_RIDE_EXISTS` (409) | Passenger: navigate to `RideTrackingRoute(details.ride_id)`. | 
| `ESTIMATE_EXPIRED` (400) | Silently re-run estimate, snackbar `"Price refreshed"`. | 
| `NO_DRIVERS_AVAILABLE` (503) | Passenger: P14 full-screen state. | 
| `DISPATCH_/QUEUE_/RIDE_SERVICE_/ROUTING_/FARE_CONFIG_UNAVAILABLE` (503) | S4 error state with RETRY. | 
| `GEOMETRY_UNAVAILABLE` (404) | Draw `RoutePreview` with markers only (no polylines). | 
| `WRONG_OTP` (400) | S12: shake, clear boxes, `"N attempts left"`. | 
| `OTP_LOCKED` (429) | S12 locked: disable OTP input; only `CANCEL RIDE` remains enabled. | 
| `NOT_INSIDE_STAND` (403) | D9 geofence note turns red + snackbar; toggle stays off. | 
| `NOT_IN_QUEUE` (409) | Treat as already offline (success). | 
| `ALREADY_RATED` (409) | Treat as success + snackbar `"Already rated"`. | 
| `RATE_LIMITED` (429) | Snackbar `"Too many requests. Try again in {retry_after}s."` | 
| `AppError.Network` | Keep form input. S4 when screen empty, snackbar when content visible. S5 banner runs globally via `ConnectivityObserver`. | 

### 5.3 Networking & Session (`:core:network` + `:core:auth`)

* One shared `OkHttpClient` (connect 10 s, read 20 s, write 30 s; write 60 s via `@Tag` or separate client for driver multipart registration). Debug-only `HttpLoggingInterceptor` with `Authorization` redacted.

* Two Retrofit instances: `@Named("api")` (`AppConfig.apiBaseUrl`) and `@Named("tourism")` (`AppConfig.tourismBaseUrl`). `Json { ignoreUnknownKeys = true; coerceInputValues = true; explicitNulls = false }`.

* `TokenProvider` interface in `:core:network` (implemented by `SessionManager` in `:core:auth`) breaks the network↔auth cycle:

  * `AuthInterceptor` attaches `Authorization: Bearer <access>` whenever present.

  * `TokenAuthenticator` peeks 401 body: on `TOKEN_EXPIRED`, synchronized check → call `POST users/token/refresh/` on a **bare** OkHttpClient → save new access token → retry once (`X-Retried` header). On failure or `TOKEN_INVALID` → `expire()` and return `null`.

* `SecureTokenStore`: DataStore Preferences storing Base64(AES-GCM(token)) keyed by Android Keystore alias `exit_tokens`. Decryption error → logged out.

* Logout sequence: `POST auth/logout/ {refresh}` (best-effort) → `FirebaseMessaging.getInstance().deleteToken()` → clear session + `ActiveRideStore` → (driver app: stop `DriverOnlineService`) → navigate to Welcome (P1 or D1) clearing backstack.

### 5.4 Formatting Rules (Unit-Tested in `:core:model`)

* **Fare (`"85.00"`):** `₹` + strip `.00`, else keep 2 decimals (`₹85`, `₹50.06`). Never round or use `Float`.

* **Ride distance (km):** 1 decimal (`6.4 km`).

* **Place distance (m, Go):** `< 1000` → `980 m`, else `1.2 km`.

* **Stand distance (`distance_meters`):** `944 m away`.

* **Date-time:** `OffsetDateTime.parse(s).toInstant()` formatted as `dd/MM/yyyy · HH:mm` in device timezone (IST).

* **Rating:** `★ 4.5`; if `average_rating == 0.0`, show `NEW` badge.

* **Phone to API:** 10 digits only, strip `+91` and spaces.

* **Polylines:** GeoJSON `[lng, lat]` pairs.

## 6. Design System (`:core:designsystem`)

Build order inside WP-01: **fonts → tokens/theme → `ExitIcons` → Tier A components + `RoutePreview` → debug gallery**.

### 6.1 Tokens (`Color.kt`)

`Night #071D19`, `Pine #0D3028`, `PineSurface #123B30`, `Chalk #F7F9F8`, `Soft #EAF0ED`, `White #FFFFFF`, `Acid #D7F36A`, `Orange #FF6847`, `Sky #A8D8E8`, `Ink #10231F`, `Muted #78847C`, `Line #DCE3DF`, `Danger #D8392A`, `Success #4C9A6C`, `AmberBg #F5E8C8`, `AmberText #6B4D0E`. Copy secondary border/muted-on-dark hexes verbatim from `exit_design_system_component_kit.html` (`#315148`, `#A6B9AD`, `#2C4E44`, `#1B4D3F`). Never invent colors.

### 6.2 Fonts (`core/designsystem/src/main/res/font/`)

In `WP-01`, the AI agent copies `.ttf` files from `incoming/` into `core/designsystem/src/main/res/font/` and renames them strictly to lowercase `snake_case`:

* `space_grotesk_semibold.ttf` (600), `space_grotesk_bold.ttf` (700)

* `dm_sans_regular.ttf` (400), `dm_sans_medium.ttf` (500), `dm_sans_semibold.ttf` (600), `dm_sans_bold.ttf` (700)

* `dm_mono_regular.ttf` (400), `dm_mono_medium.ttf` (500) — map HTML bold mono to `Medium`.

### 6.3 Type Scale (`Type.kt`), Shapes & Role Theming

* Exact sizes/tracking from Kit §2 (`SplashDisplay` 54sp, `FareDisplay` 52sp tnum, `ScreenHeadline` 36sp, `ListHeadline` 34sp, `SectionTitle` 24sp, `CardTitle` 20sp, `Body` 12sp, `Kicker` 10sp uppercase, `FieldLabel` 9.5sp, `ButtonLabel` 10sp). Use `fontFeatureSettings = "tnum"` on numbers.

* Primary buttons = `0.dp` corners. Horizontal screen padding = `18.dp`. Inputs = `1.5.dp` bottom underline.

* `RoleColors`: `PassengerRole(accent = Acid, onAccent = Night, railTop = Acid, railBottom = Orange)`, `DriverRole(accent = Orange, onAccent = Color(0xFF15221D), railTop = Orange, railBottom = Acid)`.

* `ExitTheme(role: Role)` provided at each app root (`Role.PASSENGER` in `:passenger:app`, `Role.DRIVER` in `:driver:app`).

* `ExitScreenScaffold(statusBar: StatusBarTone, bottomBar, content)` handles edge-to-edge status bar coloring (`Dark`, `Orange`, `Sky`, `Chalk`, `Overlay`, `OverlayDark`) and icon contrast.

### 6.4 Icons (`ExitIcons.kt` — Pure Kotlin `ImageVector`)

Use `ImageVector.Builder` + `addPathNodes(d)` (24×24 viewport, `2f` round stroke). Implement the full set from the kit/screens: `ArrowUpRight`, `ArrowLeft`, `Home`, `Compass`, `Heart` (+ `HeartFilled`), `User`, `Eye`, `EyeOff`, `Camera`, `Upload`, `Check`, `X`, `Refresh`, `Phone`, `Navigation`, `Star`, `MapPin`, `MapPinFilled` (30×30 orange pin with Night inner circle), `AlertTriangle`, `Hourglass`, `Search`, `Locate`, `ChevronDown`, `Auto`, `WifiOff`, `LogOut`, `Clock`, `Bell`.

### 6.5 Component Tiers

* **Tier A (WP-01, required for Ride):** `ExitButton` (`Role/Dark/Acid/Danger/Pine`), `ExitOutlineButton`, `ButtonRow`, `BackButton`, `CallCircle`, `RideFab`, `IconAction`, `HeroCircle`, `ExitTextField`, `PasswordField`, `ExitSelect`, `OtpInput` (dark & light), `ExitBottomBar` (5-tab passenger / 3-tab driver), `Kicker`, `AuthHeader`, `ServiceHeader`, `ListHeader`, `HomeHeader`, `CompleteHead`, `ProfileTop`, `TripLine`/`TripField`, `StandBox`, `FareStrip`, `MetricPair`, `RoutePreview` (Canvas), `CountdownBar`, `PersonCard`, `CodeTicket`, `WaitPanel`, `RateDriverSheet` (stateless), `ExitDialog` (`Danger/Neutral/SessionExpired`), `FullMessage`, `ExitSnackbarHost`, `OfflineBanner`, `InAppNotificationBanner`, `Skeleton`, `ExitAsyncImage`, `LiveDot`, `StatusPill`, `NewBadge`.

* **Tier B (WP-07, Tourism):** `CategoryRow`, `NearbyRideCard`, `FilterChipRow`, `PlaceRow`, `ActionTile`, `RateSummary`, `ReviewPreview`, `ReviewCard`, `StarRow`, `ExitTextArea`, `SaveToggle`.

* **Tier C (WP-08, Registration/History/Profile):** `StepDots`, `SegmentedOption`, `UploadSlot`, `ExitToggle`, `QueueBanner`, `GeofenceNote`, `RideHistoryCard`, `StatsRow`, `FactRow`, `ProfileMenuRow`, `SectionDivider`.

## 7. Backend Contract & API Map (`:core:network` + `:core:ride`)

### 7.1 Ride Lifecycle & Business Rules

```
REQUESTED ──(driver accepts)──────────────► ACCEPTED ──(driver verifies OTP)──► COMPLETED
    │                                          │
    ├─(passenger cancels)─► CANCELLED(PASSENGER)◄─(passenger cancels)
    ├─(5 offers / queue empty)─► TIMED_OUT     │
                                               └─(driver cancels)─► CANCELLED(DRIVER)
```

* Dispatch: sequential, `REQUEST_TIMEOUT_S = 30`, `MAX_DISPATCH_ATTEMPTS = 5` (\~150 s max).

* `POST rides/request/` requires `Idempotency-Key` (UUID reused on retries). May synchronously return `status = "TIMED_OUT"` in `201`.

* Estimate cached 120 s per passenger bound to exact coordinates (±1e-6). Pass identical coordinates to `rides/request/`.

* OTP: 4 digits shown to passenger **only while `ACCEPTED`**. Correct OTP → immediate `COMPLETED`, `final_fare = est_fare`. 5 wrong tries → `429 OTP_LOCKED`.

* Always pass `?role=passenger` or `?role=driver` on `GET rides/active/` and `GET rides/history/`.

### 7.2 Polymorphic `RideViewDto` (`GET rides/{id}/` & `GET rides/active/`)

Discriminate by JSON keys via `JsonContentPolymorphicSerializer`:

* `"my_request" in obj` → `DriverOfferDto` (`my_request{state, expires_in_s}`, distances, `dropoff_name` — no fare/coords; coords come from `GET rides/{id}/geometry/`).

* `"passenger_first_name" in obj` → `DriverAssignedDto` (also returned directly by `POST rides/{id}/accept/`).

* Else → `PassengerRideDto` (has nullable `driver`, `otp` only when `ACCEPTED`).

### 7.3 Retrofit Interfaces (Paths Verbatim from `API_REFERENCE.md`)

* **`AuthApi`** (`@Named("api")`): `POST users/login/`, `POST drivers/login/`, `POST users/register/passenger/`, `POST drivers/register/` (multipart), `POST users/token/refresh/`, `POST auth/logout/`, `POST users/update-fcm/`, `GET users/profile/`.

* **`StandsApi`** (`@Named("api")`): `GET stands/states/`, `GET stands/districts/?state_id=`, `GET stands/stands/?district_id=`, `GET stands/nearby/?lat=&lng=`, `POST stands/enter/`, `POST stands/leave/`, `POST stands/heartbeat/`, `GET stands/driver-status/`.

* **`RideApi`** (`@Named("api")`): `GET rides/fare-config/`, `POST rides/estimate/`, `POST rides/request/` (+ `@Header("Idempotency-Key")`), `GET rides/active/?role=`, `GET rides/history/?role=&page=`, `GET rides/{id}/`, `GET rides/{id}/geometry/`, `POST rides/{id}/accept/`, `POST rides/{id}/decline/`, `POST rides/{id}/cancel/`, `POST rides/{id}/verify-otp/`.

* **`DriverApi`** (`@Named("api")`): `GET drivers/details/`, `POST drivers/ratings/`, `PUT drivers/ratings/{id}/`, `GET drivers/ratings/?page=`.

* **`TourismDjangoApi`** (`@Named("api")`): `GET tourism/ratings/?place=&page=`, `POST tourism/ratings/`, `POST tourism/places/{uuid}/save/`, `DELETE tourism/places/{uuid}/save/`.

* **`TourismApi`** (`@Named("tourism")`): `GET places/?lat=&lng=&filter=&page=`, `GET categories/counts?lat=&lng=`, `GET places/search?q=&lat=&lng=`, `GET geo/suggest?q=&lat=&lng=`, `GET place/{uuid}`, `GET saved`.

### 7.4 Client Data-Quality Guards

* **`MediaUrl.normalize(url)`** in `:core:network`: insert missing `/` when matching `^(https?://[^/]+?:\d+)([A-Za-z])` (handles Go's `:9000tourism/...` URLs).

* Map unknown place categories / enum strings gracefully; never crash on new server values.

## 8. Ride Module & FCM Architecture (Priority 1)

### 8.1 `ActiveRideStore` & Polling (`:core:ride`)

`@Singleton` running in `@ApplicationScope`:

* Holds `val ride: StateFlow<RideView?>` and `val notices: SharedFlow<RideNotice>`.

* `restore()` calls `GET rides/active/?role=${appRole}` on app launch, foreground resume (`ON_START`), and post-login.

* `refresh(rideId)` calls `GET rides/{id}/`, updates state, emits notice on status change.

* Listens to `RideEventBus` (from FCM). ViewModels render exclusively from `ActiveRideStore` (idempotent against duplicate push + poll).

* **Polling intervals (active only while screen is `STARTED`):** Passenger P11 = `4 s`; Passenger P12 = `10 s`; Driver D10 = `3 s` (+ 250 ms local countdown tick); Driver D11 = `10 s`.

### 8.2 FCM (`:core:push` + thin app services)

Backend sends **data-only high-priority** messages (`RIDE_REQUEST` and `RIDE_UPDATE`).
**Golden rule:** FCM only signals "something changed". Always call `GET rides/{id}/` to confirm and draw state.

* `BaseExitFirebaseService` in `:core:push` delegates `onMessageReceived` to `PushHandler.handle(data)` and `onNewToken` to `FcmTokenManager.onNewToken(token)`.

* `PassengerFirebaseService` (`:passenger:app`) and `DriverFirebaseService` (`:driver:app`) extend `BaseExitFirebaseService` (`@AndroidEntryPoint`).

* `PushHandler` injects `appRole: Role`:

  * Logged out → ignore.

  * `RIDE_REQUEST` → handled only when `appRole == DRIVER`. Foreground → `AppNavigator.openOffer(...)` + vibrate (no system notification). Background → high-priority heads-up notification on channel `ride_requests` with `setTimeoutAfter(expires_in_s * 1000)`.

  * `RIDE_UPDATE` → emit to `RideEventBus`. Foreground → `ActiveRideStore` refreshes and triggers S6 banner. Background → notification on `ride_updates` channel.

* Token lifecycle (`FcmTokenManager`): upload via `POST users/update-fcm/` after login and on `onNewToken` (queue pending token in DataStore if offline); `deleteToken()` on logout.

### 8.3 Passenger Ride Flow (`:passenger:feature-ride`, WP-04)

* **Routes:** `RideHomeRoute` (P8), `ChooseDestinationRoute(presetLat?, presetLng?, presetName?)` (P9), `EstimateRoute` (P10), `RideTrackingRoute(rideId)` (renders P11/P12/P13/P14/P15 by `status` + `cancelledBy`).

* `RideRequestViewModel` scoped to the `RideRequestGraph` nested nav graph; `LastTripStore` (`@Singleton` in `:core:ride`) keeps last pickup/destination for P14/P15 `TRY AGAIN`.

* **P8:** Redirect to `RideTrackingRoute` if active ride exists. Request location (S8/S9) → parallel `stands/nearby/` + `rides/fare-config/`.

* **P9:** Full-bleed `ExitMapView` (`:core:maps`) + `GET geo/suggest` (300 ms debounce, min 2 chars, `collectLatest`) + fixed centre pin + editable destination name (non-blank, ≤ 200 chars, ≥ 100 m from pickup) + `SEE PRICE ↗`.

* **P10:** `POST rides/estimate/` → `RoutePreview` (Canvas) + fare/distance `MetricPair` + 120 s countdown (auto re-estimate at 0). `BOOK RIDE` generates one `Idempotency-Key` per booking attempt and reuses it on network retries. Handles `201 REQUESTED`, `201 TIMED_OUT`, `409 ACTIVE_RIDE_EXISTS`, `400 ESTIMATE_EXPIRED`, `503 NO_DRIVERS_AVAILABLE`.

* **P11 (`REQUESTED`):** Elapsed `mm:ss` timer from `created_at`, 4 s poll, red `CANCEL REQUEST` with danger dialog.

* **P12 (`ACCEPTED`):** Driver `PersonCard`, fare/distance `StandBox`, `CodeTicket(otp)` (never logged/cached past `ACCEPTED`), `CALL DRIVER` (`ACTION_DIAL`), `CANCEL RIDE` (S13), 10 s poll.

* **P13 (`COMPLETED`):** Sky `CompleteHead`, cash fare, `PersonCard(light)`, `DONE`, `RATE DRIVER ↗` → opens `RateDriverSheet` (`POST drivers/ratings/`).

* **P14 (`TIMED_OUT` / `NO_DRIVERS_AVAILABLE`) & P15 (`CANCELLED` by `DRIVER`):** `FullMessage` with `TRY AGAIN` / `FIND ANOTHER DRIVER` → `EstimateRoute` + `HOME`.

### 8.4 Driver Ride Flow (`:driver:feature-home` + `:driver:feature-ride`, WP-05)

* **Routes:** `DriverHomeRoute` (D8/D9), `DriverOfferRoute(rideId, prefill...)` (D10), `DriverRideRoute(rideId)` (D11/D12/D13 by `status`).

* **D8/D9 (`:driver:feature-home`):** On entry, `restore()` (redirect to D10/D11 if active) → parallel `drivers/details/` (if `!is_approved` → D7) + `stands/driver-status/`.

  * Toggle ON: check notification permission (S10) → location permission (S8) → GPS on (S9) → fresh GPS fix → `POST stands/enter/` → start `DriverOnlineService`. On `NOT_INSIDE_STAND`, highlight geofence note red.

  * Toggle OFF: `POST stands/leave/` → stop `DriverOnlineService`.

  * **`DriverOnlineService`:** Foreground service (`foregroundServiceType="location"`), loops `POST stands/heartbeat/` every `HEARTBEAT_INTERVAL_S` (`15 s` default — verify in §15). Ongoing notification on `driver_online` channel with `Go offline` action. Stays running across declines/cancellations/D11; stops on `verify-otp` (`COMPLETED`), `stands/leave/`, `driver-status=false`, logout, or `TOKEN_INVALID`.

* **D10 (`:driver:feature-ride`):** Opens immediately from FCM prefill + vibrates; disables back while pending. Confirms via `GET rides/{id}/` (`my_request.state == PENDING`) + `GET rides/{id}/geometry/` for `RoutePreview(tall)`. Layout order: `MetricPair` (pickup km / total km) → Destination `StandBox` → `RoutePreview(tall)` → `CountdownBar` + `{n}s to respond` → `DECLINE` (red) + `ACCEPT` (acid). No fare or passenger name.

* **D11 (`ACCEPTED`):** Passenger `PersonCard` + `CallCircle`, `NAVIGATE TO PICKUP ↗` (`google.navigation:q=lat,lng&mode=d` with `geo:` fallback), `"FARE TO COLLECT · ₹X CASH"`, `CodeTicket` + `OtpInput` (auto-submit on 4th digit, lock while in-flight), `VERIFY CODE`, `CANCEL RIDE` (red, S13). Handles `WRONG_OTP` (shake + attempts left) and `OTP_LOCKED` (disable input, keep Cancel).

* **D12 (`COMPLETED`):** Stop `DriverOnlineService`. Sky `CompleteHead`, `NAVIGATE TO DESTINATION ↗` (to `dropoff`), `GO HOME` (lands on D9 Offline).

* **D13 (`CANCELLED` by `PASSENGER`):** Check `GET stands/driver-status/`: if `true` show `"You're back at the front of the queue."`, else `"Go online again to receive rides."`.

## 9. Maps (`:core:maps`) & Route Preview (`:core:designsystem`)

### 9.1 `ExitMapView` & Vector Tile Server (`:core:maps`, Passenger P9 only)

The vector tile server runs on port `3000` (`AppConfig.mapTileBaseUrl`) and serves standard MapLibre MVT resources:
* Style JSON: `GET ${AppConfig.mapTileBaseUrl}/style/style`
* Vector tiles (PBF): `GET ${AppConfig.mapTileBaseUrl}/data/v3/{z}/{x}/{y}.pbf`
* Font glyphs: `GET ${AppConfig.mapTileBaseUrl}/fonts/{fontstack}/{range}.pbf`
* Sprites: `GET ${AppConfig.mapTileBaseUrl}/sprite/sprite`

Client implementation rules:
* **`MapTileCacheClient`:** Before the first `MapView` loads, initialize `MapLibre.getInstance(context)` and configure `HttpRequestUtil.setOkHttpClient(...)` with a dedicated `OkHttpClient` using a **100 MB disk cache** (`File(context.cacheDir, "maplibre_tile_cache")`) and a network interceptor adding `Cache-Control: public, max-age=604800` (7 days).
* **Style loading:** Call `map.setStyle(Style.Builder().fromUri("${AppConfig.mapTileBaseUrl}/style/style"))` once per `MapView` (guard with a `remember` flag). No local `style.json` asset is used.
* **Lifecycle:** Single `remember { MapView(context) }` with a single `LifecycleEventObserver` forwarding `ON_CREATE..ON_DESTROY` and cleaning up in `onDispose`.
* **Current location dot:** Inside the `setStyle` callback, add a local `GeoJsonSource` (`"user-location-source"`) and two `CircleLayer`s (outer halo + inner solid dot) updated when GPS location changes.
* **Destination pin:** P9 uses a fixed Compose overlay (`MapPinFilled`) at the centre of the map (do not use deprecated `MarkerOptions`); read `map.cameraPosition.target` on `addOnCameraIdleListener`.
* **UX & fallback:** Disable rotate/tilt, hide compass, keep OSM attribution above the confirm sheet. On style load failure (`addOnDidFailLoadingMapListener`), show `"Map unavailable — choose from the suggestions"` while keeping `GET /geo/suggest` working.

### 9.2 `RoutePreview` (`:core:designsystem`, P10 & D10)

* Pure Compose `Canvas` on `Night` background with `#1B4D3F` grid, dashed Acid `to_pickup`, solid Orange `to_destination`, markers (Acid stand, white/Night pickup, Orange destination), downsampled to ≤ 400 points, with bottom legend.

## 10. Category & Detail Listing (`:passenger:feature-tourism`, WP-07)

* `TourismRepository` combines `TourismApi` (Go) and `TourismDjangoApi` (Django), normalizing `thumbnail`/`images` via `MediaUrl.normalize`. Uses `Paginator<PlaceCard>` for paginated endpoints (`total_pages == 0` → S3 empty).

* **P4 (Explore — HOME tab):** `ExploreHeader`, 4 × `CategoryRow` via `CategoryMapping.kt` (isolate keys so the 2 hidden keys in §15 are a 1-line edit), `NearbyRideCard` + `RideFab` → `RideHomeRoute` (or `RideTrackingRoute` if active). Parallel `GET categories/counts` + `GET stands/nearby/`.

* **P5 (Category listing — EXPLORE tab):** Orange `ServiceHeader`, chips `ALL | FOOD | STAYS→STAY | HOTELS | SPOTS | ACTIVITY`, infinite-scroll `PlaceRow` list (`GET places/?lat&lng&filter&page`).

* **P6 (Place detail):** Parallel `GET place/{uuid}` + `GET tourism/ratings/?place=&page=1`. Overlay hero + `SaveToggle` (optimistic `POST/DELETE save/`), address, description, Call + Directions `ActionTile` pair, `RateSummary` (`RATE PLACE ↗` unless a review has `is_mine == true`), `ReviewPreview`, `BOOK A RIDE HERE ↗` → `ChooseDestinationRoute(presetLat, presetLng, presetName)`.

* **P7 (Rate place):** Sky header, `StarRow` (1–5), optional `ExitTextArea` (≤ 500 chars), `POST tourism/ratings/`.

* **P18 (Saved — SAVED tab):** `GET saved`, optimistic heart unsave, refetch on `ON_START`.

## 11. Auth, Registration, History, Profiles & System States (WP-03 & WP-08)

* **Passenger Auth (`:passenger:feature-auth`):**

  * P1 Welcome → P2 Login (`POST users/login/`) → save session → S10 notification prompt → `POST users/update-fcm/` → `restore()` → P4 Home.

  * P3 Create account (`POST users/register/passenger/`, JSON only; hide/disable photo slot since backend has no upload endpoint) → auto-login → P4.

* **Driver Auth (`:driver:feature-auth`):**

  * D1 Driver welcome → D2 Driver login (`POST drivers/login/`) → save session → S10 → `update-fcm/` → `GET drivers/details/` → `is_approved` ? DriverHome : D7.

  * D3–D6 4-step registration (graph-scoped `DriverRegistrationViewModel`, `StepDots` 4): D3 personal → D4 vehicle/capacity (`3` or `5`) → D5 3 required photos (`PickVisualMedia`/`TakePicture`+`FileProvider`, compressed ≤ 1280 px JPEG q80) → D6 cascading State → District → Home Stand (`GET stands/states|districts|stands`). Multipart `POST drivers/register/` → auto-login (`drivers/login/`) → D7 (if auto-login fails for existing passenger password, route to D2 with snackbar). Map `400` field errors back to owning step.

  * D7 Application pending: `GET drivers/details/` (`CHECK STATUS` + `ON_START`), logout link.

* **Passenger History & Profile:**

  * `:passenger:feature-history`: P16 Your rides (`Paginator`, pin active ride banner on top if any) → P17 Ride detail (`GET rides/{id}/`, pass `myRating`/`canRate` via route args, reuse `RateDriverSheet` logic).

  * `:passenger:feature-profile`: P19 Profile (`GET users/profile/`), links to P16/P18, S14 Logout dialog.

* **Driver Account (`:driver:feature-account`):**

  * D14 Driver rides (`GET rides/history/?role=driver&page=`).

  * D15 Driver profile (`GET drivers/details/`), menu to D16 + vehicle + home stand + S14 Logout.

  * D16 Ratings & reviews (`GET drivers/ratings/?page=`).

* **System States (S1–S15):** S1 Skeleton, S2 `ExitAsyncImage`, S3 Empty, S4 Error + Retry, S5 Global `OfflineBanner`, S6 `InAppNotificationHost`, S7 `SessionExpired` dialog, S8/S9 Location rationale & GPS off, S10 Notification rationale, S11 Inline validation, S12 OTP error/lock, S13 Danger cancel dialog, S14 Logout dialog, S15 `ExitSnackbarHost` (3 dp role-accent left border).

## 12. Work Packages & Build Order

Execute strictly in order. **Never begin WP-N+1 until WP-N's Verification Gate passes.**

| WP | Scope | Verification Gate (must run & pass) | 
| ----- | ----- | ----- | 
| **WP-00** | `settings.gradle.kts`, `gradle/libs.versions.toml`, `build-logic/` convention plugins, `local.properties.example`, `.gitignore`, `scripts/check-no-ips.sh`, empty skeletons for all 20 modules, auto-place Firebase `google-services.json` files from `incoming/` into `:passenger:app` and `:driver:app`, manifests | `./gradlew :passenger:app:assembleDebug :driver:app:assembleDebug` succeeds; both APKs launch a blank themed screen | 
| **WP-01** | `:core:model` (types, formatters, `Paginator`, `ApiErrorCode`) + `:core:designsystem` (copy & rename `.ttf` fonts from `incoming/` to `res/font/`, tokens, `ExitTheme`, `ExitIcons`, Tier A components, `RoutePreview`, `RateDriverSheet`, `ComponentGalleryScreen`) | `:core:model:testDebugUnitTest` passes (formatters + paginator); gallery previews compile in both roles | 
| **WP-02** | `:core:network` (Retrofit/OkHttp, `AuthInterceptor`, `TokenAuthenticator`, `MediaUrl`, all APIs/DTOs, `RideViewSerializer`), `:core:auth`, `:core:location`, `:core:push` (`PushHandler`, `NotificationChannels`, `FcmTokenManager`), `:core:ride` (`ActiveRideStore`, repos), `:core:testing` | `./gradlew :core:network:testDebugUnitTest :core:auth:testDebugUnitTest :core:push:testDebugUnitTest :core:ride:testDebugUnitTest` pass (MockWebServer tests for token refresh, error envelope, `RideViewSerializer`, `PushHandler`, `ActiveRideStore`) | 
| **WP-03** | Minimal Auth + App Shells: P1, P2 (`:passenger:feature-auth`), D1, D2, D7 (`:driver:feature-auth`), `PassengerNavHost`, `DriverNavHost`, `StartupViewModel`, Role Hilt modules, `PassengerFirebaseService`, `DriverFirebaseService`, global S5/S6/S7/S15 hosts | Both APKs build, log in against live/mock backend, upload FCM token, and route to placeholder Home / D7 | 
| **WP-04** | **Priority 1A — Passenger Ride:** `:core:maps` (`ExitMapView` using port-3000 `/style/style` + 100 MB `MapTileCacheClient` + location `CircleLayer`) + `:passenger:feature-ride` (P8–P15 + `RateDriverSheet` wiring) | `:passenger:feature-ride:testDebugUnitTest` passes (idempotency retry, 120 s estimate refresh, status transitions P11→P15); `:passenger:app:assembleDebug` green | 
| **WP-05** | **Priority 1B — Driver Ride:** `:driver:feature-home` (D8, D9, `DriverOnlineService`) + `:driver:feature-ride` (D10–D13) | `:driver:feature-home:testDebugUnitTest :driver:feature-ride:testDebugUnitTest` pass (geofence error, offer countdown, OTP wrong/locked, cancel re-queue); `:driver:app:assembleDebug` green | 
| **WP-06** | **Ride E2E Hardening:** Verify full edge-case matrix (double-tap book, airplane retry, process death on P11/D10, FCM + poll race, 5 wrong OTPs, simultaneous accept/cancel) | All unit/MockWebServer tests green; manual 2-phone checklist completed | 
| **WP-07** | **Priority 2 — Tourism:** Tier B components in `:core:designsystem` + `:passenger:feature-tourism` (P4, P5, P6, P7, P18) | `:passenger:feature-tourism:testDebugUnitTest` passes (chip filter reset, pagination, optimistic save rollback); `:passenger:app:assembleDebug` green | 
| **WP-08** | **Priority 3 — Remaining Screens:** Tier C components + P3, D3–D6 (4-step multipart register), `:passenger:feature-history` (P16–P17), `:passenger:feature-profile` (P19), `:driver:feature-account` (D14–D16) | All feature unit tests + `./gradlew :passenger:app:assembleDebug :driver:app:assembleDebug` green | 
| **WP-09** | **Release & Hygiene Check:** R8 rules (`kotlinx.serialization`, Retrofit, MapLibre), release minify check for both apps, run `scripts/check-no-ips.sh` | Both `:passenger:app:assembleRelease` and `:driver:app:assembleRelease` compile without ProGuard stripping DTOs | 

## 13. Testing Strategy

* **Unit tests (required in every WP):**

  * `:core:model`: `FareFormatterTest`, `DistanceFormatterTest`, `DateTimeFormatterTest`, `PhoneFormatterTest`, `PaginatorTest`.

  * `:core:network`: `ErrorEnvelopeParserTest`, `RideViewSerializerTest` (all 3 shapes), `TokenAuthenticatorTest` (MockWebServer: refresh once, concurrent 401s, refresh failure → expire), `MediaUrlTest`.

  * `:core:push`: `PushHandlerTest` (role gating, foreground vs background routing, logged-out ignore).

  * `:core:ride`: `ActiveRideStoreTest` (duplicate FCM + poll idempotency, status notices).

  * Feature ViewModels: use fakes from `:core:testing` + `Turbine` + `MainDispatcherRule`.

* **No heavy Robolectric/UI instrumentation suite required for v1** — rely on Compose `@Preview`s (`Loading`, `Content`, `Empty`, `Error`) + ViewModel unit tests + 2-device manual walkthrough in WP-06.

## 14. AI Agent Playbook (Android Studio Agent)

### Strict Rules for the AI Agent

1. **Read before writing:** Before starting any WP, read the referenced sections of `docs/PLAN.md`, the relevant endpoints in `docs/API_REFERENCE.md`, and the exact screen/component markup in `docs/design/exit_refined_final_screens_50.html` and `docs/design/exit_design_system_component_kit.html`.

2. **One WP per session/prompt:** Do not jump ahead to future WPs or refactor unrelated modules.

3. **Respect module boundaries (§3):** Never add a dependency between two feature modules, and never add `:core:maps` to any `:driver:*` module.

4. **No invented visuals or endpoints:** Every hex color comes from `Color.kt`, every spacing/font spec comes from the kit HTML, and every path/JSON key comes verbatim from `API_REFERENCE.md`.

5. **Hands-off `incoming/` asset wiring:**
   * In `WP-00`: inspect `.json` files in `incoming/`, match `package_name` to `com.exitcreations.exit` → `passenger/app/google-services.json` and `com.exitcreations.exit.driver` → `driver/app/google-services.json`. Never fabricate Firebase IDs.
   * In `WP-01`: find all `.ttf` files in `incoming/`, copy and rename them to lowercase `snake_case` in `core/designsystem/src/main/res/font/`.

6. **Verify every WP:** Run the exact `./gradlew` commands in §12 before reporting completion. Fix all compiler warnings/errors you introduced.

7. **Stop on conflicts:** If two source files disagree, do not guess — append the conflict to §15 and ask the user.

### Copy-Paste Task Prompts for Android Studio Agent

* **WP-00:** `Read docs/PLAN.md (§0, §2, §3, §4, §12, §14). Execute WP-00 only: scaffold the multi-module Gradle workspace with build-logic convention plugins, libs.versions.toml, local.properties.example, scripts/check-no-ips.sh, and all 20 module directories. Inspect the Firebase JSON files in incoming/, match package_name, and copy them to passenger/app/google-services.json and driver/app/google-services.json. Run ./gradlew :passenger:app:assembleDebug :driver:app:assembleDebug.`

* **WP-01:** `Read docs/PLAN.md (§5.4, §6, §9.2, §12) and docs/design/exit_design_system_component_kit.html. Execute WP-01 only: implement :core:model and :core:designsystem. Copy and rename the .ttf font files from incoming/ into core/designsystem/src/main/res/font/ (lowercase snake_case), then build tokens, ExitTheme, ExitIcons, Tier A components, RoutePreview Canvas, RateDriverSheet, and ComponentGalleryScreen. Run :core:model:testDebugUnitTest and verify both app debug builds.`

* **WP-02:** `Read docs/PLAN.md (§5.2–5.4, §7, §8.1–8.2, §12, §13) and docs/API_REFERENCE.md. Execute WP-02 only: implement :core:network, :core:auth, :core:location, :core:push, :core:ride, and :core:testing with MockWebServer and unit tests. Run all :core:*:testDebugUnitTest.`

* **WP-03:** `Read docs/PLAN.md (§4.5, §8.1–8.2, §11, §12) and screens P1, P2, D1, D2, D7, S5–S7, S15 in docs/design/exit_refined_final_screens_50.html. Execute WP-03 only: build minimal auth screens and both app shells (:passenger:app, :driver:app) with Hilt Role binding, NavHosts, StartupViewModel, and Firebase services. Verify both debug APKs build.`

* **WP-04:** `Read docs/PLAN.md (§8.3, §9, §12) and screens P8–P15, S8–S10, S13 in docs/design/exit_refined_final_screens_50.html. Execute WP-04 only: implement :core:maps (ExitMapView loading ${AppConfig.mapTileBaseUrl}/style/style with 100 MB MapTileCacheClient and CircleLayer location dot) and :passenger:feature-ride (P8–P15 + RateDriverSheet). Add ViewModel tests and verify :passenger:app:assembleDebug.`

* **WP-05:** `Read docs/PLAN.md (§8.4, §12) and screens D8–D13, S8–S10, S12, S13 in docs/design/exit_refined_final_screens_50.html. Execute WP-05 only: implement :driver:feature-home (D8, D9, DriverOnlineService) and :driver:feature-ride (D10–D13). Do not add :core:maps to any driver module. Add ViewModel tests and verify :driver:app:assembleDebug.`

* **WP-07:** `Read docs/PLAN.md (§6.5 Tier B, §10, §12) and screens P4–P7, P18 in docs/design/exit_refined_final_screens_50.html. Execute WP-07 only: add Tier B components to :core:designsystem and implement :passenger:feature-tourism. Add unit tests and verify :passenger:app:assembleDebug.`

* **WP-08:** `Read docs/PLAN.md (§6.5 Tier C, §11, §12) and screens P3, D3–D6, P16–P17, P19, D14–D16 in docs/design/exit_refined_final_screens_50.html. Execute WP-08 only: add Tier C components and implement remaining auth, history, profile, and driver account modules. Verify both debug APKs and all unit tests pass.`

* **WP-09:** `Read docs/PLAN.md (§12 WP-09, §15). Add ProGuard/R8 keep rules for kotlinx.serialization, Retrofit, and MapLibre, run scripts/check-no-ips.sh, and verify release builds for :passenger:app and :driver:app.`

## 15. Known Quirks, Conflicts & Checklist

1. **Dual-app `google-services.json`:** Confirm both `com.exitcreations.exit` and `com.exitcreations.exit.driver` exist in the Firebase files in `incoming/` before WP-00.

2. **Go thumbnail URL bug:** `API_REFERENCE.md` shows `http://<host>:9000tourism/thumbnails/...` (missing `/`). Keep `MediaUrl.normalize()` in `:core:network` until fixed server-side.

3. **`GET /categories/counts` hidden keys:** `API_REFERENCE.md` only prints `PLACES_TO_SEE` and `EAT_DRINK` (`"... 2 more"`). Hit the live endpoint before WP-07 and fill the other two keys in `CategoryMapping.kt`.

4. **Driver heartbeat TTL:** `Constants.HEARTBEAT_INTERVAL_S = 15L` is a placeholder — verify against the backend Redis TTL (must be `≤ TTL / 2`).

5. **P3 profile photo slot:** Present in HTML mockup, but `POST /api/v1/users/register/passenger/` is JSON-only with no photo upload field. Hide or disable it in v1.

6. **Editing driver ratings after restart:** `GET /rides/history/` returns `my_rating` (int) without the rating `id`, so `PUT /drivers/ratings/{id}/` cannot be called after app restart. Render existing `my_rating` as read-only in P17.

7. **`verify-otp` auth header in API doc:** `API_REFERENCE.md` lists `driver, passenger`, but `403 PERMISSION_DENIED` confirms it is **driver-only**.