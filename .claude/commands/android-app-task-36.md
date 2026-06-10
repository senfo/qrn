# Android App — Task 36: Create AppModule and WorkerModule

Implement task 36 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 16 — Hilt DI Modules

## Task Details
- [ ] 36. Create AppModule and WorkerModule
  - Files: `app/src/main/kotlin/com/qrn/core/di/AppModule.kt`, `app/src/main/kotlin/com/qrn/core/di/WorkerModule.kt`
  - `AppModule` — `@InstallIn(SingletonComponent)`: binds `ISolarRepository` → `SolarRepositoryImpl`, `ISettingsRepository` → `SettingsRepositoryImpl`, `IConnectivityObserver` → `ConnectivityObserverImpl`; provides `DataStore<Preferences>` via `context.createDataStore("settings")`
  - `WorkerModule` — `@InstallIn(SingletonComponent)`: installs `HiltWorkerFactory` as default `WorkerFactory`; binds `SolarDataSyncWorker` via `@AssistedInject`
  - _Requirements: NFR_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/domain/repository/ISolarRepository.kt`, `app/src/main/kotlin/com/qrn/core/settings/ISettingsRepository.kt`, `app/src/main/kotlin/com/qrn/core/connectivity/IConnectivityObserver.kt`_

---

### Group 17 — WorkManager Worker

## Implementation Instructions

Use the `spec-task-executor` agent to implement this task.

1. Read the three spec files above for full context.
2. Implement **only this task** — do not proceed to the next task automatically.
3. Follow all project conventions:
   - Kotlin + Jetpack Compose; one `@Composable` per file
   - MVVM + Clean Architecture; domain layer has zero Android imports
   - All Kotlin interface names prefixed with `I` (e.g., `ISolarRepository`)
   - Feature-based package structure under `com.qrn/`
   - Hilt DI; `@HiltViewModel` for ViewModels
   - JUnit5 + Mockk for unit tests; in-memory Room for DAO tests; no UI tests
4. Write tests where specified in the task.
5. Stop after completing this task and summarise what was created/modified.
