package com.waraq.notes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.waraq.notes.ui.navigation.WaraqNavGraph
import com.waraq.notes.ui.state.NotesViewModel
import com.waraq.notes.ui.theme.WaraqTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val notesViewModel: NotesViewModel = viewModel()
            val uiState by notesViewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val effectiveDark = uiState.isDarkTheme ?: systemDark

            WaraqTheme(
                darkTheme = effectiveDark,
                isRtl = true
            ) {
                WaraqNavGraph(
                    viewModel = notesViewModel,
                    isDarkTheme = effectiveDark
                )
            }
        }
    }
}
