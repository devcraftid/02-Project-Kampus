package com.smartlife.app.ui.activity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.smartlife.app.data.model.Activity
import com.smartlife.app.databinding.FragmentActivityManagerBinding
import com.smartlife.app.util.gone
import com.smartlife.app.util.toast
import com.smartlife.app.util.visible

class ActivityManagerFragment : Fragment() {

    private var _binding: FragmentActivityManagerBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ActivityViewModel by viewModels()
    private lateinit var adapter: ActivityAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentActivityManagerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        setupFilters()
        setupFab()
        observeViewModel()
        viewModel.loadActivities()
    }

    private fun setupRecyclerView() {
        adapter = ActivityAdapter(
            onEdit = { showAddEditSheet(it) },
            onDelete = { showDeleteDialog(it) },
            onStatusChange = { activity, isDone ->
                viewModel.updateActivityStatus(activity.id, isDone)
            }
        )
        binding.rvActivities.adapter = adapter
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) viewModel.applyFilter("all")
                else viewModel.searchActivities(newText)
                return true
            }
        })
    }

    private fun setupFilters() {
        binding.chipAll.setOnClickListener { viewModel.applyFilter("all") }
        binding.chipTodo.setOnClickListener { viewModel.applyFilter("todo") }
        binding.chipDone.setOnClickListener { viewModel.applyFilter("done") }
        binding.chipHigh.setOnClickListener { viewModel.applyFilter("high") }
    }

    private fun setupFab() {
        binding.fabAdd.setOnClickListener { showAddEditSheet(null) }
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            if (isLoading) binding.progressBar.visible() else binding.progressBar.gone()
        }

        viewModel.activities.observe(viewLifecycleOwner) { activities ->
            adapter.submitList(activities)
            if (activities.isEmpty()) {
                binding.tvEmpty.visible()
                binding.rvActivities.gone()
            } else {
                binding.tvEmpty.gone()
                binding.rvActivities.visible()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let { requireContext().toast(it) }
        }
    }

    private fun showAddEditSheet(activity: Activity?) {
        AddEditActivityBottomSheet(activity) { savedActivity ->
            if (activity == null) viewModel.addActivity(savedActivity)
            else viewModel.updateActivity(savedActivity)
        }.show(childFragmentManager, "AddEditActivity")
    }

    private fun showDeleteDialog(activity: Activity) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(com.smartlife.app.R.string.confirm_delete))
            .setMessage(getString(com.smartlife.app.R.string.confirm_delete_msg))
            .setPositiveButton(getString(com.smartlife.app.R.string.yes)) { _, _ ->
                viewModel.deleteActivity(activity.id)
            }
            .setNegativeButton(getString(com.smartlife.app.R.string.cancel), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
