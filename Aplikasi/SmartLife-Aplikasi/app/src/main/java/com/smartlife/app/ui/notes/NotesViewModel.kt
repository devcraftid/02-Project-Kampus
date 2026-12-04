package com.smartlife.app.ui.notes

import androidx.lifecycle.*
import com.smartlife.app.data.model.Note
import com.smartlife.app.data.repository.NotesRepository
import kotlinx.coroutines.launch

class NotesViewModel : ViewModel() {
    private val repository = NotesRepository()
    private val _notes = MutableLiveData<List<Note>>()
    val notes: LiveData<List<Note>> = _notes
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadNotes() { viewModelScope.launch { _isLoading.value = true; try { _notes.value = repository.getAllNotes() } catch (_: Exception) {} ; _isLoading.value = false } }
    fun search(query: String) { viewModelScope.launch { try { _notes.value = repository.searchNotes(query) } catch (_: Exception) {} } }
    fun addNote(note: Note) { viewModelScope.launch { try { repository.addNote(note); loadNotes() } catch (_: Exception) {} } }
    fun updateNote(note: Note) { viewModelScope.launch { try { repository.updateNote(note); loadNotes() } catch (_: Exception) {} } }
    fun deleteNote(id: String) { viewModelScope.launch { try { repository.deleteNote(id); loadNotes() } catch (_: Exception) {} } }
}
