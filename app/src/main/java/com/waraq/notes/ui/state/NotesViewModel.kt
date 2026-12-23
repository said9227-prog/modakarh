package com.waraq.notes.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.waraq.notes.data.AppSection
import com.waraq.notes.data.ChecklistItem
import com.waraq.notes.data.Note
import com.waraq.notes.data.NoteCategory
import com.waraq.notes.data.NoteRepository
import com.waraq.notes.data.NoteTint
import com.waraq.notes.data.WaraqDatabase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class LayoutMode { GRID, LIST }

data class NotesUiState(
    val allNotes: List<Note> = emptyList(),
    val visibleNotes: List<Note> = emptyList(),
    val pinnedNotes: List<Note> = emptyList(),
    val otherNotes: List<Note> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: NoteCategory = NoteCategory.ALL,
    val selectedSection: AppSection = AppSection.NOTES,
    val layoutMode: LayoutMode = LayoutMode.GRID,
    val isDarkTheme: Boolean? = null
) {
    val activeNotesCount: Int get() = allNotes.count { !it.isArchived }
    val archivedCount: Int get() = allNotes.count { it.isArchived }
    val pinnedCount: Int get() = allNotes.count { !it.isArchived && it.isPinned }
    val checklistsCount: Int get() = allNotes.count { !it.isArchived && it.hasChecklist }

    fun countForCategory(category: NoteCategory): Int = allNotes.count { note ->
        val matchesSection = when (selectedSection) {
            AppSection.NOTES -> !note.isArchived
            AppSection.PINNED -> !note.isArchived && note.isPinned
            AppSection.CHECKLISTS -> !note.isArchived && note.hasChecklist
            AppSection.ARCHIVE -> note.isArchived
        }
        matchesSection && (category == NoteCategory.ALL || note.category == category)
    }
}

sealed interface NotesUiEvent {
    data class ShowUndoDelete(val deletedNote: Note) : NotesUiEvent
    data class ShowMessage(val text: String) : NotesUiEvent
}

class NotesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NoteRepository(
        WaraqDatabase.getInstance(application).noteDao()
    )

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow(NoteCategory.ALL)
    private val selectedSection = MutableStateFlow(AppSection.NOTES)
    private val layoutMode = MutableStateFlow(LayoutMode.GRID)
    private val isDarkTheme = MutableStateFlow<Boolean?>(null)

    private val _events = MutableSharedFlow<NotesUiEvent>()
    val events: SharedFlow<NotesUiEvent> = _events.asSharedFlow()

    val uiState: StateFlow<NotesUiState> = combine(
        repository.notes,
        searchQuery,
        selectedCategory,
        selectedSection,
        combine(layoutMode, isDarkTheme) { mode, dark -> mode to dark }
    ) { notes, query, category, section, (mode, dark) ->
        val sectionFiltered = notes.filter { note ->
            when (section) {
                AppSection.NOTES -> !note.isArchived
                AppSection.PINNED -> !note.isArchived && note.isPinned
                AppSection.CHECKLISTS -> !note.isArchived && note.hasChecklist
                AppSection.ARCHIVE -> note.isArchived
            }
        }

        val categoryFiltered = if (category == NoteCategory.ALL) {
            sectionFiltered
        } else {
            sectionFiltered.filter { it.category == category }
        }

        val trimmed = query.trim()
        val finalFiltered = if (trimmed.isEmpty()) {
            categoryFiltered
        } else {
            categoryFiltered.filter { note ->
                note.title.contains(trimmed, ignoreCase = true) ||
                    note.content.contains(trimmed, ignoreCase = true) ||
                    note.tags.any { it.contains(trimmed, ignoreCase = true) } ||
                    note.checklist.any { it.text.contains(trimmed, ignoreCase = true) }
            }
        }

        val sorted = finalFiltered.sortedWith(
            compareByDescending<Note> { it.isPinned }.thenByDescending { it.updatedAtMillis }
        )

        NotesUiState(
            allNotes = notes,
            visibleNotes = sorted,
            pinnedNotes = if (section == AppSection.NOTES) sorted.filter { it.isPinned } else emptyList(),
            otherNotes = if (section == AppSection.NOTES) sorted.filterNot { it.isPinned } else sorted,
            searchQuery = query,
            selectedCategory = category,
            selectedSection = section,
            layoutMode = mode,
            isDarkTheme = dark
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotesUiState()
    )

    init {
        viewModelScope.launch {
            repository.seedIfEmpty()
        }
    }

    fun onSearchQueryChange(value: String) {
        searchQuery.value = value
    }

    fun onCategorySelected(category: NoteCategory) {
        selectedCategory.value = category
    }

    fun onSectionSelected(section: AppSection) {
        selectedSection.value = section
        selectedCategory.value = NoteCategory.ALL
    }

    fun toggleLayoutMode() {
        layoutMode.value = if (layoutMode.value == LayoutMode.GRID) LayoutMode.LIST else LayoutMode.GRID
    }

    fun toggleTheme(currentlyDark: Boolean) {
        isDarkTheme.value = !currentlyDark
    }

    fun getNoteById(id: String): Note? = uiState.value.allNotes.find { it.id == id }

    fun saveNote(note: Note) {
        val isEmpty = note.title.isBlank() && note.content.isBlank() && note.checklist.isEmpty()
        if (isEmpty) return
        viewModelScope.launch {
            repository.saveNote(note.copy(updatedAtMillis = System.currentTimeMillis()))
        }
    }

    fun createNewDraftNote(defaultCategory: NoteCategory = NoteCategory.PERSONAL): Note = Note(
        id = UUID.randomUUID().toString(),
        title = "",
        content = "",
        category = if (defaultCategory == NoteCategory.ALL) NoteCategory.PERSONAL else defaultCategory,
        tint = NoteTint.CLASSIC,
        updatedAtMillis = System.currentTimeMillis()
    )

    fun togglePin(note: Note) {
        viewModelScope.launch {
            repository.saveNote(note.copy(isPinned = !note.isPinned))
        }
    }

    fun toggleArchive(note: Note) {
        viewModelScope.launch {
            val archived = !note.isArchived
            repository.saveNote(
                note.copy(
                    isArchived = archived,
                    isPinned = if (archived) false else note.isPinned,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            _events.emit(
                NotesUiEvent.ShowMessage(
                    if (archived) "تم نقل المذكرة إلى الأرشيف" else "تمت استعادة المذكرة"
                )
            )
        }
    }

    fun updateTint(note: Note, tint: NoteTint) {
        viewModelScope.launch {
            repository.saveNote(note.copy(tint = tint, updatedAtMillis = System.currentTimeMillis()))
        }
    }

    fun updateCategory(note: Note, category: NoteCategory) {
        viewModelScope.launch {
            repository.saveNote(note.copy(category = category, updatedAtMillis = System.currentTimeMillis()))
        }
    }

    fun toggleChecklistItem(note: Note, itemId: String) {
        viewModelScope.launch {
            val updatedItems = note.checklist.map { item ->
                if (item.id == itemId) item.copy(isDone = !item.isDone) else item
            }
            repository.saveNote(
                note.copy(
                    checklist = updatedItems,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    fun duplicateNote(note: Note) {
        viewModelScope.launch {
            val copy = note.copy(
                id = UUID.randomUUID().toString(),
                title = if (note.title.isBlank()) "نسخة" else "${note.title} (نسخة)",
                isPinned = false,
                checklist = note.checklist.map { it.copy(id = UUID.randomUUID().toString()) },
                updatedAtMillis = System.currentTimeMillis()
            )
            repository.saveNote(copy)
            _events.emit(NotesUiEvent.ShowMessage("تم إنشاء نسخة من المذكرة"))
        }
    }

    fun deleteNoteWithUndo(note: Note) {
        viewModelScope.launch {
            repository.deleteNote(note.id)
            _events.emit(NotesUiEvent.ShowUndoDelete(note))
        }
    }

    fun restoreDeletedNote(note: Note) {
        viewModelScope.launch {
            repository.saveNote(note)
        }
    }
}
