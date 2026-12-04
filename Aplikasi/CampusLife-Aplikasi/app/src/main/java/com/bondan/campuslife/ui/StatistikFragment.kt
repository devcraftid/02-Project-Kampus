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
import com.bondan.campuslife.CampusLifeApplication
import com.bondan.campuslife.databinding.FragmentStatistikBinding
import com.bondan.campuslife.ui.viewmodel.ReminderViewModel
import com.bondan.campuslife.ui.viewmodel.ReminderViewModelFactory
import kotlinx.coroutines.launch

class StatistikFragment : Fragment() {

    private var _binding: FragmentStatistikBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReminderViewModel by viewModels {
        ReminderViewModelFactory((requireActivity().application as CampusLifeApplication).repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatistikBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeData()
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allReminders.collect { reminders ->
                    val total = reminders.size
                    val selesai = reminders.count { it.status }
                    val belum = reminders.count { !it.status }

                    binding.tvTotalCount.text = total.toString()
                    binding.tvSelesaiCount.text = selesai.toString()
                    binding.tvBelumCount.text = belum.toString()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
