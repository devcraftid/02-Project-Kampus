package com.vehicare.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.vehicare.app.adapters.RiwayatAdapter
import com.vehicare.app.databinding.FragmentRiwayatBinding
import com.vehicare.app.viewmodels.RiwayatViewModel

class RiwayatFragment : Fragment() {

    private var _binding: FragmentRiwayatBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRiwayatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val viewModel: RiwayatViewModel by viewModels()
        val adapter = RiwayatAdapter()
        
        binding.rvRiwayat.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRiwayat.adapter = adapter
        
        viewModel.riwayatList.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            binding.emptyStateLayout.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
        
        // Memuat ulang data setiap kali fragment dibuka
        viewModel.loadData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
