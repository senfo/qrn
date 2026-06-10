# Android App — Task 37: Create SolarDataSyncWorker

Implement task 37 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 17 — WorkManager Worker

## Task Details
- [ ] 37. Create SolarDataSyncWorker
  - File: `app/src/main/kotlin/com/qrn/core/worker/SolarDataSyncWorker.kt`
  - `@HiltWorker` `CoroutineWorker`; `@AssistedInject` constructor with `@Assisted context: Context`, `@Assisted params: WorkerParameters`, plus `RefreshSolarDataUseCase`, `SolarNotificationManager`, `SolarReadingDao`
  - `doWork()`:
    1. Call `RefreshSolarDataUseCase()`; on failure return `Result.retry()` (WorkManager counts retries; after 3 returns `Result.failure()`)
    2. On success: `val previous = dao.getSecondLatest()?.toDomain()`, `val current = dao.observeLatest().first()`
    3. If `current != null`: `notificationManager.evaluate(previous, current)`
    4. Return `Result.success()`
  - _Requirements: R4.1, R4.2, R6_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/RefreshSolarDataUseCase.kt`, `app/src/main/kotlin/com/qrn/core/notification/SolarNotificationManager.kt`, `app/src/main/kotlin/com/qrn/core/database/SolarReadingDao.kt`_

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
