# Scanning

Recover Deleted Photos scans Android MediaStore locally for the selected media type.

It can inspect only media records that Android exposes through MediaStore and cannot perform forensic recovery of overwritten, inaccessible, or permanently deleted files.

- normal and trashed media exposed by the device are included
- Android 14+ partial visual access limits scans to records Android exposes; limited and empty results explain the access restriction
- files in `Pictures/Recovered` and `Music/Recovered` are excluded from future scans
- zero-size entries and entries without a MIME type are excluded
- collections are queried directly for results without a separate preliminary count pass
- large result sets are read in pages ordered by date and MediaStore ID
- duplicate content URIs are ignored, so each scan result is counted once
- the live counter reflects the number of unique results found during the scan
- progress callbacks and final count animations are ignored or cancelled when the Scan view is destroyed

MediaStore IDs are used only as stable tie-breakers when multiple items share the same date. The complete content URI is used for deduplication, so identical numeric IDs from different media collections remain separate results.

## Results sorting and deferred features

Results intentionally retain familiar native Android sorting conventions: date, size, and filename, each in ascending or descending order. Trashed items are identified by a badge in grid and list views, without overriding the selected sort order.

The following proposals are deferred:

- filename search: adds interface complexity and is of limited value when users do not remember the original filename
- trash-status filters (All / Trashed / Not trashed): add another control and filtering state to an intentionally simple Results screen
- a Trashed first sorting option or automatic prioritization of trashed items: introduces a special-case ordering that departs from the existing Android-style sorting conventions

Reconsider these ideas only if user feedback demonstrates a practical need that outweighs the additional interface complexity. They are not planned release features.
