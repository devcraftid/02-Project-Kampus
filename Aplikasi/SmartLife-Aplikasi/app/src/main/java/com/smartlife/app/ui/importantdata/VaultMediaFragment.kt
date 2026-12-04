package com.smartlife.app.ui.importantdata

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.smartlife.app.data.model.VaultMedia
import com.smartlife.app.databinding.FragmentVaultMediaBinding
import com.smartlife.app.util.VaultFileHelper
import com.smartlife.app.util.gone
import com.smartlife.app.util.toast
import com.smartlife.app.util.visible

class VaultMediaFragment : Fragment() {

    private var _binding: FragmentVaultMediaBinding? = null
    private val binding get() = _binding!!
    private val viewModel: VaultViewModel by viewModels()
    private lateinit var adapter: VaultMediaAdapter

    private var albumId: String? = null
    private var mediaType: String = "image"

    private val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            binding.progressBar.visible()
            val result = VaultFileHelper.copyUriToVault(requireContext(), uri)
            if (result != null) {
                val (fileName, originalName) = result
                
                // If it's an image and there's an albumId, we update the album cover
                if (mediaType == "image" && albumId != null) {
                    // Update album logic is a bit complex if we want cover images, let's just save media
                }

                val media = VaultMedia(
                    albumId = albumId,
                    type = mediaType,
                    fileName = fileName,
                    originalName = originalName
                )
                viewModel.addMedia(media)
                requireContext().toast("Berhasil ditambahkan")
            } else {
                requireContext().toast("Gagal menyalin file")
                binding.progressBar.gone()
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVaultMediaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        albumId = arguments?.getString("albumId")
        val typeArg = arguments?.getString("type")
        val albumName = arguments?.getString("albumName")
        
        if (typeArg != null) mediaType = typeArg
        if (albumName != null) binding.toolbar.title = albumName

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        adapter = VaultMediaAdapter(
            onClick = { media ->
                if (media.type == "image") {
                    val intent = android.content.Intent(requireContext(), ImageViewerActivity::class.java)
                    intent.putExtra("FILE_NAME", media.fileName)
                    startActivity(intent)
                } else if (media.type == "video") {
                    val intent = android.content.Intent(requireContext(), VideoPlayerActivity::class.java)
                    intent.putExtra("FILE_NAME", media.fileName)
                    startActivity(intent)
                } else {
                    // Coba buka dengan FileProvider untuk dokumen lain
                    val file = VaultFileHelper.getVaultFile(requireContext(), media.fileName)
                    if (file.exists()) {
                        val uri = androidx.core.content.FileProvider.getUriForFile(
                            requireContext(),
                            "${requireContext().packageName}.fileprovider",
                            file
                        )
                        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW)
                        intent.setDataAndType(uri, "*/*")
                        intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        try {
                            startActivity(intent)
                        } catch (e: Exception) {
                            requireContext().toast("Tidak ada aplikasi untuk membuka file ini")
                        }
                    } else {
                        requireContext().toast("File tidak ditemukan")
                    }
                }
            },
            onDelete = { media ->
                androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Hapus Data")
                    .setMessage("Apakah Anda yakin ingin menghapus '${media.originalName}'? Data tidak dapat dipulihkan.")
                    .setPositiveButton("Hapus") { _, _ ->
                        // Hapus file fisik
                        val file = VaultFileHelper.getVaultFile(requireContext(), media.fileName)
                        if (file.exists()) {
                            file.delete()
                        }
                        // Hapus data Firestore
                        viewModel.deleteMedia(media)
                        requireContext().toast("Berhasil dihapus")
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )
        binding.rvMedia.adapter = adapter

        viewModel.media.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            binding.progressBar.gone()
            if (items.isEmpty()) {
                binding.tvEmpty.visible()
            } else {
                binding.tvEmpty.gone()
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) {
            if (it) binding.progressBar.visible() else binding.progressBar.gone()
        }

        binding.fabAddMedia.setOnClickListener {
            val mimeType = when (mediaType) {
                "image" -> "image/*"
                "video" -> "video/*"
                else -> "*/*"
            }
            getContent.launch(mimeType)
        }

        if (albumId != null) {
            viewModel.loadMediaByAlbum(albumId!!)
        } else {
            viewModel.loadMediaByType(mediaType)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
