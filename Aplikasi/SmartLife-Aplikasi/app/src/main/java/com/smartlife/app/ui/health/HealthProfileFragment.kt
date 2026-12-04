package com.smartlife.app.ui.health

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.smartlife.app.databinding.FragmentHealthProfileBinding
import com.smartlife.app.data.model.HealthProfile

class HealthProfileFragment : Fragment() {

    private var _binding: FragmentHealthProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HealthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHealthProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = !isLoading
        }

        viewModel.profile.observe(viewLifecycleOwner) { profile ->
            if (profile != null) {
                binding.etGender.setText(profile.gender)
                binding.etHeight.setText(profile.heightCm.toString())
                binding.etWeight.setText(profile.weightKg.toString())
                binding.etBloodType.setText(profile.bloodType)
                binding.etAllergies.setText(profile.allergies)
                binding.etDiseases.setText(profile.diseases)
            }
        }

        binding.btnSave.setOnClickListener {
            val gender = binding.etGender.text.toString().trim()
            val heightStr = binding.etHeight.text.toString().trim()
            val weightStr = binding.etWeight.text.toString().trim()
            
            if (gender.isEmpty() || heightStr.isEmpty() || weightStr.isEmpty()) {
                Toast.makeText(requireContext(), "Harap isi kelamin, tinggi, dan berat", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val height = heightStr.toFloatOrNull() ?: 0f
            val weight = weightStr.toFloatOrNull() ?: 0f

            val profile = HealthProfile(
                gender = gender,
                heightCm = height,
                weightKg = weight,
                bloodType = binding.etBloodType.text.toString().trim(),
                allergies = binding.etAllergies.text.toString().trim(),
                diseases = binding.etDiseases.text.toString().trim()
            )
            
            viewModel.saveProfile(profile)
            
            // Also log initial weight
            viewModel.addWeightLog(weight, height)
            
            Toast.makeText(requireContext(), "Profil disimpan", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }

        viewModel.loadHealthData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
