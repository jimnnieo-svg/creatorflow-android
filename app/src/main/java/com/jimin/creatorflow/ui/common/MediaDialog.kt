package com.jimin.creatorflow.ui.common

import android.app.Dialog
import android.os.Bundle
import android.view.*
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.jimin.creatorflow.CreatorFlowApp
import com.jimin.creatorflow.R
import com.jimin.creatorflow.ui.preview.*

class MediaDialog : DialogFragment() {
    private var player: ExoPlayer? = null
    private var position = 0L
    private var playerView: PlayerView? = null
    private var videoFile: java.io.File? = null
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        position = savedInstanceState?.getLong("position") ?: 0
        val path = requireArguments().getString("path")
        val video = requireArguments().getBoolean("video")
        val media = PreviewMedia(0, if (video) MediaKind.VIDEO else MediaKind.PHOTO, "", 0,
            access = MediaAccess.AVAILABLE, localPath = path)
        val file = (requireContext().applicationContext as CreatorFlowApp).graph.media.file(media)
        if (file == null) return MaterialAlertDialogBuilder(requireContext()).setMessage(R.string.media_unavailable).setPositiveButton(R.string.confirm, null).create()
        val container = FrameLayout(requireContext())
        container.setViewTreeLifecycleOwner(this)
        if (video) {
            val view = PlayerView(requireContext()).apply { useController = true }
            container.addView(view, FrameLayout.LayoutParams(-1, -1))
            playerView = view; videoFile = file
        } else {
            val image = ZoomImageView(requireContext()).apply { scaleType = ImageView.ScaleType.FIT_CENTER }
            container.addView(image, FrameLayout.LayoutParams(-1, -1))
            // Defer until attached so a lifecycle owner exists for bounded asynchronous decoding.
            image.post { image.loadMedia(media, 1400) }
        }
        return MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.media_fullscreen).setView(container)
            .setPositiveButton(R.string.confirm, null).create()
    }
    override fun onStart() {
        super.onStart(); dialog?.window?.setLayout(-1, (resources.displayMetrics.heightPixels * 0.85f).toInt())
        val file = videoFile
        if (file != null && player == null) player = ExoPlayer.Builder(requireContext()).build().also { p ->
            playerView?.player = p; p.setMediaItem(MediaItem.fromUri(android.net.Uri.fromFile(file))); p.prepare(); p.seekTo(position)
            p.addListener(object: Player.Listener { override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                android.widget.Toast.makeText(context,R.string.playback_error,android.widget.Toast.LENGTH_LONG).show()
            } })
        }
    }
    override fun onDestroyView() { playerView?.player = null; playerView = null; super.onDestroyView() }
    override fun onSaveInstanceState(outState: Bundle) { outState.putLong("position", player?.currentPosition ?: position); super.onSaveInstanceState(outState) }
    override fun onStop() { position = player?.currentPosition ?: position; player?.release(); player = null; super.onStop() }
}
private class ZoomImageView(context: android.content.Context) : androidx.appcompat.widget.AppCompatImageView(context) {
    private var zoom = 1f
    private val detector = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            zoom = (zoom * detector.scaleFactor).coerceIn(1f, 4f); scaleX = zoom; scaleY = zoom; return true
        }
    })
    init { contentDescription = context.getString(R.string.photo_zoom); isClickable = true }
    override fun onTouchEvent(event: MotionEvent): Boolean { detector.onTouchEvent(event); if (event.action == MotionEvent.ACTION_UP) performClick(); return true }
    override fun performClick(): Boolean { super.performClick(); return true }
}
