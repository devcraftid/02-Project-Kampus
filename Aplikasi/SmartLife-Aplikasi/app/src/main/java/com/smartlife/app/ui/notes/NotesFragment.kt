package com.smartlife.app.ui.notes

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.smartlife.app.data.model.Note
import com.smartlife.app.databinding.FragmentNotesBinding
import com.smartlife.app.util.gone
import com.smartlife.app.util.visible

class NotesFragment : Fragment() {
    private var _binding: FragmentNotesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NotesViewModel by viewModels()
    private lateinit var adapter: NotesAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNotesBinding.inflate(inflater, container, false); return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = NotesAdapter(
            onEdit = { openNoteEditor(it) },
            onDelete = { AlertDialog.Builder(requireContext()).setTitle(getString(com.smartlife.app.R.string.confirm_delete)).setMessage(getString(com.smartlife.app.R.string.confirm_delete_msg)).setPositiveButton(getString(com.smartlife.app.R.string.yes)) { _, _ -> viewModel.deleteNote(it.id) }.setNegativeButton(getString(com.smartlife.app.R.string.cancel), null).show() }
        )
        binding.rvNotes.adapter = adapter
        binding.fabAdd.setOnClickListener { openNoteEditor(null) }
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(q: String?) = false
            override fun onQueryTextChange(q: String?): Boolean {
                if (q.isNullOrEmpty()) viewModel.loadNotes() else viewModel.search(q); return true
            }
        })
        viewModel.isLoading.observe(viewLifecycleOwner) { if (it) binding.progressBar.visible() else binding.progressBar.gone() }
        viewModel.notes.observe(viewLifecycleOwner) { notes ->
            adapter.submitList(notes)
            if (notes.isEmpty()) { binding.tvEmpty.visible(); binding.rvNotes.gone() } else { binding.tvEmpty.gone(); binding.rvNotes.visible() }
        }
        viewModel.loadNotes()
    }

    private fun openNoteEditor(note: Note?) {
        val intent = Intent(requireContext(), AddEditNoteActivity::class.java)
        note?.let { intent.putExtra(AddEditNoteActivity.EXTRA_NOTE_ID, it.id); intent.putExtra(AddEditNoteActivity.EXTRA_TITLE, it.title); intent.putExtra(AddEditNoteActivity.EXTRA_CONTENT, it.content) }
        startActivity(intent)
    }

    override fun onResume() { super.onResume(); viewModel.loadNotes() }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
