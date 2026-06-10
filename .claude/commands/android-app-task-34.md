# Android App — Task 34: Write SettingsViewModel unit tests

Implement task 34 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 15 — ViewModels

## Task Details
- [ ] 34. Write SettingsViewModel unit tests
  - File: `app/src/test/kotlin/com/qrn/settings/presentation/viewmodel/SettingsViewModelTest.kt`
  - Mockk fakes for `ISettingsRepository` and `WorkManagerScheduler`
  - Test cases: initial state loaded from repository, `setRefreshInterval(MANUAL)` calls `cancelUniqueWork` via scheduler, `setRefreshInterval(MIN_30)` calls `enqueueUniquePeriodicWork`, `setTheme` persists correctly, `setNotificationEnabled` persists correctly
  - _Requirements: R7.1, R7.2, R7.3_
  - _Leverage: `app/src/main/kotlin/com/qrn/settings/presentation/viewmodel/SettingsViewModel.kt`_

---

### Group 16 — Hilt DI Modules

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
