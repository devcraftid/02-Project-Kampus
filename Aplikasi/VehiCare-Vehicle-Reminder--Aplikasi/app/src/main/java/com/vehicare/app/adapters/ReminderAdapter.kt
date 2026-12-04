package com.vehicare.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vehicare.app.R
import com.vehicare.app.models.Reminder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReminderAdapter(
    private val onItemClick: (Reminder) -> Unit,
    private val onItemLongClick: (Reminder) -> Unit
) : ListAdapter<Reminder, ReminderAdapter.ReminderViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_reminder, parent, false)
        return ReminderViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        val reminder = getItem(position)
        holder.bind(reminder)
        holder.itemView.setOnClickListener {
            onItemClick(reminder)
        }
        holder.itemView.setOnLongClickListener {
            onItemLongClick(reminder)
            true
        }
    }

    class ReminderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvJudul: TextView = itemView.findViewById(R.id.tvJudul)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        private val tvDeskripsi: TextView = itemView.findViewById(R.id.tvDeskripsi)
        private val tvTanggal: TextView = itemView.findViewById(R.id.tvTanggal)

        fun bind(reminder: Reminder) {
            tvJudul.text = reminder.judul
            tvDeskripsi.text = reminder.deskripsi
            tvStatus.text = reminder.status

            val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
            val dateStr = sdf.format(Date(reminder.tanggalJatuhTempo))
            tvTanggal.text = "Jatuh tempo: $dateStr"
            
            // Set warna status berdasarkan teks status
            when (reminder.status) {
                "Selesai" -> tvStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                "Terlambat" -> tvStatus.setTextColor(android.graphics.Color.parseColor("#F44336"))
                "Hari Ini" -> tvStatus.setTextColor(android.graphics.Color.parseColor("#FF9800"))
                else -> tvStatus.setTextColor(android.graphics.Color.parseColor("#2196F3"))
            }
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<Reminder>() {
            override fun areItemsTheSame(oldItem: Reminder, newItem: Reminder): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: Reminder, newItem: Reminder): Boolean {
                return oldItem == newItem
            }
        }
    }
}
