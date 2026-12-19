package com.jimin.creatorflow.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.ItemHomeTimelineBinding
import com.jimin.creatorflow.ui.common.*
import com.jimin.creatorflow.ui.preview.*
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

class HomeTimelineAdapter(private val onClick: (Long) -> Unit) : ListAdapter<PreviewContent, HomeTimelineAdapter.Holder>(Diff) {
    init {
        setHasStableIds(true)
        stateRestorationPolicy = StateRestorationPolicy.PREVENT_WHEN_EMPTY
    }
    override fun getItemId(position: Int) = getItem(position).id
    class Holder(val binding: ItemHomeTimelineBinding) : RecyclerView.ViewHolder(binding.root)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(ItemHomeTimelineBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: Holder, position: Int) = with(holder.binding) {
        val item = getItem(position)
        val context = root.context
        val late = PublishingRules.overdue(item, ZonedDateTime.now())
        time.text = PublishingRules.displayedDateTime(item)?.format(DateTimeFormatter.ofPattern("HH:mm"))
        time.setTextColor(ContextCompat.getColor(context, if (late) R.color.cf_overdue else R.color.cf_text_muted))
        statusDot.backgroundTintList = android.content.res.ColorStateList.valueOf(ContextCompat.getColor(context, if (late) R.color.cf_overdue else R.color.cf_secondary))
        channel.text = context.getString(R.string.content_meta, context.getString(item.channel.label), context.getString(item.type.label))
        title.text = item.title
        thumbnail.loadMedia(item.media.firstOrNull { it.isThumbnail } ?: item.primaryMedia)
        val inset = if (item.primaryMedia == null) (18 * context.resources.displayMetrics.density).toInt() else 0
        thumbnail.setPadding(inset, inset, inset, inset)
        status.text = context.getString(if (late) R.string.status_overdue else item.status.label)
        status.setTextColor(ContextCompat.getColor(context, if (late) R.color.cf_overdue else R.color.cf_secondary))
        progress.text = context.progressLabel(item)
        root.setOnClickListener { onClick(item.id) }
        prepareAction.contentDescription = context.getString(if (late) R.string.home_open_overdue else R.string.home_open_prepare_for, item.title)
        prepareAction.setOnClickListener { onClick(item.id) }
    }
    private object Diff : DiffUtil.ItemCallback<PreviewContent>() {
        override fun areItemsTheSame(a: PreviewContent, b: PreviewContent) = a.id == b.id
        override fun areContentsTheSame(a: PreviewContent, b: PreviewContent) = a == b
    }
}
