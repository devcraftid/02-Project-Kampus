package com.bondan.campuslife.ui

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bondan.campuslife.CampusLifeApplication
import com.bondan.campuslife.R
import com.bondan.campuslife.data.local.entity.Reminder
import com.bondan.campuslife.databinding.FragmentDetailReminderBinding
import com.bondan.campuslife.ui.viewmodel.ReminderViewModel
import com.bondan.campuslife.ui.viewmodel.ReminderViewModelFactory
import com.bondan.campuslife.worker.AlarmScheduler
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class DetailReminderFragment : Fragment() {

    private var _binding: FragmentDetailReminderBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReminderViewModel by viewModels {
        ReminderViewModelFactory((requireActivity().application as CampusLifeApplication).repository)
    }

    private var reminderId: Int = 0
    private var currentReminder: Reminder? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailReminderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        reminderId = arguments?.getInt("reminderId") ?: 0

        setupToolbar()
        loadData()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
        
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_edit -> {
                    val bundle = Bundle().apply { putInt("reminderId", reminderId) }
                    findNavController().navigate(R.id.action_detailReminderFragment_to_addEditReminderFragment, bundle)
                    true
                }
                R.id.action_delete -> {
                    showDeleteConfirmation()
                    true
                }
                else -> false
            }
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            val repository = (requireActivity().application as CampusLifeApplication).repository
            repository.getReminderById(reminderId).collect { reminder ->
                if (reminder != null) {
                    currentReminder = reminder
                    updateUI(reminder)
                }
            }
        }
    }

    private fun updateUI(reminder: Reminder) {
        binding.tvJudul.text = reminder.judul
        binding.tvKategori.text = reminder.kategori
        binding.tvTanggal.text = reminder.tanggal
        binding.tvJam.text = reminder.jam
        binding.tvJenis.text = reminder.jenis
        binding.tvPrioritas.text = reminder.prioritas
        
        val priorityColor = when (reminder.prioritas) {
            "Tinggi" -> "#EF4444"
            "Sedang" -> "#F59E0B"
            else -> "#4F46E5"
        }
        binding.tvPrioritas.setTextColor(Color.parseColor(priorityColor))
        
        if (reminder.catatan.isBlank()) {
            binding.tvCatatan.text = "Tidak ada catatan."
        } else {
            binding.tvCatatan.text = reminder.catatan
        }

        if (reminder.status) {
            binding.btnStatus.text = "Tandai Belum Selesai"
            binding.btnStatus.setBackgroundColor(Color.parseColor("#94A3B8")) // Grayish
        } else {
            binding.btnStatus.text = "Tandai Selesai"
            binding.btnStatus.setBackgroundColor(Color.parseColor("#4F46E5")) // Primary
        }

        binding.btnStatus.setOnClickListener {
            viewModel.toggleReminderStatus(reminder)
            if (!reminder.status) {
                Toast.makeText(requireContext(), "Reminder diselesaikan!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Reminder")
            .setMessage("Apakah Anda yakin ingin menghapus reminder ini?")
            .setPositiveButton("Hapus") { _, _ ->
                currentReminder?.let {
                    viewModel.deleteReminder(it)
                    AlarmScheduler(requireContext()).cancelAlarm(it.id)
                    Toast.makeText(requireContext(), "Reminder dihapus", Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
