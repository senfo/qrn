# Android App — Task 35: Create DatabaseModule and NetworkModule

Implement task 35 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 16 — Hilt DI Modules

## Task Details
- [ ] 35. Create DatabaseModule and NetworkModule
  - Files: `app/src/main/kotlin/com/qrn/core/di/DatabaseModule.kt`, `app/src/main/kotlin/com/qrn/core/di/NetworkModule.kt`
  - `DatabaseModule` — `@InstallIn(SingletonComponent)`, `@Singleton` bindings: `QrnDatabase` via `Room.databaseBuilder`, `SolarReadingDao` from database
  - `NetworkModule` — `@InstallIn(SingletonComponent)`, `@Singleton` bindings: `OkHttpClient` via `OkHttpClientFactory.create(BuildConfig.DEBUG)`, `Retrofit` for NOAA via `RetrofitFactory.create`, `NoaaRemoteSource` from Retrofit; `OkHttpClient` for HamQSL, `HamQslRemoteSource`
  - _Requirements: R1.1_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/database/QrnDatabase.kt`, `app/src/main/kotlin/com/qrn/core/network/OkHttpClientFactory.kt`, `app/src/main/kotlin/com/qrn/core/network/RetrofitFactory.kt`_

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
