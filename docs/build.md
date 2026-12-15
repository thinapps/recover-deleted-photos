# Build

This document records the Android support baseline, build toolchain, release workflow, repository conventions, and platform behavior relevant to maintaining Recover Deleted Photos.

## Android and toolchain

- minimum SDK: Android 13 / API 33
- compile SDK: Android 16 / API 36
- target SDK: Android 16 / API 36
- Android Gradle Plugin: 8.10.1
- Kotlin: 2.2.21
- Gradle: 8.11.1 in the release workflow
- Java and Kotlin JVM target: 17
- R8 minification and resource shrinking: disabled

Keep this section aligned with `app/build.gradle`, the root `build.gradle`, and `.github/workflows/android-release.yml` whenever the build toolchain changes.

## Release workflow

The manual release workflow installs the Android 36 platform and Build Tools 35.0.0, builds a signed release AAB, verifies its signature, and names the artifact from the app version.

Release signing is configured through repository secrets used only by the workflow.

## Gradle wrapper strategy

The repository intentionally does not commit Gradle Wrapper files. The manual release workflow downloads the pinned Gradle `8.11.1` distribution and generates the wrapper inside the temporary GitHub Actions runner before building the app.

This keeps generated wrapper files out of the repository while preserving a deterministic release build. If this strategy changes, update this document, the workflow, and the documented toolchain together.

## Repository workflow

The repository is maintained through direct GitHub edits, and release builds run on fresh GitHub Actions runners. A root `.gitignore` is intentionally unnecessary for the current workflow because local Git checkouts, Android Studio, and local Gradle builds are not used, so local IDE settings, build outputs, keystores, and machine-specific files are not generated in the repository.

A `.gitignore` should be added if local development is introduced later.

## Transient scan state

Scan results remain in an activity-scoped `ScanViewModel` across normal configuration changes but are not serialized or persisted. A separate Results-scoped ViewModel retains selected IDs, grid/list mode, and sorting while the Results destination exists. An interrupted recovery clears the selection because some copies may already have been published. RecyclerView restores its scroll state after the asynchronously sorted list becomes available. Explicit sort changes still scroll to the top. If Android restores the Results destination after process death and the temporary result list is no longer available, the app returns to Home and explains that the scan must be run again instead of showing a misleading empty Results screen.

For interface resources, adaptive layouts, accessibility, and interaction feedback, see [Interface](interface.md). For runtime performance, memory monitoring, and optimization decisions, see [Performance](performance.md). Upcoming store requirements are tracked in [Google Play](google-play.md).

## Android 16 behavior

Apps targeting API 36 run edge-to-edge without the previous opt-out. `MainActivity` enables edge-to-edge explicitly and applies status bar, navigation bar, and display-cutout insets to the activity root so the toolbar and fragment content remain fully accessible.

Navigation continues to use AndroidX Navigation and `OnBackPressedDispatcher`. The Scan and Results screens keep their custom cleanup behavior without disabling predictive back support at the manifest level.

## Permissions

The app does not add or broaden permissions beyond the scoped media access declared in the manifest. Android 14+ selected-media access and native re-selection are supported; see [Permissions](permissions.md).
