package com.jimin.creatorflow.ui.preview
object MediaExamples {
    fun video(id: Long = 1) = PreviewMedia(id, MediaKind.VIDEO, "workspace_preview.mp4", 18432000, 32000, access = MediaAccess.AVAILABLE)
    fun photo(id: Long = 1, thumbnail: Boolean = false) = PreviewMedia(id, MediaKind.PHOTO,
        if (thumbnail) "thumbnail_preview.jpg" else "photo_preview_$id.jpg", 1240000, isThumbnail = thumbnail, access = MediaAccess.AVAILABLE)
}
