package com.jimin.creatorflow.ui.common

import android.content.Context
import android.content.res.ColorStateList
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.jimin.creatorflow.R
import com.jimin.creatorflow.ui.preview.PreviewContent
import com.jimin.creatorflow.ui.preview.PreviewRules
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

fun Context.dateLabel(date: LocalDate): String = date.format(DateTimeFormatter.ofPattern("M월 d일 (E)", Locale.KOREAN))
fun Context.deadlineLabel(date: LocalDate, today: LocalDate = LocalDate.now()): String {
    val days = PreviewRules.daysUntil(date, today)
    return when {
        days == 0L -> getString(R.string.deadline_today)
        days > 0 -> getString(R.string.deadline_before, days)
        else -> getString(R.string.deadline_overdue, -days)
    }
}
fun TextView.renderChannel(item: PreviewContent) {
    setText(item.channel.label)
    setTextColor(ContextCompat.getColor(context, R.color.cf_text_primary))
    backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, item.channel.background))
}
fun TextView.renderStatus(item: PreviewContent) {
    setText(item.status.label)
    setTextColor(ContextCompat.getColor(context, item.status.color))
    backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, item.status.background))
}
fun Context.progressLabel(item: PreviewContent): String = getString(R.string.progress_format, item.completedCount, item.tasks.size, item.progress)
