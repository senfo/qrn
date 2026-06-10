# Implementation Plan

## Task Overview

Bottom-up implementation following Clean Architecture dependency direction: domain models first, then data layer, then use cases, then connectivity/scheduling/notification infrastructure, then ViewModels, then DI wiring, then workers, then UI, then entry points. Tests are written immediately after each component they cover.

## Steering Document Compliance

- Feature-based package structure per CLAUDE.md; one Composable per file.
- All interface names prefixed with `I` (e.g., `ISolarRepository`, `IConnectivityObserver`); implementation classes do not use the prefix.
- No new dependencies added without flagging; Vico chart library flagged in design.md.
- JUnit5 + Mockk for unit tests; in-memory Room for DAO integration tests; no UI tests.

## Atomic Task Requirements

**Each task must meet these criteria for optimal agent execution:**
- **File Scope**: Touches 1-3 related files maximum
- **Time Boxing**: Completable in 15-30 minutes
- **Single Purpose**: One testable outcome per task
- **Specific Files**: Must specify exact files to create/modify
- **Agent-Friendly**: Clear input/output with minimal context switching

## Task Format Guidelines

- Use checkbox format: `- [ ] Task number. Task description`
- **Specify files**: Always include exact file paths to create/modify
- **Include implementation details** as bullet points
- Reference requirements using: `_Requirements: X.Y, Z.A_`
- Reference existing code to leverage using: `_Leverage: path/to/file.kt_`

---

## Tasks

### Group 1 — Project Scaffolding

- [x] 1. Configure app-level build.gradle.kts with all dependencies
  - File: `app/build.gradle.kts`
  - Add Hilt, Room, Retrofit + Moshi, OkHttp, WorkManager, DataStore, Compose, Compose Navigation, Vico, kotlinx-coroutines-test, Turbine, Mockk, JUnit5 dependencies
  - Apply `kotlin-kapt` and `com.google.dagger.hilt.android` plugins
  - Set `compileSdk 35`, `minSdk 26`, `targetSdk 35`; enable `buildFeatures { compose = true }`
  - _Requirements: NFR_

- [x] 2. Configure AndroidManifest.xml
  - File: `app/src/main/AndroidManifest.xml`
  - Add `INTERNET` and `POST_NOTIFICATIONS` permissions
  - Declare `MainActivity` with `android:exported="true"` and edge-to-edge theme
  - Declare `QrnApplication` as the application class
  - Note: WorkManager handles its own boot scheduling internally; no `RECEIVE_BOOT_COMPLETED` permission or custom BroadcastReceiver needed
  - _Requirements: R1.1, R6_

---

### Group 2 — Core Domain Models

- [x] 3. Create solar reading domain models
  - Files: `app/src/main/kotlin/com/qrn/dashboard/domain/model/SolarReading.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/model/XrayClass.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/model/DataSource.kt`
  - `SolarReading` — data class: `timestamp: Instant`, `sfi: Int`, `kIndex: Int`, `aIndex: Int`, `ssn: Int`, `xrayClass: XrayClass?`, `source: DataSource`
  - `XrayClass` — enum: `A, B, C, M, X`; companion fun `parse(raw: String): XrayClass?` (parses e.g. "M5.2" → `M`)
  - `DataSource` — enum: `NOAA, HAMQSL, MERGED`
  - No Android imports
  - _Requirements: R1.2, R2.1_

- [x] 4. Create band condition domain models
  - Files: `app/src/main/kotlin/com/qrn/dashboard/domain/model/BandCondition.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/model/HfBand.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/model/ConditionLevel.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/model/ConditionDelta.kt`
  - `HfBand` — enum: `M160, M80, M40, M20, M17, M15, M12, M10`; `val meters: Int` property
  - `ConditionLevel` — enum: `POOR, FAIR, GOOD, EXCELLENT`; `val displayName: String`
  - `ConditionDelta` — enum: `IMPROVED, DEGRADED, UNCHANGED`
  - `BandCondition` — data class: `band: HfBand`, `level: ConditionLevel`, `reasoning: List<String>`, `delta: ConditionDelta`
  - _Requirements: R3.1, R3.2, R3.5_

- [x] 5. Create SolarIndexLevel with threshold constants
  - File: `app/src/main/kotlin/com/qrn/dashboard/domain/model/SolarIndexLevel.kt`
  - `SolarIndexLevel` — enum: `GOOD, FAIR, POOR`
  - Companion object with pure functions: `fun forSfi(sfi: Int): SolarIndexLevel`, `fun forKIndex(k: Int): SolarIndexLevel`, `fun forAIndex(a: Int): SolarIndexLevel`, `fun forSsn(ssn: Int): SolarIndexLevel`
  - Thresholds: SFI — GOOD ≥ 120, FAIR ≥ 80, POOR < 80; K — GOOD ≤ 2, FAIR ≤ 3, POOR ≥ 4; A — GOOD ≤ 7, FAIR ≤ 19, POOR ≥ 20; SSN — GOOD ≥ 100, FAIR ≥ 40, POOR < 40
  - _Requirements: R2.2_

---

### Group 3 — Core Database

- [x] 6. Create Room entity and database
  - Files: `app/src/main/kotlin/com/qrn/core/database/SolarReadingEntity.kt`, `app/src/main/kotlin/com/qrn/core/database/QrnDatabase.kt`
  - `SolarReadingEntity` — `@Entity(tableName = "solar_readings")`, fields: `id: Long` (PK autoGenerate), `timestampUtc: Long`, `sfi: Int`, `kIndex: Int`, `aIndex: Int`, `ssn: Int`, `xrayClass: String?`, `source: String`
  - `QrnDatabase` — `@Database(entities = [SolarReadingEntity::class], version = 1)`, abstract `fun solarReadingDao(): SolarReadingDao`, `fallbackToDestructiveMigration()` (v1: acceptable for initial release)
  - _Requirements: R1.2_

- [x] 7. Create SolarReadingDao
  - File: `app/src/main/kotlin/com/qrn/core/database/SolarReadingDao.kt`
  - `@Insert(onConflict = REPLACE) suspend fun insert(entity: SolarReadingEntity)`
  - `@Query("SELECT * FROM solar_readings ORDER BY timestampUtc DESC LIMIT 1") fun observeLatest(): Flow<SolarReadingEntity?>`
  - `@Query("SELECT * FROM solar_readings WHERE timestampUtc >= :sinceMs ORDER BY timestampUtc ASC") fun observeHistory(sinceMs: Long): Flow<List<SolarReadingEntity>>`
  - `@Query("SELECT * FROM solar_readings ORDER BY timestampUtc DESC LIMIT 1 OFFSET 1") suspend fun getSecondLatest(): SolarReadingEntity?`
  - `@Query("DELETE FROM solar_readings WHERE timestampUtc < :epochMs") suspend fun deleteOlderThan(epochMs: Long)`
  - _Requirements: R1.2, R4.2, R5.1_

- [x] 8. Write SolarReadingDao integration tests
  - File: `app/src/test/kotlin/com/qrn/core/database/SolarReadingDaoTest.kt`
  - In-memory Room database with `Room.inMemoryDatabaseBuilder`
  - Table-driven tests: insert + observeLatest, insert multiple + observeHistory range, getSecondLatest with 0/1/2+ rows, deleteOlderThan boundary
  - Use `kotlinx-coroutines-test` and `app.cash.turbine` to collect Flows
  - _Requirements: R1.2, R4.2, R5.1_

---

### Group 4 — Core Network

- [x] 9. Create OkHttp and Retrofit factories
  - Files: `app/src/main/kotlin/com/qrn/core/network/OkHttpClientFactory.kt`, `app/src/main/kotlin/com/qrn/core/network/RetrofitFactory.kt`
  - `OkHttpClientFactory.create(debug: Boolean): OkHttpClient` — adds `HttpLoggingInterceptor(BODY)` only when `debug = true`; 10s connect/read/write timeouts
  - `RetrofitFactory.create(baseUrl: String, client: OkHttpClient): Retrofit` — Moshi converter factory with KotlinJsonAdapterFactory; Kotlin coroutines call adapter
  - _Requirements: NFR Security, R1.1_

---

### Group 5 — Core Repository Interface

- [x] 10. Create ISolarRepository interface
  - File: `app/src/main/kotlin/com/qrn/core/domain/repository/ISolarRepository.kt`
  - `fun observeLatest(): Flow<SolarReading?>`
  - `fun observeHistory(days: Int): Flow<List<SolarReading>>`
  - `suspend fun refresh(): Result<SolarReading>`
  - Placed in `core/` (not `dashboard/`) so both `dashboard` and `history` features can reference it without cross-feature imports
  - No Android imports
  - _Requirements: R1.2, R1.3, R4.2, R5.1_

---

### Group 6 — Dashboard DTOs and Remote Sources

- [x] 11. Create NOAA DTO and Retrofit service
  - Files: `app/src/main/kotlin/com/qrn/dashboard/data/remote/dto/NoaaSolarDto.kt`, `app/src/main/kotlin/com/qrn/dashboard/data/remote/NoaaRemoteSource.kt`
  - `NoaaSolarDto` — Moshi `@Json`-annotated data class with fields from the NOAA endpoint: `solarFlux: String?` (maps to SFI), `aIndex: String?`, `kIndex: String?`, `xrayFlux: String?`, `reportDatetime: String?`. Note: NOAA's `solar-geophysical-activity.json` does not provide SSN; `ssn` on `SolarReading` is sourced exclusively from HamQSL.
  - `NoaaRemoteSource` — Retrofit interface: `@GET("products/summary/solar-geophysical-activity.json") suspend fun fetchSolarActivity(): NoaaSolarDto`; base URL: `https://services.swpc.noaa.gov/`
  - _Requirements: R1.1_

- [x] 12. Create HamQSL DTO and XML remote source
  - Files: `app/src/main/kotlin/com/qrn/dashboard/data/remote/dto/HamQslDto.kt`, `app/src/main/kotlin/com/qrn/dashboard/data/remote/HamQslRemoteSource.kt`
  - `HamQslDto` — data class: `sfi: Int?`, `kIndex: Int?`, `aIndex: Int?`, `ssn: Int?`, `xrayClass: String?`
  - `HamQslRemoteSource.fetchSolarData(): HamQslDto` — OkHttp GET `https://www.hamqsl.com/solarxml.php`; parse response with `XmlPullParser` wrapped in `withContext(Dispatchers.IO)` (blocking parse must not run on caller dispatcher); map to `HamQslDto`; wrap all exceptions in `Result.failure` and rethrow as `IOException`
  - _Requirements: R1.1_

---

### Group 7 — Dashboard Repository Implementation

- [x] 13. Create mapper functions (entity ↔ domain)
  - File: `app/src/main/kotlin/com/qrn/dashboard/data/repository/SolarReadingMapper.kt`
  - `SolarReadingEntity.toDomain(): SolarReading`
  - `SolarReading.toEntity(): SolarReadingEntity`
  - `NoaaSolarDto.toPartialReading(): SolarReading` — parses numeric strings; `ssn = 0` (placeholder; HamQSL fills it)
  - `HamQslDto.mergeInto(primary: SolarReading): SolarReading` — overwrites `ssn` from HamQSL; fills any other null fields; sets `source = MERGED`
  - _Requirements: R1.2_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/domain/model/SolarReading.kt`, `app/src/main/kotlin/com/qrn/core/database/SolarReadingEntity.kt`, `app/src/main/kotlin/com/qrn/dashboard/data/remote/dto/NoaaSolarDto.kt`, `app/src/main/kotlin/com/qrn/dashboard/data/remote/dto/HamQslDto.kt`_

- [x] 14. Create SolarRepositoryImpl
  - File: `app/src/main/kotlin/com/qrn/dashboard/data/repository/SolarRepositoryImpl.kt`
  - Implements `ISolarRepository`
  - `observeLatest()` — maps DAO Flow with `.map { it?.toDomain() }`
  - `observeHistory(days)` — computes `sinceMs`; maps DAO Flow
  - `refresh()`:
    - Launches `noaaSource.fetchSolarActivity()` and `hamQslSource.fetchSolarData()` concurrently via `async`
    - Merges: NOAA primary → `mergeInto` with HamQSL; if NOAA fails but HamQSL succeeds, use HamQSL alone; if both fail, `Result.failure`
    - On success: `dao.insert(reading.toEntity())`, `dao.deleteOlderThan(30 days ago)`
    - Returns `Result<SolarReading>`
  - _Requirements: R1.1, R1.2, R1.3_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/domain/repository/ISolarRepository.kt`, `app/src/main/kotlin/com/qrn/core/database/SolarReadingDao.kt`, `app/src/main/kotlin/com/qrn/dashboard/data/repository/SolarReadingMapper.kt`_

- [x] 15. Write SolarRepositoryImpl unit tests
  - File: `app/src/test/kotlin/com/qrn/dashboard/data/repository/SolarRepositoryImplTest.kt`
  - Mockk fakes for `NoaaRemoteSource`, `HamQslRemoteSource`, `SolarReadingDao`
  - Test cases: both sources succeed (merge sets `source = MERGED`, `ssn` from HamQSL), NOAA fails + HamQSL succeeds (source = HAMQSL), both fail returns `Result.failure`, DAO `insert` called on success, `deleteOlderThan` called after insert, NOAA succeeds + HamQSL fails (source = NOAA, `ssn` defaults to 0)
  - _Requirements: R1.1, R1.2, R1.3_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/data/repository/SolarRepositoryImpl.kt`_

---

### Group 8 — Band Condition Engine

- [x] 16. Create BandConditionEngine
  - File: `app/src/main/kotlin/com/qrn/dashboard/domain/engine/BandConditionEngine.kt`
  - `fun compute(reading: SolarReading, localHour: Int): List<BandCondition>`
  - SFI base score per band — lookup table: M10 peaks at SFI 200 (max 80 pts), M12/M15 peak at 180, M17/M20 at 160, M40 at 130, M80/M160 at 100; interpolate linearly between 0 and peak
  - Geomagnetic penalty deducted from base score: K ≥ 4 → 25 pts; K == 3 → 12 pts; K ≤ 2 → 0 pts. Polar bands (M160, M80) receive 2× multiplier on the penalty
  - Time-of-day modifier: +15 pts to M160/M80 when `localHour in 20..23 || localHour in 0..6`; +15 pts to M10/M12/M15 when `localHour in 10..14`
  - Score → ConditionLevel: < 30 = POOR, 30–59 = FAIR, 60–84 = GOOD, ≥ 85 = EXCELLENT
  - `delta` is always `UNCHANGED` from this engine; callers set deltas by diffing against a prior result
  - No Android imports; pure Kotlin
  - _Requirements: R3.1, R3.2, R3.3_

- [x] 17. Write BandConditionEngine unit tests
  - File: `app/src/test/kotlin/com/qrn/dashboard/domain/engine/BandConditionEngineTest.kt`
  - JUnit5 `@ParameterizedTest` with `@MethodSource` covering: low SFI (70) / high SFI (180), K=2/3/4/5, night / midday / other hour, boundary score values mapping to each ConditionLevel
  - Verify polar-path 2× penalty: at K=4, M160 level is lower than M20 given same SFI
  - Verify K=3 half-penalty: M160 worse than at K=2, better than at K=4
  - _Requirements: R3.2, R3.3_

---

### Group 9 — Dashboard Use Cases

- [x] 18. Create GetCurrentSolarDataUseCase
  - File: `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/GetCurrentSolarDataUseCase.kt`
  - `operator fun invoke(): Flow<SolarReading?>` — delegates to `ISolarRepository.observeLatest()`
  - Constructor-injected `ISolarRepository`
  - _Requirements: R1, R2_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/domain/repository/ISolarRepository.kt`_

- [x] 19. Create GetBandConditionsUseCase
  - File: `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/GetBandConditionsUseCase.kt`
  - `operator fun invoke(): Flow<List<BandCondition>>`
  - `combine(repo.observeLatest(), hourFlow()) { reading, hour -> if (reading == null) emptyList() else engine.compute(reading, hour) }`
  - `hourFlow()` — private fun: `flow { while(true) { emit(LocalTime.now().hour); delay(60_000L) } }.distinctUntilChanged()`
  - Delta computation: hold previous result in `MutableStateFlow<List<BandCondition>>`; compare current vs previous by `band`; set `delta` field; update previous
  - _Requirements: R3.1, R3.2, R3.5_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/domain/engine/BandConditionEngine.kt`, `app/src/main/kotlin/com/qrn/core/domain/repository/ISolarRepository.kt`_

- [x] 20. Create GetBandConditionsForReadingUseCase
  - File: `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/GetBandConditionsForReadingUseCase.kt`
  - `operator fun invoke(reading: SolarReading, localHour: Int = LocalTime.now().hour): List<BandCondition>`
  - Synchronous; delegates directly to `BandConditionEngine.compute(reading, localHour)`
  - Used by `HistoryViewModel` to compute band conditions for a selected historical reading without bypassing the use case layer
  - _Requirements: R5.4_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/domain/engine/BandConditionEngine.kt`_

- [x] 21. Create RefreshSolarDataUseCase
  - File: `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/RefreshSolarDataUseCase.kt`
  - `suspend operator fun invoke(): Result<Unit>` — calls `ISolarRepository.refresh()`, maps `Result<SolarReading>` to `Result<Unit>`
  - _Requirements: R1.1, R4.5_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/domain/repository/ISolarRepository.kt`_

---

### Group 10 — History Use Case

- [x] 22. Create GetSolarHistoryUseCase
  - File: `app/src/main/kotlin/com/qrn/history/domain/usecase/GetSolarHistoryUseCase.kt`
  - `operator fun invoke(): Flow<List<SolarReading>>` — calls `ISolarRepository.observeHistory(days = 7)`
  - _Requirements: R5.1_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/domain/repository/ISolarRepository.kt`_

---

### Group 11 — Settings Repository

- [x] 23. Create ISettingsRepository interface
  - File: `app/src/main/kotlin/com/qrn/core/settings/ISettingsRepository.kt`
  - Define `RefreshInterval` sealed class: `MIN_15, MIN_30, MIN_60, MANUAL`; each with `val minutes: Int` (-1 for MANUAL)
  - Define `AppTheme` enum: `SYSTEM, LIGHT, DARK`
  - Define `NotificationEvent` enum: `K_STORM, K_RECOVERY, SFI_JUMP, FLARE`
  - Interface methods (all suspend or Flow as appropriate per design.md)
  - _Requirements: R6, R7_

- [x] 24. Create SettingsRepositoryImpl
  - File: `app/src/main/kotlin/com/qrn/core/settings/SettingsRepositoryImpl.kt`
  - Implements `ISettingsRepository` using `DataStore<Preferences>`
  - Private `object PreferencesKeys` with all `Preferences.Key<T>` constants (REFRESH_INTERVAL_MINUTES, NOTIF_K_STORM, NOTIF_K_RECOVERY, NOTIF_SFI_JUMP, NOTIF_FLARE, THEME, LAST_NOTIF_* per event, NOTIF_PERMISSION_PROMPTED)
  - All `observe*` functions: `dataStore.data.map { prefs -> prefs[key] ?: default }.distinctUntilChanged()`
  - All `set*` functions: `dataStore.edit { prefs -> prefs[key] = value }`
  - _Requirements: R6, R7.2_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/settings/ISettingsRepository.kt`_

---

### Group 12 — Connectivity

- [x] 25. Create IConnectivityObserver and ConnectivityObserverImpl
  - Files: `app/src/main/kotlin/com/qrn/core/connectivity/IConnectivityObserver.kt`, `app/src/main/kotlin/com/qrn/core/connectivity/ConnectivityObserverImpl.kt`
  - `IConnectivityObserver` interface: `fun observe(): Flow<ConnectivityStatus>`; `enum class ConnectivityStatus { AVAILABLE, UNAVAILABLE }`
  - `ConnectivityObserverImpl`: `ConnectivityManager.registerDefaultNetworkCallback` (API 24+, within Min SDK 26); wraps callbacks in `callbackFlow { ... awaitClose { unregisterNetworkCallback } }`; emits current status on subscribe
  - _Requirements: R4.3, R4.4_

---

### Group 13 — WorkManager Scheduler

- [x] 26. Create WorkManagerScheduler
  - File: `app/src/main/kotlin/com/qrn/core/worker/WorkManagerScheduler.kt`
  - `fun schedule(interval: RefreshInterval, context: Context)`:
    - `MANUAL` → `WorkManager.getInstance(context).cancelUniqueWork("solar_data_sync")`
    - Otherwise → `enqueueUniquePeriodicWork("solar_data_sync", ExistingPeriodicWorkPolicy.KEEP, PeriodicWorkRequestBuilder<SolarDataSyncWorker>(interval.minutes.toLong(), MINUTES).setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED)).setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, MINUTES).build())`
  - _Requirements: R4.1, R7.3_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/settings/ISettingsRepository.kt`_

---

### Group 14 — Notifications

- [x] 27. Create SolarNotificationManager
  - File: `app/src/main/kotlin/com/qrn/core/notification/SolarNotificationManager.kt`
  - `fun createChannels(context: Context)` — creates `geomagnetic_storm` (IMPORTANCE_HIGH) and `propagation_update` (IMPORTANCE_DEFAULT) channels on API 26+
  - `suspend fun evaluate(previous: SolarReading?, current: SolarReading)`:
    1. Guard: `if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return`
    2. For each `NotificationEvent`: check toggle via `ISettingsRepository.observeNotificationEnabled(event).first()`
    3. Check deduplication: `now - settings.getLastNotificationTime(event) < 60.minutes && conditionUnchanged(previous, current, event)` → skip
    4. Evaluate threshold: K_STORM (current.kIndex ≥ 4), K_RECOVERY (previous?.kIndex ≥ 4 && current.kIndex ≤ 2), SFI_JUMP (current.sfi - (previous?.sfi ?: current.sfi) ≥ 15), FLARE (current.xrayClass in listOf(M, X))
    5. If threshold met: post `NotificationCompat.Builder` notification on the appropriate channel; `settings.setLastNotificationTime(event, now)`
  - _Requirements: R6.1, R6.2, R6.3, R6.4, R6.5, R6.7_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/settings/ISettingsRepository.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/model/SolarReading.kt`_

- [x] 28. Write SolarNotificationManager unit tests
  - File: `app/src/test/kotlin/com/qrn/core/notification/SolarNotificationManagerTest.kt`
  - Mockk `NotificationManagerCompat`, `ISettingsRepository`
  - Test cases: K_STORM fires when kIndex transitions to 4, K_STORM suppressed within 60 min with condition unchanged, K_RECOVERY fires after kIndex drops from 5 to 2, SFI_JUMP fires when delta ≥ 15, FLARE fires for M-class, FLARE fires for X-class, notification toggle disabled suppresses posting, `areNotificationsEnabled() = false` suppresses all
  - _Requirements: R6.1, R6.2, R6.3, R6.4, R6.5, R6.6, R6.7_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/notification/SolarNotificationManager.kt`_

---

### Group 15 — ViewModels

- [x] 29. Create DashboardViewModel and UiState
  - Files: `app/src/main/kotlin/com/qrn/dashboard/presentation/viewmodel/DashboardUiState.kt`, `app/src/main/kotlin/com/qrn/dashboard/presentation/viewmodel/DashboardViewModel.kt`
  - `DashboardUiState` — data class: `solarReading: SolarReading?`, `bandConditions: List<BandCondition>`, `isLoading: Boolean`, `isOffline: Boolean`, `isStale: Boolean`, `error: String?`, `selectedBand: HfBand?`
  - `DashboardViewModel` — `@HiltViewModel`; `combine(getSolarData(), getBandConditions(), connectivityObserver.observe())` → `StateFlow<DashboardUiState>`
  - `isStale = reading != null && (Instant.now() - reading.timestamp) > 24.hours`
  - `refresh()` — sets `isLoading = true`, calls `RefreshSolarDataUseCase`, sets `error` on failure, clears on success
  - `selectBand(band: HfBand?)` — updates `selectedBand` in state
  - _Requirements: R1.3, R1.4, R1.5, R2, R4.3_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/connectivity/IConnectivityObserver.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/GetCurrentSolarDataUseCase.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/GetBandConditionsUseCase.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/RefreshSolarDataUseCase.kt`_

- [x] 30. Write DashboardViewModel unit tests
  - File: `app/src/test/kotlin/com/qrn/dashboard/presentation/viewmodel/DashboardViewModelTest.kt`
  - Mockk fakes for all use cases and `IConnectivityObserver`
  - Test cases: initial loading state transitions to loaded, reading emitted → `isLoading = false`, `isOffline = true` when ConnectivityStatus.UNAVAILABLE, stale timestamp → `isStale = true`, refresh failure → `error != null`, refresh success → `error = null`
  - Use `Turbine` for StateFlow assertions; `TestCoroutineScheduler` for timing
  - _Requirements: R1.3, R1.4, R4.3_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/presentation/viewmodel/DashboardViewModel.kt`_

- [x] 31. Create HistoryViewModel and UiState
  - Files: `app/src/main/kotlin/com/qrn/history/presentation/viewmodel/HistoryUiState.kt`, `app/src/main/kotlin/com/qrn/history/presentation/viewmodel/HistoryViewModel.kt`
  - `HistoryUiState` — data class: `readings: List<SolarReading>`, `selectedReading: SolarReading?`, `bandConditionsAtSelected: List<BandCondition>?`, `isEmpty: Boolean`
  - `isEmpty = readings.size < 2`
  - `selectReading(reading: SolarReading)` — calls `GetBandConditionsForReadingUseCase(reading)` and updates state synchronously
  - _Requirements: R5.1, R5.2, R5.3, R5.4_
  - _Leverage: `app/src/main/kotlin/com/qrn/history/domain/usecase/GetSolarHistoryUseCase.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/GetBandConditionsForReadingUseCase.kt`_

- [x] 32. Write HistoryViewModel unit tests
  - File: `app/src/test/kotlin/com/qrn/history/presentation/viewmodel/HistoryViewModelTest.kt`
  - Mockk fakes for `GetSolarHistoryUseCase` and `GetBandConditionsForReadingUseCase`
  - Test cases: 0 readings → `isEmpty = true`, 1 reading → `isEmpty = true`, 2 readings → `isEmpty = false`, `selectReading` populates `bandConditionsAtSelected`
  - _Requirements: R5.2, R5.3, R5.4_
  - _Leverage: `app/src/main/kotlin/com/qrn/history/presentation/viewmodel/HistoryViewModel.kt`_

- [x] 33. Create SettingsViewModel and UiState
  - Files: `app/src/main/kotlin/com/qrn/settings/presentation/viewmodel/SettingsUiState.kt`, `app/src/main/kotlin/com/qrn/settings/presentation/viewmodel/SettingsViewModel.kt`
  - `SettingsUiState` — data class: `refreshInterval: RefreshInterval`, `notificationsEnabled: Map<NotificationEvent, Boolean>`, `theme: AppTheme`
  - `setRefreshInterval(interval)` — calls `ISettingsRepository.setRefreshInterval()` then `WorkManagerScheduler.schedule(interval)`
  - `setTheme(theme)` — calls `ISettingsRepository.setTheme(theme)`
  - `setNotificationEnabled(event, enabled)` — calls `ISettingsRepository.setNotificationEnabled(event, enabled)`
  - _Requirements: R7.1, R7.2, R7.3, R7.4_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/settings/ISettingsRepository.kt`, `app/src/main/kotlin/com/qrn/core/worker/WorkManagerScheduler.kt`_

- [x] 34. Write SettingsViewModel unit tests
  - File: `app/src/test/kotlin/com/qrn/settings/presentation/viewmodel/SettingsViewModelTest.kt`
  - Mockk fakes for `ISettingsRepository` and `WorkManagerScheduler`
  - Test cases: initial state loaded from repository, `setRefreshInterval(MANUAL)` calls `cancelUniqueWork` via scheduler, `setRefreshInterval(MIN_30)` calls `enqueueUniquePeriodicWork`, `setTheme` persists correctly, `setNotificationEnabled` persists correctly
  - _Requirements: R7.1, R7.2, R7.3_
  - _Leverage: `app/src/main/kotlin/com/qrn/settings/presentation/viewmodel/SettingsViewModel.kt`_

---

### Group 16 — Hilt DI Modules

- [x] 35. Create DatabaseModule and NetworkModule
  - Files: `app/src/main/kotlin/com/qrn/core/di/DatabaseModule.kt`, `app/src/main/kotlin/com/qrn/core/di/NetworkModule.kt`
  - `DatabaseModule` — `@InstallIn(SingletonComponent)`, `@Singleton` bindings: `QrnDatabase` via `Room.databaseBuilder`, `SolarReadingDao` from database
  - `NetworkModule` — `@InstallIn(SingletonComponent)`, `@Singleton` bindings: `OkHttpClient` via `OkHttpClientFactory.create(BuildConfig.DEBUG)`, `Retrofit` for NOAA via `RetrofitFactory.create`, `NoaaRemoteSource` from Retrofit; `OkHttpClient` for HamQSL, `HamQslRemoteSource`
  - _Requirements: R1.1_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/database/QrnDatabase.kt`, `app/src/main/kotlin/com/qrn/core/network/OkHttpClientFactory.kt`, `app/src/main/kotlin/com/qrn/core/network/RetrofitFactory.kt`_

- [x] 36. Create AppModule and WorkerModule
  - Files: `app/src/main/kotlin/com/qrn/core/di/AppModule.kt`, `app/src/main/kotlin/com/qrn/core/di/WorkerModule.kt`
  - `AppModule` — `@InstallIn(SingletonComponent)`: binds `ISolarRepository` → `SolarRepositoryImpl`, `ISettingsRepository` → `SettingsRepositoryImpl`, `IConnectivityObserver` → `ConnectivityObserverImpl`; provides `DataStore<Preferences>` via `context.createDataStore("settings")`
  - `WorkerModule` — `@InstallIn(SingletonComponent)`: installs `HiltWorkerFactory` as default `WorkerFactory`; binds `SolarDataSyncWorker` via `@AssistedInject`
  - _Requirements: NFR_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/domain/repository/ISolarRepository.kt`, `app/src/main/kotlin/com/qrn/core/settings/ISettingsRepository.kt`, `app/src/main/kotlin/com/qrn/core/connectivity/IConnectivityObserver.kt`_

---

### Group 17 — WorkManager Worker

- [x] 37. Create SolarDataSyncWorker
  - File: `app/src/main/kotlin/com/qrn/core/worker/SolarDataSyncWorker.kt`
  - `@HiltWorker` `CoroutineWorker`; `@AssistedInject` constructor with `@Assisted context: Context`, `@Assisted params: WorkerParameters`, plus `RefreshSolarDataUseCase`, `SolarNotificationManager`, `SolarReadingDao`
  - `doWork()`:
    1. Call `RefreshSolarDataUseCase()`; on failure return `Result.retry()` (WorkManager counts retries; after 3 returns `Result.failure()`)
    2. On success: `val previous = dao.getSecondLatest()?.toDomain()`, `val current = dao.observeLatest().first()`
    3. If `current != null`: `notificationManager.evaluate(previous, current)`
    4. Return `Result.success()`
  - _Requirements: R4.1, R4.2, R6_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/RefreshSolarDataUseCase.kt`, `app/src/main/kotlin/com/qrn/core/notification/SolarNotificationManager.kt`, `app/src/main/kotlin/com/qrn/core/database/SolarReadingDao.kt`_

- [x] 38. Write SolarDataSyncWorker integration test
  - File: `app/src/test/kotlin/com/qrn/core/worker/SolarDataSyncWorkerTest.kt`
  - `TestListenableWorkerBuilder`; mockk `RefreshSolarDataUseCase`, `SolarNotificationManager`, `SolarReadingDao`
  - Test cases: success path → `Result.success()` and notification manager called, first failure → `Result.retry()`, refresh failure with `runAttemptCount = 3` → `Result.failure()`
  - _Requirements: R4.1, R4.2_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/worker/SolarDataSyncWorker.kt`_

---

### Group 18 — UI Composables

- [x] 39. Create DashboardScreen
  - File: `app/src/main/kotlin/com/qrn/dashboard/presentation/ui/DashboardScreen.kt`
  - `@Composable fun DashboardScreen(viewModel: DashboardViewModel = hiltViewModel())`
  - Collect `uiState` with `collectAsStateWithLifecycle()`
  - Render: `FlareAlertBanner` when `xrayClass != null`, `SolarIndexCard`, offline `FilterChip`, stale `Text` warning, `PullToRefreshBox` wrapping `LazyColumn` of `BandConditionRow`s
  - Show `BandDetailBottomSheet` when `uiState.selectedBand != null`; dismiss calls `viewModel.selectBand(null)`
  - _Requirements: R2, R3_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/presentation/viewmodel/DashboardViewModel.kt`_

- [x] 40. Create SolarIndexCard
  - File: `app/src/main/kotlin/com/qrn/dashboard/presentation/ui/SolarIndexCard.kt`
  - `@Composable fun SolarIndexCard(reading: SolarReading)`
  - Four index cells (SFI, K, A, SSN); each maps its value through `SolarIndexLevel.for*(value)` to a `MaterialTheme.colorScheme` token: GOOD → `primary`, FAIR → `tertiary`, POOR → `error`
  - "Excellent" badge `(SFI ≥ 150)`; "Geomagnetic Storm" badge `(K ≥ 5)` using `error` color
  - All cells `Modifier.heightIn(min = 48.dp)`
  - _Requirements: R2.1, R2.2, R2.4, R2.5_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/domain/model/SolarIndexLevel.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/model/SolarReading.kt`_

- [x] 41. Create FlareAlertBanner
  - File: `app/src/main/kotlin/com/qrn/dashboard/presentation/ui/FlareAlertBanner.kt`
  - `@Composable fun FlareAlertBanner(xrayClass: XrayClass, onDismiss: () -> Unit)`
  - Prominent `Card` with `MaterialTheme.colorScheme.errorContainer` background; displays flare class label and HF blackout impact text; `IconButton` for dismiss with `Modifier.heightIn(min = 48.dp)`
  - _Requirements: R2.3_

- [x] 42. Create BandConditionRow and BandDetailBottomSheet
  - Files: `app/src/main/kotlin/com/qrn/dashboard/presentation/ui/BandConditionRow.kt`, `app/src/main/kotlin/com/qrn/dashboard/presentation/ui/BandDetailBottomSheet.kt`
  - `BandConditionRow` — `@Composable fun BandConditionRow(condition: BandCondition, onClick: () -> Unit)`: band name, `ConditionLevel` colored chip, `ConditionDelta` arrow icon (up/down/dash); `Modifier.clickable(onClick).heightIn(min = 48.dp)`
  - `BandDetailBottomSheet` — `@Composable fun BandDetailBottomSheet(condition: BandCondition, onDismiss: () -> Unit)`: `ModalBottomSheet`; lists `condition.reasoning` as `Text` items
  - _Requirements: R3.1, R3.4, R3.5_

- [x] 43. Create HistoryScreen and SolarHistoryChart
  - Files: `app/src/main/kotlin/com/qrn/history/presentation/ui/HistoryScreen.kt`, `app/src/main/kotlin/com/qrn/history/presentation/ui/SolarHistoryChart.kt`
  - `HistoryScreen` — observes `HistoryViewModel`; shows empty-state `Column` with message when `isEmpty`; otherwise `SolarHistoryChart` above `HistoryDetailCard` (shown when `selectedReading != null`)
  - `SolarHistoryChart` — Vico `CartesianChartHost` with three `LineCartesianLayer`s (SFI, K-index, SSN); marker tap calls `viewModel.selectReading(reading)` for the nearest data point
  - _Requirements: R5.1, R5.2, R5.3_
  - _Leverage: `app/src/main/kotlin/com/qrn/history/presentation/viewmodel/HistoryViewModel.kt`_

- [x] 44. Create HistoryDetailCard
  - File: `app/src/main/kotlin/com/qrn/history/presentation/ui/HistoryDetailCard.kt`
  - `@Composable fun HistoryDetailCard(reading: SolarReading, bandConditions: List<BandCondition>)`
  - Formatted timestamp, SFI/K/A/SSN values, compact `LazyRow` of band-condition level chips
  - _Requirements: R5.3, R5.4_

- [x] 45. Create SettingsScreen
  - File: `app/src/main/kotlin/com/qrn/settings/presentation/ui/SettingsScreen.kt`
  - `@Composable fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel())`
  - Three sections via `Column`: Refresh Interval (RadioGroup of 4 options), Notifications (one `Switch` per `NotificationEvent`), Theme (RadioGroup of 3 options)
  - Each control calls the appropriate `viewModel.set*()` on change; all interactive elements `Modifier.heightIn(min = 48.dp)`
  - Show notification permission rationale `Text` + `Button("Open Settings")` when `!NotificationManagerCompat.from(context).areNotificationsEnabled()` and the user has dismissed the system prompt
  - _Requirements: R7.1, R7.2, R7.4_

---

### Group 19 — Navigation

- [x] 46. Create navigation destinations and nav host
  - Files: `app/src/main/kotlin/com/qrn/navigation/QrnDestination.kt`, `app/src/main/kotlin/com/qrn/navigation/QrnNavHost.kt`
  - `QrnDestination` — sealed class: `object Dashboard : QrnDestination("dashboard")`, `object History : QrnDestination("history")`, `object Settings : QrnDestination("settings")`
  - `QrnNavHost` — `NavHost(startDestination = Dashboard.route)`; three `composable` entries; wraps everything in a `Scaffold` with `NavigationBar` containing three `NavigationBarItem`s; selected state tracked via `currentBackStackEntry`
  - _Requirements: R3.4, R5_

---

### Group 20 — Entry Points

- [x] 47. Create QrnApplication
  - File: `app/src/main/kotlin/com/qrn/QrnApplication.kt`
  - `@HiltAndroidApp class QrnApplication : Application()`
  - `onCreate`: inject `SolarNotificationManager` via field injection; call `createChannels(this)`; inject `ISettingsRepository` and `WorkManagerScheduler`; read initial `RefreshInterval` and call `WorkManagerScheduler.schedule(interval, this)` to restore background sync across process restarts
  - _Requirements: R4.1, R6_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/notification/SolarNotificationManager.kt`, `app/src/main/kotlin/com/qrn/core/worker/WorkManagerScheduler.kt`_

- [x] 48. Create MainActivity
  - File: `app/src/main/kotlin/com/qrn/MainActivity.kt`
  - `@AndroidEntryPoint class MainActivity : ComponentActivity()`
  - `onCreate`: `WindowCompat.setDecorFitsSystemWindows(window, false)` for edge-to-edge; `setContent { QrnApp() }`
  - First-launch notification permission (API ≥ 33): check `ISettingsRepository.isNotificationPermissionPrompted()`; if false, launch `ActivityResultContracts.RequestPermission(POST_NOTIFICATIONS)` then call `markNotificationPermissionPrompted()`
  - `QrnApp` composable: observes `SettingsViewModel.theme`, wraps `QrnNavHost` in `MaterialTheme` with `dynamicDarkColorScheme` / `dynamicLightColorScheme` / `systemColorScheme` per theme setting
  - _Requirements: R6.6, R7.4_
  - _Leverage: `app/src/main/kotlin/com/qrn/navigation/QrnNavHost.kt`_

---

### Group 21 — Use Case Unit Tests

- [x] 49. Write GetBandConditionsUseCase unit tests
  - File: `app/src/test/kotlin/com/qrn/dashboard/domain/usecase/GetBandConditionsUseCaseTest.kt`
  - Mockk `ISolarRepository` and `BandConditionEngine`
  - Test cases: null reading emits empty list, valid reading emits computed conditions, delta is IMPROVED when previous level for same band was lower, delta is DEGRADED when previous was higher, delta is UNCHANGED when level did not change
  - _Requirements: R3.1, R3.5_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/GetBandConditionsUseCase.kt`_

- [x] 50. Write SolarIndexLevel unit tests
  - File: `app/src/test/kotlin/com/qrn/dashboard/domain/model/SolarIndexLevelTest.kt`
  - JUnit5 `@ParameterizedTest` for all four classifiers (`forSfi`, `forKIndex`, `forAIndex`, `forSsn`) at boundary values: threshold − 1, threshold, threshold + 1 for each GOOD/FAIR/POOR boundary
  - _Requirements: R2.2_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/domain/model/SolarIndexLevel.kt`_
