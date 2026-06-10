# Android App — Task 19: Create GetBandConditionsUseCase

Implement task 19 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 9 — Dashboard Use Cases

## Task Details
- [ ] 19. Create GetBandConditionsUseCase
  - File: `app/src/main/kotlin/com/qrn/dashboard/domain/usecase/GetBandConditionsUseCase.kt`
  - `operator fun invoke(): Flow<List<BandCondition>>`
  - `combine(repo.observeLatest(), hourFlow()) { reading, hour -> if (reading == null) emptyList() else engine.compute(reading, hour) }`
  - `hourFlow()` — private fun: `flow { while(true) { emit(LocalTime.now().hour); delay(60_000L) } }.distinctUntilChanged()`
  - Delta computation: hold previous result in `MutableStateFlow<List<BandCondition>>`; compare current vs previous by `band`; set `delta` field; update previous
  - _Requirements: R3.1, R3.2, R3.5_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/domain/engine/BandConditionEngine.kt`, `app/src/main/kotlin/com/qrn/core/domain/repository/ISolarRepository.kt`_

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
