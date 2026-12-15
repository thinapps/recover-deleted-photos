# Recover Deleted Photos

Recover Deleted Photos is an open-source Android application by ThinApps for finding and recovering photos, videos, and audio files that remain accessible through Android's MediaStore. It helps users locate deleted or trashed media, misplaced downloads, camera photos, screenshots, recordings, and other media files through a simple interface without requiring technical knowledge.

Users can independently scan their photo, video, or audio collections and browse the results in grid or list view. Results display thumbnails where available, filenames, dates, file sizes, and trash status, with sorting options for date, size, and filename. Android's native selected-photo and video permissions are also supported, allowing users to control which visual media the application can access.

Individual or multiple selected files can be recovered as new copies without modifying the original files. Recovered photos and videos are saved to a dedicated folder under Pictures, while audio files are saved under Music. Built-in recovered-media viewers make these files easy to locate, browse, and open with compatible Android applications.

Designed as a lightweight, privacy-focused utility for Android 13 and later, Recover Deleted Photos operates entirely offline without Internet permission, accounts, advertising, analytics, or tracking. The application respects Android's storage protections and does not perform forensic disk recovery, bypass system permissions, or restore permanently deleted, overwritten, or otherwise inaccessible files.

## Documentation

The documentation below covers this app's features, design, development, and maintenance, alongside the shared guidelines used across ThinApps.

| Document | Description |
| --- | --- |
| [Agent Instructions](agents.md) | Defines persistent repository instructions, precedence, product guardrails, commit policy, workflow rules, and review expectations for coding agents. |
| [Scope](docs/scope.md) | Defines supported recovery capabilities, intentional product and privacy boundaries, deferred features, and criteria for evaluating future changes. |
| [Interface](docs/interface.md) | Describes the screen flow, Results sorting and selection controls, shared UI resources, adaptive layout behavior, accessibility, and haptic feedback. |
| [Permissions](docs/permissions.md) | Documents scoped Android media permissions, privacy disclosures, native selected-media access, permission changes, and recovered-file access rules. |
| [Scanning](docs/scanning.md) | Explains MediaStore query scope, media exclusions, pagination, URI deduplication, date handling, progress updates, cancellation, and provider errors. |
| [Recovery](docs/recovery.md) | Documents recovery destinations, sequential file streaming, pending publication, byte-count validation, failure handling, and recovered-file viewing. |
| [Performance](docs/performance.md) | Documents scanning and rendering efficiency, memory and lifecycle cleanup, Android vitals monitoring, DEX optimization, and deferred performance work. |
| [Build](docs/build.md) | Records Android SDK support, build tooling, signing and release workflows, repository conventions, transient scan state, and platform integration. |
| [Google Play](docs/google-play.md) | Records the canonical store listing, permission and privacy policies, upcoming Google Play requirements, deadlines, and compliance verification tasks. |
| [Changelog](changelog.md) | Lists the complete version history, including released features, bug fixes, performance improvements, and Android platform compatibility changes. |
| [ThinApps Guidelines](https://github.com/thinapps/android-guidelines) | Provides the shared product, Android, repository, workflow, privacy, Google Play, and release defaults that guide maintenance across ThinApps projects. |
