package com.smartlife.app.ui.weather

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.smartlife.app.databinding.FragmentWeatherBinding
import com.smartlife.app.util.gone
import com.smartlife.app.util.toast
import com.smartlife.app.util.visible

class WeatherFragment : Fragment() {

    private var _binding: FragmentWeatherBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WeatherViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWeatherBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        viewModel.weatherData.observe(viewLifecycleOwner) { (response, city) ->
            binding.tvCity.text = city
            val current = response.currentWeather
            if (current != null) {
                binding.tvTemp.text = "${current.temperature}°C"
                binding.tvWind.text = "${current.windspeed} km/h"
                binding.tvDesc.text = viewModel.getWeatherDesc(current.weathercode)
                
                // Coba ambil humidity dari array pertama hourly (karena current tidak punya humidity)
                val humidity = response.hourly?.relativeHumidity2m?.firstOrNull()
                if (humidity != null) {
                    binding.tvHumidity.text = "${humidity.toInt()}%"
                } else {
                    binding.tvHumidity.text = "--%"
                }
                
                binding.layoutContent.visible()
            }
        }

        viewModel.suggestion.observe(viewLifecycleOwner) { sugg ->
            binding.tvSuggestion.text = sugg
        }

        viewModel.isLoading.observe(viewLifecycleOwner) {
            if (it) {
                binding.progressBar.visible()
                binding.layoutContent.gone()
            } else {
                binding.progressBar.gone()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) {
            if (it != null) {
                requireContext().toast(it)
            }
        }

        viewModel.loadWeather()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
