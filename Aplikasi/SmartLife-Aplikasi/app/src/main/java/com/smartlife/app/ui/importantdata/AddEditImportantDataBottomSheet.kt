package com.smartlife.app.ui.importantdata

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import com.smartlife.app.data.firebase.FirebaseManager
import com.smartlife.app.data.model.ImportantDocument
import com.smartlife.app.databinding.BottomSheetAddEditImportantDataBinding
import com.smartlife.app.util.gone
import com.smartlife.app.util.visible

class AddEditImportantDataBottomSheet(
    private val document: ImportantDocument?,
    private val onSave: (ImportantDocument) -> Unit
) : BottomSheetDialogFragment() {
    private var _binding: BottomSheetAddEditImportantDataBinding? = null
    private val binding get() = _binding!!
    private var selectedImageUri: Uri? = null
    private var existingImageUrl: String = document?.imageUrl ?: ""

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            binding.ivImageUploadPreview.visible()
            Glide.with(this).load(it).into(binding.ivImageUploadPreview)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = BottomSheetAddEditImportantDataBinding.inflate(inflater, container, false); return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvTitleBottomSheet.text = if (document == null) "Tambah Data Penting" else "Edit Data Penting"

        document?.let {
            binding.etTitle.setText(it.title)
            binding.etData.setText(it.data)
            binding.etNotes.setText(it.notes)
            val typeIdx = resources.getStringArray(com.smartlife.app.R.array.document_types).indexOf(it.type)
            if (typeIdx >= 0) binding.spinnerType.setSelection(typeIdx)
            // Load existing image if any
            if (it.imageUrl.isNotEmpty()) {
                binding.ivImageUploadPreview.visible()
                Glide.with(this).load(it.imageUrl).into(binding.ivImageUploadPreview)
            }
        }

        binding.btnUploadImage.setOnClickListener { pickImage.launch("image/*") }
        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnSave.setOnClickListener { saveDocument() }
    }

    private fun saveDocument() {
        val title = binding.etTitle.text.toString().trim()
        val data = binding.etData.text.toString().trim()
        if (title.isEmpty() || data.isEmpty()) {
            if (title.isEmpty()) binding.tilTitle.error = "Wajib diisi"
            if (data.isEmpty()) binding.tilData.error = "Wajib diisi"
            return
        }

        binding.btnSave.isEnabled = false
        binding.btnSave.text = "Menyimpan..."

        val imageUri = selectedImageUri
        if (imageUri != null) {
            try {
                // Save image locally to device memory
                val localPath = com.smartlife.app.util.ImageUtils.saveImageToLocal(requireContext(), imageUri, "doc")
                saveToFirestore(title, data, localPath)
            } catch (e: Exception) {
                // If it fails, save without image
                saveToFirestore(title, data, existingImageUrl)
            }
        } else {
            saveToFirestore(title, data, existingImageUrl)
        }
    }

    private fun saveToFirestore(title: String, data: String, imageUrl: String) {
        val saved = (document ?: ImportantDocument()).copy(
            title = title,
            type = binding.spinnerType.selectedItem.toString(),
            data = data,
            notes = binding.etNotes.text.toString().trim(),
            imageUrl = imageUrl
        )
        onSave(saved)
        dismiss()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
