package com.jimin.creatorflow.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.jimin.creatorflow.ui.common.markHeadings

/** Single scrolling section, composed with real list adapters through ConcatAdapter. */
class SingleBindingAdapter<B : ViewBinding>(
    private val inflate: (LayoutInflater, ViewGroup?, Boolean) -> B,
) : RecyclerView.Adapter<SingleBindingAdapter.Holder<B>>() {
    class Holder<B : ViewBinding>(val binding: B) : RecyclerView.ViewHolder(binding.root)
    private var bind: (B) -> Unit = {}
    init { setHasStableIds(true) }
    fun render(block: (B) -> Unit) { bind = block; notifyItemChanged(0) }
    override fun getItemId(position: Int) = 0L
    override fun getItemCount() = 1
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(inflate(LayoutInflater.from(parent.context), parent, false).also { markHeadings(it.root) })
    override fun onBindViewHolder(holder: Holder<B>, position: Int) = bind(holder.binding)
}
