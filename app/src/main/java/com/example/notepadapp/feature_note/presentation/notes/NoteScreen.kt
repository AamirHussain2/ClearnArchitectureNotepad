package com.example.notepadapp.feature_note.presentation.notes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.notepadapp.feature_note.domain.model.Note
import com.example.notepadapp.feature_note.domain.util.NoteOrder
import com.example.notepadapp.feature_note.domain.util.OrderType
import com.example.notepadapp.feature_note.presentation.notes.components.NotesItem
import com.example.notepadapp.feature_note.presentation.notes.components.OrderSection
import com.example.notepadapp.feature_note.presentation.util.Screen
import kotlinx.coroutines.launch

@Composable
fun NotesScreen(
    navController: NavController,
    viewModel: NotesViewModel = hiltViewModel()
) {
    val state = viewModel.state.value
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate(Screen.AddEditNoteScreen.route)
                },
                containerColor = MaterialTheme.colorScheme.primary,
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add note")
            }
        },
        snackbarHost = { SnackbarHost(snackBarHostState) }
    ) { padding ->
        NoteScreenContent(
            state = state,
            onEvent = { viewModel.onEvent(it) },
            onDelete = { note ->
                viewModel.onEvent(NotesEvent.DeleteNote(note))
                scope.launch {
                    val result = snackBarHostState.showSnackbar(
                        message = "Note deleted",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.onEvent(NotesEvent.RestoreNote)
                    }
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            navController = navController
        )
    }
}

@Composable
fun NoteScreenContent(
    state: NotesState,
    onEvent: (NotesEvent) -> Unit,
    onDelete: (Note) -> Unit,
    modifier: Modifier = Modifier,
    navController: NavController
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier.padding(start = 10.dp),
                text = "Notepad",
                style = MaterialTheme.typography.headlineMedium
            )
            IconButton(onClick = {
                onEvent(NotesEvent.ToggleOrderSection)
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Sort,
                    contentDescription = "Sort"
                )
            }
        }

        AnimatedVisibility(
            visible = state.isOrderSectionVisible,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically()
        ) {
            OrderSection(
                modifier = Modifier
                    .fillMaxWidth(),
                noteOder = state.noteOrder,
                onOrderChange = {
                    onEvent(NotesEvent.Order(it))
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(state.notes) { note ->
                NotesItem(
                    note = note,
                    modifier = Modifier
                        .padding(horizontal = 10.dp)
                        .fillMaxWidth()
                        .clickable {
                            navController.navigate(
                                Screen.AddEditNoteScreen.route +
                                        "?noteId=${note.id}&noteColor=${note.color}"
                            )
                        },
                    onDeleteClick = { onDelete(note) }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NoteScreenPreview() {
    // dummy notes for preview
    val sampleNotes = listOf(
        Note(
            title = "Sample 1",
            content = "This is sample note content",
            timestamp = System.currentTimeMillis(),
            color = 0xFF81D4FA.toInt(),
            id = 1
        ),
        Note(
            title = "Sample 2",
            content = "Another sample",
            timestamp = System.currentTimeMillis(),
            color = 0xFFFFAB91.toInt(),
            id = 2
        )
    )

    val sampleState = NotesState(
        notes = sampleNotes,
        noteOrder = NoteOrder.Date(OrderType.Descending),
        isOrderSectionVisible = true
    )

    NoteScreenContent(
        state = sampleState,
        onEvent = {},
        onDelete = {},
        modifier = Modifier.fillMaxSize(),
        navController = NavController(LocalContext.current)
    )
}
