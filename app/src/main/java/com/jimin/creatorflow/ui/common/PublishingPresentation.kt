package com.jimin.creatorflow.ui.common

import android.content.Context
import android.text.format.Formatter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import androidx.core.view.isEmpty
import android.view.View
import android.content.res.ColorStateList
import androidx.core.content.ContextCompat
import com.jimin.creatorflow.R
import com.jimin.creatorflow.ui.preview.*
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.Duration
import java.text.NumberFormat

fun Context.scheduleLabel(item: PreviewContent): String = if (!item.scheduleSpecified) getString(R.string.schedule_unspecified) else getString(R.string.schedule_summary,
    dateLabel(item.targetDate), item.targetTime.format(DateTimeFormatter.ofPattern("HH:mm")), item.timeZoneId)
fun Context.mediaLabel(media: PreviewMedia?): String = when {
    media == null -> getString(R.string.media_none)
    media.access == MediaAccess.UNAVAILABLE -> getString(R.string.media_unavailable)
    media.isThumbnail -> getString(R.string.media_thumbnail)
    else -> getString(R.string.media_example)
}
fun Context.mediaDetails(media: PreviewMedia): String = getString(R.string.media_file_format,
    media.fileName, Formatter.formatFileSize(this, media.fileSize), media.durationMs?.let {
        getString(R.string.media_geometry, getString(R.string.media_duration_format, it / 60000, it / 1000 % 60), media.width, media.height)
    } ?: getString(R.string.media_geometry, getString(media.kind.label), media.width, media.height))
fun Context.reminderLabel(settings: ReminderSettings): String = if (!settings.enabled) getString(R.string.reminder_off)
    else getString(R.string.reminder_summary, settings.offsets.size,
        settings.offsets.sortedDescending().joinToString { getString(offsetLabel(it)) })
fun offsetLabel(offset: Int): Int = when (offset) {
    1440 -> R.string.offset_1440; 180 -> R.string.offset_180; 60 -> R.string.offset_60
    30 -> R.string.offset_30; 10 -> R.string.offset_10; else -> R.string.offset_0
}
fun Context.countdownLabel(item: PreviewContent, now: ZonedDateTime = ZonedDateTime.now()): String {
    if (!item.scheduleSpecified) return getString(R.string.schedule_unspecified)
    if (item.status == PreviewStatus.PUBLISHED) return getString(R.string.status_published)
    val minutes = Duration.between(now.toInstant(), item.scheduledDateTime.atZone(java.time.ZoneId.of(item.timeZoneId)).toInstant()).toMinutes()
    return if (minutes < 0) getString(R.string.status_overdue) else getString(R.string.countdown_format, minutes / 60, minutes % 60)
}
fun Context.readinessLabel(item: PreviewContent): String = getString(R.string.readiness_format,
    getString(if (item.readiness.ready) R.string.readiness_ready else R.string.readiness_missing),
    getString(if (item.readiness.captionWritten) R.string.written else R.string.not_written),
    getString(if (item.readiness.reminderEnabled) R.string.enabled else R.string.disabled))
fun Context.previewNumber(value: Long?): String = value?.let { NumberFormat.getIntegerInstance().format(it) } ?: getString(R.string.preview_unknown)
fun Context.growthChange(summary: GrowthSummary, days: Int): String {
    val delta = summary.change ?: return getString(R.string.growth_no_comparison)
    val number = NumberFormat.getIntegerInstance().format(delta)
    val percent = summary.percent?.let { getString(R.string.growth_percent, String.format(java.util.Locale.getDefault(), "%.1f", it)) }
    return getString(R.string.growth_delta, days, if (percent == null) number else "$number ($percent)")
}
fun showPlanned(context: Context) {
    MaterialAlertDialogBuilder(context).setTitle(R.string.planned_feature_title).setMessage(R.string.planned_feature_body)
        .setPositiveButton(R.string.confirm, null).show()
}
fun showCopyPreview(context: Context, value: String) {
    MaterialAlertDialogBuilder(context).setTitle(R.string.copy_preview_title)
        .setMessage(context.getString(R.string.copy_future) + "\n\n" + value.ifBlank { context.getString(R.string.empty_copy) })
        .setPositiveButton(R.string.confirm, null).show()
}
fun styleChip(chip: Chip) {
    with(chip) {
        setEnsureMinTouchTargetSize(true)
        minHeight = resources.getDimensionPixelSize(R.dimen.touch_min)
        chipBackgroundColor = ContextCompat.getColorStateList(context, R.color.filter_background)
        setTextColor(ContextCompat.getColorStateList(context, R.color.filter_text))
        chipStrokeColor = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.cf_border))
        chipStrokeWidth = resources.getDimension(R.dimen.border_width)
        isCheckedIconVisible = false
    }
}
fun configureReminders(group: ChipGroup, current: ReminderSettings, onToggle: (Int) -> Unit) {
    if (group.isEmpty()) PublishingRules.reminderOptions.forEach { offset ->
        group.addView(Chip(group.context).apply {
            id = View.generateViewId()
            tag = offset
            isCheckable = true
            setText(offsetLabel(offset))
            styleChip(this)
            setOnClickListener { onToggle(offset) }
        })
    }
    for (index in 0 until group.childCount) (group.getChildAt(index) as Chip).let {
        it.isChecked = it.tag as Int in current.offsets
        it.isEnabled = current.enabled
    }
}
fun showPreviewTools(context: Context, model: PreviewViewModel) {
    val labels = intArrayOf(R.string.preview_mode_ready, R.string.preview_mode_empty, R.string.preview_mode_loading,
        R.string.preview_mode_error, R.string.preview_mode_stress, R.string.growth_records_off, R.string.growth_records_on)
    MaterialAlertDialogBuilder(context).setTitle(R.string.developer_title)
        .setItems(labels.map(context::getString).toTypedArray()) { _, selected ->
            when (selected) {
                0 -> model.setMode(PreviewMode.READY)
                1 -> model.setMode(PreviewMode.EMPTY)
                2 -> model.setMode(PreviewMode.LOADING)
                3 -> model.setMode(PreviewMode.ERROR)
                4 -> model.reset(stress = true)
                5 -> model.setGrowthRecordsEnabled(false)
                6 -> model.setGrowthRecordsEnabled(true)
            }
        }.show()
}

fun <T> choiceChips(group: ChipGroup, values: List<T>, selected: T, label: (T) -> String, changed: (T) -> Unit) {
    val previous = (0 until group.childCount).map { group.getChildAt(it).tag }
    if (previous != values) {
        group.removeAllViews()
        values.forEach { value ->
            group.addView(Chip(group.context).apply {
                id = View.generateViewId()
                tag = value
                text = label(value)
                isCheckable = true
                styleChip(this)
                setOnClickListener { changed(value) }
            })
        }
    }
    for (index in 0 until group.childCount) {
        val chip = group.getChildAt(index) as Chip
        if (chip.tag == selected && !chip.isChecked) group.check(chip.id)
    }
}

fun Context.channelFilterLabel(channel: PreviewChannel?): String = getString(when (channel) {
    null -> R.string.filter_all
    PreviewChannel.INSTAGRAM -> R.string.filter_instagram
    PreviewChannel.YOUTUBE -> R.string.channel_youtube
    PreviewChannel.BLOG -> R.string.filter_blog
})
