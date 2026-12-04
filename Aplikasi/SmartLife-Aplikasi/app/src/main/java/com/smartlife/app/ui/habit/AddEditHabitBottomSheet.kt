package com.smartlife.app.ui.habit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.smartlife.app.data.model.Habit
import com.smartlife.app.databinding.BottomSheetAddEditHabitBinding

class AddEditHabitBottomSheet(
    private val habit: Habit?,
    private val onSave: (Habit) -> Unit
) : BottomSheetDialogFragment() {
    private var _binding: BottomSheetAddEditHabitBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = BottomSheetAddEditHabitBinding.inflate(inflater, container, false); return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvTitle.text = if (habit == null) "Tambah Habit" else "Edit Habit"
        habit?.let {
            binding.etName.setText(it.name)
            binding.etTarget.setText(it.targetPerDay.toString())
            val typeIdx = resources.getStringArray(com.smartlife.app.R.array.habit_types).indexOf(it.type)
            if (typeIdx >= 0) binding.spinnerType.setSelection(typeIdx)
            val unitIdx = resources.getStringArray(com.smartlife.app.R.array.habit_units).indexOf(it.unit)
            if (unitIdx >= 0) binding.spinnerUnit.setSelection(unitIdx)
        }
        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            if (name.isEmpty()) { binding.tilName.error = "Masukkan nama habit"; return@setOnClickListener }
            val saved = (habit ?: Habit()).copy(
                name = name,
                type = binding.spinnerType.selectedItem.toString(),
                targetPerDay = binding.etTarget.text.toString().toIntOrNull() ?: 1,
                unit = binding.spinnerUnit.selectedItem.toString()
            )
            onSave(saved); dismiss()
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
