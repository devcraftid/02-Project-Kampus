package com.smartlife.app.ui.phonebook

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartlife.app.data.model.Contact
import com.smartlife.app.databinding.ItemContactBinding
import com.smartlife.app.util.toast

class PhoneBookAdapter(
    private val onEdit: (Contact) -> Unit,
    private val onDelete: (Contact) -> Unit
) : ListAdapter<Contact, PhoneBookAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val binding: ItemContactBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(contact: Contact) {
            binding.tvName.text = contact.name
            binding.tvPhone.text = contact.phoneNumber
            binding.tvRelation.text = contact.relation

            // Open WhatsApp
            binding.btnWhatsapp.setOnClickListener {
                var phone = contact.phoneNumber
                if (phone.startsWith("0")) {
                    phone = "62" + phone.substring(1)
                } else if (phone.startsWith("+")) {
                    phone = phone.substring(1)
                }
                
                val uri = Uri.parse("https://api.whatsapp.com/send?phone=$phone")
                val intent = Intent(Intent.ACTION_VIEW, uri)
                try {
                    binding.root.context.startActivity(intent)
                } catch (e: Exception) {
                    binding.root.context.toast("WhatsApp tidak terpasang")
                }
            }

            // Edit / Delete logic via long press on item
            binding.root.setOnLongClickListener { anchor ->
                PopupMenu(anchor.context, anchor).apply {
                    menu.add(0, 1, 0, "✏️ Edit")
                    menu.add(0, 2, 1, "🗑️ Hapus")
                    setOnMenuItemClickListener {
                        when (it.itemId) {
                            1 -> onEdit(contact)
                            2 -> onDelete(contact)
                        }
                        true
                    }
                    show()
                }
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemContactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Contact>() {
            override fun areItemsTheSame(oldItem: Contact, newItem: Contact) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Contact, newItem: Contact) = oldItem == newItem
        }
    }
}
