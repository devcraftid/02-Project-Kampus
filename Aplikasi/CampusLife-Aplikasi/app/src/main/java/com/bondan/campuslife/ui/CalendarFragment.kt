package com.bondan.campuslife.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bondan.campuslife.CampusLifeApplication
import com.bondan.campuslife.R
import com.bondan.campuslife.databinding.FragmentCalendarBinding
import com.bondan.campuslife.ui.adapter.ReminderAdapter
import com.bondan.campuslife.ui.viewmodel.ReminderViewModel
import com.bondan.campuslife.ui.viewmodel.ReminderViewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReminderViewModel by viewModels {
        ReminderViewModelFactory((requireActivity().application as CampusLifeApplication).repository)
    }

    private lateinit var adapter: ReminderAdapter
    private val selectedDate = MutableStateFlow("")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupRecyclerView()
        observeData()
    }

    private fun setupUI() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        selectedDate.value = sdf.format(binding.calendarView.date)

        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val calendar = Calendar.getInstance()
            calendar.set(year, month, dayOfMonth)
            selectedDate.value = sdf.format(calendar.time)
        }
    }

    private fun setupRecyclerView() {
        adapter = ReminderAdapter(
            onClick = { reminder ->
                val bundle = Bundle().apply { putInt("reminderId", reminder.id) }
                findNavController().navigate(R.id.action_calendarFragment_to_detailReminderFragment, bundle)
            },
            onStatusChanged = { reminder ->
                viewModel.toggleReminderStatus(reminder)
            }
        )
        binding.rvCalendarReminders.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCalendarReminders.adapter = adapter
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(viewModel.allReminders, selectedDate) { reminders, date ->
                    reminders.filter { it.tanggal == date }
                }.collect { result ->
                    adapter.submitList(result)
                    
                    if (result.isEmpty()) {
                        binding.layoutEmpty.visibility = View.VISIBLE
                        binding.rvCalendarReminders.visibility = View.GONE
                    } else {
                        binding.layoutEmpty.visibility = View.GONE
                        binding.rvCalendarReminders.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
