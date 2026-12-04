package com.smartlife.app.ui.health

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartlife.app.data.model.MenstrualLog

class MenstrualAdapter : ListAdapter<MenstrualLog, MenstrualAdapter.ViewHolder>(DiffCallback) {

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
        if (item.isPregnancy) {
            holder.tvDate.text = "Kehamilan: Mulai ${item.startDate}"
            holder.tvDetails.text = "Usia Kehamilan: ${item.pregnancyWeek} Minggu"
        } else {
            val end = if (item.endDate.isNotEmpty()) " - ${item.endDate}" else ""
            holder.tvDate.text = "Menstruasi: ${item.startDate}$end"
            holder.tvDetails.text = "Aliran: ${item.flowIntensity} | Gejala: ${item.symptoms}"
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<MenstrualLog>() {
            override fun areItemsTheSame(oldItem: MenstrualLog, newItem: MenstrualLog): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: MenstrualLog, newItem: MenstrualLog): Boolean = oldItem == newItem
        }
    }
}
