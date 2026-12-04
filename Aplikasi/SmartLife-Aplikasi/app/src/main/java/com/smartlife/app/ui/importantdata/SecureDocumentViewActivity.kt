package com.smartlife.app.ui.importantdata

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.smartlife.app.R

class SecureDocumentViewActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TITLE = "doc_title"
        const val EXTRA_DATA = "doc_data"
        const val EXTRA_NOTES = "doc_notes"
        const val EXTRA_TYPE = "doc_type"
        const val EXTRA_IMAGE_URL = "doc_image_url"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_secure_document_view)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Berkas Aman"

        // Show password dialog immediately
        showPasswordDialog()
    }

    private fun showPasswordDialog() {
        val inputLayout = layoutInflater.inflate(R.layout.dialog_password_input, null)
        val etPassword = inputLayout.findViewById<EditText>(R.id.et_password)

        AlertDialog.Builder(this)
            .setTitle("🔐 Masukkan Kata Sandi")
            .setMessage("Masukkan kata sandi akun Anda untuk melihat berkas penting ini.")
            .setView(inputLayout)
            .setCancelable(false)
            .setPositiveButton("Buka") { _, _ ->
                val password = etPassword.text.toString()
                if (password.isNotEmpty()) {
                    authenticateAndShow(password)
                } else {
                    showPasswordDialog()
                }
            }
            .setNegativeButton("Batal") { _, _ -> finish() }
            .show()
    }

    private fun authenticateAndShow(password: String) {
        val user = FirebaseAuth.getInstance().currentUser ?: run { finish(); return }
        val email = user.email ?: run { finish(); return }

        val credential = EmailAuthProvider.getCredential(email, password)
        user.reauthenticate(credential)
            .addOnSuccessListener {
                // Password correct — show document
                showDocumentContent()
            }
            .addOnFailureListener {
                AlertDialog.Builder(this)
                    .setTitle("❌ Kata Sandi Salah")
                    .setMessage("Kata sandi tidak sesuai. Silakan coba lagi.")
                    .setPositiveButton("Coba Lagi") { _, _ -> showPasswordDialog() }
                    .setNegativeButton("Batal") { _, _ -> finish() }
                    .show()
            }
    }

    private fun showDocumentContent() {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "-"
        val data = intent.getStringExtra(EXTRA_DATA) ?: "-"
        val notes = intent.getStringExtra(EXTRA_NOTES) ?: ""
        val type = intent.getStringExtra(EXTRA_TYPE) ?: ""
        val imageUrl = intent.getStringExtra(EXTRA_IMAGE_URL) ?: ""

        supportActionBar?.title = title

        // Show content views
        val tvType = findViewById<TextView>(R.id.tv_doc_type)
        val tvTitle = findViewById<TextView>(R.id.tv_doc_title)
        val tvData = findViewById<TextView>(R.id.tv_doc_data)
        val tvNotes = findViewById<TextView>(R.id.tv_doc_notes)
        val ivImage = findViewById<ImageView>(R.id.iv_doc_image)
        val lockOverlay = findViewById<View>(R.id.lock_overlay)

        lockOverlay?.visibility = View.GONE
        tvType?.text = type
        tvTitle?.text = title
        tvData?.text = data
        tvNotes?.text = if (notes.isNotEmpty()) notes else "Tidak ada catatan."

        if (imageUrl.isNotEmpty()) {
            ivImage?.visibility = View.VISIBLE
            Glide.with(this).load(imageUrl).placeholder(R.drawable.ic_profile).into(ivImage!!)
        } else {
            ivImage?.visibility = View.GONE
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { finish(); return true }
        return super.onOptionsItemSelected(item)
    }
}
