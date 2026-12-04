package com.smartlife.app.ui.profile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import com.smartlife.app.databinding.FragmentProfileBinding
import com.smartlife.app.ui.auth.LoginActivity
import com.smartlife.app.util.gone
import com.smartlife.app.util.toast
import com.smartlife.app.util.visible

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels()

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { uploadProfilePhoto(it) }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false); return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Tap avatar to change photo
        binding.civAvatar.setOnClickListener { pickImage.launch("image/*") }

        binding.btnEditProfile.setOnClickListener {
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
        }

        binding.btnChangePassword.setOnClickListener {
            startActivity(Intent(requireContext(), ChangePasswordActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Keluar")
                .setMessage("Yakin ingin keluar dari akun?")
                .setPositiveButton("Ya") { _, _ -> viewModel.logout() }
                .setNegativeButton("Batal", null)
                .show()
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { if (it) binding.progressBar.visible() else binding.progressBar.gone() }
        viewModel.user.observe(viewLifecycleOwner) { user ->
            user?.let {
                binding.tvName.text = it.fullName.ifEmpty { "Nama belum diisi" }
                binding.tvEmail.text = it.email
                binding.tvProfession.text = it.profession.ifEmpty { "Profesi Belum Diatur" }
                // Load profile photo if available
                if (it.photoUrl.isNotEmpty()) {
                    Glide.with(this)
                        .load(it.photoUrl)
                        .placeholder(com.smartlife.app.R.drawable.ic_profile)
                        .circleCrop()
                        .into(binding.civAvatar)
                }
            }
        }
        viewModel.logoutSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                startActivity(Intent(requireContext(), LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                requireActivity().finish()
            }
        }

        viewModel.loadUserProfile()
    }

    private fun uploadProfilePhoto(uri: Uri) {
        binding.progressBar.visible()
        try {
            // Save image locally to device memory instead of Firebase Storage
            val localPath = com.smartlife.app.util.ImageUtils.saveImageToLocal(requireContext(), uri, "profile")
            
            // Save the local path string to Firestore
            viewModel.updateProfilePhoto(localPath)
            
            if (isAdded && _binding != null) {
                Glide.with(this).load(localPath).circleCrop().into(binding.civAvatar)
                binding.progressBar.gone()
                requireContext().toast("✅ Foto profil berhasil disimpan di memori HP!")
            }
        } catch (e: Exception) {
            if (isAdded && _binding != null) {
                binding.progressBar.gone()
                requireContext().toast("Gagal menyimpan foto: ${e.message}")
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadUserProfile()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

