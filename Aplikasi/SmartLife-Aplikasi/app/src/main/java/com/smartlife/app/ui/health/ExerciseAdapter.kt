package com.smartlife.app.ui.health

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartlife.app.data.model.ExerciseLog

class ExerciseAdapter : ListAdapter<ExerciseLog, ExerciseAdapter.ViewHolder>(DiffCallback) {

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
        holder.tvType.text = "${item.type} (${item.date})"
        holder.tvDetails.text = "${item.durationMinutes} mnt | ${item.caloriesBurned} kkal ${if (item.notes.isNotEmpty()) " - ${item.notes}" else ""}"
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<ExerciseLog>() {
            override fun areItemsTheSame(oldItem: ExerciseLog, newItem: ExerciseLog): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: ExerciseLog, newItem: ExerciseLog): Boolean = oldItem == newItem
        }
    }
}
