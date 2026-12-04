package com.smartlife.app.ui.activity

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.firebase.Timestamp
import com.smartlife.app.data.model.Activity
import com.smartlife.app.databinding.BottomSheetAddEditActivityBinding
import java.util.*

class AddEditActivityBottomSheet(
    private val activity: Activity?,
    private val onSave: (Activity) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetAddEditActivityBinding? = null
    private val binding get() = _binding!!
    private var selectedDeadline: Calendar? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = BottomSheetAddEditActivityBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvTitle.text = if (activity == null) getString(com.smartlife.app.R.string.add_activity)
        else getString(com.smartlife.app.R.string.edit_activity)

        // Pre-fill if editing
        activity?.let {
            binding.etTitle.setText(it.title)
            binding.etDescription.setText(it.description)
            binding.spinnerCategory.setSelection(getCategoryIndex(it.category))
            binding.spinnerPriority.setSelection(getPriorityIndex(it.priority))
            binding.spinnerRepeat.setSelection(getRepeatIndex(it.repeat))
            binding.spinnerReminder.setSelection(getReminderIndex(it.reminderOption))
            it.deadline?.let { ts ->
                selectedDeadline = Calendar.getInstance().apply { time = ts.toDate() }
                updateDeadlineText()
            }
        }

        binding.btnPickDeadline.setOnClickListener { showDateTimePicker { cal -> 
            selectedDeadline = cal
            updateDeadlineText() 
        } }

        binding.btnCancel.setOnClickListener { dismiss() }

        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val description = binding.etDescription.text.toString().trim()
            
            var hasError = false

            if (title.isEmpty()) {
                binding.tilTitle.error = getString(com.smartlife.app.R.string.error_field_empty)
                hasError = true
            } else binding.tilTitle.error = null

            if (description.isEmpty()) {
                hasError = true
            }

            if (selectedDeadline == null) {
                hasError = true
            }

            if (hasError) {
                android.widget.Toast.makeText(requireContext(), "Semua kolom wajib diisi!", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val category = binding.spinnerCategory.selectedItem.toString()
            val priority = binding.spinnerPriority.selectedItem.toString()
            val repeat = binding.spinnerRepeat.selectedItem.toString()
            val reminderOption = binding.spinnerReminder.selectedItem.toString()
            
            val deadlineCal = selectedDeadline!!
            val deadline = Timestamp(deadlineCal.time)
            
            val reminderTimeMs = when (reminderOption) {
                "15 menit sebelumnya" -> deadlineCal.timeInMillis - (15 * 60 * 1000)
                "30 menit sebelumnya" -> deadlineCal.timeInMillis - (30 * 60 * 1000)
                "1 jam sebelumnya" -> deadlineCal.timeInMillis - (60 * 60 * 1000)
                else -> deadlineCal.timeInMillis
            }
            val reminderTime = Timestamp(Date(reminderTimeMs))

            val saved = (activity ?: Activity()).copy(
                title = title,
                description = description,
                category = category,
                priority = priority,
                status = activity?.status ?: "Belum Dimulai", // Preserve status or default to Belum Dimulai
                deadline = deadline,
                reminderOption = reminderOption,
                reminderTime = reminderTime,
                repeat = repeat
            )
            onSave(saved)
            
            // Schedule an alarm if reminder time is in the future
            if (reminderTimeMs > System.currentTimeMillis()) {
                com.smartlife.app.service.ReminderAlarmReceiver.scheduleReminder(
                    requireContext(),
                    saved.id.ifEmpty { UUID.randomUUID().toString() },
                    reminderTimeMs,
                    "Pengingat Aktivitas: $title",
                    description
                )
            }
            
            dismiss()
        }
    }

    private fun showDateTimePicker(onSelected: (Calendar) -> Unit) {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                TimePickerDialog(
                    requireContext(),
                    { _, hour, minute ->
                        val selected = Calendar.getInstance().apply {
                            set(year, month, day, hour, minute, 0)
                        }
                        onSelected(selected)
                    },
                    cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true
                ).show()
            },
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun updateDeadlineText() {
        selectedDeadline?.let {
            val sdf = java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            binding.btnPickDeadline.text = sdf.format(it.time)
        }
    }

    private fun getCategoryIndex(cat: String) = listOf("Kuliah", "Pekerjaan", "Pribadi", "Lainnya").indexOf(cat).coerceAtLeast(0)
    private fun getPriorityIndex(p: String) = listOf("Tinggi", "Sedang", "Rendah").indexOf(p).coerceAtLeast(0)
    private fun getRepeatIndex(r: String) = listOf("Tidak", "Harian", "Mingguan", "Bulanan").indexOf(r).coerceAtLeast(0)
    private fun getReminderIndex(r: String) = listOf("Tepat waktu", "15 menit sebelumnya", "30 menit sebelumnya", "1 jam sebelumnya").indexOf(r).coerceAtLeast(0)

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
