# Android App — Task 16: Create BandConditionEngine

Implement task 16 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 8 — Band Condition Engine

## Task Details
- [ ] 16. Create BandConditionEngine
  - File: `app/src/main/kotlin/com/qrn/dashboard/domain/engine/BandConditionEngine.kt`
  - `fun compute(reading: SolarReading, localHour: Int): List<BandCondition>`
  - SFI base score per band — lookup table: M10 peaks at SFI 200 (max 80 pts), M12/M15 peak at 180, M17/M20 at 160, M40 at 130, M80/M160 at 100; interpolate linearly between 0 and peak
  - Geomagnetic penalty deducted from base score: K ≥ 4 → 25 pts; K == 3 → 12 pts; K ≤ 2 → 0 pts. Polar bands (M160, M80) receive 2× multiplier on the penalty
  - Time-of-day modifier: +15 pts to M160/M80 when `localHour in 20..23 || localHour in 0..6`; +15 pts to M10/M12/M15 when `localHour in 10..14`
  - Score → ConditionLevel: < 30 = POOR, 30–59 = FAIR, 60–84 = GOOD, ≥ 85 = EXCELLENT
  - `delta` is always `UNCHANGED` from this engine; callers set deltas by diffing against a prior result
  - No Android imports; pure Kotlin
  - _Requirements: R3.1, R3.2, R3.3_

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
