package com.jimin.creatorflow.media

import android.content.Context
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.jimin.creatorflow.ui.preview.*
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class MediaStore(private val context: Context) {
    private val directory = File(context.filesDir, "media")
    val files = SafeFiles(directory) { android.os.StatFs(directory.path).availableBytes }
    fun file(media: PreviewMedia): File? = media.localPath?.let { runCatching { files.resolve(it).takeIf { it.isFile && it.canRead() && it.length() > 0 } }.getOrNull() }
    suspend fun import(uri: Uri, thumbnail: Boolean, progress: (Long) -> Unit): PreviewMedia {
        var completedPath: String? = null
        try {
            return withContext(Dispatchers.IO) {
                val mime = context.contentResolver.getType(uri)
                val extension = when (mime) {
                    "video/mp4" -> "mp4"; "video/webm" -> "webm"; "video/x-matroska" -> "mkv"
                    "image/jpeg" -> "jpg"; "image/png" -> "png"; "image/webp" -> "webp"
                    "image/gif" -> "gif"; "image/heic", "image/heif" -> "heic"
                    else -> error("지원하지 않는 형식입니다. MP4/WebM/MKV 또는 사진을 선택해 주세요.")
                }
                val kind = if (mime.startsWith("video/")) MediaKind.VIDEO else MediaKind.PHOTO
                require(!thumbnail || kind == MediaKind.PHOTO) { "썸네일은 사진으로 선택해 주세요." }
                var displayName = if (kind == MediaKind.VIDEO) "영상" else "사진"
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) displayName = cursor.getString(0)?.substringAfterLast('/')?.substringAfterLast('\\')
                        ?.filterNot { it.isISOControl() }?.take(180)?.takeIf { it.isNotBlank() } ?: displayName
                }
                val coroutine = currentCoroutineContext()
                val storage = context.getSystemService(android.os.storage.StorageManager::class.java)
                val uuid = storage.getUuidForPath(directory)
                require(storage.getAllocatableBytes(uuid) > 8 * 1024 * 1024L) { "저장 공간이 부족합니다." }
                val copied = files.copy(extension, { requireNotNull(context.contentResolver.openInputStream(uri)) { "파일을 열 수 없습니다." } },
                    { coroutine.ensureActive() }, progress)
                completedPath = copied.relative
                val file = files.resolve(copied.relative)
                var duration: Long? = null; var width = 0; var height = 0
                if (kind == MediaKind.VIDEO) {
                    val retriever = MediaMetadataRetriever()
                    try {
                        retriever.setDataSource(file.path)
                        duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                        width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
                        height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
                    }
                    finally { retriever.release() }
                    require(width > 0 && height > 0 && duration != null) { "영상 정보를 읽지 못했습니다. 손상되거나 지원되지 않는 파일입니다." }
                } else {
                    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(file.path, options); width = options.outWidth; height = options.outHeight
                    require(width > 0 && height > 0) { "사진을 읽지 못했습니다. 손상된 파일인지 확인해 주세요." }
                }
                coroutine.ensureActive()
                PreviewMedia(-UUID.randomUUID().mostSignificantBits.and(Long.MAX_VALUE), kind, displayName, copied.size,
                    duration, thumbnail, MediaAccess.AVAILABLE, width, height, copied.relative, mime, copied.digest)
            }
        } catch (error: Throwable) {
            // withContext can cancel delivery of an already copied result. Keep ownership until it reaches the caller.
            withContext(NonCancellable + Dispatchers.IO) { completedPath?.let(files::remove) }
            throw error
        }
    }
}
