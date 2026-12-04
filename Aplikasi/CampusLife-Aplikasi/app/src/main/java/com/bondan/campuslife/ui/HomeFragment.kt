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
import com.bondan.campuslife.databinding.FragmentHomeBinding
import com.bondan.campuslife.ui.adapter.ReminderAdapter
import com.bondan.campuslife.ui.viewmodel.ReminderViewModel
import com.bondan.campuslife.ui.viewmodel.ReminderViewModelFactory
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReminderViewModel by viewModels {
        ReminderViewModelFactory((requireActivity().application as CampusLifeApplication).repository)
    }

    private lateinit var adapter: ReminderAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupRecyclerView()
        observeData()

        binding.fabAdd.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_addEditReminderFragment)
        }
    }

    private fun setupUI() {
        val sdf = SimpleDateFormat("EEEE, dd MMM yyyy", Locale("id", "ID"))
        binding.tvDate.text = sdf.format(Date())
    }

    private fun setupRecyclerView() {
        adapter = ReminderAdapter(
            onClick = { reminder ->
                val bundle = Bundle().apply { putInt("reminderId", reminder.id) }
                findNavController().navigate(R.id.action_homeFragment_to_addEditReminderFragment, bundle)
            },
            onStatusChanged = { reminder ->
                viewModel.toggleReminderStatus(reminder)
            }
        )
        binding.rvUpcoming.layoutManager = LinearLayoutManager(requireContext())
        binding.rvUpcoming.adapter = adapter
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allReminders.collect { reminders ->
                    val activeCount = reminders.count { !it.status }
                    val completedCount = reminders.count { it.status }
                    
                    binding.tvActiveCount.text = activeCount.toString()
                    binding.tvCompletedCount.text = completedCount.toString()

                    val upcoming = reminders.filter { !it.status }.take(5)
                    adapter.submitList(upcoming)

                    if (reminders.isEmpty()) {
                        binding.layoutEmpty.visibility = View.VISIBLE
                        binding.rvUpcoming.visibility = View.GONE
                    } else {
                        binding.layoutEmpty.visibility = View.GONE
                        binding.rvUpcoming.visibility = View.VISIBLE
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
