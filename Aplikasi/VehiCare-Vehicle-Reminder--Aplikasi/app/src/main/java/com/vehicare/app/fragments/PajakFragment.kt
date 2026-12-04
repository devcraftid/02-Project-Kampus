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
import android.widget.RadioGroup
import android.widget.Toast
import android.app.DatePickerDialog
import java.util.Calendar
import com.vehicare.app.viewmodels.ReminderViewModel
import com.vehicare.app.models.Reminder
import com.vehicare.app.utils.AlarmScheduler
import com.vehicare.app.adapters.PajakAdapter
import com.vehicare.app.databinding.FragmentPajakBinding
import com.vehicare.app.models.Pajak
import com.vehicare.app.viewmodels.PajakViewModel
import com.vehicare.app.viewmodels.KendaraanViewModel
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import java.util.UUID

class PajakFragment : Fragment() {

    private var _binding: FragmentPajakBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PajakViewModel by viewModels()
    private lateinit var adapter: PajakAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPajakBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val reminderViewModel: ReminderViewModel by viewModels()

        adapter = PajakAdapter(
            onItemClick = { pajak ->
                showPajakDetailDialog(pajak)
            },
            onItemLongClick = { pajak ->
                showOptionsDialog(pajak, reminderViewModel)
            }
        )
        binding.rvPajak.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPajak.adapter = adapter

        viewModel.pajakList.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            binding.emptyStateLayout.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.fabAddPajak.setOnClickListener {
            showAddPajakDialog(null, reminderViewModel)
        }
    }

    private fun showPajakDetailDialog(pajak: Pajak) {
        val sdf = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale("id", "ID"))
        val dateStr = sdf.format(java.util.Date(pajak.tanggalJatuhTempo))
        
        val message = """
            Jenis Pajak: ${pajak.jenisPajak}
            Nominal: Rp ${pajak.nominal.toLong()}
            Jatuh Tempo: $dateStr
            Status: ${pajak.status}
            Catatan: ${pajak.catatan}
        """.trimIndent()
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Detail Pajak")
            .setMessage(message)
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun showOptionsDialog(pajak: Pajak, reminderViewModel: ReminderViewModel) {
        val options = arrayOf("Edit", "Hapus")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Opsi Pajak")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> showAddPajakDialog(pajak, reminderViewModel)
                    1 -> confirmDelete(pajak)
                }
            }
            .show()
    }

    private fun confirmDelete(pajak: Pajak) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Pajak")
            .setMessage("Apakah Anda yakin ingin menghapus data pajak ini?")
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.deletePajak(pajak.id)
                // Hapus alarm
                AlarmScheduler.cancelAlarm(requireContext(), pajak.id.hashCode())
                Toast.makeText(requireContext(), "Pajak & Alarm Dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showAddPajakDialog(pajakToEdit: Pajak?, reminderViewModel: ReminderViewModel) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(com.vehicare.app.R.layout.dialog_add_pajak, null)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .create()

        val rgJenisPajak = dialogView.findViewById<RadioGroup>(com.vehicare.app.R.id.rgJenisPajak)
        val etNominal = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etNominal)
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

        if (pajakToEdit != null) {
            etNominal.setText(pajakToEdit.nominal.toLong().toString())
            etCatatan.setText(pajakToEdit.catatan)
            tvPilihKendaraan.setText(pajakToEdit.kendaraanId, false) // false to not trigger dropdown filtering
            if (pajakToEdit.jenisPajak == "Pajak 5 Tahunan") {
                rgJenisPajak.check(com.vehicare.app.R.id.rbLimaTahunan)
            }
            selectedDateMillis = pajakToEdit.tanggalJatuhTempo
            val calendar = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
            btnPilihTanggal.text = "${calendar.get(Calendar.DAY_OF_MONTH)}/${calendar.get(Calendar.MONTH) + 1}/${calendar.get(Calendar.YEAR)}"
        }

        dialogView.findViewById<Button>(com.vehicare.app.R.id.btnCancel).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(com.vehicare.app.R.id.btnSave).setOnClickListener {
            val nominalStr = etNominal.text.toString().trim()
            val selectedKendaraan = tvPilihKendaraan.text.toString().trim()
            
            if (nominalStr.isEmpty() || selectedDateMillis == 0L || selectedKendaraan.isEmpty()) {
                Toast.makeText(requireContext(), "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val nominal = nominalStr.toDoubleOrNull() ?: 0.0
            val jenis = if (rgJenisPajak.checkedRadioButtonId == com.vehicare.app.R.id.rbTahunan) "Pajak Tahunan" else "Pajak 5 Tahunan"
            val catatan = etCatatan.text.toString().trim()

            val pajakId = pajakToEdit?.id ?: UUID.randomUUID().toString()

            val newPajak = Pajak(
                id = pajakId,
                kendaraanId = selectedKendaraan,
                jenisPajak = jenis,
                nominal = nominal,
                tanggalJatuhTempo = selectedDateMillis,
                status = "Belum Dibayar",
                catatan = catatan
            )
            
            if (pajakToEdit == null) {
                viewModel.addPajak(newPajak)
                
                // Tambahkan Reminder object ke ReminderFragment
                val newReminder = Reminder(
                    id = UUID.randomUUID().toString(),
                    kendaraanId = "Semua Kendaraan",
                    kategori = jenis,
                    tanggalJatuhTempo = selectedDateMillis,
                    status = "Aman",
                    judul = "Pengingat $jenis",
                    deskripsi = "Jatuh tempo pada ${btnPilihTanggal.text}. Harap segera bayar."
                )
                reminderViewModel.addReminder(newReminder)
                
                Toast.makeText(requireContext(), "Pajak ditambahkan", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.updatePajak(newPajak)
                Toast.makeText(requireContext(), "Pajak diperbarui", Toast.LENGTH_SHORT).show()
            }

            // Buat Reminder dan Jadwalkan Alarm H-3 (dikurangi 3 hari)
            val reminderTime = selectedDateMillis - (3L * 24 * 60 * 60 * 1000)
            
            // Jadwalkan alarm menggunakan hashcode dari ID Pajak agar mudah dibatalkan
            val notifId = pajakId.hashCode()
            AlarmScheduler.scheduleAlarm(requireContext(), reminderTime, "Pengingat $jenis", "Jatuh tempo pada ${btnPilihTanggal.text}. Harap segera bayar.", notifId)

            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
