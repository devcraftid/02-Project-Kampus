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
import android.widget.ImageView
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File
import java.io.FileOutputStream
import com.vehicare.app.databinding.FragmentKendaraanBinding
import com.vehicare.app.adapters.KendaraanAdapter
import com.vehicare.app.viewmodels.KendaraanViewModel
import com.vehicare.app.viewmodels.PajakViewModel
import com.vehicare.app.viewmodels.ReminderViewModel
import com.vehicare.app.models.Kendaraan
import com.vehicare.app.utils.HealthScoreUtil
import java.util.UUID

class KendaraanFragment : Fragment() {

    private var _binding: FragmentKendaraanBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: KendaraanViewModel by viewModels()
    private val pajakViewModel: PajakViewModel by viewModels()
    private val reminderViewModel: ReminderViewModel by viewModels()
    private lateinit var adapter: KendaraanAdapter

    private var currentDialogFotoView: ImageView? = null
    private var currentSelectedFotoUri: String? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val savedUri = saveImageToInternalStorage(uri)
            if (savedUri != null) {
                currentSelectedFotoUri = savedUri.toString()
                currentDialogFotoView?.setImageURI(savedUri)
            }
        }
    }

    private fun saveImageToInternalStorage(uri: Uri): Uri? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val fileName = "kendaraan_${System.currentTimeMillis()}.jpg"
            val file = File(requireContext().filesDir, fileName)
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            Uri.fromFile(file)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Gagal menyimpan foto", Toast.LENGTH_SHORT).show()
            null
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKendaraanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        adapter = KendaraanAdapter(
            emptyList(),
            onItemClick = { kendaraan ->
                showKendaraanDetailDialog(kendaraan)
            },
            onItemLongClick = { kendaraan ->
                showOptionsDialog(kendaraan)
            }
        )
        binding.rvKendaraan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvKendaraan.adapter = adapter

        viewModel.kendaraanList.observe(viewLifecycleOwner) { list ->
            adapter.updateData(list)
            binding.emptyStateLayout.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.fabAddKendaraan.setOnClickListener {
            showAddKendaraanDialog(null)
        }
    }

    private fun showOptionsDialog(kendaraan: Kendaraan) {
        val options = arrayOf("Edit", "Hapus")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Opsi Kendaraan")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> showAddKendaraanDialog(kendaraan)
                    1 -> confirmDelete(kendaraan)
                }
            }
            .show()
    }

    private fun showKendaraanDetailDialog(kendaraan: Kendaraan) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(com.vehicare.app.R.layout.dialog_detail_kendaraan, null)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .create()

        val ivFoto = dialogView.findViewById<ImageView>(com.vehicare.app.R.id.ivDetailFoto)
        if (kendaraan.fotoUri != null) {
            try {
                ivFoto.setImageURI(Uri.parse(kendaraan.fotoUri))
            } catch (e: Exception) {
                ivFoto.setImageResource(com.vehicare.app.R.drawable.circle_background)
            }
        }

        dialogView.findViewById<android.widget.TextView>(com.vehicare.app.R.id.tvDetailNama).text = kendaraan.namaKendaraan
        dialogView.findViewById<android.widget.TextView>(com.vehicare.app.R.id.tvDetailPlat).text = kendaraan.platNomor
        dialogView.findViewById<android.widget.TextView>(com.vehicare.app.R.id.tvDetailMerk).text = kendaraan.merk
        dialogView.findViewById<android.widget.TextView>(com.vehicare.app.R.id.tvDetailTipe).text = kendaraan.tipe
        dialogView.findViewById<android.widget.TextView>(com.vehicare.app.R.id.tvDetailTahun).text = kendaraan.tahun.toString()
        dialogView.findViewById<android.widget.TextView>(com.vehicare.app.R.id.tvDetailWarna).text = kendaraan.warna
        dialogView.findViewById<android.widget.TextView>(com.vehicare.app.R.id.tvDetailMesin).text = kendaraan.nomorMesin
        dialogView.findViewById<android.widget.TextView>(com.vehicare.app.R.id.tvDetailRangka).text = kendaraan.nomorRangka
        dialogView.findViewById<android.widget.TextView>(com.vehicare.app.R.id.tvDetailBBM).text = kendaraan.jenisBBM
        dialogView.findViewById<android.widget.TextView>(com.vehicare.app.R.id.tvDetailCatatan).text = kendaraan.catatan

        // Compute Health Score
        val pajakList = pajakViewModel.pajakList.value ?: emptyList()
        val reminderList = reminderViewModel.reminderList.value ?: emptyList()
        val score = HealthScoreUtil.calculateHealthScore(kendaraan, pajakList, reminderList)
        val statusText = HealthScoreUtil.getHealthStatusText(score)
        val statusColor = HealthScoreUtil.getHealthStatusColor(score)

        val tvHealthScore = dialogView.findViewById<android.widget.TextView>(com.vehicare.app.R.id.tvHealthScore)
        tvHealthScore.text = "$score / 100 ($statusText)"
        tvHealthScore.setTextColor(android.graphics.Color.parseColor(statusColor))

        dialogView.findViewById<Button>(com.vehicare.app.R.id.btnTutupDetail).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun confirmDelete(kendaraan: Kendaraan) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Kendaraan")
            .setMessage("Apakah Anda yakin ingin menghapus ${kendaraan.namaKendaraan}?")
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.deleteKendaraan(kendaraan.id)
                Toast.makeText(requireContext(), "Dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showAddKendaraanDialog(kendaraanToEdit: Kendaraan?) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(com.vehicare.app.R.layout.dialog_add_kendaraan, null)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .create()

        val etNama = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etNamaKendaraan)
        val etPlat = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etPlatNomor)
        val etMerk = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etMerk)
        val etTipe = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etTipe)
        val etTahun = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etTahun)
        val etWarna = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etWarna)
        val etMesin = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etNomorMesin)
        val etRangka = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etNomorRangka)
        val etBbm = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etJenisBBM)
        val etCatatan = dialogView.findViewById<EditText>(com.vehicare.app.R.id.etCatatan)

        currentSelectedFotoUri = kendaraanToEdit?.fotoUri
        currentDialogFotoView = dialogView.findViewById(com.vehicare.app.R.id.ivFotoKendaraan)
        
        currentSelectedFotoUri?.let { uriStr ->
            currentDialogFotoView?.setImageURI(Uri.parse(uriStr))
            dialogView.findViewById<View>(com.vehicare.app.R.id.llUploadPrompt).visibility = View.GONE
        }

        dialogView.findViewById<View>(com.vehicare.app.R.id.cvFotoKendaraan).setOnClickListener {
            dialogView.findViewById<View>(com.vehicare.app.R.id.llUploadPrompt).visibility = View.GONE
            pickImageLauncher.launch("image/*")
        }

        // Pre-fill if editing
        if (kendaraanToEdit != null) {
            etNama.setText(kendaraanToEdit.namaKendaraan)
            etPlat.setText(kendaraanToEdit.platNomor)
            etMerk.setText(kendaraanToEdit.merk)
            etTipe.setText(kendaraanToEdit.tipe)
            etTahun.setText(kendaraanToEdit.tahun.toString())
            etWarna.setText(kendaraanToEdit.warna)
            etMesin.setText(kendaraanToEdit.nomorMesin)
            etRangka.setText(kendaraanToEdit.nomorRangka)
            etBbm.setText(kendaraanToEdit.jenisBBM)
            etCatatan.setText(kendaraanToEdit.catatan)
        }

        dialogView.findViewById<Button>(com.vehicare.app.R.id.btnCancel).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(com.vehicare.app.R.id.btnSave).setOnClickListener {
            val nama = etNama.text.toString().trim()
            val plat = etPlat.text.toString().trim()
            val merk = etMerk.text.toString().trim()
            val tipe = etTipe.text.toString().trim()
            val tahunStr = etTahun.text.toString().trim()
            val warna = etWarna.text.toString().trim()
            val mesin = etMesin.text.toString().trim()
            val rangka = etRangka.text.toString().trim()
            val bbm = etBbm.text.toString().trim()
            val catatan = etCatatan.text.toString().trim()

            if (nama.isEmpty() || plat.isEmpty()) {
                Toast.makeText(requireContext(), "Nama dan Plat Nomor wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val tahun = tahunStr.toIntOrNull() ?: 2000

            if (kendaraanToEdit == null) {
                val newKendaraan = Kendaraan(
                    id = UUID.randomUUID().toString(),
                    namaKendaraan = nama,
                    platNomor = plat,
                    merk = merk,
                    tipe = tipe,
                    tahun = tahun,
                    warna = warna,
                    nomorMesin = mesin,
                    nomorRangka = rangka,
                    jenisBBM = bbm,
                    tanggalPembelian = System.currentTimeMillis(),
                    hargaPembelian = 0.0,
                    catatan = catatan,
                    status = "Aktif",
                    fotoUri = currentSelectedFotoUri
                )
                viewModel.addKendaraan(newKendaraan)
                Toast.makeText(requireContext(), "Kendaraan ditambahkan", Toast.LENGTH_SHORT).show()
            } else {
                val updatedKendaraan = kendaraanToEdit.copy(
                    namaKendaraan = nama,
                    platNomor = plat,
                    merk = merk,
                    tipe = tipe,
                    tahun = tahun,
                    warna = warna,
                    nomorMesin = mesin,
                    nomorRangka = rangka,
                    jenisBBM = bbm,
                    catatan = catatan,
                    fotoUri = currentSelectedFotoUri
                )
                viewModel.updateKendaraan(updatedKendaraan)
                Toast.makeText(requireContext(), "Kendaraan diperbarui", Toast.LENGTH_SHORT).show()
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
