# Android App — Task 47: Create QrnApplication

Implement task 47 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 20 — Entry Points

## Task Details
- [ ] 47. Create QrnApplication
  - File: `app/src/main/kotlin/com/qrn/QrnApplication.kt`
  - `@HiltAndroidApp class QrnApplication : Application()`
  - `onCreate`: inject `SolarNotificationManager` via field injection; call `createChannels(this)`; inject `ISettingsRepository` and `WorkManagerScheduler`; read initial `RefreshInterval` and call `WorkManagerScheduler.schedule(interval, this)` to restore background sync across process restarts
  - _Requirements: R4.1, R6_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/notification/SolarNotificationManager.kt`, `app/src/main/kotlin/com/qrn/core/worker/WorkManagerScheduler.kt`_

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
