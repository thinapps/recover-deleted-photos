# Permissions

Recover Deleted Photos targets Android 16 and supports Android 13 and later.

## Declared permissions

The manifest declares:

- `READ_MEDIA_IMAGES` for photos on Android 13+
- `READ_MEDIA_VIDEO` for videos on Android 13+
- `READ_MEDIA_AUDIO` for audio on Android 13+

- `READ_MEDIA_VISUAL_USER_SELECTED` for native selected photo/video access and re-selection on Android 14+

## In-app privacy policy

A compact Privacy Policy link appears below the Home footer. It opens a Material dialog inside the app and does not require a browser, another screen, or Internet permission.

The policy documents local MediaStore scanning and its forensic-recovery limits, temporary in-memory results, relative storage folder path metadata, recovery copies in shared media storage, possible visibility or synchronization by other device services, user-initiated recovered-file opening in external apps, disabled Android cloud backup, and the absence of accounts, advertising, analytics, or a ThinApps-operated cloud service.

See [Scope](scope.md#product-boundaries) for the local-only product boundaries and [Google Play](google-play.md#policy-and-compliance) for store declarations and privacy disclosures.

## Separate media permissions

Photos, videos, and audio use separate Android permissions. Android can show one combined dialog for image and video access only when both permissions are requested together.

This app requests only the selected type:

- Photos requests `READ_MEDIA_IMAGES`, plus `READ_MEDIA_VISUAL_USER_SELECTED` on Android 14+
- Videos requests `READ_MEDIA_VIDEO`, plus `READ_MEDIA_VISUAL_USER_SELECTED` on Android 14+
- Audio requests `READ_MEDIA_AUDIO`

Photos and videos are therefore not requested together by the current app.

## Home screen flow

The Home screen uses `ActivityResultContracts.RequestMultiplePermissions` to request the selected media type and, where applicable, native selected visual access together.

1. The user selects Photos, Videos, or Audio.
2. The app checks the permission for that type.
3. With full or partial access, the app opens the Scan screen.
4. Otherwise, the first attempt for that permission launches the Android permission dialog.
5. After that same permission is denied, its main action opens the app's Android settings page.

The Home screen tracks requested permissions separately. Denying Photos does not prevent the app from normally requesting Videos or Audio for the first time.

The request history is temporary and resets when the Home view is destroyed. It is not stored between app sessions.

The Home screen refreshes its button label and limited-access controls in `onResume`. When visual access is partial, Manage access opens Android's re-selection dialog for the selected media type without automatically starting a scan.

See [Interface](interface.md#screen-flow) for the screen flow and interaction conventions.

## Scan screen flow

The Scan screen checks the selected permission before scanning and again immediately before the MediaStore query begins.

When permission is missing, it offers actions to:

- open the app's Android settings page
- request the selected permission again

A revoked permission or `SecurityException` during scanning returns to the permission-required state. Returning from Settings with access restored restarts a permission-blocked scan. If access changes during scanning, or a limited scan was interrupted by leaving the foreground, stale results are discarded and the user can retry.

See [Scanning](scanning.md) for query scope, progress, cancellation, and provider failure handling.

## Android 14+ partial visual access

Android 14+ permits users to grant access only to selected photos or videos. The app distinguishes full, partial, and denied access using live Android permission checks, not stored permission grants.

- full access scans the selected media collection as before
- partial access scans only records MediaStore exposes, which may include no files of the selected type
- denied access requires a permission request or Settings
- Home and Results display a limited-access notice and a user-initiated Manage access action when partial access applies
- an empty partial scan explains its access limitation and offers native re-selection
- Results stores the permission context of the scan in memory; changed access or return from the background with partial access invalidates the old results and returns to Home for a fresh scan
- re-selection from Results also returns to Home for a fresh scan; ordinary configuration changes retain the existing Results state

Returning to Results from the background with partial visual access invalidates the scan even if the selected media has not changed. This may also interrupt an active recovery when the Results view is destroyed. Successfully published recovery copies remain intact.

Android's partial visual permission is shared by photos and videos, so a partial grant does not guarantee that any particular type has selected files. Audio access is separate and unaffected.

## Recovered file viewers

The Recovered Photos/Videos viewer checks image and video permissions independently.

- full or partial image access loads available recovered images
- full or partial video access loads available recovered videos
- either permission is sufficient to open the combined viewer
- collections without permission are skipped
- permission and provider failures are tracked independently per queried collection
- available results are still shown when one queried collection succeeds and another fails
- if no files are returned after a query failure, the viewer shows a load-failure message instead of an empty-folder message
- accessible image and video results are merged and sorted newest-first

The viewer matches only the exact `Pictures/Recovered` path, with or without MediaStore's trailing slash. It does not include similarly named folders.

The Recovered Audio viewer checks `READ_MEDIA_AUDIO`, distinguishes provider or permission failures from a genuinely empty folder, and matches only the exact `Music/Recovered` path, with or without the trailing slash.

Both viewers reload in `onResume`, including after returning from Android settings or an external file viewer. Any previous query job is cancelled before the refreshed query starts, and view destruction cancels the active load.

The visual viewer shows a limited-access notice when either collection is partial and offers Manage access for the relevant media type. It reloads after re-selection. When access is entirely denied, both viewers retain the existing permission-required message.

## Recovery writes

Recovery copies are inserted through MediaStore into `Pictures/Recovered` or `Music/Recovered`. Creating these app-owned entries does not require a separate broad write-storage permission. Reading the source still depends on the relevant media permission and URI access remaining valid.

See [Recovery](recovery.md) for destination handling, pending publication, file-size verification, failures, cancellation, and recovered-file viewing.
