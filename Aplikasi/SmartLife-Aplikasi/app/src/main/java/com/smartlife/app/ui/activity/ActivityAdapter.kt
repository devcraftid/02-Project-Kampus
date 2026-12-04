package com.smartlife.app.ui.activity

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartlife.app.data.model.Activity
import com.smartlife.app.databinding.ItemActivityBinding
import com.smartlife.app.util.getPriorityColorRes
import com.smartlife.app.util.getCategoryIcon
import com.smartlife.app.util.toFormattedDateTime

class ActivityAdapter(
    private val onEdit: (Activity) -> Unit,
    private val onDelete: (Activity) -> Unit,
    private val onStatusChange: ((Activity, Boolean) -> Unit)? = null
) : ListAdapter<Activity, ActivityAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val binding: ItemActivityBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(activity: Activity) {
            binding.tvTitle.text = activity.title
            binding.tvCategory.text = "${getCategoryIcon(activity.category)} ${activity.category}"
            binding.tvStatus.text = activity.status
            binding.tvPriority.text = activity.priority
            binding.tvDeadline.text = activity.deadline?.toFormattedDateTime() ?: "Tidak ada deadline"

            val priorityColor = binding.root.context.getColor(getPriorityColorRes(activity.priority))
            binding.viewPriorityBar.setBackgroundColor(priorityColor)

            val statusBg = when (activity.status) {
                "Selesai" -> com.smartlife.app.R.drawable.bg_chip_income
                "Sedang Berjalan" -> com.smartlife.app.R.drawable.bg_circle_primary
                else -> com.smartlife.app.R.drawable.bg_chip_expense
            }
            binding.tvStatus.setBackgroundResource(statusBg)

            // Setup CheckBox
            binding.cbComplete.setOnCheckedChangeListener(null)
            binding.cbComplete.isChecked = activity.status == "Selesai"
            binding.cbComplete.setOnCheckedChangeListener { _, isChecked ->
                onStatusChange?.invoke(activity, isChecked)
            }

            // Hide old inline buttons - use long press instead
            binding.btnEdit.visibility = View.GONE
            binding.btnDelete.visibility = View.GONE

            // Single tap = quick edit
            binding.root.setOnClickListener { onEdit(activity) }

            // Long press = popup menu
            binding.root.setOnLongClickListener { anchor ->
                showPopup(anchor, activity)
                true
            }
        }

        private fun showPopup(anchor: View, activity: Activity) {
            PopupMenu(anchor.context, anchor).apply {
                menu.add(0, 1, 0, "✏️ Edit")
                menu.add(0, 2, 1, "🗑️ Hapus")
                setOnMenuItemClickListener {
                    when (it.itemId) {
                        1 -> onEdit(activity)
                        2 -> onDelete(activity)
                    }
                    true
                }
                show()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemActivityBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Activity>() {
            override fun areItemsTheSame(old: Activity, new: Activity) = old.id == new.id
            override fun areContentsTheSame(old: Activity, new: Activity) = old == new
        }
    }
}
