package com.smartlife.app.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartlife.app.data.model.Activity
import com.smartlife.app.databinding.ItemActivityDashboardBinding
import com.smartlife.app.util.getCategoryIcon
import com.smartlife.app.util.toFormattedTime

class DashboardActivityAdapter(
    private val onCheckedChange: (Activity, Boolean) -> Unit
) : ListAdapter<Activity, DashboardActivityAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val binding: ItemActivityDashboardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(activity: Activity) {
            binding.tvActivityTitle.text = activity.title
            val icon = getCategoryIcon(activity.category)
            val time = activity.deadline?.toFormattedTime() ?: ""
            binding.tvActivityMeta.text = "$icon ${activity.category}" + if (time.isNotEmpty()) " • $time" else ""

            binding.cbDone.setOnCheckedChangeListener(null)
            binding.cbDone.isChecked = activity.status == "Selesai"
            if (activity.status == "Selesai") {
                binding.tvActivityTitle.alpha = 0.5f
                binding.tvActivityTitle.paintFlags = binding.tvActivityTitle.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                binding.tvActivityTitle.alpha = 1f
                binding.tvActivityTitle.paintFlags = binding.tvActivityTitle.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
            binding.cbDone.setOnCheckedChangeListener { _, isChecked ->
                onCheckedChange(activity, isChecked)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemActivityDashboardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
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
