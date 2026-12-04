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
import com.smartlife.app.databinding.FragmentExerciseTrackerBinding
import com.smartlife.app.data.model.ExerciseLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExerciseTrackerFragment : Fragment() {

    private var _binding: FragmentExerciseTrackerBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HealthViewModel by viewModels()
    private lateinit var adapter: ExerciseAdapter

    private val exerciseTypes = listOf("Jalan Kaki", "Lari", "Bersepeda", "Gym", "Yoga", "Renang", "Futsal", "Badminton", "Lainnya")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExerciseTrackerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        val typeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, exerciseTypes)
        binding.etType.setAdapter(typeAdapter)

        adapter = ExerciseAdapter()
        binding.rvHistory.adapter = adapter

        viewModel.exercises.observe(viewLifecycleOwner) { history ->
            adapter.submitList(history)
        }

        binding.btnSave.setOnClickListener {
            val type = binding.etType.text.toString().trim()
            val durationStr = binding.etDuration.text.toString().trim()
            val caloriesStr = binding.etCalories.text.toString().trim()
            
            if (type.isEmpty() || durationStr.isEmpty()) {
                Toast.makeText(requireContext(), "Harap isi jenis olahraga dan durasi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            
            val log = ExerciseLog(
                type = type,
                date = dateFormat.format(Date()),
                durationMinutes = durationStr.toIntOrNull() ?: 0,
                caloriesBurned = caloriesStr.toIntOrNull() ?: 0,
                notes = binding.etNotes.text.toString().trim()
            )
            
            viewModel.addExercise(log)
            
            binding.etType.text?.clear()
            binding.etDuration.text?.clear()
            binding.etCalories.text?.clear()
            binding.etNotes.text?.clear()
            
            Toast.makeText(requireContext(), "Olahraga disimpan", Toast.LENGTH_SHORT).show()
        }

        viewModel.loadHealthData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
