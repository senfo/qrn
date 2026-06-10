# Android App — Task 6: Create Room entity and database

Implement task 6 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 3 — Core Database

## Task Details
- [ ] 6. Create Room entity and database
  - Files: `app/src/main/kotlin/com/qrn/core/database/SolarReadingEntity.kt`, `app/src/main/kotlin/com/qrn/core/database/QrnDatabase.kt`
  - `SolarReadingEntity` — `@Entity(tableName = "solar_readings")`, fields: `id: Long` (PK autoGenerate), `timestampUtc: Long`, `sfi: Int`, `kIndex: Int`, `aIndex: Int`, `ssn: Int`, `xrayClass: String?`, `source: String`
  - `QrnDatabase` — `@Database(entities = [SolarReadingEntity::class], version = 1)`, abstract `fun solarReadingDao(): SolarReadingDao`, `fallbackToDestructiveMigration()` (v1: acceptable for initial release)
  - _Requirements: R1.2_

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
