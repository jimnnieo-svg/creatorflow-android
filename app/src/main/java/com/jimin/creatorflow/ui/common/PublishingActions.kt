package com.jimin.creatorflow.ui.common

import android.content.*
import android.net.Uri
import androidx.core.net.toUri
import android.os.Build
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.jimin.creatorflow.CreatorFlowApp
import com.jimin.creatorflow.R
import com.jimin.creatorflow.ui.preview.*

fun copyText(context: Context, value: String) {
    if (value.isBlank()) { Toast.makeText(context, R.string.empty_copy, Toast.LENGTH_SHORT).show(); return }
    context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText(context.getString(R.string.app_name), value))
    if (Build.VERSION.SDK_INT < 33) Toast.makeText(context, R.string.copied, Toast.LENGTH_SHORT).show()
}
fun Fragment.sharePublishing(item: PreviewContent) {
    val context = requireContext()
    val app = context.applicationContext as CreatorFlowApp
    val selected = item.media.filterNot { it.isThumbnail }
    val files = selected.mapNotNull { app.graph.media.file(it) }
    if (files.size != selected.size) { Toast.makeText(context, R.string.media_unavailable, Toast.LENGTH_LONG).show(); return }
    val text = com.jimin.creatorflow.data.CoreRules.publishingText(item)
    val target = when (item.channel) {
        PreviewChannel.INSTAGRAM -> "com.instagram.android"
        PreviewChannel.YOUTUBE -> "com.google.android.youtube"
        PreviewChannel.BLOG -> "com.nhn.android.blog"
    }
    fun share(packageName: String?) {
        val uris = files.map { FileProvider.getUriForFile(context, context.packageName + ".media", it) }
        if (uris.isEmpty() && text.isBlank()) { Toast.makeText(context, R.string.empty_copy, Toast.LENGTH_SHORT).show(); return }
        val base = Intent(if (uris.size > 1) Intent.ACTION_SEND_MULTIPLE else Intent.ACTION_SEND).apply {
            type = if (uris.isEmpty()) "text/plain" else if (selected.all { it.kind == MediaKind.PHOTO }) "image/*"
                else if (selected.all { it.kind == MediaKind.VIDEO }) "video/*" else "*/*"
            putExtra(Intent.EXTRA_TITLE, item.title); putExtra(Intent.EXTRA_TEXT, text)
            if (uris.size == 1) putExtra(Intent.EXTRA_STREAM, uris.single())
            if (uris.size > 1) putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
            if (uris.isNotEmpty()) {
                clipData = ClipData.newRawUri("${context.getString(R.string.app_name)} media", uris.first()).apply { uris.drop(1).forEach { addItem(ClipData.Item(it)) } }
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        try {
            if (packageName != null) {
                val installed = runCatching { context.packageManager.getPackageInfo(packageName, 0) }.isSuccess
                val direct = Intent(base).setPackage(packageName)
                if (installed && direct.resolveActivity(context.packageManager) != null) { startActivity(direct); return }
                Toast.makeText(context, R.string.share_fallback, Toast.LENGTH_LONG).show()
            }
            if (base.resolveActivity(context.packageManager) == null) { Toast.makeText(context, R.string.share_none, Toast.LENGTH_LONG).show(); return }
            startActivity(Intent.createChooser(base, getString(R.string.publish_action)))
        } catch (_: ActivityNotFoundException) { Toast.makeText(context, R.string.share_none, Toast.LENGTH_LONG).show() }
          catch (_: SecurityException) { Toast.makeText(context, R.string.share_failed, Toast.LENGTH_LONG).show() }
    }
    MaterialAlertDialogBuilder(context).setTitle(R.string.publish_action).setMessage(R.string.share_guidance)
        .setNeutralButton(R.string.cancel, null)
        .setNegativeButton(R.string.share_sheet) { _, _ -> if (text.isNotBlank()) copyText(context, text); share(null) }
        .setPositiveButton(item.channel.label) { _, _ -> if (text.isNotBlank()) copyText(context, text); share(target) }.show()
}
fun Context.openPublishedUrl(value: String) {
    if (value.isBlank() || !PreviewRules.validUrl(value)) return
    try { startActivity(Intent(Intent.ACTION_VIEW, value.toUri())) }
    catch (_: ActivityNotFoundException) { Toast.makeText(this, R.string.share_none, Toast.LENGTH_LONG).show() }
}
