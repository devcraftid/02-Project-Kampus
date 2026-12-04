package com.smartlife.app.ui.importantdata

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.smartlife.app.data.model.VaultAlbum
import com.smartlife.app.databinding.ItemVaultAlbumBinding
import com.smartlife.app.util.VaultFileHelper

class VaultAlbumsAdapter(
    private val onClick: (VaultAlbum) -> Unit
) : ListAdapter<VaultAlbum, VaultAlbumsAdapter.ViewHolder>(DiffCallback) {

    inner class ViewHolder(private val binding: ItemVaultAlbumBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(album: VaultAlbum) {
            binding.tvName.text = album.name
            
            if (album.coverImageFileName != null) {
                val file = VaultFileHelper.getVaultFile(binding.root.context, album.coverImageFileName)
                if (file.exists()) {
                    binding.ivCover.setPadding(0, 0, 0, 0) // remove padding
                    Glide.with(binding.ivCover)
                        .load(file)
                        .centerCrop()
                        .into(binding.ivCover)
                }
            } else {
                binding.ivCover.setImageResource(com.smartlife.app.R.drawable.ic_vault_image)
                val pad = (32 * binding.root.context.resources.displayMetrics.density).toInt()
                binding.ivCover.setPadding(pad, pad, pad, pad)
            }

            binding.root.setOnClickListener { onClick(album) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(ItemVaultAlbumBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    object DiffCallback : DiffUtil.ItemCallback<VaultAlbum>() {
        override fun areItemsTheSame(oldItem: VaultAlbum, newItem: VaultAlbum) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: VaultAlbum, newItem: VaultAlbum) = oldItem == newItem
    }
}
