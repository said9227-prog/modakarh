package com.waraq.notes.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.waraq.notes.data.AppSection
import com.waraq.notes.data.Note
import com.waraq.notes.data.NoteCategory
import com.waraq.notes.data.NoteTint
import com.waraq.notes.ui.components.CategoryFilterBar
import com.waraq.notes.ui.components.EmptyStateView
import com.waraq.notes.ui.components.FloatingNavBar
import com.waraq.notes.ui.components.NoteCard
import com.waraq.notes.ui.components.NoteOptionsSheet
import com.waraq.notes.ui.components.TopSearchHeader
import com.waraq.notes.ui.state.LayoutMode
import com.waraq.notes.ui.state.NotesUiEvent
import com.waraq.notes.ui.state.NotesUiState
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun NotesHomeScreen(
    uiState: NotesUiState,
    events: SharedFlow<NotesUiEvent>,
    isDarkTheme: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (NoteCategory) -> Unit,
    onSectionSelected: (AppSection) -> Unit,
    onToggleLayout: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenNote: (Note) -> Unit,
    onNewNote: () -> Unit,
    onTogglePin: (Note) -> Unit,
    onToggleArchive: (Note) -> Unit,
    onUpdateTint: (Note, NoteTint) -> Unit,
    onUpdateCategory: (Note, NoteCategory) -> Unit,
    onToggleChecklistItem: (Note, String) -> Unit,
    onDuplicateNote: (Note) -> Unit,
    onDeleteNote: (Note) -> Unit,
    onRestoreNote: (Note) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var sheetNote by remember { mutableStateOf<Note?>(null) }

    LaunchedEffect(events) {
        events.collect { event ->
            when (event) {
                is NotesUiEvent.ShowUndoDelete -> {
                    val result = snackbarHostState.showSnackbar(
                        message = "تم حذف المذكرة",
                        actionLabel = "تراجع",
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        onRestoreNote(event.deletedNote)
                    }
                }
                is NotesUiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(
                        message = event.text,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 86.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background,
                    actionColor = MaterialTheme.colorScheme.primaryContainer
                )
            }
        }
    ) { _ ->
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                TopSearchHeader(
                    section = uiState.selectedSection,
                    noteCount = uiState.visibleNotes.size,
                    searchQuery = uiState.searchQuery,
                    layoutMode = uiState.layoutMode,
                    isDarkTheme = isDarkTheme,
                    onSearchQueryChange = onSearchQueryChange,
                    onToggleLayout = onToggleLayout,
                    onToggleTheme = onToggleTheme
                )

                CategoryFilterBar(
                    selectedCategory = uiState.selectedCategory,
                    countForCategory = { uiState.countForCategory(it) },
                    onCategorySelected = onCategorySelected
                )

                AnimatedContent(
                    targetState = Triple(
                        uiState.visibleNotes.isEmpty(),
                        uiState.layoutMode,
                        uiState.selectedSection
                    ),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "notesContentTransition",
                    modifier = Modifier.weight(1f)
                ) { (isEmpty, mode, section) ->
                    if (isEmpty) {
                        val (title, subtitle, cta) = emptyCopyFor(
                            section = section,
                            isSearching = uiState.searchQuery.isNotBlank()
                        )
                        EmptyStateView(
                            title = title,
                            subtitle = subtitle,
                            actionLabel = cta,
                            onActionClick = if (cta != null) {
                                {
                                    if (uiState.searchQuery.isNotBlank()) {
                                        onSearchQueryChange("")
                                    } else {
                                        onNewNote()
                                    }
                                }
                            } else null,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (mode == LayoutMode.GRID) {
                        NotesStaggeredGrid(
                            pinnedNotes = uiState.pinnedNotes,
                            otherNotes = uiState.otherNotes,
                            onOpenNote = onOpenNote,
                            onLongClickNote = { sheetNote = it },
                            onToggleChecklistItem = onToggleChecklistItem
                        )
                    } else {
                        NotesVerticalList(
                            pinnedNotes = uiState.pinnedNotes,
                            otherNotes = uiState.otherNotes,
                            onOpenNote = onOpenNote,
                            onLongClickNote = { sheetNote = it },
                            onToggleChecklistItem = onToggleChecklistItem
                        )
                    }
                }
            }

            // Soft bottom fade so scrolled notes disappear gently under floating nav bar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.background.copy(alpha = 0.92f)
                            )
                        )
                    )
            )

            FloatingNavBar(
                selectedSection = uiState.selectedSection,
                onSectionSelected = onSectionSelected,
                onNewNoteClick = onNewNote,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    sheetNote?.let { note ->
        val latestNote = uiState.allNotes.find { it.id == note.id } ?: note
        NoteOptionsSheet(
            note = latestNote,
            onDismiss = { sheetNote = null },
            onSelectTint = { onUpdateTint(latestNote, it) },
            onSelectCategory = { onUpdateCategory(latestNote, it) },
            onTogglePin = { onTogglePin(latestNote) },
            onToggleArchive = { onToggleArchive(latestNote) },
            onDuplicate = { onDuplicateNote(latestNote) },
            onDelete = { onDeleteNote(latestNote) }
        )
    }
}

@Composable
private fun NotesStaggeredGrid(
    pinnedNotes: List<Note>,
    otherNotes: List<Note>,
    onOpenNote: (Note) -> Unit,
    onLongClickNote: (Note) -> Unit,
    onToggleChecklistItem: (Note, String) -> Unit
) {
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(2),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 6.dp,
            bottom = 112.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalItemSpacing = 12.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        if (pinnedNotes.isNotEmpty()) {
            item(span = StaggeredGridItemSpan.FullLine, key = "header_pinned") {
                SectionLabel(text = "المثبتة", showPin = true)
            }
            items(pinnedNotes, key = { "pin_${it.id}" }) { note ->
                NoteCard(
                    note = note,
                    compact = true,
                    onClick = { onOpenNote(note) },
                    onLongClick = { onLongClickNote(note) },
                    onToggleChecklistItem = { itemId -> onToggleChecklistItem(note, itemId) }
                )
            }
            if (otherNotes.isNotEmpty()) {
                item(span = StaggeredGridItemSpan.FullLine, key = "header_others") {
                    SectionLabel(
                        text = "باقي المذكرات",
                        showPin = false,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        items(otherNotes, key = { it.id }) { note ->
            NoteCard(
                note = note,
                compact = true,
                onClick = { onOpenNote(note) },
                onLongClick = { onLongClickNote(note) },
                onToggleChecklistItem = { itemId -> onToggleChecklistItem(note, itemId) }
            )
        }
    }
}

@Composable
private fun NotesVerticalList(
    pinnedNotes: List<Note>,
    otherNotes: List<Note>,
    onOpenNote: (Note) -> Unit,
    onLongClickNote: (Note) -> Unit,
    onToggleChecklistItem: (Note, String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 6.dp,
            bottom = 112.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (pinnedNotes.isNotEmpty()) {
            item(key = "list_header_pinned") {
                SectionLabel(text = "المثبتة", showPin = true)
            }
            items(pinnedNotes, key = { "list_pin_${it.id}" }) { note ->
                NoteCard(
                    note = note,
                    compact = false,
                    onClick = { onOpenNote(note) },
                    onLongClick = { onLongClickNote(note) },
                    onToggleChecklistItem = { itemId -> onToggleChecklistItem(note, itemId) }
                )
            }
            if (otherNotes.isNotEmpty()) {
                item(key = "list_header_others") {
                    SectionLabel(
                        text = "باقي المذكرات",
                        showPin = false,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        items(otherNotes, key = { "list_${it.id}" }) { note ->
            NoteCard(
                note = note,
                compact = false,
                onClick = { onOpenNote(note) },
                onLongClick = { onLongClickNote(note) },
                onToggleChecklistItem = { itemId -> onToggleChecklistItem(note, itemId) }
            )
        }
    }
}

@Composable
private fun SectionLabel(
    text: String,
    showPin: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showPin) {
            Icon(
                imageVector = Icons.Rounded.PushPin,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun emptyCopyFor(
    section: AppSection,
    isSearching: Boolean
): Triple<String, String, String?> = when {
    isSearching -> Triple(
        "لا توجد نتائج مطابقة",
        "جرّب البحث بكلمة أخرى أو تصفح جميع التصنيفات",
        "مسح البحث"
    )
    section == AppSection.ARCHIVE -> Triple(
        "الأرشيف فارغ",
        "المذكرات التي تؤرشفها ستظهر هنا محفوظة بانتظام",
        null
    )
    section == AppSection.PINNED -> Triple(
        "لا توجد مذكرات مثبتة",
        "ثبّت أهم مذكراتك لتبقى دائماً في متناول يدك",
        null
    )
    section == AppSection.CHECKLISTS -> Triple(
        "لا توجد قوائم مهام",
        "أنشئ مذكرة جديدة وأضف إليها خطوات قابلة للتحديد",
        "إضافة قائمة مهام"
    )
    else -> Triple(
        "مساحتك الهادئة جاهزة",
        "اكتب فكرتك الأولى أو نظّم مهام يومك بكل سلاسة",
        "مذكرة جديدة"
    )
}
