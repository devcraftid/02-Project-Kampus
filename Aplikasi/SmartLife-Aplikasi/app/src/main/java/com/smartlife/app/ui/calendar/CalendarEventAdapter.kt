package com.smartlife.app.ui.calendar

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.smartlife.app.databinding.ItemCalendarEventBinding

class CalendarEventAdapter(private val events: List<CalendarEvent>) :
    RecyclerView.Adapter<CalendarEventAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemCalendarEventBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(event: CalendarEvent) {
            binding.tvTitle.text = event.title
            binding.tvType.text = event.type
            // Show special formatting for holidays
            if (event.type == "Hari Libur Nasional") {
                binding.viewTypeIndicator.setBackgroundColor(
                    binding.root.context.getColor(com.smartlife.app.R.color.expense_red)
                )
                binding.tvTime.text = "🔴"
                binding.tvTime.background = null
            } else {
                binding.tvTime.text = event.time
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCalendarEventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(events[position])
    override fun getItemCount() = events.size
}
