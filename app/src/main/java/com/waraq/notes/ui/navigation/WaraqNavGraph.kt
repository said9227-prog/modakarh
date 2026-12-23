package com.waraq.notes.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.waraq.notes.data.Note
import com.waraq.notes.ui.screens.NoteEditorScreen
import com.waraq.notes.ui.screens.NotesHomeScreen
import com.waraq.notes.ui.state.NotesViewModel

private object WaraqRoutes {
    const val HOME = "home"
    const val EDITOR = "editor"
}

@Composable
fun WaraqNavGraph(
    viewModel: NotesViewModel,
    isDarkTheme: Boolean
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var activeDraft by remember { mutableStateOf<Note?>(null) }
    var editingExisting by remember { mutableStateOf(false) }

    NavHost(
        navController = navController,
        startDestination = WaraqRoutes.HOME,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(280)
            ) + fadeIn(tween(240))
        },
        exitTransition = {
            fadeOut(tween(180))
        },
        popEnterTransition = {
            fadeIn(tween(220))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(260)
            ) + fadeOut(tween(200))
        }
    ) {
        composable(WaraqRoutes.HOME) {
            NotesHomeScreen(
                uiState = uiState,
                events = viewModel.events,
                isDarkTheme = isDarkTheme,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onCategorySelected = viewModel::onCategorySelected,
                onSectionSelected = viewModel::onSectionSelected,
                onToggleLayout = viewModel::toggleLayoutMode,
                onToggleTheme = { viewModel.toggleTheme(isDarkTheme) },
                onOpenNote = { note ->
                    activeDraft = note
                    editingExisting = true
                    navController.navigate(WaraqRoutes.EDITOR)
                },
                onNewNote = {
                    activeDraft = viewModel.createNewDraftNote(uiState.selectedCategory)
                    editingExisting = false
                    navController.navigate(WaraqRoutes.EDITOR)
                },
                onTogglePin = viewModel::togglePin,
                onToggleArchive = viewModel::toggleArchive,
                onUpdateTint = viewModel::updateTint,
                onUpdateCategory = viewModel::updateCategory,
                onToggleChecklistItem = viewModel::toggleChecklistItem,
                onDuplicateNote = viewModel::duplicateNote,
                onDeleteNote = viewModel::deleteNoteWithUndo,
                onRestoreNote = viewModel::restoreDeletedNote
            )
        }

        composable(WaraqRoutes.EDITOR) {
            val draft = activeDraft ?: return@composable
            NoteEditorScreen(
                initialNote = draft,
                isExistingNote = editingExisting,
                onSaveAndClose = { updated ->
                    viewModel.saveNote(updated)
                    navController.popBackStack()
                },
                onDeleteAndClose = { target ->
                    viewModel.deleteNoteWithUndo(target)
                    navController.popBackStack()
                }
            )
        }
    }
}
