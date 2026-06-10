# Android App — Task 20: Create GetBandConditionsForReadingUseCase

Implement task 20 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 9 — Dashboard Use Cases

## Task Details
- [ ] 20. Create GetBandConditionsForReadingUseCase
  - File: `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/GetBandConditionsForReadingUseCase.kt`
  - `operator fun invoke(reading: SolarReading, localHour: Int = LocalTime.now().hour): List<BandCondition>`
  - Synchronous; delegates directly to `BandConditionEngine.compute(reading, localHour)`
  - Used by `HistoryViewModel` to compute band conditions for a selected historical reading without bypassing the use case layer
  - _Requirements: R5.4_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/domain/engine/BandConditionEngine.kt`_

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
