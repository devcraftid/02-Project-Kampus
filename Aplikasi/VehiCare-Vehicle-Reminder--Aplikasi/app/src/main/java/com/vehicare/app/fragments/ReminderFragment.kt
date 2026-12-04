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
import java.util.UUID
import com.vehicare.app.databinding.FragmentReminderBinding
import com.vehicare.app.adapters.ReminderAdapter
import com.vehicare.app.viewmodels.ReminderViewModel
import com.vehicare.app.models.Reminder
import com.vehicare.app.utils.AlarmScheduler

class ReminderFragment : Fragment() {

    private var _binding: FragmentReminderBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReminderViewModel by viewModels()
    private lateinit var adapter: ReminderAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReminderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        adapter = ReminderAdapter(
            onItemClick = { reminder ->
                showReminderDetailDialog(reminder)
            },
            onItemLongClick = { reminder ->
                showOptionsDialog(reminder)
            }
        )
        binding.rvReminder.layoutManager = LinearLayoutManager(requireContext())
        binding.rvReminder.adapter = adapter

        viewModel.reminderList.observe(viewLifecycleOwner) { list ->
            // Sort by tanggal jatuh tempo (terdekat dulu)
            val sortedList = list.sortedBy { it.tanggalJatuhTempo }
            adapter.submitList(sortedList)
            binding.emptyStateLayout.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.fabAddReminder.setOnClickListener {
            showAddReminderDialog(null)
        }
    }

    private fun showReminderDetailDialog(reminder: Reminder) {
        val sdf = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale("id", "ID"))
        val dateStr = sdf.format(java.util.Date(reminder.tanggalJatuhTempo))
        
        val message = """
            Kategori: ${reminder.kategori}
            Judul: ${reminder.judul}
            Jatuh Tempo: $dateStr
            Status: ${reminder.status}
            Deskripsi: ${reminder.deskripsi}
        """.trimIndent()
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Detail Pengingat")
            .setMessage(message)
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun showOptionsDialog(reminder: Reminder) {
        val options = arrayOf("Edit", "Hapus")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Opsi Pengingat")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> showAddReminderDialog(reminder)
                    1 -> confirmDelete(reminder)
                }
            }
            .show()
    }

    private fun confirmDelete(reminder: Reminder) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Pengingat")
            .setMessage("Apakah Anda yakin ingin menghapus pengingat ini?")
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.deleteReminder(reminder.id)
                // Hapus alarm
                AlarmScheduler.cancelAlarm(requireContext(), reminder.id.hashCode())
                Toast.makeText(requireContext(), "Pengingat & Alarm Dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showAddReminderDialog(reminderToEdit: Reminder?) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(com.vehicare.app.R.layout.dialog_add_reminder, null)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .create()

        val etJudul = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etJudul)
        val etKategori = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etKategori)
        val etDeskripsi = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etDeskripsi)
        val btnPilihTanggal = dialogView.findViewById<Button>(com.vehicare.app.R.id.btnPilihTanggal)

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

        if (reminderToEdit != null) {
            etJudul.setText(reminderToEdit.judul)
            etKategori.setText(reminderToEdit.kategori)
            etDeskripsi.setText(reminderToEdit.deskripsi)
            selectedDateMillis = reminderToEdit.tanggalJatuhTempo
            val calendar = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
            btnPilihTanggal.text = "${calendar.get(Calendar.DAY_OF_MONTH)}/${calendar.get(Calendar.MONTH) + 1}/${calendar.get(Calendar.YEAR)}"
        }

        dialogView.findViewById<Button>(com.vehicare.app.R.id.btnCancel).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(com.vehicare.app.R.id.btnSave).setOnClickListener {
            val judul = etJudul.text.toString().trim()
            val kategori = etKategori.text.toString().trim()
            
            if (judul.isEmpty() || selectedDateMillis == 0L) {
                Toast.makeText(requireContext(), "Judul dan Tanggal wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val deskripsi = etDeskripsi.text.toString().trim()
            val reminderId = reminderToEdit?.id ?: UUID.randomUUID().toString()

            val newReminder = Reminder(
                id = reminderId,
                kendaraanId = "Semua Kendaraan",
                kategori = if (kategori.isEmpty()) "Lainnya" else kategori,
                tanggalJatuhTempo = selectedDateMillis,
                status = "Aman",
                judul = judul,
                deskripsi = deskripsi
            )
            
            if (reminderToEdit == null) {
                viewModel.addReminder(newReminder)
                Toast.makeText(requireContext(), "Pengingat ditambahkan", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.updateReminder(newReminder)
                Toast.makeText(requireContext(), "Pengingat diperbarui", Toast.LENGTH_SHORT).show()
            }

            // Jadwalkan alarm tepat pada tanggal tersebut
            val notifId = reminderId.hashCode()
            AlarmScheduler.scheduleAlarm(requireContext(), selectedDateMillis, newReminder.judul, newReminder.deskripsi, notifId)

            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
