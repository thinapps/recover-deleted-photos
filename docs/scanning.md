# Scanning

Recover Deleted Photos scans Android MediaStore locally for the selected media type. It can inspect only media records that Android exposes and cannot perform forensic recovery of overwritten, inaccessible, or permanently deleted files. Finding a record does not guarantee that its contents remain readable.

## Query scope

The scanner implementation lives in `scan/MediaScanner.kt` and runs on `Dispatchers.IO`. Home selects Photos, Videos, or Audio, and the Scan screen requests only that collection. The scanner supports processing enabled collections sequentially.

- Queries use the external MediaStore Images, Video, or Audio collection.
- Normal and trashed media are included using `QUERY_ARG_MATCH_TRASHED` with `MATCH_INCLUDE`.
- Selection requires a positive recorded size and a non-null MIME type. It does not independently verify source bytes or reject every possible malformed MIME value.
- Photos and videos exclude the exact `Pictures/Recovered` relative path; audio excludes `Music/Recovered`. Both path forms, with and without a trailing slash, are excluded. Null relative paths remain eligible.
- Android 14+ partial visual access limits queries to the records Android exposes. Limited and empty results explain the access restriction.

Queries use a metadata projection rather than loading full media contents. See [Permissions](permissions.md) for permission checks and [Recovery](recovery.md) for source readability and destination validation.

## Pagination and deduplication

Collections are queried directly without a separate preliminary count pass. Each query requests up to 500 rows through the bundle-based ContentResolver limit and offset arguments. Rows are ordered by `DATE_ADDED` descending, followed by MediaStore `_ID` descending.

The offset advances by 500 after a full page. A page consuming fewer than 500 rows ends the collection. The page count reflects cursor rows consumed, including duplicates, rather than only accepted results. Each returned cursor is closed after consumption.

The complete content URI is the deduplication key, so identical numeric MediaStore IDs in different collections remain distinct. Accepted items receive sequential scan-local IDs for the Results interface.

Paging reduces individual query and cursor work but does not cap the size of the accumulated in-memory result list. Offset pagination is not a transactional snapshot: changes to MediaStore during scanning can affect coverage. URI deduplication prevents repeated results but does not guarantee that every row in a changing collection is visited. See [Performance](performance.md) for resource monitoring.

## Result metadata and dates

Each result records its content URI, display name, reported size, MIME type, date added, optional capture date, and normal or trashed origin. Missing or blank display names fall back to `recovered_<MediaStore ID>`. A video MIME prefix identifies video items for presentation.

The initial provider query uses date added in seconds. For photos and videos, a positive `DATE_TAKEN` value in milliseconds is retained when available. The effective date used for display and Results date sorting prefers this capture date and otherwise converts date added to milliseconds. Audio uses date added. Display dates use the `yyyy-MM-dd HH:mm` format.

Provider ordering therefore need not match the final Results date ordering. The Results screen sorts the completed list separately. Trashed items receive a badge rather than special sort priority. See [Interface](interface.md) and [Scope](scope.md#results-sorting-and-deferred-features).

## Progress and lifecycle

The live count reflects unique accepted results, not all cursor rows or an estimated percentage. The scanner emits progress periodically and provides the final count; the Scan screen throttles UI posts and animates the displayed counter to the exact completed result count.

Provider queries connect a `CancellationSignal` to coroutine cancellation. Cursor iteration checks coroutine activity and periodically yields. Cancellation is cooperative and depends in part on provider behavior.

The scan belongs to the Scan view lifecycle. Cancelling or destroying the view cancels the scan job and stops its counter and pulse animations. Progress posts check that they still belong to the originating view. Leaving the foreground stops the pulses; completion and navigation occur within the same cancellable job when the view is resumed.

Access is checked before scanning and again before publishing results. If access changes during a scan, or a partially authorized scan was interrupted by leaving the foreground, stale results are discarded and the user can retry. Completed results remain temporary in-memory state; see [Build](build.md#transient-scan-state).

## Empty results and provider failures

A successful scan with no accepted items shows the appropriate empty state, including a limited-access explanation and native re-selection option when applicable.

A null query cursor is treated as an error rather than an empty collection. A provider or cursor failure aborts the scan instead of presenting an incomplete result list as a successful scan. Security exceptions return to the permission-required state; other scan failures show the error and retry state. Coroutine cancellation is not reported as an ordinary scan failure.

## Maintenance priorities

Preserve scoped access, cursor cleanup, URI deduplication, accurate counts, lifecycle cancellation, and the distinction between empty results and provider failures. Test each media type, large libraries spanning several pages, trashed media, recovery-folder exclusions, permission changes, empty collections, provider errors, and cancellation. Do not add forensic scanning, persistent indexing, or speculative query complexity without a separately approved product justification.
