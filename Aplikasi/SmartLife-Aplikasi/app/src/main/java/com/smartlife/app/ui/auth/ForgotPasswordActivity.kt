package com.smartlife.app.ui.auth

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.smartlife.app.data.repository.UserRepository
import com.smartlife.app.databinding.ActivityForgotPasswordBinding
import com.smartlife.app.util.gone
import com.smartlife.app.util.showSnackbar
import com.smartlife.app.util.visible
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    private val userRepository = UserRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        binding.btnSendReset.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.tilEmail.error = getString(com.smartlife.app.R.string.error_email_invalid)
                return@setOnClickListener
            }
            binding.tilEmail.error = null
            binding.progressBar.visible()
            binding.btnSendReset.isEnabled = false

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    userRepository.sendPasswordResetEmail(email)
                    withContext(Dispatchers.Main) {
                        binding.progressBar.gone()
                        binding.btnSendReset.isEnabled = true
                        binding.root.showSnackbar("Link reset berhasil dikirim ke $email")
                        finish()
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        binding.progressBar.gone()
                        binding.btnSendReset.isEnabled = true
                        binding.root.showSnackbar("Gagal: ${e.message}", isError = true)
                    }
                }
            }
        }
    }
}
