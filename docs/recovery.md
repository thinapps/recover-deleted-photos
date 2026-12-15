# Recovery

Recover Deleted Photos creates new copies of explicitly selected, readable MediaStore items. It does not undelete the original record, modify or delete the source, or reconstruct missing data. A scan result is not a guarantee that its contents can still be read.

## Destinations and file handling

The recovery implementation lives in `recover/Recovery.kt`. Destination collections and relative paths are selected by MIME type:

| Media | MediaStore collection | Relative path |
| --- | --- | --- |
| Photos | Images | `Pictures/Recovered` |
| Videos | Video | `Pictures/Recovered` |
| Audio | Audio | `Music/Recovered` |

The implementation uses the source display name, or a generated name if it is blank. It prefers the recorded MIME type, then the provider's MIME type, then a filename-extension fallback; unsupported MIME families are rejected. Photo and video destinations receive the recorded capture date or the source date added as a fallback. Android's MediaStore provider manages destination naming and storage; the app does not guarantee restoration of the original directory or all filesystem metadata.

Creating app-owned MediaStore entries does not require a separate broad write-storage permission. Reading the source still depends on current media permissions and URI access. See [Permissions](permissions.md).

## Copy and publication

Recovery runs on `Dispatchers.IO` and processes selected items sequentially, deduplicated by content URI. Zero-size source records are skipped.

For each item:

1. Insert a destination with `IS_PENDING = 1`.
2. Open the source and destination streams and copy through a bounded buffer, checking coroutine cancellation during the copy.
3. Close the streams and require a positive number of bytes written.
4. Read the destination file descriptor's persisted size and require an exact match with the streamed byte count.
5. Publish the destination by clearing `IS_PENDING`; require a successful provider update before counting the copy as recovered.

The size check detects empty, incomplete, or unverifiable destination writes. It is not a checksum, content-format validation, or proof that the source itself was intact. No full-file buffering or transcoding is performed.

## Failures and cancellation

An ordinary per-file failure returns an unsuccessful result and allows the batch to continue. Failed or cancelled copies attempt to delete their incomplete destination; deletion is best-effort because the provider may reject or fail the cleanup. Cancellation is propagated rather than treated as an ordinary per-file failure. Successfully published copies from earlier items remain intact.

Recovery is owned by the Results view lifecycle. Leaving or recreating that view cancels the coroutine. Cancellation is cooperative; a blocking provider operation may take time to return. An interrupted batch clears its selections rather than automatically repeating work that may already have published copies. There is no persistent recovery queue or background service.

Results rechecks the scan's permission context before starting recovery. During partial visual access, leaving and returning to Results may invalidate the scan and interrupt recovery even when the selected media has not changed. See [Permissions](permissions.md#android-14-partial-visual-access).

## Selection and feedback

Recovery uses the selected items in the current Results adapter. While a batch is active, the recovery button, selection changes, and Manage access action are disabled. Completion clears selections and reports the number of successfully published copies, including the destination folder when at least one succeeds. A zero-success batch receives failure feedback; interruption is not reported as a normal failed batch.

## Recovered file viewers

The read-only viewers query the exact `Pictures/Recovered` and `Music/Recovered` relative paths, accepting the provider's trailing-slash form. They do not include similarly named folders. These paths are excluded from future scans.

The visual viewer merges accessible image and video results, and the audio viewer loads audio separately. Both order recovered media newest-first and refresh on resume. Permission handling and query-failure states are documented in [Permissions](permissions.md#recovered-file-viewers).

Opening a recovered item is an explicit user action using Android's `ACTION_VIEW`, the content URI, a MIME type, and a temporary read-only URI grant. A failed launch displays an error. The app does not provide its own full media player or modify the recovered file. Other apps and device services may access or synchronize shared-storage copies according to their own permissions and settings.

## Maintenance priorities

Preserve pending publication, positive destination-size verification, best-effort partial-copy cleanup, cancellation propagation, and the distinction between source access and destination creation. Test successful recovery, unavailable sources, revoked permissions, insufficient storage or provider failures, interruption, and large files. Do not weaken integrity checks for throughput. See [Performance](performance.md) for resource and responsiveness considerations.
