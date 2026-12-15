# Scope

Recover Deleted Photos is a focused local utility for finding and recovering photos, videos, and audio that Android still exposes through MediaStore. It is not a general file manager or forensic recovery tool.

## Supported product

- Android 13 and later, using scoped MediaStore permissions for the selected media type and native selected photo/video access on Android 14+
- On-demand scans of accessible normal and trashed media records
- Grid and list results with thumbnails or media icons, file metadata, trash badges, and familiar sorting controls
- Explicit selection and recovery of one or more files as new copies in `Pictures/Recovered` or `Music/Recovered`
- Browsing recovered copies and opening them through compatible external Android apps

See [Scanning](scanning.md) and [Recovery](recovery.md) for the technical workflows, [Permissions](permissions.md) for access limitations, and [Interface](interface.md) for screen behavior.

## Product boundaries

The app cannot restore permanently deleted, overwritten, or inaccessible files that Android no longer exposes. Raw disk scanning, root access, bypassing Android storage protections, and forensic recovery are outside its purpose. Do not imply that finding a MediaStore record guarantees successful recovery of its contents.

The app is local-only: no Internet permission, accounts, advertising, analytics, tracking, cloud processing, or app-operated synchronization. Scan results are transient in-memory metadata rather than a persistent scan history or media index. Recovery creates new copies; it is not a tool for editing, moving, or deleting original media. External viewing and any device-level synchronization of recovered copies are governed by the user's other apps and device services.

Preserve Android's standard permission dialogs, Settings, and external file-opening surfaces rather than duplicating their functions. Do not expand the utility into an unrelated file-management or media-editing toolkit.

## Results sorting and deferred features

Results intentionally retain familiar native Android sorting conventions: date, size, and filename, each in ascending or descending order. Trashed items are identified by a badge in grid and list views, without overriding the selected sort order.

The following proposals are deferred:

- filename search: adds interface complexity and is of limited value when users do not remember the original filename
- trash-status filters (All / Trashed / Not trashed): add another control and filtering state to an intentionally simple Results screen
- a Trashed first sorting option or automatic prioritization of trashed items: introduces a special-case ordering that departs from the existing Android-style sorting conventions

Reconsider these ideas only if user feedback demonstrates a practical need that outweighs the additional interface complexity. They are not planned release features.

## Reliability and future changes

Compatibility, accessibility, permission handling, safe cancellation, file integrity, and measured performance improvements are in scope when they strengthen the existing workflow. Prefer shared layouts, standard Android APIs, and existing dependencies. See [Build](build.md), [Performance](performance.md), and [Google Play](google-play.md) for implementation, optimization, and policy considerations.

Evaluate proposed features against demonstrated user needs, fit with the core recovery workflow, permission and privacy impact, interface complexity, lifecycle and resource costs, and testing across supported Android versions. Preserve safe recovery behavior and truthful store claims. Do not add features merely to fill a release or match unrelated utilities. Deferred proposals are not commitments to future versions.
