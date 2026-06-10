# Android App — Task 30: Write DashboardViewModel unit tests

Implement task 30 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 15 — ViewModels

## Task Details
- [ ] 30. Write DashboardViewModel unit tests
  - File: `app/src/test/kotlin/com/qrn/dashboard/presentation/viewmodel/DashboardViewModelTest.kt`
  - Mockk fakes for all use cases and `IConnectivityObserver`
  - Test cases: initial loading state transitions to loaded, reading emitted → `isLoading = false`, `isOffline = true` when ConnectivityStatus.UNAVAILABLE, stale timestamp → `isStale = true`, refresh failure → `error != null`, refresh success → `error = null`
  - Use `Turbine` for StateFlow assertions; `TestCoroutineScheduler` for timing
  - _Requirements: R1.3, R1.4, R4.3_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/presentation/viewmodel/DashboardViewModel.kt`_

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
