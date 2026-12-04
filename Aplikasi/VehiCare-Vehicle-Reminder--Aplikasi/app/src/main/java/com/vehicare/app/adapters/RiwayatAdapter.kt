package com.vehicare.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vehicare.app.databinding.ItemRiwayatBinding
import com.vehicare.app.models.RiwayatItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RiwayatAdapter : ListAdapter<RiwayatItem, RiwayatAdapter.RiwayatViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RiwayatViewHolder {
        val binding = ItemRiwayatBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RiwayatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RiwayatViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    inner class RiwayatViewHolder(private val binding: ItemRiwayatBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: RiwayatItem) {
            binding.tvTitle.text = item.judul
            binding.tvKendaraan.text = "${item.kendaraanId} • ${item.tipe}"
            
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            binding.tvTanggal.text = sdf.format(Date(item.tanggal))
            
            binding.ivIcon.setImageResource(item.iconResId)
            
            // Format Rp
            val formatter = java.text.NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            formatter.maximumFractionDigits = 0
            val formattedHarga = formatter.format(item.harga).replace("Rp", "Rp ")
            binding.tvHarga.text = formattedHarga
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<RiwayatItem>() {
        override fun areItemsTheSame(oldItem: RiwayatItem, newItem: RiwayatItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: RiwayatItem, newItem: RiwayatItem): Boolean {
            return oldItem == newItem
        }
    }
}
