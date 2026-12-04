package com.bondan.campuslife.ui.adapter

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bondan.campuslife.data.local.entity.Reminder
import com.bondan.campuslife.databinding.ItemReminderBinding

class ReminderAdapter(
    private val onClick: (Reminder) -> Unit,
    private val onStatusChanged: (Reminder) -> Unit
) : ListAdapter<Reminder, ReminderAdapter.ReminderViewHolder>(ReminderDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        val binding = ItemReminderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReminderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ReminderViewHolder(private val binding: ItemReminderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(reminder: Reminder) {
            binding.tvJudul.text = reminder.judul
            binding.tvKategori.text = reminder.kategori
            binding.tvWaktu.text = "${reminder.tanggal}, ${reminder.jam}"

            // Prevent infinite loop on checkbox listener
            binding.cbStatus.setOnCheckedChangeListener(null)
            binding.cbStatus.isChecked = reminder.status

            if (reminder.status) {
                binding.tvJudul.paintFlags = binding.tvJudul.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvJudul.alpha = 0.5f
            } else {
                binding.tvJudul.paintFlags = binding.tvJudul.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvJudul.alpha = 1.0f
            }
            
            // Priority colors
            val priorityColor = when (reminder.prioritas) {
                "Tinggi" -> "#EF4444" // Danger
                "Sedang" -> "#F59E0B" // Warning (Amber)
                else -> "#4F46E5" // Primary
            }
            binding.tvKategori.setTextColor(Color.parseColor(priorityColor))
            // binding.tvKategori.background.setTint(Color.parseColor(priorityColor)) // Optional

            binding.root.setOnClickListener {
                onClick(reminder)
            }

            binding.cbStatus.setOnCheckedChangeListener { _, _ ->
                onStatusChanged(reminder)
            }
        }
    }

    class ReminderDiffCallback : DiffUtil.ItemCallback<Reminder>() {
        override fun areItemsTheSame(oldItem: Reminder, newItem: Reminder): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Reminder, newItem: Reminder): Boolean {
            return oldItem == newItem
        }
    }
}
