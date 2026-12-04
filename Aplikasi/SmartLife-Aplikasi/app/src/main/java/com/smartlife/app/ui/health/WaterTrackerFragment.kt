package com.smartlife.app.ui.health

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.smartlife.app.databinding.FragmentWaterTrackerBinding

class WaterTrackerFragment : Fragment() {

    private var _binding: FragmentWaterTrackerBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HealthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWaterTrackerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.fabPlus.setOnClickListener {
            viewModel.addWaterGlass()
        }

        binding.fabMinus.setOnClickListener {
            viewModel.removeWaterGlass()
        }

        viewModel.todayWaterLog.observe(viewLifecycleOwner) { log ->
            val total = log?.totalGlasses ?: 0
            val target = log?.targetGlasses ?: 8
            
            binding.tvGlasses.text = "$total/$target"
            
            val progress = if (target > 0) (total.toFloat() / target * 100).toInt() else 0
            binding.progressWater.progress = progress.coerceIn(0, 100)
            
            binding.tvStatusMessage.text = when {
                total == 0 -> "Ayo mulai minum air sekarang!"
                total < target / 2 -> "Terus minum, kamu baru setengah jalan."
                total < target -> "Hampir sampai target, teruskan!"
                total == target -> "Hebat! Target harian tercapai."
                else -> "Luar biasa! Tubuhmu terhidrasi dengan sangat baik."
            }
        }

        viewModel.loadHealthData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
