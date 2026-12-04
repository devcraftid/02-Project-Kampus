package com.smartlife.app.ui.importantdata

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.smartlife.app.R
import com.smartlife.app.databinding.FragmentVaultAuthBinding
import com.smartlife.app.util.toast
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.smartlife.app.util.gone
import com.smartlife.app.util.visible

class VaultAuthFragment : Fragment() {

    private var _binding: FragmentVaultAuthBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVaultAuthBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnUnlock.setOnClickListener {
            val password = binding.etPassword.text.toString()
            if (password.isEmpty()) {
                requireContext().toast("Kata sandi tidak boleh kosong")
                return@setOnClickListener
            }

            val user = FirebaseAuth.getInstance().currentUser
            if (user?.email != null) {
                binding.progressBar.visible()
                binding.btnUnlock.isEnabled = false
                
                val credential = EmailAuthProvider.getCredential(user.email!!, password)
                user.reauthenticate(credential).addOnCompleteListener { task ->
                    binding.progressBar.gone()
                    binding.btnUnlock.isEnabled = true
                    if (task.isSuccessful) {
                        // Success, navigate to Dashboard
                        findNavController().navigate(R.id.action_vaultAuth_to_vaultDashboard)
                    } else {
                        requireContext().toast("Kata sandi salah. Silakan coba lagi.")
                    }
                }
            } else {
                requireContext().toast("Terjadi kesalahan. Pengguna tidak ditemukan.")
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
