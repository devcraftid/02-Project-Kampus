package com.smartlife.app.ui.health

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.smartlife.app.databinding.FragmentWeightTrackerBinding

class WeightTrackerFragment : Fragment() {

    private var _binding: FragmentWeightTrackerBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HealthViewModel by viewModels()
    private lateinit var adapter: WeightHistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWeightTrackerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        adapter = WeightHistoryAdapter()
        binding.rvWeightHistory.adapter = adapter

        viewModel.profile.observe(viewLifecycleOwner) { profile ->
            if (profile != null) {
                val heightM = profile.heightCm / 100f
                if (heightM > 0) {
                    val bmi = profile.weightKg / (heightM * heightM)
                    binding.tvBmi.text = String.format("%.1f", bmi)
                    
                    binding.tvBmiStatus.text = when {
                        bmi < 18.5 -> "Kurus (Underweight)"
                        bmi < 25.0 -> "Normal"
                        bmi < 30.0 -> "Gemuk (Overweight)"
                        else -> "Obesitas"
                    }
                }
            } else {
                binding.tvBmi.text = "--"
                binding.tvBmiStatus.text = "Mohon isi profil kesehatan dulu"
            }
        }
        
        setupChart()
        
        viewModel.weightHistory.observe(viewLifecycleOwner) { history ->
            adapter.submitList(history)
            updateChart(history)
        }

        binding.btnSaveWeight.setOnClickListener {
            val weightStr = binding.etNewWeight.text.toString().trim()
            if (weightStr.isEmpty()) {
                Toast.makeText(requireContext(), "Masukkan berat badan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val profile = viewModel.profile.value
            if (profile == null || profile.heightCm <= 0) {
                Toast.makeText(requireContext(), "Mohon isi profil kesehatan (Tinggi Badan) terlebih dahulu", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val weight = weightStr.toFloatOrNull() ?: 0f
            viewModel.addWeightLog(weight, profile.heightCm)
            binding.etNewWeight.text?.clear()
            Toast.makeText(requireContext(), "Berat badan disimpan", Toast.LENGTH_SHORT).show()
        }

        viewModel.loadHealthData()
    }

    private fun setupChart() {
        binding.lineChartWeight.apply {
            description.isEnabled = false
            legend.isEnabled = false
            setDrawGridBackground(false)
            setPinchZoom(false)
            isDoubleTapToZoomEnabled = false
            xAxis.setDrawGridLines(false)
            xAxis.textColor = requireContext().getColor(com.smartlife.app.R.color.on_surface_variant)
            axisLeft.textColor = requireContext().getColor(com.smartlife.app.R.color.on_surface_variant)
            axisRight.isEnabled = false
        }
    }

    private fun updateChart(history: List<com.smartlife.app.data.model.WeightHistory>) {
        if (history.isEmpty()) {
            binding.lineChartWeight.clear()
            return
        }

        // We sort by date ascending so it reads left-to-right correctly
        val sortedHistory = history.sortedBy { it.date }
        val entries = mutableListOf<com.github.mikephil.charting.data.Entry>()

        sortedHistory.forEachIndexed { idx, log ->
            entries.add(com.github.mikephil.charting.data.Entry(idx.toFloat(), log.weightKg))
        }
        
        if (entries.size == 1) {
            entries.add(com.github.mikephil.charting.data.Entry(1f, entries[0].y))
        }

        val dataSet = com.github.mikephil.charting.data.LineDataSet(entries, "Berat Badan").apply {
            color = requireContext().getColor(com.smartlife.app.R.color.primary)
            setCircleColor(requireContext().getColor(com.smartlife.app.R.color.primary))
            setDrawCircles(true)
            lineWidth = 3f
            circleRadius = 5f
            setDrawValues(true)
            valueTextSize = 10f
            valueTextColor = requireContext().getColor(com.smartlife.app.R.color.on_surface)
            mode = com.github.mikephil.charting.data.LineDataSet.Mode.LINEAR
        }

        val lineData = com.github.mikephil.charting.data.LineData(dataSet)
        binding.lineChartWeight.data = lineData
        binding.lineChartWeight.invalidate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
