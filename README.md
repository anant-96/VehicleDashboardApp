# Vehicle Dashboard

A two-screen Android app (vehicle list and vehicle details) built with Kotlin, Jetpack Compose, coroutines and StateFlow.

## Build and run
Requirements: a recent Android Studio, JDK 17 or newer, Android SDK 35. Minimum Android version is 8.0 (API 26).

Open the folder in Android Studio and run the `app` configuration, or:

    ./gradlew assembleDebug
    ./gradlew installDebug
    ./gradlew test

### Trying failure scenarios
The app uses a mock REST API by default. Choose a mode at build time:

    ./gradlew installDebug -PmockMode=flaky

`normal` (default), `offline` (every request fails) or `flaky` (every second request fails).

To use a real server: `-PmockMode=off -PapiBaseUrl=https://your.host/` (the URL must end with `/`).

### API contract
`GET /vehicles` returns an array, and `GET /vehicles/{id}` returns one object:

    {"id":"v1","name":"City Runner","model":"Model S1","batteryPercent":82,"rangeKm":148,
     "online":true,"speedKmh":34,"odometerKm":4210,"lastUpdated":"2026-12-23T07:30:00Z"}

## Architecture

    :app  (Compose UI, ViewModels, DI)  ->  :domain  <-  :data  (Retrofit, DTOs, mock)

`:app` also depends on `:data`, only to assemble the repository in `VehicleApp`.

- **domain**: pure Kotlin models, repository interface and use cases. No Android or networking types.
- **data**: DTOs, validation and mapping, error mapping, Retrofit, and a mock implemented as an OkHttp interceptor so the real HTTP and JSON path runs.
- **app**: Each ViewModel exposes a `StateFlow` of one state class (`isLoading`, data, `error`). Screens are stateless and receive state and callbacks.

Manual dependency injection is used because the object graph is very small.

## Edge cases handled
- Offline (including timeouts), HTTP 404 and 5xx, and malformed JSON each map to a typed error with Retry.
- A failed refresh keeps the earlier data with a warning. A 404 discards it.
- Repeated refresh taps do not start parallel requests.
- Missing or impossible values show as "—". Records without an id or name are skipped, and duplicate ids are removed.
- Offline vehicles do not show a "current" speed.
- Coroutine cancellation is rethrown, not reported as an error.

## Assumptions and limitations
- Distances are in kilometres and timestamps are ISO-8601 UTC.
- A missing connectivity flag is treated as offline.
- No authentication, local caching or pagination.
- Updates are manual (no polling or push). The list does not reload when returning from details.
- Strings are hardcoded in English.
- No UI tests, and no HTTP-level tests of the mock or serialization.
