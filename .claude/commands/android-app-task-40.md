# Android App — Task 40: Create SolarIndexCard

Implement task 40 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 18 — UI Composables

## Task Details
- [ ] 40. Create SolarIndexCard
  - File: `app/src/main/kotlin/com/qrn/dashboard/presentation/ui/SolarIndexCard.kt`
  - `@Composable fun SolarIndexCard(reading: SolarReading)`
  - Four index cells (SFI, K, A, SSN); each maps its value through `SolarIndexLevel.for*(value)` to a `MaterialTheme.colorScheme` token: GOOD → `primary`, FAIR → `tertiary`, POOR → `error`
  - "Excellent" badge `(SFI ≥ 150)`; "Geomagnetic Storm" badge `(K ≥ 5)` using `error` color
  - All cells `Modifier.heightIn(min = 48.dp)`
  - _Requirements: R2.1, R2.2, R2.4, R2.5_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/domain/model/SolarIndexLevel.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/model/SolarReading.kt`_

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
