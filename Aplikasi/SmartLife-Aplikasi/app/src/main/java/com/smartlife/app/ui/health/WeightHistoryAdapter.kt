package com.smartlife.app.ui.health

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartlife.app.R
import com.smartlife.app.data.model.WeightHistory

class WeightHistoryAdapter : ListAdapter<WeightHistory, WeightHistoryAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView = view.findViewById(android.R.id.text1)
        val tvWeight: TextView = view.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.tvDate.text = item.date
        holder.tvWeight.text = "${item.weightKg} kg (BMI: ${String.format("%.1f", item.bmi)})"
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<WeightHistory>() {
            override fun areItemsTheSame(oldItem: WeightHistory, newItem: WeightHistory): Boolean {
                return oldItem.id == newItem.id
            }
            override fun areContentsTheSame(oldItem: WeightHistory, newItem: WeightHistory): Boolean {
                return oldItem == newItem
            }
        }
    }
}
