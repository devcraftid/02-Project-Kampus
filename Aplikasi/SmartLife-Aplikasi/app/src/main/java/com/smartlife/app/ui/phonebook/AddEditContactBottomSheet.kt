package com.smartlife.app.ui.phonebook

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.smartlife.app.data.model.Contact
import com.smartlife.app.databinding.BottomSheetAddEditContactBinding

class AddEditContactBottomSheet(
    private val contact: Contact?,
    private val onSave: (Contact) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetAddEditContactBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetAddEditContactBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.tvTitle.text = if (contact == null) "Tambah Kontak" else "Edit Kontak"

        contact?.let {
            binding.etName.setText(it.name)
            binding.etPhone.setText(it.phoneNumber)
            binding.etRelation.setText(it.relation)
        }

        binding.btnCancel.setOnClickListener { dismiss() }

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val relation = binding.etRelation.text.toString().trim()

            if (name.isEmpty()) {
                binding.tilName.error = "Masukkan nama"
                return@setOnClickListener
            }
            if (phone.isEmpty()) {
                binding.tilPhone.error = "Masukkan nomor"
                return@setOnClickListener
            }

            val saved = (contact ?: Contact()).copy(
                name = name,
                phoneNumber = phone,
                relation = relation
            )
            onSave(saved)
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
