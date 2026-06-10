# Android App — Task 49: Write GetBandConditionsUseCase unit tests

Implement task 49 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 21 — Use Case Unit Tests

## Task Details
- [ ] 49. Write GetBandConditionsUseCase unit tests
  - File: `app/src/test/kotlin/com/qrn/dashboard/domain/usecase/GetBandConditionsUseCaseTest.kt`
  - Mockk `ISolarRepository` and `BandConditionEngine`
  - Test cases: null reading emits empty list, valid reading emits computed conditions, delta is IMPROVED when previous level for same band was lower, delta is DEGRADED when previous was higher, delta is UNCHANGED when level did not change
  - _Requirements: R3.1, R3.5_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/GetBandConditionsUseCase.kt`_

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
