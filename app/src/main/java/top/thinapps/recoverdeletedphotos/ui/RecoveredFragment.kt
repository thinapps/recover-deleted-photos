package top.thinapps.recoverdeletedphotos.ui

import android.Manifest
import android.content.ContentResolver
import android.content.ContentUris
import android.content.Intent
import android.database.Cursor
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.OperationCanceledException
import android.provider.MediaStore
import android.util.Size
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.AttrRes
import androidx.core.view.HapticFeedbackConstantsCompat
import androidx.core.view.ViewCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import coil.dispose
import coil.load
import coil.request.Parameters
import coil.request.videoFrameMillis
import coil.size.ViewSizeResolver
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import top.thinapps.recoverdeletedphotos.MainActivity
import top.thinapps.recoverdeletedphotos.R
import top.thinapps.recoverdeletedphotos.databinding.FragmentRecoveredBinding
import top.thinapps.recoverdeletedphotos.databinding.ItemMediaBinding
import top.thinapps.recoverdeletedphotos.model.MediaItem
import java.util.Locale
import kotlin.coroutines.coroutineContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.log10
import kotlin.math.pow

class RecoveredFragment : Fragment() {

    private var _vb: FragmentRecoveredBinding? = null
    private val vb get() = _vb!!
    private lateinit var adapter: RecoveredAdapter
    private var loadJob: Job? = null
    private val thumbnailJobs = mutableMapOf<ImageView, Job>()
    private val manageAccess = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        if (_vb != null && isAdded) loadRecoveredItems()
    }

    private data class LoadResult(
        val items: List<MediaItem>,
        val failed: Boolean
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _vb = FragmentRecoveredBinding.inflate(inflater, container, false)
        return vb.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.setToolbarVisible(true)
        (activity as? MainActivity)?.setToolbarTitle(
            getString(R.string.recovered_media_title)
        )

        vb.recycler.layoutManager = LinearLayoutManager(requireContext())
        adapter = RecoveredAdapter { item -> openItem(item) }
        vb.recycler.adapter = adapter
        vb.manageAccessButton.setOnClickListener { button ->
            button.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            chooseMediaAccess()
        }
    }

    override fun onResume() {
        super.onResume()
        loadRecoveredItems()
    }

    private fun loadRecoveredItems() {
        val binding = _vb ?: return
        val resolver = requireContext().contentResolver

        loadJob?.cancel()
        adapter.submit(emptyList())

        val imageAccess = mediaAccess(requireContext(), Manifest.permission.READ_MEDIA_IMAGES)
        val videoAccess = mediaAccess(requireContext(), Manifest.permission.READ_MEDIA_VIDEO)
        val canReadImages = imageAccess != MediaAccess.DENIED
        val canReadVideos = videoAccess != MediaAccess.DENIED
        val partial = imageAccess == MediaAccess.PARTIAL || videoAccess == MediaAccess.PARTIAL
        binding.limitedAccessMessage.isVisible = partial
        binding.manageAccessButton.isVisible = partial
        if (!canReadImages && !canReadVideos) {
            binding.stateMessage.text = getString(R.string.recovered_permission_required)
            binding.stateMessage.isVisible = true
            return
        }

        binding.stateMessage.isVisible = true
        binding.stateMessage.text = getString(R.string.recovered_loading)

        loadJob = viewLifecycleOwner.lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                loadItems(
                    resolver = resolver,
                    includeImages = canReadImages,
                    includeVideos = canReadVideos
                )
            }

            val currentBinding = _vb ?: return@launch
            if (result.items.isEmpty()) {
                currentBinding.stateMessage.text = getString(
                    if (result.failed) R.string.recovered_load_failed else R.string.recovered_empty
                )
            } else {
                currentBinding.stateMessage.isVisible = false
                adapter.submit(result.items)
            }
        }
    }

    private fun chooseMediaAccess() {
        val permissions = listOf(
            Manifest.permission.READ_MEDIA_IMAGES to R.string.type_photos,
            Manifest.permission.READ_MEDIA_VIDEO to R.string.type_videos
        ).filter { (permission, _) ->
            mediaAccess(requireContext(), permission) == MediaAccess.PARTIAL
        }
        if (permissions.size == 1) {
            manageAccess.launch(mediaPermissionRequest(permissions.first().first))
        } else if (permissions.size > 1) {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.manage_media_access)
                .setItems(permissions.map { getString(it.second) }.toTypedArray()) { _, which ->
                    if (_vb != null && isAdded) {
                        manageAccess.launch(mediaPermissionRequest(permissions[which].first))
                    }
                }
                .show()
        }
    }

    // query accessible Photos + Videos under the exact Pictures/Recovered path
    private suspend fun loadItems(
        resolver: ContentResolver,
        includeImages: Boolean,
        includeVideos: Boolean
    ): LoadResult {
        val out = mutableListOf<MediaItem>()
        var failed = false

        suspend fun queryCollection(collection: Uri) {
            val projection = arrayOf(
                MediaStore.MediaColumns._ID,
                MediaStore.MediaColumns.DISPLAY_NAME,
                MediaStore.MediaColumns.SIZE,
                MediaStore.MediaColumns.DATE_ADDED,
                MediaStore.MediaColumns.MIME_TYPE
            )

            try {
                val cursor = queryCancellable(
                    resolver = resolver,
                    collection = collection,
                    projection = projection,
                    selection = "${MediaStore.MediaColumns.RELATIVE_PATH} IN (?, ?)",
                    selectionArgs = arrayOf("Pictures/Recovered", "Pictures/Recovered/"),
                    sortOrder = "${MediaStore.MediaColumns.DATE_ADDED} DESC, ${MediaStore.MediaColumns._ID} DESC"
                )
                if (cursor == null) {
                    failed = true
                    return
                }

                cursor.use { c ->
                    val idIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                    val nameIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                    val sizeIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
                    val dateIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
                    val mimeIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.MIME_TYPE)

                    while (c.moveToNext()) {
                        coroutineContext.ensureActive()

                        val id = c.getLong(idIdx)
                        val name = c.getString(nameIdx) ?: "Unnamed"
                        val size = c.getLong(sizeIdx)
                        val date = c.getLong(dateIdx)
                        val mime = c.getString(mimeIdx) ?: ""
                        val uri = ContentUris.withAppendedId(collection, id)

                        val item = MediaItem(
                            id = id,
                            uri = uri,
                            displayName = name,
                            sizeBytes = size,
                            dateAddedSec = date,
                            origin = MediaItem.Origin.NORMAL,
                            isProbablyVideo = mime.startsWith("video/"),
                            mimeType = mime
                        )

                        out += item
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: OperationCanceledException) {
                coroutineContext.ensureActive()
                failed = true
            } catch (_: SecurityException) {
                // permission can change while the viewer is loading
                failed = true
            } catch (_: IllegalArgumentException) {
                // unsupported or inaccessible provider query
                failed = true
            } catch (_: RuntimeException) {
                // unexpected provider failure from a device-specific MediaStore implementation
                failed = true
            }
        }

        if (includeImages) queryCollection(MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        if (includeVideos) queryCollection(MediaStore.Video.Media.EXTERNAL_CONTENT_URI)

        val sorted = out.sortedWith(
            compareByDescending<MediaItem> { it.dateAddedSec }
                .thenByDescending { it.id }
                .thenByDescending { it.uri.toString() }
        )
        return LoadResult(sorted, failed)
    }

    // ties a blocking provider query to coroutine cancellation
    private suspend fun queryCancellable(
        resolver: ContentResolver,
        collection: Uri,
        projection: Array<String>,
        selection: String,
        selectionArgs: Array<String>,
        sortOrder: String
    ): Cursor? = suspendCancellableCoroutine { continuation ->
        val signal = CancellationSignal()
        continuation.invokeOnCancellation { signal.cancel() }

        try {
            val cursor = resolver.query(
                collection,
                projection,
                selection,
                selectionArgs,
                sortOrder,
                signal
            )
            if (continuation.isActive) {
                continuation.resume(cursor)
            } else {
                cursor?.close()
            }
        } catch (error: Throwable) {
            if (continuation.isActive) continuation.resumeWithException(error)
        }
    }

    private fun openItem(item: MediaItem) {
        val ctx = context ?: return
        val mime = if (item.mimeType.isNotBlank()) item.mimeType else "*/*"

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(item.uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        try {
            startActivity(intent)
        } catch (_: Exception) {
            _vb?.root?.let {
                ViewCompat.performHapticFeedback(it, HapticFeedbackConstantsCompat.REJECT)
            }
            Toast.makeText(
                ctx,
                getString(R.string.recovered_open_failed),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // same bytes → human readable helper as elsewhere
    private fun formatSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val group = (log10(bytes.toDouble()) / log10(1024.0)).toInt()
            .coerceAtMost(units.lastIndex)
        val scaled = bytes / 1024.0.pow(group.toDouble())
        return String.format(Locale.US, "%.1f %s", scaled, units[group])
    }

    // cancel obsolete fallback work without clearing a thumbnail during normal binding
    private fun cancelThumbnailFallback(imageView: ImageView) {
        imageView.setTag(R.id.thumb, null)
        thumbnailJobs.remove(imageView)?.cancel()
    }

    private fun clearThumbnail(imageView: ImageView) {
        cancelThumbnailFallback(imageView)
        imageView.dispose()
        imageView.setImageDrawable(null)
    }

    // load video frames with a graceful fallback
    private fun loadVideoThumbWithFallback(iv: ImageView, uri: Uri, mime: String?) {
        val owner = viewLifecycleOwnerLiveData.value ?: return
        iv.setTag(R.id.thumb, uri)
        iv.load(uri) {
            crossfade(true)
            videoFrameMillis(0)
            allowHardware(false)
            memoryCacheKey("$uri#t=0ms")
            if (!mime.isNullOrBlank()) {
                parameters(
                    Parameters.Builder()
                        .set("coil#image_source_mime_type", mime)
                        .build()
                )
            }
            size(ViewSizeResolver(iv))
            listener(
                onError = { _, _ ->
                    if (viewLifecycleOwnerLiveData.value !== owner || iv.getTag(R.id.thumb) != uri) return@listener
                    val w = iv.width.coerceAtLeast(200)
                    val h = iv.height.coerceAtLeast(200)
                    val resolver = iv.context.contentResolver
                    thumbnailJobs.remove(iv)?.cancel()
                    thumbnailJobs[iv] = owner.lifecycleScope.launch {
                        try {
                            val thumb = withContext(Dispatchers.IO) {
                                suspendCancellableCoroutine { continuation ->
                                    val signal = CancellationSignal()
                                    continuation.invokeOnCancellation { signal.cancel() }
                                    try {
                                        val result = resolver.loadThumbnail(uri, Size(w, h), signal)
                                        if (continuation.isActive) continuation.resume(result)
                                    } catch (error: Exception) {
                                        if (continuation.isActive) continuation.resumeWithException(error)
                                    }
                                }
                            }
                            withContext(Dispatchers.Main) {
                                if (iv.getTag(R.id.thumb) == uri) iv.setImageBitmap(thumb)
                            }
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Throwable) {
                            withContext(Dispatchers.Main) {
                                if (iv.getTag(R.id.thumb) != uri) return@withContext
                                iv.load(uri) {
                                    crossfade(true)
                                    videoFrameMillis(1_000)
                                    allowHardware(false)
                                    memoryCacheKey("$uri#t=1000ms")
                                    if (!mime.isNullOrBlank()) {
                                        parameters(
                                            Parameters.Builder()
                                                .set("coil#image_source_mime_type", mime)
                                                .build()
                                        )
                                    }
                                    size(ViewSizeResolver(iv))
                                }
                            }
                        }
                    }
                }
            )
        }
    }

    // simple audio vs image/video styling
    private fun applyMediaStyling(binding: ItemMediaBinding, item: MediaItem) {
        cancelThumbnailFallback(binding.thumb)
        val mt = item.mimeType.takeIf { it.isNotBlank() }
        val isVideo = item.isProbablyVideo || (mt?.startsWith("video/") == true)
        val isAudio = !isVideo && (mt?.startsWith("audio/") == true)

        binding.playIcon?.isVisible = isVideo
        binding.audioIcon?.isVisible = isAudio

        val bgColor = if (isAudio) {
            binding.thumb.resolveThemeColorInt(
                com.google.android.material.R.attr.colorSecondaryContainer,
                com.google.android.material.R.attr.colorSecondary
            )
        } else {
            Color.TRANSPARENT
        }
        binding.thumb.setBackgroundColor(bgColor)
        binding.thumb.setTag(R.id.thumb, item.uri)

        if (isVideo) {
            loadVideoThumbWithFallback(binding.thumb, item.uri, mt)
        } else {
            binding.thumb.load(item.uri) {
                crossfade(true)
                allowHardware(false)
            }
        }

        binding.name?.text = item.displayName
        binding.meta?.text = buildString {
            append(item.dateReadable)
            if (item.sizeBytes > 0) {
                append("\n${formatSize(item.sizeBytes)}")
            }
        }

        // recovered viewer is read-only; hide checkbox + overlay completely
        binding.check?.isVisible = false
        binding.overlay?.isVisible = false
    }

    private inner class RecoveredAdapter(
        private val click: (MediaItem) -> Unit
    ) : RecyclerView.Adapter<RecoveredAdapter.VH>() {

        init {
            stateRestorationPolicy = RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
        }

        private val data = mutableListOf<MediaItem>()

        fun submit(list: List<MediaItem>) {
            data.clear()
            data.addAll(list)
            notifyDataSetChanged()
        }

        inner class VH(val binding: ItemMediaBinding) :
            RecyclerView.ViewHolder(binding.root) {

            fun bind(item: MediaItem) {
                applyMediaStyling(binding, item)
                binding.root.setOnClickListener { click(item) }
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val inflater = LayoutInflater.from(parent.context)
            val binding = ItemMediaBinding.inflate(inflater, parent, false)
            return VH(binding)
        }

        override fun getItemCount(): Int = data.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            holder.bind(data[position])
        }

        override fun onViewRecycled(holder: VH) {
            clearThumbnail(holder.binding.thumb)
            super.onViewRecycled(holder)
        }
    }

    override fun onDestroyView() {
        loadJob?.cancel()
        loadJob = null
        _vb?.recycler?.adapter = null
        adapter.submit(emptyList())
        thumbnailJobs.values.forEach { it.cancel() }
        thumbnailJobs.clear()
        _vb = null
        super.onDestroyView()
    }
}

// resolve a raw color int from a theme attr with optional fallback
private fun View.resolveThemeColorInt(
    @AttrRes attr: Int,
    @AttrRes fallbackAttr: Int? = null
): Int {
    val ta = context.theme.obtainStyledAttributes(intArrayOf(attr))
    val color = try {
        ta.getColor(0, Color.TRANSPARENT)
    } finally {
        ta.recycle()
    }
    if (color != Color.TRANSPARENT) return color
    if (fallbackAttr == null) return color
    val fb = context.theme.obtainStyledAttributes(intArrayOf(fallbackAttr))
    return try {
        fb.getColor(0, Color.TRANSPARENT)
    } finally {
        fb.recycle()
    }
}
