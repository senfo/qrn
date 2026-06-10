# Android App — Task 4: Create band condition domain models

Implement task 4 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 2 — Core Domain Models

## Task Details
- [ ] 4. Create band condition domain models
  - Files: `app/src/main/kotlin/com/qrn/dashboard/domain/model/BandCondition.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/model/HfBand.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/model/ConditionLevel.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/model/ConditionDelta.kt`
  - `HfBand` — enum: `M160, M80, M40, M20, M17, M15, M12, M10`; `val meters: Int` property
  - `ConditionLevel` — enum: `POOR, FAIR, GOOD, EXCELLENT`; `val displayName: String`
  - `ConditionDelta` — enum: `IMPROVED, DEGRADED, UNCHANGED`
  - `BandCondition` — data class: `band: HfBand`, `level: ConditionLevel`, `reasoning: List<String>`, `delta: ConditionDelta`
  - _Requirements: R3.1, R3.2, R3.5_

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
