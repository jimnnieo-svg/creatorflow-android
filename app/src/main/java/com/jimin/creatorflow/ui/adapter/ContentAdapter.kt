package com.jimin.creatorflow.ui.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.constraintlayout.widget.ConstraintSet
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.ItemContentBinding
import com.jimin.creatorflow.ui.common.*
import com.jimin.creatorflow.ui.preview.PreviewContent
import com.jimin.creatorflow.ui.preview.PreviewRules
import com.jimin.creatorflow.ui.preview.PublishingRules

class ContentAdapter(private val onClick: (Long) -> Unit) :
    ListAdapter<PreviewContent, ContentAdapter.Holder>(Diff) {
    var galleryMode: Boolean = false
        set(value) { if (field != value) { field = value; if (itemCount > 0) notifyItemRangeChanged(0, itemCount) } }
    var publicationHistory: Boolean = false
        set(value) { if (field != value) { field = value; if (itemCount > 0) notifyItemRangeChanged(0, itemCount) } }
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
            val context = root.context
            val currentDate = item.publishedAt?.toLocalDate()
            val isNewDateGroup = publicationHistory && PreviewRules.startsPublicationDateGroup(currentList, position)
            dateGroupHeader.visibility = if (isNewDateGroup && !galleryMode) android.view.View.VISIBLE else android.view.View.GONE
            dateGroupHeader.text = context.getString(R.string.publication_day_group,
                currentDate?.let { context.dateLabel(it) } ?: context.getString(R.string.publication_date_unknown))
            if (!galleryMode) {
                val compactCardDp = if (context.resources.configuration.fontScale >= 1.25f) 184 else 144
                root.minimumHeight = (context.resources.displayMetrics.density * compactCardDp).toInt()
            } else root.minimumHeight = 0
            if (galleryMode) {
                val constraints = ConstraintSet().apply { clone(root) }
                constraints.clear(mediaStageThumb.id)
                constraints.connect(mediaStageThumb.id, ConstraintSet.TOP, if (isNewDateGroup) dateGroupHeader.id else ConstraintSet.PARENT_ID,
                    if (isNewDateGroup) ConstraintSet.BOTTOM else ConstraintSet.TOP)
                constraints.connect(mediaStageThumb.id, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START)
                constraints.connect(mediaStageThumb.id, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)
                constraints.setMargin(mediaStageThumb.id, ConstraintSet.TOP, contextDimension(root.context, R.dimen.card_padding))
                constraints.setMargin(mediaStageThumb.id, ConstraintSet.START, contextDimension(root.context, R.dimen.card_padding))
                constraints.setMargin(mediaStageThumb.id, ConstraintSet.END, contextDimension(root.context, R.dimen.card_padding))
                constraints.clear(contentInfo.id)
                constraints.connect(contentInfo.id, ConstraintSet.TOP, mediaStageThumb.id, ConstraintSet.BOTTOM)
                constraints.connect(contentInfo.id, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START)
                constraints.connect(contentInfo.id, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)
                constraints.setMargin(contentInfo.id, ConstraintSet.START, contextDimension(root.context, R.dimen.card_padding))
                constraints.setMargin(contentInfo.id, ConstraintSet.END, contextDimension(root.context, R.dimen.card_padding))
                constraints.setMargin(contentInfo.id, ConstraintSet.TOP, contextDimension(root.context, R.dimen.space_8))
                constraints.setMargin(contentInfo.id, ConstraintSet.BOTTOM, contextDimension(root.context, R.dimen.card_padding))
                constraints.connect(contentInfo.id, ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM)
                constraints.constrainWidth(contentInfo.id, ConstraintSet.MATCH_CONSTRAINT)
                constraints.constrainHeight(contentInfo.id, ConstraintSet.WRAP_CONTENT)
                constraints.constrainWidth(mediaStageThumb.id, ConstraintSet.MATCH_CONSTRAINT)
                constraints.constrainHeight(mediaStageThumb.id, contextDimension(root.context, R.dimen.gallery_thumbnail_height))
                constraints.applyTo(root)
                channelStripe.visibility = android.view.View.GONE
            } else {
                channelStripe.visibility = android.view.View.GONE
                val constraints = ConstraintSet().apply { clone(root) }
                constraints.clear(mediaStageThumb.id)
                constraints.connect(mediaStageThumb.id, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START)
                constraints.setMargin(mediaStageThumb.id, ConstraintSet.START, contextDimension(root.context, R.dimen.card_padding))
                constraints.connect(mediaStageThumb.id, ConstraintSet.TOP, if (isNewDateGroup) dateGroupHeader.id else ConstraintSet.PARENT_ID,
                    if (isNewDateGroup) ConstraintSet.BOTTOM else ConstraintSet.TOP)
                constraints.connect(mediaStageThumb.id, ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM)
                constraints.setMargin(mediaStageThumb.id, ConstraintSet.TOP, contextDimension(root.context, R.dimen.card_padding))
                constraints.setMargin(mediaStageThumb.id, ConstraintSet.BOTTOM, contextDimension(root.context, R.dimen.card_padding))
                constraints.clear(contentInfo.id)
                constraints.connect(contentInfo.id, ConstraintSet.START, mediaStageThumb.id, ConstraintSet.END)
                constraints.connect(contentInfo.id, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)
                constraints.connect(contentInfo.id, ConstraintSet.TOP, if (isNewDateGroup) dateGroupHeader.id else ConstraintSet.PARENT_ID,
                    if (isNewDateGroup) ConstraintSet.BOTTOM else ConstraintSet.TOP)
                constraints.connect(contentInfo.id, ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM)
                constraints.setMargin(contentInfo.id, ConstraintSet.START, contextDimension(root.context, R.dimen.space_12))
                constraints.setMargin(contentInfo.id, ConstraintSet.TOP, contextDimension(root.context, R.dimen.card_padding))
                constraints.setMargin(contentInfo.id, ConstraintSet.END, contextDimension(root.context, R.dimen.card_padding))
                constraints.setMargin(contentInfo.id, ConstraintSet.BOTTOM, contextDimension(root.context, R.dimen.card_padding))
                constraints.applyTo(root)
            }
            val mediaParams = mediaStageThumb.layoutParams
            mediaParams.width = if (galleryMode) android.view.ViewGroup.LayoutParams.MATCH_PARENT else contextDimension(root.context, R.dimen.thumbnail_width)
            mediaParams.height = if (galleryMode) contextDimension(root.context, R.dimen.gallery_thumbnail_height) else contextDimension(root.context, R.dimen.thumbnail_height)
            mediaStageThumb.layoutParams = mediaParams
            typeLabel.visibility = android.view.View.VISIBLE
            targetDate.visibility = if (galleryMode || publicationHistory) android.view.View.GONE else android.view.View.VISIBLE
            readinessLabel.visibility = android.view.View.GONE
            statusBadge.visibility = android.view.View.VISIBLE
            copyCaption.visibility = android.view.View.GONE
            contentProgress.visibility = android.view.View.GONE
            progressLabel.visibility = android.view.View.GONE
            root.clipToOutline = true
            channelStripe.setBackgroundColor(ContextCompat.getColor(context, item.channel.color))
            mediaIcon.loadMedia(item.media.firstOrNull { it.isThumbnail } ?: item.primaryMedia)

            mediaBadge.text = context.mediaLabel(item.primaryMedia)
            typeLabel.text = context.getString(R.string.content_meta, context.getString(item.channel.label), context.getString(item.type.label))
            contentTitle.text = item.title
            statusBadge.renderStatus(item)
            val displayTime = PublishingRules.displayedDateTime(item)
            val dateLabel = item.publishedAt?.let { context.dateLabel(it.toLocalDate()) }
            targetDate.text = if (publicationHistory) "" else item.publishedAt?.let { context.getString(R.string.card_actual_publication, context.dateLabel(it.toLocalDate())) }
                ?: if (displayTime == null) context.getString(R.string.schedule_unspecified) else context.getString(R.string.card_schedule, context.dateLabel(displayTime.toLocalDate()), displayTime.toLocalTime().toString(),
                item.primaryMedia?.durationMs?.let { context.getString(R.string.media_duration_format, it / 60000, it / 1000 % 60) } ?: context.getString(R.string.media_count_format, item.media.size))
            targetDate.setTextColor(ContextCompat.getColor(context, R.color.cf_text_secondary))
            readinessLabel.text = context.getString(R.string.card_support, context.getString(if (item.readiness.captionWritten) R.string.written else R.string.not_written),
                context.getString(if (item.readiness.reminderEnabled) R.string.enabled else R.string.disabled))
            overdueBadge.visibility = if (PublishingRules.overdue(item, java.time.ZonedDateTime.now())) android.view.View.VISIBLE else android.view.View.GONE
            progressLabel.text = if (item.scheduleSpecified && item.status != com.jimin.creatorflow.ui.preview.PreviewStatus.PUBLISHED)
                context.getString(R.string.card_progress_deadline, context.progressLabel(item), context.countdownLabel(item))
                else context.progressLabel(item)
            contentProgress.setProgressCompat(item.progress, false)
            contentProgress.setIndicatorColor(ContextCompat.getColor(context, item.channel.color))
            copyCaption.setOnClickListener { copyText(context, item.caption) }
            root.setOnClickListener { onClick(item.id) }
        }
    }
    private fun contextDimension(context: android.content.Context, id: Int) = context.resources.getDimensionPixelSize(id)
    private object Diff : DiffUtil.ItemCallback<PreviewContent>() {
        override fun areItemsTheSame(oldItem: PreviewContent, newItem: PreviewContent) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: PreviewContent, newItem: PreviewContent) = oldItem == newItem
    }
}
