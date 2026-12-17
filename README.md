# SakhtYar (ساخت‌یار)

**SakhtYar** is a native, offline-first Android construction calculator and project estimation application built with Kotlin, Jetpack Compose, Material 3, Room, and DataStore.

## Key Features

- **100% Offline-First**: All material calculations, unit conversions, currency formatting, and project storage run locally on-device with zero internet dependency.
- **Six Construction Calculators**:
  1. **Tile & Ceramic Calculator**: Room dimensions, tile dimensions, waste percentage, net/extra/final purchase quantities.
  2. **Wall Paint Calculator**: Wall dimensions, wall count, door & window deductions, coats, coverage rate, and recommended purchase volume.
  3. **Concrete & Mix Calculator**: Length, width, thickness, optional safety margin, total cubic volume, and estimated 50 kg cement bags.
  4. **Flooring & Parquet Calculator**: Room dimensions, package coverage, waste percentage, required packages, and total package coverage.
  5. **Area & Dimensions Calculator**: Rectangle, Square, Triangle, and Circle with live geometric preview, formulas, area, and perimeter.
  6. **Construction Cost Estimator**: Dynamic material rows (name, quantity, unit price), labor costs, additional expenses, and itemized cost breakdown.
- **Local Project Management (Room)**: Create, edit, and delete projects; save calculations directly from any tool into a project; track cumulative project costs across restarts.
- **Bilingual RTL & LTR**: Full Persian (default, RTL) and English (LTR) support with bundled `Vazirmatn` and `Plus Jakarta Sans` typography, Light/Dark/System themes, Metric/Imperial units, and multi-currency display (`IRT`, `IRR`, `USD`, `EUR`).
- **Freemium Entitlement Architecture**: Clean `EntitlementRepository` boundary separating free limits (up to 3 projects) and Pro features (unlimited projects, report export) from calculation logic without fake payment flows.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3 (Adaptive `NavigationBar` / `NavigationRail`, Edge-to-Edge)
- **Architecture**: MVVM + Repository Pattern
- **Persistence**: Room (SQLite + KSP) & Jetpack DataStore Preferences
- **Testing**: JUnit 4 & Robolectric

## Build & Installation Instructions

### Prerequisites
- Android Studio Ladybug / Meerkat or newer
- JDK 17+
- Android SDK (API 36) with `minSdk = 26`

### Build via Gradle
```bash
# Run unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Build Debug APK
./gradlew :app:assembleDebug
```
The debug APK is generated at:
`app/build/outputs/apk/debug/app-debug.apk`

### Install on Device
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Continuous Integration
GitHub Actions workflow is configured in `.github/workflows/android-build.yml` and runs on pushes to `main` and manual `workflow_dispatch` triggers to test, build, and upload the debug APK artifact.
