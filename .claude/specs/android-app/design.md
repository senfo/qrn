# Design Document

## Overview

QRN is a greenfield Android application built with Kotlin, Jetpack Compose, and Clean Architecture. The app has three primary screens (Dashboard, History, Settings), a background sync worker, and a notification system. Data flows from two public HTTPS APIs through a repository layer into Room, then up through use cases and ViewModels to Compose UI via StateFlow.

## Steering Document Alignment

### Technical Standards (CLAUDE.md)
- **Kotlin + Jetpack Compose**: All UI is declarative Compose; no XML layouts.
- **MVVM + Clean Architecture**: Three distinct layers — data, domain, presentation — with dependency direction pointing inward toward domain.
- **Hilt DI**: All dependencies injected via Hilt; no manual service locator.
- **Retrofit + OkHttp**: All HTTP calls through Retrofit interfaces backed by OkHttp with a logging interceptor in debug builds only.
- **Room**: Single database for solar readings and band condition snapshots.
- **Min SDK 26 / Target SDK 35**: No deprecated APIs; use WindowInsets API for edge-to-edge.

### Project Structure (CLAUDE.md)
Feature-based package structure. Each feature owns its data, domain, and presentation sub-packages. Cross-cutting concerns (DI modules, database, networking, workers) live in `core/`.

## Code Reuse Analysis

This is a greenfield project. Design establishes the baseline patterns that all future features will reuse.

### Existing Components to Leverage
- **WorkManager**: Background periodic sync (Jetpack, already in tech stack).
- **Room**: Reactive Flow queries — ViewModels observe Room Flows via repository.
- **DataStore Preferences**: Type-safe settings persistence.
- **Kotlin Coroutines + Flow**: Async data pipeline from network to UI; no RxJava.

### Integration Points
- **NOAA SWPC REST API**: `https://services.swpc.noaa.gov/products/summary/solar-geophysical-activity.json` — JSON, no auth.
- **HamQSL XML feed**: `https://www.hamqsl.com/solarxml.php` — XML, no auth; parsed with XmlPullParser on `Dispatchers.IO` (blocking parse must not run on the coroutine caller's dispatcher).
- **Android Notification System**: NotificationCompat + NotificationManagerCompat; API 26+ notification channels.
- **Chart library**: Vico (Compose-native, Kotlin-first). **New dependency — must be flagged per CLAUDE.md policy before adding to `build.gradle.kts`.** Selected over MPAndroidChart (not Compose-native) and custom Canvas (insufficient time budget for initial release).

## Architecture

Clean Architecture with three layers. The domain layer has zero Android dependencies.

```mermaid
graph TD
    subgraph Presentation
        VM[ViewModel] --> UI[Compose Screen]
        UI --> VM
    end
    subgraph Domain
        UC[Use Case] --> RI[Repository Interface]
        UC --> DM[Domain Models]
    end
    subgraph Data
        REPO[Repository Impl] --> REMOTE[Remote Data Sources]
        REPO --> LOCAL[Room DAO]
        REMOTE --> API1[NOAA SWPC API]
        REMOTE --> API2[HamQSL XML API]
    end
    VM --> UC
    REPO --> RI
    WORKER[SolarDataSyncWorker] --> UC
    WORKER --> NOTIF[SolarNotificationManager]
```

Data refresh is triggered by either user pull-to-refresh (foreground) or `SolarDataSyncWorker` (WorkManager periodic). Both paths write to Room; ViewModels observe Room via Flow and react to any write.

## Components and Interfaces

### Domain Models

**SolarReading**
- Purpose: Canonical in-memory representation of one solar data snapshot.
- Fields: `timestamp: Instant`, `sfi: Int`, `kIndex: Int`, `aIndex: Int`, `ssn: Int`, `xrayClass: XrayClass?`, `source: DataSource`

**BandCondition**
- Purpose: Predicted condition for a single HF band at a given moment.
- Fields: `band: HfBand`, `level: ConditionLevel`, `reasoning: List<String>`, `delta: ConditionDelta`
- Enums: `HfBand` (M160, M80, M40, M20, M17, M15, M12, M10); `ConditionLevel` (POOR, FAIR, GOOD, EXCELLENT); `ConditionDelta` (IMPROVED, DEGRADED, UNCHANGED)

**SolarIndexLevel**
- Purpose: Color-coded qualitative label for each solar index displayed on the Dashboard (closes R2.2).
- Enum values: `GOOD` (green), `FAIR` (yellow), `POOR` (red/disturbed)
- Threshold constants (companion object on `SolarIndexLevel`):
  - SFI: GOOD >= 120; FAIR >= 80; POOR < 80
  - K-index: GOOD <= 2; FAIR <= 3; POOR >= 4
  - A-index: GOOD <= 7; FAIR <= 19; POOR >= 20
  - SSN: GOOD >= 100; FAIR >= 40; POOR < 40
- `fun sfiLevel(sfi: Int): SolarIndexLevel` — pure function, fully unit-testable.

### BandConditionEngine
- Purpose: Stateless computation of band conditions from a `SolarReading` and local hour.
- Interfaces: `fun compute(reading: SolarReading, localHour: Int): List<BandCondition>`
- Algorithm:
  1. Base score per band from SFI lookup table (higher SFI benefits higher-frequency bands more).
  2. Geomagnetic penalty: K >= 4 = full penalty; K == 3 = half penalty; K <= 2 = none. Polar-path bands (160m, 80m) receive 2x multiplier on the penalty.
  3. Time-of-day modifier: 160m/80m improve at night (localHour 20–06); 10m/12m/15m improve at midday (10–14).
  4. Score mapped to ConditionLevel: < 30 = POOR, 30–59 = FAIR, 60–84 = GOOD, >= 85 = EXCELLENT.
- Dependencies: None (pure Kotlin, fully unit-testable without mocks).

### ISolarRepository (Interface)
- Placement: `core/domain/repository/` — shared by `dashboard` and `history` features to avoid cross-feature imports.
- `fun observeLatest(): Flow<SolarReading?>`
- `fun observeHistory(days: Int): Flow<List<SolarReading>>`
- `suspend fun refresh(): Result<SolarReading>`

### SolarRepositoryImpl
- Purpose: Fetches from NOAA and HamQSL, merges results, persists to Room.
- Merge strategy: NOAA is primary; HamQSL fills null fields. If both fail, returns `Result.failure`.
- Dependencies: `NoaaRemoteSource`, `HamQslRemoteSource`, `SolarReadingDao`

### NoaaRemoteSource
- Purpose: Retrofit service for the NOAA SWPC JSON endpoint.
- Interfaces: `suspend fun fetchSolarActivity(): NoaaSolarDto`
- Dependencies: Retrofit, OkHttp

### HamQslRemoteSource
- Purpose: OkHttp call + XmlPullParser for the HamQSL XML feed.
- Interfaces: `suspend fun fetchSolarData(): HamQslDto`
- Dependencies: OkHttp

### SolarReadingDao (Room)
- `@Insert suspend fun insert(entity: SolarReadingEntity)`
- `@Query fun observeLatest(): Flow<SolarReadingEntity?>`
- `@Query fun observeHistory(sinceEpochMs: Long): Flow<List<SolarReadingEntity>>`
- `@Query suspend fun getSecondLatest(): SolarReadingEntity?` — used by `SolarNotificationManager` to compare previous vs. current reading for threshold crossings.
- `@Query suspend fun deleteOlderThan(epochMs: Long)` (prune readings > 30 days old)

### Use Cases
- **GetCurrentSolarDataUseCase**: `operator fun invoke(): Flow<SolarReading?>`
- **GetBandConditionsUseCase**: `operator fun invoke(): Flow<List<BandCondition>>` — implemented as `combine(repo.observeLatest(), clockFlow) { reading, hour -> engine.compute(reading, hour) }` where `clockFlow` emits the current local hour, refreshing when the hour changes.
- **GetBandConditionsForReadingUseCase**: `operator fun invoke(reading: SolarReading): List<BandCondition>` — synchronous, used by `HistoryViewModel` to compute band conditions for a selected historical reading without bypassing the use case layer.
- **RefreshSolarDataUseCase**: `suspend operator fun invoke(): Result<Unit>`
- **GetSolarHistoryUseCase**: `operator fun invoke(): Flow<List<SolarReading>>` — last 7 days

### DashboardViewModel
- Exposes: `StateFlow<DashboardUiState>`
- UiState: `solarReading: SolarReading?`, `bandConditions: List<BandCondition>`, `isLoading: Boolean`, `isOffline: Boolean`, `isStale: Boolean`, `error: String?`
- Dependencies: `GetCurrentSolarDataUseCase`, `GetBandConditionsUseCase`, `RefreshSolarDataUseCase`, `IConnectivityObserver`

### HistoryViewModel
- Exposes: `StateFlow<HistoryUiState>`
- UiState: `readings: List<SolarReading>`, `selectedReading: SolarReading?`, `bandConditionsAtSelected: List<BandCondition>?`, `isEmpty: Boolean`
- `isEmpty` is true when `readings.size < 2`; the UI renders an empty state instead of the chart in this case (R5.2).
- Dependencies: `GetSolarHistoryUseCase`, `GetBandConditionsForReadingUseCase`

### SettingsViewModel
- Exposes: `StateFlow<SettingsUiState>`
- UiState: `refreshInterval: RefreshInterval`, `notificationsEnabled: Map<NotificationEvent, Boolean>`, `theme: AppTheme`
- Dependencies: `ISettingsRepository`

### SolarDataSyncWorker
- Purpose: WorkManager `CoroutineWorker`; calls `RefreshSolarDataUseCase` then evaluates notification triggers.
- Injected via `HiltWorkerFactory`.
- Retry: exponential back-off, max 3 attempts.
- Dependencies: `RefreshSolarDataUseCase`, `SolarNotificationManager`, `ISettingsRepository`

### WorkManagerScheduler
- Purpose: Reacts to `RefreshInterval` setting changes and (re)schedules or cancels the unique periodic work.
- Interfaces: `fun schedule(interval: RefreshInterval)` — calls `WorkManager.enqueueUniquePeriodicWork` with the chosen interval, or `cancelUniqueWork` when `interval == MANUAL`. Work name: `"solar_data_sync"`.
- Invoked by `SettingsViewModel` whenever the refresh interval setting changes (R4.1, R7.3).
- Dependencies: `WorkManager`

### IConnectivityObserver
- Purpose: Wraps `ConnectivityManager.registerDefaultNetworkCallback` (API 24+, within Min SDK 26) to expose network availability as a Flow.
- Interfaces: `fun observe(): Flow<ConnectivityStatus>` where `ConnectivityStatus` is `AVAILABLE` or `UNAVAILABLE`.
- Used by `DashboardViewModel` to set `isOffline` in UiState.

### ISettingsRepository
- Purpose: Read/write `AppSettings` keys from DataStore Preferences.
- Interfaces:
  - `fun observeRefreshInterval(): Flow<RefreshInterval>`
  - `fun observeTheme(): Flow<AppTheme>`
  - `fun observeNotificationEnabled(event: NotificationEvent): Flow<Boolean>`
  - `suspend fun setRefreshInterval(interval: RefreshInterval)`
  - `suspend fun setTheme(theme: AppTheme)`
  - `suspend fun setNotificationEnabled(event: NotificationEvent, enabled: Boolean)`
  - `suspend fun getLastNotificationTime(event: NotificationEvent): Long`
  - `suspend fun setLastNotificationTime(event: NotificationEvent, epochMs: Long)`
  - `suspend fun isNotificationPermissionPrompted(): Boolean`
  - `suspend fun markNotificationPermissionPrompted()`

### SolarNotificationManager
- Purpose: Compares latest `SolarReading` to previous reading and fires notifications on threshold crossings.
- Previous reading is retrieved via `SolarReadingDao.getSecondLatest()` and passed in by `SolarDataSyncWorker` alongside the new reading.
- Channels (API 26+): `geomagnetic_storm` (HIGH priority), `propagation_update` (DEFAULT priority).
- Deduplication: reads/writes `LAST_NOTIF_<EVENT_KEY>` timestamps via `ISettingsRepository`; suppresses if < 60 min since last fire and condition unchanged.
- Notification permission gate: checks `NotificationManagerCompat.areNotificationsEnabled()` before posting; no-ops silently if denied.
- Dependencies: `NotificationManagerCompat`, `ISettingsRepository`, `SolarReadingDao`

## Data Models

### SolarReadingEntity (Room)
```
SolarReadingEntity
- id: Long (primary key, autoGenerate = true)
- timestampUtc: Long (Unix epoch ms)
- sfi: Int
- kIndex: Int
- aIndex: Int
- ssn: Int
- xrayClass: String? (nullable, e.g. "M5.2")
- source: String ("NOAA" | "HAMQSL" | "MERGED")
```

### AppSettings (DataStore Preferences keys)
```
REFRESH_INTERVAL_MINUTES: Int (15 | 30 | 60 | -1 for manual only; default: 30)
NOTIF_K_STORM: Boolean (default: true)
NOTIF_K_RECOVERY: Boolean (default: true)
NOTIF_SFI_JUMP: Boolean (default: true)
NOTIF_FLARE: Boolean (default: true)
THEME: String ("SYSTEM" | "LIGHT" | "DARK"; default: "SYSTEM")
LAST_NOTIF_K_STORM: Long (epoch ms; default: 0)
LAST_NOTIF_K_RECOVERY: Long (epoch ms; default: 0)
LAST_NOTIF_SFI_JUMP: Long (epoch ms; default: 0)
LAST_NOTIF_FLARE: Long (epoch ms; default: 0)
NOTIF_PERMISSION_PROMPTED: Boolean (default: false) — tracks whether the one-time permission prompt has fired (R6.6); set in MainActivity.onCreate
```

### Room Database
```
@Database(version = 1, entities = [SolarReadingEntity::class])
Migration policy: fallbackToDestructiveMigration() for v1 (acceptable for initial release; document any v2+ migrations explicitly).
```

## Compose Screen Structure

One Composable per file, feature-based package layout:

```
com.qrn/
  core/
    di/               AppModule, DatabaseModule, NetworkModule, WorkerModule
    database/         QrnDatabase, SolarReadingDao
    network/          RetrofitFactory, OkHttpClientFactory
    worker/           SolarDataSyncWorker, WorkManagerScheduler
    notification/     SolarNotificationManager
    connectivity/     IConnectivityObserver
    domain/
      repository/     ISolarRepository (interface — shared by dashboard and history)
    settings/         ISettingsRepository
  dashboard/
    data/
      remote/         NoaaRemoteSource, HamQslRemoteSource, dto/
      local/          (DAO lives in core/database)
      repository/     SolarRepositoryImpl
    domain/
      model/          SolarReading, BandCondition, HfBand, ConditionLevel,
                      ConditionDelta, SolarIndexLevel
      engine/         BandConditionEngine
      usecase/        GetCurrentSolarDataUseCase, GetBandConditionsUseCase,
                      GetBandConditionsForReadingUseCase, RefreshSolarDataUseCase
    presentation/
      viewmodel/      DashboardViewModel, DashboardUiState
      ui/             DashboardScreen, SolarIndexCard, FlareAlertBanner,
                      BandConditionRow, BandDetailBottomSheet
  history/
    domain/
      usecase/        GetSolarHistoryUseCase
    presentation/
      viewmodel/      HistoryViewModel, HistoryUiState
      ui/             HistoryScreen, SolarHistoryChart, HistoryDetailCard
  settings/
    data/             ISettingsRepository
    presentation/
      viewmodel/      SettingsViewModel, SettingsUiState
      ui/             SettingsScreen
  navigation/         QrnNavHost, QrnDestination
  MainActivity.kt
  QrnApplication.kt
```

Navigation: single-activity, Compose Navigation. Three top-level destinations: Dashboard (start), History, Settings. Bottom navigation bar. `BandDetailBottomSheet` is a `ModalBottomSheet` driven by ViewModel state (not a separate nav destination) to avoid back-stack complexity and preserve scroll position on the Dashboard.

**NFR Usability notes**: All interactive elements use `Modifier.heightIn(min = 48.dp)` to meet the 48dp tap target requirement. Color choices for `SolarIndexLevel` and `ConditionLevel` use `MaterialTheme.colorScheme` tokens (error, tertiary, primary) which are WCAG AA compliant by default in Material 3. Theme switching is wired at `QrnApp` composable level by observing `SettingsViewModel.theme` and wrapping in the appropriate `MaterialTheme`.

## Error Handling

### Error Scenarios

1. **Network unavailable at launch**
   - Handling: Repository emits cached data (or null); ViewModel sets `isOffline = true`.
   - User Impact: Dashboard shows cached values with "Offline" chip; pull-to-refresh snackbar says "No connection."

2. **API returns malformed JSON or XML**
   - Handling: Remote source catches `IOException` / `JsonDataException` / `XmlPullParserException`, returns `Result.failure`; repository tries the other source, then falls back to cache.
   - User Impact: Silent if one source succeeds; "Data unavailable" snackbar if both fail.

3. **Room query on empty database**
   - Handling: DAO Flow emits `null`; ViewModel sets `solarReading = null`, `isLoading = false`.
   - User Impact: Dashboard empty state with "Pull to refresh" prompt.

4. **WorkManager task exhausts retries**
   - Handling: Worker returns `Result.failure()`; WorkManager stops. Next scheduled window retries.
   - User Impact: Staleness warning appears when user opens app if cache > 24 hours old.

5. **Notification permission denied**
   - Handling: `SolarNotificationManager` checks `NotificationManagerCompat.areNotificationsEnabled()` before posting; no-ops silently.
   - User Impact: No notifications delivered; Settings screen shows permission rationale.

## Testing Strategy

### Unit Testing
- `BandConditionEngine` — table-driven tests (JUnit5 + parameterized) covering all SFI/K-index/time-of-day combinations and boundary conditions. No mocks needed.
- `SolarRepositoryImpl` — Mockk fakes for `NoaaRemoteSource`, `HamQslRemoteSource`, `SolarReadingDao`; test merge strategy, failure fallback.
- `DashboardViewModel`, `HistoryViewModel`, `SettingsViewModel` — Mockk fakes for use cases; Flow assertions with Turbine.
- `SolarNotificationManager` — mock `NotificationManagerCompat` and `ISettingsRepository`; verify deduplication and threshold crossings.

### Integration Testing
- `SolarReadingDao` — in-memory Room database; test insert, observe-latest, observe-history, and prune queries.
- `SolarDataSyncWorker` — `TestListenableWorkerBuilder`; verify refresh is called and notification manager is triggered.

### End-to-End Testing
- Not required for initial release per CLAUDE.md constraints.
