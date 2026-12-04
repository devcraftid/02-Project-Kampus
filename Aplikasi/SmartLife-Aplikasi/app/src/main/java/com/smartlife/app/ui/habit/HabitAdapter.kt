package com.smartlife.app.ui.habit

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartlife.app.data.model.Habit
import com.smartlife.app.data.model.HabitLog
import com.smartlife.app.databinding.ItemHabitBinding
import com.smartlife.app.util.getCategoryIcon

class HabitAdapter(
    private val onIncrement: (Habit, Int) -> Unit,
    private val onEdit: (Habit) -> Unit,
    private val onDelete: (Habit) -> Unit
) : ListAdapter<Habit, HabitAdapter.ViewHolder>(DIFF) {

    private var logs: List<HabitLog> = emptyList()

    fun setLogs(newLogs: List<HabitLog>) { logs = newLogs; notifyDataSetChanged() }

    inner class ViewHolder(private val binding: ItemHabitBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(habit: Habit) {
            val log = logs.find { it.habitId == habit.id }
            val count = log?.count ?: 0
            val progress = if (habit.targetPerDay > 0)
                (count.toFloat() / habit.targetPerDay * 100).toInt().coerceIn(0, 100) else 0

            binding.tvHabitName.text = "${getCategoryIcon(habit.type)} ${habit.name}"
            binding.tvProgress.text = "$count / ${habit.targetPerDay} ${habit.unit}"
            binding.tvPercent.text = "$progress%"
            binding.progressBar.progress = progress
            binding.btnIncrement.setOnClickListener { onIncrement(habit, count + 1) }

            // Hide old inline edit/delete buttons - use long press instead
            binding.btnEdit.visibility = View.GONE
            binding.btnDelete.visibility = View.GONE

            // Long press = popup menu
            binding.root.setOnLongClickListener { anchor ->
                PopupMenu(anchor.context, anchor).apply {
                    menu.add(0, 1, 0, "✏️ Edit")
                    menu.add(0, 2, 1, "🗑️ Hapus")
                    setOnMenuItemClickListener {
                        when (it.itemId) {
                            1 -> onEdit(habit)
                            2 -> onDelete(habit)
                        }
                        true
                    }
                    show()
                }
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHabitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Habit>() {
            override fun areItemsTheSame(old: Habit, new: Habit) = old.id == new.id
            override fun areContentsTheSame(old: Habit, new: Habit) = old == new
        }
    }
}
