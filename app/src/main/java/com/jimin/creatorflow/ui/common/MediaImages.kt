package com.jimin.creatorflow.ui.common

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import android.media.MediaMetadataRetriever
import android.util.LruCache
import android.widget.ImageView
import androidx.core.view.doOnAttach
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.jimin.creatorflow.CreatorFlowApp
import com.jimin.creatorflow.R
import com.jimin.creatorflow.ui.preview.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val images = object : LruCache<String, Bitmap>(8 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap) = value.byteCount
}
fun ImageView.loadMedia(media: PreviewMedia?, bound: Int = 640) {
    val key = media?.localPath?.plus(":$bound")
    setTag(R.id.media_load_key, key)
    imageTintList = null
    setImageResource(media?.kind?.icon ?: R.drawable.ic_photo)
    if (key == null || media.access != MediaAccess.AVAILABLE) return
    images.get(key)?.let { setImageBitmap(it); return }
    val owner = findViewTreeLifecycleOwner()
    if (owner == null) {
        if (!isAttachedToWindow) doOnAttach { if (getTag(R.id.media_load_key) == key) loadMedia(media, bound) }
        return
    }
    val store = (context.applicationContext as CreatorFlowApp).graph.media
    owner.lifecycleScope.launch {
        val bitmap = withContext(Dispatchers.IO) {
            runCatching {
                val file = store.file(media) ?: return@runCatching null
                if (media.kind == MediaKind.PHOTO) {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(file.path, bounds)
                    val options = BitmapFactory.Options().apply {
                        inSampleSize = 1
                        while (bounds.outWidth / inSampleSize > bound * 2 || bounds.outHeight / inSampleSize > bound * 2) inSampleSize *= 2
                    }
                    BitmapFactory.decodeFile(file.path, options)?.let { bitmap ->
                        val exif = ExifInterface(file)
                        val matrix = Matrix().apply { if (exif.isFlipped) postScale(-1f,1f); postRotate(exif.rotationDegrees.toFloat()) }
                        if (!matrix.isIdentity) Bitmap.createBitmap(bitmap,0,0,bitmap.width,bitmap.height,matrix,true).also { if (it !== bitmap) bitmap.recycle() } else bitmap
                    }
                } else {
                    val r = MediaMetadataRetriever()
                    try {
                    r.setDataSource(file.path)
                    // API27+ scaled extraction avoids allocating the full 4K video frame.
                    if (android.os.Build.VERSION.SDK_INT >= 27) r.getScaledFrameAtTime(0,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC, bound, bound)
                    else legacyVideoThumbnail(file.path)
                    } finally { r.release() }
                }
            }.getOrNull()
        }
        if (bitmap != null) {
            images.put(key, bitmap)
            if (getTag(R.id.media_load_key) == key) setImageBitmap(bitmap)
        }
    }
}

// Android26 has no scaled retriever API. This platform compatibility call requests a bounded MINI thumbnail.
@Suppress("DEPRECATION")
private fun legacyVideoThumbnail(path: String): Bitmap? = android.media.ThumbnailUtils.createVideoThumbnail(
    path, android.provider.MediaStore.Video.Thumbnails.MINI_KIND)
