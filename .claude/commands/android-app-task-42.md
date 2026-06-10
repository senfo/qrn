# Android App — Task 42: Create BandConditionRow and BandDetailBottomSheet

Implement task 42 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 18 — UI Composables

## Task Details
- [ ] 42. Create BandConditionRow and BandDetailBottomSheet
  - Files: `app/src/main/kotlin/com/qrn/dashboard/presentation/ui/BandConditionRow.kt`, `app/src/main/kotlin/com/qrn/dashboard/presentation/ui/BandDetailBottomSheet.kt`
  - `BandConditionRow` — `@Composable fun BandConditionRow(condition: BandCondition, onClick: () -> Unit)`: band name, `ConditionLevel` colored chip, `ConditionDelta` arrow icon (up/down/dash); `Modifier.clickable(onClick).heightIn(min = 48.dp)`
  - `BandDetailBottomSheet` — `@Composable fun BandDetailBottomSheet(condition: BandCondition, onDismiss: () -> Unit)`: `ModalBottomSheet`; lists `condition.reasoning` as `Text` items
  - _Requirements: R3.1, R3.4, R3.5_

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
