# Recover Deleted Photos

Recover Deleted Photos is an open-source Android utility for finding photos, videos, and audio files that Android still exposes through MediaStore, including supported trashed media. Users can review and sort results, recover selected files to shared media folders, and browse recovered copies inside the app.

The app is not a forensic disk-recovery tool and cannot restore overwritten, inaccessible, or permanently deleted files. It supports Android 13 and later and works locally without Internet permission, accounts, ads, analytics, tracking, or cloud processing.

## Documentation

Recover Deleted Photos follows the shared ThinApps Guidelines by default; the app-specific documentation in this repository takes precedence where it records an intentional product or technical difference.

| Document | Description |
| --- | --- |
| [Agent Instructions](agents.md) | Defines persistent repository instructions, precedence, product guardrails, commit policy, workflow rules, and review expectations for coding agents. |
| [Scope](docs/scope.md) | Defines supported recovery capabilities, intentional product and privacy boundaries, deferred features, and criteria for evaluating future changes. |
| [Scanning](docs/scanning.md) | Explains MediaStore query scope, media exclusions, pagination, URI deduplication, date handling, progress updates, cancellation, and provider errors. |
| [Recovery](docs/recovery.md) | Documents recovery destinations, sequential file streaming, pending publication, byte-count validation, failure handling, and recovered-file viewing. |
| [Permissions](docs/permissions.md) | Documents scoped Android media permissions, privacy disclosures, native selected-media access, permission changes, and recovered-file access rules. |
| [Interface](docs/interface.md) | Describes the screen flow, Results sorting and selection controls, shared UI resources, adaptive layout behavior, accessibility, and haptic feedback. |
| [Build](docs/build.md) | Records Android SDK support, build tooling, signing and release workflows, repository conventions, transient scan state, and platform integration. |
| [Performance](docs/performance.md) | Documents scanning and rendering efficiency, memory and lifecycle cleanup, Android vitals monitoring, DEX optimization, and deferred performance work. |
| [Google Play](docs/google-play.md) | Records the canonical store listing, permission and privacy policies, upcoming Google Play requirements, deadlines, and compliance verification tasks. |
| [Changelog](changelog.md) | Lists the complete version history, including released features, bug fixes, performance improvements, and Android platform compatibility changes. |
| [ThinApps Guidelines](https://github.com/thinapps/android-guidelines) | Provides the shared product, Android, repository, workflow, privacy, Google Play, and release defaults that guide maintenance across ThinApps projects. |
