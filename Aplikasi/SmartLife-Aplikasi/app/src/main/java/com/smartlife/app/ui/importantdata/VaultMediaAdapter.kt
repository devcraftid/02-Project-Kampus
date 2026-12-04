package com.smartlife.app.ui.importantdata

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.smartlife.app.data.model.VaultMedia
import com.smartlife.app.databinding.ItemVaultMediaBinding
import com.smartlife.app.util.VaultFileHelper
import com.smartlife.app.util.gone
import com.smartlife.app.util.visible

class VaultMediaAdapter(
    private val onClick: (VaultMedia) -> Unit,
    private val onDelete: (VaultMedia) -> Unit
) : ListAdapter<VaultMedia, VaultMediaAdapter.ViewHolder>(DiffCallback) {

    inner class ViewHolder(private val binding: ItemVaultMediaBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(media: VaultMedia) {
            val file = VaultFileHelper.getVaultFile(binding.root.context, media.fileName)
            
            when (media.type) {
                "image" -> {
                    binding.ivIconOverlay.gone()
                    binding.tvFilename.gone()
                    if (file.exists()) {
                        Glide.with(binding.ivThumbnail).load(file).centerCrop().into(binding.ivThumbnail)
                    } else {
                        binding.ivThumbnail.setImageResource(com.smartlife.app.R.drawable.ic_vault_image)
                    }
                }
                "video" -> {
                    binding.ivIconOverlay.visible()
                    binding.ivIconOverlay.setImageResource(com.smartlife.app.R.drawable.ic_vault_video)
                    binding.tvFilename.gone()
                    if (file.exists()) {
                        Glide.with(binding.ivThumbnail).load(file).centerCrop().into(binding.ivThumbnail)
                    } else {
                        binding.ivThumbnail.setImageResource(android.R.color.darker_gray)
                    }
                }
                else -> {
                    // File / Document
                    binding.ivIconOverlay.visible()
                    binding.ivIconOverlay.setImageResource(com.smartlife.app.R.drawable.ic_vault_document)
                    binding.tvFilename.visible()
                    binding.tvFilename.text = media.originalName
                    binding.ivThumbnail.setImageResource(android.R.color.darker_gray)
                }
            }

            binding.ivDelete.setOnClickListener { onDelete(media) }
            binding.root.setOnClickListener { onClick(media) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(ItemVaultMediaBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    object DiffCallback : DiffUtil.ItemCallback<VaultMedia>() {
        override fun areItemsTheSame(oldItem: VaultMedia, newItem: VaultMedia) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: VaultMedia, newItem: VaultMedia) = oldItem == newItem
    }
}
