package com.vehicare.app.fragments

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.fragment.findNavController
import com.vehicare.app.R
import com.vehicare.app.databinding.FragmentDashboardBinding
import com.vehicare.app.services.LocationTrackingService
import com.vehicare.app.utils.AlarmScheduler
import com.vehicare.app.viewmodels.RiwayatViewModel
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var sharedPrefs: SharedPreferences
    private var totalOdoKm = 0f
    private var isTracking = false

    private val locationReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val distanceMeters = intent?.getFloatExtra("distance", 0f) ?: 0f
            val distanceKm = distanceMeters / 1000f
            binding.tvJarak.text = String.format("%.2f KM", totalOdoKm + distanceKm)
            
            // Check for oil change every 2000 KM (For demo we use 2.0 KM)
            val currentTotal = totalOdoKm + distanceKm
            if (currentTotal > 2.0f && !sharedPrefs.getBoolean("notif_sent_2km", false)) {
                AlarmScheduler.scheduleAlarm(
                    requireContext(),
                    System.currentTimeMillis() + 1000,
                    "Waktunya Ganti Oli!",
                    "Kendaraan Anda telah menempuh lebih dari 2 KM (Demo). Segera ganti oli.",
                    999
                )
                sharedPrefs.edit().putBoolean("notif_sent_2km", true).apply()
            }
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        sharedPrefs = requireContext().getSharedPreferences("vehi_prefs", Context.MODE_PRIVATE)
        totalOdoKm = sharedPrefs.getFloat("total_odo_km", 0f)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.tvJarak.text = String.format("%.2f KM", totalOdoKm)

        val riwayatViewModel: RiwayatViewModel by viewModels()
        riwayatViewModel.totalPengeluaranBulanIni.observe(viewLifecycleOwner) { total ->
            val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            formatter.maximumFractionDigits = 0
            val formatted = formatter.format(total).replace("Rp", "Rp ")
            binding.tvTotalPengeluaran.text = formatted
        }
        riwayatViewModel.loadData()

        binding.cardQuickTracking.setOnClickListener {
            findNavController().navigate(R.id.navigation_tracking)
        }

        binding.cardQuickPajak.setOnClickListener {
            findNavController().navigate(R.id.navigation_pajak)
        }

        binding.cardQuickServis.setOnClickListener {
            findNavController().navigate(R.id.navigation_servis)
        }

        binding.cardQuickBbm.setOnClickListener {
            findNavController().navigate(R.id.navigation_bbm)
        }
        
        binding.root.findViewById<android.view.View>(R.id.cardQuickStnk)?.setOnClickListener {
            findNavController().navigate(R.id.navigation_pajak)
            android.widget.Toast.makeText(requireContext(), "Kelola STNK (Pajak 5 Tahunan) di sini", android.widget.Toast.LENGTH_SHORT).show()
        }
        
        LocalBroadcastManager.getInstance(requireContext())
            .registerReceiver(locationReceiver, IntentFilter("LocationUpdates"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(locationReceiver)
        _binding = null
    }
}
