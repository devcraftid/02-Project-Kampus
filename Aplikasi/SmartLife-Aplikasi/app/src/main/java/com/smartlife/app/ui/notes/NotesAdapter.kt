package com.smartlife.app.ui.notes

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartlife.app.data.model.Note
import com.smartlife.app.databinding.ItemNoteBinding
import com.smartlife.app.util.toFormattedDate

class NotesAdapter(
    private val onEdit: (Note) -> Unit,
    private val onDelete: (Note) -> Unit
) : ListAdapter<Note, NotesAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val binding: ItemNoteBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(note: Note) {
            binding.tvTitle.text = note.title.ifEmpty { "Tanpa Judul" }
            binding.tvContent.text = note.content.take(120)
            binding.tvDate.text = note.updatedAt.toFormattedDate()
            binding.tvType.text = note.type

            // Hide old delete button - all actions via long press
            try { binding.btnDelete.visibility = android.view.View.GONE } catch (_: Exception) {}

            // Single tap = open/edit note
            binding.root.setOnClickListener { onEdit(note) }

            // Long press = popup menu
            binding.root.setOnLongClickListener { anchor ->
                PopupMenu(anchor.context, anchor).apply {
                    menu.add(0, 1, 0, "✏️ Edit")
                    menu.add(0, 2, 1, "🗑️ Hapus")
                    setOnMenuItemClickListener {
                        when (it.itemId) {
                            1 -> onEdit(note)
                            2 -> onDelete(note)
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
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Note>() {
            override fun areItemsTheSame(old: Note, new: Note) = old.id == new.id
            override fun areContentsTheSame(old: Note, new: Note) = old == new
        }
    }
}
