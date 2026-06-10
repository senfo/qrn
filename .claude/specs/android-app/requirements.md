# Requirements Document

## Introduction

QRN is an Android application for amateur radio operators that aggregates real-time solar and geomagnetic data from authoritative sources (NOAA SWPC, HamQSL, etc.) and presents actionable HF band condition predictions. The app replaces manual checks of multiple websites by consolidating solar flux index, K-index, A-index, sunspot numbers, and band-by-band propagation assessments into a single, at-a-glance view. Offline caching ensures the app remains useful when connectivity is intermittent — a common reality in field operations.

## Alignment with Product Vision

This spec covers the complete initial release of QRN. Every requirement maps directly to the core value proposition: giving amateur radio operators fast, reliable, and offline-capable insight into HF band conditions so they can make better operating decisions in minimal time.

## Requirements

### Requirement 1 — Solar Data Aggregation

**User Story:** As an amateur radio operator, I want the app to automatically fetch current solar indices from authoritative sources, so that I always have up-to-date data without manually visiting multiple websites.

#### Acceptance Criteria

1. WHEN the app launches or the user triggers a manual refresh THEN the system SHALL fetch solar data from at least two independent sources (NOAA SWPC and HamQSL XML feed).
2. WHEN a data fetch succeeds THEN the system SHALL persist the result to local Room storage with a UTC timestamp.
3. WHEN a data fetch fails THEN the system SHALL surface the most recent cached values and display the age of the cached data.
4. WHEN cached data is older than 24 hours THEN the system SHALL display a staleness warning alongside the values.
5. WHEN data is being fetched THEN the system SHALL show a loading indicator without blocking the cached display.

### Requirement 2 — Solar Index Display

**User Story:** As an amateur radio operator, I want to see the key solar indices (SFI, K-index, A-index, SSN) at a glance on the home screen, so that I can immediately assess general propagation conditions.

#### Acceptance Criteria

1. WHEN solar data is available THEN the system SHALL display Solar Flux Index (SFI/F10.7), K-index, A-index, and Sunspot Number (SSN) on the main dashboard.
2. WHEN displaying each index THEN the system SHALL show a qualitative color-coded indicator: green (good), yellow (fair), red (poor/disturbed) based on established ham radio thresholds.
3. WHEN an X-ray solar flare event is active THEN the system SHALL display a prominent alert with flare class (A/B/C/M/X) and expected HF blackout impact.
4. IF SFI >= 150 THEN the system SHALL highlight the SFI value as "Excellent" conditions.
5. IF K-index >= 5 THEN the system SHALL highlight the K-index value as "Geomagnetic Storm" with a warning color.

### Requirement 3 — Band Condition Predictions

**User Story:** As an amateur radio operator, I want to see predicted conditions for each major HF band, so that I know which bands are likely to support contacts before I spin the dial.

#### Acceptance Criteria

1. WHEN solar data is available THEN the system SHALL display band condition summaries for 160m, 80m, 40m, 20m, 17m, 15m, 12m, and 10m.
2. WHEN displaying each band THEN the system SHALL show a condition label (Poor / Fair / Good / Excellent) derived from the current SFI, K-index, and time-of-day.
3. WHEN K-index >= 4 THEN the system SHALL apply a geomagnetic penalty to polar-path bands (160m, 80m) condition ratings. WHEN K-index drops to <= 2 THEN the system SHALL remove the geomagnetic penalty. WHEN K-index is 3 THEN the system SHALL retain the geomagnetic penalty at reduced severity.
4. WHEN the user taps a band entry THEN the system SHALL show a detail view with the reasoning behind the condition rating (which indices drove the result).
5. WHEN conditions change between data refreshes THEN the system SHALL visually indicate which bands improved or degraded since the last fetch.

### Requirement 4 — Data Refresh and Caching

**User Story:** As an amateur radio operator, I want the app to work offline and refresh automatically in the background, so that I have useful data even without a live internet connection.

#### Acceptance Criteria

1. WHEN the device has connectivity and the cached data is older than 30 minutes THEN the system SHALL schedule a background refresh via WorkManager.
2. WHEN a background refresh completes THEN the system SHALL update the local Room database and notify any active UI observers.
3. WHEN the device is offline THEN the system SHALL display the most recent cached data with a clear "Offline" indicator.
4. WHEN the app is opened with no cached data and no connectivity THEN the system SHALL display an empty state with instructions to connect and refresh.
5. WHEN the user explicitly pulls to refresh THEN the system SHALL attempt an immediate foreground fetch regardless of cache age.

### Requirement 5 — Historical Trend View

**User Story:** As an amateur radio operator, I want to see how solar indices have changed over the past 7 days, so that I can identify rising or falling conditions and plan future operating sessions.

#### Acceptance Criteria

1. WHEN the user navigates to the History screen THEN the system SHALL display a chart of SFI, K-index, and SSN over the past 7 days using locally stored data.
2. WHEN fewer than 7 days of local history are available THEN the system SHALL display only the available range without error. WHEN fewer than 2 data points are available THEN the system SHALL show an empty state instead of a chart.
3. WHEN the user taps a data point on the chart THEN the system SHALL show the exact index values and timestamp for that reading.
4. WHEN the user selects a specific historical reading THEN the system SHALL show what band conditions were predicted at that time.

### Requirement 6 — Notifications

**User Story:** As an amateur radio operator, I want to receive a notification when conditions change significantly, so that I don't miss band openings or geomagnetic storms without actively checking the app.

#### Acceptance Criteria

1. WHEN K-index rises to 4 or higher THEN the system SHALL send a notification warning of geomagnetic disturbance.
2. WHEN K-index drops from >= 4 back to <= 2 THEN the system SHALL send a notification indicating conditions have settled.
3. WHEN SFI increases by 15 or more points between consecutive readings THEN the system SHALL send a notification of improved propagation potential.
4. WHEN an X or M class solar flare is detected THEN the system SHALL send a notification with the flare classification and potential HF blackout regions.
5. WHEN the user disables notifications in app settings THEN the system SHALL suppress all notification delivery.
6. IF the user has not granted notification permission THEN the system SHALL prompt once at first launch and respect the user's decision.
7. WHEN a notification for a given event type has already been sent and the triggering condition has not changed THEN the system SHALL suppress duplicate notifications for that event type within a 60-minute window.

### Requirement 7 — Settings

**User Story:** As an amateur radio operator, I want to configure the app's refresh interval, notification preferences, and display units, so that the app behaves according to my operating habits.

#### Acceptance Criteria

1. WHEN the user opens Settings THEN the system SHALL present options for: background refresh interval (15 min / 30 min / 1 hr / manual only), notification toggles per event type, and theme (system / light / dark).
2. WHEN the user changes a setting THEN the system SHALL persist the change immediately using DataStore Preferences and apply it without requiring an app restart.
3. WHEN the refresh interval is set to "manual only" THEN the system SHALL cancel any scheduled WorkManager tasks.
4. WHEN the theme is changed THEN the system SHALL apply the new Compose MaterialTheme immediately.

## Non-Functional Requirements

### Performance
- App launch to data display: <= 2 seconds when cache is warm.
- Background data fetch: completes within 10 seconds on a typical LTE connection.
- Chart rendering for 7-day history: <= 500 ms.

### Security
- No user authentication or account system; no PII collected or transmitted.
- All network calls use HTTPS.
- No API keys embedded in source; external feeds use public unauthenticated endpoints.

### Reliability
- App must not crash on any network error, malformed API response, or empty database state.
- WorkManager retry policy: exponential back-off up to 3 retries on failed fetches.

### Usability
- Minimum tap target size 48dp for all interactive elements (Material Design 3 guidance).
- All condition labels and index values must meet WCAG AA contrast ratio (4.5:1).
- App must support Android 8.0 (API 26) through Android 15 (API 35).
- One-handed operation: key actions reachable without repositioning grip on a standard phone.
