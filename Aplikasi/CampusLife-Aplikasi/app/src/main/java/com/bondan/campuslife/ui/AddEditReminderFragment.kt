package com.bondan.campuslife.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bondan.campuslife.CampusLifeApplication
import com.bondan.campuslife.R
import com.bondan.campuslife.data.local.entity.Reminder
import com.bondan.campuslife.databinding.FragmentAddEditReminderBinding
import com.bondan.campuslife.ui.viewmodel.ReminderViewModel
import com.bondan.campuslife.ui.viewmodel.ReminderViewModelFactory
import com.bondan.campuslife.worker.AlarmScheduler
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddEditReminderFragment : Fragment() {

    private var _binding: FragmentAddEditReminderBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReminderViewModel by viewModels {
        ReminderViewModelFactory((requireActivity().application as CampusLifeApplication).repository)
    }

    private var reminderIdToEdit: Int? = null
    private var isEditMode = false
    private var currentReminder: Reminder? = null

    private val calendar = Calendar.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddEditReminderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        reminderIdToEdit = arguments?.getInt("reminderId")
        isEditMode = reminderIdToEdit != null && reminderIdToEdit != 0

        setupDropdowns()
        setupListeners()

        if (isEditMode) {
            binding.toolbar.title = "Edit Reminder"
            loadReminderData()
        }
    }

    private fun setupDropdowns() {
        val jenisPerkuliahan = listOf("Jadwal Kuliah", "Deadline Tugas", "Presentasi", "Praktikum", "UTS", "UAS", "Seminar", "Sidang", "Bimbingan Dosen", "Lainnya")
        val jenisPribadi = listOf("Meeting", "Olahraga", "Belanja", "Bayar Tagihan", "Bayar Kos", "Kesehatan", "Ulang Tahun", "Janji", "Target Harian", "Lainnya")
        
        fun updateJenisDropdown(isPerkuliahan: Boolean) {
            val list = if (isPerkuliahan) jenisPerkuliahan else jenisPribadi
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, list)
            binding.actJenis.setAdapter(adapter)
            binding.actJenis.setText(list.first(), false)
        }

        binding.rgKategori.setOnCheckedChangeListener { _, checkedId ->
            updateJenisDropdown(checkedId == R.id.rb_perkuliahan)
        }
        // Initialize
        updateJenisDropdown(binding.rbPerkuliahan.isChecked)

        val prioritasList = listOf("Tinggi", "Sedang", "Rendah")
        binding.actPrioritas.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, prioritasList))
        binding.actPrioritas.setText("Sedang", false)

        val pengingatList = listOf("Tepat waktu", "15 menit sebelumnya", "30 menit sebelumnya", "1 jam sebelumnya")
        binding.actPengingat.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, pengingatList))
        binding.actPengingat.setText("15 menit sebelumnya", false)

        val repeatList = listOf("Tidak", "Harian", "Mingguan", "Bulanan")
        binding.actRepeat.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, repeatList))
        binding.actRepeat.setText("Tidak", false)
    }

    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val sdfTime = SimpleDateFormat("HH:mm", Locale.getDefault())

        binding.etTanggal.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    binding.etTanggal.setText(sdfDate.format(calendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.etJam.setOnClickListener {
            TimePickerDialog(
                requireContext(),
                { _, hourOfDay, minute ->
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                    calendar.set(Calendar.MINUTE, minute)
                    binding.etJam.setText(sdfTime.format(calendar.time))
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            ).show()
        }

        binding.btnSimpan.setOnClickListener {
            saveReminder()
        }
    }

    private fun loadReminderData() {
        lifecycleScope.launch {
            val repository = (requireActivity().application as CampusLifeApplication).repository
            val reminder = repository.getReminderById(reminderIdToEdit!!).firstOrNull()
            
            reminder?.let {
                currentReminder = it
                binding.etJudul.setText(it.judul)
                
                if (it.kategori == "Perkuliahan") {
                    binding.rbPerkuliahan.isChecked = true
                } else {
                    binding.rbPribadi.isChecked = true
                }
                
                binding.actJenis.setText(it.jenis, false)
                binding.etTanggal.setText(it.tanggal)
                binding.etJam.setText(it.jam)
                binding.actPrioritas.setText(it.prioritas, false)
                binding.actPengingat.setText(it.pengingat, false)
                binding.actRepeat.setText(it.repeat, false)
                binding.etCatatan.setText(it.catatan)
                
                // Parse date for calendar
                try {
                    val dateParts = it.tanggal.split("-")
                    val timeParts = it.jam.split(":")
                    if (dateParts.size == 3 && timeParts.size == 2) {
                        calendar.set(dateParts[0].toInt(), dateParts[1].toInt() - 1, dateParts[2].toInt(),
                                     timeParts[0].toInt(), timeParts[1].toInt())
                    }
                } catch (e: Exception) {}
            }
        }
    }

    private fun saveReminder() {
        val judul = binding.etJudul.text.toString().trim()
        val kategori = if (binding.rbPerkuliahan.isChecked) "Perkuliahan" else "Pribadi"
        val jenis = binding.actJenis.text.toString()
        val tanggal = binding.etTanggal.text.toString()
        val jam = binding.etJam.text.toString()
        val prioritas = binding.actPrioritas.text.toString()
        val pengingat = binding.actPengingat.text.toString()
        val repeat = binding.actRepeat.text.toString()
        val catatan = binding.etCatatan.text.toString().trim()

        if (judul.isEmpty() || tanggal.isEmpty() || jam.isEmpty()) {
            Snackbar.make(binding.root, "Judul, Tanggal, dan Jam wajib diisi!", Snackbar.LENGTH_LONG).show()
            return
        }

        val newReminder = Reminder(
            id = if (isEditMode) currentReminder!!.id else 0,
            judul = judul,
            kategori = kategori,
            jenis = jenis,
            tanggal = tanggal,
            jam = jam,
            prioritas = prioritas,
            repeat = repeat,
            pengingat = pengingat,
            catatan = catatan,
            status = if (isEditMode) currentReminder!!.status else false,
            createdAt = if (isEditMode) currentReminder!!.createdAt else System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        val scheduler = AlarmScheduler(requireContext())

        if (isEditMode) {
            viewModel.updateReminder(newReminder)
            scheduler.scheduleAlarm(newReminder)
            Toast.makeText(context, "Reminder diperbarui", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        } else {
            viewModel.insertReminder(newReminder) { id ->
                val insertedReminder = newReminder.copy(id = id.toInt())
                scheduler.scheduleAlarm(insertedReminder)
            }
            Toast.makeText(context, "Reminder berhasil disimpan", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
