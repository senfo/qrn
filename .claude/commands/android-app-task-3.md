# Android App — Task 3: Create solar reading domain models

Implement task 3 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 2 — Core Domain Models

## Task Details
- [ ] 3. Create solar reading domain models
  - Files: `app/src/main/kotlin/com/qrn/dashboard/domain/model/SolarReading.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/model/XrayClass.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/model/DataSource.kt`
  - `SolarReading` — data class: `timestamp: Instant`, `sfi: Int`, `kIndex: Int`, `aIndex: Int`, `ssn: Int`, `xrayClass: XrayClass?`, `source: DataSource`
  - `XrayClass` — enum: `A, B, C, M, X`; companion fun `parse(raw: String): XrayClass?` (parses e.g. "M5.2" → `M`)
  - `DataSource` — enum: `NOAA, HAMQSL, MERGED`
  - No Android imports
  - _Requirements: R1.2, R2.1_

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
