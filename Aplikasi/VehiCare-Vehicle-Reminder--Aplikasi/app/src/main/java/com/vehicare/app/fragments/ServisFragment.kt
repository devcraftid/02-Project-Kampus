package com.vehicare.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import android.app.DatePickerDialog
import java.util.Calendar
import com.vehicare.app.viewmodels.ReminderViewModel
import com.vehicare.app.models.Reminder
import com.vehicare.app.utils.AlarmScheduler
import com.vehicare.app.adapters.ServisAdapter
import com.vehicare.app.databinding.FragmentServisBinding
import com.vehicare.app.models.Servis
import com.vehicare.app.viewmodels.ServisViewModel
import com.vehicare.app.viewmodels.KendaraanViewModel
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import java.util.UUID

class ServisFragment : Fragment() {

    private var _binding: FragmentServisBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ServisViewModel by viewModels()
    private lateinit var adapter: ServisAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentServisBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val reminderViewModel: ReminderViewModel by viewModels()

        adapter = ServisAdapter(
            onItemClick = { servis ->
                showServisDetailDialog(servis)
            },
            onItemLongClick = { servis ->
                showOptionsDialog(servis, reminderViewModel)
            }
        )
        binding.rvServis.layoutManager = LinearLayoutManager(requireContext())
        binding.rvServis.adapter = adapter

        viewModel.servisList.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            binding.emptyStateLayout.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.fabAddServis.setOnClickListener {
            showAddServisDialog(null, reminderViewModel)
        }
    }

    private fun showServisDetailDialog(servis: Servis) {
        val sdf = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale("id", "ID"))
        val dateStr = sdf.format(java.util.Date(servis.tanggalServis))
        
        val message = """
            Jenis Servis: ${servis.jenisServis}
            Bengkel: ${servis.bengkel}
            Kilometer: ${servis.kilometer} KM
            Biaya: Rp ${servis.biaya.toLong()}
            Tanggal Servis: $dateStr
            Catatan: ${servis.catatan}
        """.trimIndent()
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Detail Servis")
            .setMessage(message)
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun showOptionsDialog(servis: Servis, reminderViewModel: ReminderViewModel) {
        val options = arrayOf("Edit", "Hapus")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Opsi Servis")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> showAddServisDialog(servis, reminderViewModel)
                    1 -> confirmDelete(servis)
                }
            }
            .show()
    }

    private fun confirmDelete(servis: Servis) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Servis")
            .setMessage("Apakah Anda yakin ingin menghapus data servis ini?")
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.deleteServis(servis.id)
                // Hapus alarm
                AlarmScheduler.cancelAlarm(requireContext(), servis.id.hashCode())
                Toast.makeText(requireContext(), "Servis & Alarm Dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showAddServisDialog(servisToEdit: Servis?, reminderViewModel: ReminderViewModel) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(com.vehicare.app.R.layout.dialog_add_servis, null)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .create()

        val etJenisServis = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etJenisServis)
        val etKilometer = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etKilometer)
        val etBengkel = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etBengkel)
        val etBiaya = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etBiaya)
        val etCatatan = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etCatatan)
        val btnPilihTanggal = dialogView.findViewById<Button>(com.vehicare.app.R.id.btnPilihTanggal)
        val tvPilihKendaraan = dialogView.findViewById<AutoCompleteTextView>(com.vehicare.app.R.id.tvPilihKendaraan)

        val kendaraanViewModel: KendaraanViewModel by viewModels()
        var kendaraanNames = listOf<String>()
        kendaraanViewModel.kendaraanList.observe(viewLifecycleOwner) { list ->
            kendaraanNames = list.map { "${it.namaKendaraan} (${it.platNomor})" }
            val adapterDropdown = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, kendaraanNames)
            tvPilihKendaraan.setAdapter(adapterDropdown)
        }

        var selectedDateMillis: Long = 0

        btnPilihTanggal.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePickerDialog = DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth, 9, 0, 0) // Set ke jam 9 pagi
                    selectedDateMillis = calendar.timeInMillis
                    btnPilihTanggal.text = "$dayOfMonth/${month + 1}/$year"
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.show()
        }

        if (servisToEdit != null) {
            etJenisServis.setText(servisToEdit.jenisServis)
            etBengkel.setText(servisToEdit.bengkel)
            etKilometer.setText(servisToEdit.kilometer.toString())
            etBiaya.setText(servisToEdit.biaya.toLong().toString())
            etCatatan.setText(servisToEdit.catatan)
            tvPilihKendaraan.setText(servisToEdit.kendaraanId, false)
            
            selectedDateMillis = servisToEdit.tanggalServis
            val calendar = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
            btnPilihTanggal.text = "${calendar.get(Calendar.DAY_OF_MONTH)}/${calendar.get(Calendar.MONTH) + 1}/${calendar.get(Calendar.YEAR)}"
        }

        dialogView.findViewById<Button>(com.vehicare.app.R.id.btnCancel).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(com.vehicare.app.R.id.btnSave).setOnClickListener {
            val jenis = etJenisServis.text.toString().trim()
            val selectedKendaraan = tvPilihKendaraan.text.toString().trim()
            
            if (jenis.isEmpty() || selectedDateMillis == 0L || selectedKendaraan.isEmpty()) {
                Toast.makeText(requireContext(), "Jenis Servis, Kendaraan dan Tanggal wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val kilometer = etKilometer.text.toString().toIntOrNull() ?: 0
            val biaya = etBiaya.text.toString().toDoubleOrNull() ?: 0.0
            val bengkel = etBengkel.text.toString().trim()
            val catatan = etCatatan.text.toString().trim()

            val servisId = servisToEdit?.id ?: UUID.randomUUID().toString()

            val newServis = Servis(
                id = servisId,
                kendaraanId = selectedKendaraan,
                jenisServis = jenis,
                bengkel = bengkel,
                kilometer = kilometer,
                biaya = biaya,
                tanggalServis = selectedDateMillis,
                catatan = catatan
            )
            
            if (servisToEdit == null) {
                viewModel.addServis(newServis)

                val newReminder = Reminder(
                    id = UUID.randomUUID().toString(),
                    kendaraanId = selectedKendaraan,
                    kategori = "Servis Berikutnya ($jenis)",
                    tanggalJatuhTempo = selectedDateMillis + (90L * 24 * 60 * 60 * 1000),
                    status = "Aman",
                    judul = "Pengingat Servis",
                    deskripsi = "Waktunya untuk Servis $jenis."
                )
                reminderViewModel.addReminder(newReminder)
                
                Toast.makeText(requireContext(), "Servis ditambahkan", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.updateServis(newServis)
                Toast.makeText(requireContext(), "Servis diperbarui", Toast.LENGTH_SHORT).show()
            }

            val nextServisTime = selectedDateMillis + (90L * 24 * 60 * 60 * 1000)
            
            val notifId = servisId.hashCode()
            AlarmScheduler.scheduleAlarm(requireContext(), nextServisTime, "Pengingat Servis", "Waktunya untuk Servis $jenis.", notifId)

            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
