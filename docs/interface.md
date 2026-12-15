# Interface

Recover Deleted Photos uses a single activity with XML layouts, Material controls, and AndroidX Navigation. Keep the interface focused on scanning, selecting, recovering, and browsing media rather than adding unrelated tools or settings.

## Screen flow

- Home: choose Photos, Videos, or Audio; start a scan; manage limited visual access when applicable; open recovered-media viewers or the privacy policy.
- Scan: show the running file count, pulse animation, and Cancel action; replace the scanning content with the appropriate permission, empty-result, or error state when necessary.
- Results: show media in a three-column grid by default or a list, with thumbnails or media icons, file metadata, and a badge for trashed items. Users explicitly select the files to recover.
- Recovered Photos/Videos and Recovered Audio: display read-only lists of available recovered files and open a selected file through Android's external viewer.

Permission requests, re-selection, and Settings behavior are documented in [Permissions](permissions.md). Recovery and external file opening are documented in [Recovery](recovery.md).

## Results controls

The sorting dropdown defaults to newest first and provides date, size, and filename ordering in both directions. The app intentionally follows familiar Android sorting conventions; trash badges do not override the selected order. See [Scope](scope.md#results-sorting-and-deferred-features) for deferred search and filtering decisions.

The app-bar action switches between grid and list views. Row and checkbox taps toggle selection; the recovery button reflects the selected count and is unavailable when nothing is selected or a recovery is active. Results selections, layout mode, and sort choice survive normal configuration changes while the Results destination exists. Scan results are not persisted. See [Build](build.md#transient-scan-state) for lifecycle details.

## UI resources

App-owned layout dimensions, component sizes, spacing, shape measurements, elevations, touch targets, and explicit text sizes are centralized in `app/src/main/res/values/dimens.xml`.

Layouts, styles, shape drawables, and vector intrinsic sizes reference these named resources instead of repeating hardcoded `dp` and `sp` values. Numeric values that are not Android dimensions, such as vector viewport coordinates, path data, ratios, weights, and alpha values, remain inline.

## Adaptive compatibility

Home and Scan use scrollable layouts that retain their normal presentation when space permits and allow controls and state messages to remain reachable in short windows. Both recovered-media viewers defer RecyclerView state restoration until asynchronously loaded items are available, matching the Results adapter's state restoration policy. Permission checks and reload behavior remain unchanged.

Validate landscape, split-screen, foldable transitions, larger fonts, and scroll restoration on supported devices. Active scans and recovery work remain tied to their view lifecycle; completed recovery copies are preserved if recovery is interrupted. These targeted improvements do not establish full adaptive quality compliance without device testing.

Keep shared layouts usable across screen sizes and orientations. Prefer fixing actual clipping, overlap, scrolling, and inset problems before adding dedicated tablet or foldable layouts. Android 16 edge-to-edge and navigation integration are documented in [Build](build.md#android-16-behavior). Upcoming store requirements are tracked in [Google Play](google-play.md).

## Accessibility

Follow the shared [ThinApps design guidelines](https://github.com/thinapps/android-guidelines/blob/master/docs/design.md). Preserve readable text, meaningful action labels, standard controls, visible selection and state feedback, and reachable actions under increased font scaling and constrained windows. Test accessibility focus, screen-reader announcements, touch targets, contrast, and gesture and button navigation; do not treat these maintenance goals as proof of full accessibility compliance.

## Interaction feedback

The app requests standard Android haptic feedback for intentional app-owned actions. These include the Home screen scan and recovered-media buttons; Scan cancellation, permission, retry, Go Home, and app-bar Back actions; Results selection, recovery, layout changes, recovery outcomes, and app-bar Back; recovered-viewer app-bar Back; failed recovered-file opening; and opening the Privacy Policy dialog.

App-owned feedback uses virtual-key feedback for ordinary actions, state-specific toggle feedback for Results selection, confirmation feedback after successful recovery, and rejection feedback only when recovery fails or completes with zero successful files, or when a recovered file cannot be opened. Direct vibrator APIs are not used.

Toolbar Up/Back is an app-owned control and uses virtual-key feedback before routing through the screen's existing cleanup behavior. Android's system Back button or gesture does not request app-owned haptic feedback and relies on Android's platform feedback, avoiding duplicate vibration.

Normal Results row and checkbox taps use state-specific toggle-on or toggle-off feedback. Long-press selection adds no app-owned haptic, allowing any platform long-press feedback without a second custom vibration.

The Home screen media-type radio buttons remain silent because they are routine option changes. Results sorting remains silent because it is a standard dropdown selection. Successful recovered-file opening remains silent because the launched viewer already confirms the action.

Privacy Policy dialog dismissal also remains silent. The dialog's Close button, outside-tap dismissal, and system-back dismissal intentionally do not request haptic feedback, keeping equivalent dismissal methods consistent and avoiding unnecessary vibration.
