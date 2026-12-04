package com.smartlife.app.ui.finance

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.firebase.Timestamp
import com.smartlife.app.data.model.Transaction
import com.smartlife.app.databinding.BottomSheetAddEditTransactionBinding
import java.util.*

class AddEditTransactionBottomSheet(
    private val transaction: Transaction?,
    private val onSave: (Transaction) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetAddEditTransactionBinding? = null
    private val binding get() = _binding!!
    private var selectedDate: Calendar = Calendar.getInstance()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = BottomSheetAddEditTransactionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvTitle.text = if (transaction == null) "Tambah Transaksi" else "Edit Transaksi"

        transaction?.let {
            binding.etAmount.setText(it.amount.toLong().toString())
            binding.etNotes.setText(it.notes)
            val typeIdx = listOf("Pemasukan", "Pengeluaran").indexOf(it.type)
            if (typeIdx >= 0) binding.spinnerType.setSelection(typeIdx)
            val catIdx = resources.getStringArray(com.smartlife.app.R.array.categories_finance).indexOf(it.category)
            if (catIdx >= 0) binding.spinnerCategory.setSelection(catIdx)
            selectedDate = Calendar.getInstance().apply { time = it.date.toDate() }
            updateDateText()
        }

        binding.btnPickDate.setOnClickListener {
            DatePickerDialog(requireContext(), { _, y, m, d ->
                selectedDate = Calendar.getInstance().apply { set(y, m, d) }
                updateDateText()
            }, selectedDate.get(Calendar.YEAR), selectedDate.get(Calendar.MONTH), selectedDate.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnSave.setOnClickListener {
            val amountStr = binding.etAmount.text.toString().trim()
            if (amountStr.isEmpty()) { binding.tilAmount.error = "Masukkan nominal"; return@setOnClickListener }
            val saved = (transaction ?: Transaction()).copy(
                type = binding.spinnerType.selectedItem.toString(),
                amount = amountStr.toDoubleOrNull() ?: 0.0,
                category = binding.spinnerCategory.selectedItem.toString(),
                date = Timestamp(selectedDate.time),
                notes = binding.etNotes.text.toString().trim()
            )
            onSave(saved)
            dismiss()
        }
    }

    private fun updateDateText() {
        val sdf = java.text.SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        binding.btnPickDate.text = sdf.format(selectedDate.time)
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
