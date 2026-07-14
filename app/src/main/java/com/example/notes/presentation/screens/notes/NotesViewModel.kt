package com.example.notes.presentation.screens.notes

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notes.data.NotesRepositoryImpl
import com.example.notes.data.TestNotesRepositoryImpl
import com.example.notes.domain.AddNoteUseCase
import com.example.notes.domain.DeleteNoteUseCase
import com.example.notes.domain.EditNoteUseCase
import com.example.notes.domain.GetAllNotesUseCase
import com.example.notes.domain.GetNoteUseCase
import com.example.notes.domain.Note
import com.example.notes.domain.SearchNotesUseCase
import com.example.notes.domain.SwitchPinnedStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModel @Inject constructor(
    private val getAllNotesUseCase: GetAllNotesUseCase,
    private val searchNotesUseCase: SearchNotesUseCase,
    private val switchPinnedStatusUseCase: SwitchPinnedStatusUseCase,

): ViewModel() {
    private val query = MutableStateFlow("")
    private val isAscending = MutableStateFlow(false)

    private val _state = MutableStateFlow(NotesScreenState())

    val state = _state.asStateFlow()

    init {
        combine(query, isAscending) { q, asc -> q to asc }
            .flatMapLatest { (q, asc) ->
                val flow = if (q.isBlank()) {
                    getAllNotesUseCase()
                } else {
                    searchNotesUseCase(q)
                }
                flow
            }
            .onEach { notes ->
                val asc = isAscending.value
                val q = query.value
                
                val sortedNotes = if (asc) {
                    notes.sortedBy { it.updatedAt }
                } else {
                    notes.sortedByDescending { it.updatedAt }
                }
                
                val pinned = mutableListOf<Note>()
                val others = mutableListOf<Note>()
                
                for (note in sortedNotes) {
                    if (note.isPinned) pinned.add(note) else others.add(note)
                }

                _state.update { 
                    it.copy(
                        pinnedNotes = pinned, 
                        otherNotes = others,
                        query = q,
                        isAscending = asc
                    ) 
                }
            }
            .launchIn(viewModelScope)
    }

    fun processCommand(command: NotesCommand) {
        viewModelScope.launch {
            when (command) {
                is NotesCommand.InputSearchQuery -> {
                    query.update { command.query.trim() }
                }

                is NotesCommand.SwitchPinnedStatus -> {
                    switchPinnedStatusUseCase(command.noteId)
                }

                NotesCommand.ToggleSortOrder -> {
                    isAscending.update { !it }
                }
            }
        }

    }
}


sealed interface NotesCommand {

    data class InputSearchQuery(val query: String) : NotesCommand

    data class SwitchPinnedStatus(val noteId: Int) : NotesCommand

    data object ToggleSortOrder : NotesCommand
}

data class NotesScreenState(
    val query: String = "",
    val pinnedNotes: List<Note> = listOf(),
    val otherNotes: List<Note> = listOf(),
    val isAscending: Boolean = false
)