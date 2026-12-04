package com.smartlife.app.ui.calendar

import androidx.lifecycle.*
import com.smartlife.app.data.repository.ActivityRepository
import com.smartlife.app.data.repository.ReminderRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class CalendarEvent(val title: String, val type: String, val time: String)

class CalendarViewModel : ViewModel() {
    private val activityRepo = ActivityRepository()
    private val reminderRepo = ReminderRepository()

    private val _events = MutableLiveData<List<CalendarEvent>>()
    val events: LiveData<List<CalendarEvent>> = _events

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _holidayDots = MutableLiveData<List<String>>()
    val holidayDots: LiveData<List<String>> = _holidayDots

    private var cachedHolidays = mutableListOf<CalendarEvent>()

    init {
        loadHolidays()
    }

    // ---- Hardcoded Indonesian national holidays 2025 as guaranteed fallback ----
    private fun getHardcodedHolidays2025(): List<CalendarEvent> {
        return listOf(
            CalendarEvent("Tahun Baru Masehi", "Hari Libur Nasional", "2025-01-01"),
            CalendarEvent("Isra Miraj Nabi Muhammad SAW", "Hari Libur Nasional", "2025-01-27"),
            CalendarEvent("Tahun Baru Imlek", "Hari Libur Nasional", "2025-01-29"),
            CalendarEvent("Hari Raya Nyepi (Tahun Baru Saka)", "Hari Libur Nasional", "2025-03-29"),
            CalendarEvent("Wafat Isa Al Masih", "Hari Libur Nasional", "2025-04-18"),
            CalendarEvent("Hari Raya Idul Fitri", "Hari Libur Nasional", "2025-03-31"),
            CalendarEvent("Hari Raya Idul Fitri", "Hari Libur Nasional", "2025-04-01"),
            CalendarEvent("Hari Buruh Internasional", "Hari Libur Nasional", "2025-05-01"),
            CalendarEvent("Hari Raya Waisak", "Hari Libur Nasional", "2025-05-12"),
            CalendarEvent("Kenaikan Isa Al Masih", "Hari Libur Nasional", "2025-05-29"),
            CalendarEvent("Hari Raya Idul Adha", "Hari Libur Nasional", "2025-06-06"),
            CalendarEvent("Tahun Baru Islam (1 Muharram)", "Hari Libur Nasional", "2025-06-27"),
            CalendarEvent("Hari Kemerdekaan Republik Indonesia", "Hari Libur Nasional", "2025-08-17"),
            CalendarEvent("Maulid Nabi Muhammad SAW", "Hari Libur Nasional", "2025-09-05"),
            CalendarEvent("Hari Raya Natal", "Hari Libur Nasional", "2025-12-25"),
            CalendarEvent("Hari Raya Natal", "Hari Libur Nasional", "2025-12-26"),
            // 2026
            CalendarEvent("Tahun Baru Masehi", "Hari Libur Nasional", "2026-01-01"),
            CalendarEvent("Isra Miraj Nabi Muhammad SAW", "Hari Libur Nasional", "2026-01-16"),
            CalendarEvent("Tahun Baru Imlek", "Hari Libur Nasional", "2026-02-17"),
            CalendarEvent("Hari Raya Idul Fitri", "Hari Libur Nasional", "2026-03-20"),
            CalendarEvent("Hari Raya Idul Fitri", "Hari Libur Nasional", "2026-03-21"),
            CalendarEvent("Hari Raya Nyepi (Tahun Baru Saka)", "Hari Libur Nasional", "2026-03-19"),
            CalendarEvent("Wafat Isa Al Masih", "Hari Libur Nasional", "2026-04-03"),
            CalendarEvent("Hari Buruh Internasional", "Hari Libur Nasional", "2026-05-01"),
            CalendarEvent("Kenaikan Isa Al Masih", "Hari Libur Nasional", "2026-05-14"),
            CalendarEvent("Hari Raya Waisak", "Hari Libur Nasional", "2026-06-01"),
            CalendarEvent("Hari Raya Idul Adha", "Hari Libur Nasional", "2026-05-27"),
            CalendarEvent("Tahun Baru Islam (1 Muharram)", "Hari Libur Nasional", "2026-06-16"),
            CalendarEvent("Hari Kemerdekaan Republik Indonesia", "Hari Libur Nasional", "2026-08-17"),
            CalendarEvent("Maulid Nabi Muhammad SAW", "Hari Libur Nasional", "2026-08-25"),
            CalendarEvent("Hari Raya Natal", "Hari Libur Nasional", "2026-12-25")
        )
    }

    private fun loadHolidays() {
        // Load hardcoded data immediately so calendar shows red dates right away
        val hardcoded = getHardcodedHolidays2025()
        cachedHolidays.addAll(hardcoded)
        _holidayDots.postValue(hardcoded.map { it.time })

        // Try to update from API in background
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val year = Calendar.getInstance().get(Calendar.YEAR)
                val url = URL("https://api-harilibur.vercel.app/api?year=$year")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 5000
                connection.readTimeout = 5000

                if (connection.responseCode == 200) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val jsonArray = JSONArray(response)

                    val holidayList = mutableListOf<CalendarEvent>()
                    val dotList = mutableListOf<String>()
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val isNational = obj.optBoolean("is_national_holiday", false)
                        if (isNational) {
                            val dateStr = obj.getString("holiday_date")
                            val name = obj.getString("holiday_name")
                            holidayList.add(CalendarEvent(name, "Hari Libur Nasional", dateStr))
                            dotList.add(dateStr)
                        }
                    }
                    // Replace with API data if we got something
                    if (holidayList.isNotEmpty()) {
                        cachedHolidays.clear()
                        cachedHolidays.addAll(holidayList)
                        _holidayDots.postValue(dotList)
                    }
                }
            } catch (e: Exception) {
                // Keep hardcoded holidays already loaded
            }
        }
    }

    fun loadEventsForDate(year: Int, month: Int, day: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val events = mutableListOf<CalendarEvent>()

                // Activities with deadline on this date
                try {
                    val activities = activityRepo.getAllActivities()
                    activities.filter { activity ->
                        activity.deadline?.let { ts ->
                            val cal = Calendar.getInstance().apply { time = ts.toDate() }
                            cal.get(Calendar.YEAR) == year &&
                                cal.get(Calendar.MONTH) + 1 == month &&
                                cal.get(Calendar.DAY_OF_MONTH) == day
                        } == true
                    }.forEach {
                        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
                        val time = it.deadline?.let { ts -> sdf.format(ts.toDate()) } ?: ""
                        events.add(CalendarEvent(it.title, "📋 Aktivitas • ${it.category}", time))
                    }
                } catch (_: Exception) {}

                // Reminders on this date
                try {
                    val reminders = reminderRepo.getAllReminders()
                    reminders.filter { reminder ->
                        reminder.dateTime?.let { ts ->
                            val cal = Calendar.getInstance().apply { time = ts.toDate() }
                            cal.get(Calendar.YEAR) == year &&
                                cal.get(Calendar.MONTH) + 1 == month &&
                                cal.get(Calendar.DAY_OF_MONTH) == day
                        } == true
                    }.forEach {
                        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
                        val time = it.dateTime?.let { ts -> sdf.format(ts.toDate()) } ?: ""
                        events.add(CalendarEvent(it.title, "⏰ Reminder • ${it.type}", time))
                    }
                } catch (_: Exception) {}

                // Check if this date is a holiday
                val targetDateStr = String.format("%04d-%02d-%02d", year, month, day)
                cachedHolidays.filter { it.time == targetDateStr }.forEach { holiday ->
                    // Insert holiday at beginning so it shows at top
                    events.add(0, CalendarEvent(holiday.title, holiday.type, ""))
                }

                _events.value = events
            } catch (_: Exception) {
                _events.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
}
