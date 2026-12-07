package com.example.studyapplication

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.LruCache
import android.util.Size
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.imageview.ShapeableImageView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MediaStoreImage(
    val id: Long,
    val displayName: String,
    val contentUri: Uri
)

class MediaStoreImageAdapter(
    private val scope: CoroutineScope,
    private val onImageClick: (MediaStoreImage) -> Unit
) : ListAdapter<MediaStoreImage, MediaStoreImageAdapter.Holder>(DiffCallback) {

    private val thumbnailCache = object : LruCache<Long, Bitmap>(CACHE_SIZE_KB) {
        override fun sizeOf(key: Long, value: Bitmap): Int =
            (value.byteCount / 1024).coerceAtLeast(1)
    }

    inner class Holder(view: View) : RecyclerView.ViewHolder(view) {
        private val imageView: ShapeableImageView =
            view.findViewById(R.id.media_image_thumbnail)
        private var loadJob: Job? = null
        private var boundImageId: Long = -1L

        fun bind(item: MediaStoreImage) {
            boundImageId = item.id
            loadJob?.cancel()

            imageView.contentDescription = item.displayName.ifBlank { "Изображение из галереи" }
            itemView.setOnClickListener { onImageClick(item) }

            val cached = thumbnailCache.get(item.id)
            if (cached != null) {
                imageView.setImageBitmap(cached)
                return
            }

            imageView.setImageDrawable(null)
            val resolver = itemView.context.applicationContext.contentResolver
            loadJob = scope.launch {
                val bitmap = withContext(Dispatchers.IO) {
                    loadThumbnail(resolver, item)
                }
                if (bitmap != null) {
                    thumbnailCache.put(item.id, bitmap)
                    if (boundImageId == item.id) {
                        imageView.setImageBitmap(bitmap)
                    }
                }
            }
        }

        fun cancelLoad() {
            loadJob?.cancel()
            loadJob = null
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_media_image, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onViewRecycled(holder: Holder) {
        super.onViewRecycled(holder)
        holder.cancelLoad()
    }

    private fun loadThumbnail(resolver: ContentResolver, item: MediaStoreImage): Bitmap? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                resolver.loadThumbnail(item.contentUri, Size(THUMBNAIL_SIZE_PX, THUMBNAIL_SIZE_PX), null)
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Thumbnails.getThumbnail(
                    resolver,
                    item.id,
                    MediaStore.Images.Thumbnails.MINI_KIND,
                    null
                ) ?: decodeStreamThumbnail(resolver, item.contentUri)
            }
        }.getOrNull()
    }

    private fun decodeStreamThumbnail(resolver: ContentResolver, uri: Uri): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

        var sampleSize = 1
        while (bounds.outWidth / sampleSize > THUMBNAIL_SIZE_PX ||
            bounds.outHeight / sampleSize > THUMBNAIL_SIZE_PX
        ) {
            sampleSize *= 2
        }

        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    }

    companion object {
        private const val THUMBNAIL_SIZE_PX = 256
        private const val CACHE_SIZE_KB = 8 * 1024

        private val DiffCallback = object : DiffUtil.ItemCallback<MediaStoreImage>() {
            override fun areItemsTheSame(oldItem: MediaStoreImage, newItem: MediaStoreImage): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: MediaStoreImage, newItem: MediaStoreImage): Boolean =
                oldItem == newItem
        }
    }
}
