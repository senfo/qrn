# Android App — Task 5: Create SolarIndexLevel with threshold constants

Implement task 5 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 2 — Core Domain Models

## Task Details
- [ ] 5. Create SolarIndexLevel with threshold constants
  - File: `app/src/main/kotlin/com/qrn/dashboard/domain/model/SolarIndexLevel.kt`
  - `SolarIndexLevel` — enum: `GOOD, FAIR, POOR`
  - Companion object with pure functions: `fun forSfi(sfi: Int): SolarIndexLevel`, `fun forKIndex(k: Int): SolarIndexLevel`, `fun forAIndex(a: Int): SolarIndexLevel`, `fun forSsn(ssn: Int): SolarIndexLevel`
  - Thresholds: SFI — GOOD ≥ 120, FAIR ≥ 80, POOR < 80; K — GOOD ≤ 2, FAIR ≤ 3, POOR ≥ 4; A — GOOD ≤ 7, FAIR ≤ 19, POOR ≥ 20; SSN — GOOD ≥ 100, FAIR ≥ 40, POOR < 40
  - _Requirements: R2.2_

---

### Group 3 — Core Database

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
