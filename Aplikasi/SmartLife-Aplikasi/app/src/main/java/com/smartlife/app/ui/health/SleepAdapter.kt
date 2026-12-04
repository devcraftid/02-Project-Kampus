package com.smartlife.app.ui.health

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartlife.app.data.model.SleepLog

class SleepAdapter : ListAdapter<SleepLog, SleepAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvType: TextView = view.findViewById(android.R.id.text1)
        val tvDetails: TextView = view.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.tvType.text = "Tidur: ${item.sleepTime} - ${item.wakeTime} (${item.date})"
        val hours = item.totalSleepMinutes / 60
        val mins = item.totalSleepMinutes % 60
        holder.tvDetails.text = "Durasi: ${hours}j ${mins}m | Kualitas: ${item.quality}"
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<SleepLog>() {
            override fun areItemsTheSame(oldItem: SleepLog, newItem: SleepLog): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: SleepLog, newItem: SleepLog): Boolean = oldItem == newItem
        }
    }
}
