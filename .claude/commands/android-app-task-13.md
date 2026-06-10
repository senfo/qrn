# Android App — Task 13: Create mapper functions (entity ↔ domain)

Implement task 13 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 7 — Dashboard Repository Implementation

## Task Details
- [ ] 13. Create mapper functions (entity ↔ domain)
  - File: `app/src/main/kotlin/com/qrn/dashboard/data/repository/SolarReadingMapper.kt`
  - `SolarReadingEntity.toDomain(): SolarReading`
  - `SolarReading.toEntity(): SolarReadingEntity`
  - `NoaaSolarDto.toPartialReading(): SolarReading` — parses numeric strings; `ssn = 0` (placeholder; HamQSL fills it)
  - `HamQslDto.mergeInto(primary: SolarReading): SolarReading` — overwrites `ssn` from HamQSL; fills any other null fields; sets `source = MERGED`
  - _Requirements: R1.2_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/domain/model/SolarReading.kt`, `app/src/main/kotlin/com/qrn/core/database/SolarReadingEntity.kt`, `app/src/main/kotlin/com/qrn/dashboard/data/remote/dto/NoaaSolarDto.kt`, `app/src/main/kotlin/com/qrn/dashboard/data/remote/dto/HamQslDto.kt`_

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
