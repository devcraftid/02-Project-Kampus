package com.vehicare.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vehicare.app.databinding.ItemServisBinding
import com.vehicare.app.models.Servis
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ServisAdapter(
    private val onItemClick: (Servis) -> Unit,
    private val onItemLongClick: (Servis) -> Unit
) : ListAdapter<Servis, ServisAdapter.ServisViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServisViewHolder {
        val binding = ItemServisBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ServisViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ServisViewHolder, position: Int) {
        val servis = getItem(position)
        holder.bind(servis)
        holder.itemView.setOnClickListener {
            onItemClick(servis)
        }
        holder.itemView.setOnLongClickListener {
            onItemLongClick(servis)
            true
        }
    }

    inner class ServisViewHolder(private val binding: ItemServisBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(servis: Servis) {
            binding.tvJenisServis.text = servis.jenisServis
            binding.tvBengkel.text = servis.bengkel
            binding.tvKilometer.text = "${servis.kilometer} KM"
            binding.tvBiaya.text = "Rp ${servis.biaya.toLong()}"
            
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            binding.tvTanggal.text = sdf.format(Date(servis.tanggalServis))
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<Servis>() {
            override fun areItemsTheSame(oldItem: Servis, newItem: Servis): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: Servis, newItem: Servis): Boolean {
                return oldItem == newItem
            }
        }
    }
}
