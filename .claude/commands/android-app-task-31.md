# Android App — Task 31: Create HistoryViewModel and UiState

Implement task 31 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 15 — ViewModels

## Task Details
- [ ] 31. Create HistoryViewModel and UiState
  - Files: `app/src/main/kotlin/com/qrn/history/presentation/viewmodel/HistoryUiState.kt`, `app/src/main/kotlin/com/qrn/history/presentation/viewmodel/HistoryViewModel.kt`
  - `HistoryUiState` — data class: `readings: List<SolarReading>`, `selectedReading: SolarReading?`, `bandConditionsAtSelected: List<BandCondition>?`, `isEmpty: Boolean`
  - `isEmpty = readings.size < 2`
  - `selectReading(reading: SolarReading)` — calls `GetBandConditionsForReadingUseCase(reading)` and updates state synchronously
  - _Requirements: R5.1, R5.2, R5.3, R5.4_
  - _Leverage: `app/src/main/kotlin/com/qrn/history/domain/usecase/GetSolarHistoryUseCase.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/GetBandConditionsForReadingUseCase.kt`_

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
