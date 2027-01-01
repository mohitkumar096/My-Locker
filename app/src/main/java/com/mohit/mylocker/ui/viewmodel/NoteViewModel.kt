package com.mohit.mylocker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohit.mylocker.domain.model.Note
import com.mohit.mylocker.domain.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NoteEditorState(
    val title: String = "",
    val body: String = "",
    val isPinned: Boolean = false,
    val colorHex: String = "#FFFFFF",
    val isLoaded: Boolean = false
)

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val repository: NoteRepository
) : ViewModel() {

    val notes: StateFlow<List<Note>> = repository.getAllNotes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _currentNote = MutableStateFlow<Note?>(null)
    val currentNote: StateFlow<Note?> = _currentNote.asStateFlow()

    private val _editorState = MutableStateFlow(NoteEditorState())
    val editorState: StateFlow<NoteEditorState> = _editorState.asStateFlow()

    private val undoStack = ArrayDeque<NoteEditorState>()
    private val redoStack = ArrayDeque<NoteEditorState>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    fun loadNote(id: Int) {
        viewModelScope.launch {
            _currentNote.value = repository.getNoteById(id)
        }
    }

    fun clearCurrentNote() {
        _currentNote.value = null
        resetEditor()
    }

    fun initEditorFromNote(note: Note) {
        _editorState.value = NoteEditorState(
            title = note.title,
            body = note.body,
            isPinned = note.isPinned,
            colorHex = note.colorHex,
            isLoaded = true
        )
        undoStack.clear()
        redoStack.clear()
        _canUndo.value = false
        _canRedo.value = false
    }

    fun initNewEditor() {
        resetEditor()
    }

    private fun resetEditor() {
        _editorState.value = NoteEditorState(isLoaded = true)
        undoStack.clear()
        redoStack.clear()
        _canUndo.value = false
        _canRedo.value = false
    }

    fun updateEditorState(newState: NoteEditorState, pushToUndo: Boolean = true) {
        if (pushToUndo && (newState.title != _editorState.value.title || newState.body != _editorState.value.body)) {
            undoStack.addLast(_editorState.value)
            if (undoStack.size > 50) undoStack.removeFirst()
            redoStack.clear()
            _canRedo.value = false
        }
        _editorState.value = newState
        _canUndo.value = undoStack.isNotEmpty()
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        redoStack.addLast(_editorState.value)
        _editorState.value = undoStack.removeLast()
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = true
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        undoStack.addLast(_editorState.value)
        _editorState.value = redoStack.removeLast()
        _canUndo.value = true
        _canRedo.value = redoStack.isNotEmpty()
    }

    fun insertNote(
        title: String,
        body: String,
        colorHex: String = "#FFFFFF",
        isPinned: Boolean = false
    ) {
        viewModelScope.launch {
            repository.insertNote(
                Note(
                    title = title,
                    body = body,
                    colorHex = colorHex,
                    isPinned = isPinned
                )
            )
        }
    }

    fun updateNote(note: Note) {
        viewModelScope.launch { repository.updateNote(note) }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch { repository.deleteNote(note) }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isPinned = !note.isPinned))
        }
    }
}