package com.vehicare.app.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.vehicare.app.R
import com.vehicare.app.models.BBM
import com.vehicare.app.models.Pajak
import com.vehicare.app.models.RiwayatItem
import com.vehicare.app.models.Servis
import com.vehicare.app.storage.JsonStorageManager
import java.util.Calendar

class RiwayatViewModel(application: Application) : AndroidViewModel(application) {

    private val storageManager = JsonStorageManager(application)
    
    private val _riwayatList = MutableLiveData<List<RiwayatItem>>()
    val riwayatList: LiveData<List<RiwayatItem>> get() = _riwayatList
    
    private val _totalPengeluaranBulanIni = MutableLiveData<Double>()
    val totalPengeluaranBulanIni: LiveData<Double> get() = _totalPengeluaranBulanIni

    fun loadData() {
        val list = mutableListOf<RiwayatItem>()
        
        // Load Pajak
        val pajakData = storageManager.loadData<Pajak>("pajak.json")
        pajakData.forEach {
            list.add(RiwayatItem(
                id = it.id,
                tipe = "Pajak",
                judul = "Pajak ${it.jenisPajak}",
                tanggal = it.tanggalJatuhTempo,
                kendaraanId = it.kendaraanId,
                harga = it.nominal,
                iconResId = R.drawable.ic_tax
            ))
        }

        // Load Servis
        val servisData = storageManager.loadData<Servis>("servis.json")
        servisData.forEach {
            list.add(RiwayatItem(
                id = it.id,
                tipe = "Servis",
                judul = "Servis ${it.jenisServis}",
                tanggal = it.tanggalServis,
                kendaraanId = it.kendaraanId,
                harga = it.biaya,
                iconResId = R.drawable.ic_service
            ))
        }

        // Load BBM
        val bbmData = storageManager.loadData<BBM>("bbm.json")
        bbmData.forEach {
            list.add(RiwayatItem(
                id = it.id,
                tipe = "BBM",
                judul = "Isi BBM (${it.namaSPBU})",
                tanggal = it.tanggal,
                kendaraanId = it.kendaraanId,
                harga = it.totalHarga,
                iconResId = android.R.drawable.ic_menu_sort_by_size
            ))
        }

        // Urutkan dari yang terbaru (descending)
        val sortedList = list.sortedByDescending { it.tanggal }
        _riwayatList.value = sortedList
        
        calculatePengeluaranBulanIni(sortedList)
    }
    
    private fun calculatePengeluaranBulanIni(list: List<RiwayatItem>) {
        val cal = Calendar.getInstance()
        val currentMonth = cal.get(Calendar.MONTH)
        val currentYear = cal.get(Calendar.YEAR)
        
        var total = 0.0
        list.forEach { item ->
            val itemCal = Calendar.getInstance()
            itemCal.timeInMillis = item.tanggal
            if (itemCal.get(Calendar.MONTH) == currentMonth && itemCal.get(Calendar.YEAR) == currentYear) {
                total += item.harga
            }
        }
        
        _totalPengeluaranBulanIni.value = total
    }
}
