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

## UI resources

App-owned layout dimensions, component sizes, spacing, shape measurements, elevations, touch targets, and explicit text sizes are centralized in `app/src/main/res/values/dimens.xml`.

Layouts, styles, shape drawables, and vector intrinsic sizes reference these named resources instead of repeating hardcoded `dp` and `sp` values. Numeric values that are not Android dimensions, such as vector viewport coordinates, path data, ratios, weights, and alpha values, remain inline.

## Transient scan state

Scan results remain in an activity-scoped `ScanViewModel` across normal configuration changes but are not serialized or persisted. A separate Results-scoped ViewModel retains selected IDs, grid/list mode, and sorting while the Results destination exists. An interrupted recovery clears the selection because some copies may already have been published. RecyclerView restores its scroll state after the asynchronously sorted list becomes available. Explicit sort changes still scroll to the top. If Android restores the Results destination after process death and the temporary result list is no longer available, the app returns to Home and explains that the scan must be run again instead of showing a misleading empty Results screen.

## Adaptive compatibility

Home and Scan use scrollable layouts that retain their normal presentation when space permits and allow controls and state messages to remain reachable in short windows. Both recovered-media viewers defer RecyclerView state restoration until asynchronously loaded items are available, matching the Results adapter's state restoration policy. Permission checks and reload behavior remain unchanged.

Validate landscape, split-screen, foldable transitions, larger fonts, and scroll restoration on supported devices. Active scans and recovery work remain tied to their view lifecycle; completed recovery copies are preserved if recovery is interrupted. These targeted improvements do not establish full adaptive quality compliance without device testing.

## Results performance

Results ordering runs on `Dispatchers.Default` instead of the main thread. A newly requested sort cancels the previous coroutine, and a generation guard prevents an older completed sort from replacing the latest selected order.

Results and Recovered Photos/Videos cancel obsolete video-thumbnail fallback jobs and their MediaStore cancellation signals when rows are rebound or recycled. Destroying the view detaches its adapter, releases its list, and cancels remaining fallback jobs. Normal row binding lets Coil replace image requests without explicitly clearing the drawable; recycled rows dispose their requests and clear their drawables. Fallback callbacks remain tied to the originating view lifecycle. The existing thumbnail loading and fallback sequence is unchanged.

## Interaction feedback

The app requests standard Android haptic feedback for intentional app-owned actions. These include the Home screen scan and recovered-media buttons; Scan cancellation, permission, retry, Go Home, and app-bar Back actions; Results selection, recovery, layout changes, recovery outcomes, and app-bar Back; recovered-viewer app-bar Back; failed recovered-file opening; and opening the Privacy Policy dialog.

App-owned feedback uses virtual-key feedback for ordinary actions, state-specific toggle feedback for Results selection, confirmation feedback after successful recovery, and rejection feedback only when recovery fails or completes with zero successful files, or when a recovered file cannot be opened. Direct vibrator APIs are not used.

Toolbar Up/Back is an app-owned control and uses virtual-key feedback before routing through the screen's existing cleanup behavior. Android's system Back button or gesture does not request app-owned haptic feedback and relies on Android's platform feedback, avoiding duplicate vibration.

Normal Results row and checkbox taps use state-specific toggle-on or toggle-off feedback. Long-press selection adds no app-owned haptic, allowing any platform long-press feedback without a second custom vibration.

The Home screen media-type radio buttons remain silent because they are routine option changes. Results sorting remains silent because it is a standard dropdown selection. Successful recovered-file opening remains silent because the launched viewer already confirms the action.

Privacy Policy dialog dismissal also remains silent. The dialog's Close button, outside-tap dismissal, and system-back dismissal intentionally do not request haptic feedback, keeping equivalent dismissal methods consistent and avoiding unnecessary vibration.

## Android 16 behavior

Apps targeting API 36 run edge-to-edge without the previous opt-out. `MainActivity` enables edge-to-edge explicitly and applies status bar, navigation bar, and display-cutout insets to the activity root so the toolbar and fragment content remain fully accessible.

Navigation continues to use AndroidX Navigation and `OnBackPressedDispatcher`. The Scan and Results screens keep their custom cleanup behavior without disabling predictive back support at the manifest level.

## Permissions

The app does not add or broaden permissions beyond the scoped media access declared in the manifest. Android 14+ selected-media access and native re-selection are supported; see [Permissions](permissions.md).
