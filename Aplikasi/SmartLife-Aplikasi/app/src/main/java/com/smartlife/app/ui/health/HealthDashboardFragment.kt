package com.smartlife.app.ui.health

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.smartlife.app.R
import com.smartlife.app.databinding.FragmentHealthDashboardBinding

class HealthDashboardFragment : Fragment() {

    private var _binding: FragmentHealthDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HealthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHealthDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.cardProfile.setOnClickListener {
            findNavController().navigate(R.id.action_healthDashboard_to_healthProfile)
        }

        binding.cardWeight.setOnClickListener {
            findNavController().navigate(R.id.action_healthDashboard_to_weightTracker)
        }

        binding.cardWater.setOnClickListener {
            findNavController().navigate(R.id.action_healthDashboard_to_waterTracker)
        }

        binding.cardExercise.setOnClickListener {
            findNavController().navigate(R.id.action_healthDashboard_to_exerciseTracker)
        }

        binding.cardSleep.setOnClickListener {
            findNavController().navigate(R.id.action_healthDashboard_to_sleepTracker)
        }

        binding.cardHealthCheck.setOnClickListener {
            findNavController().navigate(R.id.action_healthDashboard_to_healthCheck)
        }

        binding.cardWomenHealth.setOnClickListener {
            findNavController().navigate(R.id.action_healthDashboard_to_menstrualTracker)
        }

        viewModel.profile.observe(viewLifecycleOwner) { profile ->
            if (profile != null) {
                binding.tvProfileSummary.text = "${profile.gender}, ${profile.heightCm} cm, ${profile.weightKg} kg"
                binding.tvWeightValue.text = "${profile.weightKg} kg"
                
                val heightM = profile.heightCm / 100f
                if (heightM > 0) {
                    val bmi = profile.weightKg / (heightM * heightM)
                    binding.tvBmiValue.text = String.format("%.1f", bmi)
                }

                if (profile.gender.equals("Wanita", ignoreCase = true) || profile.gender.equals("Perempuan", ignoreCase = true)) {
                    binding.cardWomenHealth.visibility = View.VISIBLE
                } else {
                    binding.cardWomenHealth.visibility = View.GONE
                }
            } else {
                binding.tvProfileSummary.text = "Klik untuk melengkapi profil"
                binding.cardWomenHealth.visibility = View.GONE
            }
        }
        
        viewModel.todayWaterLog.observe(viewLifecycleOwner) { log ->
            if (log != null) {
                binding.tvWaterValue.text = "${log.totalGlasses}/${log.targetGlasses}"
            } else {
                binding.tvWaterValue.text = "0/8"
            }
        }

        viewModel.loadHealthData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
