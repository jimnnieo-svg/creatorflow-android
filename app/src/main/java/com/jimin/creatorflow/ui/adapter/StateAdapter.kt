package com.jimin.creatorflow.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.ViewStateBinding
import com.jimin.creatorflow.ui.preview.PreviewMode

data class StateSpec(val title: Int, val body: Int, val action: Int = R.string.retry, val loading: Boolean = false, val onAction: (() -> Unit)? = null)
class StateAdapter(private val compact: Boolean = false) : RecyclerView.Adapter<StateAdapter.Holder>() {
    class Holder(val binding: ViewStateBinding) : RecyclerView.ViewHolder(binding.root)
    private var state: StateSpec? = null
    init { setHasStableIds(true) }
    fun render(value: StateSpec?) {
        val previous = state
        state = value
        when {
            previous == null && value != null -> notifyItemInserted(0)
            previous != null && value == null -> notifyItemRemoved(0)
            value != null -> notifyItemChanged(0)
        }
    }
    override fun getItemId(position: Int) = 0L
    override fun getItemCount() = if (state == null) 0 else 1
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ViewStateBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        if (compact) {
            val padding = parent.resources.getDimensionPixelSize(R.dimen.space_12)
            binding.root.setPadding(padding, padding, padding, padding)
            (binding.stateTitle.layoutParams as ViewGroup.MarginLayoutParams).topMargin = 0
            binding.stateTitle.gravity = android.view.Gravity.START
            binding.stateBody.gravity = android.view.Gravity.START
        }
        return Holder(binding)
    }
    override fun onBindViewHolder(holder: Holder, position: Int) {
        val spec = requireNotNull(state)
        with(holder.binding) {
            stateTitle.setText(spec.title)
            stateBody.setText(spec.body)
            progress.isVisible = spec.loading
            progress.contentDescription = root.context.getString(R.string.loading_title)
            stateAction.isVisible = spec.onAction != null
            stateAction.setText(spec.action)
            stateAction.setOnClickListener { spec.onAction?.invoke() }
        }
    }
}
fun previewModeState(mode: PreviewMode, retry: () -> Unit): StateSpec? = when (mode) {
    PreviewMode.LOADING -> StateSpec(R.string.loading_title, R.string.loading_body, loading = true)
    PreviewMode.ERROR -> StateSpec(R.string.error_title, R.string.error_body, onAction = retry)
    else -> null
}
