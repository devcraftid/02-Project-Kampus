package com.vehicare.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import android.widget.Button
import android.widget.Toast
import android.widget.ImageView
import android.net.Uri
import android.content.Context
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.vehicare.app.databinding.FragmentSettingsBinding
import com.vehicare.app.utils.NotificationHelper
import com.vehicare.app.models.SimData
import com.vehicare.app.viewmodels.SimViewModel
import com.vehicare.app.utils.BackupUtil
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.datepicker.MaterialDatePicker
import android.widget.EditText
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.File
import java.util.UUID

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    
    private val simViewModel: SimViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            saveImageToInternalStorage(uri)
            loadDeveloperPhoto()
        }
    }
    
    private val exportJsonLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            val backupFile = BackupUtil.exportDataToJson(requireContext())
            if (backupFile != null) {
                try {
                    requireContext().contentResolver.openOutputStream(uri)?.use { outputStream ->
                        FileInputStream(backupFile).use { inputStream ->
                            inputStream.copyTo(outputStream)
                        }
                    }
                    Toast.makeText(requireContext(), "Backup Berhasil Disimpan!", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Gagal menyimpan backup", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    private val importJsonLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val success = BackupUtil.importDataFromJson(requireContext(), uri)
            if (success) {
                Toast.makeText(requireContext(), "Restore Berhasil! Restart aplikasi.", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(requireContext(), "Gagal merestore data", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        loadDeveloperPhoto()
        
        binding.root.findViewById<Button>(com.vehicare.app.R.id.btnTestNotification)?.setOnClickListener {
            NotificationHelper.showNotification(
                requireContext(),
                "Tes Notifikasi Berhasil!",
                "Suara dan pop-up notifikasi Anda berfungsi dengan baik.",
                999
            )
            Toast.makeText(requireContext(), "Notifikasi dikirim", Toast.LENGTH_SHORT).show()
        }
        
        binding.root.findViewById<Button>(com.vehicare.app.R.id.btnUploadPhoto)?.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }
        
        binding.root.findViewById<Button>(com.vehicare.app.R.id.btnAturSIM)?.setOnClickListener {
            showSimDialog()
        }
        
        binding.root.findViewById<Button>(com.vehicare.app.R.id.btnBackup)?.setOnClickListener {
            exportJsonLauncher.launch("vehicare_backup.json")
        }
        
        binding.root.findViewById<Button>(com.vehicare.app.R.id.btnRestore)?.setOnClickListener {
            importJsonLauncher.launch("application/json")
        }
    }
    
    private fun showSimDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(com.vehicare.app.R.layout.dialog_add_sim, null)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .create()
            
        val etNomorSim = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etNomorSim)
        val etJenisSim = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etJenisSim)
        val btnTanggalBerlaku = dialogView.findViewById<Button>(com.vehicare.app.R.id.btnTanggalBerlaku)
        val btnTanggalHabis = dialogView.findViewById<Button>(com.vehicare.app.R.id.btnTanggalHabis)
        val btnSimpan = dialogView.findViewById<Button>(com.vehicare.app.R.id.btnSimpanSim)
        
        var selectedBerlaku = System.currentTimeMillis()
        var selectedHabis = System.currentTimeMillis()
        
        val sdf = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale("id", "ID"))
        
        // Load existing SIM if any (we just take the first one for simplicity in this V1)
        val existingSim = simViewModel.simList.value?.firstOrNull()
        if (existingSim != null) {
            etNomorSim.setText(existingSim.nomorSim)
            etJenisSim.setText(existingSim.jenisSim)
            selectedBerlaku = existingSim.tanggalBerlaku
            selectedHabis = existingSim.tanggalHabis
            btnTanggalBerlaku.text = sdf.format(java.util.Date(selectedBerlaku))
            btnTanggalHabis.text = sdf.format(java.util.Date(selectedHabis))
        }

        btnTanggalBerlaku.setOnClickListener {
            val picker = MaterialDatePicker.Builder.datePicker().setTitleText("Pilih Tanggal Berlaku").build()
            picker.addOnPositiveButtonClickListener { selection ->
                selectedBerlaku = selection
                btnTanggalBerlaku.text = sdf.format(java.util.Date(selection))
            }
            picker.show(parentFragmentManager, "DATE_BERLAKU")
        }
        
        btnTanggalHabis.setOnClickListener {
            val picker = MaterialDatePicker.Builder.datePicker().setTitleText("Pilih Tanggal Habis").build()
            picker.addOnPositiveButtonClickListener { selection ->
                selectedHabis = selection
                btnTanggalHabis.text = sdf.format(java.util.Date(selection))
            }
            picker.show(parentFragmentManager, "DATE_HABIS")
        }
        
        btnSimpan.setOnClickListener {
            val nomor = etNomorSim.text.toString()
            val jenis = etJenisSim.text.toString()
            if (nomor.isEmpty() || jenis.isEmpty()) {
                Toast.makeText(requireContext(), "Harap isi semua kolom", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (existingSim != null) {
                existingSim.nomorSim = nomor
                existingSim.jenisSim = jenis
                existingSim.tanggalBerlaku = selectedBerlaku
                existingSim.tanggalHabis = selectedHabis
                simViewModel.updateSim(existingSim)
            } else {
                val newSim = SimData(
                    id = UUID.randomUUID().toString(),
                    nomorSim = nomor,
                    jenisSim = jenis,
                    tanggalBerlaku = selectedBerlaku,
                    tanggalHabis = selectedHabis
                )
                simViewModel.addSim(newSim)
            }
            Toast.makeText(requireContext(), "Data SIM Disimpan", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }
        
        dialog.show()
    }
    
    private fun saveImageToInternalStorage(uri: Uri) {
        try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val file = File(requireContext().filesDir, "developer_photo.jpg")
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            Toast.makeText(requireContext(), "Foto berhasil diperbarui", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Gagal menyimpan foto", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadDeveloperPhoto() {
        val file = File(requireContext().filesDir, "developer_photo.jpg")
        if (file.exists()) {
            val uri = Uri.fromFile(file)
            binding.root.findViewById<ImageView>(com.vehicare.app.R.id.ivDeveloperPhoto)?.setImageURI(uri)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
