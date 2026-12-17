package com.jimin.creatorflow.ui.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.widget.TextViewCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.ItemChannelBinding
import com.jimin.creatorflow.ui.preview.PreviewChannel

data class ChannelSummary(val channel: PreviewChannel, val total: Int, val published: Int, val views: Long, val name: String = "", val account: String = "")
class ChannelAdapter(private val onChannel: (PreviewChannel) -> Unit) : ListAdapter<ChannelSummary, ChannelAdapter.Holder>(Diff) {
    class Holder(val binding: ItemChannelBinding) : RecyclerView.ViewHolder(binding.root)
    init { setHasStableIds(true) }
    override fun getItemId(position: Int) = getItem(position).channel.ordinal.toLong()
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemChannelBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            val context = root.context
            channelName.text = item.name.ifBlank { context.getString(item.channel.label) }
            channelName.setCompoundDrawablesRelativeWithIntrinsicBounds(item.channel.icon, 0, 0, 0)
            TextViewCompat.setCompoundDrawableTintList(channelName, ColorStateList.valueOf(ContextCompat.getColor(context, item.channel.color)))
            channelNote.text = context.getString(R.string.channel_real_stats, item.account.ifBlank { context.getString(R.string.channel_manual) }, item.views)
            channelStats.text = context.getString(R.string.channel_card_counts, item.total, item.published)
            root.setOnClickListener { onChannel(item.channel) }
        }
    }
    private object Diff : DiffUtil.ItemCallback<ChannelSummary>() {
        override fun areItemsTheSame(oldItem: ChannelSummary, newItem: ChannelSummary) = oldItem.channel == newItem.channel
        override fun areContentsTheSame(oldItem: ChannelSummary, newItem: ChannelSummary) = oldItem == newItem
    }
}
