package com.vehicare.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vehicare.app.databinding.ItemBbmBinding
import com.vehicare.app.models.BBM
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BbmAdapter(
    private val onItemClick: (BBM) -> Unit,
    private val onItemLongClick: (BBM) -> Unit
) : ListAdapter<BBM, BbmAdapter.BbmViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BbmViewHolder {
        val binding = ItemBbmBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BbmViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BbmViewHolder, position: Int) {
        val bbm = getItem(position)
        holder.bind(bbm)
    }

    inner class BbmViewHolder(private val binding: ItemBbmBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(bbm: BBM) {
            binding.tvKendaraan.text = bbm.kendaraanId
            
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            binding.tvTanggal.text = sdf.format(Date(bbm.tanggal))
            
            binding.tvDetailBBM.text = "${bbm.namaSPBU} | ${bbm.liter} Liter (${bbm.odometer} KM)"
            
            // Format Rp
            val formatter = java.text.NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            formatter.maximumFractionDigits = 0
            val formattedTotal = formatter.format(bbm.totalHarga).replace("Rp", "Rp ")
            binding.tvHarga.text = formattedTotal

            binding.root.setOnClickListener {
                onItemClick(bbm)
            }
            binding.root.setOnLongClickListener {
                onItemLongClick(bbm)
                true
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<BBM>() {
        override fun areItemsTheSame(oldItem: BBM, newItem: BBM): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: BBM, newItem: BBM): Boolean {
            return oldItem == newItem
        }
    }
}
