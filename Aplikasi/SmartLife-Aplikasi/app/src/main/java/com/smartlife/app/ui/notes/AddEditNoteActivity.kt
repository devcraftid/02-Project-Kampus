package com.smartlife.app.ui.notes

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Timestamp
import com.smartlife.app.data.model.Note
import com.smartlife.app.data.repository.NotesRepository
import com.smartlife.app.databinding.ActivityAddEditNoteBinding
import com.smartlife.app.util.toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddEditNoteActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddEditNoteBinding
    private val repository = NotesRepository()
    private var noteId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        noteId = intent.getStringExtra(EXTRA_NOTE_ID)
        binding.etTitle.setText(intent.getStringExtra(EXTRA_TITLE) ?: "")
        binding.etContent.setText(intent.getStringExtra(EXTRA_CONTENT) ?: "")

        binding.btnBack.setOnClickListener { finish() }
        binding.btnSave.setOnClickListener { saveNote() }
    }

    private fun saveNote() {
        val title = binding.etTitle.text.toString().trim()
        val content = binding.etContent.text.toString().trim()
        val now = Timestamp.now()
        val note = Note(id = noteId ?: "", title = title, content = content, updatedAt = now,
            createdAt = if (noteId == null) now else Timestamp.now())

        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (noteId == null) repository.addNote(note) else repository.updateNote(note)
                withContext(Dispatchers.Main) { toast(getString(com.smartlife.app.R.string.success)); finish() }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { toast(e.message ?: getString(com.smartlife.app.R.string.error_generic)) }
            }
        }
    }

    companion object {
        const val EXTRA_NOTE_ID = "extra_note_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_CONTENT = "extra_content"
    }
}
