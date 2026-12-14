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
import com.jimin.creatorflow.ui.preview.PreviewStatus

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
            val context = root.context
            channelIcon.setImageResource(item.channel.icon)
            channelIcon.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, item.channel.color))
            typeLabel.text = context.getString(R.string.content_meta, context.getString(item.channel.label), context.getString(item.type.label))
            contentTitle.text = item.title
            statusBadge.renderStatus(item)
            val date = context.dateLabel(item.targetDate)
            targetDate.text = if (item.status == PreviewStatus.PUBLISHED) date
                else context.getString(R.string.date_deadline, date, context.deadlineLabel(item.targetDate))
            progressLabel.text = context.progressLabel(item)
            contentProgress.setProgressCompat(item.progress, false)
            contentProgress.setIndicatorColor(ContextCompat.getColor(context, if (item.status == PreviewStatus.PUBLISHED) R.color.cf_published else R.color.cf_primary))
            root.setOnClickListener { onClick(item.id) }
        }
    }
    private object Diff : DiffUtil.ItemCallback<PreviewContent>() {
        override fun areItemsTheSame(oldItem: PreviewContent, newItem: PreviewContent) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: PreviewContent, newItem: PreviewContent) = oldItem == newItem
    }
}
