package com.smartlife.app.ui.reminder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartlife.app.data.model.Reminder
import com.smartlife.app.databinding.ItemReminderBinding
import com.smartlife.app.util.toRelativeDate

class ReminderAdapter(
    private val onEdit: (Reminder) -> Unit,
    private val onDelete: (Reminder) -> Unit
) : ListAdapter<Reminder, ReminderAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val binding: ItemReminderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(reminder: Reminder) {
            binding.tvTitle.text = reminder.title
            binding.tvType.text = reminder.type
            binding.tvDateTime.text = reminder.dateTime?.toRelativeDate() ?: "Tidak ada waktu"
            binding.tvDescription.text = reminder.description.ifEmpty { reminder.type }
            binding.btnEdit.setOnClickListener { onEdit(reminder) }
            binding.btnDelete.setOnClickListener { onDelete(reminder) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemReminderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Reminder>() {
            override fun areItemsTheSame(old: Reminder, new: Reminder) = old.id == new.id
            override fun areContentsTheSame(old: Reminder, new: Reminder) = old == new
        }
    }
}
