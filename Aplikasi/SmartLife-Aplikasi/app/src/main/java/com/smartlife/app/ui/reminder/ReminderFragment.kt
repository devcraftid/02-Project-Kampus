package com.smartlife.app.ui.reminder

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.smartlife.app.data.model.Reminder
import com.smartlife.app.databinding.FragmentReminderBinding
import com.smartlife.app.service.ReminderAlarmReceiver
import com.smartlife.app.util.gone
import com.smartlife.app.util.visible

class ReminderFragment : Fragment() {

    private var _binding: FragmentReminderBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ReminderViewModel by viewModels()
    private lateinit var adapter: ReminderAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentReminderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = ReminderAdapter(
            onEdit = { showAddEditSheet(it) },
            onDelete = { showDeleteDialog(it) }
        )
        binding.rvReminders.adapter = adapter
        binding.fabAdd.setOnClickListener { showAddEditSheet(null) }

        viewModel.isLoading.observe(viewLifecycleOwner) { if (it) binding.progressBar.visible() else binding.progressBar.gone() }
        viewModel.reminders.observe(viewLifecycleOwner) { reminders ->
            adapter.submitList(reminders)
            if (reminders.isEmpty()) { binding.tvEmpty.visible(); binding.rvReminders.gone() }
            else { binding.tvEmpty.gone(); binding.rvReminders.visible() }
        }
        viewModel.loadReminders()
    }

    private fun showAddEditSheet(reminder: Reminder?) {
        AddEditReminderBottomSheet(reminder) { saved ->
            if (reminder == null) {
                viewModel.addReminder(saved)
                // Schedule alarm
                saved.dateTime?.let { ts ->
                    ReminderAlarmReceiver.scheduleReminder(
                        requireContext(), saved.id,
                        ts.toDate().time, saved.title, saved.description
                    )
                }
            } else {
                viewModel.updateReminder(saved)
                saved.dateTime?.let { ts ->
                    ReminderAlarmReceiver.scheduleReminder(
                        requireContext(), saved.id,
                        ts.toDate().time, saved.title, saved.description
                    )
                }
            }
        }.show(childFragmentManager, "AddEditReminder")
    }

    private fun showDeleteDialog(reminder: Reminder) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(com.smartlife.app.R.string.confirm_delete))
            .setMessage(getString(com.smartlife.app.R.string.confirm_delete_msg))
            .setPositiveButton(getString(com.smartlife.app.R.string.yes)) { _, _ ->
                ReminderAlarmReceiver.cancelReminder(requireContext(), reminder.id)
                viewModel.deleteReminder(reminder.id)
            }
            .setNegativeButton(getString(com.smartlife.app.R.string.cancel), null)
            .show()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
