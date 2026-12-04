package com.smartlife.app.ui.habit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.smartlife.app.data.model.Habit
import com.smartlife.app.databinding.FragmentHabitTrackerBinding
import com.smartlife.app.util.gone
import com.smartlife.app.util.visible

class HabitTrackerFragment : Fragment() {
    private var _binding: FragmentHabitTrackerBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HabitViewModel by viewModels()
    private lateinit var adapter: HabitAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHabitTrackerBinding.inflate(inflater, container, false); return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = HabitAdapter(
            onIncrement = { habit, newCount -> viewModel.logHabit(habit.id, newCount, habit.targetPerDay) },
            onEdit = { showAddEditSheet(it) },
            onDelete = { AlertDialog.Builder(requireContext()).setTitle(getString(com.smartlife.app.R.string.confirm_delete)).setMessage(getString(com.smartlife.app.R.string.confirm_delete_msg)).setPositiveButton(getString(com.smartlife.app.R.string.yes)) { _, _ -> viewModel.deleteHabit(it.id) }.setNegativeButton(getString(com.smartlife.app.R.string.cancel), null).show() }
        )
        binding.rvHabits.adapter = adapter
        binding.fabAdd.setOnClickListener { showAddEditSheet(null) }
        viewModel.isLoading.observe(viewLifecycleOwner) { if (it) binding.progressBar.visible() else binding.progressBar.gone() }
        viewModel.habits.observe(viewLifecycleOwner) { habits ->
            adapter.submitList(habits)
            if (habits.isEmpty()) { binding.tvEmpty.visible(); binding.rvHabits.gone() } else { binding.tvEmpty.gone(); binding.rvHabits.visible() }
        }
        viewModel.todayLogs.observe(viewLifecycleOwner) { logs ->
            adapter.setLogs(logs)
            val completedCount = logs.count { it.completed }
            val totalCount = adapter.itemCount
            binding.tvProgress.text = "$completedCount/$totalCount habit selesai hari ini"
            binding.progressOverall.progress = if (totalCount > 0) (completedCount * 100 / totalCount) else 0
        }
        viewModel.loadHabits()
    }

    private fun showAddEditSheet(habit: Habit?) {
        AddEditHabitBottomSheet(habit) { saved ->
            if (habit == null) viewModel.addHabit(saved) else viewModel.updateHabit(saved)
        }.show(childFragmentManager, "AddEditHabit")
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
