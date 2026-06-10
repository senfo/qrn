# Android App — Task 29: Create DashboardViewModel and UiState

Implement task 29 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 15 — ViewModels

## Task Details
- [ ] 29. Create DashboardViewModel and UiState
  - Files: `app/src/main/kotlin/com/qrn/dashboard/presentation/viewmodel/DashboardUiState.kt`, `app/src/main/kotlin/com/qrn/dashboard/presentation/viewmodel/DashboardViewModel.kt`
  - `DashboardUiState` — data class: `solarReading: SolarReading?`, `bandConditions: List<BandCondition>`, `isLoading: Boolean`, `isOffline: Boolean`, `isStale: Boolean`, `error: String?`, `selectedBand: HfBand?`
  - `DashboardViewModel` — `@HiltViewModel`; `combine(getSolarData(), getBandConditions(), connectivityObserver.observe())` → `StateFlow<DashboardUiState>`
  - `isStale = reading != null && (Instant.now() - reading.timestamp) > 24.hours`
  - `refresh()` — sets `isLoading = true`, calls `RefreshSolarDataUseCase`, sets `error` on failure, clears on success
  - `selectBand(band: HfBand?)` — updates `selectedBand` in state
  - _Requirements: R1.3, R1.4, R1.5, R2, R4.3_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/connectivity/IConnectivityObserver.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/GetCurrentSolarDataUseCase.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/GetBandConditionsUseCase.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/RefreshSolarDataUseCase.kt`_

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
