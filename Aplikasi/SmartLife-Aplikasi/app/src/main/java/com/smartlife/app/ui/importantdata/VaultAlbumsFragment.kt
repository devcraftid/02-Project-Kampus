package com.smartlife.app.ui.importantdata

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.smartlife.app.R
import com.smartlife.app.databinding.FragmentVaultAlbumsBinding
import com.smartlife.app.util.gone
import com.smartlife.app.util.visible

class VaultAlbumsFragment : Fragment() {

    private var _binding: FragmentVaultAlbumsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: VaultViewModel by viewModels()
    private lateinit var adapter: VaultAlbumsAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVaultAlbumsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        adapter = VaultAlbumsAdapter { album ->
            val args = Bundle().apply { 
                putString("albumId", album.id) 
                putString("albumName", album.name)
            }
            findNavController().navigate(R.id.action_vaultAlbums_to_vaultMedia, args)
        }
        binding.rvAlbums.adapter = adapter

        viewModel.albums.observe(viewLifecycleOwner) { albums ->
            adapter.submitList(albums)
            if (albums.isEmpty()) {
                binding.tvEmpty.visible()
            } else {
                binding.tvEmpty.gone()
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) {
            if (it) binding.progressBar.visible() else binding.progressBar.gone()
        }

        binding.fabAddAlbum.setOnClickListener {
            val input = EditText(requireContext())
            input.hint = "Nama Album"
            AlertDialog.Builder(requireContext())
                .setTitle("Buat Album Baru")
                .setView(input)
                .setPositiveButton("Buat") { _, _ ->
                    val name = input.text.toString()
                    if (name.isNotEmpty()) {
                        viewModel.addAlbum(name)
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        viewModel.loadAlbums()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
