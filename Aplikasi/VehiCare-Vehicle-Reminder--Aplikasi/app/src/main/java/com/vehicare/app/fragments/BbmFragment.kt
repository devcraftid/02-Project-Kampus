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
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import java.util.Calendar
import com.vehicare.app.adapters.BbmAdapter
import com.vehicare.app.databinding.FragmentBbmBinding
import com.vehicare.app.models.BBM
import com.vehicare.app.viewmodels.BbmViewModel
import com.vehicare.app.viewmodels.KendaraanViewModel
import java.util.UUID

class BbmFragment : Fragment() {

    private var _binding: FragmentBbmBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BbmViewModel by viewModels()
    private lateinit var adapter: BbmAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBbmBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        adapter = BbmAdapter(
            onItemClick = { bbm ->
                showBbmDetailDialog(bbm)
            },
            onItemLongClick = { bbm ->
                showOptionsDialog(bbm)
            }
        )
        binding.rvBbm.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBbm.adapter = adapter

        viewModel.bbmList.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            binding.emptyStateLayout.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.fabAddBbm.setOnClickListener {
            showAddBbmDialog(null)
        }
    }

    private fun showBbmDetailDialog(bbm: BBM) {
        val sdf = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale("id", "ID"))
        val dateStr = sdf.format(java.util.Date(bbm.tanggal))
        
        // Format Rp
        val formatter = java.text.NumberFormat.getCurrencyInstance(java.util.Locale("id", "ID"))
        formatter.maximumFractionDigits = 0
        val formattedHargaPerLiter = formatter.format(bbm.hargaPerLiter).replace("Rp", "Rp ")
        val formattedTotal = formatter.format(bbm.totalHarga).replace("Rp", "Rp ")
        
        val message = """
            Kendaraan: ${bbm.kendaraanId}
            SPBU: ${bbm.namaSPBU}
            Tanggal: $dateStr
            Kilometer (Odo): ${bbm.odometer} KM
            Pengisian: ${bbm.liter} Liter
            Harga per Liter: $formattedHargaPerLiter
            Total Harga: $formattedTotal
        """.trimIndent()
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Detail BBM")
            .setMessage(message)
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun showOptionsDialog(bbm: BBM) {
        val options = arrayOf("Edit", "Hapus")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Opsi BBM")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> showAddBbmDialog(bbm)
                    1 -> confirmDelete(bbm)
                }
            }
            .show()
    }

    private fun confirmDelete(bbm: BBM) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Riwayat BBM")
            .setMessage("Apakah Anda yakin ingin menghapus data pengisian BBM ini?")
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.deleteBbm(bbm.id)
                Toast.makeText(requireContext(), "Data Dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showAddBbmDialog(bbmToEdit: BBM?) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(com.vehicare.app.R.layout.dialog_add_bbm, null)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .create()

        val tvPilihKendaraan = dialogView.findViewById<AutoCompleteTextView>(com.vehicare.app.R.id.tvPilihKendaraan)
        val etNamaSPBU = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etNamaSPBU)
        val etKilometer = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etKilometer)
        val etLiter = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etLiter)
        val etTotalHarga = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etTotalHarga)
        val btnPilihTanggal = dialogView.findViewById<Button>(com.vehicare.app.R.id.btnPilihTanggal)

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
                    calendar.set(year, month, dayOfMonth, 9, 0, 0)
                    selectedDateMillis = calendar.timeInMillis
                    btnPilihTanggal.text = "$dayOfMonth/${month + 1}/$year"
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.show()
        }

        if (bbmToEdit != null) {
            tvPilihKendaraan.setText(bbmToEdit.kendaraanId, false)
            etNamaSPBU.setText(bbmToEdit.namaSPBU)
            etKilometer.setText(bbmToEdit.odometer.toString())
            etLiter.setText(bbmToEdit.liter.toString())
            etTotalHarga.setText(bbmToEdit.totalHarga.toLong().toString())
            
            selectedDateMillis = bbmToEdit.tanggal
            val calendar = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
            btnPilihTanggal.text = "${calendar.get(Calendar.DAY_OF_MONTH)}/${calendar.get(Calendar.MONTH) + 1}/${calendar.get(Calendar.YEAR)}"
        }

        dialogView.findViewById<Button>(com.vehicare.app.R.id.btnCancel).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(com.vehicare.app.R.id.btnSave).setOnClickListener {
            val kendaraan = tvPilihKendaraan.text.toString().trim()
            val spbu = etNamaSPBU.text.toString().trim()
            
            if (kendaraan.isEmpty() || selectedDateMillis == 0L || etLiter.text.toString().isEmpty() || etTotalHarga.text.toString().isEmpty()) {
                Toast.makeText(requireContext(), "Kendaraan, Tanggal, Liter, dan Harga wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val kilometer = etKilometer.text.toString().toIntOrNull() ?: 0
            val liter = etLiter.text.toString().toDoubleOrNull() ?: 0.0
            val totalHarga = etTotalHarga.text.toString().toDoubleOrNull() ?: 0.0
            val hargaPerLiter = if (liter > 0) totalHarga / liter else 0.0

            val bbmId = bbmToEdit?.id ?: UUID.randomUUID().toString()

            val newBbm = BBM(
                id = bbmId,
                kendaraanId = kendaraan,
                tanggal = selectedDateMillis,
                odometer = kilometer,
                namaSPBU = spbu,
                liter = liter,
                hargaPerLiter = hargaPerLiter,
                totalHarga = totalHarga
            )
            
            if (bbmToEdit == null) {
                viewModel.addBbm(newBbm)
                Toast.makeText(requireContext(), "BBM ditambahkan", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.updateBbm(newBbm)
                Toast.makeText(requireContext(), "BBM diperbarui", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
