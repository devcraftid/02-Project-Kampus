package com.smartlife.app.ui.health

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartlife.app.data.model.HealthCheckLog

class HealthCheckAdapter : ListAdapter<HealthCheckLog, HealthCheckAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView = view.findViewById(android.R.id.text1)
        val tvDetails: TextView = view.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.tvDate.text = "Pemeriksaan: ${item.date}"
        holder.tvDetails.text = "Tensi: ${item.bloodPressureSystolic}/${item.bloodPressureDiastolic} | Gula: ${item.bloodSugar} | Nadi: ${item.heartRate}\nSuhu: ${item.temperature}C | O2: ${item.oxygenSaturation}%"
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<HealthCheckLog>() {
            override fun areItemsTheSame(oldItem: HealthCheckLog, newItem: HealthCheckLog): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: HealthCheckLog, newItem: HealthCheckLog): Boolean = oldItem == newItem
        }
    }
}
