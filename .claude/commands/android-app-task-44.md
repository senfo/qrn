# Android App — Task 44: Create HistoryDetailCard

Implement task 44 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 18 — UI Composables

## Task Details
- [ ] 44. Create HistoryDetailCard
  - File: `app/src/main/kotlin/com/qrn/history/presentation/ui/HistoryDetailCard.kt`
  - `@Composable fun HistoryDetailCard(reading: SolarReading, bandConditions: List<BandCondition>)`
  - Formatted timestamp, SFI/K/A/SSN values, compact `LazyRow` of band-condition level chips
  - _Requirements: R5.3, R5.4_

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
