package com.jimin.creatorflow.ui.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jimin.creatorflow.R
import com.jimin.creatorflow.databinding.ItemChecklistBinding
import com.jimin.creatorflow.ui.preview.PreviewTask

class ChecklistAdapter(private val onChecked: (Long, Boolean) -> Unit) :
    ListAdapter<PreviewTask, ChecklistAdapter.Holder>(Diff) {
    class Holder(val binding: ItemChecklistBinding) : RecyclerView.ViewHolder(binding.root)
    init {
        setHasStableIds(true)
        stateRestorationPolicy = StateRestorationPolicy.PREVENT_WHEN_EMPTY
    }
    override fun getItemId(position: Int) = getItem(position).id
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemChecklistBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        with(holder.binding.taskCheck) {
            setOnCheckedChangeListener(null)
            text = item.name
            isChecked = item.completed
            paintFlags = if (item.completed) paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                else paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            ViewCompat.setStateDescription(this, context.getString(if (item.completed) R.string.task_completed else R.string.task_pending))
            setOnCheckedChangeListener { _, checked ->
                if (checked != item.completed) {
                    // Render committed Room state; a failed write must not leave a checked-but-unsaved row.
                    isChecked = item.completed
                    onChecked(item.id, checked)
                }
            }
        }
    }
    private object Diff : DiffUtil.ItemCallback<PreviewTask>() {
        override fun areItemsTheSame(oldItem: PreviewTask, newItem: PreviewTask) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: PreviewTask, newItem: PreviewTask) = oldItem == newItem
    }
}
