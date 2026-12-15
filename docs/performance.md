# Performance

Recover Deleted Photos prioritizes predictable responsiveness, bounded resource use, safe cancellation, and the privacy-first local-only design. Optimize demonstrated bottlenecks or applicable platform requirements rather than adding speculative infrastructure.

## Scanning and recovery

MediaStore queries run off the main thread, read large result sets in pages, and deduplicate content URIs without a separate preliminary count query. Results remain temporary in-memory metadata, not a persistent media index. Paging limits individual query work but does not cap the total accumulated result list. See [Scanning](scanning.md) for query behavior, [Permissions](permissions.md) for access, and [Recovery](recovery.md) for copy validation and cancellation.

Recovery streams file contents to pending MediaStore destinations rather than loading entire source files into memory. Do not trade copy validation or partial-file cleanup for throughput.

## Results sorting

Results ordering runs on `Dispatchers.Default` instead of the main thread. A newly requested sort cancels the previous coroutine, and a generation guard prevents an older completed sort from replacing the latest selected order.

## Thumbnail loading and lifecycle cleanup

Results and Recovered Photos/Videos cancel obsolete video-thumbnail fallback jobs and their MediaStore cancellation signals when rows are rebound or recycled. Destroying the view detaches its adapter, releases its list, and cancels remaining fallback jobs. Normal row binding lets Coil replace image requests without explicitly clearing the drawable; recycled rows dispose their requests and clear their drawables. Fallback callbacks remain tied to the originating view lifecycle. The existing thumbnail loading and fallback sequence is unchanged.

The Results and recovered-media RecyclerViews defer saved layout state restoration until items are available. See [Build](build.md) for transient state and [Interface](interface.md) for adaptive layout behavior. Do not retain inaccessible media merely to avoid a refresh.

## Monitoring and testing

Use Play Console Android vitals to monitor user-perceived crashes and ANRs, startup, rendering performance where reported, and memory. Inspect anonymous RSS plus swap and bitmap memory by RAM tier and process state, including background and cached states, especially after browsing many photo or video thumbnails. Distinguish a measured problem from an expected transient allocation. Compare releases over representative device populations rather than treating one successful scan as proof of compliance.

Test large photo, video, and audio libraries, repeated scans and cancellations, rapid scrolling, sort and grid/list changes, backgrounding and returning to the app, recovered viewer reloads, and recovery of large files. Include constrained-memory devices and supported Android versions. Use profiling or representative device testing to investigate observed regressions without adding production analytics, network access, or extra monitoring SDKs.

## Google Play memory thresholds

Google's [published requirements](https://support.google.com/googleplay/android-developer/answer/18852573), reviewed December 16, 2026, take effect February 15, 2027. Memory enforcement covers phones and tablets; Google evaluates daily P90 values over a rolling seven-day window. Reporting is available on Android 16 and later.

The following limits apply to apps, not games. Values are anonymous RSS plus swap, in GB.

| Device RAM tier (reported total memory) | Foreground | Background or user-perceived service |
| --- | ---: | ---: |
| 4 GB (3200–4800 MB) | 2 | 1 |
| 6 GB (4800–6800 MB) | 2.25 | 1.25 |
| 8 GB (6800–9216 MB) | 2.25 | 1.5 |
| 12 GB (9216–14336 MB) | 3.25 | 1.75 |
| 16 GB (14336–18432 MB) | 4.25 | 2 |

Google lists no anonymous RSS plus swap threshold for cached processes or RAM tiers outside these ranges. Each listed range includes its lower boundary; use the Play Console tier rather than the advertised device RAM.

Bitmap memory has separate P90 limits: 200 MB in background and user-perceived service states, and 400 MB when cached. Foreground bitmap memory has no separate published threshold. These are enforcement limits, not target memory budgets.

In Play Console, select Recover Deleted Photos and open Android vitals overview, then Memory. Inspect both memory metrics, comparing the available release, Android version, device RAM tier and process-state breakdowns. Missing or insufficient data is not evidence of compliance. If measurements show excessive retention, investigate thumbnail dimensions, existing Coil caches and lifecycle cleanup before changing cache behavior; release unused bitmap resources when appropriate.

## DEX optimization

R8 minification and resource shrinking are currently disabled. From February 15, 2027, apps with more than 10 MB of DEX code must meet a 25% minimum for each available metric: optimization, shrinking, and obfuscation. This requirement covers all form factors.

In Play Console, open App bundle explorer for Recover Deleted Photos, select the uploaded production version, and inspect its DEX size and reported optimization percentages. Record the version code and available values before deciding whether optimization is required. A bundle or APK download size, source size, or local estimate does not substitute for Play's DEX measurement. Google evaluates only available optimization metrics; an unavailable value is not automatically zero.

If an applicable requirement or measured benefit warrants enabling R8, treat it as a separate reviewed release change, test the signed optimized build and retain the required mapping artifacts. See [Google Play](google-play.md) for the applicable deadline and threshold.

## Deferred optimizations

- Recovered-media viewers currently clear and reload their adapters on resume, using full dataset notifications. Investigate more granular updates only if measured refresh or scrolling jank justifies the change, while preserving live permission checks and cancellation.
- Baseline Profiles, custom thumbnail caches, and additional performance libraries are not planned without a demonstrated need.
- Review thumbnail retention or trim-memory handling if background bitmap metrics exceed the applicable limits; do not add blanket cache eviction that could worsen foreground scrolling without measuring the trade-off.

Actual memory, DEX and jank measurements for the shipped release have not been verified in this repository review. Consult [Android vitals](https://developer.android.com/topic/performance/vitals) and [Google Play memory and DEX requirements](https://support.google.com/googleplay/android-developer/answer/18852573) when evaluating performance.
