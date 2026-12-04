package com.smartlife.app.ui.dashboard

// Force recompile to update ViewBinding signature
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.smartlife.app.R
import com.smartlife.app.databinding.FragmentDashboardBinding
import com.smartlife.app.util.gone
import com.smartlife.app.util.toRupiah
import com.smartlife.app.util.toRelativeDate
import com.smartlife.app.util.minutesUntil
import com.smartlife.app.util.visible
import com.smartlife.app.util.toast
import java.text.SimpleDateFormat
import java.util.*

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var activityAdapter: DashboardActivityAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        observeViewModel()
        // News
        val newsAdapter = DashboardNewsAdapter { article ->
            val bundle = android.os.Bundle().apply {
                putString("url", article.url)
            }
            // findNavController().navigate(R.id.action_dashboard_to_newsDetail, bundle)
            // Or just open browser
            try {
                startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(article.url)))
            } catch (e: Exception) {
                requireContext().toast("Tidak ada browser terpasang")
            }
        }
        binding.rvDashboardNews.adapter = newsAdapter

        viewModel.topNews.observe(viewLifecycleOwner) { newsList ->
            newsAdapter.submitList(newsList)
        }
        
        binding.tvSeeAllNews.setOnClickListener {
            findNavController().navigate(R.id.newsFragment)
        }

        viewModel.weatherData.observe(viewLifecycleOwner) { data ->
            if (data?.currentWeather != null) {
                binding.tvWeatherTemp.text = "${data.currentWeather.temperature}°C"
                binding.cardWeatherSummary.setOnClickListener {
                    findNavController().navigate(R.id.weatherFragment)
                }
            } else {
                binding.tvWeatherTemp.text = "--°C"
            }
        }

        viewModel.weatherDesc.observe(viewLifecycleOwner) { desc ->
            binding.tvWeatherDesc.text = desc
        }

        binding.fabAdd.setOnClickListener {
            // Implement add feature, for now navigate to add task maybe or show bottom sheet
        }
        
        binding.fabAi.setOnClickListener {
            findNavController().navigate(R.id.aiAssistantFragment)
        }

        viewModel.loadDashboardData()
    }

    private fun setupUI() {
        // Date header
        val sdf = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID"))
        binding.tvDate.text = sdf.format(Date())

        // RecyclerView for today's activities
        activityAdapter = DashboardActivityAdapter { activity, isDone ->
            viewModel.updateActivityStatus(activity.id, isDone)
        }
        binding.rvTodayActivities.adapter = activityAdapter

        // FAB
        binding.fabAdd.setOnClickListener {
            findNavController().navigate(R.id.activityManagerFragment)
        }

        // See all links
        binding.tvSeeAllActivities.setOnClickListener {
            findNavController().navigate(R.id.activityManagerFragment)
        }
        binding.tvSeeAllHabits.setOnClickListener {
            findNavController().navigate(R.id.habitTrackerFragment)
        }

    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            if (isLoading) binding.progressBar.visible() else binding.progressBar.gone()
        }

        viewModel.userName.observe(viewLifecycleOwner) { name ->
            binding.tvGreeting.text = "Halo, $name!"
        }

        viewModel.totalBalance.observe(viewLifecycleOwner) { balance ->
            binding.tvTotalBalance.text = balance.toRupiah()
        }

        viewModel.monthlyIncome.observe(viewLifecycleOwner) { income ->
            binding.tvMonthlyIncome.text = income.toRupiah()
        }

        viewModel.monthlyExpense.observe(viewLifecycleOwner) { expense ->
            binding.tvMonthlyExpense.text = expense.toRupiah()
        }

        viewModel.nextReminder.observe(viewLifecycleOwner) { reminder ->
            if (reminder != null) {
                binding.cardReminder.visible()
                binding.tvReminderTitle.text = reminder.title
                binding.tvReminderDesc.text = reminder.description.ifEmpty { reminder.type }
                val mins = reminder.dateTime?.minutesUntil() ?: 0
                binding.tvReminderCountdown.text = when {
                    mins <= 0 -> "Sekarang"
                    mins < 60 -> "Dalam $mins menit"
                    else -> "Dalam ${mins / 60} jam"
                }
            } else {
                binding.cardReminder.gone()
            }
        }

        viewModel.todayActivities.observe(viewLifecycleOwner) { activities ->
            val count = activities.size
            binding.tvActivityCount.text = "$count Tugas Belum Selesai"
            if (activities.isEmpty()) {
                binding.tvNoActivities.text = "Semua tugas sudah selesai! 🎉"
                binding.tvNoActivities.visible()
                binding.rvTodayActivities.gone()
            } else {
                binding.tvNoActivities.gone()
                binding.rvTodayActivities.visible()
                activityAdapter.submitList(activities.take(3))
            }
        }

        viewModel.habits.observe(viewLifecycleOwner) { habits ->
            updateHabitsUI(habits, viewModel.todayLogs.value ?: emptyList())
        }
        
        viewModel.todayLogs.observe(viewLifecycleOwner) { logs ->
            updateHabitsUI(viewModel.habits.value ?: emptyList(), logs)
        }
    }

    private fun updateHabitsUI(habits: List<com.smartlife.app.data.model.Habit>, logs: List<com.smartlife.app.data.model.HabitLog>) {
        if (habits.isEmpty()) {
            binding.tvNoHabits.visible()
            binding.llHabitProgress.gone()
        } else {
            binding.tvNoHabits.gone()
            binding.llHabitProgress.visible()
            setupHabitProgress(habits.take(3), logs)
        }
    }

    private fun setupHabitProgress(
        habits: List<com.smartlife.app.data.model.Habit>,
        logs: List<com.smartlife.app.data.model.HabitLog>
    ) {
        binding.llHabitProgress.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())
        habits.forEach { habit ->
            val log = logs.find { it.habitId == habit.id }
            val progress = if (habit.targetPerDay > 0) {
                ((log?.count ?: 0).toFloat() / habit.targetPerDay * 100).toInt().coerceIn(0, 100)
            } else 0

            val itemView = inflater.inflate(R.layout.item_habit_progress, binding.llHabitProgress, false)
            itemView.findViewById<android.widget.TextView>(R.id.tv_habit_name).text = habit.name
            itemView.findViewById<android.widget.TextView>(R.id.tv_habit_percent).text = "$progress%"
            val progressBar = itemView.findViewById<android.widget.ProgressBar>(R.id.progress_habit)
            progressBar.progress = progress
            binding.llHabitProgress.addView(itemView)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
