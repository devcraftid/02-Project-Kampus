package com.smartlife.app.ui.health

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.smartlife.app.databinding.FragmentSleepTrackerBinding
import com.smartlife.app.data.model.SleepLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SleepTrackerFragment : Fragment() {

    private var _binding: FragmentSleepTrackerBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HealthViewModel by viewModels()
    private lateinit var adapter: SleepAdapter

    private val qualities = listOf("Sangat Baik", "Baik", "Cukup", "Buruk")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSleepTrackerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        val qAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, qualities)
        binding.etQuality.setAdapter(qAdapter)

        adapter = SleepAdapter()
        binding.rvHistory.adapter = adapter

        viewModel.sleepLogs.observe(viewLifecycleOwner) { history ->
            adapter.submitList(history)
        }

        binding.btnSave.setOnClickListener {
            val sleepTime = binding.etSleepTime.text.toString().trim()
            val wakeTime = binding.etWakeTime.text.toString().trim()
            val quality = binding.etQuality.text.toString().trim()
            
            if (sleepTime.isEmpty() || wakeTime.isEmpty() || quality.isEmpty()) {
                Toast.makeText(requireContext(), "Harap isi semua bidang", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            var totalMins = 0
            try {
                val sParts = sleepTime.split(":")
                val wParts = wakeTime.split(":")
                val sMins = sParts[0].toInt() * 60 + sParts[1].toInt()
                var wMins = wParts[0].toInt() * 60 + wParts[1].toInt()
                
                if (wMins < sMins) wMins += 24 * 60 // cross midnight
                totalMins = wMins - sMins
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Format waktu salah", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            
            val log = SleepLog(
                date = dateFormat.format(Date()),
                sleepTime = sleepTime,
                wakeTime = wakeTime,
                totalSleepMinutes = totalMins,
                quality = quality
            )
            
            viewModel.addSleepLog(log)
            
            binding.etSleepTime.text?.clear()
            binding.etWakeTime.text?.clear()
            binding.etQuality.text?.clear()
            
            Toast.makeText(requireContext(), "Catatan tidur disimpan", Toast.LENGTH_SHORT).show()
        }

        viewModel.loadHealthData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
