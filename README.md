# SaloAleh

Weekly salawat tap competition — Android & iOS, built with Kotlin Multiplatform.

![Visitors](https://visits.mo3ta.top/c/cfampTm5)
[![Build](https://github.com/MahmoudMabrok/SaloAleh/actions/workflows/build.yml/badge.svg)](https://github.com/MahmoudMabrok/SaloAleh/actions/workflows/build.yml)
![Platform](https://img.shields.io/badge/platform-Android%20%7C%20iOS-brightgreen)
![KMP](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin)
[![Google Play](https://img.shields.io/badge/Google_Play-download-414141?logo=googleplay&logoColor=white)](https://play.google.com/store/apps/details?id=tools.mo3ta.salo)

---

## Links

- [Landing page](https://mahmoudmabrok.github.io/SaloAleh/) — the public site for the weekly competition.
- [Google Play](https://play.google.com/store/apps/details?id=tools.mo3ta.salo) — Android store listing (`tools.mo3ta.salo`).
- [Pending reviews](https://mahmoudmabrok.github.io/SaloAleh/experiences-review.html) — review and approve pending community experiences before they are published.

---

## Links

- **Landing page:** https://mahmoudmabrok.github.io/SaloAleh/
- **Google Play:** https://play.google.com/store/apps/details?id=tools.mo3ta.salo
- **Pending reviews:** https://mahmoudmabrok.github.io/SaloAleh/experiences-review.html — review and approve community experiences waiting in the queue.

<a href="https://play.google.com/store/apps/details?id=tools.mo3ta.salo"><img alt="Get it on Google Play" src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" height="80"></a>

---

## Screenshots

Phone screenshots from the Google Play listing, in store order.

| Weekly leaderboard | Daily challenges | Plant a palm | Palm leaderboard | Kalimat scale |
| --- | --- | --- | --- | --- |
| <img src="docs/screenshots/play-01-leaderboard.webp" width="200" alt="Weekly salawat totals and leaderboard"> | <img src="docs/screenshots/play-02-challenges.webp" width="200" alt="Daily challenges"> | <img src="docs/screenshots/play-03-ghars.webp" width="200" alt="Ghars palm-planting challenge"> | <img src="docs/screenshots/play-04-ghars-leaderboard.webp" width="200" alt="Ghars leaderboard"> | <img src="docs/screenshots/play-05-kalimat.webp" width="200" alt="Kalimat scale counter"> |

---

## Features

### Core

- **Weekly salawat counter** — tap to send salawat, count accumulates for the active competition round
- **Friday bonus** — 2× score multiplier on Fridays (Cairo timezone, `Africa/Cairo`)
- **Competition rounds** — weekly cycles; round resets every Friday at midnight Cairo time; round key format `YYYY-WW`

### Leaderboard

- Top 10 players globally, ranked by score for the current round
- Anonymous display tag: `{COUNTRY} • {last-6-of-hashed-id}` (e.g. `EG • A3F9C2`)
- Country code detected per platform (network SIM → locale fallback on Android; `NSLocale` on iOS)
- Refreshes every 30 minutes (note shown in leaderboard sheet)
- Real-time sync via Firebase Realtime Database

### Achievements

- **Streak badges** — 7-day streak (`STREAK_7`), 30-day streak (`STREAK_30`)
- **Rank badges** — earned for finishing 1st–10th place in a completed round (10 distinct badge assets)
- Achievement celebration dialog shown on first unlock
- Achievements history screen shows all earned badges with earned date

### Engagement

- Daily open streak tracking (increments once per calendar day)
- Notification opt-in with rationale dialog (no forced permission request)

---

## Architecture

SaloAleh uses a strict unidirectional layer dependency: `UI → Presentation → Domain → Data`. Platform-specific behaviour is injected via interfaces (`NetworkTimeProvider`, `CountryCodeProvider`) using Koin DI.

```mermaid
graph TD
    subgraph UI["UI Layer — Compose Multiplatform"]
        MLS["MohamedLoversScreen"]
        AS["AchievementsScreen"]
        Dialogs["AchievementCelebrationDialog\nNotificationRationaleDialog"]
    end
    subgraph Presentation["Presentation Layer"]
        MLVM["MohamedLoversViewModel"]
        AVM["AchievementsViewModel"]
    end
    subgraph Domain["Domain Layer"]
        Repo["MohamedLoversRepository"]
        Models["MohamedLoversModels\nEngagementModels"]
    end
    subgraph Data["Data Layer"]
        FBC["MohamedLoversFirebaseClient"]
        SS["MohamedLoversSessionStore"]
        ES["EngagementStore"]
        NTP["NetworkTimeProvider ⟨interface⟩"]
        CC["CountryCodeProvider ⟨interface⟩"]
        SHA["Sha256"]
        CWU["CompetitionWindowUtils"]
    end

    MLS --> MLVM
    AS --> AVM
    MLVM --> Repo
    AVM --> ES
    Repo --> FBC
    Repo --> SS
    Repo --> NTP
    Repo --> CC
    FBC --> SHA
```

---

## C4 Models

### C1 — System Context

```mermaid
graph LR
    User["👤 User\n(Android or iOS)"]
    App["SaloAleh\n(KMP App)"]
    Firebase[("Firebase RTDB\n(Leaderboard)")]
    NTP["NTP Server\n(Android: Kronos)"]

    User -->|"taps, views leaderboard"| App
    App -->|"read/write leaderboard entries"| Firebase
    App -->|"sync competition window time"| NTP
```

### C2 — Container

```mermaid
graph TD
    subgraph Clients["Client Devices"]
        Android["Android App\nMainActivity\nKoin: androidModule"]
        iOS["iOS App\nMainViewController\nKoin: iosModule"]
    end

    subgraph KMP["KMP Shared Module — app/src/commonMain"]
        UIL["UI\nCompose Multiplatform screens"]
        PL["Presentation\nViewModels + UiState"]
        DL["Domain\nRepository + Models"]
        DAL["Data\nFirebase · Session · Time · Country · Crypto"]
    end

    Storage[("Device Storage\nmultiplatform-settings\nSharedPrefs / NSUserDefaults")]
    RTDB[("Firebase RTDB\nLeaderboard data")]

    Android -->|"embeds KMP as AAR"| KMP
    iOS -->|"embeds KMP as XCFramework"| KMP
    DAL --> Storage
    DAL --> RTDB
```

### C3 — Component (KMP Shared Module)

```mermaid
graph TD
    MLS["MohamedLoversScreen"] --> MLVM["MohamedLoversViewModel"]
    AS["AchievementsScreen"] --> AVM["AchievementsViewModel"]
    MLVM --> Repo["MohamedLoversRepository"]
    AVM --> ES["EngagementStore"]
    Repo --> FBC["MohamedLoversFirebaseClient"]
    Repo --> SS["MohamedLoversSessionStore"]
    Repo --> NTP["NetworkTimeProvider\n⟨platform impl⟩"]
    Repo --> CC["CountryCodeProvider\n⟨platform impl⟩"]
    FBC --> SHA["Sha256\ndevice identity hashing"]
    SS --> Settings["multiplatform-settings"]
    ES --> Settings
    AppModule["AppModule\nKoin wiring"] -.->|"provides"| Repo
    AppModule -.->|"provides"| FBC
    AppModule -.->|"provides"| SS
    AppModule -.->|"provides"| ES
```

---

## Architecture Decision Records

Summary of key technical decisions. Each ADR is a permanent record — superseded decisions are marked.

---

### ADR-0001 — Kotlin Multiplatform over separate Android and iOS codebases

**Status:** Accepted

**Context:** App targets both Android and iOS. Maintaining two separate codebases doubles logic bugs and diverges UX over time.

**Decision:** Use Kotlin Multiplatform (KMP) with Compose Multiplatform for shared UI. One `app/` module compiles to Android AAR and iOS XCFramework. Platform-specific code limited to `androidMain` / `iosMain` source sets.

**Consequences:** Single source of truth for business logic, UI, and data flow. Trade-off: iOS build requires Xcode + CocoaPods; KMP ecosystem is younger than native iOS tooling.

---

### ADR-0002 — Koin over Hilt for dependency injection

**Status:** Accepted

**Context:** Hilt is Android-only (`javax.inject` annotations, Gradle plugin). KMP shared module cannot depend on Hilt.

**Decision:** Use Koin (`koin-core`, `koin-compose`, `koin-compose-viewmodel`). DI configured in `commonMain/di/AppModule.kt`; platform modules (`androidModule`, `iosModule`) provide platform-specific bindings.

**Consequences:** DI works identically on both platforms. Trade-off: Koin uses runtime resolution (no compile-time verification like Hilt/Dagger).

---

### ADR-0003 — SHA-256 hashed UUID over Firebase Anonymous Authentication

**Status:** Accepted

**Context:** Firebase Anonymous Auth incurs per-user cost at scale and requires network calls at app launch. App needs only a stable anonymous identity for leaderboard entries.

**Decision:** Generate a random UUID on first launch, persist it via `multiplatform-settings`, and SHA-256 hash it (`data/crypto/Sha256.kt`) before sending to Firebase. No Firebase Auth used.

**Consequences:** Zero auth cost. Identity is device-local — uninstall loses it. Leaderboard tag is last-6-chars of hash, so collisions are negligible at current scale.

---

### ADR-0004 — No UseCase layer — Repository as orchestrator

**Status:** Accepted

**Context:** Standard clean architecture adds a UseCase layer between ViewModel and Repository. For this app, the Repository already orchestrates non-trivially: `bootstrap()` merges 4 data sources; `flushPendingSession()` has retry/guard logic.

**Decision:** ViewModel calls Repository directly. Repository is the orchestrator. No UseCase classes.

**Consequences:** Fewer files and less indirection. Trade-off: if use cases multiply, Repository may become a god object — revisit if it exceeds ~300 lines of substantive logic.

---

### ADR-0005 — GitLive Firebase Kotlin SDK over platform-specific Firebase SDKs

**Status:** Accepted

**Context:** Firebase Android SDK and Firebase iOS SDK have different APIs. Using them directly in KMP would require `expect/actual` wrappers for every Firebase call.

**Decision:** Use the GitLive `firebase-kotlin-sdk` (`firebase-database`, `firebase-auth`). It provides a unified Kotlin API over both native SDKs via `expect/actual` internally.

**Consequences:** Firebase calls written once in `commonMain`. Trade-off: GitLive SDK may lag behind Firebase native SDK releases; API surface is smaller than native.

---

### ADR-0006 — multiplatform-settings over direct SharedPreferences / NSUserDefaults

**Status:** Accepted

**Context:** `SharedPreferences` is Android-only; `NSUserDefaults` is iOS-only. Session store and engagement store both need key-value persistence in `commonMain`.

**Decision:** Use Russhwolf `multiplatform-settings` library. Provides a common `Settings` interface backed by `SharedPreferences` on Android and `NSUserDefaults` on iOS.

**Consequences:** Persistence code written once in `commonMain`. No platform-specific storage wrappers needed.

---

## Requirements

| Tool | Version |
|------|---------|
| JDK | 17+ |
| Android SDK | API 24+ |
| Xcode | 15+ (iOS only) |
| CocoaPods | latest (`sudo gem install cocoapods`) |

## Run Android

```bash
# Build debug APK
./gradlew assembleDebug

# Install on connected device / running emulator
adb install app/build/outputs/apk/debug/app-debug.apk

# Or build + install in one step
./gradlew installDebug
```

## Run iOS (Simulator)

```bash
# 1. Build the KMP shared framework
./gradlew :app:linkDebugFrameworkIosSimulatorArm64

# 2. Build the iOS app (uses CocoaPods workspace)
xcodebuild \
  -workspace iosApp/iosApp.xcworkspace \
  -scheme SaloAleh \
  -configuration Debug \
  -derivedDataPath build/ios-dd \
  -destination 'platform=iOS Simulator,name=iPhone 17' \
  build

# 3. Install and launch on the booted simulator
SIMULATOR_ID=$(xcrun simctl list devices booted | grep -m1 iPhone | sed 's/.*(\(.*\)).*/\1/')
APP_PATH=$(find build/ios-dd/Build/Products/Debug-iphonesimulator -name "SaloAleh.app" | head -1)
xcrun simctl install "$SIMULATOR_ID" "$APP_PATH"
xcrun simctl launch "$SIMULATOR_ID" tools.mo3ta.salo
```

## Project Structure

```
SaloAleh/
├── app/                            # KMP shared module (Android + iOS logic + UI)
│   └── src/
│       ├── commonMain/kotlin/tools/mo3ta/salo/
│       │   ├── data/
│       │   │   ├── country/        # CountryCodeProvider interface
│       │   │   ├── crypto/         # Sha256 (device identity)
│       │   │   ├── engagement/     # EngagementStore (streaks, open count)
│       │   │   ├── firebase/       # MohamedLoversFirebaseClient
│       │   │   ├── session/        # MohamedLoversSessionStore (pending taps)
│       │   │   └── time/           # NetworkTimeProvider interface + CompetitionWindowUtils
│       │   ├── domain/             # MohamedLoversRepository, Models
│       │   ├── presentation/       # MohamedLoversViewModel, AchievementsViewModel, UiState
│       │   ├── ui/                 # Compose screens and components
│       │   │   └── components/     # InfoSheet, Counter, SkyBackground, Palette, Fonts…
│       │   ├── analytics/          # AnalyticsManager interface + NoOp impl
│       │   ├── di/                 # AppModule (Koin)
│       │   └── App.kt              # Compose entry point
│       ├── androidMain/kotlin/     # Android impls: KronosNetworkTimeProvider, AndroidCountryCodeProvider
│       └── iosMain/kotlin/         # iOS impls: IosNetworkTimeProvider, IosCountryCodeProvider
├── iosApp/                         # Native Swift iOS shell (AppDelegate, CocoaPods workspace)
├── docs/
│   ├── screenshots/                # Play Store phone screenshots (see Screenshots section)
│   └── superpowers/                # Design specs and implementation plans
├── scripts/                        # CI and leaderboard scripts
└── .github/workflows/
    ├── build.yml                   # Android + KMP build CI
    ├── deploy.yml                  # Release deploy
    └── leaderboard-populate.yml    # Scheduled leaderboard population
```
