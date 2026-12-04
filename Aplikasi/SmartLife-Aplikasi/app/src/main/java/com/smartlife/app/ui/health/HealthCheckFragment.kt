package com.smartlife.app.ui.health

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.smartlife.app.databinding.FragmentHealthCheckBinding
import com.smartlife.app.data.model.HealthCheckLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HealthCheckFragment : Fragment() {

    private var _binding: FragmentHealthCheckBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HealthViewModel by viewModels()
    private lateinit var adapter: HealthCheckAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHealthCheckBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        adapter = HealthCheckAdapter()
        binding.rvHistory.adapter = adapter

        viewModel.healthChecks.observe(viewLifecycleOwner) { history ->
            adapter.submitList(history)
        }

        binding.btnSave.setOnClickListener {
            val bpSys = binding.etBpSys.text.toString().trim()
            val bpDia = binding.etBpDia.text.toString().trim()
            
            if (bpSys.isEmpty() && bpDia.isEmpty() && binding.etSugar.text.toString().isEmpty()) {
                Toast.makeText(requireContext(), "Harap isi setidaknya satu data medis", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            
            val log = HealthCheckLog(
                date = dateFormat.format(Date()),
                bloodPressureSystolic = bpSys.toIntOrNull() ?: 0,
                bloodPressureDiastolic = bpDia.toIntOrNull() ?: 0,
                bloodSugar = binding.etSugar.text.toString().toIntOrNull() ?: 0,
                heartRate = binding.etHeart.text.toString().toIntOrNull() ?: 0,
                oxygenSaturation = binding.etO2.text.toString().toIntOrNull() ?: 0,
                temperature = binding.etTemp.text.toString().toFloatOrNull() ?: 0f,
                cholesterol = binding.etCholesterol.text.toString().toIntOrNull() ?: 0,
                notes = binding.etNotes.text.toString().trim()
            )
            
            viewModel.addHealthCheck(log)
            
            binding.etBpSys.text?.clear()
            binding.etBpDia.text?.clear()
            binding.etSugar.text?.clear()
            binding.etHeart.text?.clear()
            binding.etO2.text?.clear()
            binding.etTemp.text?.clear()
            binding.etCholesterol.text?.clear()
            binding.etNotes.text?.clear()
            
            Toast.makeText(requireContext(), "Data medis disimpan", Toast.LENGTH_SHORT).show()
        }

        viewModel.loadHealthData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
