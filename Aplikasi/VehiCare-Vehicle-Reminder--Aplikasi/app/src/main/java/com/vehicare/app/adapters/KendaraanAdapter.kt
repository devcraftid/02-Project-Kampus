package com.vehicare.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import android.net.Uri
import androidx.recyclerview.widget.RecyclerView
import com.vehicare.app.databinding.ItemKendaraanBinding
import com.vehicare.app.models.Kendaraan

class KendaraanAdapter(
    private var kendaraanList: List<Kendaraan>,
    private val onItemClick: (Kendaraan) -> Unit,
    private val onItemLongClick: (Kendaraan) -> Unit
) : RecyclerView.Adapter<KendaraanAdapter.KendaraanViewHolder>() {

    fun updateData(newList: List<Kendaraan>) {
        this.kendaraanList = newList
        notifyDataSetChanged()
    }

    inner class KendaraanViewHolder(val binding: ItemKendaraanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KendaraanViewHolder {
        val binding = ItemKendaraanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return KendaraanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KendaraanViewHolder, position: Int) {
        val kendaraan = kendaraanList[position]
        holder.binding.apply {
            tvNamaKendaraan.text = kendaraan.namaKendaraan
            tvPlatNomor.text = kendaraan.platNomor
            tvStatus.text = kendaraan.status
            
            // Set warna status
            val statusColor = when (kendaraan.status) {
                "Aktif" -> "#4CAF50" // status_aman
                "Maintenance" -> "#FFC107" // status_akan_jatuh_tempo
                else -> "#757575"
            }
            tvStatus.setTextColor(android.graphics.Color.parseColor(statusColor))
            
            // Set foto kendaraan
            if (kendaraan.fotoUri != null) {
                try {
                    ivKendaraan.setImageURI(Uri.parse(kendaraan.fotoUri))
                } catch (e: Exception) {
                    ivKendaraan.setImageResource(com.vehicare.app.R.drawable.circle_background)
                }
            } else {
                ivKendaraan.setImageResource(com.vehicare.app.R.drawable.circle_background)
            }

            root.setOnClickListener {
                onItemClick(kendaraan)
            }
            
            root.setOnLongClickListener {
                onItemLongClick(kendaraan)
                true
            }
        }
    }

    override fun getItemCount() = kendaraanList.size
}
