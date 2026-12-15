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

## DEX optimization

R8 minification and resource shrinking are currently disabled. Check the actual distributed release's DEX size and Play Console optimization metrics before deciding whether code optimization is required. Download size or source size alone is not a substitute for this measurement. If an applicable requirement or measured benefit warrants enabling R8, treat it as a separate reviewed release change, test the signed optimized build and retain the required mapping artifacts. See [Google Play](google-play.md) for the applicable deadline and threshold.

## Deferred optimizations

- Recovered-media viewers currently clear and reload their adapters on resume, using full dataset notifications. Investigate more granular updates only if measured refresh or scrolling jank justifies the change, while preserving live permission checks and cancellation.
- Baseline Profiles, custom thumbnail caches, and additional performance libraries are not planned without a demonstrated need.
- Review thumbnail retention or trim-memory handling if background bitmap metrics exceed the applicable limits; do not add blanket cache eviction that could worsen foreground scrolling without measuring the trade-off.

Actual memory, DEX and jank measurements for the shipped release have not been verified in this repository review. Consult [Android vitals](https://developer.android.com/topic/performance/vitals) and [Google Play memory and DEX requirements](https://support.google.com/googleplay/android-developer/answer/18852573) when evaluating performance.
