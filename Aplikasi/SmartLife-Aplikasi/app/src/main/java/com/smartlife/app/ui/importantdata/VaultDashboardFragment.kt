package com.smartlife.app.ui.importantdata

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.smartlife.app.R
import com.smartlife.app.databinding.FragmentVaultDashboardBinding
import com.smartlife.app.util.toast

class VaultDashboardFragment : Fragment() {

    private var _binding: FragmentVaultDashboardBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVaultDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardGambar.setOnClickListener {
            findNavController().navigate(R.id.action_vaultDashboard_to_vaultAlbums)
        }

        binding.cardVideo.setOnClickListener {
            val args = Bundle().apply { putString("type", "video"); putString("albumName", "Video") }
            findNavController().navigate(R.id.action_vaultDashboard_to_vaultMedia, args)
        }

        binding.cardFile.setOnClickListener {
            val args = Bundle().apply { putString("type", "file"); putString("albumName", "Dokumen") }
            findNavController().navigate(R.id.action_vaultDashboard_to_vaultMedia, args)
        }

        binding.cardAudio.setOnClickListener {
            // Navigate to Audios
            requireContext().toast("Menu Rekaman diklik")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
