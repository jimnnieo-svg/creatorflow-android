package com.jimin.creatorflow.ui.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.ItemContentBinding
import com.jimin.creatorflow.ui.common.*
import com.jimin.creatorflow.ui.preview.PreviewContent
import com.jimin.creatorflow.ui.preview.PublishingRules

class ContentAdapter(private val onClick: (Long) -> Unit) :
    ListAdapter<PreviewContent, ContentAdapter.Holder>(Diff) {
    class Holder(val binding: ItemContentBinding) : RecyclerView.ViewHolder(binding.root)
    init {
        setHasStableIds(true)
        stateRestorationPolicy = StateRestorationPolicy.PREVENT_WHEN_EMPTY
    }
    override fun getItemId(position: Int) = getItem(position).id
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemContentBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            root.clipToOutline = true
            val context = root.context
            channelStripe.setBackgroundColor(ContextCompat.getColor(context, item.channel.color))
            mediaIcon.setImageResource(item.primaryMedia?.kind?.icon ?: R.drawable.ic_photo)
            mediaIcon.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.cf_primary_dark))
            mediaBadge.text = context.mediaLabel(item.primaryMedia)
            typeLabel.text = context.getString(R.string.content_meta, context.getString(item.channel.label), context.getString(item.type.label))
            contentTitle.text = item.title
            statusBadge.renderStatus(item)
            val displayTime = PublishingRules.displayedDateTime(item)
            targetDate.text = if (displayTime == null) context.getString(R.string.schedule_unspecified) else context.getString(R.string.card_schedule, context.dateLabel(displayTime.toLocalDate()), displayTime.toLocalTime().toString(),
                item.primaryMedia?.durationMs?.let { context.getString(R.string.media_duration_format, it / 60000, it / 1000 % 60) } ?: context.getString(R.string.media_count_format, item.media.size))
            readinessLabel.text = context.getString(R.string.card_support, context.getString(if (item.readiness.captionWritten) R.string.written else R.string.not_written),
                context.getString(if (item.readiness.reminderEnabled) R.string.enabled else R.string.disabled))
            overdueBadge.visibility = if (PublishingRules.overdue(item, java.time.ZonedDateTime.now())) android.view.View.VISIBLE else android.view.View.GONE
            progressLabel.text = if (item.scheduleSpecified && item.status != com.jimin.creatorflow.ui.preview.PreviewStatus.PUBLISHED)
                context.getString(R.string.card_progress_deadline, context.progressLabel(item), context.countdownLabel(item))
                else context.progressLabel(item)
            contentProgress.setProgressCompat(item.progress, false)
            contentProgress.setIndicatorColor(ContextCompat.getColor(context, item.channel.color))
            copyCaption.setOnClickListener { showCopyPreview(context, item.caption) }
            root.setOnClickListener { onClick(item.id) }
        }
    }
    private object Diff : DiffUtil.ItemCallback<PreviewContent>() {
        override fun areItemsTheSame(oldItem: PreviewContent, newItem: PreviewContent) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: PreviewContent, newItem: PreviewContent) = oldItem == newItem
    }
}
