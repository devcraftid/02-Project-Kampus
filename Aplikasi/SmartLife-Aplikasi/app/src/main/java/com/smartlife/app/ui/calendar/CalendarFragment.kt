package com.smartlife.app.ui.calendar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.applandeo.materialcalendarview.CalendarDay
import com.applandeo.materialcalendarview.listeners.OnCalendarDayClickListener
import com.smartlife.app.R
import com.smartlife.app.databinding.FragmentCalendarBinding
import com.smartlife.app.util.gone
import com.smartlife.app.util.visible

class CalendarFragment : Fragment() {
    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CalendarViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false); return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Use the newer non-deprecated API
        binding.calendarView.setOnCalendarDayClickListener(object : OnCalendarDayClickListener {
            override fun onClick(calendarDay: CalendarDay) {
                val calendar = calendarDay.calendar
                viewModel.loadEventsForDate(
                    calendar.get(java.util.Calendar.YEAR),
                    calendar.get(java.util.Calendar.MONTH) + 1,
                    calendar.get(java.util.Calendar.DAY_OF_MONTH)
                )
            }
        })

        // Set holiday dots - red icons on holiday dates
        viewModel.holidayDots.observe(viewLifecycleOwner) { dotList ->
            val calendarDays = mutableListOf<CalendarDay>()
            dotList.forEach { dateStr ->
                val parts = dateStr.split("-")
                if (parts.size == 3) {
                    val cal = java.util.Calendar.getInstance()
                    cal.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
                    val calDay = CalendarDay(cal)
                    calDay.labelColor = R.color.expense_red  // Red label color
                    calDay.imageResource = R.drawable.ic_holiday_dot
                    calendarDays.add(calDay)
                }
            }
            binding.calendarView.setCalendarDays(calendarDays)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { if (it) binding.progressBar.visible() else binding.progressBar.gone() }
        viewModel.events.observe(viewLifecycleOwner) { events ->
            // Check if selected date has a national holiday
            val holiday = events.firstOrNull { it.type == "Hari Libur Nasional" }
            if (holiday != null) {
                binding.tvEventCount.text = "🔴 ${holiday.title}"
            } else {
                binding.tvEventCount.text = "${events.size} agenda"
            }

            val nonHolidayEvents = events.filter { it.type != "Hari Libur Nasional" }
            if (nonHolidayEvents.isEmpty() && holiday == null) {
                binding.tvEmpty.visible()
                binding.rvEvents.gone()
            } else if (nonHolidayEvents.isEmpty() && holiday != null) {
                binding.tvEmpty.text = "🔴 Hari Libur Nasional: ${holiday.title}"
                binding.tvEmpty.visible()
                binding.rvEvents.gone()
            } else {
                binding.tvEmpty.gone()
                binding.rvEvents.visible()
                binding.rvEvents.adapter = CalendarEventAdapter(events)
            }
        }

        // Load today's events initially
        val now = java.util.Calendar.getInstance()
        viewModel.loadEventsForDate(
            now.get(java.util.Calendar.YEAR),
            now.get(java.util.Calendar.MONTH) + 1,
            now.get(java.util.Calendar.DAY_OF_MONTH)
        )
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
