package com.smartlife.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.smartlife.app.MainActivity
import com.smartlife.app.data.repository.UserRepository
import com.smartlife.app.databinding.ActivityLoginBinding
import com.smartlife.app.util.gone
import com.smartlife.app.util.showSnackbar
import com.smartlife.app.util.toast
import com.smartlife.app.util.visible
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val userRepository = UserRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener { attemptLogin() }

        binding.tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        binding.tvRegisterNow.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }
    }

    private fun attemptLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (email.isEmpty()) {
            binding.tilEmail.error = getString(com.smartlife.app.R.string.error_field_empty)
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = getString(com.smartlife.app.R.string.error_email_invalid)
            return
        }
        if (password.isEmpty()) {
            binding.tilPassword.error = getString(com.smartlife.app.R.string.error_field_empty)
            return
        }

        binding.tilEmail.error = null
        binding.tilPassword.error = null
        setLoading(true)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                userRepository.login(email, password)
                withContext(Dispatchers.Main) {
                    setLoading(false)
                    navigateToMain()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    setLoading(false)
                    val msg = when {
                        e.message?.contains("password") == true -> "Kata sandi salah."
                        e.message?.contains("user") == true -> "Email tidak terdaftar."
                        e.message?.contains("network") == true -> getString(com.smartlife.app.R.string.error_network)
                        else -> "Login gagal: ${e.message}"
                    }
                    binding.root.showSnackbar(msg, isError = true)
                }
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.btnLogin.isEnabled = !isLoading
        if (isLoading) {
            binding.progressBar.visible()
            binding.btnLogin.text = ""
        } else {
            binding.progressBar.gone()
            binding.btnLogin.text = getString(com.smartlife.app.R.string.login)
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}
