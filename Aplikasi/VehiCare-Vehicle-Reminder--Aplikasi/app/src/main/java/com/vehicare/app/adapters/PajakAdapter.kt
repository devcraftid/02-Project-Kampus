package com.vehicare.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vehicare.app.databinding.ItemPajakBinding
import com.vehicare.app.models.Pajak
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PajakAdapter(
    private val onItemClick: (Pajak) -> Unit,
    private val onItemLongClick: (Pajak) -> Unit
) : ListAdapter<Pajak, PajakAdapter.PajakViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PajakViewHolder {
        val binding = ItemPajakBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PajakViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PajakViewHolder, position: Int) {
        val pajak = getItem(position)
        holder.bind(pajak)
        holder.itemView.setOnClickListener {
            onItemClick(pajak)
        }
        holder.itemView.setOnLongClickListener {
            onItemLongClick(pajak)
            true
        }
    }

    inner class PajakViewHolder(private val binding: ItemPajakBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(pajak: Pajak) {
            binding.tvJenisPajak.text = pajak.jenisPajak
            binding.tvNominal.text = "Rp ${pajak.nominal.toLong()}"
            binding.tvStatus.text = pajak.status
            
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            binding.tvJatuhTempo.text = "Jatuh Tempo: ${sdf.format(Date(pajak.tanggalJatuhTempo))}"
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<Pajak>() {
            override fun areItemsTheSame(oldItem: Pajak, newItem: Pajak): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: Pajak, newItem: Pajak): Boolean {
                return oldItem == newItem
            }
        }
    }
}
