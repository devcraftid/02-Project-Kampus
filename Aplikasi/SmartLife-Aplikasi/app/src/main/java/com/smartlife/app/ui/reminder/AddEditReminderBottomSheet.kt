package com.smartlife.app.ui.reminder

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.firebase.Timestamp
import com.smartlife.app.data.model.Reminder
import com.smartlife.app.databinding.BottomSheetAddEditReminderBinding
import java.util.*

class AddEditReminderBottomSheet(
    private val reminder: Reminder?,
    private val onSave: (Reminder) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetAddEditReminderBinding? = null
    private val binding get() = _binding!!
    private var selectedDateTime: Calendar? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = BottomSheetAddEditReminderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvTitle.text = if (reminder == null) getString(com.smartlife.app.R.string.add_reminder) else getString(com.smartlife.app.R.string.edit_reminder)

        reminder?.let {
            binding.etTitle.setText(it.title)
            binding.etDescription.setText(it.description)
            val typeIdx = resources.getStringArray(com.smartlife.app.R.array.reminder_types).indexOf(it.type)
            if (typeIdx >= 0) binding.spinnerType.setSelection(typeIdx)
            it.dateTime?.let { ts ->
                selectedDateTime = Calendar.getInstance().apply { time = ts.toDate() }
                updateDateTimeText()
            }
        }

        binding.btnPickDateTime.setOnClickListener {
            val cal = selectedDateTime ?: Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, y, m, d ->
                TimePickerDialog(requireContext(), { _, h, min ->
                    selectedDateTime = Calendar.getInstance().apply { set(y, m, d, h, min, 0) }
                    updateDateTimeText()
                }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            if (title.isEmpty()) { binding.tilTitle.error = getString(com.smartlife.app.R.string.error_field_empty); return@setOnClickListener }
            val saved = (reminder ?: Reminder()).copy(
                title = title,
                description = binding.etDescription.text.toString().trim(),
                type = binding.spinnerType.selectedItem.toString(),
                dateTime = selectedDateTime?.let { Timestamp(it.time) }
            )
            onSave(saved)
            dismiss()
        }
    }

    private fun updateDateTimeText() {
        selectedDateTime?.let {
            val sdf = java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            binding.btnPickDateTime.text = sdf.format(it.time)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
