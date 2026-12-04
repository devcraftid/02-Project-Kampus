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
import com.smartlife.app.databinding.FragmentMenstrualTrackerBinding
import com.smartlife.app.data.model.MenstrualLog

class MenstrualTrackerFragment : Fragment() {

    private var _binding: FragmentMenstrualTrackerBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HealthViewModel by viewModels()
    private lateinit var adapter: MenstrualAdapter

    private val flowTypes = listOf("Ringan", "Sedang", "Berat")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenstrualTrackerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        val fAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, flowTypes)
        binding.etFlow.setAdapter(fAdapter)

        adapter = MenstrualAdapter()
        binding.rvHistory.adapter = adapter

        viewModel.menstrualLogs.observe(viewLifecycleOwner) { history ->
            adapter.submitList(history)
        }
        
        binding.switchPregnancy.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.layoutPregnancyWeek.visibility = View.VISIBLE
            } else {
                binding.layoutPregnancyWeek.visibility = View.GONE
            }
        }

        binding.btnSave.setOnClickListener {
            val startDate = binding.etStartDate.text.toString().trim()
            if (startDate.isEmpty()) {
                Toast.makeText(requireContext(), "Harap isi Tanggal Mulai", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val isPregnancy = binding.switchPregnancy.isChecked
            val pregnancyWeek = if (isPregnancy) binding.etPregnancyWeek.text.toString().toIntOrNull() ?: 0 else 0
            
            val log = MenstrualLog(
                startDate = startDate,
                endDate = binding.etEndDate.text.toString().trim(),
                flowIntensity = binding.etFlow.text.toString().trim(),
                symptoms = binding.etSymptoms.text.toString().trim(),
                isPregnancy = isPregnancy,
                pregnancyWeek = pregnancyWeek,
                notes = ""
            )
            
            viewModel.addMenstrualLog(log)
            
            binding.etStartDate.text?.clear()
            binding.etEndDate.text?.clear()
            binding.etFlow.text?.clear()
            binding.etSymptoms.text?.clear()
            binding.etPregnancyWeek.text?.clear()
            binding.switchPregnancy.isChecked = false
            
            Toast.makeText(requireContext(), "Catatan disimpan", Toast.LENGTH_SHORT).show()
        }

        viewModel.loadHealthData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
