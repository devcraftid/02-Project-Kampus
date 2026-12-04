package com.smartlife.app.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.smartlife.app.MainActivity
import com.smartlife.app.data.repository.UserRepository
import com.smartlife.app.databinding.ActivityRegisterBinding
import com.smartlife.app.util.gone
import com.smartlife.app.util.showSnackbar
import com.smartlife.app.util.visible
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val userRepository = UserRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.btnRegister.setOnClickListener { attemptRegister() }
        binding.tvLoginNow.setOnClickListener { finish() }
    }

    private fun attemptRegister() {
        val name = binding.etFullName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()

        binding.tilFullName.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null

        var hasError = false
        if (name.isEmpty()) { binding.tilFullName.error = getString(com.smartlife.app.R.string.error_field_empty); hasError = true }
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = getString(com.smartlife.app.R.string.error_email_invalid); hasError = true
        }
        if (password.length < 6) { binding.tilPassword.error = getString(com.smartlife.app.R.string.error_password_short); hasError = true }
        if (password != confirmPassword) { binding.tilConfirmPassword.error = getString(com.smartlife.app.R.string.error_password_mismatch); hasError = true }
        if (hasError) return

        setLoading(true)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                userRepository.register(name, email, password)
                withContext(Dispatchers.Main) {
                    setLoading(false)
                    startActivity(Intent(this@RegisterActivity, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    })
                    finish()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    setLoading(false)
                    val msg = when {
                        e.message?.contains("email") == true -> "Email sudah digunakan."
                        e.message?.contains("network") == true -> getString(com.smartlife.app.R.string.error_network)
                        else -> "Registrasi gagal: ${e.message}"
                    }
                    binding.root.showSnackbar(msg, isError = true)
                }
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.btnRegister.isEnabled = !isLoading
        if (isLoading) { binding.progressBar.visible(); binding.btnRegister.text = "" }
        else { binding.progressBar.gone(); binding.btnRegister.text = getString(com.smartlife.app.R.string.register) }
    }
}
