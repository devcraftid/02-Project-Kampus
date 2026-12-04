package com.smartlife.app.ui.profile

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.smartlife.app.data.model.User
import com.smartlife.app.data.repository.UserRepository
import com.smartlife.app.databinding.ActivityEditProfileBinding
import com.smartlife.app.util.toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditProfileBinding
    private val authRepository = UserRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val user = authRepository.getCurrentUserProfile()
                withContext(Dispatchers.Main) {
                    user?.let {
                        binding.etName.setText(it.fullName)
                        binding.etProfession.setText(it.profession)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { toast("Gagal memuat profil: ${e.message}") }
            }
        }

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val profession = binding.etProfession.text.toString().trim()

            if (name.isEmpty()) {
                binding.tilName.error = "Nama tidak boleh kosong"
                return@setOnClickListener
            }

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    authRepository.updateProfile(name, profession)
                    withContext(Dispatchers.Main) {
                        toast("Profil berhasil diperbarui")
                        finish()
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) { toast("Gagal memperbarui profil: ${e.message}") }
                }
            }
        }
    }
}
