package com.bondan.campuslife.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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
import com.bondan.campuslife.data.local.entity.Reminder
import com.bondan.campuslife.databinding.FragmentReminderListBinding
import com.bondan.campuslife.ui.adapter.ReminderAdapter
import com.bondan.campuslife.ui.viewmodel.ReminderViewModel
import com.bondan.campuslife.ui.viewmodel.ReminderViewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class ReminderListFragment : Fragment() {

    private var _binding: FragmentReminderListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReminderViewModel by viewModels {
        ReminderViewModelFactory((requireActivity().application as CampusLifeApplication).repository)
    }

    private lateinit var adapter: ReminderAdapter
    
    private val searchQuery = MutableStateFlow("")
    private val filterMode = MutableStateFlow(FilterMode.SEMUA)

    enum class FilterMode { SEMUA, PERKULIAHAN, PRIBADI, SELESAI, BELUM_SELESAI }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReminderListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        observeData()
    }

    private fun setupRecyclerView() {
        adapter = ReminderAdapter(
            onClick = { reminder ->
                val bundle = Bundle().apply { putInt("reminderId", reminder.id) }
                findNavController().navigate(R.id.action_reminderListFragment_to_detailReminderFragment, bundle)
            },
            onStatusChanged = { reminder ->
                viewModel.toggleReminderStatus(reminder)
            }
        )
        binding.rvReminders.layoutManager = LinearLayoutManager(requireContext())
        binding.rvReminders.adapter = adapter
    }

    private fun setupListeners() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery.value = s?.toString() ?: ""
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.cgFilter.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isEmpty()) {
                // Prevent unchecking the last item
                group.check(R.id.chip_semua)
                return@setOnCheckedStateChangeListener
            }
            when (checkedIds.first()) {
                R.id.chip_semua -> filterMode.value = FilterMode.SEMUA
                R.id.chip_perkuliahan -> filterMode.value = FilterMode.PERKULIAHAN
                R.id.chip_pribadi -> filterMode.value = FilterMode.PRIBADI
                R.id.chip_selesai -> filterMode.value = FilterMode.SELESAI
                R.id.chip_belum -> filterMode.value = FilterMode.BELUM_SELESAI
            }
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(viewModel.allReminders, searchQuery, filterMode) { reminders, query, filter ->
                    var filtered = reminders

                    // Apply filter
                    filtered = when (filter) {
                        FilterMode.SEMUA -> filtered
                        FilterMode.PERKULIAHAN -> filtered.filter { it.kategori == "Perkuliahan" }
                        FilterMode.PRIBADI -> filtered.filter { it.kategori == "Pribadi" }
                        FilterMode.SELESAI -> filtered.filter { it.status }
                        FilterMode.BELUM_SELESAI -> filtered.filter { !it.status }
                    }

                    // Apply search
                    if (query.isNotBlank()) {
                        filtered = filtered.filter {
                            it.judul.contains(query, ignoreCase = true) ||
                            it.catatan.contains(query, ignoreCase = true)
                        }
                    }
                    filtered
                }.collect { result ->
                    adapter.submitList(result)
                    
                    if (result.isEmpty()) {
                        binding.layoutEmpty.visibility = View.VISIBLE
                        binding.rvReminders.visibility = View.GONE
                    } else {
                        binding.layoutEmpty.visibility = View.GONE
                        binding.rvReminders.visibility = View.VISIBLE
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
