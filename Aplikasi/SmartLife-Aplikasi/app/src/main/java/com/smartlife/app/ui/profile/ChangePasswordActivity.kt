package com.smartlife.app.ui.profile

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.smartlife.app.data.repository.UserRepository
import com.smartlife.app.databinding.ActivityChangePasswordBinding
import com.smartlife.app.util.toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChangePasswordActivity : AppCompatActivity() {
    private lateinit var binding: ActivityChangePasswordBinding
    private val authRepository = UserRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangePasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        binding.btnSave.setOnClickListener {
            val oldPassword = binding.etOldPassword.text.toString()
            val newPassword = binding.etNewPassword.text.toString()
            val confirmPassword = binding.etConfirmPassword.text.toString()

            if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                toast("Semua kolom harus diisi")
                return@setOnClickListener
            }

            if (newPassword != confirmPassword) {
                toast("Kata sandi baru tidak cocok")
                return@setOnClickListener
            }

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    authRepository.changePassword(oldPassword, newPassword)
                    withContext(Dispatchers.Main) {
                        toast("Kata sandi berhasil diubah")
                        finish()
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) { toast("Gagal mengubah kata sandi: ${e.message}") }
                }
            }
        }
    }
}
