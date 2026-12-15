# Google Play

This document records the canonical store listing and tracks Google Play policy and product requirements relevant to Recover Deleted Photos.

## App name

Recover Deleted Photos

## Category

Tools

## Short description

Find and recover photos, videos, and audio files. 100% offline and private.

## Full description

Recover Deleted Photos by ThinApps helps you find and recover photos, videos, and audio files that may be deleted, trashed, or difficult to locate but are still available through Android MediaStore.

Choose Photos, Videos, or Audio, scan the available records, review detailed results, and create new copies of the files you want to keep. Everything happens privately and entirely offline on your device, with no Internet permission, accounts, advertising, analytics, or data collection.

Find and recover media

* Scan camera photos, pictures, screenshots, downloaded images, video clips, music, voice recordings, and audio files
* Find deleted or trashed media when Android still exposes it
* Review thumbnails, file names, dates, sizes, and trash status in grid or list view
* Sort results by date, file size, or file name
* Select and recover multiple files at once
* Save recovered photos and videos to Pictures/Recovered and audio to Music/Recovered without including those copies in future scans
* Browse recovered files inside the app and open them with a compatible app

Recovery limitations

Recover Deleted Photos is not a forensic disk-recovery tool. It can inspect only media records and files that Android still exposes through MediaStore. It cannot restore files that have been overwritten, are inaccessible to Android, or have been permanently deleted from storage.

Open source on GitHub

Recover Deleted Photos is fully open source. The complete source code is published on GitHub, where anyone can inspect how the app works, review its permissions and privacy behavior, report issues, and suggest improvements or new features.

## Policy and compliance

The app's core function is scanning accessible MediaStore records to locate and recover media. Broad image and video access requires a Play Console declaration explaining why a picker alone cannot fulfill that function. Keep the declaration and any required demonstration consistent with actual behavior; Play approval is not inferred from repository code. Native selected visual access on Android 14+ provides a limited-access path when users do not grant broad access. See [Permissions](permissions.md) and Google's [sensitive permissions policy](https://support.google.com/googleplay/android-developer/answer/16558241).

Maintain accurate Data safety disclosures and privacy policy text, including the absence of app-operated data collection, accounts, advertising, analytics, and network access. The app does not request all-files access or operate a foreground service. Sign-in restoration requirements do not apply while the app has no accounts or sign-in. Confirm developer verification and applicable declarations in Play Console rather than assuming completion.

The January 27, 2027 policy changes concerning contacts, location, call-log access for account verification, geofencing foreground services, and eligibility-based subscription discounts do not apply to the current app, which uses none of those features or permissions. Reassess applicability if the product scope changes.

## Developer account requirements

- Developer identity and package registration: the September 30, 2026 registration deadline has passed. Google registered most Play apps automatically, but confirm that `top.thinapps.recoverdeletedphotos` is registered to the correct developer account in Play Console and resolve any outstanding verification or signing-key ownership requirements.
- Trader status: existing developer accounts worldwide must declare their status by February 1, 2027, regardless of distribution regions. In Play Console, review Manage account > Account details > About you. Determine the correct status from the developer's actual activities; do not infer non-trader status solely from the app being free. If declaring as a trader, complete the required app-level confirmations, self-certification, and applicable contact and terms-of-service information. Missing declarations can lead to update restrictions or removal. This requirement is separate from developer identity verification.

These are account and listing obligations, not reasons by themselves to change application code or publish a new release. Completion has not been verified.

## Upcoming requirements

Last reviewed: December 16, 2026. The following are published Google Play milestones, not committed app release dates. Recheck the official guidance and app-specific Play Console notices before each relevant deadline.

| Deadline | Requirement | App status and follow-up |
| --- | --- | --- |
| February 1, 2027 | Updates targeting API 35+ must support 16 KB pages on 64-bit devices. | Verify the actual AAB and its packaged native dependencies, if any, using Play Console or the official compatibility checks. |
| February 15, 2027 | Meet applicable memory and bitmap usage limits. | Review Android vitals for all released versions with available data, including background and cached bitmap retention; see [memory thresholds](performance.md#google-play-memory-thresholds). Compliance is unverified. |
| February 15, 2027 | Apps exceeding 10 MB of DEX code must reach 25% coverage for applicable optimization, shrinking, and obfuscation metrics. | Measure DEX size and check Play Console metrics; see [DEX optimization](performance.md#dex-optimization). R8 is currently disabled; make any required optimization a separately reviewed change. |
| April 2027 | Baseline Tier 3 adaptive quality for foldables and dedicated foldable screenshots for new apps and updates. | Home and Scan scrolling and Results/viewer restoration provide a foundation; follow [adaptive compatibility](interface.md#adaptive-compatibility) testing. Full Tier 3 compliance is not yet verified. Prepare the required screenshots. |
| August 2027 | New apps and updates must target Android 17 / API 37. | Review platform behavior changes and supported build tooling before raising the target and compile SDK. No minimum SDK increase is implied. |

Google evaluates memory metrics for existing app versions where measurements are available, including on Android 16 and later; not publishing an update does not exempt the current release from the February 2027 memory requirements.

Google's November 18, 2026 adaptive quality announcement explains that existing apps that are not updated remain available for download. Starting April 2027, failure to meet the foldable quality baseline can block new publications and updates and reduce store visibility. The screenshot requirement also applies when submitting store listing updates. This does not exempt existing releases from other Google Play requirements.

The foldable submission requirement adds three screenshots to the two standard phone screenshots: unfolded 1:1, unfolded 4:3, and folded portrait 10:16. Use representative app screens from actual devices or appropriate emulators. Tier 2/1 layouts and enhanced merchandising are optional; do not introduce a tablet redesign without a separate product justification.

## Official references

- [Developer Program deadlines](https://support.google.com/googleplay/android-developer/table/12921780)
- [Trader status declaration](https://support.google.com/googleplay/android-developer/answer/17594752)
- [Android developer verification and package registration](https://developer.android.com/developer-verification/guides/google-play-console)
- [16 KB page size compatibility](https://developer.android.com/guide/practices/page-sizes)
- [Memory usage and DEX optimization requirements](https://support.google.com/googleplay/android-developer/answer/18852573)
- [Play Console technical quality requirements](https://support.google.com/googleplay/android-developer/answer/17492799)
- [Adaptive quality standards and API 37 milestones](https://developer.android.com/blog/posts/google-play-adaptive-quality-standards)
- [Adaptive app quality guidelines](https://developer.android.com/develop/adaptive-apps/quality-guidelines/adaptive-app-quality)
- [Store screenshot requirements and capture guidance](https://developer.android.com/google/play/requirements/screenshots-android-cli)

See [Performance](performance.md) for monitoring and optimization strategy and [Build](build.md) for the current implementation and toolchain. This document tracks requirements and open verification tasks; it does not assert Play Console approval, measured compliance, or a need for an immediate app release.
