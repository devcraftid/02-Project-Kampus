package com.smartlife.app.ui.importantdata

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.smartlife.app.R
import com.smartlife.app.data.model.ImportantDocument
import com.smartlife.app.databinding.ItemImportantDataBinding
import com.smartlife.app.util.getCategoryIcon
import com.smartlife.app.util.gone
import com.smartlife.app.util.visible

class ImportantDataAdapter(
    private val onCopy: (String) -> Unit,
    private val onEdit: (ImportantDocument) -> Unit,
    private val onDelete: (ImportantDocument) -> Unit
) : ListAdapter<ImportantDocument, ImportantDataAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val binding: ItemImportantDataBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(doc: ImportantDocument) {
            binding.tvTitle.text = "${getCategoryIcon(doc.type)} ${doc.title}"
            // Show masked data for security (don't show full data in list)
            val maskedData = if (doc.data.length > 4)
                "*".repeat(doc.data.length - 4) + doc.data.takeLast(4)
            else "****"
            binding.tvData.text = maskedData
            binding.tvNotes.text = if (doc.notes.isNotBlank()) doc.notes else ""
            if (doc.notes.isBlank()) binding.tvNotes.gone() else binding.tvNotes.visible()

            // Image thumbnail preview (blurred/hidden for security - show only icon)
            if (doc.imageUrl.isNotEmpty()) {
                binding.ivImagePreview.visible()
                Glide.with(binding.root.context)
                    .load(doc.imageUrl)
                    .placeholder(R.drawable.ic_profile)
                    .into(binding.ivImagePreview)
            } else {
                binding.ivImagePreview.gone()
            }

            binding.btnCopy.setOnClickListener { onCopy(doc.data) }

            // Single tap = open secure viewer with password
            binding.cardItem.setOnClickListener { view ->
                val intent = Intent(view.context, SecureDocumentViewActivity::class.java).apply {
                    putExtra(SecureDocumentViewActivity.EXTRA_TITLE, doc.title)
                    putExtra(SecureDocumentViewActivity.EXTRA_DATA, doc.data)
                    putExtra(SecureDocumentViewActivity.EXTRA_NOTES, doc.notes)
                    putExtra(SecureDocumentViewActivity.EXTRA_TYPE, doc.type)
                    putExtra(SecureDocumentViewActivity.EXTRA_IMAGE_URL, doc.imageUrl)
                }
                view.context.startActivity(intent)
            }

            // Long press shows CRUD popup menu
            binding.cardItem.setOnLongClickListener { view ->
                showPopupMenu(view, doc)
                true
            }
        }

        private fun showPopupMenu(anchor: View, doc: ImportantDocument) {
            val popup = PopupMenu(anchor.context, anchor)
            popup.menu.add(0, 1, 0, "✏️ Edit")
            popup.menu.add(0, 2, 1, "🗑️ Hapus")
            popup.menu.add(0, 3, 2, "📋 Salin Data")
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> onEdit(doc)
                    2 -> onDelete(doc)
                    3 -> onCopy(doc.data)
                }
                true
            }
            popup.show()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemImportantDataBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<ImportantDocument>() {
            override fun areItemsTheSame(old: ImportantDocument, new: ImportantDocument) = old.id == new.id
            override fun areContentsTheSame(old: ImportantDocument, new: ImportantDocument) = old == new
        }
    }
}
